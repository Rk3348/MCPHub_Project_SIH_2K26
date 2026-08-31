const express = require("express");
const router = express.Router();
const aiController = require("../controllers/aiController");

// POST /api/ai/chat - Main chat endpoint with Gemini AI
router.post("/chat", aiController.handleChat);

// GET /api/ai/suggested-prompts - Returns suggested questions
router.get("/suggested-prompts", aiController.getSuggestedPrompts);

// GET /api/ai/status - Returns AI Assistant configuration status
router.get("/status", aiController.getStatus);

module.exports = router;
