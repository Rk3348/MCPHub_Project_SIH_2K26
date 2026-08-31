package com.example.data.model

data class Market(
    val id: String,
    val name: String,
    val district: String,
    val state: String,
    val distanceKm: Int,
    val dailyArrivalTonnes: Double,
    val activeBuyersCount: Int,
    val topCrops: List<String>,
    val isOpen: Boolean,
    val contactPhone: String,
    val averageModalPrice: Double,
    val rating: Double,
    val address: String,
    val timing: String = "06:00 AM - 04:00 PM"
)

data class PricePoint(
    val label: String,
    val actualPrice: Double,
    val predictedPrice: Double? = null,
    val msp: Double = 0.0,
    val volume: Double = 0.0
)

enum class NotificationType {
    PRICE_SURGE,
    MANDI_ALERT,
    WEATHER_ALERT,
    MSP_UPDATE,
    ADVISORY
}

data class NotificationItem(
    val id: String,
    val title: String,
    val message: String,
    val timestamp: String,
    val type: NotificationType,
    val isRead: Boolean = false,
    val cropId: String? = null,
    val actionText: String? = null
)

data class ReportItem(
    val id: String,
    val title: String,
    val category: String,
    val date: String,
    val fileSize: String,
    val summary: String,
    val isDownloaded: Boolean = false,
    val format: String = "PDF"
)

data class FarmerProfile(
    val name: String = "Ramesh Patel",
    val phone: String = "+91 98765 43210",
    val state: String = "Maharashtra",
    val district: String = "Nashik",
    val village: String = "Pimpalgaon",
    val landSizeAcres: Double = 8.5,
    val primaryCrops: List<String> = listOf("Onion", "Tomato", "Wheat", "Soybean"),
    val preferredMandi: String = "Lasalgaon APMC",
    val language: String = "English",
    val memberSince: String = "Oct 2024",
    val kisanId: String = "KISAN-MH-882910"
)

enum class MessageSender {
    USER,
    AI
}

data class ChatMessage(
    val id: String,
    val sender: MessageSender,
    val text: String,
    val timestamp: String,
    val suggestedPrompts: List<String> = emptyList(),
    val relatedCropName: String? = null
)
