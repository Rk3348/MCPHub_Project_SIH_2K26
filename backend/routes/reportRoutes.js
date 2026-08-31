const express = require("express");
const router = express.Router();
const reportController = require("../controllers/reportController");
const authMiddleware = require("../middleware/authMiddleware");

router.use(authMiddleware);

router.post("/market", reportController.generateReport);
router.get("/history", reportController.getHistory);

module.exports = router;
