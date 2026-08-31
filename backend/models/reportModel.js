const db = require("../config/database");

class ReportModel {
  async create(userId, data) {
    const text = `
      INSERT INTO market_reports (id, user_id, crop_id, market_id, date_range_start, date_range_end, report_metadata)
      VALUES ($1, $2, $3, $4, $5, $6, $7)
      RETURNING *
    `;
    const res = await db.query(text, [require("crypto").randomUUID(), userId, data.cropId, data.marketId, data.startDate, data.endDate, JSON.stringify(data.metadata)]);
    return res.rows[0];
  }

  async findAllByUser(userId) {
    const text = `SELECT * FROM market_reports WHERE user_id = $1 ORDER BY report_date DESC`;
    const res = await db.query(text, [userId]);
    return res.rows;
  }

  async delete(id) {
    const text = `DELETE FROM market_reports WHERE id = $1`;
    await db.query(text, [id]);
    return true;
  }
}

module.exports = new ReportModel();
