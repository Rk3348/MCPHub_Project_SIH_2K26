const dbService = require("./databaseService");
const analyticsService = require("./priceAnalyticsService");
const predictionService = require("./pricePredictionService");
const facilitiesService = require("./marketFacilitiesService");
const contactsService = require("./marketContactsService");
const reportModel = require("../models/reportModel");

class ReportService {
  async generateReportData(userId, { cropId, marketId, startDate, endDate, quantity, costs }) {
    const analytics = await analyticsService.getAnalytics(cropId, marketId);
    const prediction = await predictionService.getPrediction(cropId, marketId);
    const facilities = await facilitiesService.getFacilities(marketId);
    const contacts = await contactsService.getContacts(marketId);
    
    // Profit/Loss Calculation
    let profitLoss = null;
    if (quantity && analytics && analytics.currentPrice) {
      const grossRevenue = quantity * analytics.currentPrice;
      const totalCosts = (costs?.transportation || 0) + (costs?.other || 0);
      profitLoss = {
        quantity,
        grossRevenue,
        totalCosts,
        netReturn: grossRevenue - totalCosts
      };
    }

    return {
      analytics,
      prediction,
      facilities,
      contacts,
      profitLoss,
      reportDate: new Date()
    };
  }

  async saveReport(userId, data) {
    return await reportModel.create(userId, data);
  }

  async getReportHistory(userId) {
    return await reportModel.findAllByUser(userId);
  }

  async deleteReport(id) {
    return await reportModel.delete(id);
  }
}

module.exports = new ReportService();
