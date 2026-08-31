const db = require("../config/database");

class MarketFacilitiesService {
  async getFacilities(marketId) {
    const text = `SELECT * FROM market_facilities WHERE market_id = $1`;
    const res = await db.query(text, [marketId]);
    return res.rows[0];
  }
}

module.exports = new MarketFacilitiesService();
