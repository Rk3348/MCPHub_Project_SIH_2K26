const databaseService = require("../services/databaseService");
const mockData = require("../data/mockData");

/**
 * Intelligent context builder that extracts relevant agricultural market data
 * from PostgreSQL (or in-memory mock fallback) to ground Gemini AI in ground-truth data.
 */

// Crop keyword mapping (English, Hindi, Marathi, aliases)
const CROP_KEYWORDS = {
  crop_onion: ["onion", "onions", "pyaaz", "pyaz", "kanda", "कांदा", "प्याज"],
  crop_wheat: ["wheat", "gehun", "gehu", "gahu", "गेहूं", "गहू", "lokwan"],
  crop_rice: ["rice", "paddy", "dhan", "chawal", "tandul", "चावल", "धान", "तांदूळ", "basmati"],
  crop_tomato: ["tomato", "tomatoes", "tamatar", "टमाटर", "टोमॅटो"],
  crop_potato: ["potato", "potatoes", "aloo", "alu", "batata", "आलू", "बटाटा"]
};

// Market keyword mapping
const MARKET_KEYWORDS = {
  mkt_lasalgaon: ["lasalgaon", "lasalganv", "लासलगाव"],
  mkt_nashik: ["nashik", "nasik", "नाशिक"],
  mkt_pune: ["pune", "gultekdi", "पुणे"],
  mkt_mumbai: ["mumbai", "vashi", "bombay", "मुंबई", "वाशी"],
  mkt_ahmednagar: ["ahmednagar", "nagar", "अहमदनगर", "नगर"]
};

/**
 * Detect referenced crops from user message or explicit parameters
 */
function detectCrops(message = "", explicitCropId = null) {
  if (explicitCropId) {
    return [explicitCropId];
  }

  const lower = message.toLowerCase();
  const matched = [];

  for (const [cropId, keywords] of Object.entries(CROP_KEYWORDS)) {
    if (keywords.some((kw) => lower.includes(kw))) {
      matched.push(cropId);
    }
  }

  return matched;
}

/**
 * Detect referenced markets from user message or explicit parameters
 */
function detectMarkets(message = "", explicitMarketId = null) {
  if (explicitMarketId) {
    return [explicitMarketId];
  }

  const lower = message.toLowerCase();
  const matched = [];

  for (const [marketId, keywords] of Object.entries(MARKET_KEYWORDS)) {
    if (keywords.some((kw) => lower.includes(kw))) {
      matched.push(marketId);
    }
  }

  return matched;
}

/**
 * Build structured ground-truth context for Gemini prompt
 */
