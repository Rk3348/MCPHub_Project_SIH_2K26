const express = require("express");
const router = express.Router();
const predictionController = require("../controllers/predictionController");

router.get("/analytics/:cropId/:marketId?", predictionController.getAnalytics);
router.post("/analytics/:cropId/:marketId?/explain", predictionController.explainTrend);

module.exports = router;
