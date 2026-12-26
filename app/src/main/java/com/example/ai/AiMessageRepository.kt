package com.example.ai

import android.util.Log
import com.example.data.MessageEntity
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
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

private const val TAG = "AiMessageRepo"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded",
)

sealed interface AiGenState {
    data object Idle : AiGenState
    data object Loading : AiGenState
    data class Streaming(val text: String) : AiGenState
    data class Success(val text: String) : AiGenState
    data class Error(val message: String) : AiGenState
}

/**
 * Generates heartfelt wishes for Neema using Firebase AI Logic (Gemini).
 * Uses gemini-4-hydrogen (LOW thinking) with automatic failover to gemini-3.5-flash-lite (MINIMAL).
 * Also exposes an offline library composer so the book works with zero internet connectivity.
 */
class AiMessageRepository {

    private fun createModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            generationConfig = generationConfig {
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            },
            systemInstruction = content {
                text(
                    "You write warm, poetic, deeply respectful and heartfelt messages dedicated to Neema " +
                        "for her luxury romantic storybook and educational journey (Masomo Mema). " +
                        "If Islamic blessings are requested, never invent Quranic verses or fabricate Hadith — " +
                        "write sincere personal prayers in everyday language or cite only well-known authentic " +
                        "Quranic phrases (such as Quran 20:114 Rabbi zidni ilma or Quran 94:5-6). " +
                        "Return only the message body with an optional closing signature line, no markdown fences."
                )
            }
        )

    private val primaryModel by lazy {
        createModel(modelName = "gemini-4-hydrogen", level = ThinkingLevel.LOW)
    }

    private val fallbackModel by lazy {
        createModel(modelName = "gemini-3.5-flash-lite", level = ThinkingLevel.MINIMAL)
    }

    private fun isTransientFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) return true
        if (e is ServerException) {
            val msg = e.message.orEmpty().lowercase()
            if ("app check" in msg || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(msg)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(msg) ||
                TRANSIENT_PHRASES.any { it in msg }
        }
        return false
    }

    fun streamGeneratedMessage(
        categories: List<String>,
        language: String,
        tone: String,
        recipientNote: String
    ): Flow<AiGenState> = flow {
        emit(AiGenState.Loading)
        val catsText = if (categories.isEmpty()) "Romantic + Educational" else categories.joinToString(" + ")
        val prompt = buildString {
            appendLine("Write a special book-page message dedicated to Neema.")
            appendLine("Categories to blend: $catsText")
            appendLine("Language: $language (if Bilingual, weave natural Kiswahili and English smoothly together).")
            appendLine("Emotional tone: $tone")
            if (recipientNote.isNotBlank()) {
                appendLine("Extra personal detail to include: $recipientNote")
            }
            appendLine("Length: 3 to 5 graceful sentences formatted nicely for a luxury storybook page.")
        }

        try {
            val text = try {
                streamFrom(primaryModel, PRIMARY_TIMEOUT_MS, prompt) { partial ->
                    emit(AiGenState.Streaming(partial))
                }
            } catch (e: TimeoutCancellationException) {
                currentCoroutineContext().ensureActive()
                Log.w(TAG, "Primary model timed out; failing over to flash-lite", e)
                streamFrom(fallbackModel, FALLBACK_TIMEOUT_MS, prompt) { partial ->
                    emit(AiGenState.Streaming(partial))
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                if (!isTransientFailure(e)) throw e
                Log.w(TAG, "Primary model transient error; failing over to flash-lite", e)
                streamFrom(fallbackModel, FALLBACK_TIMEOUT_MS, prompt) { partial ->
                    emit(AiGenState.Streaming(partial))
                }
            }

            if (text.isNotBlank()) {
                emit(AiGenState.Success(text.trim()))
            } else {
                emit(AiGenState.Error("The generator returned an empty message. Please try again."))
            }
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "AI generation timed out after fallback", e)
            emit(AiGenState.Error("Generation timed out. Check your connection or use Offline Composer."))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "AI generation failed", e)
            emit(AiGenState.Error(e.localizedMessage ?: "Unable to reach AI service. You can use Offline Composer anytime."))
        }
    }

    private suspend fun streamFrom(
        model: GenerativeModel,
        timeoutMs: Long,
        prompt: String,
        onPartial: suspend (String) -> Unit
    ): String = withTimeout(timeoutMs) {
        val buffer = StringBuilder()
        model.generateContentStream(prompt).collect { chunk ->
            val delta = chunk.text
            if (!delta.isNullOrEmpty()) {
                buffer.append(delta)
                onPartial(buffer.toString())
            }
        }
        buffer.toString()
    }

    /** Combines real preloaded local messages cleanly with zero internet requirement. */
    fun composeOfflineFromLibrary(
        library: List<MessageEntity>,
        categories: List<String>,
        language: String
    ): String {
        val pool = library.filter { msg ->
            val catMatch = categories.isEmpty() || categories.any { cat ->
                msg.category.equals(cat, ignoreCase = true) ||
                    (cat.equals("Good Luck", true) && msg.category.equals("Educational", true)) ||
                    (cat.equals("Special Encouragement", true) && msg.category.equals("Motivational", true)) ||
                    (cat.equals("Friendship", true) && msg.category.equals("Appreciation", true))
            }
            val langMatch = language == "Bilingual" || msg.language.equals(language, ignoreCase = true) || msg.language == "Bilingual"
            catMatch && langMatch
        }.ifEmpty { library }

        val picks = pool.shuffled().take(2)
        if (picks.isEmpty()) {
            return "Dear Neema, may your studies bloom with wisdom and your heart overflow with peace and joy.\n\nFrom aljumahtz, the one who adores you the most ❤️"
        }
        return buildString {
            appendLine(picks.first().body)
            if (picks.size > 1 && picks[1].id != picks[0].id) {
                appendLine()
                if (picks[1].arabicText.isNotBlank()) {
                    appendLine(picks[1].arabicText)
                    appendLine(picks[1].englishTranslation)
                    appendLine("(${picks[1].referenceSource})")
                } else {
                    appendLine(picks[1].body)
                }
            }
            appendLine()
            append("From aljumahtz, the one who adores you the most ❤️")
        }.trim()
    }
}
