package com.example.ui.viewmodel

import android.graphics.Bitmap
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.agronomy.FertilizerRecommendationOutput
import com.example.data.agronomy.MangoPesticideProduct
import com.example.data.agronomy.PesticideCalculationOutput
import com.example.data.local.PreferencesManager
import com.example.data.model.AppLanguage
import com.example.data.model.ChatMessage
import com.example.data.model.DiseaseAnalysisResult
import com.example.data.model.DiseaseReport
import com.example.data.model.FarmerProfile
import com.example.data.model.FarmingNote
import com.example.data.model.FertilizerPlan
import com.example.data.model.MangoWeatherData
import com.example.data.model.PesticideCalc
import com.example.data.repository.MangoAiRepository
import com.example.data.repository.MangoDataRepository
import com.example.data.repository.WeatherRepository
import com.example.util.ConnectivityObserver
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface WeatherUiState {
    data object Loading : WeatherUiState
    data class Success(val data: MangoWeatherData) : WeatherUiState
    data class Error(val message: String) : WeatherUiState
}

sealed interface DiseaseUiState {
    data object Idle : DiseaseUiState
    data object Analyzing : DiseaseUiState
    data class Result(val result: DiseaseAnalysisResult, val imageUri: String?) : DiseaseUiState
    data class Error(val message: String) : DiseaseUiState
}

