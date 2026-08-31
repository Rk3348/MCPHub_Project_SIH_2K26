const db = require("../config/database");

class UserModel {
  /**
   * Find user by ID
   */
  async findById(id) {
    const text = `
      SELECT id, name, email, language, created_at AS "createdAt"
      FROM users
      WHERE id = $1
      LIMIT 1
    `;
    const res = await db.query(text, [id]);
    return res.rows[0] || null;
  }

  /**
   * Find user by Email
   */
  async findByEmail(email) {
    const text = `
      SELECT id, name, email, password_hash, language, created_at AS "createdAt"
      FROM users
      WHERE LOWER(email) = LOWER($1)
      LIMIT 1
    `;
    const res = await db.query(text, [email]);
    return res.rows[0] || null;
  }

  /**
   * Create new user record
   */
  async create({ id, name, email, passwordHash, language = "English" }) {
    const text = `
      INSERT INTO users (id, name, email, password_hash, language)
      VALUES ($1, $2, $3, $4, $5)
      RETURNING id, name, email, language, created_at AS "createdAt"
    `;
    const res = await db.query(text, [id, name, email, passwordHash, language]);
    return res.rows[0];
  }

  /**
   * Update user profile
   */
  async updateProfile(id, { name, language }) {
    const text = `
      UPDATE users 
      SET name = $1, language = $2, updated_at = CURRENT_TIMESTAMP
      WHERE id = $3
      RETURNING id, name, email, language
    `;
    const res = await db.query(text, [name, language, id]);
    return res.rows[0];
  }

  /**
   * Favorite Crops
   */
  async addFavoriteCrop(userId, cropId) {
    const text = `
      INSERT INTO user_favorite_crops (id, user_id, crop_id)
      VALUES ($1, $2, $3)
      ON CONFLICT (user_id, crop_id) DO NOTHING
      RETURNING crop_id
    `;
    const res = await db.query(text, [require("crypto").randomUUID(), userId, cropId]);
    return res.rows[0];
  }

  async removeFavoriteCrop(userId, cropId) {
    const text = `
      DELETE FROM user_favorite_crops
      WHERE user_id = $1 AND crop_id = $2
    `;
    await db.query(text, [userId, cropId]);
    return true;
  }

  async getFavoriteCrops(userId) {
    const text = `
      SELECT crop_id FROM user_favorite_crops WHERE user_id = $1
    `;
    const res = await db.query(text, [userId]);
    return res.rows.map(r => r.crop_id);
  }

  /**
   * Preferred Markets
   */
  async addPreferredMarket(userId, marketId) {
    const text = `
      INSERT INTO user_preferred_markets (id, user_id, market_id)
      VALUES ($1, $2, $3)
      ON CONFLICT (user_id, market_id) DO NOTHING
      RETURNING market_id
    `;
    const res = await db.query(text, [require("crypto").randomUUID(), userId, marketId]);
    return res.rows[0];
  }

  async removePreferredMarket(userId, marketId) {
    const text = `
      DELETE FROM user_preferred_markets
      WHERE user_id = $1 AND market_id = $2
    `;
    await db.query(text, [userId, marketId]);
    return true;
  }

  async getPreferredMarkets(userId) {
    const text = `
      SELECT market_id FROM user_preferred_markets WHERE user_id = $1
    `;
    const res = await db.query(text, [userId]);
    return res.rows.map(r => r.market_id);
  }
}

module.exports = new UserModel();
