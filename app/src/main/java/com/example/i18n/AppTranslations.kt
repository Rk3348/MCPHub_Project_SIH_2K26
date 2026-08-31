package com.example.i18n

/**
 * Centralized Internationalization (i18n) Engine for MCPHub Android Application.
 * Supports:
 * - English ("en" / "English")
 * - Hindi ("hi" / "Hindi" / "हिन्दी" / "हिंदी")
 * - Marathi ("mr" / "Marathi" / "मराठी")
 *
 * Provides reactive translations across all UI screens, navigation, error states, and dialogues.
 */
object AppTranslations {

    fun normalizeLang(lang: String): String {
        val lower = lang.lowercase().trim()
        return when {
            lower == "hi" || lower == "hindi" || lower.contains("हिन्दी") || lower.contains("हिंदी") -> "hi"
            lower == "mr" || lower == "marathi" || lower.contains("मराठी") -> "mr"
            else -> "en"
        }
    }

    // --- Navigation & Core Labels ---
    fun navDashboard(lang: String): String = when (normalizeLang(lang)) {
        "hi" -> "डैशबोर्ड"
        "mr" -> "डॅशबोर्ड"
        else -> "Dashboard"
    }

    fun navCrops(lang: String): String = when (normalizeLang(lang)) {
        "hi" -> "फसलें व भाव"
        "mr" -> "पिके व भाव"
        else -> "Crops"
    }

    fun navMarkets(lang: String): String = when (normalizeLang(lang)) {
        "hi" -> "मंडी सूची"
        "mr" -> "बाजार समित्या"
        else -> "Markets"
    }

    fun navCompare(lang: String): String = when (normalizeLang(lang)) {
        "hi" -> "मंडी तुलना"
        "mr" -> "बाजार तुलना"
        else -> "Comparison"
    }

    fun navTrends(lang: String): String = when (normalizeLang(lang)) {
        "hi" -> "भाव रुझान"
        "mr" -> "भाव कल"
        else -> "Price Trends"
    }

    fun navAiAssistant(lang: String): String = when (normalizeLang(lang)) {
        "hi" -> "एग्रीबॉट एआई"
        "mr" -> "एग्रीबॉट एआई"
        else -> "AgriBot AI"
    }

    fun navReports(lang: String): String = when (normalizeLang(lang)) {
        "hi" -> "रिपोर्ट्स"
        "mr" -> "अहवाल"
        else -> "Reports"
    }

    fun navNotifications(lang: String): String = when (normalizeLang(lang)) {
        "hi" -> "सूचनाएं"
        "mr" -> "सूचना"
        else -> "Notifications"
    }

    fun navProfile(lang: String): String = when (normalizeLang(lang)) {
        "hi" -> "प्रोफ़ाइल"
        "mr" -> "प्रोफाइल"
        else -> "Profile"
    }

    fun navSettings(lang: String): String = when (normalizeLang(lang)) {
        "hi" -> "सेटिंग्स"
        "mr" -> "सेटिंग्ज"
        else -> "Settings"
    }

    fun navLogin(lang: String): String = when (normalizeLang(lang)) {
        "hi" -> "लॉग इन"
        "mr" -> "लॉग इन"
        else -> "Login"
    }

    fun navSignup(lang: String): String = when (normalizeLang(lang)) {
        "hi" -> "पंजीकरण"
        "mr" -> "नोंदणी"
        else -> "Register"
    }

    fun navLanding(lang: String): String = when (normalizeLang(lang)) {
        "hi" -> "होम / लैंडिंग"
        "mr" -> "मुख्य पृष्ठ"
        else -> "Home / Overview"
    }

    fun navLogout(lang: String): String = when (normalizeLang(lang)) {
        "hi" -> "लॉग आउट"
        "mr" -> "लॉग आऊट"
        else -> "Log Out"
    }

    fun currentCropPrices(lang: String): String = when (normalizeLang(lang)) {
        "hi" -> "वर्तमान फसल भाव"
        "mr" -> "सध्याचे शेतमाल भाव"
        else -> "Current Crop Prices"
    }

    fun viewAll(lang: String): String = when (normalizeLang(lang)) {
        "hi" -> "सभी देखें"
        "mr" -> "सर्व पहा"
        else -> "View All"
    }

