package com.example.data.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.example.data.model.ChatMessage
import com.example.data.model.DiseaseReport
import com.example.data.model.FarmerProfile
import com.example.data.model.FarmingNote
import com.example.data.model.FertilizerPlan
import com.example.data.model.PesticideCalc

@Entity(
    tableName = "local_accounts",
    indices = [Index(value = ["username"], unique = true)]
)
data class LocalAccountEntity(
    @PrimaryKey val userId: String,
    val username: String,
    val displayUsername: String,
    val passwordHash: String,
    val passwordSalt: String,
    val recoveryQuestion: String,
    val recoveryAnswerHash: String,
    val recoveryAnswerSalt: String,
    val createdAtMillis: Long
)

@Entity(tableName = "local_profiles")
data class LocalProfileEntity(
    @PrimaryKey val userId: String,
    val username: String,
    val farmerName: String,
    val mobileNumber: String,
    val village: String,
    val district: String,
    val preferredLanguage: String,
    val orchardAreaAcres: Double,
    val mangoVariety: String,
    val orchardAgeYears: Long,
    val updatedAtMillis: Long
) {
    fun toDomain(): FarmerProfile = FarmerProfile(
        id = userId,
        userId = userId,
        username = username,
        farmerName = farmerName,
        mobileNumber = mobileNumber,
        village = village,
        district = district,
        preferredLanguage = preferredLanguage,
        orchardAreaAcres = orchardAreaAcres,
        mangoVariety = mangoVariety,
        orchardAgeYears = orchardAgeYears,
        createdAtMillis = updatedAtMillis,
        updatedAtMillis = updatedAtMillis
    )
}

@Entity(tableName = "local_disease_reports")
data class LocalDiseaseReportEntity(
    @PrimaryKey val id: String,
    val userId: String,
    val detectedDisease: String,
    val confidence: Double,
    val uncertain: Boolean,
    val plantPart: String,
    val description: String,
    val symptomsJoined: String,
    val causesJoined: String,
    val preventionJoined: String,
    val treatmentJoined: String,
    val precautionsJoined: String,
    val language: String,
    val imageUri: String?,
    val createdAtMillis: Long
) {
    fun toDomain(): DiseaseReport = DiseaseReport(
        id = id,
        userId = userId,
        detectedDisease = detectedDisease,
        confidence = confidence,
        uncertain = uncertain,
        plantPart = plantPart,
        description = description,
        symptoms = decodeList(symptomsJoined),
        causes = decodeList(causesJoined),
        prevention = decodeList(preventionJoined),
        treatment = decodeList(treatmentJoined),
        precautions = decodeList(precautionsJoined),
        language = language,
        imageUri = imageUri,
        createdAtMillis = createdAtMillis,
        updatedAtMillis = createdAtMillis
    )
}

@Entity(tableName = "local_fertilizer_plans")
data class LocalFertilizerPlanEntity(
    @PrimaryKey val id: String,
    val userId: String,
    val orchardAgeYears: Long,
    val variety: String,
    val soilType: String,
    val soilPh: Double?,
    val orchardAreaAcres: Double,
    val growthStage: String,
    val soilTestSummary: String?,
    val nutrientSummary: String,
    val fertilizerOptions: String,
    val applicationTiming: String,
    val applicationMethod: String,
    val precautions: String,
    val createdAtMillis: Long
) {
    fun toDomain(): FertilizerPlan = FertilizerPlan(
        id = id,
        userId = userId,
        orchardAgeYears = orchardAgeYears,
        variety = variety,
        soilType = soilType,
        soilPh = soilPh,
        orchardAreaAcres = orchardAreaAcres,
        growthStage = growthStage,
        soilTestSummary = soilTestSummary,
        nutrientSummary = nutrientSummary,
        fertilizerOptions = fertilizerOptions,
        applicationTiming = applicationTiming,
        applicationMethod = applicationMethod,
        precautions = precautions,
        createdAtMillis = createdAtMillis,
        updatedAtMillis = createdAtMillis
    )
}

@Entity(tableName = "local_pesticide_calcs")
data class LocalPesticideCalcEntity(
    @PrimaryKey val id: String,
    val userId: String,
    val targetPestOrDisease: String,
    val productName: String,
    val labelDosage: Double,
    val dosageUnit: String,
    val inputMode: String,
    val inputQuantity: Double,
    val requiredPesticideAmount: Double,
    val requiredPesticideUnit: String,
    val requiredWaterLiters: Double,
    val explanation: String,
    val createdAtMillis: Long
) {
    fun toDomain(): PesticideCalc = PesticideCalc(
        id = id,
        userId = userId,
        targetPestOrDisease = targetPestOrDisease,
        productName = productName,
        labelDosage = labelDosage,
        dosageUnit = dosageUnit,
        inputMode = inputMode,
        inputQuantity = inputQuantity,
        requiredPesticideAmount = requiredPesticideAmount,
        requiredPesticideUnit = requiredPesticideUnit,
        requiredWaterLiters = requiredWaterLiters,
        explanation = explanation,
        createdAtMillis = createdAtMillis,
        updatedAtMillis = createdAtMillis
    )
}

@Entity(tableName = "local_chat_messages")
data class LocalChatMessageEntity(
    @PrimaryKey val id: String,
    val userId: String,
    val sender: String,
    val text: String,
    val language: String,
    val createdAtMillis: Long
) {
    fun toDomain(): ChatMessage = ChatMessage(
        id = id,
        userId = userId,
        sender = sender,
        text = text,
        language = language,
        createdAtMillis = createdAtMillis,
        updatedAtMillis = createdAtMillis
    )
}

@Entity(tableName = "local_farming_notes")
data class LocalFarmingNoteEntity(
    @PrimaryKey val id: String,
    val userId: String,
    val title: String,
    val content: String,
    val category: String,
    val createdAtMillis: Long
) {
    fun toDomain(): FarmingNote = FarmingNote(
        id = id,
        userId = userId,
        title = title,
        content = content,
        category = category,
        createdAtMillis = createdAtMillis,
        updatedAtMillis = createdAtMillis
    )
}

private const val LIST_DELIM = "\n|||\n"

fun encodeList(items: List<String>): String = items.joinToString(LIST_DELIM)

fun decodeList(raw: String): List<String> =
    if (raw.isBlank()) emptyList() else raw.split(LIST_DELIM).filter { it.isNotBlank() }
