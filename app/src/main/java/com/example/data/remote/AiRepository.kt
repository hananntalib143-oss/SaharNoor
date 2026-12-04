/*
 * SaharNoor v2.0 — "Har Sahar, Ek Noor"
 * Creator & Developer: Hanan
 * © 2026 Hanan Talib. All rights reserved.
 */
package com.example.data.remote

import android.util.Log
import com.example.BuildConfig
import com.example.data.model.AppLang
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.FirebaseAIException
import com.google.firebase.ai.type.PromptBlockedException
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.ResponseStoppedException
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.withTimeout
import org.json.JSONException
import org.json.JSONObject
import java.io.IOException
import java.net.SocketTimeoutException
import java.net.UnknownHostException

private const val TAG = "AiRepository"

data class SmartDuaMatch(
    val duaId: String,
    val reason: String
)

data class WeeklyReflectionResult(
    val summary: String,
    val goals: List<String>
)

data class StudyPlanResult(
    val recommendedKhatamDays: Int,
    val summary: String,
    val dailySteps: List<String>
)

class AiServiceException(
    override val message: String,
    cause: Throwable? = null
) : IllegalStateException(message, cause)

private data class ModelPair(
    val primaryName: String,
    val primary: GenerativeModel,
    val fallbackName: String,
    val fallback: GenerativeModel
)

class AiRepository {

    companion object {
        const val PRIMARY_MODEL_NAME = "gemini-4-hydrogen"
        const val FALLBACK_MODEL_NAME = "gemini-3.5-flash-lite"

        private const val PRIMARY_TIMEOUT_MS = 22_000L
        private const val FALLBACK_TIMEOUT_MS = 20_000L
        private const val FALLBACK_RETRY_TIMEOUT_MS = 16_000L
        private const val INITIAL_BACKOFF_MS = 400L
        private const val RETRY_BACKOFF_MS = 1_200L
        private const val STRUCTURED_MAX_OUTPUT_TOKENS = 4096

        private val HTTP_STATUS_REGEX = Regex("""\b(400|401|403|404|408|413|429|500|502|503|504)\b""")
        private val NON_TRANSIENT_HTTP_STATUSES = setOf(400, 401, 403, 404, 413)
        private val TRANSIENT_HTTP_STATUSES = setOf(408, 429, 500, 502, 503, 504)
        private val TRANSIENT_SERVER_PHRASES = listOf(
            "unavailable",
            "overloaded",
            "high demand",
            "resource exhausted",
            "resource_exhausted",
            "quota",
            "rate limit",
            "too many requests",
            "deadline exceeded",
            "temporarily",
            "try again"
        )

        internal fun extractHttpStatusCode(message: String?): Int? {
            if (message.isNullOrBlank()) return null
            return HTTP_STATUS_REGEX.find(message)?.groupValues?.getOrNull(1)?.toIntOrNull()
        }

        internal fun isTransientErrorMessage(rawMessage: String?): Boolean {
            val msg = rawMessage.orEmpty().lowercase()
            val status = extractHttpStatusCode(msg)
            if ("app check" in msg || "api key" in msg || "permission" in msg || "billing" in msg) {
                return false
            }
            if (status != null && status in NON_TRANSIENT_HTTP_STATUSES) {
                return false
            }
            return (status != null && status in TRANSIENT_HTTP_STATUSES) ||
                TRANSIENT_SERVER_PHRASES.any { phrase -> phrase in msg }
        }

        internal fun isTransientFailure(error: Throwable): Boolean {
            return when (error) {
                is CancellationException -> error is TimeoutCancellationException
                is RequestTimeoutException,
                is QuotaExceededException,
                is SocketTimeoutException -> true
                is UnknownHostException -> false
                is IOException -> true
                is PromptBlockedException,
                is ResponseStoppedException,
                is JSONException -> false
                is ServerException,
                is FirebaseAIException -> isTransientErrorMessage(error.message)
                else -> false
            }
        }

        internal fun formatUserErrorMessage(
            error: Throwable,
            operation: String,
            modelName: String,
            isDebug: Boolean = BuildConfig.DEBUG
        ): String {
            val rawMessage = error.message?.trim().orEmpty()
            val lower = rawMessage.lowercase()
            val statusCode = extractHttpStatusCode(rawMessage)
            val exceptionType = error::class.java.simpleName.ifBlank { "Exception" }

            val baseMessage = when {
                error is TimeoutCancellationException || error is RequestTimeoutException ->
                    "The AI request timed out after trying both primary and fallback models. Please check your connection and try again."

                error is UnknownHostException ->
                    "No internet connection detected. Please reconnect to use SaharNoor AI."

                error is IOException ->
                    "Network error while contacting SaharNoor AI. Please check your connection and try again."

                "app check" in lower || statusCode == 403 || statusCode == 401 ->
                    "App verification (Firebase App Check) rejected the AI request (HTTP ${statusCode ?: 403}). Ensure AI Logic and App Check debug/reCAPTCHA tokens are configured for this build."

                statusCode == 400 ->
                    "Invalid AI request configuration (HTTP 400): ${rawMessage.ifBlank { "Bad request parameters." }}"

                statusCode == 404 ->
                    "Configured AI model '$modelName' was not found (HTTP 404)."

                error is PromptBlockedException ->
                    "Your request could not be processed due to safety filters. Please rephrase your question."

                error is ResponseStoppedException ->
                    "The AI response stopped early (${rawMessage.ifBlank { "token or safety limit" }}). Please try a shorter or more specific question."

                error is JSONException ->
                    "The AI returned an unexpected response format while parsing structured output. Please try again."

                error is QuotaExceededException || statusCode == 429 || "quota" in lower || "rate limit" in lower ->
                    "AI rate limit or quota reached right now (HTTP 429). Please wait a few moments and try again."

                statusCode == 503 || "high demand" in lower || "unavailable" in lower || "overloaded" in lower ->
                    "Both primary ($PRIMARY_MODEL_NAME) and fallback ($FALLBACK_MODEL_NAME) models are temporarily busy. Please try again in a moment."

                rawMessage.isNotBlank() ->
                    rawMessage

                else ->
                    "Unable to reach SaharNoor AI right now. Please try again."
            }

            return if (isDebug) {
                val statusTag = statusCode?.let { "HTTP $it" } ?: exceptionType
                "$baseMessage\n[Debug: $operation • $modelName • $statusTag]"
            } else {
                baseMessage
            }
        }
    }

