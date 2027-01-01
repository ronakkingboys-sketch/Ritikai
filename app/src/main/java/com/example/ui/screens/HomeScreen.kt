package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AutoFixHigh
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.Radar
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.model.AgentMode
import com.example.data.model.AppLanguage
import com.example.data.model.AuditReport
import com.example.data.model.DiagnosticCategory
import com.example.ui.components.FirebaseNoticeBanner
import com.example.ui.components.HealthScoreGauge
import com.example.ui.components.categoryAccent
import com.example.ui.components.categoryIcon
import com.example.ui.theme.RitikTheme
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun HomeScreen(
    language: AppLanguage,
    isLiveAiConnected: Boolean = false,
    reports: List<AuditReport>,
    isScanning: Boolean,
    onRunQuickScan: () -> Unit,
    onOpenCategory: (DiagnosticCategory?) -> Unit,
    onOpenAgentMode: (AgentMode) -> Unit,
    onOpenReport: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val isHi = language == AppLanguage.HINGLISH
    val latest = reports.firstOrNull()

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Hero Identity Banner
        item {
            HeroIdentityCard(
                isHi = isHi,
                isScanning = isScanning,
                onRunQuickScan = onRunQuickScan,
                onOpenAgent = { onOpenAgentMode(AgentMode.BUILD) }
            )
        }

        // AI Connection Status Banner
        item {
            FirebaseNoticeBanner(language = language, isLive = isLiveAiConnected, compact = false)
        }

        // 4 Core Agent Lifecycle Pillars: Build -> Understand -> Test -> Fix
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = if (isHi) "Ritik AI Beta Lifecycle" else "Agent Lifecycle",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    LifecyclePillarTile(
                        title = if (isHi) "बनाए" else "Build",
                        subtitle = "BUILD",
                        icon = Icons.Rounded.Build,
                        accent = MaterialTheme.colorScheme.primary,
                        onClick = { onOpenAgentMode(AgentMode.BUILD) },
                        modifier = Modifier.weight(1f)
                    )
                    LifecyclePillarTile(
                        title = if (isHi) "समझे" else "Understand",
                        subtitle = "READ",
                        icon = Icons.Rounded.Psychology,
                        accent = RitikTheme.colors.info,
                        onClick = { onOpenAgentMode(AgentMode.UNDERSTAND) },
                        modifier = Modifier.weight(1f)
                    )
                    LifecyclePillarTile(
                        title = if (isHi) "परखे" else "Test",
                        subtitle = "TEST",
                        icon = Icons.Rounded.VerifiedUser,
                        accent = RitikTheme.colors.healthy,
                        onClick = { onOpenAgentMode(AgentMode.TEST) },
                        modifier = Modifier.weight(1f)
                    )
                    LifecyclePillarTile(
                        title = if (isHi) "सुधारे" else "Fix",
                        subtitle = "FIX",
                        icon = Icons.Rounded.AutoFixHigh,
                        accent = RitikTheme.colors.warning,
                        onClick = { onOpenAgentMode(AgentMode.FIX) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // Health Summary Card + 4 Diagnostic KPIs
        item {
            ProjectHealthOverviewCard(
                latest = latest,
                isHi = isHi,
                onRunQuickScan = onRunQuickScan,
                onOpenCategory = onOpenCategory
            )
        }

        // 4 Category KPI Cards (2x2 Grid)
        item {
            val healthCount = latest?.healthCount ?: 0
            val depsCount = latest?.depsCount ?: 0
            val buildCount = latest?.buildCount ?: 0
            val securityCount = latest?.securityCount ?: 0

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = if (isHi) "प्रोजेक्ट डायग्नोस्टिक्स (Live Scanner)" else "Project Diagnostics",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    DiagnosticKpiCard(
                        category = DiagnosticCategory.HEALTH,
                        count = healthCount,
                        isHi = isHi,
                        subtitle = if (isHi) "कोड गुणवत्ता" else "Code hygiene",
                        onClick = { onOpenCategory(DiagnosticCategory.HEALTH) },
                        modifier = Modifier.weight(1f)
                    )
                    DiagnosticKpiCard(
                        category = DiagnosticCategory.DEPENDENCIES,
                        count = depsCount,
                        isHi = isHi,
                        subtitle = if (isHi) "missing / legacy" else "Missing / legacy",
                        onClick = { onOpenCategory(DiagnosticCategory.DEPENDENCIES) },
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    DiagnosticKpiCard(
                        category = DiagnosticCategory.BUILD,
                        count = buildCount,
                        isHi = isHi,
                        subtitle = if (isHi) "syntax / crash जोखिम" else "Syntax / crash risks",
                        onClick = { onOpenCategory(DiagnosticCategory.BUILD) },
                        modifier = Modifier.weight(1f)
                    )
                    DiagnosticKpiCard(
                        category = DiagnosticCategory.SECURITY,
                        count = securityCount,
                        isHi = isHi,
                        subtitle = if (isHi) "keys / HTTP / perms" else "Keys / HTTP / perms",
                        onClick = { onOpenCategory(DiagnosticCategory.SECURITY) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // Recent Scans
        if (reports.isNotEmpty()) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (isHi) "हाल की स्कैन रिपोर्ट्स" else "Recent Audit Reports",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        text = "${reports.size}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
            items(reports.take(3), key = { it.id }) { report ->
                RecentReportRow(
                    report = report,
                    isHi = isHi,
                    onClick = { onOpenReport(report.id) }
                )
            }
        }

        item { Spacer(modifier = Modifier.height(12.dp)) }
    }
}

@Composable
private fun HeroIdentityCard(
    isHi: Boolean,
    isScanning: Boolean,
    onRunQuickScan: () -> Unit,
    onOpenAgent: () -> Unit
) {
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_ritik_hero)
    } else null

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp)),
        shape = RoundedCornerShape(22.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.28f)),
        color = MaterialTheme.colorScheme.surface
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            AsyncImage(
                model = R.drawable.img_ritik_hero,
                contentDescription = stringResource(R.string.cd_hero_banner),
                placeholder = previewPainter,
                error = previewPainter,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(216.dp)
            )
            // Smooth dark scrim for crisp readability
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(216.dp)
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(
                                Color(0xF00B0F17),
                                Color(0xCC0B0F17),
                                Color(0x400B0F17)
                            )
                        )
                    )
            )
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.16f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f))
                ) {
                    Text(
                        text = "RITIK AI • BETA v0.1",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
                Text(
                    text = if (isHi) {
                        "पूरा Software बनाए,\nसमझे, Test करे और सुधारे"
                    } else {
                        "Build, Understand,\nTest & Fix Software"
                    },
                    style = MaterialTheme.typography.headlineMedium,
                    color = Color(0xFFF1F5F9),
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = if (isHi) {
                        stringResource(R.string.hero_tagline_hi)
                    } else {
                        stringResource(R.string.hero_tagline_en)
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFFCBD5E1),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.fillMaxWidth(0.88f)
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.padding(top = 4.dp)
                ) {
                    Button(
                        onClick = onRunQuickScan,
                        enabled = !isScanning,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        ),
                        modifier = Modifier.testTag("hero_scan_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Radar,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (isHi) "Scan करें" else "Run Audit",
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                    OutlinedButton(
                        onClick = onOpenAgent,
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.35f)),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                        modifier = Modifier.testTag("hero_agent_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Code,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(text = if (isHi) "Agent" else "Open Agent")
                    }
                }
            }
        }
    }
}

