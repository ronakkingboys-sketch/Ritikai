package com.example.data.ai

import com.example.data.model.AgentMode
import com.example.data.model.AppLanguage

data class AiReply(
    val text: String,
    val codeBlock: String? = null,
    val codeLanguage: String = "kotlin",
    val isPlaceholder: Boolean = false
)

/**
 * Single abstraction for all Ritik AI generative coding agent requests.
 */
interface AiRepository {
    val isLiveAiConnected: Boolean

    suspend fun sendAgentPrompt(
        prompt: String,
        mode: AgentMode,
        language: AppLanguage,
        contextCode: String? = null,
        history: List<Pair<String, String>> = emptyList(),
        onPartialText: (String) -> Unit = {}
    ): AiReply
}
