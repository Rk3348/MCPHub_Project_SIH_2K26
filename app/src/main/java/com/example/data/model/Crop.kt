package com.example.data.model

enum class CropCategory(val displayName: String) {
    ALL("All Crops"),
    CEREALS("Cereals & Grains"),
    PULSES("Pulses & Legumes"),
    OILSEEDS("Oilseeds"),
    VEGETABLES("Vegetables"),
    FRUITS("Fruits"),
    SPICES("Spices & Cash Crops")
}

enum class DemandLevel(val label: String) {
    HIGH("High Demand"),
    MODERATE("Moderate"),
    LOW("Low Demand")
}

data class Crop(
    val id: String,
    val name: String,
    val hindiName: String,
    val marathiName: String = "",
    val category: CropCategory,
    val currentPrice: Double, // in ₹/quintal
    val previousPrice: Double,
    val mspPrice: Double,
    val minPriceToday: Double,
    val maxPriceToday: Double,
    val arrivalVolumeTonnes: Double,
    val demandLevel: DemandLevel,
    val priceTrend7D: List<Double>,
    val topMandiName: String,
    val season: String,
    val emoji: String,
    val badgeNote: String = ""
) {
    val priceChangeAmount: Double get() = currentPrice - previousPrice
    val priceChangePercent: Double get() = if (previousPrice > 0) ((currentPrice - previousPrice) / previousPrice) * 100 else 0.0
    val isPriceUp: Boolean get() = currentPrice >= previousPrice
    val isAboveMSP: Boolean get() = currentPrice >= mspPrice

    fun getLocalizedName(language: String): String {
        val clean = language.lowercase().trim()
        return when {
            clean == "hi" || clean == "hindi" || clean.contains("हिन्दी") || clean.contains("हिंदी") -> {
                hindiName.ifEmpty { name }
            }
            clean == "mr" || clean == "marathi" || clean.contains("मराठी") -> {
                marathiName.ifEmpty { hindiName.ifEmpty { name } }
            }
            else -> name
        }
    }
}
