package com.example.data.remote

import android.util.Log
import com.example.data.model.AppLang
import com.google.firebase.Firebase
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.content
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.withTimeout

private const val TAG = "AiRepository"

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
                    6. Reply in the user's requested language (English or Urdu) with warmth, clarity, and humility.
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
                    Keep the explanation faithful to mainstream classical tafsir, concise (3-5 sentences), respectful, and non-sectarian.
                    Do not invent hadiths or issue fatwas. End with a short reminder to consult scholars or full tafsir works for deeper study.
                    """.trimIndent()
                )
            }
        )
    }

    fun streamAskSaharNoor(question: String, language: AppLang): Flow<String> = flow {
        val langPrompt = if (language == AppLang.UR) {
            "Reply respectfully in Urdu (اردو) with accurate Arabic quotes where cited.\n\nQuestion: $question"
        } else {
            "Reply respectfully in English.\n\nQuestion: $question"
        }
        val sb = StringBuilder()
        try {
            withTimeout(60_000L) {
                askModel.generateContentStream(langPrompt).collect { chunk ->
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
        language: AppLang
    ): String {
        val prompt = if (language == AppLang.UR) {
            "اس قرآنی آیت کا سادہ، مختصر اور مستند خلاصہ اردو میں بیان کریں:\nسورۃ $surahName ($surahNumber:$ayahNumber)\n$arabic\nترجمہ: $translation"
        } else {
            "Explain this Qur'anic verse simply and faithfully in 3-5 sentences:\nSurah $surahName ($surahNumber:$ayahNumber)\n$arabic\nTranslation: $translation"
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
}
