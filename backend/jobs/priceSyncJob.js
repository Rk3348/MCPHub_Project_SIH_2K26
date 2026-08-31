const dotenv = require("dotenv");
const marketApiService = require("../services/marketApiService");

dotenv.config();

class PriceSyncJob {
  constructor() {
    this.timer = null;
    this.isSyncing = false;
    // Default sync interval: 60 minutes (minimum safety threshold: 5 minutes)
    const envInterval = parseInt(process.env.PRICE_SYNC_INTERVAL_MINUTES, 10);
    this.intervalMinutes = !isNaN(envInterval) && envInterval >= 5 ? envInterval : 60;
  }

  /**
   * Start the background periodic synchronization job
   */
  start() {
    if (this.timer) {
      clearInterval(this.timer);
    }

    const intervalMs = this.intervalMinutes * 60 * 1000;
    console.log(`[PriceSyncJob] Initializing background sync job (Interval: every ${this.intervalMinutes} minutes)`);

    // Initial check on server startup (deferred by 5 seconds to let server boot cleanly)
    setTimeout(() => {
      if (marketApiService.isConfigured()) {
        console.log("[PriceSyncJob] Running initial market price sync...");
        this.runSync({ trigger: "startup" });
      } else {
        console.log("[PriceSyncJob] MARKET_API_KEY not configured. Background polling idle (using database/mock baseline).");
      }
    }, 5000);

    // Schedule recurring interval
    this.timer = setInterval(() => {
      if (marketApiService.isConfigured()) {
        this.runSync({ trigger: "scheduled_cron" });
      }
    }, intervalMs);

    // Unref timer so it doesn't block process termination during tests
    if (this.timer.unref) {
      this.timer.unref();
    }
  }

  /**
   * Stop the scheduled background job
   */
  stop() {
    if (this.timer) {
      clearInterval(this.timer);
      this.timer = null;
      console.log("[PriceSyncJob] Background sync job stopped.");
    }
  }

  /**
   * Execute synchronization with overlapping execution guard
   */
  async runSync(options = {}) {
    if (this.isSyncing) {
      console.warn("[PriceSyncJob] Previous sync job still in progress. Skipping duplicate run.");
      return {
        success: false,
        message: "A synchronization job is already running.",
        isSyncing: true
      };
    }

    this.isSyncing = true;
    try {
      console.log(`[PriceSyncJob] Starting price sync (trigger: ${options.trigger || "manual"})...`);
      const result = await marketApiService.syncPrices(options);
      return result;
    } catch (err) {
      console.error("[PriceSyncJob] Unhandled error during sync job:", err.message);
      return {
        success: false,
        error: err.message,
        timestamp: new Date().toISOString()
      };
    } finally {
      this.isSyncing = false;
    }
  }
}

module.exports = new PriceSyncJob();
