const db = require("../config/database");
const cropModel = require("../models/cropModel");
const marketModel = require("../models/marketModel");
const priceModel = require("../models/priceModel");
const userModel = require("../models/userModel");
const alertModel = require("../models/alertModel");
const notificationModel = require("../models/notificationModel");
const mockData = require("../data/mockData");

/**
 * High-reliability database service layer with in-memory fallback
 */
class DatabaseService {
  /**
   * Check connection status
   */
  async getHealthStatus() {
    return await db.checkConnection();
  }

  async findUserById(id) {
    return await userModel.findById(id);
  }

  async updateProfile(id, profile) {
    return await userModel.updateProfile(id, profile);
  }

  async addFavoriteCrop(userId, cropId) {
    return await userModel.addFavoriteCrop(userId, cropId);
  }

  async removeFavoriteCrop(userId, cropId) {
    return await userModel.removeFavoriteCrop(userId, cropId);
  }

  async getFavoriteCrops(userId) {
    return await userModel.getFavoriteCrops(userId);
  }

  async addPreferredMarket(userId, marketId) {
    return await userModel.addPreferredMarket(userId, marketId);
  }

  async removePreferredMarket(userId, marketId) {
    return await userModel.removePreferredMarket(userId, marketId);
  }

  async getPreferredMarkets(userId) {
    return await userModel.getPreferredMarkets(userId);
  }

  /**
   * Retrieve all crops with fallback
   */
  async getAllCrops() {
    try {
      const crops = await cropModel.findAll();
      if (crops && crops.length > 0) {
        return { source: "database", data: crops };
      }
    } catch (err) {
      console.warn("[DatabaseService] DB query failed or unconfigured for crops, using mock data:", err.message);
    }
    return { source: "mock", data: mockData.crops };
  }

  /**
   * Retrieve single crop by ID or Name with fallback
   */
  async getCropById(cropId) {
    try {
      const crop = await cropModel.findById(cropId);
      if (crop) {
        return { source: "database", data: crop };
      }
    } catch (err) {
      console.warn("[DatabaseService] DB query failed for getCropById, using mock data:", err.message);
    }

    const normalized = cropId.toLowerCase().trim();
    const mockCrop = mockData.crops.find(
      (c) => c.id.toLowerCase() === normalized || c.name.toLowerCase() === normalized
    );
    return mockCrop ? { source: "mock", data: mockCrop } : null;
  }

  /**
   * Retrieve all markets with fallback
   */
  async getAllMarkets() {
    try {
      const markets = await marketModel.findAll();
      if (markets && markets.length > 0) {
        return { source: "database", data: markets };
      }
    } catch (err) {
      console.warn("[DatabaseService] DB query failed for markets, using mock data:", err.message);
    }
    return { source: "mock", data: mockData.markets };
  }

  /**
   * Retrieve single market by ID or Name with fallback
   */
  async getMarketById(marketId) {
    try {
      const market = await marketModel.findById(marketId);
      if (market) {
        return { source: "database", data: market };
      }
    } catch (err) {
      console.warn("[DatabaseService] DB query failed for getMarketById, using mock data:", err.message);
    }

    const normalized = marketId.toLowerCase().trim();
    const mockMarket = mockData.markets.find(
      (m) => m.id.toLowerCase() === normalized || m.name.toLowerCase().includes(normalized)
    );
    return mockMarket ? { source: "mock", data: mockMarket } : null;
  }

  /**
   * Retrieve all prices with fallback
   */
  async getAllPrices(filter = {}) {
    try {
      const prices = await priceModel.findAll(filter);
      if (prices && prices.length > 0) {
        return { source: "database", data: prices };
      }
    } catch (err) {
      console.warn("[DatabaseService] DB query failed for getAllPrices, using mock data:", err.message);
    }

    let result = [...mockData.prices];
    if (filter.marketId) {
      result = result.filter((p) => p.marketId.toLowerCase() === filter.marketId.toLowerCase());
    }
    if (filter.cropId) {
      result = result.filter((p) => p.cropId.toLowerCase() === filter.cropId.toLowerCase());
    }
    return { source: "mock", data: result };
  }

  /**
   * Retrieve prices by Crop ID with fallback
   */
  async getPricesByCrop(cropId) {
    const cropResult = await this.getCropById(cropId);
    if (!cropResult) return null;

    const crop = cropResult.data;

    try {
      const prices = await priceModel.findByCropId(crop.id);
      if (prices && prices.length > 0) {
        return {
          source: "database",
          data: {
            crop,
            prices,
            count: prices.length
          }
        };
      }
    } catch (err) {
      console.warn("[DatabaseService] DB query failed for getPricesByCrop, using mock data:", err.message);
    }

    const cropPrices = mockData.prices.filter(
      (p) => p.cropId.toLowerCase() === crop.id.toLowerCase()
    );

    return {
      source: "mock",
      data: {
        crop,
        prices: cropPrices,
        count: cropPrices.length
      }
    };
  }

