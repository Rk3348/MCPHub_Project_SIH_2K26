const dotenv = require("dotenv");

dotenv.config();

const DEFAULT_MODEL = "gemini-2.5-flash";

const SYSTEM_INSTRUCTION = `You are MCPHub AI, an agricultural market intelligence assistant.
Your role is to help farmers understand crop prices and market information.

Rules:
1. Use the supplied MCPHub data as the primary source for current market information.
2. Never invent or guess a current crop price.
3. Never claim that a market has a price unless that price exists in the supplied data.
4. If required data is unavailable, clearly tell the user that the data is unavailable.
5. Distinguish between:
   - actual market data
   - historical observations
   - AI-generated interpretation
   - future estimates
6. Do not present future estimates as guaranteed prices.
7. Keep answers simple and farmer-friendly.
8. When comparing markets, use the supplied numbers.
9. Mention the relevant date when discussing current or historical prices.
10. Answer in the requested language.

Response Formatting Guidelines:
For market price questions, prefer:
Crop: <Crop Name>
Market: <Market Name>
Current/Modal Price: <₹/Quintal>
Price Range: <Min - Max>
Date: <Date>
Trend: <Bullish / Bearish / Steady>
Explanation: <Farmer-friendly summary>

For market comparison questions, prefer:
Crop: <Crop Name>
Market 1: <Name & Modal Price>
Market 2: <Name & Modal Price>
Highest: <Mandi with highest modal rate>
Difference: <₹ Price difference / Quintal>
Explanation: <Analysis including freight/net gain advisory>

Do not force rigid headings if the farmer asks a broad, conversational, or general agronomic question.`;

class GeminiService {
  constructor() {
    this.model = process.env.GEMINI_MODEL || DEFAULT_MODEL;
    this.baseUrl = "https://generativelanguage.googleapis.com/v1beta";
  }

  /**
   * Checks whether the GEMINI_API_KEY environment variable is configured
   */
  isConfigured() {
    const key = process.env.GEMINI_API_KEY;
    return Boolean(key && key.trim().length > 0);
  }

  /**
   * Normalizes language code to human-readable target prompt instruction
   */
  getLanguageInstruction(langCode) {
    const code = (langCode || "en").toLowerCase().trim();
    if (code === "hi" || code === "hindi") {
      return "Respond strictly in simple, easy-to-understand Hindi (हिन्दी).";
    }
    if (code === "mr" || code === "marathi") {
      return "Respond strictly in simple, easy-to-understand Marathi (मराठी).";
    }
    return "Respond in English with clear, farmer-friendly terms.";
  }

  /**
   * Generates AI response using Gemini REST API with ground-truth agricultural context
   */
  async generateResponse({ message, contextText, language = "en", dataUsed = true }) {
    const apiKey = process.env.GEMINI_API_KEY;
    const langInstruction = this.getLanguageInstruction(language);

    // If Gemini API Key is not configured, generate a deterministic ground-truth synthesis
    if (!apiKey || apiKey.trim() === "") {
      return this._generateLocalGroundTruthResponse(message, contextText, language, dataUsed);
    }

    const endpoint = `${this.baseUrl}/models/${this.model}:generateContent?key=${apiKey.trim()}`;

    const promptText = `User Question: "${message}"

Language Requirement: ${langInstruction}

=== VERIFIED MCPHUB AGRICULTURAL MARKET DATA ===
${contextText || "No specific database records matched. Use general agricultural domain knowledge and state clearly that live price records were not found for this query."}
================================================

Please provide a helpful, accurate, farmer-friendly response strictly following the MCPHub AI system instructions.`;

    const requestBody = {
      contents: [
        {
          role: "user",
          parts: [{ text: promptText }]
        }
      ],
      systemInstruction: {
        role: "system",
        parts: [{ text: SYSTEM_INSTRUCTION }]
      },
      generationConfig: {
        temperature: 0.2, // Low temperature for high factual accuracy
        topP: 0.85,
        maxOutputTokens: 1000
      }
    };

    const controller = new AbortController();
    const timeoutId = setTimeout(() => controller.abort(), 20000);

    try {
      const response = await fetch(endpoint, {
        method: "POST",
        headers: {
          "Content-Type": "application/json"
        },
        body: JSON.stringify(requestBody),
        signal: controller.signal
      });

      clearTimeout(timeoutId);

      if (!response.ok) {
        let errDetails = "";
        try {
          const errJson = await response.json();
          errDetails = errJson.error ? errJson.error.message : JSON.stringify(errJson);
        } catch (_) {
          errDetails = await response.text();
        }

        if (response.status === 401 || response.status === 403) {
          const err = new Error("Invalid or unauthorized Gemini API key.");
          err.code = "AUTH_FAILED";
          err.status = response.status;
          throw err;
        }

        if (response.status === 429) {
          const err = new Error("Gemini API rate limit exceeded. Please retry in a moment.");
          err.code = "RATE_LIMITED";
          err.status = 429;
          throw err;
        }

        const err = new Error(`Gemini API error (${response.status}): ${errDetails.substring(0, 150)}`);
        err.code = "GEMINI_UPSTREAM_ERROR";
        err.status = response.status;
        throw err;
      }

      const json = await response.json();
      const answer =
        json.candidates &&
        json.candidates[0] &&
        json.candidates[0].content &&
        json.candidates[0].content.parts &&
        json.candidates[0].content.parts[0] &&
        json.candidates[0].content.parts[0].text;

      if (!answer || answer.trim() === "") {
        throw new Error("Gemini returned an empty response.");
      }

      return {
        answer: answer.trim(),
        dataUsed,
        language,
        model: this.model,
        mode: "gemini_live"
      };
    } catch (err) {
      clearTimeout(timeoutId);

      if (err.name === "AbortError") {
        const timeoutErr = new Error("Gemini request timed out after 20 seconds.");
        timeoutErr.code = "TIMEOUT";
        throw timeoutErr;
      }

      console.warn(`[GeminiService] Live Gemini API call failed (${err.code || err.message}). Falling back to local context synthesis.`);
      // If live Gemini call failed (e.g., quota or network issue), provide a reliable fallback response
      return this._generateLocalGroundTruthResponse(message, contextText, language, dataUsed, err.message);
    }
  }

