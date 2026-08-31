const { Pool } = require("pg");
const dotenv = require("dotenv");

dotenv.config();

let pool = null;
let isDbConfigured = false;

if (process.env.DATABASE_URL && process.env.DATABASE_URL.trim() !== "") {
  isDbConfigured = true;
  pool = new Pool({
    connectionString: process.env.DATABASE_URL,
    ssl: process.env.NODE_ENV === "production" ? { rejectUnauthorized: false } : false,
    max: 10,
    idleTimeoutMillis: 30000,
    connectionTimeoutMillis: 5000,
  });

  pool.on("error", (err) => {
    console.error("[PostgreSQL Pool Error]", err.message);
  });
} else {
  console.log("[PostgreSQL] DATABASE_URL not set. Running with mock data fallback mode.");
}

/**
 * Execute parameterized query safely
 * @param {string} text - SQL query string
 * @param {Array} params - Array of parameter values
 */
const query = async (text, params = []) => {
  if (!pool) {
    throw new Error("DATABASE_NOT_CONFIGURED");
  }
  return pool.query(text, params);
};

/**
 * Test database connection without leaking sensitive credentials
 */
const checkConnection = async () => {
  if (!pool) {
    return {
      connected: false,
      configured: false,
      message: "DATABASE_URL is not configured. Active mode: In-memory fallback."
    };
  }

  try {
    const res = await pool.query("SELECT NOW() as current_time, current_database() as db_name");
    return {
      connected: true,
      configured: true,
      database: res.rows[0].db_name,
      serverTime: res.rows[0].current_time
    };
  } catch (err) {
    return {
      connected: false,
      configured: true,
      message: "Database connection failed. Falling back to mock data."
    };
  }
};

module.exports = {
  pool,
  query,
  checkConnection,
  isDbConfigured: () => isDbConfigured
};
