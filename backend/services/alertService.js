const dbService = require("./databaseService");

class AlertService {
  async checkAlerts() {
    const alerts = await dbService.getActiveAlerts();
    
    for (const alert of alerts) {
      const latestPrice = await dbService.getLatestPrice(alert.crop_id, alert.market_id);
      
      if (!latestPrice) continue;
      
      const currentPrice = parseFloat(latestPrice.modal_price);
      const targetPrice = parseFloat(alert.target_price);
      
      let triggered = false;
      if (alert.condition === 'reaches_or_above' && currentPrice >= targetPrice) {
        triggered = true;
      } else if (alert.condition === 'falls_to_or_below' && currentPrice <= targetPrice) {
        triggered = true;
      }
      
      if (triggered) {
        // Avoid duplicate notifications in short time
        if (alert.triggered_at) {
          const lastTriggered = new Date(alert.triggered_at);
          const now = new Date();
          // Only trigger once per 24h
          if (now - lastTriggered < 24 * 60 * 60 * 1000) continue;
        }

        await dbService.createNotification({
          userId: alert.user_id,
          type: 'PRICE_ALERT',
          title: 'Price Alert',
          message: `Price in ${alert.market_id} reached ₹${currentPrice}. Target: ₹${targetPrice}`,
          cropId: alert.crop_id,
          marketId: alert.market_id
        });
        
        await dbService.markAlertTriggered(alert.id);
      }
    }
  }
}

module.exports = new AlertService();