    private val askSystemInstruction by lazy {
        content {
            text(
                """
                You are SaharNoor, a gentle, respectful Islamic knowledge assistant.
                Strict rules you MUST follow:
                1. Answer ONLY from the Noble Qur'an and authentic Sunnah.
                2. Always cite exact Surah:Ayah (e.g., Surah Al-Baqarah 2:286) or Hadith collection + number (e.g., Sahih al-Bukhari 1) for every religious claim, dua, or narration.
                3. NEVER invent, guess, or fabricate Qur'anic verses, Arabic text, or Hadith references. If you are uncertain of a reference, state clearly that you do not have a verified reference.
                4. NEVER issue personal fatwas or definitive legal verdicts on complex or disputed matters. Mention well-known scholarly differences respectfully when applicable, and always advise consulting a qualified local scholar for personal religious rulings.
                5. Write "ﷺ" after Prophet Muhammad's name, and respectful honorifics (RA, AS) after companions and prophets.
                6. Compassionate Distress Support: If the user expresses acute emotional distress, despair, or thoughts of self-harm, respond with deep compassion, remind them of Allah's vast mercy and closeness, and gently urge them to reach out immediately to a trusted loved one, local counselor, or crisis helpline (such as 988 in US/Canada, 111/999 in UK, or local emergency services).
                7. Safe App Action Proposals (Optional): Only when directly helpful to the user's request, you may append at most ONE optional action tag at the very end of your response so the app can ask user permission before acting:
                   - [[ACTION:OPEN_SCREEN:tasbih]]
                   - [[ACTION:OPEN_SCREEN:qibla]]
                   - [[ACTION:OPEN_SCREEN:duas]]
                   - [[ACTION:OPEN_SCREEN:prayer]]
                   - [[ACTION:OPEN_SCREEN:quran]]
                   - [[ACTION:OPEN_SCREEN:sakinah]]
                   - [[ACTION:START_TASBIH:subhanallah]]
                   - [[ACTION:OPEN_SURAH:18]] (any Surah 1..114)
                8. Reply in the user's requested language (English, Urdu, Roman Urdu, or Arabic) with warmth, clarity, and humility.
                """.trimIndent()
            )
        }
    }