    // --- Common Action Buttons & Labels ---
    fun save(lang: String): String = when (normalizeLang(lang)) {
        "hi" -> "सहेजें"
        "mr" -> "जतन करा"
        else -> "Save"
    }

    fun cancel(lang: String): String = when (normalizeLang(lang)) {
        "hi" -> "रद्द करें"
        "mr" -> "रद्द करा"
        else -> "Cancel"
    }

    fun search(lang: String): String = when (normalizeLang(lang)) {
        "hi" -> "खोजें"
        "mr" -> "शोधा"
        else -> "Search"
    }

    fun refresh(lang: String): String = when (normalizeLang(lang)) {
        "hi" -> "ताज़ा करें"
        "mr" -> "रिफ्रेश"
        else -> "Refresh"
    }

    fun retry(lang: String): String = when (normalizeLang(lang)) {
        "hi" -> "पुनः प्रयास करें"
        "mr" -> "पुन्हा प्रयत्न करा"
        else -> "Retry"
    }

    fun loading(lang: String): String = when (normalizeLang(lang)) {
        "hi" -> "लाइव मंडी डेटा लोड हो रहा है..."
        "mr" -> "थेट बाजारभाव लोड होत आहेत..."
        else -> "Fetching live Mandi prices & AI predictions..."
    }

    fun selectLanguage(lang: String): String = when (normalizeLang(lang)) {
        "hi" -> "भाषा चुनें"
        "mr" -> "भाषा निवडा"
        else -> "Select Language"
    }

    // --- Crops Screen ---
    fun cropsTitle(lang: String): String = when (normalizeLang(lang)) {
        "hi" -> "कृषि फसलें एवं भाव"
        "mr" -> "शेतमाल पिके व बाजारभाव"
        else -> "Agricultural Commodities"
    }

    fun cropsSubtitle(lang: String): String = when (normalizeLang(lang)) {
        "hi" -> "महाराष्ट्र की मंडियों में लाइव मॉडल भाव और आवक"
        "mr" -> "महाराष्ट्रातील बाजार समित्यांमधील सरासरी दर व आवक"
        else -> "Live modal rates, price ranges, and arrival volume across Maharashtra"
    }

    fun cropSearchPlaceholder(lang: String): String = when (normalizeLang(lang)) {
        "hi" -> "फसल खोजें (उदा. प्याज, गेहूं, टमाटर, कांदा, आलू)..."
        "mr" -> "पीक शोधा (उदा. कांदा, गहू, टोमॅटो, तांदूळ, बटाटा)..."
        else -> "Search 50+ crops (e.g. Onion, Wheat, Tomato, कांदा, गेहूं)..."
    }

    fun modalRate(lang: String): String = when (normalizeLang(lang)) {
        "hi" -> "मॉडल भाव"
        "mr" -> "सरासरी भाव"
        else -> "Modal Rate"
    }

    fun todayRange(lang: String): String = when (normalizeLang(lang)) {
        "hi" -> "आज का दायरा"
        "mr" -> "आजचे भाव"
        else -> "Today's Range"
    }

    fun arrivals(lang: String): String = when (normalizeLang(lang)) {
        "hi" -> "आवक मात्रा"
        "mr" -> "आवक प्रमाण"
        else -> "Arrivals"
    }

    fun mspBenchmark(lang: String): String = when (normalizeLang(lang)) {
        "hi" -> "एमएसपी दर"
        "mr" -> "हमीभाव (MSP)"
        else -> "MSP Benchmark"
    }

    fun aboveMsp(lang: String): String = when (normalizeLang(lang)) {
        "hi" -> "एमएसपी से ऊपर"
        "mr" -> "हमीभावापेक्षा जास्त"
        else -> "Above MSP"
    }

    fun belowMsp(lang: String): String = when (normalizeLang(lang)) {
        "hi" -> "एमएसपी से नीचे"
        "mr" -> "हमीभावापेक्षा कमी"
        else -> "Below MSP"
    }

