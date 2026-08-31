const express = require("express");
const router = express.Router();
const alertController = require("../controllers/alertController");
const authMiddleware = require("../middleware/authMiddleware");

router.use(authMiddleware);

router.post("/", alertController.createAlert);
router.get("/", alertController.getAlerts);
router.put("/:id", alertController.updateAlert);
router.delete("/:id", alertController.deleteAlert);

router.get("/notifications", alertController.getNotifications);
router.put("/notifications/:id/read", alertController.markNotificationRead);

module.exports = router;
