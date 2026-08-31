-- ==========================================================
-- MCPHub PostgreSQL Database Schema
-- AI-Based Crop Price & Market Intelligence Platform
-- ==========================================================

-- Clean up existing tables if resetting schema
DROP TABLE IF EXISTS ai_queries CASCADE;
DROP TABLE IF EXISTS price_history CASCADE;
DROP TABLE IF EXISTS prices CASCADE;
DROP TABLE IF EXISTS markets CASCADE;
DROP TABLE IF EXISTS crops CASCADE;
DROP TABLE IF EXISTS users CASCADE;

-- 1. USERS TABLE
CREATE TABLE IF NOT EXISTS users (
    id VARCHAR(64) PRIMARY KEY,
    name VARCHAR(120) NOT NULL,
    email VARCHAR(180) UNIQUE NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    profile_picture_url VARCHAR(255),
    language VARCHAR(20) DEFAULT 'English',
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

-- 2. CROPS TABLE
CREATE TABLE IF NOT EXISTS crops (
    id VARCHAR(64) PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    name_hi VARCHAR(100),
    name_mr VARCHAR(100),
    category VARCHAR(60) NOT NULL,
    unit VARCHAR(30) DEFAULT '₹/Quintal',
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

-- 3. MARKETS (APMC MANDIS) TABLE
CREATE TABLE IF NOT EXISTS markets (
    id VARCHAR(64) PRIMARY KEY,
    name VARCHAR(120) NOT NULL,
    district VARCHAR(100) NOT NULL,
    state VARCHAR(100) NOT NULL DEFAULT 'Maharashtra',
    latitude DECIMAL(10, 7),
    longitude DECIMAL(10, 7),
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

-- 4. PRICES TABLE
CREATE TABLE IF NOT EXISTS prices (
    id VARCHAR(64) PRIMARY KEY,
    crop_id VARCHAR(64) NOT NULL REFERENCES crops(id) ON DELETE CASCADE,
    market_id VARCHAR(64) NOT NULL REFERENCES markets(id) ON DELETE CASCADE,
    min_price NUMERIC(10, 2) NOT NULL CHECK (min_price >= 0),
    max_price NUMERIC(10, 2) NOT NULL CHECK (max_price >= min_price),
    modal_price NUMERIC(10, 2) NOT NULL CHECK (modal_price >= 0),
    unit VARCHAR(30) DEFAULT '₹/Quintal',
    price_date DATE NOT NULL DEFAULT CURRENT_DATE,
    source VARCHAR(120) DEFAULT 'Agmarknet / e-NAM',
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

-- 5. PRICE HISTORY TABLE
CREATE TABLE IF NOT EXISTS price_history (
    id VARCHAR(64) PRIMARY KEY,
    crop_id VARCHAR(64) NOT NULL REFERENCES crops(id) ON DELETE CASCADE,
    market_id VARCHAR(64) NOT NULL REFERENCES markets(id) ON DELETE CASCADE,
    price NUMERIC(10, 2) NOT NULL CHECK (price >= 0),
    price_date DATE NOT NULL,
    source VARCHAR(120) DEFAULT 'Agmarknet Live Feed',
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

-- 6. AI QUERIES TABLE
CREATE TABLE IF NOT EXISTS ai_queries (
    id VARCHAR(64) PRIMARY KEY,
    user_id VARCHAR(64) REFERENCES users(id) ON DELETE SET NULL,
    question TEXT NOT NULL,
    answer TEXT NOT NULL,
    language VARCHAR(20) DEFAULT 'English',
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

-- 7. USER FAVORITE CROPS
CREATE TABLE IF NOT EXISTS user_favorite_crops (
    id VARCHAR(64) PRIMARY KEY,
    user_id VARCHAR(64) NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    crop_id VARCHAR(64) NOT NULL REFERENCES crops(id) ON DELETE CASCADE,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    UNIQUE(user_id, crop_id)
);

-- 8. USER PREFERRED MARKETS
CREATE TABLE IF NOT EXISTS user_preferred_markets (
    id VARCHAR(64) PRIMARY KEY,
    user_id VARCHAR(64) NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    market_id VARCHAR(64) NOT NULL REFERENCES markets(id) ON DELETE CASCADE,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    UNIQUE(user_id, market_id)
);

-- 9. PRICE ALERTS
CREATE TABLE IF NOT EXISTS price_alerts (
    id VARCHAR(64) PRIMARY KEY,
    user_id VARCHAR(64) NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    crop_id VARCHAR(64) NOT NULL REFERENCES crops(id) ON DELETE CASCADE,
    market_id VARCHAR(64) NOT NULL REFERENCES markets(id) ON DELETE CASCADE,
    target_price NUMERIC(10, 2) NOT NULL CHECK (target_price > 0),
    condition VARCHAR(30) NOT NULL CHECK (condition IN ('reaches_or_above', 'falls_to_or_below')),
    is_active BOOLEAN DEFAULT TRUE,
    triggered_at TIMESTAMP WITH TIME ZONE,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

-- 10. NOTIFICATIONS
CREATE TABLE IF NOT EXISTS notifications (
    id VARCHAR(64) PRIMARY KEY,
    user_id VARCHAR(64) NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    type VARCHAR(50) NOT NULL,
    title VARCHAR(255) NOT NULL,
    message TEXT NOT NULL,
    crop_id VARCHAR(64) REFERENCES crops(id) ON DELETE SET NULL,
    market_id VARCHAR(64) REFERENCES markets(id) ON DELETE SET NULL,
    is_read BOOLEAN DEFAULT FALSE,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

-- 11. MARKET FACILITIES
CREATE TABLE IF NOT EXISTS market_facilities (
    id VARCHAR(64) PRIMARY KEY,
    market_id VARCHAR(64) NOT NULL REFERENCES markets(id) ON DELETE CASCADE,
    vehicle_parking_available BOOLEAN DEFAULT FALSE,
    available_slots INTEGER,
    total_capacity INTEGER,
    current_occupancy INTEGER,
    market_status VARCHAR(50),
    last_updated_at TIMESTAMP WITH TIME ZONE,
    UNIQUE(market_id)
);

-- 12. MARKET CONTACTS
CREATE TABLE IF NOT EXISTS market_contacts (
    id VARCHAR(64) PRIMARY KEY,
    market_id VARCHAR(64) NOT NULL REFERENCES markets(id) ON DELETE CASCADE,
    name VARCHAR(120) NOT NULL,
    designation VARCHAR(120),
    phone VARCHAR(20),
    alternate_phone VARCHAR(20),
    email VARCHAR(180),
    information TEXT,
    verified_at TIMESTAMP WITH TIME ZONE,
    source VARCHAR(120),
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

-- 13. MARKET REPORTS
CREATE TABLE IF NOT EXISTS market_reports (
    id VARCHAR(64) PRIMARY KEY,
    user_id VARCHAR(64) NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    crop_id VARCHAR(64) NOT NULL REFERENCES crops(id) ON DELETE CASCADE,
    market_id VARCHAR(64) NOT NULL REFERENCES markets(id) ON DELETE CASCADE,
    report_date TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    date_range_start DATE,
    date_range_end DATE,
    report_metadata JSONB,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

-- ==========================================================
-- INDEXES FOR HIGH-PERFORMANCE QUERYING
-- ==========================================================

-- Index on Users
CREATE INDEX IF NOT EXISTS idx_users_email ON users(email);

-- Index on Crops
CREATE INDEX IF NOT EXISTS idx_crops_name ON crops(name);
CREATE INDEX IF NOT EXISTS idx_crops_category ON crops(category);

-- Index on Markets
CREATE INDEX IF NOT EXISTS idx_markets_state_district ON markets(state, district);

-- Indexes on Prices (Mandi lookups & Crop lookups)
CREATE INDEX IF NOT EXISTS idx_prices_crop_id ON prices(crop_id);
CREATE INDEX IF NOT EXISTS idx_prices_market_id ON prices(market_id);
CREATE INDEX IF NOT EXISTS idx_prices_date ON prices(price_date DESC);
CREATE INDEX IF NOT EXISTS idx_prices_crop_market ON prices(crop_id, market_id);

-- Indexes on Price History (Time-series trend lookups)
CREATE INDEX IF NOT EXISTS idx_history_crop_date ON price_history(crop_id, price_date ASC);
CREATE INDEX IF NOT EXISTS idx_history_market_crop ON price_history(market_id, crop_id);

-- Index on AI Queries
CREATE INDEX IF NOT EXISTS idx_ai_queries_user ON ai_queries(user_id);