    // --- Market Comparison Screen ---
    fun compareTitle(lang: String): String = when (normalizeLang(lang)) {
        "hi" -> "अंतर-मंडी परिवहन तुलना"
        "mr" -> "बाजार समिती वाहतूक तुलना"
        else -> "Inter-Mandi Transport Comparison"
    }

    fun compareSubtitle(lang: String): String = when (normalizeLang(lang)) {
        "hi" -> "दो मंडियों के बीच परिवहन भाड़ा और शुद्ध मुनाफे का हिसाब लगाएं"
        "mr" -> "दोन बाजार समित्यांमधील वाहतूक भाडे व निव्वळ नफ्याची अचूक तुलना करा"
        else -> "Calculate freight logistics and net realization before shipping produce"
    }

    fun selectCropToCompare(lang: String): String = when (normalizeLang(lang)) {
        "hi" -> "तुलना के लिए फसल चुनें"
        "mr" -> "तुलनेसाठी पीक निवडा"
        else -> "Select Commodity to Compare"
    }

    fun cargoQuantity(lang: String): String = when (normalizeLang(lang)) {
        "hi" -> "माल की मात्रा (क्विंटल)"
        "mr" -> "मालाचे वजन (क्विंटल)"
        else -> "Cargo Quantity (Quintals / 100kg)"
    }

    fun localMandi(lang: String): String = when (normalizeLang(lang)) {
        "hi" -> "स्थानीय मंडी (नजदीकी)"
        "mr" -> "स्थानिक बाजार समिती"
        else -> "Local / Origin Mandi"
    }

    fun targetMandi(lang: String): String = when (normalizeLang(lang)) {
        "hi" -> "लक्षित मंडी (दूरस्थ)"
        "mr" -> "दूरची / लक्षित बाजार समिती"
        else -> "Target / Destination Mandi"
    }

    fun netGain(lang: String): String = when (normalizeLang(lang)) {
        "hi" -> "अतिरिक्त शुद्ध मुनाफा"
        "mr" -> "अतिरिक्त निव्वळ नफा"
        else -> "Net Dispatch Realization"
    }

    // --- AI Assistant Screen ---
    fun aiTitle(lang: String): String = when (normalizeLang(lang)) {
        "hi" -> "MCPHub एग्रीबॉट"
        "mr" -> "MCPHub एग्रीबॉट"
        else -> "MCPHub AgriBot"
    }

    fun aiSubtitle(lang: String): String = when (normalizeLang(lang)) {
        "hi" -> "लाइव मंडी भाव व जेमिनी एआई परामर्श"
        "mr" -> "थेट बाजारभाव व जेमिनी एआई सल्लागार"
        else -> "Real-time crop advisory & mandi intelligence"
    }

    fun aiInputPlaceholder(lang: String): String = when (normalizeLang(lang)) {
        "hi" -> "फसल भाव, मंडी तुलना या रुझान के बारे में पूछें..."
        "mr" -> "पिकांचे भाव, बाजार तुलना किंवा दरांबद्दल विचारा..."
        else -> "Ask about crop prices, mandi trends, or transport..."
    }

    fun newChat(lang: String): String = when (normalizeLang(lang)) {
        "hi" -> "नई बातचीत"
        "mr" -> "नवीन संवाद"
        else -> "New Chat"
    }

    fun aiThinking(lang: String): String = when (normalizeLang(lang)) {
        "hi" -> "एग्रीबॉट लाइव मंडी डेटा का विश्लेषण कर रहा है..."
        "mr" -> "एग्रीबॉट बाजार माहितीचे विश्लेषण करत आहे..."
        else -> "AgriBot is analyzing live mandi data..."
    }

    // --- Voice Assistant ---
    fun voiceSpeak(lang: String): String = when (normalizeLang(lang)) {
        "hi" -> "बोलें"
        "mr" -> "बोला"
        else -> "Speak"
    }

    fun voiceListening(lang: String): String = when (normalizeLang(lang)) {
        "hi" -> "सुन रहे हैं..."
        "mr" -> "ऐकत आहे..."
        else -> "Listening..."
    }

    fun voiceProcessing(lang: String): String = when (normalizeLang(lang)) {
        "hi" -> "प्रक्रिया जारी है..."
        "mr" -> "प्रक्रिया सुरू आहे..."
        else -> "Processing..."
    }

