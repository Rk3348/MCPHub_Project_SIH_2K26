const db = require("../config/database");

class NotificationModel {
  async create({ userId, type, title, message, cropId, marketId }) {
    const text = `
      INSERT INTO notifications (id, user_id, type, title, message, crop_id, market_id)
      VALUES ($1, $2, $3, $4, $5, $6, $7)
      RETURNING *
    `;
    const res = await db.query(text, [require("crypto").randomUUID(), userId, type, title, message, cropId, marketId]);
    return res.rows[0];
  }

  async findAllByUser(userId) {
    const text = `SELECT * FROM notifications WHERE user_id = $1 ORDER BY created_at DESC`;
    const res = await db.query(text, [userId]);
    return res.rows;
  }

  async markAsRead(id) {
    const text = `UPDATE notifications SET is_read = TRUE WHERE id = $1`;
    await db.query(text, [id]);
    return true;
  }

  async markAllAsRead(userId) {
    const text = `UPDATE notifications SET is_read = TRUE WHERE user_id = $1`;
    await db.query(text, [userId]);
    return true;
  }
}

module.exports = new NotificationModel();
