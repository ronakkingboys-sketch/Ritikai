package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.outlined.DeleteSweep
import androidx.compose.material.icons.rounded.AutoFixHigh
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.AssistChip
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.model.AgentMessage
import com.example.data.model.AgentMode
import com.example.data.model.AppLanguage
import com.example.ui.components.CodeSnippetBlock
import com.example.ui.components.FirebaseNoticeBanner
import com.example.ui.theme.RitikTheme

@Composable
fun AgentScreen(
    language: AppLanguage,
    isLiveAiConnected: Boolean,
    selectedMode: AgentMode,
    input: String,
    messages: List<AgentMessage>,
    isThinking: Boolean,
    streamingText: String?,
    agentError: String?,
    onSelectMode: (AgentMode) -> Unit,
    onInputChange: (String) -> Unit,
    onSendMessage: (String?) -> Unit,
    onDismissError: () -> Unit,
    onClearChat: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isHi = language == AppLanguage.HINGLISH
    val listState = rememberLazyListState()

    LaunchedEffect(messages.size, isThinking, streamingText?.length) {
        val total = messages.size + (if (isThinking) 1 else 0)
        if (total > 0) {
            listState.animateScrollToItem((total - 1).coerceAtLeast(0))
        }
    }

    val quickPrompts = if (isHi) {
        listOf(
            AgentMode.FIX to "Security issues और build errors ठीक करें",
            AgentMode.BUILD to "Clean MVVM ViewModel बनाएं",
            AgentMode.UNDERSTAND to "Architecture और flow समझाएं",
            AgentMode.TEST to "Analyzer के लिए unit tests लिखें"
        )
    } else {
        listOf(
            AgentMode.FIX to "Fix security & build errors",
            AgentMode.BUILD to "Build an MVVM ViewModel scaffold",
            AgentMode.UNDERSTAND to "Explain app architecture & flow",
            AgentMode.TEST to "Write unit tests for analyzer"
        )
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .imePadding()
    ) {
        // Status + Mode Selector Header
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            FirebaseNoticeBanner(language = language, isLive = isLiveAiConnected, compact = true)

            if (!agentError.isNullOrBlank()) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = RitikTheme.colors.criticalContainer.copy(alpha = 0.7f),
                    border = BorderStroke(1.dp, RitikTheme.colors.critical.copy(alpha = 0.5f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("agent_error_banner")
                ) {
                    Row(
                        modifier = Modifier.padding(start = 12.dp, top = 6.dp, bottom = 6.dp, end = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ErrorOutline,
                            contentDescription = "AI Error",
                            tint = RitikTheme.colors.critical,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = agentError,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(onClick = onDismissError) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Dismiss error",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    AgentMode.entries.forEach { mode ->
                        val icon = when (mode) {
                            AgentMode.BUILD -> Icons.Rounded.Build
                            AgentMode.UNDERSTAND -> Icons.Rounded.Psychology
                            AgentMode.TEST -> Icons.Rounded.VerifiedUser
                            AgentMode.FIX -> Icons.Rounded.AutoFixHigh
                        }
                        FilterChip(
                            selected = selectedMode == mode,
                            onClick = { onSelectMode(mode) },
                            leadingIcon = {
                                Icon(icon, contentDescription = null, modifier = Modifier.size(16.dp))
                            },
                            label = { Text(if (isHi) mode.labelHi else mode.labelEn) },
                            modifier = Modifier.testTag("agent_mode_${mode.name.lowercase()}")
                        )
                    }
                }
                if (messages.isNotEmpty()) {
                    IconButton(
                        onClick = onClearChat,
                        modifier = Modifier.testTag("clear_chat_button")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.DeleteSweep,
                            contentDescription = "Clear conversation",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        // Chat Timeline
        LazyColumn(
            state = listState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (messages.isEmpty() && !isThinking) {
                item {
                    AgentWelcomeCard(
                        isHi = isHi,
                        selectedMode = selectedMode,
                        quickPrompts = quickPrompts,
                        onPromptClick = { mode, prompt ->
                            onSelectMode(mode)
                            onSendMessage(prompt)
                        }
                    )
                }
            } else {
                items(messages, key = { it.id }) { msg ->
                    ChatMessageBubble(message = msg, isHi = isHi)
                }
            }

            if (isThinking) {
                item {
                    if (!streamingText.isNullOrBlank()) {
                        ChatMessageBubble(
                            message = AgentMessage(
                                id = -1L,
                                role = "assistant",
                                mode = selectedMode,
                                text = streamingText,
                                isPlaceholder = false
                            ),
                            isHi = isHi,
                            isStreaming = true
                        )
                    } else {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, RitikTheme.colors.borderSubtle)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(16.dp),
                                    strokeWidth = 2.dp,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = if (isHi) "Gemini सोच रहा है..." else "Gemini is thinking...",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }

        // Input Composer
        Surface(
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 2.dp,
            border = BorderStroke(0.5.dp, RitikTheme.colors.borderSubtle)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = input,
                    onValueChange = onInputChange,
                    placeholder = {
                        Text(
                            text = if (isHi) {
                                "${selectedMode.labelHi} mode में प्रश्न लिखें..."
                            } else {
                                "Ask in ${selectedMode.labelEn} mode..."
                            }
                        )
                    },
                    maxLines = 3,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("agent_prompt_input")
                )
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(48.dp)
                ) {
                    IconButton(
                        onClick = { onSendMessage(null) },
                        enabled = input.isNotBlank() && !isThinking,
                        modifier = Modifier.testTag("agent_send_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.Send,
                            contentDescription = "Send prompt",
                            tint = MaterialTheme.colorScheme.onPrimary
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AgentWelcomeCard(
    isHi: Boolean,
    selectedMode: AgentMode,
    quickPrompts: List<Pair<AgentMode, String>>,
    onPromptClick: (AgentMode, String) -> Unit
) {
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_agent_avatar)
    } else null

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, RitikTheme.colors.borderSubtle),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            AsyncImage(
                model = R.drawable.img_agent_avatar,
                contentDescription = stringResource(R.string.cd_agent_avatar),
                placeholder = previewPainter,
                error = previewPainter,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(72.dp)
                    .clip(CircleShape)
            )
            Text(
                text = "Ritik AI Coding Agent",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = if (isHi) selectedMode.subtitleHi else selectedMode.subtitleEn,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                quickPrompts.forEach { (mode, text) ->
                    AssistChip(
                        onClick = { onPromptClick(mode, text) },
                        label = {
                            Text(
                                text = "[${if (isHi) mode.labelHi else mode.labelEn}] $text",
                                style = MaterialTheme.typography.bodySmall
                            )
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("quick_prompt_${mode.name.lowercase()}")
                    )
                }
            }
        }
    }
}

@Composable
private fun ChatMessageBubble(
    message: AgentMessage,
    isHi: Boolean,
    isStreaming: Boolean = false
) {
    val isUser = message.role == "user"
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = if (isUser) Alignment.End else Alignment.Start
    ) {
        if (!isUser) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.padding(bottom = 4.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .background(
                            if (isStreaming) RitikTheme.colors.healthy else MaterialTheme.colorScheme.primary,
                            CircleShape
                        )
                )
                Text(
                    text = "Ritik AI • ${if (isHi) message.mode.labelHi else message.mode.labelEn}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                if (isStreaming) {
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = RitikTheme.colors.healthyContainer
                    ) {
                        Text(
                            text = "LIVE",
                            style = MaterialTheme.typography.labelSmall,
                            color = RitikTheme.colors.healthy,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                } else if (message.isPlaceholder) {
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = RitikTheme.colors.warningContainer
                    ) {
                        Text(
                            text = "SAMPLE",
                            style = MaterialTheme.typography.labelSmall,
                            color = RitikTheme.colors.warning,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
            }
        }

        Surface(
            shape = RoundedCornerShape(
                topStart = if (isUser) 16.dp else 4.dp,
                topEnd = if (isUser) 4.dp else 16.dp,
                bottomStart = 16.dp,
                bottomEnd = 16.dp
            ),
            color = if (isUser) {
                MaterialTheme.colorScheme.primaryContainer
            } else {
                MaterialTheme.colorScheme.surface
            },
            border = if (isUser) null else BorderStroke(1.dp, RitikTheme.colors.borderSubtle),
            modifier = Modifier.fillMaxWidth(if (isUser) 0.86f else 0.96f)
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = message.text,
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (isUser) {
                        MaterialTheme.colorScheme.onPrimaryContainer
                    } else {
                        MaterialTheme.colorScheme.onSurface
                    }
                )
                if (!message.codeBlock.isNullOrBlank()) {
                    CodeSnippetBlock(
                        code = message.codeBlock,
                        languageLabel = message.codeLanguage
                    )
                }
            }
        }
    }
}
