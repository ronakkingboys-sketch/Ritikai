package com.example.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CloudOff
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BugReport
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Extension
import androidx.compose.material.icons.rounded.HealthAndSafety
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.SettingsBrightness
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.data.model.AppLanguage
import com.example.data.model.DiagnosticCategory
import com.example.data.model.Severity
import com.example.data.model.ThemeMode
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.RitikTheme

@Composable
fun FirebaseNoticeBanner(
    language: AppLanguage,
    isLive: Boolean = false,
    compact: Boolean = false,
    modifier: Modifier = Modifier
) {
    val isHi = language == AppLanguage.HINGLISH
    val accent = if (isLive) RitikTheme.colors.healthy else RitikTheme.colors.warning
    val bg = if (isLive) {
        RitikTheme.colors.healthyContainer.copy(alpha = 0.55f)
    } else {
        RitikTheme.colors.warningContainer.copy(alpha = 0.55f)
    }
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("firebase_notice_banner"),
        shape = RoundedCornerShape(14.dp),
        color = bg,
        border = BorderStroke(1.dp, accent.copy(alpha = 0.45f))
    ) {
        Row(
            modifier = Modifier.padding(
                horizontal = 14.dp,
                vertical = if (compact) 10.dp else 12.dp
            ),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = if (isLive) Icons.Rounded.AutoAwesome else Icons.Outlined.CloudOff,
                contentDescription = if (isLive) "Live Gemini connected" else "AI offline notice",
                tint = accent,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (isLive) {
                        if (isHi) "Live Gemini AI जुड़ा हुआ है" else "Live Gemini AI Connected"
                    } else {
                        if (isHi) "AI फ़ीचर्स के लिए Firebase आवश्यक है" else "AI features require Firebase"
                    },
                    style = MaterialTheme.typography.titleSmall,
                    color = accent
                )
                if (!compact) {
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = if (isLive) {
                            if (isHi) {
                                "Firebase AI Logic सक्रिय है — build, understand, test और fix के लिए real-time streaming उत्तर।"
                            } else {
                                "Powered by Firebase AI Logic with real-time streaming for build, understand, test & fix."
                            }
                        } else {
                            if (isHi) {
                                "AI उत्तर अभी sample placeholders हैं। Local static code scanner पूरी तरह live है।"
                            } else {
                                "AI responses are currently labeled samples. Local static scanning runs live on device."
                            }
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.85f)
                    )
                }
            }
        }
    }
}

@Composable
fun HealthScoreGauge(
    score: Int,
    modifier: Modifier = Modifier,
    size: Dp = 116.dp,
    strokeWidth: Dp = 10.dp,
    label: String? = null
) {
    val clamped = score.coerceIn(0, 100)
    val animatedProgress by animateFloatAsState(
        targetValue = clamped / 100f,
        animationSpec = tween(durationMillis = 700),
        label = "health_gauge"
    )
    val trackColor = MaterialTheme.colorScheme.surfaceVariant
    val primaryColor = when {
        clamped >= 80 -> RitikTheme.colors.healthy
        clamped >= 55 -> RitikTheme.colors.warning
        else -> RitikTheme.colors.critical
    }
    val secondaryColor = when {
        clamped >= 80 -> MaterialTheme.colorScheme.primary
        clamped >= 55 -> RitikTheme.colors.healthy
        else -> RitikTheme.colors.warning
    }

    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val strokePx = strokeWidth.toPx()
            val inset = strokePx / 2f
            val arcSize = Size(this.size.width - strokePx, this.size.height - strokePx)
            val topLeft = Offset(inset, inset)

            drawArc(
                color = trackColor,
                startAngle = 140f,
                sweepAngle = 260f,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = strokePx, cap = StrokeCap.Round)
            )
            drawArc(
                brush = Brush.sweepGradient(listOf(primaryColor, secondaryColor, primaryColor)),
                startAngle = 140f,
                sweepAngle = 260f * animatedProgress,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = strokePx, cap = StrokeCap.Round)
            )
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "$clamped",
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.Bold,
                color = primaryColor
            )
            if (label != null) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
fun SeverityBadge(severity: Severity, modifier: Modifier = Modifier) {
    val (fg, bg) = when (severity) {
        Severity.CRITICAL -> RitikTheme.colors.critical to RitikTheme.colors.criticalContainer
        Severity.HIGH -> Color(0xFFFB923C) to Color(0xFF3E200B)
        Severity.WARN -> RitikTheme.colors.warning to RitikTheme.colors.warningContainer
        Severity.INFO -> RitikTheme.colors.info to RitikTheme.colors.infoContainer
    }
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(6.dp),
        color = bg,
        border = BorderStroke(0.5.dp, fg.copy(alpha = 0.4f))
    ) {
        Text(
            text = severity.label,
            style = MaterialTheme.typography.labelSmall,
            color = fg,
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
        )
    }
}

@Composable
fun categoryIcon(category: DiagnosticCategory): ImageVector = when (category) {
    DiagnosticCategory.HEALTH -> Icons.Rounded.HealthAndSafety
    DiagnosticCategory.DEPENDENCIES -> Icons.Rounded.Extension
    DiagnosticCategory.BUILD -> Icons.Rounded.BugReport
    DiagnosticCategory.SECURITY -> Icons.Rounded.Shield
}