    fun voiceSpeaking(lang: String): String = when (normalizeLang(lang)) {
        "hi" -> "बोल रहे हैं..."
        "mr" -> "बोलत आहे..."
        else -> "Speaking..."
    }

    fun voiceStop(lang: String): String = when (normalizeLang(lang)) {
        "hi" -> "रोकें"
        "mr" -> "थांबवा"
        else -> "Stop"
    }

    fun voiceStopSpeaking(lang: String): String = when (normalizeLang(lang)) {
        "hi" -> "आवाज़ रोकें"
        "mr" -> "आवाज थांबवा"
        else -> "Stop Speaking"
    }

    fun voiceReadAloud(lang: String): String = when (normalizeLang(lang)) {
        "hi" -> "सुनें"
        "mr" -> "ऐका"
        else -> "Read Aloud"
    }

    fun voiceMicPermissionRequired(lang: String): String = when (normalizeLang(lang)) {
        "hi" -> "माइक्रोफ़ोन अनुमति आवश्यक है।"
        "mr" -> "मायक्रोफोन परवानगी आवश्यक आहे."
        else -> "Microphone permission is required."
    }

    fun voiceSpeechNotSupported(lang: String): String = when (normalizeLang(lang)) {
        "hi" -> "इस डिवाइस में स्पीच रिकग्निशन समर्थित नहीं है।"
        "mr" -> "या डिव्हाइसमध्ये स्पीच रेकग्निशन समर्थित नाही."
        else -> "Speech recognition is not supported on this device."
    }

    fun voiceNoSpeechDetected(lang: String): String = when (normalizeLang(lang)) {
        "hi" -> "कोई आवाज़ नहीं सुनी गई। कृपया पुनः प्रयास करें।"
        "mr" -> "कोणताही आवाज ऐकू आला नाही. कृपया पुन्हा प्रयत्न करा."
        else -> "No speech detected. Please try again."
    }

    fun voiceLanguageLabel(lang: String): String = when (normalizeLang(lang)) {
        "hi" -> "आवाज़: हिन्दी (hi-IN)"
        "mr" -> "आवाज: मराठी (mr-IN)"
        else -> "Voice: English (en-IN)"
    }

    // --- Errors & Notices ---
    fun failedToLoad(lang: String): String = when (normalizeLang(lang)) {
        "hi" -> "मंडी भाव लोड करने में असमर्थ। कृपया कनेक्शन जांचें।"
        "mr" -> "बाजारभाव लोड करण्यात अडचण. कृपया नेटवर्क तपासा."
        else -> "Unable to connect to APMC Mandi feeds."
    }

    fun noDataAvailable(lang: String): String = when (normalizeLang(lang)) {
        "hi" -> "चुनी गई फसल या मंडी के लिए कोई डेटा उपलब्ध नहीं है।"
        "mr" -> "या पिकासाठी किंवा बाजारासाठी माहिती उपलब्ध नाही."
        else -> "No data available for the selected crop or market."
    }

    fun somethingWentWrong(lang: String): String = when (normalizeLang(lang)) {
        "hi" -> "कुछ गलत हो गया। कृपया पुनः प्रयास करें।"
        "mr" -> "काहीतरी चूक झाली. कृपया पुन्हा प्रयत्न करा."
        else -> "Something went wrong. Please try again."
    }

    fun aiUnavailable(lang: String): String = when (normalizeLang(lang)) {
        "hi" -> "एआई सेवा वर्तमान में व्यस्त है। स्थानीय सत्यापित दरें दिखाई जा रही हैं।"
        "mr" -> "एआय सेवा सध्या व्यस्त आहे. स्थानिक अधिकृत दर दर्शवले जात आहेत."
        else -> "AI service is currently busy. Showing verified local market data."
    }

    fun networkError(lang: String): String = when (normalizeLang(lang)) {
        "hi" -> "इंटरनेट कनेक्शन उपलब्ध नहीं है। कृपया नेटवर्क जांचें।"
        "mr" -> "इंटरनेट जोडणी उपलब्ध नाही. कृपया नेटवर्क तपासा."
        else -> "Network connection unavailable. Please check your network."
    }
}
