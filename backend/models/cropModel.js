const db = require("../config/database");

class CropModel {
  /**
   * Get all crops
   */
  async findAll() {
    const text = `
      SELECT 
        id, 
        name, 
        name_hi AS "hindiName", 
        name_mr AS "marathiName", 
        category, 
        unit AS "standardUnit", 
        created_at AS "createdAt"
      FROM crops
      ORDER BY name ASC
    `;
    const res = await db.query(text);
    return res.rows;
  }

  /**
   * Find crop by ID or Name
   */
  async findById(idOrName) {
    const text = `
      SELECT 
        id, 
        name, 
        name_hi AS "hindiName", 
        name_mr AS "marathiName", 
        category, 
        unit AS "standardUnit", 
        created_at AS "createdAt"
      FROM crops
      WHERE LOWER(id) = LOWER($1) OR LOWER(name) = LOWER($1)
      LIMIT 1
    `;
    const res = await db.query(text, [idOrName]);
    return res.rows[0] || null;
  }
}

module.exports = new CropModel();
