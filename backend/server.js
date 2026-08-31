const express = require("express");
const cors = require("cors");
const dotenv = require("dotenv");
const { rateLimit } = require("express-rate-limit");

// Load environment variables from .env if present
dotenv.config();

const cropRoutes = require("./routes/cropRoutes");
const marketRoutes = require("./routes/marketRoutes");
const priceRoutes = require("./routes/priceRoutes");
const aiRoutes = require("./routes/aiRoutes");
const authRoutes = require("./routes/authRoutes");
const alertRoutes = require("./routes/alertRoutes");
const reportRoutes = require("./routes/reportRoutes");
const predictionRoutes = require("./routes/predictionRoutes");
const priceController = require("./controllers/priceController");
const { checkConnection } = require("./config/database");
const marketApiService = require("./services/marketApiService");
const geminiService = require("./services/geminiService");
const priceSyncJob = require("./jobs/priceSyncJob");
const { notFoundHandler, errorHandler } = require("./middleware/errorHandler");

const app = express();
const PORT = process.env.PORT || 5000;
const FRONTEND_URL = process.env.FRONTEND_URL || "*";

// Rate limiter configuration
const limiter = rateLimit({
  windowMs: 15 * 60 * 1000, // 15 minutes
  max: 100, // limit each IP to 100 requests per windowMs
  standardHeaders: true,
  legacyHeaders: false,
});

// Middleware configuration
const corsOptions = {
  origin: FRONTEND_URL === "*" ? true : FRONTEND_URL.split(",").map((url) => url.trim()),
  methods: ["GET", "POST", "PUT", "DELETE", "OPTIONS"],
  allowedHeaders: ["Content-Type", "Authorization"]
};

app.use(cors(corsOptions));
app.use(express.json());
app.use(express.urlencoded({ extended: true }));
app.use(limiter); // Apply rate limiting to all routes

// Request logging middleware
app.use((req, res, next) => {
  console.log(`[${new Date().toISOString()}] ${req.method} ${req.originalUrl}`);
  next();
});

// Health check endpoint with PostgreSQL connection and Market API status
app.get("/api/health", async (req, res) => {
  const dbHealth = await checkConnection();
  const apiStatus = marketApiService.getStatus();

  res.status(200).json({
    status: "ok",
    service: "MCPHub Agricultural Market Intelligence Backend",
    version: "1.0.0",
    timestamp: new Date().toISOString(),
    uptimeSeconds: Math.floor(process.uptime()),
    database: {
      status: dbHealth.connected ? "connected" : "disconnected",
      configured: dbHealth.configured,
      activeMode: dbHealth.connected ? "postgresql" : "in_memory_mock_fallback",
      ...(dbHealth.database && { databaseName: dbHealth.database }),
      ...(dbHealth.message && { message: dbHealth.message })
    },
    externalMarketApi: {
      configured: apiStatus.configured,
      source: apiStatus.source,
      apiUrl: apiStatus.apiUrl,
      syncIntervalMinutes: priceSyncJob.intervalMinutes,
      lastSyncTime: apiStatus.lastSyncTime,
      lastSyncResult: apiStatus.lastSyncResult
    },
    aiAssistant: {
      configured: geminiService.isConfigured(),
      model: geminiService.model,
      supportedLanguages: ["en", "hi", "mr"]
    },
    features: {
      databaseSupported: true,
      mockFallbackEnabled: true,
      livePriceSyncSupported: true,
      aiAssistantSupported: true,
      supportedCrops: ["Onion", "Wheat", "Rice", "Tomato", "Potato"],
      supportedMarkets: ["Nashik", "Lasalgaon", "Pune", "Mumbai", "Ahmednagar"],
      endpoints: [
        "GET /api/health",
        "GET /api/crops",
        "GET /api/crops/:id",
        "GET /api/markets",
        "GET /api/markets/:id",
        "GET /api/prices",
        "GET /api/prices/:cropId",
        "POST /api/prices/sync",
        "GET /api/price-history/:cropId",
        "GET /api/market-comparison/:cropId",
        "POST /api/ai/chat",
        "GET /api/ai/suggested-prompts",
        "GET /api/ai/status"
      ]
    }
  });
});

// API Routes
app.use("/api/crops", cropRoutes);
app.use("/api/markets", marketRoutes);
app.use("/api/prices", priceRoutes);
app.use("/api/ai", aiRoutes);
app.use("/api/auth", authRoutes);
app.use("/api/alerts", alertRoutes);
app.use("/api/reports", reportRoutes);
app.use("/api/prediction", predictionRoutes);

// Direct top-level routes as requested in specifications
app.get("/api/price-history/:cropId", priceController.getPriceHistory);
app.get("/api/market-comparison/:cropId", priceController.getMarketComparison);

// 404 & Centralized Error Handlers
app.use(notFoundHandler);
app.use(errorHandler);

// Start server and initialize background sync job when run directly
if (require.main === module) {
  app.listen(PORT, "0.0.0.0", () => {
    console.log(`====================================================`);
    console.log(`🌱 MCPHub Backend with PostgreSQL, AGMARKNET & Gemini AI`);
    console.log(`📡 URL: http://localhost:${PORT}`);
    console.log(`🩺 Health check: http://localhost:${PORT}/api/health`);
    console.log(`🌾 Crops: http://localhost:${PORT}/api/crops`);
    console.log(`🏪 Markets: http://localhost:${PORT}/api/markets`);
    console.log(`💰 Prices: http://localhost:${PORT}/api/prices`);
    console.log(`🤖 AI Chat: POST http://localhost:${PORT}/api/ai/chat`);
    console.log(`🔄 Sync Endpoint: POST http://localhost:${PORT}/api/prices/sync`);
    console.log(`📈 Price History: http://localhost:${PORT}/api/price-history/crop_onion`);
    console.log(`⚖️ Market Comparison: http://localhost:${PORT}/api/market-comparison/crop_onion`);
    console.log(`====================================================`);

    // Start background sync job
    priceSyncJob.start();
  });
}

module.exports = app;
