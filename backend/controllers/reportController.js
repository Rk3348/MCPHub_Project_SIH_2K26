const reportService = require("../services/reportService");
const geminiService = require("../services/geminiService");

class ReportController {
  async generateReport(req, res) {
    try {
      const data = await reportService.generateReportData(req.user.id, req.body);
      const summaryPrompt = `
        Act as an agriculture market expert. Provide a concise, farmer-friendly summary of this market intelligence report.
        Report Data: ${JSON.stringify(data)}
        Language: ${req.user.language || 'en'}
      `;
      const aiSummary = await geminiService.generateResponse(summaryPrompt);
      
      const report = { ...data, aiSummary };
      
      // Save report to history
      await reportService.saveReport(req.user.id, {
        cropId: req.body.cropId,
        marketId: req.body.marketId,
        startDate: req.body.startDate,
        endDate: req.body.endDate,
        metadata: report
      });

      res.json({ success: true, report });
    } catch (err) {
      res.status(500).json({ success: false, error: err.message });
    }
  }

  async getHistory(req, res) {
    try {
      const reports = await reportService.getReportHistory(req.user.id);
      res.json({ success: true, reports });
    } catch (err) {
      res.status(500).json({ success: false, error: err.message });
    }
  }
}

module.exports = new ReportController();
