const db = require("../config/database");

class AlertModel {
  async create(userId, { cropId, marketId, targetPrice, condition }) {
    const text = `
      INSERT INTO price_alerts (id, user_id, crop_id, market_id, target_price, condition)
      VALUES ($1, $2, $3, $4, $5, $6)
      RETURNING *
    `;
    const res = await db.query(text, [require("crypto").randomUUID(), userId, cropId, marketId, targetPrice, condition]);
    return res.rows[0];
  }

  async findAllByUser(userId) {
    const text = `SELECT * FROM price_alerts WHERE user_id = $1 ORDER BY created_at DESC`;
    const res = await db.query(text, [userId]);
    return res.rows;
  }

  async findById(id) {
    const text = `SELECT * FROM price_alerts WHERE id = $1`;
    const res = await db.query(text, [id]);
    return res.rows[0];
  }

  async update(id, data) {
    const { targetPrice, condition, isActive } = data;
    const text = `
      UPDATE price_alerts
      SET target_price = $1, condition = $2, is_active = $3, updated_at = CURRENT_TIMESTAMP
      WHERE id = $4
      RETURNING *
    `;
    const res = await db.query(text, [targetPrice, condition, isActive, id]);
    return res.rows[0];
  }

  async delete(id) {
    const text = `DELETE FROM price_alerts WHERE id = $1`;
    await db.query(text, [id]);
    return true;
  }
  
  async findActive() {
    const text = `SELECT * FROM price_alerts WHERE is_active = TRUE`;
    const res = await db.query(text);
    return res.rows;
  }
}

module.exports = new AlertModel();
