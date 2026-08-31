const express = require("express");
const router = express.Router();
const authController = require("../controllers/authController");
const authMiddleware = require("../middleware/authMiddleware");

router.post("/signup", authController.signup);
router.post("/login", authController.login);
router.post("/logout", authController.logout);
router.get("/me", authMiddleware, authController.getMe);
router.put("/profile", authMiddleware, authController.updateProfile);
router.post("/favorites/crops", authMiddleware, authController.addFavoriteCrop);
router.delete("/favorites/crops/:cropId", authMiddleware, authController.removeFavoriteCrop);
router.post("/preferred-markets", authMiddleware, authController.addPreferredMarket);
router.delete("/preferred-markets/:marketId", authMiddleware, authController.removePreferredMarket);
router.get("/preferences", authMiddleware, authController.getPreferences);

module.exports = router;