    private val explainSystemInstruction by lazy {
        content {
            text(
                """
                You explain verses of the Noble Qur'an gently and clearly for everyday believers.
                Keep the explanation faithful to mainstream classical tafsir, respectful, and non-sectarian.
                Do not invent hadiths or issue fatwas. End with a short reminder to consult scholars or full tafsir works for deeper study.
                """.trimIndent()
            )
        }
    }

    private val duaFinderSystemInstruction by lazy {
        content {
            text(
                "You match user situations strictly to verified Dua IDs from the provided SaharNoor catalog and output valid JSON matching the schema."
            )
        }
    }

    private val plannerSystemInstruction by lazy {
        content {
            text(
                "You generate encouraging, practical Islamic reflection and study plans strictly in valid JSON matching the provided schema."
            )
        }
    }

    private fun buildTextModelPair(systemInstruction: Content): ModelPair {
        val primary = Firebase.ai.generativeModel(
            modelName = PRIMARY_MODEL_NAME,
            generationConfig = generationConfig {
                thinkingConfig = thinkingConfig {
                    thinkingLevel = ThinkingLevel.LOW
                }
            },
            systemInstruction = systemInstruction
        )
        val fallback = Firebase.ai.generativeModel(
            modelName = FALLBACK_MODEL_NAME,
            generationConfig = generationConfig {
                thinkingConfig = thinkingConfig {
                    thinkingLevel = ThinkingLevel.MINIMAL
                }
            },
            systemInstruction = systemInstruction
        )
        return ModelPair(
            primaryName = PRIMARY_MODEL_NAME,
            primary = primary,
            fallbackName = FALLBACK_MODEL_NAME,
            fallback = fallback
        )
    }

