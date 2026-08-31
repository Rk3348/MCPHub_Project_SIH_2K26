const db = require("../config/database");

class MarketContactsService {
  async getContacts(marketId) {
    const text = `SELECT * FROM market_contacts WHERE market_id = $1`;
    const res = await db.query(text, [marketId]);
    return res.rows;
  }
}

module.exports = new MarketContactsService();
