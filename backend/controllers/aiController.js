const geminiService = require("../services/geminiService");
const { buildAgriculturalContext } = require("../utils/aiContextBuilder");
const db = require("../config/database");

/**
 * Controller for AI Assistant endpoints
 */

const SUGGESTED_PROMPTS = [
  "Which market has the highest onion price?",
  "Compare Nashik and Pune onion prices.",
  "Show the recent onion price trend.",
  "Which crop has the highest current price?",
  "Explain today's market situation."
];

/**
 * Maps incoming language parameter to normalized code ('en', 'hi', 'mr')
 */
function normalizeLanguageCode(lang) {
  if (!lang) return "en";
  const clean = String(lang).toLowerCase().trim();
  if (clean === "hi" || clean === "hindi" || clean === "हिन्दी") return "hi";
  if (clean === "mr" || clean === "marathi" || clean === "मराठी") return "mr";
  return "en";
}

/**
 * POST /api/ai/chat
 */
exports.handleChat = async (req, res, next) => {
  try {
    const { message, cropId, marketId, language = "en", userId } = req.body || {};

    // 1. Validation
    if (!message || typeof message !== "string" || message.trim().length === 0) {
      return res.status(400).json({
        success: false,
        error: "A non-empty 'message' string is required.",
        code: "INVALID_REQUEST"
      });
    }

    if (message.length > 1000) {
      return res.status(400).json({
        success: false,
        error: "Message length exceeds 1000 characters limit.",
        code: "MESSAGE_TOO_LONG"
      });
    }

    const normLang = normalizeLanguageCode(language);

    // 2. Data Retrieval & Ground-Truth Context Construction
    const { contextText, dataUsed } = await buildAgriculturalContext({
      message: message.trim(),
      cropId,
      marketId,
      language: normLang
    });

    // 3. Gemini Generation
    const result = await geminiService.generateResponse({
      message: message.trim(),
      contextText,
      language: normLang,
      dataUsed
    });

    // 4. Save Query History to PostgreSQL (if DB configured)
    try {
      if (db.isDbConfigured()) {
        const queryId = `qry_${Date.now()}_${Math.random().toString(36).substring(2, 7)}`;
        await db.query(
          `INSERT INTO ai_queries (id, user_id, question, answer, language) 
           VALUES ($1, $2, $3, $4, $5)`,
          [queryId, userId || null, message.trim(), result.answer, normLang]
        );
      }
    } catch (saveErr) {
      // Non-blocking log
      console.warn("[AiController] Failed to record query history:", saveErr.message);
    }

    // 5. Return Clean Response
    res.status(200).json({
      success: true,
      answer: result.answer,
      dataUsed: result.dataUsed,
      language: normLang,
      ...(result.notice && { notice: result.notice })
    });
  } catch (error) {
    next(error);
  }
};

/**
 * GET /api/ai/suggested-prompts
 */
exports.getSuggestedPrompts = (req, res) => {
  res.status(200).json({
    success: true,
    data: SUGGESTED_PROMPTS
  });
};

/**
 * GET /api/ai/status
 */
exports.getStatus = (req, res) => {
  res.status(200).json({
    success: true,
    data: {
      configured: geminiService.isConfigured(),
      model: geminiService.model,
      supportedLanguages: ["en", "hi", "mr"],
      suggestedPrompts: SUGGESTED_PROMPTS
    }
  });
};
