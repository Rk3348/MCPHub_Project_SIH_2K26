const express = require("express");
const router = express.Router();
const marketController = require("../controllers/marketController");

// GET /api/markets
router.get("/", marketController.getAllMarkets);

// GET /api/markets/:id
router.get("/:id", marketController.getMarketById);

module.exports = router;
