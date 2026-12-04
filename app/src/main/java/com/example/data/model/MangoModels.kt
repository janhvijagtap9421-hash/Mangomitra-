package com.example.data.model

enum class AppLanguage(val code: String, val nativeLabel: String) {
    ENGLISH("en", "English"),
    MARATHI("mr", "मराठी"),
    HINDI("hi", "हिंदी");

    companion object {
        fun fromCode(code: String?): AppLanguage =
            entries.firstOrNull { it.code == code } ?: ENGLISH
    }
}

data class FarmerProfile(
    val id: String = "",
    val userId: String = "",
    val username: String = "",
    val farmerName: String = "",
    val mobileNumber: String = "",
    val village: String = "",
    val district: String = "Nashik",
    val preferredLanguage: String = "en",
    val orchardAreaAcres: Double = 2.0,
    val mangoVariety: String = "Kesar",
    val orchardAgeYears: Long = 5L,
    val createdAtMillis: Long = System.currentTimeMillis(),
    val updatedAtMillis: Long = System.currentTimeMillis()
)

data class DiseaseReport(
    val id: String = "",
    val userId: String = "",
    val detectedDisease: String = "",
    val confidence: Double = 0.0,
    val uncertain: Boolean = false,
    val plantPart: String = "Leaf",
    val description: String = "",
    val symptoms: List<String> = emptyList(),
    val causes: List<String> = emptyList(),
    val prevention: List<String> = emptyList(),
    val treatment: List<String> = emptyList(),
    val precautions: List<String> = emptyList(),
    val language: String = "en",
    val imageUri: String? = null,
    val createdAtMillis: Long = System.currentTimeMillis(),
    val updatedAtMillis: Long = System.currentTimeMillis()
)

data class FertilizerPlan(
    val id: String = "",
    val userId: String = "",
    val orchardAgeYears: Long = 5L,
    val variety: String = "Kesar",
    val soilType: String = "Medium Black",
    val soilPh: Double? = null,
    val orchardAreaAcres: Double = 2.0,
    val growthStage: String = "Post-harvest",
    val soilTestSummary: String? = null,
    val nutrientSummary: String = "",
    val fertilizerOptions: String = "",
    val applicationTiming: String = "",
    val applicationMethod: String = "",
    val precautions: String = "",
    val createdAtMillis: Long = System.currentTimeMillis(),
    val updatedAtMillis: Long = System.currentTimeMillis()
)

data class PesticideCalc(
    val id: String = "",
    val userId: String = "",
    val targetPestOrDisease: String = "",
    val productName: String = "",
    val labelDosage: Double = 0.0,
    val dosageUnit: String = "g/L",
    val inputMode: String = "TANK",
    val inputQuantity: Double = 100.0,
    val requiredPesticideAmount: Double = 0.0,
    val requiredPesticideUnit: String = "g",
    val requiredWaterLiters: Double = 100.0,
    val explanation: String = "",
    val createdAtMillis: Long = System.currentTimeMillis(),
    val updatedAtMillis: Long = System.currentTimeMillis()
)

data class ChatMessage(
    val id: String = "",
    val userId: String = "",
    val sender: String = "user",
    val text: String = "",
    val language: String = "en",
    val createdAtMillis: Long = System.currentTimeMillis(),
    val updatedAtMillis: Long = System.currentTimeMillis()
)

data class FarmingNote(
    val id: String = "",
    val userId: String = "",
    val title: String = "",
    val content: String = "",
    val category: String = "Orchard",
    val createdAtMillis: Long = System.currentTimeMillis(),
    val updatedAtMillis: Long = System.currentTimeMillis()
)

data class DiseaseAnalysisResult(
    val isMangoRelated: Boolean,
    val detectedCondition: String,
    val confidencePercent: Int,
    val confidenceLevel: String,
    val description: String,
    val symptoms: List<String>,
    val possibleCauses: List<String>,
    val preventionMethods: List<String>,
    val recommendedTreatments: List<String>,
    val farmingPrecautions: List<String>
)

data class NashikTaluka(
    val nameEn: String,
    val nameMr: String,
    val nameHi: String,
    val latitude: Double,
    val longitude: Double
) {
    fun displayName(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> nameEn
        AppLanguage.MARATHI -> nameMr
        AppLanguage.HINDI -> nameHi
    }
}

data class DailyForecast(
    val dateLabel: String,
    val weatherCode: Int,
    val tempMaxC: Double,
    val tempMinC: Double,
    val rainProbPercent: Int,
    val windMaxKmh: Double
)

data class MangoWeatherData(
    val talukaName: String,
    val currentTempC: Double,
    val humidityPercent: Int,
    val windSpeedKmh: Double,
    val rainProbabilityPercent: Int,
    val weatherCode: Int,
    val dailyForecast: List<DailyForecast>,
    val fetchedAtMillis: Long,
    val isFromCache: Boolean = false
)
