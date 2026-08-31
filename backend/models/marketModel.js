const db = require("../config/database");

class MarketModel {
  /**
   * Get all markets
   */
  async findAll() {
    const text = `
      SELECT 
        id, 
        name, 
        district, 
        state, 
        latitude, 
        longitude, 
        created_at AS "createdAt"
      FROM markets
      ORDER BY name ASC
    `;
    const res = await db.query(text);
    return res.rows;
  }

  /**
   * Find market by ID or Name
   */
  async findById(idOrName) {
    const text = `
      SELECT 
        id, 
        name, 
        district, 
        state, 
        latitude, 
        longitude, 
        created_at AS "createdAt"
      FROM markets
      WHERE LOWER(id) = LOWER($1) OR LOWER(name) LIKE LOWER($2)
      LIMIT 1
    `;
    const res = await db.query(text, [idOrName, `%${idOrName}%`]);
    return res.rows[0] || null;
  }
}

module.exports = new MarketModel();