@Composable
private fun LifecyclePillarTile(
    title: String,
    subtitle: String,
    icon: ImageVector,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .testTag("pillar_${subtitle.lowercase()}"),
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, RitikTheme.colors.borderSubtle)
    ) {
        Column(
            modifier = Modifier.padding(vertical = 12.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .background(accent.copy(alpha = 0.14f), RoundedCornerShape(10.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = accent,
                    modifier = Modifier.size(18.dp)
                )
            }
            Text(
                text = title,
                style = MaterialTheme.typography.labelLarge,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = accent
            )
        }
    }
}

@Composable
private fun ProjectHealthOverviewCard(
    latest: AuditReport?,
    isHi: Boolean,
    onRunQuickScan: () -> Unit,
    onOpenCategory: (DiagnosticCategory?) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, RitikTheme.colors.borderSubtle)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            HealthScoreGauge(
                score = latest?.healthScore ?: 0,
                label = if (latest != null) "/ 100" else if (isHi) "NO SCAN" else "READY"
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = latest?.projectName ?: if (isHi) "पहला Project Scan करें" else "Ready for First Audit",
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = if (latest != null) {
                        val total = latest.healthCount + latest.depsCount + latest.buildCount + latest.securityCount
                        if (isHi) {
                            "${latest.fileName} • ${latest.linesScanned} lines • $total findings"
                        } else {
                            "${latest.fileName} • ${latest.linesScanned} lines • $total issues"
                        }
                    } else {
                        if (isHi) {
                            "Sample workspace या अपना code paste करके health, dependencies, build और security जाँचें।"
                        } else {
                            "Scan a sample workspace or your own code to audit health, dependencies, build & security."
                        }
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable {
                            if (latest != null) onOpenCategory(null) else onRunQuickScan()
                        }
                        .padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (latest != null) {
                            if (isHi) "सभी issues देखें" else "Inspect all issues"
                        } else {
                            if (isHi) "Sample scan चलाएं" else "Run sample scan"
                        },
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun DiagnosticKpiCard(
    category: DiagnosticCategory,
    count: Int,
    isHi: Boolean,
    subtitle: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val accent = categoryAccent(category)
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .testTag("kpi_${category.name.lowercase()}"),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, RitikTheme.colors.borderSubtle)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .background(accent.copy(alpha = 0.14f), RoundedCornerShape(10.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = categoryIcon(category),
                        contentDescription = category.labelEn,
                        tint = accent,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Text(
                    text = "$count",
                    style = MaterialTheme.typography.headlineMedium,
                    color = if (count > 0) accent else MaterialTheme.colorScheme.onSurfaceVariant,
                    fontWeight = FontWeight.Bold
                )
            }
            Text(
                text = if (isHi) category.labelHi else category.labelEn,
                style = MaterialTheme.typography.titleSmall
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun RecentReportRow(
    report: AuditReport,
    isHi: Boolean,
    onClick: () -> Unit
) {
    val dateFormat = SimpleDateFormat("dd MMM, HH:mm", Locale.getDefault())
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .testTag("recent_report_${report.id}"),
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, RitikTheme.colors.borderSubtle)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            HealthScoreGauge(
                score = report.healthScore,
                size = 50.dp,
                strokeWidth = 5.dp
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = report.projectName,
                    style = MaterialTheme.typography.titleSmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${report.fileName} • ${dateFormat.format(Date(report.createdAt))}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            if (report.isSampleWorkspace) {
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant
                ) {
                    Text(
                        text = if (isHi) "SAMPLE" else "SAMPLE",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.width(6.dp))
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                contentDescription = "Open report",
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}
