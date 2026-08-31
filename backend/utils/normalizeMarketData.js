/**
 * Utility to validate, normalize, and match external agricultural market data
 * into MCPHub's standardized schema.
 */

// Normalized crop alias dictionary
const CROP_ALIASES = {
  onion: { id: "crop_onion", name: "Onion" },
  kanda: { id: "crop_onion", name: "Onion" },
  pyaz: { id: "crop_onion", name: "Onion" },

  wheat: { id: "crop_wheat", name: "Wheat" },
  gehun: { id: "crop_wheat", name: "Wheat" },
  gahu: { id: "crop_wheat", name: "Wheat" },
  "wheat(lokwan)": { id: "crop_wheat", name: "Wheat" },

  rice: { id: "crop_rice", name: "Rice (Paddy)" },
  paddy: { id: "crop_rice", name: "Rice (Paddy)" },
  "paddy(dhan)(common)": { id: "crop_rice", name: "Rice (Paddy)" },
  "paddy(dhan)(basmati)": { id: "crop_rice", name: "Rice (Paddy)" },
  chawal: { id: "crop_rice", name: "Rice (Paddy)" },
  tandul: { id: "crop_rice", name: "Rice (Paddy)" },

  tomato: { id: "crop_tomato", name: "Tomato" },
  tamatar: { id: "crop_tomato", name: "Tomato" },

  potato: { id: "crop_potato", name: "Potato" },
  aloo: { id: "crop_potato", name: "Potato" },
  batata: { id: "crop_potato", name: "Potato" }
};

// Normalized market alias dictionary for Maharashtra mandis
const MARKET_ALIASES = {
  lasalgaon: { id: "mkt_lasalgaon", name: "Lasalgaon APMC" },
  "lasalgaon(niphad)": { id: "mkt_lasalgaon", name: "Lasalgaon APMC" },
  "lasalgaon apmc": { id: "mkt_lasalgaon", name: "Lasalgaon APMC" },

  nashik: { id: "mkt_nashik", name: "Nashik APMC (Dindori Road)" },
  nasik: { id: "mkt_nashik", name: "Nashik APMC (Dindori Road)" },
  "nashik apmc": { id: "mkt_nashik", name: "Nashik APMC (Dindori Road)" },

  pune: { id: "mkt_pune", name: "Pune APMC (Gultekdi)" },
  "pune(gultekdi)": { id: "mkt_pune", name: "Pune APMC (Gultekdi)" },
  "pune apmc": { id: "mkt_pune", name: "Pune APMC (Gultekdi)" },

  mumbai: { id: "mkt_mumbai", name: "Mumbai APMC (Vashi)" },
  vashi: { id: "mkt_mumbai", name: "Mumbai APMC (Vashi)" },
  "navi mumbai": { id: "mkt_mumbai", name: "Mumbai APMC (Vashi)" },
  "mumbai apmc": { id: "mkt_mumbai", name: "Mumbai APMC (Vashi)" },

  ahmednagar: { id: "mkt_ahmednagar", name: "Ahmednagar APMC" },
  nagar: { id: "mkt_ahmednagar", name: "Ahmednagar APMC" },
  "ahmednagar apmc": { id: "mkt_ahmednagar", name: "Ahmednagar APMC" }
};

/**
 * Parses and formats dates to YYYY-MM-DD
 * Supports DD/MM/YYYY, DD-MM-YYYY, YYYY-MM-DD, and Date objects
 */
function normalizeDate(rawDate) {
  if (!rawDate) {
    return new Date().toISOString().split("T")[0];
  }

  if (rawDate instanceof Date && !isNaN(rawDate)) {
    return rawDate.toISOString().split("T")[0];
  }

  const str = String(rawDate).trim();

  // Pattern: DD/MM/YYYY or DD-MM-YYYY
  const dmyMatch = str.match(/^(\d{1,2})[/-](\d{1,2})[/-](\d{4})$/);
  if (dmyMatch) {
    const day = dmyMatch[1].padStart(2, "0");
    const month = dmyMatch[2].padStart(2, "0");
    const year = dmyMatch[3];
    return `${year}-${month}-${day}`;
  }

  // Pattern: YYYY-MM-DD
  const ymdMatch = str.match(/^(\d{4})-(\d{2})-(\d{2})/);
  if (ymdMatch) {
    return `${ymdMatch[1]}-${ymdMatch[2]}-${ymdMatch[3]}`;
  }

  const parsed = new Date(str);
  if (!isNaN(parsed.getTime())) {
    return parsed.toISOString().split("T")[0];
  }

  return new Date().toISOString().split("T")[0];
}

/**
 * Matches raw commodity name to MCPHub crop entity
 */
function matchCrop(rawCommodity, knownCrops = []) {
  if (!rawCommodity) return null;
  const clean = String(rawCommodity).toLowerCase().trim();

  // Direct alias match
  if (CROP_ALIASES[clean]) {
    return CROP_ALIASES[clean];
  }

  // Substring match in alias table
  for (const [key, cropInfo] of Object.entries(CROP_ALIASES)) {
    if (clean.includes(key) || key.includes(clean)) {
      return cropInfo;
    }
  }

  // Check known crops from database
  const dbMatch = knownCrops.find(
    (c) =>
      c.id.toLowerCase() === clean ||
      c.name.toLowerCase() === clean ||
      clean.includes(c.name.toLowerCase())
  );

  if (dbMatch) {
    return { id: dbMatch.id, name: dbMatch.name };
  }

  return null;
}

