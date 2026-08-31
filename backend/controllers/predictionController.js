const analyticsService = require("../services/priceAnalyticsService");
const predictionService = require("../services/pricePredictionService");
const geminiService = require("../services/geminiService");

class PredictionController {
  async getAnalytics(req, res) {
    const { cropId, marketId } = req.params;
    try {
      const analytics = await analyticsService.getAnalytics(cropId, marketId);
      const prediction = await predictionService.getPrediction(cropId, marketId);
      
      if (!analytics) {
        return res.status(404).json({ success: false, error: "Data not found" });
      }

      res.json({
        ...analytics,
        ...prediction
      });
    } catch (err) {
      res.status(500).json({ success: false, error: err.message });
    }
  }

  async explainTrend(req, res) {
    const { cropId, marketId } = req.params;
    const { language } = req.body;

    try {
      const analytics = await analyticsService.getAnalytics(cropId, marketId);
      const prediction = await predictionService.getPrediction(cropId, marketId);
      
      const prompt = `
        Act as a helpful agriculture market expert. Explain the current price trend for this crop.
        Current Data: ${JSON.stringify(analytics)}
        Forecast Data: ${JSON.stringify(prediction)}
        Language: ${language || 'en'}
        Keep it farmer-friendly, concise, and professional.
      `;

      const explanation = await geminiService.generateResponse(prompt);
      res.json({ success: true, explanation });
    } catch (err) {
      res.status(500).json({ success: false, error: err.message });
    }
  }
}

module.exports = new PredictionController();