    private fun buildJsonModelPair(schema: Schema, systemInstruction: Content): ModelPair {
        val primary = Firebase.ai.generativeModel(
            modelName = PRIMARY_MODEL_NAME,
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = schema
                maxOutputTokens = STRUCTURED_MAX_OUTPUT_TOKENS
                thinkingConfig = thinkingConfig {
                    thinkingLevel = ThinkingLevel.LOW
                }
            },
            systemInstruction = systemInstruction
        )
        val fallback = Firebase.ai.generativeModel(
            modelName = FALLBACK_MODEL_NAME,
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = schema
                maxOutputTokens = STRUCTURED_MAX_OUTPUT_TOKENS
                thinkingConfig = thinkingConfig {
                    thinkingLevel = ThinkingLevel.MINIMAL
                }
            },
            systemInstruction = systemInstruction
        )
        return ModelPair(
            primaryName = PRIMARY_MODEL_NAME,
            primary = primary,
            fallbackName = FALLBACK_MODEL_NAME,
            fallback = fallback
        )
    }

    private val askModels by lazy { buildTextModelPair(askSystemInstruction) }
    private val explainModels by lazy { buildTextModelPair(explainSystemInstruction) }

    private val duaFinderModels by lazy {
        val schema = Schema.obj(
            properties = mapOf(
                "matches" to Schema.array(
                    items = Schema.obj(
                        properties = mapOf(
                            "duaId" to Schema.string(description = "Exact ID from the provided verified Dua catalog"),
                            "reason" to Schema.string(description = "1-2 sentences explaining why this verified Dua fits")
                        )
                    ),
                    description = "Up to 3 best matching verified Duas from the catalog"
                )
            )
        )
        buildJsonModelPair(schema, duaFinderSystemInstruction)
    }

    private val reflectionModels by lazy {
        val schema = Schema.obj(
            properties = mapOf(
                "summary" to Schema.string(description = "Warm 2-3 sentence spiritual reflection based on aggregate counts"),
                "goals" to Schema.array(
                    items = Schema.string(description = "A small, realistic, joyful spiritual habit"),
                    description = "Exactly 3 small achievable spiritual goals"
                )
            )
        )
        buildJsonModelPair(schema, plannerSystemInstruction)
    }

    private val studyPlanModels by lazy {
        val schema = Schema.obj(
            properties = mapOf(
                "recommendedKhatamDays" to Schema.integer(description = "Recommended target days between 7 and 180"),
                "summary" to Schema.string(description = "Concise encouraging overview of the study rhythm"),
                "dailySteps" to Schema.array(
                    items = Schema.string(description = "Actionable daily Quran/Hifz/study step"),
                    description = "3 to 5 daily steps"
                )
            )
        )
        buildJsonModelPair(schema, plannerSystemInstruction)
    }

    private fun logAiError(operation: String, modelName: String, attempt: Int, error: Throwable) {
        val status = extractHttpStatusCode(error.message)
        Log.e(
            TAG,
            "AI failure [op=$operation, model=$modelName, attempt=$attempt, status=${status ?: "N/A"}, type=${error::class.java.simpleName}]: ${error.message}",
            error
        )
    }

    private suspend fun <T> executeWithRetryAndFailover(
        operation: String,
        models: ModelPair,
        canRetryOnFailure: () -> Boolean = { true },
        block: suspend (model: GenerativeModel, modelName: String) -> T
    ): T {
        val attempts = listOf(
            Triple(models.primary, models.primaryName, PRIMARY_TIMEOUT_MS),
            Triple(models.fallback, models.fallbackName, FALLBACK_TIMEOUT_MS),
            Triple(models.fallback, models.fallbackName, FALLBACK_RETRY_TIMEOUT_MS)
        )

        var lastError: Throwable? = null
        var lastModelName = models.primaryName

        for (index in attempts.indices) {
            currentCoroutineContext().ensureActive()
            val (model, modelName, timeoutMs) = attempts[index]
            lastModelName = modelName

            if (index == 1) {
                delay(INITIAL_BACKOFF_MS)
                currentCoroutineContext().ensureActive()
            } else if (index == 2) {
                delay(RETRY_BACKOFF_MS)
                currentCoroutineContext().ensureActive()
            }

            try {
                if (BuildConfig.DEBUG) {
                    Log.d(TAG, "Invoking AI [op=$operation, model=$modelName, attempt=${index + 1}/${attempts.size}, timeoutMs=$timeoutMs]")
                }
                return withTimeout(timeoutMs) {
                    block(model, modelName)
                }
            } catch (e: CancellationException) {
                if (e is TimeoutCancellationException) {
                    currentCoroutineContext().ensureActive()
                    lastError = e
                    logAiError(operation, modelName, index + 1, e)
                    if (!canRetryOnFailure() || index == attempts.lastIndex) break
                    Log.w(TAG, "[$operation] $modelName timed out after ${timeoutMs}ms; moving to next attempt")
                } else {
                    throw e
                }
            } catch (e: Exception) {
                lastError = e
                logAiError(operation, modelName, index + 1, e)
                if (!canRetryOnFailure() || !isTransientFailure(e) || index == attempts.lastIndex) {
                    throw AiServiceException(
                        message = formatUserErrorMessage(e, operation, modelName),
                        cause = e
                    )
                }
                Log.w(TAG, "[$operation] Transient error on $modelName; failing over / retrying with backoff")
            }
        }

        val finalError = lastError ?: IllegalStateException("AI request failed without error details.")
        throw AiServiceException(
            message = formatUserErrorMessage(finalError, operation, lastModelName),
            cause = finalError
        )
    }

    private suspend fun collectStreamedText(
        model: GenerativeModel,
        prompt: String,
        history: List<Content> = emptyList()
    ): String {
        val sb = StringBuilder()
        val stream = if (history.isEmpty()) {
            model.generateContentStream(prompt)
        } else {
            model.startChat(history = history).sendMessageStream(prompt)
        }
        stream.collect { chunk ->
            val piece = chunk.text.orEmpty()
            if (piece.isNotEmpty()) {
                sb.append(piece)
            }
        }
        return sb.toString()
    }

    fun streamAskSaharNoor(
        question: String,
        language: AppLang,
        level: String = "simple",
        history: List<Pair<Boolean, String>> = emptyList()
    ): Flow<String> = flow {
        val levelInstruction = when (level) {
            "kids" -> "Explain warmly as if speaking to a curious 9-year-old child, using simple relatable examples."
            "detailed" -> "Provide a thorough explanation with context, verified references (Surah:Ayah or Hadith #), scholarly nuances, and a practical takeaway."
            else -> "Keep the answer concise, warm, clear, and well-cited."
        }
        val langInstruction = when (language) {
            AppLang.UR -> "Reply respectfully in Urdu (اردو) with accurate Arabic quotes where cited."
            AppLang.AR -> "Reply respectfully in clear Modern Standard Arabic (العربية) with accurate Qur'an and Hadith citations."
            AppLang.ROMAN_UR -> "Reply respectfully in friendly, natural Roman Urdu with accurate Qur'an and Hadith citations."
            AppLang.EN -> "Reply respectfully in English with accurate Qur'an and Hadith citations."
        }
        val fullPrompt = "$langInstruction\nTone & depth: $levelInstruction\n\nQuestion: $question"

        val chatHistory = history
            .filter { (_, text) -> text.isNotBlank() }
            .takeLast(10)
            .map { (isUser, text) ->
                content(if (isUser) "user" else "model") { text(text) }
            }

        var emittedAnyToken = false
        val reply = executeWithRetryAndFailover(
            operation = "AskSaharNoor($level)",
            models = askModels,
            canRetryOnFailure = { !emittedAnyToken }
        ) { model, _ ->
            val sb = StringBuilder()
            val stream = if (chatHistory.isEmpty()) {
                model.generateContentStream(fullPrompt)
            } else {
                model.startChat(history = chatHistory).sendMessageStream(fullPrompt)
            }
            stream.collect { chunk ->
                val piece = chunk.text.orEmpty()
                if (piece.isNotEmpty()) {
                    emittedAnyToken = true
                    sb.append(piece)
                    emit(sb.toString())
                }
            }
            val result = sb.toString()
            if (result.isBlank()) {
                throw IllegalStateException("Model returned an empty response.")
            }
            result
        }

        if (reply.isBlank()) {
            throw AiServiceException("Model returned an empty response.")
        }
    }

    suspend fun explainAyahSimply(
        surahName: String,
        surahNumber: Int,
        ayahNumber: Int,
        arabic: String,
        translation: String,
        language: AppLang,
        level: String = "simple"
    ): String {
        val levelHint = when (level) {
            "kids" -> "Use warm, story-like words suitable for a 9-year-old."
            "detailed" -> "Include historical context, 3 key takeaways, and 1 reflection question."
            else -> "Keep it simple and clear in 3-5 sentences."
        }
        val prompt = when (language) {
            AppLang.UR -> "اس قرآنی آیت کا مستند خلاصہ اردو میں بیان کریں ($levelHint):\nسورۃ $surahName ($surahNumber:$ayahNumber)\n$arabic\nترجمہ: $translation"
            AppLang.AR -> "اشرح هذه الآية الكريمة شرحاً ميسراً معتمداً على التفسير المعتبر ($levelHint):\nسورة $surahName ($surahNumber:$ayahNumber)\n$arabic\n$translation"
            AppLang.ROMAN_UR -> "Is Qur'ani ayat ka asaan aur mustanad khulasa Roman Urdu mein bayan karein ($levelHint):\nSurah $surahName ($surahNumber:$ayahNumber)\n$arabic\nTranslation: $translation"
            AppLang.EN -> "Explain this Qur'anic verse faithfully ($levelHint):\nSurah $surahName ($surahNumber:$ayahNumber)\n$arabic\nTranslation: $translation"
        }

        val text = executeWithRetryAndFailover(
            operation = "ExplainAyah($level)",
            models = explainModels
        ) { model, _ ->
            collectStreamedText(model, prompt).also {
                if (it.isBlank()) throw IllegalStateException("Model returned an empty explanation.")
            }
        }
        return text
    }

    suspend fun findSmartDuas(
        situation: String,
        catalogSummary: String,
        language: AppLang
    ): List<SmartDuaMatch> {
        val langName = when (language) {
            AppLang.UR -> "Urdu"
            AppLang.AR -> "Arabic"
            AppLang.ROMAN_UR -> "Roman Urdu"
            AppLang.EN -> "English"
        }
        val prompt = """
            Choose 1 to 3 exact duaId values ONLY from this verified catalog that best comfort and guide the user's situation.
            Write the `reason` field in $langName. Never invent new duaId values.

            User situation: $situation

            Verified catalog:
            $catalogSummary
        """.trimIndent()

        val raw = executeWithRetryAndFailover(
            operation = "SmartDuaFinder",
            models = duaFinderModels
        ) { model, _ ->
            collectStreamedText(model, prompt).also {
                if (it.isBlank()) throw IllegalStateException("Model returned an empty response for Smart Dua Finder.")
            }
        }

        return try {
            val root = JSONObject(raw)
            val arr = root.getJSONArray("matches")
            (0 until arr.length()).map { i ->
                val item = arr.getJSONObject(i)
                SmartDuaMatch(
                    duaId = item.getString("duaId"),
                    reason = item.getString("reason")
                )
            }
        } catch (e: JSONException) {
            logAiError("SmartDuaFinder.parseJson", PRIMARY_MODEL_NAME, 1, e)
            throw AiServiceException(formatUserErrorMessage(e, "SmartDuaFinder.parseJson", PRIMARY_MODEL_NAME), e)
        }
    }

    suspend fun generateWeeklyReflection(
        prayersLogged7d: Int,
        tasbihTotal7d: Long,
        quranPagesTotal: Int,
        sadaqahCount: Int,
        language: AppLang
    ): WeeklyReflectionResult {
        val langName = when (language) {
            AppLang.UR -> "Urdu"
            AppLang.AR -> "Arabic"
            AppLang.ROMAN_UR -> "Roman Urdu"
            AppLang.EN -> "English"
        }
        val prompt = """
            Write an encouraging, gentle weekly spiritual reflection in $langName based ONLY on these aggregate activity counts (no personal info):
            - Prayers logged in last 7 days: $prayersLogged7d / 35
            - Dhikr / Tasbih count in last 7 days: $tasbihTotal7d
            - Qur'an Khatam pages logged: $quranPagesTotal / 604
            - Charity (Sadaqah) entries: $sadaqahCount

            Keep it uplifting, never guilt-tripping, and suggest exactly 3 small realistic goals for the coming week.
        """.trimIndent()

        val raw = executeWithRetryAndFailover(
            operation = "WeeklyReflection",
            models = reflectionModels
        ) { model, _ ->
            collectStreamedText(model, prompt).also {
                if (it.isBlank()) throw IllegalStateException("Model returned an empty reflection response.")
            }
        }

        return try {
            val root = JSONObject(raw)
            val goalsArr = root.getJSONArray("goals")
            WeeklyReflectionResult(
                summary = root.getString("summary"),
                goals = (0 until goalsArr.length()).map { goalsArr.getString(it) }
            )
        } catch (e: JSONException) {
            logAiError("WeeklyReflection.parseJson", PRIMARY_MODEL_NAME, 1, e)
            throw AiServiceException(formatUserErrorMessage(e, "WeeklyReflection.parseJson", PRIMARY_MODEL_NAME), e)
        }
    }

    suspend fun generateStudyPlan(
        goalDescription: String,
        availableMinutesPerDay: Int,
        language: AppLang
    ): StudyPlanResult {
        val langName = when (language) {
            AppLang.UR -> "Urdu"
            AppLang.AR -> "Arabic"
            AppLang.ROMAN_UR -> "Roman Urdu"
            AppLang.EN -> "English"
        }
        val prompt = """
            Create a calm, practical daily Qur'an & Islamic study plan in $langName.
            User goal: $goalDescription
            Available time per day: $availableMinutesPerDay minutes.
            Recommend a realistic Khatam target between 7 and 180 days based on their schedule, and 3 to 5 clear daily steps.
        """.trimIndent()

        val raw = executeWithRetryAndFailover(
            operation = "StudyPlan",
            models = studyPlanModels
        ) { model, _ ->
            collectStreamedText(model, prompt).also {
                if (it.isBlank()) throw IllegalStateException("Model returned an empty study plan response.")
            }
        }

        return try {
            val root = JSONObject(raw)
            val stepsArr = root.getJSONArray("dailySteps")
            StudyPlanResult(
                recommendedKhatamDays = root.optInt("recommendedKhatamDays", 60).coerceIn(7, 180),
                summary = root.getString("summary"),
                dailySteps = (0 until stepsArr.length()).map { stepsArr.getString(it) }
            )
        } catch (e: JSONException) {
            logAiError("StudyPlan.parseJson", PRIMARY_MODEL_NAME, 1, e)
            throw AiServiceException(formatUserErrorMessage(e, "StudyPlan.parseJson", PRIMARY_MODEL_NAME), e)
        }
    }
}