/**
 * Matches raw market name to MCPHub market entity
 */
function matchMarket(rawMarket, rawDistrict = "", knownMarkets = []) {
  if (!rawMarket && !rawDistrict) return null;
  const cleanMarket = String(rawMarket || "").toLowerCase().trim();
  const cleanDistrict = String(rawDistrict || "").toLowerCase().trim();

  // Direct alias match on market name
  if (MARKET_ALIASES[cleanMarket]) {
    return MARKET_ALIASES[cleanMarket];
  }

  // Check aliases by district if market name is ambiguous
  if (cleanDistrict && MARKET_ALIASES[cleanDistrict]) {
    return MARKET_ALIASES[cleanDistrict];
  }

  // Substring match in alias table
  for (const [key, marketInfo] of Object.entries(MARKET_ALIASES)) {
    if (cleanMarket.includes(key) || cleanDistrict.includes(key)) {
      return marketInfo;
    }
  }

  // Check known markets from database
  const dbMatch = knownMarkets.find(
    (m) =>
      m.id.toLowerCase() === cleanMarket ||
      m.name.toLowerCase().includes(cleanMarket) ||
      (cleanDistrict && m.district && m.district.toLowerCase() === cleanDistrict)
  );

  if (dbMatch) {
    return { id: dbMatch.id, name: dbMatch.name };
  }

  return null;
}

/**
 * Normalizes and validates a single raw external market price record
 * @param {Object} rawRecord - Raw item from OGD / AGMARKNET API
 * @param {Array} knownCrops - Crops from database/model
 * @param {Array} knownMarkets - Markets from database/model
 * @param {string} sourceName - Source description
 * @returns {Object|null} Normalized price record or null if invalid
 */
function normalizeRecord(rawRecord, knownCrops = [], knownMarkets = [], sourceName = "AGMARKNET / OGD India") {
  if (!rawRecord || typeof rawRecord !== "object") {
    return null;
  }

  // Extract raw fields supporting multiple common API schemas
  const commodityRaw =
    rawRecord.commodity ||
    rawRecord.Commodity ||
    rawRecord.crop ||
    rawRecord.crop_name;

  const marketRaw =
    rawRecord.market ||
    rawRecord.Market ||
    rawRecord.mandi ||
    rawRecord.market_name;

  const districtRaw =
    rawRecord.district ||
    rawRecord.District;

  const matchedCrop = matchCrop(commodityRaw, knownCrops);
  const matchedMarket = matchMarket(marketRaw, districtRaw, knownMarkets);

  // Crop and Market must match supported database entities
  if (!matchedCrop || !matchedMarket) {
    return null;
  }

  // Parse numeric prices
  let minPrice = parseFloat(rawRecord.min_price || rawRecord.Min_Price || rawRecord.minPrice);
  let maxPrice = parseFloat(rawRecord.max_price || rawRecord.Max_Price || rawRecord.maxPrice);
  let modalPrice = parseFloat(rawRecord.modal_price || rawRecord.Modal_Price || rawRecord.modalPrice || rawRecord.price);

  // Validate price numbers
  if (isNaN(modalPrice) || modalPrice <= 0) {
    if (!isNaN(minPrice) && !isNaN(maxPrice) && minPrice > 0 && maxPrice > 0) {
      modalPrice = Math.round((minPrice + maxPrice) / 2);
    } else if (!isNaN(maxPrice) && maxPrice > 0) {
      modalPrice = maxPrice;
    } else if (!isNaN(minPrice) && minPrice > 0) {
      modalPrice = minPrice;
    } else {
      return null; // Invalid price data
    }
  }

  if (isNaN(minPrice) || minPrice < 0) minPrice = modalPrice * 0.9;
  if (isNaN(maxPrice) || maxPrice < minPrice) maxPrice = Math.max(modalPrice * 1.1, minPrice);

  // Ensure logical min <= modal <= max
  minPrice = Math.min(minPrice, modalPrice);
  maxPrice = Math.max(maxPrice, modalPrice);

  const priceDate = normalizeDate(
    rawRecord.arrival_date ||
    rawRecord.Arrival_Date ||
    rawRecord.price_date ||
    rawRecord.date
  );

  const unit = rawRecord.unit || "₹/Quintal";
  const source = rawRecord.source || sourceName;

  // Generate deterministic ID for current price record
  const priceId = `prc_${matchedCrop.id.replace("crop_", "")}_${matchedMarket.id.replace("mkt_", "")}`;
  const historyId = `hist_${matchedCrop.id.replace("crop_", "")}_${matchedMarket.id.replace("mkt_", "")}_${priceDate.replace(/-/g, "")}`;

  return {
    id: priceId,
    historyId,
    crop_id: matchedCrop.id,
    cropName: matchedCrop.name,
    market_id: matchedMarket.id,
    marketName: matchedMarket.name,
    min_price: Math.round(minPrice * 100) / 100,
    max_price: Math.round(maxPrice * 100) / 100,
    modal_price: Math.round(modalPrice * 100) / 100,
    unit,
    price_date: priceDate,
    source
  };
}

module.exports = {
  normalizeDate,
  matchCrop,
  matchMarket,
  normalizeRecord
};