class MangoMitraViewModel(
    private val currentUserId: String,
    private val dataRepo: MangoDataRepository,
    private val aiRepo: MangoAiRepository,
    private val weatherRepo: WeatherRepository,
    private val prefs: PreferencesManager,
    private val connectivityObserver: ConnectivityObserver
) : ViewModel() {

    val isOnline: StateFlow<Boolean> = connectivityObserver.isOnlineFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), connectivityObserver.isCurrentlyOnline())

    val language: StateFlow<AppLanguage> = prefs.languageFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), AppLanguage.ENGLISH)

    val selectedTaluka: StateFlow<String> = prefs.selectedTalukaFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), "Nashik")

    val profile: StateFlow<FarmerProfile?> = dataRepo.observeProfile(currentUserId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), null)

    val diseaseReports: StateFlow<List<DiseaseReport>> = dataRepo.observeDiseaseReports(currentUserId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val fertilizerPlans: StateFlow<List<FertilizerPlan>> = dataRepo.observeFertilizerPlans(currentUserId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val pesticideCalcs: StateFlow<List<PesticideCalc>> = dataRepo.observePesticideCalcs(currentUserId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val chatMessages: StateFlow<List<ChatMessage>> = dataRepo.observeChatMessages(currentUserId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val farmingNotes: StateFlow<List<FarmingNote>> = dataRepo.observeFarmingNotes(currentUserId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    private val _username = MutableStateFlow("")
    val username: StateFlow<String> = _username.asStateFlow()

    private val _weatherState = MutableStateFlow<WeatherUiState>(WeatherUiState.Loading)
    val weatherState: StateFlow<WeatherUiState> = _weatherState.asStateFlow()

    private val _diseaseState = MutableStateFlow<DiseaseUiState>(DiseaseUiState.Idle)
    val diseaseState: StateFlow<DiseaseUiState> = _diseaseState.asStateFlow()

    private val _diseaseReportSaved = MutableStateFlow(false)
    val diseaseReportSaved: StateFlow<Boolean> = _diseaseReportSaved.asStateFlow()

    private val _streamingAssistantReply = MutableStateFlow<String?>(null)
    val streamingAssistantReply: StateFlow<String?> = _streamingAssistantReply.asStateFlow()

    private val _isChatSending = MutableStateFlow(false)
    val isChatSending: StateFlow<Boolean> = _isChatSending.asStateFlow()

    private val _chatError = MutableStateFlow<String?>(null)
    val chatError: StateFlow<String?> = _chatError.asStateFlow()

    private val _statusMessage = MutableStateFlow<String?>(null)
    val statusMessage: StateFlow<String?> = _statusMessage.asStateFlow()

    private val _profileCheckSettled = MutableStateFlow(false)
    val profileCheckSettled: StateFlow<Boolean> = _profileCheckSettled.asStateFlow()

    init {
        viewModelScope.launch {
            _username.value = dataRepo.getUsername(currentUserId)
        }
        viewModelScope.launch {
            profile.collect {
                _profileCheckSettled.value = true
            }
        }
        viewModelScope.launch {
            refreshWeather(selectedTaluka.value)
        }
        viewModelScope.launch {
            isOnline.collect { online ->
                if (online) {
                    refreshWeather(selectedTaluka.value)
                }
            }
        }
    }

    fun clearStatusMessage() {
        _statusMessage.value = null
    }

    fun clearChatError() {
        _chatError.value = null
    }

    fun setLanguage(lang: AppLanguage) {
        viewModelScope.launch {
            prefs.setLanguage(lang, markSelected = true)
            val currentProf = profile.value
            if (currentProf != null && currentProf.preferredLanguage != lang.code) {
                dataRepo.saveProfile(currentProf.copy(preferredLanguage = lang.code))
            }
        }
    }

    fun saveFarmerProfile(
        farmerName: String,
        mobileNumber: String,
        village: String,
        district: String,
        preferredLanguage: AppLanguage,
        orchardAreaAcres: Double,
        mangoVariety: String,
        orchardAgeYears: Long,
        onComplete: (Boolean, String?) -> Unit
    ) {
        viewModelScope.launch {
            prefs.setLanguage(preferredLanguage, markSelected = true)
            val updated = (profile.value ?: FarmerProfile()).copy(
                userId = currentUserId,
                username = profile.value?.username?.ifBlank { _username.value } ?: _username.value,
                farmerName = farmerName.trim(),
                mobileNumber = mobileNumber.trim(),
                village = village.trim(),
                district = district.trim().ifBlank { "Nashik" },
                preferredLanguage = preferredLanguage.code,
                orchardAreaAcres = orchardAreaAcres,
                mangoVariety = mangoVariety.trim(),
                orchardAgeYears = orchardAgeYears
            )
            val result = dataRepo.saveProfile(updated)
            if (result.isSuccess) {
                onComplete(true, null)
            } else {
                onComplete(false, result.exceptionOrNull()?.localizedMessage ?: "Failed to save profile")
            }
        }
    }

    fun selectTalukaAndRefreshWeather(talukaNameEn: String) {
        viewModelScope.launch {
            prefs.setSelectedTaluka(talukaNameEn)
            refreshWeather(talukaNameEn)
        }
    }

    fun refreshWeather(talukaNameEn: String = selectedTaluka.value) {
        viewModelScope.launch {
            val cached = weatherRepo.getCachedWeather()
            if (cached != null && _weatherState.value is WeatherUiState.Loading) {
                _weatherState.value = WeatherUiState.Success(cached)
            }
            if (!isOnline.value) {
                if (cached != null) {
                    _weatherState.value = WeatherUiState.Success(cached.copy(isFromCache = true))
                } else {
                    _weatherState.value = WeatherUiState.Error("Offline: Live weather requires an internet connection.")
                }
                return@launch
            }
            _weatherState.value = WeatherUiState.Loading
            val res = weatherRepo.fetchLiveWeather(talukaNameEn)
            _weatherState.value = res.fold(
                onSuccess = { WeatherUiState.Success(it) },
                onFailure = { err ->
                    if (cached != null) {
                        WeatherUiState.Success(cached.copy(isFromCache = true))
                    } else {
                        WeatherUiState.Error(err.localizedMessage ?: "Unable to load Nashik weather.")
                    }
                }
            )
        }
    }

    fun analyzeMangoSample(bitmap: Bitmap, plantPart: String, persistedImageUri: String?) {
        if (!isOnline.value) {
            _diseaseState.value = DiseaseUiState.Error("Internet connection is required for AI disease analysis.")
            return
        }
        viewModelScope.launch {
            _diseaseReportSaved.value = false
            _diseaseState.value = DiseaseUiState.Analyzing
            try {
                val result = aiRepo.analyzeMangoDisease(bitmap, plantPart, language.value)
                _diseaseState.value = DiseaseUiState.Result(result, persistedImageUri)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _diseaseState.value = DiseaseUiState.Error(
                    e.localizedMessage ?: "AI disease analysis failed. Please try again."
                )
            }
        }
    }

    fun resetDiseaseAnalysis() {
        _diseaseState.value = DiseaseUiState.Idle
        _diseaseReportSaved.value = false
    }

    fun saveCurrentDiseaseReport(plantPart: String) {
        val current = _diseaseState.value as? DiseaseUiState.Result ?: return
        val r = current.result
        val isUncertain = !r.isMangoRelated ||
            r.confidenceLevel.equals("LOW", ignoreCase = true) ||
            r.confidencePercent < 60

        viewModelScope.launch {
            val report = DiseaseReport(
                userId = currentUserId,
                detectedDisease = r.detectedCondition,
                confidence = (r.confidencePercent / 100.0).coerceIn(0.0, 1.0),
                uncertain = isUncertain,
                plantPart = plantPart,
                description = r.description,
                symptoms = r.symptoms,
                causes = r.possibleCauses,
                prevention = r.preventionMethods,
                treatment = r.recommendedTreatments,
                precautions = r.farmingPrecautions,
                language = language.value.code,
                imageUri = current.imageUri
            )
            dataRepo.saveDiseaseReport(report).onSuccess {
                _diseaseReportSaved.value = true
            }.onFailure { err ->
                _statusMessage.value = err.localizedMessage ?: "Failed to save disease report."
            }
        }
    }

    fun deleteDiseaseReport(id: String) {
        viewModelScope.launch {
            dataRepo.deleteDiseaseReport(currentUserId, id)
        }
    }

    fun saveFertilizerPlan(
        ageYears: Long,
        variety: String,
        soilType: String,
        soilPh: Double?,
        areaAcres: Double,
        growthStage: String,
        soilTestSummary: String?,
        output: FertilizerRecommendationOutput
    ) {
        viewModelScope.launch {
            val plan = FertilizerPlan(
                userId = currentUserId,
                orchardAgeYears = ageYears,
                variety = variety,
                soilType = soilType,
                soilPh = soilPh,
                orchardAreaAcres = areaAcres,
                growthStage = growthStage,
                soilTestSummary = soilTestSummary,
                nutrientSummary = output.nutrientSummary,
                fertilizerOptions = output.fertilizerOptions,
                applicationTiming = output.applicationTiming,
                applicationMethod = output.applicationMethod,
                precautions = output.precautions
            )
            dataRepo.saveFertilizerPlan(plan).onSuccess {
                _statusMessage.value = "Fertilizer plan saved."
            }.onFailure {
                _statusMessage.value = it.localizedMessage ?: "Failed to save plan."
            }
        }
    }

    fun deleteFertilizerPlan(id: String) {
        viewModelScope.launch {
            dataRepo.deleteFertilizerPlan(currentUserId, id)
        }
    }

    fun savePesticideCalc(
        product: MangoPesticideProduct,
        dosage: Double,
        isTankMode: Boolean,
        inputQuantity: Double,
        output: PesticideCalculationOutput
    ) {
        viewModelScope.launch {
            val calc = PesticideCalc(
                userId = currentUserId,
                targetPestOrDisease = product.pestOrDiseaseEn,
                productName = product.productName,
                labelDosage = dosage,
                dosageUnit = product.dosageUnit,
                inputMode = if (isTankMode) "TANK" else "AREA",
                inputQuantity = inputQuantity,
                requiredPesticideAmount = output.requiredPesticideAmount,
                requiredPesticideUnit = output.requiredPesticideUnit,
                requiredWaterLiters = output.requiredWaterLiters,
                explanation = output.explanation
            )
            dataRepo.savePesticideCalc(calc).onSuccess {
                _statusMessage.value = "Pesticide calculation saved."
            }.onFailure {
                _statusMessage.value = it.localizedMessage ?: "Failed to save calculation."
            }
        }
    }

    fun deletePesticideCalc(id: String) {
        viewModelScope.launch {
            dataRepo.deletePesticideCalc(currentUserId, id)
        }
    }

    fun sendChatMessage(text: String) {
        val clean = text.trim()
        if (clean.isBlank() || _isChatSending.value) return
        if (!isOnline.value) {
            _chatError.value = "Internet connection is required to chat with MangoMitra AI."
            return
        }

        viewModelScope.launch {
            _chatError.value = null
            _isChatSending.value = true
            _streamingAssistantReply.value = ""

            val lang = language.value
            val currentHistory = chatMessages.value
            val userMsg = ChatMessage(
                userId = currentUserId,
                sender = "user",
                text = clean,
                language = lang.code
            )
            dataRepo.saveChatMessage(userMsg)

            try {
                var finalReply = ""
                aiRepo.streamMangoChatReply(
                    historyMessages = currentHistory,
                    userMessage = clean,
                    language = lang,
                    farmerVillage = profile.value?.village ?: "Nashik",
                    mangoVariety = profile.value?.mangoVariety ?: "Kesar"
                ).collect { partial ->
                    finalReply = partial
                    _streamingAssistantReply.value = partial
                }

                if (finalReply.isNotBlank()) {
                    val botMsg = ChatMessage(
                        userId = currentUserId,
                        sender = "assistant",
                        text = finalReply,
                        language = lang.code
                    )
                    dataRepo.saveChatMessage(botMsg)
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _chatError.value = e.localizedMessage ?: "Unable to reach MangoMitra AI."
            } finally {
                _streamingAssistantReply.value = null
                _isChatSending.value = false
            }
        }
    }

    fun clearChatHistory() {
        viewModelScope.launch {
            dataRepo.clearChatHistory(currentUserId)
        }
    }

    fun saveFarmingNote(title: String, content: String, category: String) {
        viewModelScope.launch {
            val note = FarmingNote(
                userId = currentUserId,
                title = title.trim(),
                content = content.trim(),
                category = category
            )
            dataRepo.saveFarmingNote(note).onSuccess {
                _statusMessage.value = "Note saved."
            }.onFailure {
                _statusMessage.value = it.localizedMessage ?: "Failed to save note."
            }
        }
    }

    fun deleteFarmingNote(id: String) {
        viewModelScope.launch {
            dataRepo.deleteFarmingNote(currentUserId, id)
        }
    }
}
