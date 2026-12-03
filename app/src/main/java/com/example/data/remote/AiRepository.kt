/*
 * SaharNoor v2.0 — "Har Sahar, Ek Noor"
 * Creator & Developer: Hanan
 * © 2026 Hanan Talib. All rights reserved.
 */
package com.example.data.remote

import android.util.Log
import com.example.data.model.AppLang
import com.google.firebase.Firebase
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.withTimeout
import org.json.JSONObject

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

class AiRepository {

    private val askModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.8-flash",
            systemInstruction = content {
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
        )
    }

    private val explainModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.8-flash",
            systemInstruction = content {
                text(
                    """
                    You explain verses of the Noble Qur'an gently and clearly for everyday believers.
                    Keep the explanation faithful to mainstream classical tafsir, respectful, and non-sectarian.
                    Do not invent hadiths or issue fatwas. End with a short reminder to consult scholars or full tafsir works for deeper study.
                    """.trimIndent()
                )
            }
        )
    }

    private val duaFinderModel by lazy {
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
        Firebase.ai.generativeModel(
            modelName = "gemini-3.8-flash",
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = schema
            }
        )
    }

    private val reflectionModel by lazy {
        val schema = Schema.obj(
            properties = mapOf(
                "summary" to Schema.string(description = "Warm 2-3 sentence spiritual reflection based on aggregate counts"),
                "goals" to Schema.array(
                    items = Schema.string(description = "A small, realistic, joyful spiritual habit"),
                    description = "Exactly 3 small achievable spiritual goals"
                )
            )
        )
        Firebase.ai.generativeModel(
            modelName = "gemini-3.8-flash",
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = schema
            }
        )
    }

    private val studyPlanModel by lazy {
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
        Firebase.ai.generativeModel(
            modelName = "gemini-3.8-flash",
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = schema
            }
        )
    }

    fun streamAskSaharNoor(
        question: String,
        language: AppLang,
        level: String = "simple"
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

        val sb = StringBuilder()
        try {
            withTimeout(60_000L) {
                askModel.generateContentStream(fullPrompt).collect { chunk ->
                    val piece = chunk.text.orEmpty()
                    if (piece.isNotEmpty()) {
                        sb.append(piece)
                        emit(sb.toString())
                    }
                }
            }
            if (sb.isBlank()) {
                throw IllegalStateException("Empty response from Gemini.")
            }
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "Ask SaharNoor timed out", e)
            throw IllegalStateException("Request timed out after 60 seconds. Please try again.")
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Ask SaharNoor failed", e)
            throw IllegalStateException(e.localizedMessage ?: "Unable to connect to SaharNoor AI.")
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
        return try {
            val response = withTimeout(60_000L) {
                explainModel.generateContent(prompt)
            }
            response.text?.takeIf { it.isNotBlank() }
                ?: throw IllegalStateException("Model returned an empty explanation.")
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "Explain Ayah timed out", e)
            throw IllegalStateException("Explanation timed out. Please try again.")
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Explain Ayah failed", e)
            throw IllegalStateException(e.localizedMessage ?: "Unable to generate explanation.")
        }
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
        return try {
            val response = withTimeout(60_000L) {
                duaFinderModel.generateContent(prompt)
            }
            val raw = response.text ?: throw IllegalStateException("Empty response from Smart Dua Finder.")
            val root = JSONObject(raw)
            val arr = root.getJSONArray("matches")
            (0 until arr.length()).map { i ->
                val item = arr.getJSONObject(i)
                SmartDuaMatch(
                    duaId = item.getString("duaId"),
                    reason = item.getString("reason")
                )
            }
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "Smart Dua Finder timed out", e)
            throw IllegalStateException("Smart Dua Finder timed out. Please try again.")
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Smart Dua Finder failed", e)
            throw IllegalStateException(e.localizedMessage ?: "Unable to match Duas right now.")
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
        return try {
            val response = withTimeout(60_000L) {
                reflectionModel.generateContent(prompt)
            }
            val raw = response.text ?: throw IllegalStateException("Empty reflection response.")
            val root = JSONObject(raw)
            val goalsArr = root.getJSONArray("goals")
            WeeklyReflectionResult(
                summary = root.getString("summary"),
                goals = (0 until goalsArr.length()).map { goalsArr.getString(it) }
            )
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "Weekly Reflection timed out", e)
            throw IllegalStateException("Reflection request timed out. Please try again.")
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Weekly Reflection failed", e)
            throw IllegalStateException(e.localizedMessage ?: "Unable to generate reflection.")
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
        return try {
            val response = withTimeout(60_000L) {
                studyPlanModel.generateContent(prompt)
            }
            val raw = response.text ?: throw IllegalStateException("Empty study plan response.")
            val root = JSONObject(raw)
            val stepsArr = root.getJSONArray("dailySteps")
            StudyPlanResult(
                recommendedKhatamDays = root.optInt("recommendedKhatamDays", 60).coerceIn(7, 180),
                summary = root.getString("summary"),
                dailySteps = (0 until stepsArr.length()).map { stepsArr.getString(it) }
            )
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "Study plan timed out", e)
            throw IllegalStateException("Study planner timed out. Please try again.")
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Study plan failed", e)
            throw IllegalStateException(e.localizedMessage ?: "Unable to build study plan.")
        }
    }
}
