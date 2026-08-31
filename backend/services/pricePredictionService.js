const analyticsService = require("./priceAnalyticsService");

class PricePredictionService {
  /**
   * Simple linear regression forecasting
   */
  async getPrediction(cropId, marketId = null) {
    const analytics = await analyticsService.getAnalytics(cropId, marketId);
    
    if (!analytics || analytics.insufficient || analytics.dataPoints < 7) {
      return { isForecast: false, reason: "Insufficient historical data" };
    }

    const { history } = analytics;
    
    // Use last 14 days for prediction (enough data points)
    const data = history.slice(-14).map((h, i) => ({ x: i, y: h.price }));
    
    const n = data.length;
    let sumX = 0, sumY = 0, sumXY = 0, sumXX = 0;
    
    for (const point of data) {
      sumX += point.x;
      sumY += point.y;
      sumXY += point.x * point.y;
      sumXX += point.x * point.x;
    }
    
    const slope = (n * sumXY - sumX * sumY) / (n * sumXX - sumX * sumX);
    const intercept = (sumY - slope * sumX) / n;
    
    // Predict for 7 days ahead
    const horizon = 7;
    const futureX = n + horizon;
    const prediction = slope * futureX + intercept;
    
    return {
      isForecast: true,
      value: Math.round(prediction),
      lowerBound: Math.round(prediction * 0.98),
      upperBound: Math.round(prediction * 1.02),
      horizonDays: horizon
    };
  }
}

module.exports = new PricePredictionService();
