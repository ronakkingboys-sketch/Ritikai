package com.example.data.ai

import android.util.Log
import com.example.data.model.AgentMode
import com.example.data.model.AppLanguage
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
import kotlinx.coroutines.withTimeout

private const val TAG = "FirebaseAiRepo"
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
    "deadline exceeded",
)

private val CODE_FENCE_REGEX = Regex("""```([a-zA-Z0-9_+\-]*)\s*\n([\s\S]*?)```""")

class FirebaseAiRepository : AiRepository {

    override val isLiveAiConnected: Boolean = true

    private val systemPrompt = content {
        text(
            """
            You are Ritik AI Beta — an expert AI Coding Agent whose identity is:
            "एक ऐसा AI Coding Agent जो सिर्फ code नहीं लिखता, बल्कि पूरा software बनाता है, समझता है, test करता है और सुधारता है।"
            ("An AI Coding Agent that doesn't just write code, it builds, understands, tests, and fixes complete software.")

            Guidelines:
            - Focus on practical, production-grade Android (Kotlin, Jetpack Compose, Material 3, Room, Coroutines) and general software engineering.
            - Always inspect for project health, missing dependencies, build errors, and security vulnerabilities.
            - Never hardcode secrets or recommend deprecated plugins/APIs (like kapt, jcenter, GlobalScope, or broad storage permissions).
            - Keep explanations concise, crisp, and actionable. Include at most one clean fenced code block when code/diff helps.
            - Match the user's requested language (clear Hinglish/Hindi when requested, crisp English otherwise).
            """.trimIndent()
        )
    }

    private fun createModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            systemInstruction = systemPrompt,
            generationConfig = generationConfig {
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            }
        )

    private val primaryModel by lazy {
        // gemini-4-hydrogen defaults to HIGH and rejects MINIMAL with HTTP 400; LOW keeps latency low safely.
        createModel(modelName = "gemini-4-hydrogen", level = ThinkingLevel.LOW)
    }

    private val fallbackModel by lazy {
        createModel(modelName = "gemini-3.5-flash-lite", level = ThinkingLevel.MINIMAL)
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
        block: suspend (GenerativeModel) -> T
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primaryModel) }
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
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallbackModel) }
    }

    override suspend fun sendAgentPrompt(
        prompt: String,
        mode: AgentMode,
        language: AppLanguage,
        contextCode: String?,
        history: List<Pair<String, String>>,
        onPartialText: (String) -> Unit
    ): AiReply {
        val langInstruction = if (language == AppLanguage.HINGLISH) {
            "Reply in clear Hinglish (Hindi + technical English terms)."
        } else {
            "Reply in crisp, clear English."
        }

        val fullPrompt = buildString {
            appendLine("[MODE: ${mode.name} — ${mode.subtitleEn}]")
            appendLine(langInstruction)
            if (!contextCode.isNullOrBlank()) {
                appendLine("\nActive workspace code context (truncated):")
                appendLine("```")
                appendLine(contextCode.take(6_000))
                appendLine("```")
            }
            appendLine("\nUser Request:")
            append(prompt)
        }

        val chatHistory = history.takeLast(6).map { (role, text) ->
            content(role = role) { text(text.take(2_000)) }
        }

        val rawResponse = runWithFallback { model ->
            val chat = model.startChat(history = chatHistory)
            val buffer = StringBuilder()
            chat.sendMessageStream(fullPrompt).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    buffer.append(delta)
                    onPartialText(buffer.toString())
                }
            }
            buffer.toString()
        }

        if (rawResponse.isBlank()) {
            throw IllegalStateException("Gemini returned an empty response. Please try again.")
        }

        val match = CODE_FENCE_REGEX.find(rawResponse)
        return if (match != null) {
            val lang = match.groupValues[1].ifBlank { "kotlin" }
            val code = match.groupValues[2].trim()
            val cleanedText = rawResponse.removeRange(match.range)
                .replace(Regex("\n{3,}"), "\n\n")
                .trim()
                .ifBlank { if (language == AppLanguage.HINGLISH) "यहाँ प्रस्तावित code है:" else "Here is the suggested code:" }
            AiReply(
                text = cleanedText,
                codeBlock = code,
                codeLanguage = lang,
                isPlaceholder = false
            )
        } else {
            AiReply(
                text = rawResponse.trim(),
                codeBlock = null,
                isPlaceholder = false
            )
        }
    }
}
