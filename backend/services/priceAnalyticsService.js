const dbService = require("./databaseService");

class PriceAnalyticsService {
  /**
   * Calculate analytical metrics for a crop
   */
  async getAnalytics(cropId, marketId = null) {
    const historyResult = await dbService.getPriceHistory(cropId);
    if (!historyResult || !historyResult.data.history.length) {
      return null;
    }

    const { history, statistics } = historyResult.data;
    // Filter by market if marketId provided
    let filteredHistory = history;
    if (marketId) {
      filteredHistory = history.filter(h => h.marketId === marketId);
    }
    
    if (filteredHistory.length < 2) return { insufficient: true };

    // Sort chronologically
    filteredHistory.sort((a, b) => new Date(a.date) - new Date(b.date));

    const prices = filteredHistory.map(h => h.price);
    const currentPrice = prices[prices.length - 1];
    const previousPrice = prices[prices.length - 2];
    
    const change = currentPrice - previousPrice;
    const changePercent = (change / previousPrice) * 100;

    const recent7Days = filteredHistory.slice(-7).map(h => h.price);
    const recent30Days = filteredHistory.slice(-30).map(h => h.price);

    const avg7Day = Math.round(recent7Days.reduce((a, b) => a + b, 0) / recent7Days.length);
    const avg30Day = Math.round(recent30Days.reduce((a, b) => a + b, 0) / recent30Days.length);

    // Trend detection
    let trend = "stable";
    if (avg7Day > avg30Day * 1.05) trend = "increasing";
    else if (avg7Day < avg30Day * 0.95) trend = "decreasing";

    // Data quality/Confidence indicator
    let confidence = "low";
    if (filteredHistory.length >= 30) confidence = "high";
    else if (filteredHistory.length >= 10) confidence = "moderate";

    return {
      success: true,
      currentPrice,
      previousPrice,
      change,
      changePercent: parseFloat(changePercent.toFixed(2)),
      average7Day: avg7Day,
      average30Day: avg30Day,
      minimumPrice: statistics.minPrice,
      maximumPrice: statistics.maxPrice,
      trend,
      confidence,
      dataPoints: filteredHistory.length,
      history: filteredHistory
    };
  }
}

module.exports = new PriceAnalyticsService();