@Composable
fun categoryAccent(category: DiagnosticCategory): Color = when (category) {
    DiagnosticCategory.HEALTH -> RitikTheme.colors.healthy
    DiagnosticCategory.DEPENDENCIES -> RitikTheme.colors.warning
    DiagnosticCategory.BUILD -> MaterialTheme.colorScheme.primary
    DiagnosticCategory.SECURITY -> RitikTheme.colors.critical
}

@Composable
fun CodeSnippetBlock(
    code: String,
    languageLabel: String = "kotlin",
    modifier: Modifier = Modifier
) {
    val clipboard = LocalClipboardManager.current
    var copied by remember { mutableStateOf(false) }

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        color = RitikTheme.colors.codeSurface,
        border = BorderStroke(1.dp, RitikTheme.colors.borderSubtle)
    ) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f))
                    .padding(start = 12.dp, end = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = languageLabel.uppercase(),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary
                )
                IconButton(
                    onClick = {
                        clipboard.setText(AnnotatedString(code))
                        copied = true
                    },
                    modifier = Modifier.testTag("copy_code_button")
                ) {
                    Icon(
                        imageVector = if (copied) Icons.Rounded.Check else Icons.Outlined.ContentCopy,
                        contentDescription = "Copy code",
                        tint = if (copied) RitikTheme.colors.healthy else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(12.dp)
            ) {
                Text(
                    text = code,
                    fontFamily = JetBrainsMonoFontFamily,
                    style = MaterialTheme.typography.bodySmall,
                    color = RitikTheme.colors.codeOnSurface
                )
            }
        }
    }
}

@Composable
fun DiffBlock(
    beforeCode: String,
    afterCode: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        color = RitikTheme.colors.codeSurface,
        border = BorderStroke(1.dp, RitikTheme.colors.borderSubtle)
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            beforeCode.lines().forEach { line ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(RitikTheme.colors.diffRemovedBg, RoundedCornerShape(4.dp))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "- ",
                        fontFamily = JetBrainsMonoFontFamily,
                        style = MaterialTheme.typography.bodySmall,
                        color = RitikTheme.colors.diffRemovedText
                    )
                    Text(
                        text = line,
                        fontFamily = JetBrainsMonoFontFamily,
                        style = MaterialTheme.typography.bodySmall,
                        color = RitikTheme.colors.diffRemovedText
                    )
                }
            }
            Spacer(modifier = Modifier.height(6.dp))
            afterCode.lines().forEach { line ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(RitikTheme.colors.diffAddedBg, RoundedCornerShape(4.dp))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "+ ",
                        fontFamily = JetBrainsMonoFontFamily,
                        style = MaterialTheme.typography.bodySmall,
                        color = RitikTheme.colors.diffAddedText
                    )
                    Text(
                        text = line,
                        fontFamily = JetBrainsMonoFontFamily,
                        style = MaterialTheme.typography.bodySmall,
                        color = RitikTheme.colors.diffAddedText
                    )
                }
            }
        }
    }
}

@Composable
fun RitikSettingsDialog(
    language: AppLanguage,
    themeMode: ThemeMode,
    isLiveAiConnected: Boolean = false,
    onToggleLanguage: () -> Unit,
    onSelectTheme: (ThemeMode) -> Unit,
    onClearHistory: () -> Unit,
    onDismiss: () -> Unit
) {
    val isHi = language == AppLanguage.HINGLISH
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (isHi) "Ritik AI सेटिंग्स" else "Ritik AI Settings",
                    style = MaterialTheme.typography.titleLarge
                )
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Rounded.Close, contentDescription = "Close settings")
                }
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Text(
                    text = if (isHi) "भाषा (Language)" else "Language",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = language == AppLanguage.HINGLISH,
                        onClick = { if (language != AppLanguage.HINGLISH) onToggleLanguage() },
                        label = { Text("हिन्दी / EN") }
                    )
                    FilterChip(
                        selected = language == AppLanguage.ENGLISH,
                        onClick = { if (language != AppLanguage.ENGLISH) onToggleLanguage() },
                        label = { Text("English") }
                    )
                }

                HorizontalDivider(color = RitikTheme.colors.borderSubtle)

                Text(
                    text = if (isHi) "थीम (Theme)" else "Appearance",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ThemeMode.entries.forEach { mode ->
                        val icon = when (mode) {
                            ThemeMode.DARK -> Icons.Rounded.DarkMode
                            ThemeMode.LIGHT -> Icons.Rounded.LightMode
                            ThemeMode.SYSTEM -> Icons.Rounded.SettingsBrightness
                        }
                        FilterChip(
                            selected = themeMode == mode,
                            onClick = { onSelectTheme(mode) },
                            leadingIcon = {
                                Icon(icon, contentDescription = null, modifier = Modifier.size(16.dp))
                            },
                            label = {
                                Text(if (isHi) mode.labelHi else mode.labelEn)
                            }
                        )
                    }
                }

                HorizontalDivider(color = RitikTheme.colors.borderSubtle)

                FirebaseNoticeBanner(language = language, isLive = isLiveAiConnected, compact = false)

                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = RitikTheme.colors.criticalContainer.copy(alpha = 0.4f),
                    border = BorderStroke(1.dp, RitikTheme.colors.critical.copy(alpha = 0.3f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            onClearHistory()
                            onDismiss()
                        }
                ) {
                    Text(
                        text = if (isHi) "सभी saved reports मिटाएं" else "Clear all saved reports",
                        style = MaterialTheme.typography.labelLarge,
                        color = RitikTheme.colors.critical,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(if (isHi) "बंद करें" else "Done")
            }
        }
    )
}
