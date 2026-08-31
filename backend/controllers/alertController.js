const dbService = require("../services/databaseService");

class AlertController {
  async createAlert(req, res) {
    try {
      const alert = await dbService.createAlert(req.user.id, req.body);
      res.status(201).json({ success: true, alert });
    } catch (err) {
      res.status(500).json({ success: false, error: err.message });
    }
  }

  async getAlerts(req, res) {
    try {
      const alerts = await dbService.getAlerts(req.user.id);
      res.json({ success: true, alerts });
    } catch (err) {
      res.status(500).json({ success: false, error: err.message });
    }
  }

  async updateAlert(req, res) {
    try {
      const alert = await dbService.getAlert(req.params.id);
      if (!alert || alert.user_id !== req.user.id) {
        return res.status(403).json({ success: false, error: "Unauthorized" });
      }
      const updated = await dbService.updateAlert(req.params.id, req.body);
      res.json({ success: true, alert: updated });
    } catch (err) {
      res.status(500).json({ success: false, error: err.message });
    }
  }

  async deleteAlert(req, res) {
    try {
      const alert = await dbService.getAlert(req.params.id);
      if (!alert || alert.user_id !== req.user.id) {
        return res.status(403).json({ success: false, error: "Unauthorized" });
      }
      await dbService.deleteAlert(req.params.id);
      res.json({ success: true });
    } catch (err) {
      res.status(500).json({ success: false, error: err.message });
    }
  }

  async getNotifications(req, res) {
    try {
      const notifications = await dbService.getNotifications(req.user.id);
      res.json({ success: true, notifications });
    } catch (err) {
      res.status(500).json({ success: false, error: err.message });
    }
  }

  async markNotificationRead(req, res) {
    try {
      await dbService.markNotificationRead(req.params.id);
      res.json({ success: true });
    } catch (err) {
      res.status(500).json({ success: false, error: err.message });
    }
  }
}

module.exports = new AlertController();
