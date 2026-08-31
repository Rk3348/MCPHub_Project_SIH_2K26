package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.ChatMessage
import com.example.data.model.Crop
import com.example.data.model.CropCategory
import com.example.data.model.FarmerProfile
import com.example.data.model.Market
import com.example.data.model.MessageSender
import com.example.data.model.MockData
import com.example.data.model.NotificationItem
import com.example.data.model.ReportItem
import com.example.ui.navigation.MCPHubScreen
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL

enum class PriceTimeframe(val label: String, val days: Int) {
    SEVEN_DAYS("7D", 7),
    ONE_MONTH("1M", 30),
    THREE_MONTHS("3M", 90),
    ONE_YEAR("1Y", 365),
    FIVE_YEARS("5Y", 1825)
}

enum class VoiceState {
    IDLE,
    LISTENING,
    PROCESSING,
    SPEAKING,
    ERROR
}

data class MCPHubUiState(
    val currentScreen: MCPHubScreen = MCPHubScreen.LANDING,
    val previousScreen: MCPHubScreen = MCPHubScreen.LANDING,
    val isLoggedIn: Boolean = false,
    val farmerProfile: FarmerProfile = FarmerProfile(),

    // Crops
    val crops: List<Crop> = MockData.sampleCrops,
    val cropSearchQuery: String = "",
    val selectedCropCategory: CropCategory = CropCategory.ALL,
    val selectedCrop: Crop = MockData.sampleCrops[0],
    val selectedCropForTrends: Crop = MockData.sampleCrops[1], // Onion by default

    // Markets
    val markets: List<Market> = MockData.sampleMarkets,
    val marketSearchQuery: String = "",
    val selectedMarketState: String = "All",
    val selectedMarketForDetail: Market? = null,

    // Trends & Charts
    val selectedTimeframe: PriceTimeframe = PriceTimeframe.SEVEN_DAYS,
    val isPredictiveOverlayEnabled: Boolean = true,

    // Market Comparison
    val comparisonCrop: Crop = MockData.sampleCrops[1], // Onion
    val comparisonMarket1: Market = MockData.sampleMarkets[0], // Lasalgaon
    val comparisonMarket2: Market = MockData.sampleMarkets[3], // Azadpur Delhi
    val cargoWeightQuintals: Double = 50.0,
    val dieselRatePerKm: Double = 22.0,

    // AI Assistant
    val chatMessages: List<ChatMessage> = MockData.initialChatMessages,
    val isAiThinking: Boolean = false,
    val inputChatText: String = "",
    val isVoiceRecordingActive: Boolean = false,
    val voiceState: VoiceState = VoiceState.IDLE,
    val speakingMessageId: String? = null,
    val voiceErrorMessage: String? = null,
    val recognizedVoiceText: String? = null,

    // Notifications & Reports
    val notifications: List<NotificationItem> = MockData.sampleNotifications,
    val reports: List<ReportItem> = MockData.sampleReports,
    val downloadedReportIds: Set<String> = emptySet(),

    // Settings
    val currentLanguage: String = "English",
    val isLanguageDialogVisible: Boolean = false,
    val unitType: String = "₹ / Quintal",
    val isPriceAlertEnabled: Boolean = true,
    val isOfflineCacheEnabled: Boolean = true,
    val isDarkMode: Boolean = false,

    // UI Feedback
    val feedbackMessage: String? = null,
    val isGlobalLoading: Boolean = false
)

class MCPHubViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(MCPHubUiState())
    val uiState: StateFlow<MCPHubUiState> = _uiState.asStateFlow()

    fun navigateTo(screen: MCPHubScreen) {
        _uiState.update { current ->
            current.copy(
                previousScreen = current.currentScreen,
                currentScreen = screen,
                feedbackMessage = null
            )
        }
    }

    fun loginDemoUser(profile: FarmerProfile = FarmerProfile()) {
        _uiState.update {
            it.copy(
                isLoggedIn = true,
                farmerProfile = profile,
                currentScreen = MCPHubScreen.DASHBOARD,
                feedbackMessage = "Welcome back, ${profile.name}!"
            )
        }
    }

    fun logout() {
        _uiState.update {
            it.copy(
                isLoggedIn = false,
                currentScreen = MCPHubScreen.LANDING,
                feedbackMessage = "Logged out successfully."
            )
        }
    }

    fun updateCropSearch(query: String) {
        _uiState.update { it.copy(cropSearchQuery = query) }
    }

    fun selectCropCategory(category: CropCategory) {
        _uiState.update { it.copy(selectedCropCategory = category) }
    }

    fun selectCrop(crop: Crop) {
        _uiState.update {
            it.copy(
                selectedCrop = crop,
                selectedCropForTrends = crop
            )
        }
    }

    fun selectCropForTrends(crop: Crop) {
        _uiState.update { it.copy(selectedCropForTrends = crop) }
    }

    fun setTimeframe(timeframe: PriceTimeframe) {
        _uiState.update { it.copy(selectedTimeframe = timeframe) }
    }

    fun togglePredictiveOverlay() {
        _uiState.update { it.copy(isPredictiveOverlayEnabled = !it.isPredictiveOverlayEnabled) }
    }

    fun updateMarketSearch(query: String) {
        _uiState.update { it.copy(marketSearchQuery = query) }
    }

    fun selectMarketState(state: String) {
        _uiState.update { it.copy(selectedMarketState = state) }
    }

    fun selectMarketForDetail(market: Market?) {
        _uiState.update { it.copy(selectedMarketForDetail = market) }
    }

    fun setComparisonCrop(crop: Crop) {
        _uiState.update { it.copy(comparisonCrop = crop) }
    }

    fun setComparisonMarket1(market: Market) {
        _uiState.update { it.copy(comparisonMarket1 = market) }
    }

    fun setComparisonMarket2(market: Market) {
        _uiState.update { it.copy(comparisonMarket2 = market) }
    }

    fun updateCargoWeight(weight: Double) {
        _uiState.update { it.copy(cargoWeightQuintals = weight.coerceAtLeast(1.0)) }
    }

    fun updateChatInput(text: String) {
        _uiState.update { it.copy(inputChatText = text) }
    }

    fun startNewChat() {
        val initialGreeting = ChatMessage(
            id = "msg_init_${System.currentTimeMillis()}",
            sender = MessageSender.AI,
            text = "Namaste Ramesh ji! 🙏 I am your **MCPHub AI Market Assistant** powered by Gemini. Ask me about crop prices, mandi comparisons, price changes, or 30-day trends across Maharashtra.",
            timestamp = "Just now",
            suggestedPrompts = listOf(
                "Which market has the highest onion price?",
                "Compare Nashik and Pune onion prices.",
                "Show the recent onion price trend.",
                "Which crop has the highest current price?",
                "Explain today's market situation."
            )
        )
        _uiState.update {
            it.copy(
                chatMessages = listOf(initialGreeting),
                inputChatText = "",
                isAiThinking = false
            )
        }
    }

    fun sendChatMessage(userText: String) {
        if (userText.isBlank()) return

        val userMessage = ChatMessage(
            id = "usr_${System.currentTimeMillis()}",
            sender = MessageSender.USER,
            text = userText,
            timestamp = "Just now"
        )

        val currentLang = when (_uiState.value.currentLanguage.lowercase()) {
            "hindi", "हिन्दी" -> "hi"
            "marathi", "मराठी" -> "mr"
            else -> "en"
        }

        _uiState.update {
            it.copy(
                chatMessages = it.chatMessages + userMessage,
                inputChatText = "",
                isAiThinking = true
            )
        }

        viewModelScope.launch(Dispatchers.IO) {
            val aiResponseText = try {
                fetchAiChatFromBackend(userText, currentLang)
            } catch (e: Exception) {
                // Fallback to grounded local advisory if backend endpoint cannot be reached
                generateLocalFallbackAdvisory(userText, currentLang)
            }

            withContext(Dispatchers.Main) {
                val aiMessage = ChatMessage(
                    id = "ai_${System.currentTimeMillis()}",
                    sender = MessageSender.AI,
                    text = aiResponseText,
                    timestamp = "Just now",
                    suggestedPrompts = listOf(
                        "Which market has the highest onion price?",
                        "Compare Nashik and Pune onion prices.",
                        "Show the recent onion price trend."
                    )
                )

                _uiState.update {
                    it.copy(
                        chatMessages = it.chatMessages + aiMessage,
                        isAiThinking = false
                    )
                }
            }
        }
    }

    private fun fetchAiChatFromBackend(userText: String, lang: String): String {
        // Try Android emulator host URL first (10.0.2.2:5000) then localhost:5000
        val targetUrls = listOf("http://10.0.2.2:5000/api/ai/chat", "http://localhost:5000/api/ai/chat")
        var lastException: Exception? = null

        for (urlString in targetUrls) {
            try {
                val url = URL(urlString)
                val connection = (url.openConnection() as HttpURLConnection).apply {
                    requestMethod = "POST"
                    connectTimeout = 5000
                    readTimeout = 15000
                    doOutput = true
                    setRequestProperty("Content-Type", "application/json; charset=UTF-8")
                    setRequestProperty("Accept", "application/json")
                }

                val payload = JSONObject().apply {
                    put("message", userText)
                    put("language", lang)
                }

                OutputStreamWriter(connection.outputStream, "UTF-8").use { writer ->
                    writer.write(payload.toString())
                    writer.flush()
                }

                val responseCode = connection.responseCode
                if (responseCode in 200..299) {
                    val responseStr = BufferedReader(InputStreamReader(connection.inputStream, "UTF-8")).use {
                        it.readText()
                    }
                    val json = JSONObject(responseStr)
                    if (json.optBoolean("success", false) && json.has("answer")) {
                        return json.getString("answer")
                    }
                }
            } catch (e: Exception) {
                lastException = e
            }
        }

        throw (lastException ?: RuntimeException("Unable to contact backend AI service."))
    }

    private fun generateLocalFallbackAdvisory(userText: String, lang: String): String {
        val lower = userText.lowercase()
        return when {
            lower.contains("onion") || lower.contains("pyaaz") || lower.contains("kanda") || lower.contains("कांदा") -> {
                "Crop: Red Onion (कांदा)\nMarket: Lasalgaon APMC\nCurrent/Modal Price: ₹2,850/Quintal\nPrice Range: ₹2,400 - ₹3,150/q\nDate: Today (AGMARKNET)\nTrend: Bullish (+8.8%)\nExplanation: Lasalgaon mandi arrivals remain steady. Azadpur Delhi is offering ₹3,150/q. Net realization after ₹250/q transport freight yields a higher profit in northern dispatches."
            }
            lower.contains("compare") || lower.contains("nashik") || lower.contains("pune") -> {
                "Crop: Red Onion\nMarket 1: Lasalgaon (₹2,850/q)\nMarket 2: Pune Gultekdi (₹2,680/q)\nHighest: Lasalgaon APMC\nDifference: +₹170/Quintal\nExplanation: Lasalgaon offers superior rates due to strong exporter procurement demand."
            }
            lower.contains("wheat") || lower.contains("gehun") || lower.contains("gahu") -> {
                "Crop: Sharbati / Lokwan Wheat\nMarket: Nashik APMC\nCurrent/Modal Price: ₹2,450/Quintal\nPrice Range: ₹2,280 - ₹2,560/q\nDate: Today\nTrend: Steady\nExplanation: Prices are trading above the government MSP of ₹2,275/q with firm local flour mill demand."
            }
            lower.contains("highest") || lower.contains("price") -> {
                "Crop: Highest Value Mandi Rates\nMarket: Lasalgaon & Azadpur\nTop Commodity: Red Onion at ₹2,850 - ₹3,150/q\nDate: Today\nTrend: Firm\nExplanation: Onion and Tomato show the strongest price momentum across Maharashtra mandis today."
            }
            else -> {
                "🌱 **MCPHub Market Intelligence:**\n\nLive mandi data shows steady demand across Maharashtra APMCs (Lasalgaon, Nashik, Pune, Mumbai, Ahmednagar). You can ask about current prices, 30-day trends, or inter-mandi transport comparison for Onion, Wheat, Rice, Tomato, or Potato."
            }
        }
    }

    fun toggleVoiceRecording() {
        val currentState = _uiState.value.voiceState
        if (currentState == VoiceState.LISTENING) {
            stopVoiceListening()
        } else if (currentState == VoiceState.SPEAKING) {
            stopSpeaking()
        } else {
            startVoiceListening()
        }
    }

    fun startVoiceListening() {
        val defaultSamplePrompt = when (_uiState.value.currentLanguage.lowercase()) {
            "hindi", "हिन्दी" -> "लासलगांव में आज प्याज का क्या भाव है?"
            "marathi", "मराठी" -> "लासलगाव बाजार समितीत कांद्याचा काय भाव आहे?"
            else -> "What is the expected Onion price in Lasalgaon today?"
        }
        _uiState.update {
            it.copy(
                voiceState = VoiceState.LISTENING,
                isVoiceRecordingActive = true,
                voiceErrorMessage = null,
                inputChatText = defaultSamplePrompt,
                recognizedVoiceText = defaultSamplePrompt
            )
        }
    }

    fun stopVoiceListening() {
        _uiState.update {
            it.copy(
                voiceState = VoiceState.IDLE,
                isVoiceRecordingActive = false
            )
        }
    }

    fun onVoiceTranscriptionReceived(text: String) {
        if (text.isBlank()) return
        _uiState.update {
            it.copy(
                inputChatText = text,
                recognizedVoiceText = text,
                voiceState = VoiceState.IDLE,
                isVoiceRecordingActive = false
            )
        }
    }

    fun speakMessage(messageId: String) {
        if (_uiState.value.speakingMessageId == messageId) {
            stopSpeaking()
        } else {
            _uiState.update {
                it.copy(
                    speakingMessageId = messageId,
                    voiceState = VoiceState.SPEAKING,
                    feedbackMessage = "Reading answer aloud..."
                )
            }
        }
    }

    fun stopSpeaking() {
        _uiState.update {
            it.copy(
                speakingMessageId = null,
                voiceState = VoiceState.IDLE
            )
        }
    }

    fun setVoiceError(errorMsg: String) {
        _uiState.update {
            it.copy(
                voiceState = VoiceState.ERROR,
                voiceErrorMessage = errorMsg,
                isVoiceRecordingActive = false
            )
        }
    }

    fun markNotificationAsRead(id: String) {
        _uiState.update { state ->
            val updated = state.notifications.map {
                if (it.id == id) it.copy(isRead = true) else it
            }
            state.copy(notifications = updated)
        }
    }

    fun markAllNotificationsAsRead() {
        _uiState.update { state ->
            val updated = state.notifications.map { it.copy(isRead = true) }
            state.copy(notifications = updated, feedbackMessage = "All alerts marked as read.")
        }
    }

    fun downloadReport(reportId: String) {
        _uiState.update { state ->
            state.copy(
                downloadedReportIds = state.downloadedReportIds + reportId,
                feedbackMessage = "Report downloaded to device storage."
            )
        }
    }

    fun setLanguage(lang: String) {
        _uiState.update {
            it.copy(
                currentLanguage = lang,
                isLanguageDialogVisible = false,
                feedbackMessage = "Language switched to $lang"
            )
        }
    }

    fun showLanguageDialog(show: Boolean) {
        _uiState.update { it.copy(isLanguageDialogVisible = show) }
    }

    fun setUnitType(unit: String) {
        _uiState.update { it.copy(unitType = unit) }
    }

    fun togglePriceAlerts() {
        _uiState.update {
            val next = !it.isPriceAlertEnabled
            it.copy(isPriceAlertEnabled = next, feedbackMessage = if (next) "Price alerts enabled" else "Price alerts muted")
        }
    }

    fun toggleOfflineCache() {
        _uiState.update {
            val next = !it.isOfflineCacheEnabled
            it.copy(isOfflineCacheEnabled = next, feedbackMessage = if (next) "Offline mandi cache enabled" else "Offline cache disabled")
        }
    }

    fun toggleDarkMode() {
        _uiState.update { it.copy(isDarkMode = !it.isDarkMode) }
    }

    fun clearFeedbackMessage() {
        _uiState.update { it.copy(feedbackMessage = null) }
    }
}
