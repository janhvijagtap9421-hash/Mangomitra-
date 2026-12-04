package com.example.data.repository

import com.example.data.local.LocalAccountEntity
import com.example.data.local.LocalChatMessageEntity
import com.example.data.local.LocalDiseaseReportEntity
import com.example.data.local.LocalFarmingNoteEntity
import com.example.data.local.LocalFertilizerPlanEntity
import com.example.data.local.LocalPesticideCalcEntity
import com.example.data.local.LocalProfileEntity
import com.example.data.local.MangoDao
import com.example.data.local.PreferencesManager
import com.example.data.local.encodeList
import com.example.data.model.AppLanguage
import com.example.data.model.ChatMessage
import com.example.data.model.DiseaseReport
import com.example.data.model.FarmerProfile
import com.example.data.model.FarmingNote
import com.example.data.model.FertilizerPlan
import com.example.data.model.PesticideCalc
import com.example.ui.auth.LocalPasswordHasher
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.util.UUID

class MangoDataRepository(
    private val dao: MangoDao,
    private val prefs: PreferencesManager
) {
    // --- Local Account Auth ---
    suspend fun registerAccount(
        username: String,
        password: String,
        confirmPassword: String,
        recoveryQuestion: String,
        recoveryAnswer: String
    ): Result<String> = withContext(Dispatchers.IO) {
        try {
            val normalizedUser = LocalPasswordHasher.normalizeUsername(username)
            if (!LocalPasswordHasher.isValidUsername(normalizedUser)) {
                return@withContext Result.failure(
                    IllegalArgumentException("Username must be 3–32 characters (letters, numbers, _, ., -).")
                )
            }
            if (!LocalPasswordHasher.isValidPassword(password)) {
                return@withContext Result.failure(
                    IllegalArgumentException("Password must be at least 6 characters.")
                )
            }
            if (password != confirmPassword) {
                return@withContext Result.failure(
                    IllegalArgumentException("Passwords do not match.")
                )
            }
            if (recoveryQuestion.trim().isBlank() || recoveryAnswer.trim().length < 2) {
                return@withContext Result.failure(
                    IllegalArgumentException("Please enter a security question and answer (min 2 chars).")
                )
            }
            if (dao.getAccountByUsername(normalizedUser) != null) {
                return@withContext Result.failure(
                    IllegalStateException("This username is already taken. Please choose another.")
                )
            }

            val userId = "local_${UUID.randomUUID()}"
            val now = System.currentTimeMillis()
            val pwdSalted = LocalPasswordHasher.hashSecret(password)
            val ansSalted = LocalPasswordHasher.hashSecret(recoveryAnswer.trim().lowercase())

            val account = LocalAccountEntity(
                userId = userId,
                username = normalizedUser,
                displayUsername = username.trim(),
                passwordHash = pwdSalted.hashBase64,
                passwordSalt = pwdSalted.saltBase64,
                recoveryQuestion = recoveryQuestion.trim(),
                recoveryAnswerHash = ansSalted.hashBase64,
                recoveryAnswerSalt = ansSalted.saltBase64,
                createdAtMillis = now
            )
            dao.insertAccount(account)
            prefs.setActiveUserId(userId)
            Result.success(userId)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun login(username: String, password: String): Result<String> = withContext(Dispatchers.IO) {
        try {
            val normalized = LocalPasswordHasher.normalizeUsername(username)
            if (normalized.isBlank() || password.isEmpty()) {
                return@withContext Result.failure(
                    IllegalArgumentException("Please enter both username and password.")
                )
            }
            val account = dao.getAccountByUsername(normalized)
                ?: return@withContext Result.failure(
                    IllegalArgumentException("Invalid username or password.")
                )
            val valid = LocalPasswordHasher.verifySecret(
                secret = password,
                saltBase64 = account.passwordSalt,
                expectedHashBase64 = account.passwordHash
            )
            if (!valid) {
                return@withContext Result.failure(
                    IllegalArgumentException("Invalid username or password.")
                )
            }
            prefs.setActiveUserId(account.userId)
            Result.success(account.userId)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getRecoveryQuestionForUsername(username: String): Result<String> = withContext(Dispatchers.IO) {
        try {
            val normalized = LocalPasswordHasher.normalizeUsername(username)
            val account = dao.getAccountByUsername(normalized)
                ?: return@withContext Result.failure(
                    IllegalArgumentException("No account found for that username.")
                )
            Result.success(account.recoveryQuestion)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun resetPassword(
        username: String,
        recoveryAnswer: String,
        newPassword: String,
        confirmNewPassword: String
    ): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val normalized = LocalPasswordHasher.normalizeUsername(username)
            val account = dao.getAccountByUsername(normalized)
                ?: return@withContext Result.failure(
                    IllegalArgumentException("No account found for that username.")
                )
            if (!LocalPasswordHasher.isValidPassword(newPassword)) {
                return@withContext Result.failure(
                    IllegalArgumentException("New password must be at least 6 characters.")
                )
            }
            if (newPassword != confirmNewPassword) {
                return@withContext Result.failure(
                    IllegalArgumentException("Passwords do not match.")
                )
            }
            val answerOk = LocalPasswordHasher.verifySecret(
                secret = recoveryAnswer.trim().lowercase(),
                saltBase64 = account.recoveryAnswerSalt,
                expectedHashBase64 = account.recoveryAnswerHash
            )
            if (!answerOk) {
                return@withContext Result.failure(
                    IllegalArgumentException("Security answer did not match.")
                )
            }
            val newSalted = LocalPasswordHasher.hashSecret(newPassword)
            dao.updateAccountPassword(account.userId, newSalted.hashBase64, newSalted.saltBase64)
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun logout() {
        prefs.setActiveUserId(null)
    }

    suspend fun getUsername(userId: String): String = withContext(Dispatchers.IO) {
        dao.getAccountById(userId)?.displayUsername.orEmpty()
    }

    // --- Profile ---
    fun observeProfile(userId: String): Flow<FarmerProfile?> {
        if (userId.isBlank()) return flow { emit(null) }
        return dao.observeProfile(userId).map { it?.toDomain() }
    }

    suspend fun saveProfile(profile: FarmerProfile): Result<Unit> = withContext(Dispatchers.IO) {
        val cleanName = profile.farmerName.trim()
        val cleanVillage = profile.village.trim()
        if (cleanName.length < 2 || cleanVillage.isBlank()) {
            return@withContext Result.failure(IllegalArgumentException("Farmer name and village are required."))
        }
        try {
            val username = profile.username.ifBlank { dao.getAccountById(profile.userId)?.displayUsername.orEmpty() }
            dao.upsertProfile(profile.copy(username = username).toEntity())
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // --- Disease Reports ---
    fun observeDiseaseReports(userId: String): Flow<List<DiseaseReport>> {
        if (userId.isBlank()) return flow { emit(emptyList()) }
        return dao.observeDiseaseReports(userId).map { list -> list.map { it.toDomain() } }
    }

    suspend fun saveDiseaseReport(report: DiseaseReport): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val docId = report.id.ifBlank { UUID.randomUUID().toString() }
            dao.upsertDiseaseReport(report.copy(id = docId).toEntity())
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun deleteDiseaseReport(userId: String, reportId: String): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            dao.deleteDiseaseReport(userId, reportId)
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // --- Fertilizer Plans ---
    fun observeFertilizerPlans(userId: String): Flow<List<FertilizerPlan>> {
        if (userId.isBlank()) return flow { emit(emptyList()) }
        return dao.observeFertilizerPlans(userId).map { list -> list.map { it.toDomain() } }
    }

    suspend fun saveFertilizerPlan(plan: FertilizerPlan): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val docId = plan.id.ifBlank { UUID.randomUUID().toString() }
            dao.upsertFertilizerPlan(plan.copy(id = docId).toEntity())
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun deleteFertilizerPlan(userId: String, planId: String): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            dao.deleteFertilizerPlan(userId, planId)
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // --- Pesticide Calcs ---
    fun observePesticideCalcs(userId: String): Flow<List<PesticideCalc>> {
        if (userId.isBlank()) return flow { emit(emptyList()) }
        return dao.observePesticideCalcs(userId).map { list -> list.map { it.toDomain() } }
    }

    suspend fun savePesticideCalc(calc: PesticideCalc): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val docId = calc.id.ifBlank { UUID.randomUUID().toString() }
            dao.upsertPesticideCalc(calc.copy(id = docId).toEntity())
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun deletePesticideCalc(userId: String, calcId: String): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            dao.deletePesticideCalc(userId, calcId)
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // --- Chat Messages ---
    fun observeChatMessages(userId: String): Flow<List<ChatMessage>> {
        if (userId.isBlank()) return flow { emit(emptyList()) }
        return dao.observeChatMessages(userId).map { list -> list.map { it.toDomain() } }
    }

    suspend fun saveChatMessage(message: ChatMessage): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val docId = message.id.ifBlank { UUID.randomUUID().toString() }
            dao.upsertChatMessage(message.copy(id = docId).toEntity())
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun clearChatHistory(userId: String): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            dao.deleteAllChatMessages(userId)
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // --- Farming Notes ---
    fun observeFarmingNotes(userId: String): Flow<List<FarmingNote>> {
        if (userId.isBlank()) return flow { emit(emptyList()) }
        return dao.observeFarmingNotes(userId).map { list -> list.map { it.toDomain() } }
    }

    suspend fun saveFarmingNote(note: FarmingNote): Result<Unit> = withContext(Dispatchers.IO) {
        if (note.title.trim().isBlank() || note.content.trim().isBlank()) {
            return@withContext Result.failure(IllegalArgumentException("Note title and content are required."))
        }
        try {
            val docId = note.id.ifBlank { UUID.randomUUID().toString() }
            dao.upsertFarmingNote(note.copy(id = docId).toEntity())
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun deleteFarmingNote(userId: String, noteId: String): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            dao.deleteFarmingNote(userId, noteId)
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}

private fun FarmerProfile.toEntity(): LocalProfileEntity =
    LocalProfileEntity(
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
        updatedAtMillis = System.currentTimeMillis()
    )

private fun DiseaseReport.toEntity(): LocalDiseaseReportEntity =
    LocalDiseaseReportEntity(
        id = id,
        userId = userId,
        detectedDisease = detectedDisease,
        confidence = confidence,
        uncertain = uncertain,
        plantPart = plantPart,
        description = description,
        symptomsJoined = encodeList(symptoms),
        causesJoined = encodeList(causes),
        preventionJoined = encodeList(prevention),
        treatmentJoined = encodeList(treatment),
        precautionsJoined = encodeList(precautions),
        language = language,
        imageUri = imageUri,
        createdAtMillis = createdAtMillis
    )

private fun FertilizerPlan.toEntity(): LocalFertilizerPlanEntity =
    LocalFertilizerPlanEntity(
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
        createdAtMillis = createdAtMillis
    )

private fun PesticideCalc.toEntity(): LocalPesticideCalcEntity =
    LocalPesticideCalcEntity(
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
        createdAtMillis = createdAtMillis
    )

private fun ChatMessage.toEntity(): LocalChatMessageEntity =
    LocalChatMessageEntity(
        id = id,
        userId = userId,
        sender = sender,
        text = text,
        language = language,
        createdAtMillis = createdAtMillis
    )

private fun FarmingNote.toEntity(): LocalFarmingNoteEntity =
    LocalFarmingNoteEntity(
        id = id,
        userId = userId,
        title = title,
        content = content,
        category = category,
        createdAtMillis = createdAtMillis
    )
