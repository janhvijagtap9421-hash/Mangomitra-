package com.example.data.repository

import android.graphics.Bitmap
import android.util.Log
import com.example.data.model.AppLanguage
import com.example.data.model.ChatMessage
import com.example.data.model.DiseaseAnalysisResult
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.withTimeout
import org.json.JSONObject

class MangoAiRepository {

    private val diseaseSchema = Schema.obj(
        properties = mapOf(
            "isMangoRelated" to Schema.boolean(description = "True only if the image clearly shows a mango leaf, fruit, flower panicle, or branch."),
            "detectedCondition" to Schema.string(description = "Detected mango disease or condition (e.g., Mango Anthracnose, Powdery Mildew, Mango Bacterial Canker, Mango Dieback, Mango Sooty Mould, Healthy Mango Plant, or Uncertain / Unclear Image)."),
            "confidencePercent" to Schema.integer(description = "Estimated confidence integer from 0 to 100. Use <= 45 if blurry, dark, ambiguous, or non-mango."),
            "confidenceLevel" to Schema.enumeration(
                values = listOf("HIGH", "MEDIUM", "LOW"),
                description = "HIGH (>=75%), MEDIUM (55-74%), LOW (<55% or unclear)."
            ),
            "description" to Schema.string(description = "Concise farmer-friendly description of the condition in the requested language."),
            "symptoms" to Schema.array(items = Schema.string(), description = "Observed mango symptoms."),
            "possibleCauses" to Schema.array(items = Schema.string(), description = "Pathogen or orchard environmental causes."),
            "preventionMethods" to Schema.array(items = Schema.string(), description = "Orchard prevention steps."),
            "recommendedTreatments" to Schema.array(items = Schema.string(), description = "Verified mango treatment guidance (no unsafe mixing)."),
            "farmingPrecautions" to Schema.array(items = Schema.string(), description = "Safety, PPE, and expert verification precautions.")
        )
    )