  /**
   * Retrieve price history with fallback
   */
  async getPriceHistory(cropId) {
    const cropResult = await this.getCropById(cropId);
    if (!cropResult) return null;

    const crop = cropResult.data;

    try {
      const dbHistory = await priceModel.findHistoryByCropId(crop.id);
      if (dbHistory && dbHistory.length > 0) {
        const pricesList = dbHistory.map((h) => parseFloat(h.price));
        return {
          source: "database",
          data: {
            crop,
            unit: crop.standardUnit || crop.unit || "₹/Quintal",
            timeframe: "30D",
            statistics: {
              minPrice: Math.min(...pricesList),
              maxPrice: Math.max(...pricesList),
              averagePrice: Math.round(pricesList.reduce((a, b) => a + b, 0) / pricesList.length),
              dataPointsCount: dbHistory.length
            },
            history: dbHistory.map(h => ({
              date: h.date,
              price: parseFloat(h.price),
              marketName: h.marketName,
              source: h.source
            }))
          }
        };
      }
    } catch (err) {
      console.warn("[DatabaseService] DB query failed for getPriceHistory, using mock data:", err.message);
    }

    const history = mockData.priceHistory[crop.id] || [];
    const pricesList = history.map((h) => h.price);

    return {
      source: "mock",
      data: {
        crop,
        unit: crop.standardUnit || "₹/Quintal",
        timeframe: "30D",
        statistics: {
          minPrice: pricesList.length ? Math.min(...pricesList) : 0,
          maxPrice: pricesList.length ? Math.max(...pricesList) : 0,
          averagePrice: pricesList.length
            ? Math.round(pricesList.reduce((a, b) => a + b, 0) / pricesList.length)
            : 0,
          dataPointsCount: history.length
        },
        history
      }
    };
  }

  async getLatestPrice(cropId, marketId) {
    return await priceModel.findLatest(cropId, marketId);
  }

  async createAlert(userId, alertData) {
    return await alertModel.create(userId, alertData);
  }

  async getAlerts(userId) {
    return await alertModel.findAllByUser(userId);
  }

  async getAlert(id) {
    return await alertModel.findById(id);
  }

  async updateAlert(id, data) {
    return await alertModel.update(id, data);
  }

  async deleteAlert(id) {
    return await alertModel.delete(id);
  }

  async getActiveAlerts() {
    return await alertModel.findActive();
  }
  
  async markAlertTriggered(id) {
    const text = `UPDATE price_alerts SET triggered_at = CURRENT_TIMESTAMP WHERE id = $1`;
    await db.query(text, [id]);
  }

  async createNotification(notificationData) {
    return await notificationModel.create(notificationData);
  }

  async getNotifications(userId) {
    return await notificationModel.findAllByUser(userId);
  }

  async markNotificationRead(id) {
    return await notificationModel.markAsRead(id);
  }

  async markAllNotificationsRead(userId) {
    return await notificationModel.markAllAsRead(userId);
  }

  /**
   * Compute multi-market comparison and net realization
   */
  async getMarketComparison(cropId, originLocation = "Nashik Farmgate") {
    const pricesResult = await this.getPricesByCrop(cropId);
    if (!pricesResult) return null;

    const { crop, prices: cropPrices } = pricesResult.data;

    if (!cropPrices || cropPrices.length === 0) {
      return {
        source: pricesResult.source,
        data: {
          crop,
          comparison: [],
          recommendation: null
        }
      };
    }

    const allMarketsResult = await this.getAllMarkets();
    const allMarkets = allMarketsResult.data;

    const comparison = cropPrices.map((priceItem) => {
      const market = allMarkets.find(
        (m) => m.id === priceItem.marketId || m.id === priceItem.market_id
      ) || {
        name: priceItem.marketName,
        distanceKm: 45
      };

      const distanceKm = market.distanceKm || 50;
      const modalPrice = parseFloat(priceItem.modalPrice || priceItem.modal_price);
      const minPrice = parseFloat(priceItem.minPrice || priceItem.min_price);
      const maxPrice = parseFloat(priceItem.maxPrice || priceItem.max_price);

      // Estimated logistics calculation
      const estimatedTransportCostPerQtl = Math.round(distanceKm * 3.5 + 25);
      const netRealizationPerQtl = Math.round(modalPrice - estimatedTransportCostPerQtl);

      return {
        marketId: priceItem.marketId || priceItem.market_id,
        marketName: priceItem.marketName || market.name,
        distanceKm,
        modalPrice,
        minPrice,
        maxPrice,
        estimatedTransportCost: estimatedTransportCostPerQtl,
        netRealization: netRealizationPerQtl,
        unit: priceItem.unit || "₹/Quintal",
        arrivalTons: priceItem.arrivalTons || 800,
        trend: priceItem.trend || "STABLE"
      };
    });

    comparison.sort((a, b) => b.netRealization - a.netRealization);
    const bestOption = comparison[0];

    return {
      source: pricesResult.source,
      data: {
        crop,
        origin: originLocation,
        comparedMarketsCount: comparison.length,
        bestRecommendation: {
          marketName: bestOption.marketName,
          modalPrice: bestOption.modalPrice,
          estimatedTransportCost: bestOption.estimatedTransportCost,
          expectedNetPricePerQuintal: bestOption.netRealization,
          reason: `Provides highest net payout of ₹${bestOption.netRealization}/Qtl after deducting ₹${bestOption.estimatedTransportCost}/Qtl transport costs.`
        },
        comparison
      }
    };
  }
}

module.exports = new DatabaseService();
