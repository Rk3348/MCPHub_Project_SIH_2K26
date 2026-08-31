const express = require("express");
const router = express.Router();
const cropController = require("../controllers/cropController");

// GET /api/crops
router.get("/", cropController.getAllCrops);

// GET /api/crops/:id
router.get("/:id", cropController.getCropById);

module.exports = router;