  /**
   * Deterministic local synthesizer that formats ground-truth data cleanly
   * when GEMINI_API_KEY is not configured or upstream API is temporarily unreachable.
   */
  _generateLocalGroundTruthResponse(message, contextText, language = "en", dataUsed = true, upstreamWarning = null) {
    const lang = (language || "en").toLowerCase();

    let formattedAnswer = "";

    if (lang === "hi") {
      formattedAnswer = `🌱 **MCPHub कृषि बाज़ार सहायक (मार्केट इंटेलिजेंस):**\n\n`;
      if (contextText) {
        formattedAnswer += `**उपलब्ध मंडी डेटा और भाव:**\n${contextText}\n\n`;
        formattedAnswer += `💡 **सुझाव:** उपर्युक्त दरें अधिकृत AGMARKNET और मंडी आवक पर आधारित हैं। माल बेचने से पहले स्थानीय मंडी व्यापारी से अंतिम भाव अवश्य सत्यापित करें।`;
      } else {
        formattedAnswer += `क्षमा करें, आपके पूछे गए प्रश्न के लिए वर्तमान मंडी डेटाबेस में सटीक रिकॉर्ड उपलब्ध नहीं है। कृपया प्याज, गेहूं, धान, टमाटर या आलू के भाव के बारे में पूछें।`;
      }
    } else if (lang === "mr") {
      formattedAnswer = `🌱 **MCPHub कृषी बाजार सहाय्यक:**\n\n`;
      if (contextText) {
        formattedAnswer += `**उपलब्ध बाजार भाव माहिती:**\n${contextText}\n\n`;
        formattedAnswer += `💡 **सल्ला:** वरील दर AGMARKNET आणि थेट बाजार आवक नोंदीनुसार आहेत. माल बाजारात पाठवण्यापूर्वी स्थानिक बाजार समितीशी संपर्क साधावा.`;
      } else {
        formattedAnswer += `माफ करा, या प्रश्नासाठी सध्याच्या डेटाबेसमध्ये थेट माहिती उपलब्ध नाही. कृपया कांदा, गहू, तांदूळ, टोमॅटो किंवा बटाटा दरांबद्दल विचारा.`;
      }
    } else {
      formattedAnswer = `🌱 **MCPHub Market Intelligence Advisory:**\n\n`;
      if (contextText) {
        formattedAnswer += `**Current Verified Market Data:**\n${contextText}\n\n`;
        formattedAnswer += `💡 **Advisory Note:** Prices reflect official AGMARKNET modal rates. Consider transport freight before finalizing long-distance mandi dispatch.`;
      } else {
        formattedAnswer += `No specific price records found for this query in the MCPHub mandi database. You can ask about Onion, Wheat, Rice, Tomato, or Potato rates across Lasalgaon, Nashik, Pune, Mumbai, and Ahmednagar APMCs.`;
      }
    }

    return {
      answer: formattedAnswer,
      dataUsed,
      language,
      model: "mcphub_ground_truth_synthesizer",
      mode: "local_context_fallback",
      ...(upstreamWarning && { notice: "Rendered via local context engine due to upstream connectivity." })
    };
  }
}

module.exports = new GeminiService();
