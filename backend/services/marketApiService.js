const dotenv = require("dotenv");
const { normalizeRecord } = require("../utils/normalizeMarketData");
const cropModel = require("../models/cropModel");
const marketModel = require("../models/marketModel");
const priceModel = require("../models/priceModel");
const mockData = require("../data/mockData");
const { isDbConfigured } = require("../config/database");

dotenv.config();

// Official Open Government Data (OGD) / AGMARKNET API resource identifier
const DEFAULT_API_URL = "https://api.data.gov.in/resource/9ef84268-d588-465a-a308-a864a43d0070";
const SOURCE_LABEL = "AGMARKNET / OGD India (data.gov.in)";

class MarketApiService {
  constructor() {
    this.apiUrl = process.env.MARKET_API_URL || DEFAULT_API_URL;
    this.lastSyncTime = null;
    this.lastSyncResult = null;
  }

  /**
   * Check if external market API is configured with credentials
   */
  isConfigured() {
    const key = process.env.MARKET_API_KEY;
    return Boolean(key && key.trim().length > 0);
  }

  /**
   * Fetch live daily agricultural prices from Data.gov.in AGMARKNET API
   * @param {Object} options - Query options (state, limit, offset)
   */
  async fetchExternalMarketData(options = {}) {
    const apiKey = process.env.MARKET_API_KEY;

    if (!apiKey || apiKey.trim() === "") {
      const error = new Error("MARKET_API_KEY is not configured in backend environment.");
      error.code = "API_KEY_MISSING";
      throw error;
    }

    const state = options.state || "Maharashtra";
    const limit = options.limit || 100;
    const offset = options.offset || 0;

    // Construct URL with official OGD parameters
    const url = new URL(this.apiUrl);
    url.searchParams.set("api-key", apiKey.trim());
    url.searchParams.set("format", "json");
    url.searchParams.set("offset", String(offset));
    url.searchParams.set("limit", String(limit));
    url.searchParams.set("filters[state]", state);

    console.log(`[MarketApiService] Requesting data from ${this.apiUrl} for state: ${state}`);

    // Request with 15-second timeout
    const controller = new AbortController();
    const timeoutId = setTimeout(() => controller.abort(), 15000);

    try {
      const response = await fetch(url.toString(), {
        method: "GET",
        headers: {
          Accept: "application/json",
          "User-Agent": "MCPHub-MarketIntelligence/1.0"
        },
        signal: controller.signal
      });

      clearTimeout(timeoutId);

      if (!response.ok) {
        let errBody = "";
        try {
          errBody = await response.text();
        } catch (_) {}

        if (response.status === 401 || response.status === 403) {
          const err = new Error("Invalid or unauthorized data.gov.in API key.");
          err.code = "AUTH_FAILED";
          err.status = response.status;
          throw err;
        }

        if (response.status === 429) {
          const err = new Error("data.gov.in API rate limit exceeded. Please retry later.");
          err.code = "RATE_LIMITED";
          err.status = 429;
          throw err;
        }

        const err = new Error(`External API responded with status ${response.status}: ${errBody.substring(0, 150)}`);
        err.code = "UPSTREAM_ERROR";
        err.status = response.status;
        throw err;
      }

      const json = await response.json();
      return json;
    } catch (err) {
      clearTimeout(timeoutId);
      if (err.name === "AbortError") {
        const timeoutErr = new Error("External market API request timed out after 15 seconds.");
        timeoutErr.code = "TIMEOUT";
        throw timeoutErr;
      }
      throw err;
    }
  }

