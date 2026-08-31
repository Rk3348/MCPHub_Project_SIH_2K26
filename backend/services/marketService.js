const databaseService = require("./databaseService");

/**
 * Service handling agricultural business logic and calculations
 * Uses DatabaseService (PostgreSQL with graceful mock data fallback)
 */
class MarketService {
  /**
   * Retrieve all supported crops
   */
  async getAllCrops() {
    const result = await databaseService.getAllCrops();
    return result.data;
  }

  /**
   * Retrieve crop details by ID or Name
   */
  async getCropById(cropId) {
    const result = await databaseService.getCropById(cropId);
    return result ? result.data : null;
  }

  /**
   * Retrieve all markets
   */
  async getAllMarkets() {
    const result = await databaseService.getAllMarkets();
    return result.data;
  }

  /**
   * Retrieve market details by ID or Name
   */
  async getMarketById(marketId) {
    const result = await databaseService.getMarketById(marketId);
    return result ? result.data : null;
  }

  /**
   * Retrieve all current prices across mandis
   */
  async getAllPrices(filter = {}) {
    const result = await databaseService.getAllPrices(filter);
    return result.data;
  }

  /**
   * Retrieve prices for a specific crop across all APMC mandis
   */
  async getPricesByCrop(cropId) {
    const result = await databaseService.getPricesByCrop(cropId);
    return result ? result.data : null;
  }

  /**
   * Retrieve historical prices and trend time-series for a crop
   */
  async getPriceHistoryByCrop(cropId) {
    const result = await databaseService.getPriceHistory(cropId);
    return result ? result.data : null;
  }

  /**
   * Compute multi-market comparison and net realization after logistics
   */
  async getMarketComparison(cropId, originLocation = "Nashik Farmgate") {
    const result = await databaseService.getMarketComparison(cropId, originLocation);
    return result ? result.data : null;
  }
}

module.exports = new MarketService();