async function buildAgriculturalContext({ message, cropId = null, marketId = null, language = "en" }) {
  const detectedCropIds = detectCrops(message, cropId);
  const detectedMarketIds = detectMarkets(message, marketId);
  const lowerMsg = (message || "").toLowerCase();

  const isComparisonQuery =
    lowerMsg.includes("compare") ||
    lowerMsg.includes("difference") ||
    lowerMsg.includes("versus") ||
    lowerMsg.includes("vs") ||
    lowerMsg.includes("तुलना") ||
    lowerMsg.includes("फर्क") ||
    detectedMarketIds.length > 1;

  const isTrendQuery =
    lowerMsg.includes("trend") ||
    lowerMsg.includes("history") ||
    lowerMsg.includes("historical") ||
    lowerMsg.includes("past") ||
    lowerMsg.includes("last week") ||
    lowerMsg.includes("last month") ||
    lowerMsg.includes("movement") ||
    lowerMsg.includes("कल") ||
    lowerMsg.includes("ट्रेंड") ||
    lowerMsg.includes("इतिहास");

  const isHighestQuery =
    lowerMsg.includes("highest") ||
    lowerMsg.includes("maximum") ||
    lowerMsg.includes("best price") ||
    lowerMsg.includes("top rate") ||
    lowerMsg.includes("सबसे ज्यादा") ||
    lowerMsg.includes("सर्वात जास्त");

  let allCrops = [];
  let allMarkets = [];
  let allPrices = [];

  try {
    const cropsRes = await databaseService.getAllCrops();
    allCrops = Array.isArray(cropsRes) ? cropsRes : cropsRes.data || mockData.crops;

    const marketsRes = await databaseService.getAllMarkets();
    allMarkets = Array.isArray(marketsRes) ? marketsRes : marketsRes.data || mockData.markets;

    const pricesRes = await databaseService.getAllPrices();
    allPrices = Array.isArray(pricesRes) ? pricesRes : pricesRes.data || mockData.prices;
  } catch (err) {
    allCrops = mockData.crops;
    allMarkets = mockData.markets;
    allPrices = mockData.prices;
  }

  const contextSections = [];
  let dataUsed = false;

  // 1. SPECIFIC CROP DATA
  if (detectedCropIds.length > 0) {
    dataUsed = true;
    for (const cId of detectedCropIds) {
      const crop = allCrops.find((c) => c.id === cId) || { id: cId, name: cId.replace("crop_", "") };
      const cropPrices = allPrices.filter((p) => p.cropId === cId || p.crop_id === cId);

      contextSections.push(`### Ground Truth Data for Crop: ${crop.name} (Hindi: ${crop.hindiName || crop.name_hi || "N/A"}, Marathi: ${crop.marathiName || crop.name_mr || "N/A"})`);
      contextSections.push(`- Category: ${crop.category || "Commodity"}`);
      contextSections.push(`- Standard Unit: ${crop.unit || "₹/Quintal"}`);

      if (cropPrices.length > 0) {
        contextSections.push(`- Current Mandi Prices across Maharashtra:`);
        cropPrices.forEach((p) => {
          const mktName = p.marketName || p.market_name || (allMarkets.find((m) => m.id === (p.marketId || p.market_id)) || {}).name || p.marketId;
          const modal = p.modalPrice || p.modal_price;
          const min = p.minPrice || p.min_price;
          const max = p.maxPrice || p.max_price;
          const date = p.date || p.price_date;
          const src = p.source || "AGMARKNET";
          contextSections.push(`  * ${mktName}: Modal Price = ₹${modal}/q (Min: ₹${min}/q, Max: ₹${max}/q) [Date: ${date}, Source: ${src}]`);
        });

        // Price statistics
        const modalPrices = cropPrices.map((p) => Number(p.modalPrice || p.modal_price)).filter((n) => !isNaN(n));
        if (modalPrices.length > 0) {
          const maxModal = Math.max(...modalPrices);
          const minModal = Math.min(...modalPrices);
          const bestMarket = cropPrices.find((p) => Number(p.modalPrice || p.modal_price) === maxModal);
          const bestMktName = bestMarket.marketName || bestMarket.market_name || bestMarket.marketId;
          contextSections.push(`- Highest Modal Rate: ₹${maxModal}/q at ${bestMktName}`);
          contextSections.push(`- Lowest Modal Rate: ₹${minModal}/q`);
        }
      } else {
        contextSections.push(`- No current price records found for this crop.`);
      }

      // Fetch 30-day historical data if relevant
      if (isTrendQuery || detectedCropIds.length === 1) {
        try {
          const histRes = await databaseService.getPriceHistory(cId);
          const history = histRes && histRes.data ? histRes.data.history : (Array.isArray(histRes) ? histRes : []);
          if (history && history.length > 0) {
            contextSections.push(`- Recent 30-Day Historical Trend for ${crop.name}:`);
            const samplePoints = history.slice(-7); // Last 7 data points
            samplePoints.forEach((h) => {
              contextSections.push(`  * Date ${h.date || h.price_date}: ₹${h.price || h.modal_price}/q`);
            });
            const first = Number(samplePoints[0].price || samplePoints[0].modal_price);
            const last = Number(samplePoints[samplePoints.length - 1].price || samplePoints[samplePoints.length - 1].modal_price);
            if (!isNaN(first) && !isNaN(last) && first > 0) {
              const diff = last - first;
              const pct = ((diff / first) * 100).toFixed(1);
              contextSections.push(`  * 7-Day Net Change: ${diff >= 0 ? "+" : ""}${diff} ₹/q (${pct}%)`);
            }
          }
        } catch (_) {}
      }
    }
  }

  // 2. MARKET-SPECIFIC DATA
  if (detectedMarketIds.length > 0 && detectedCropIds.length === 0) {
    dataUsed = true;
    for (const mId of detectedMarketIds) {
      const market = allMarkets.find((m) => m.id === mId) || { id: mId, name: mId };
      const mktPrices = allPrices.filter((p) => p.marketId === mId || p.market_id === mId);

      contextSections.push(`### Mandi Profile: ${market.name} (${market.district}, ${market.state})`);
      if (mktPrices.length > 0) {
        contextSections.push(`- Current Commodity Rates at ${market.name}:`);
        mktPrices.forEach((p) => {
          const cropName = p.cropName || (allCrops.find((c) => c.id === (p.cropId || p.crop_id)) || {}).name || p.cropId;
          contextSections.push(`  * ${cropName}: ₹${p.modalPrice || p.modal_price}/q (Range: ₹${p.minPrice || p.min_price} - ₹${p.maxPrice || p.max_price}) [Date: ${p.date || p.price_date}]`);
        });
      }
    }
  }

  // 3. GENERAL OVERVIEW (When no specific crop/market is specified or asking overall market summary)
  if (detectedCropIds.length === 0 && detectedMarketIds.length === 0) {
    dataUsed = true;
    contextSections.push(`### MCPHub Overall Live Market Overview:`);
    contextSections.push(`- Available Crops in Database: ${allCrops.map((c) => c.name).join(", ")}`);
    contextSections.push(`- Tracked APMC Mandis: ${allMarkets.map((m) => m.name).join(", ")}`);
    contextSections.push(`- Sample Live Price Snapshot:`);

    allPrices.slice(0, 8).forEach((p) => {
      const cropName = p.cropName || (allCrops.find((c) => c.id === (p.cropId || p.crop_id)) || {}).name || p.cropId;
      const mktName = p.marketName || (allMarkets.find((m) => m.id === (p.marketId || p.market_id)) || {}).name || p.marketId;
      contextSections.push(`  * ${cropName} at ${mktName}: Modal Price = ₹${p.modalPrice || p.modal_price}/q [Date: ${p.date || p.price_date}]`);
    });
  }

  const contextText = contextSections.join("\n");

  return {
    contextText,
    dataUsed,
    detectedCropIds,
    detectedMarketIds,
    queryFlags: {
      isComparisonQuery,
      isTrendQuery,
      isHighestQuery
    }
  };
}

module.exports = {
  CROP_KEYWORDS,
  MARKET_KEYWORDS,
  detectCrops,
  detectMarkets,
  buildAgriculturalContext
};