  /**
   * Synchronize prices:
   * Fetch -> Validate -> Normalize -> Match -> Store in PostgreSQL (or Mock Fallback)
   * @param {Object} options - Sync parameters
   */
  async syncPrices(options = {}) {
    const timestamp = new Date().toISOString();

    // Verify API key configuration
    if (!this.isConfigured()) {
      const fallbackResult = {
        success: false,
        recordsFetched: 0,
        recordsInserted: 0,
        recordsSkipped: 0,
        source: SOURCE_LABEL,
        message: "MARKET_API_KEY is not configured in backend environment. Real API sync skipped; using existing database/mock records.",
        timestamp
      };
      this.lastSyncTime = timestamp;
      this.lastSyncResult = fallbackResult;
      return fallbackResult;
    }

    try {
      // 1. Fetch raw records from external API
      const rawResponse = await this.fetchExternalMarketData(options);
      const rawRecords = Array.isArray(rawResponse.records) ? rawResponse.records : [];
      const recordsFetched = rawRecords.length;

      if (recordsFetched === 0) {
        const emptyResult = {
          success: true,
          recordsFetched: 0,
          recordsInserted: 0,
          recordsSkipped: 0,
          source: SOURCE_LABEL,
          message: "No daily market records returned from upstream API for the given filter.",
          timestamp
        };
        this.lastSyncTime = timestamp;
        this.lastSyncResult = emptyResult;
        return emptyResult;
      }

      // 2. Load known crops & markets for lookup
      let knownCrops = [];
      let knownMarkets = [];
      try {
        knownCrops = await cropModel.findAll();
        knownMarkets = await marketModel.findAll();
      } catch (_) {
        knownCrops = mockData.crops;
        knownMarkets = mockData.markets;
      }

      let recordsInserted = 0;
      let recordsSkipped = 0;
      const matchedCropsSet = new Set();
      const matchedMarketsSet = new Set();

      // 3. Normalize, Validate, and Store records
      for (const raw of rawRecords) {
        const normalized = normalizeRecord(raw, knownCrops, knownMarkets, SOURCE_LABEL);

        if (!normalized) {
          recordsSkipped++;
          continue;
        }

        matchedCropsSet.add(normalized.crop_id);
        matchedMarketsSet.add(normalized.market_id);

        try {
          // Attempt PostgreSQL insertion if database is active
          if (isDbConfigured()) {
            await priceModel.upsertPrice(normalized);
            await priceModel.insertPriceHistory(normalized);
          } else {
            // Update in-memory mock store
            this._updateMockStore(normalized);
          }
          recordsInserted++;
        } catch (dbErr) {
          console.warn(`[MarketApiService] DB write error for ${normalized.cropName} at ${normalized.marketName}:`, dbErr.message);
          // Fallback to in-memory store
          this._updateMockStore(normalized);
          recordsInserted++;
        }
      }

      const syncResult = {
        success: true,
        recordsFetched,
        recordsInserted,
        recordsSkipped,
        source: SOURCE_LABEL,
        timestamp,
        details: {
          matchedCrops: Array.from(matchedCropsSet),
          matchedMarkets: Array.from(matchedMarketsSet),
          storageMode: isDbConfigured() ? "postgresql" : "in_memory_fallback"
        }
      };

      this.lastSyncTime = timestamp;
      this.lastSyncResult = syncResult;
      console.log(`[MarketApiService] Sync completed: ${recordsInserted} inserted, ${recordsSkipped} skipped`);
      return syncResult;
    } catch (err) {
      console.error("[MarketApiService] Price sync failed:", err.message);

      const failureResult = {
        success: false,
        recordsFetched: 0,
        recordsInserted: 0,
        recordsSkipped: 0,
        source: SOURCE_LABEL,
        error: {
          message: err.message,
          code: err.code || "SYNC_ERROR",
          status: err.status || 500
        },
        timestamp
      };

      this.lastSyncTime = timestamp;
      this.lastSyncResult = failureResult;
      return failureResult;
    }
  }

  /**
   * Helper to safely update in-memory mock store when DB is in fallback mode
   */
  _updateMockStore(record) {
    const existingIndex = mockData.prices.findIndex(
      (p) => p.cropId === record.crop_id && p.marketId === record.market_id
    );

    const priceItem = {
      id: record.id,
      cropId: record.crop_id,
      cropName: record.cropName,
      marketId: record.market_id,
      marketName: record.marketName,
      minPrice: record.min_price,
      maxPrice: record.max_price,
      modalPrice: record.modal_price,
      unit: record.unit,
      date: record.price_date,
      source: record.source,
      arrivalTons: 950,
      trend: "UP"
    };

    if (existingIndex >= 0) {
      mockData.prices[existingIndex] = priceItem;
    } else {
      mockData.prices.push(priceItem);
    }

    if (!mockData.priceHistory[record.crop_id]) {
      mockData.priceHistory[record.crop_id] = [];
    }

    const historyArray = mockData.priceHistory[record.crop_id];
    const existingHistIndex = historyArray.findIndex((h) => h.date === record.price_date);
    const histItem = {
      date: record.price_date,
      price: record.modal_price,
      minPrice: record.min_price,
      maxPrice: record.max_price,
      volumeTons: 950
    };

    if (existingHistIndex >= 0) {
      historyArray[existingHistIndex] = histItem;
    } else {
      historyArray.push(histItem);
    }
  }

  /**
   * Returns current sync status and metrics
   */
  getStatus() {
    return {
      configured: this.isConfigured(),
      apiUrl: this.apiUrl,
      source: SOURCE_LABEL,
      lastSyncTime: this.lastSyncTime,
      lastSyncResult: this.lastSyncResult
    };
  }
}

module.exports = new MarketApiService();
