const express = require("express");
const router = express.Router();
const priceController = require("../controllers/priceController");

// POST /api/prices/sync (Trigger price synchronization)
router.post("/sync", priceController.syncPrices);

// GET /api/prices
router.get("/", priceController.getAllPrices);

// GET /api/prices/:cropId
router.get("/:cropId", priceController.getPricesByCrop);

module.exports = router;