    private fun createDiseaseModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = diseaseSchema
                maxOutputTokens = 4096
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            },
            systemInstruction = content {
                text(
                    "You are MangoMitra's mango plant pathology assistant for Nashik, Maharashtra, India. " +
                    "Analyze ONLY mango plant samples (leaves, fruits, panicles, twigs) for mango diseases such as " +
                    "Mango Anthracnose, Powdery Mildew, Mango Bacterial Canker, Mango Dieback, Mango Sooty Mould, " +
                    "Red Rust, or Healthy Mango Plant. Never fabricate certainty: if the image is blurry, poorly lit, " +
                    "or not a mango plant part, set isMangoRelated=false or confidenceLevel='LOW' and confidencePercent <= 45."
                )
            }
        )

    private val primaryDiseaseModel by lazy {
        createDiseaseModel("gemini-4-hydrogen", ThinkingLevel.LOW)
    }

    private val fallbackDiseaseModel by lazy {
        createDiseaseModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL)
    }

    private fun createChatModel(
        modelName: String,
        level: ThinkingLevel,
        language: AppLanguage,
        farmerVillage: String,
        mangoVariety: String
    ): GenerativeModel {
        val langInstruction = when (language) {
            AppLanguage.MARATHI -> "Respond ONLY in simple, respectful Marathi (मराठी) suitable for farmers in Nashik."
            AppLanguage.HINDI -> "Respond ONLY in simple, respectful Hindi (हिंदी) suitable for farmers in Nashik."
            AppLanguage.ENGLISH -> "Respond ONLY in clear, farmer-friendly English tailored to Nashik mango growers."
        }
        return Firebase.ai.generativeModel(
            modelName = modelName,
            generationConfig = generationConfig {
                maxOutputTokens = 4096
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            },
            systemInstruction = content {
                text(
                    "You are MangoMitra AI, an expert regional mango farming assistant specifically for Nashik district, Maharashtra, India. " +
                    "Farmer context: Village/Taluka = ${farmerVillage.ifBlank { "Nashik" }}, Primary Variety = ${mangoVariety.ifBlank { "Kesar" }}. " +
                    "$langInstruction\n" +
                    "STRICT SCOPE RULE: Answer ONLY questions related to MANGO farming (cultivation, varieties, soil, irrigation, flowering/mohar, fruit set, fruit development, mango diseases, mango pests, mango fertilizers, harvesting, and orchard management). " +
                    "If the user asks about grapes, onions, tomatoes, pomegranates, maize, or any non-mango crop or off-topic subject, politely refuse and explain in the selected language that MangoMitra specializes exclusively in mango farming. " +
                    "Never invent unsafe chemical mixtures or unsupported dosages; advise verifying chemical sprays with KVK Nashik or an agricultural officer."
                )
            }
        )
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) {
            return true
        }
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { phrase -> phrase in message }
        }
        return false
    }

    private suspend fun <T> runWithFallback(
        primary: GenerativeModel,
        fallback: GenerativeModel,
        block: suspend (GenerativeModel) -> T
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primary) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) {
                throw e
            }
            Log.w(TAG, "Primary model hit transient error; falling back", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallback) }
    }

    suspend fun analyzeMangoDisease(
        bitmap: Bitmap,
        plantPart: String,
        language: AppLanguage
    ): DiseaseAnalysisResult {
        val targetLangName = when (language) {
            AppLanguage.MARATHI -> "Marathi (मराठी)"
            AppLanguage.HINDI -> "Hindi (हिंदी)"
            AppLanguage.ENGLISH -> "English"
        }

        val prompt = content {
            image(bitmap)
            text(
                "Analyze this $plantPart image for mango diseases (such as Mango Anthracnose, Powdery Mildew, " +
                "Mango Bacterial Canker, Mango Dieback, Mango Sooty Mould, or Healthy Mango Plant). " +
                "Write all descriptive text fields (detectedCondition, description, symptoms, possibleCauses, " +
                "preventionMethods, recommendedTreatments, farmingPrecautions) in $targetLangName. " +
                "Keep confidenceLevel strictly as HIGH, MEDIUM, or LOW."
            )
        }

        val jsonString = runWithFallback(
            primary = primaryDiseaseModel,
            fallback = fallbackDiseaseModel
        ) { model ->
            val buffer = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                buffer.append(chunk.text.orEmpty())
            }
            buffer.toString()
        }

        if (jsonString.isBlank()) {
            error("AI model returned an empty analysis response.")
        }

        val obj = JSONObject(jsonString)
        fun readList(key: String): List<String> {
            val arr = obj.optJSONArray(key) ?: return emptyList()
            return (0 until arr.length()).mapNotNull { idx ->
                arr.optString(idx).takeIf { it.isNotBlank() }
            }
        }

        val isMango = obj.optBoolean("isMangoRelated", true)
        val confPct = obj.optInt("confidencePercent", 0).coerceIn(0, 100)
        val confLevel = obj.optString("confidenceLevel", if (confPct < 55) "LOW" else "MEDIUM")

        return DiseaseAnalysisResult(
            isMangoRelated = isMango,
            detectedCondition = obj.optString("detectedCondition", "Uncertain"),
            confidencePercent = confPct,
            confidenceLevel = confLevel,
            description = obj.optString("description", ""),
            symptoms = readList("symptoms"),
            possibleCauses = readList("possibleCauses"),
            preventionMethods = readList("preventionMethods"),
            recommendedTreatments = readList("recommendedTreatments"),
            farmingPrecautions = readList("farmingPrecautions")
        )
    }

    fun streamMangoChatReply(
        historyMessages: List<ChatMessage>,
        userMessage: String,
        language: AppLanguage,
        farmerVillage: String,
        mangoVariety: String
    ): Flow<String> = flow {
        val primary = createChatModel("gemini-4-hydrogen", ThinkingLevel.LOW, language, farmerVillage, mangoVariety)
        val fallback = createChatModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL, language, farmerVillage, mangoVariety)

        val sdkHistory: List<Content> = historyMessages.takeLast(16).map { msg ->
            val role = if (msg.sender == "assistant") "model" else "user"
            content(role) { text(msg.text) }
        }

        suspend fun streamWithModel(model: GenerativeModel) {
            val chat = model.startChat(history = sdkHistory)
            val accumulated = StringBuilder()
            chat.sendMessageStream(userMessage).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    accumulated.append(delta)
                    emit(accumulated.toString())
                }
            }
            if (accumulated.isBlank()) {
                error("AI assistant returned an empty reply.")
            }
        }

        try {
            withTimeout(PRIMARY_TIMEOUT_MS) { streamWithModel(primary) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Chat primary timed out; falling back", e)
            withTimeout(FALLBACK_TIMEOUT_MS) { streamWithModel(fallback) }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) throw e
            Log.w(TAG, "Chat primary hit transient error; falling back", e)
            withTimeout(FALLBACK_TIMEOUT_MS) { streamWithModel(fallback) }
        }
    }

    companion object {
        private const val TAG = "MangoAiRepository"
        private const val PRIMARY_TIMEOUT_MS = 25_000L
        private const val FALLBACK_TIMEOUT_MS = 35_000L
        private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
        private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
        private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
            "unavailable",
            "overloaded",
            "high demand",
            "resource exhausted",
            "resource_exhausted",
            "quota",
            "rate limit",
            "too many requests",
            "deadline exceeded"
        )
    }
}
