const db = require("../config/database");

class PriceModel {
  /**
   * Find current prices with joined crop and market details
   */
  async findAll(filter = {}) {
    let text = `
      SELECT 
        p.id,
        p.crop_id AS "cropId",
        c.name AS "cropName",
        p.market_id AS "marketId",
        m.name AS "marketName",
        p.min_price AS "minPrice",
        p.max_price AS "maxPrice",
        p.modal_price AS "modalPrice",
        p.unit,
        p.price_date AS "date",
        p.source,
        p.created_at AS "createdAt"
      FROM prices p
      JOIN crops c ON p.crop_id = c.id
      JOIN markets m ON p.market_id = m.id
      WHERE 1=1
    `;

    const params = [];

    if (filter.cropId) {
      params.push(filter.cropId);
      text += ` AND (LOWER(p.crop_id) = LOWER($${params.length}) OR LOWER(c.name) = LOWER($${params.length}))`;
    }

    if (filter.marketId) {
      params.push(filter.marketId);
      text += ` AND (LOWER(p.market_id) = LOWER($${params.length}) OR LOWER(m.name) LIKE LOWER($${params.length}))`;
    }

    text += ` ORDER BY p.modal_price DESC`;

    const res = await db.query(text, params);
    return res.rows;
  }

  /**
   * Find prices by crop ID
   */
  async findByCropId(cropId) {
    const text = `
      SELECT 
        p.id,
        p.crop_id AS "cropId",
        c.name AS "cropName",
        p.market_id AS "marketId",
        m.name AS "marketName",
        p.min_price AS "minPrice",
        p.max_price AS "maxPrice",
        p.modal_price AS "modalPrice",
        p.unit,
        p.price_date AS "date",
        p.source,
        p.created_at AS "createdAt"
      FROM prices p
      JOIN crops c ON p.crop_id = c.id
      JOIN markets m ON p.market_id = m.id
      WHERE LOWER(p.crop_id) = LOWER($1) OR LOWER(c.name) = LOWER($1)
      ORDER BY p.modal_price DESC
    `;
    const res = await db.query(text, [cropId]);
    return res.rows;
  }

  /**
   * Find historical price time-series by crop ID
   */
  async findHistoryByCropId(cropId) {
    const text = `
      SELECT 
        h.id,
        h.crop_id AS "cropId",
        c.name AS "cropName",
        h.market_id AS "marketId",
        m.name AS "marketName",
        h.price,
        h.price_date AS "date",
        h.source,
        h.created_at AS "createdAt"
      FROM price_history h
      JOIN crops c ON h.crop_id = c.id
      JOIN markets m ON h.market_id = m.id
      WHERE LOWER(h.crop_id) = LOWER($1) OR LOWER(c.name) = LOWER($1)
      ORDER BY h.price_date ASC
    `;
    const res = await db.query(text, [cropId]);
    return res.rows;
  }

  /**
   * Upsert current price record into database
   */
  async upsertPrice(record) {
    const text = `
      INSERT INTO prices (id, crop_id, market_id, min_price, max_price, modal_price, unit, price_date, source)
      VALUES ($1, $2, $3, $4, $5, $6, $7, $8, $9)
      ON CONFLICT (id) DO UPDATE SET
        min_price = EXCLUDED.min_price,
        max_price = EXCLUDED.max_price,
        modal_price = EXCLUDED.modal_price,
        unit = EXCLUDED.unit,
        price_date = EXCLUDED.price_date,
        source = EXCLUDED.source,
        created_at = CURRENT_TIMESTAMP
      RETURNING id
    `;
    const params = [
      record.id,
      record.crop_id,
      record.market_id,
      record.min_price,
      record.max_price,
      record.modal_price,
      record.unit || "₹/Quintal",
      record.price_date,
      record.source || "Agmarknet / e-NAM"
    ];
    const res = await db.query(text, params);
    return res.rows[0];
  }

  /**
   * Insert or update historical price record
   */
  async insertPriceHistory(record) {
    const text = `
      INSERT INTO price_history (id, crop_id, market_id, price, price_date, source)
      VALUES ($1, $2, $3, $4, $5, $6)
      ON CONFLICT (id) DO UPDATE SET
        price = EXCLUDED.price,
        source = EXCLUDED.source
      RETURNING id
    `;
    const params = [
      record.historyId || record.id,
      record.crop_id,
      record.market_id,
      record.modal_price || record.price,
      record.price_date,
      record.source || "Agmarknet Live Feed"
    ];
    const res = await db.query(text, params);
    return res.rows[0];
  }
}

module.exports = new PriceModel();
