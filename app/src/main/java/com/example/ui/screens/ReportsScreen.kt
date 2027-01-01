package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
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
import com.example.data.model.AppLanguage
import com.example.data.model.AuditIssue
import com.example.data.model.AuditReport
import com.example.data.model.DiagnosticCategory
import com.example.ui.components.HealthScoreGauge
import com.example.ui.components.categoryAccent
import com.example.ui.theme.RitikTheme
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun ReportsScreen(
    language: AppLanguage,
    reports: List<AuditReport>,
    detailReport: AuditReport?,
    detailIssues: List<AuditIssue>,
    onOpenDetail: (Long) -> Unit,
    onCloseDetail: () -> Unit,
    onLoadInAudit: (Long) -> Unit,
    onDeleteReport: (Long) -> Unit,
    onToggleIssueResolved: (AuditIssue) -> Unit,
    onAskAgentFix: (AuditIssue) -> Unit,
    modifier: Modifier = Modifier
) {
    val isHi = language == AppLanguage.HINGLISH

    if (detailReport != null) {
        BackHandler { onCloseDetail() }
        ReportDetailView(
            report = detailReport,
            issues = detailIssues,
            isHi = isHi,
            onBack = onCloseDetail,
            onLoadInAudit = { onLoadInAudit(detailReport.id) },
            onDelete = { onDeleteReport(detailReport.id) },
            onToggleResolved = onToggleIssueResolved,
            onAskAgentFix = onAskAgentFix,
            modifier = modifier
        )
        return
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                text = if (isHi) "सेव की गई Audit रिपोर्ट्स" else "Saved Audit Reports",
                style = MaterialTheme.typography.titleLarge
            )
            Text(
                text = if (isHi) {
                    "सभी रिपोर्ट्स आपके device पर Room Database में सुरक्षित सेव हैं।"
                } else {
                    "All scan reports are stored locally on device using Room."
                },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        if (reports.isEmpty()) {
            item {
                val previewPainter = if (LocalInspectionMode.current) {
                    painterResource(R.drawable.img_audit_scan)
                } else null
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, RitikTheme.colors.borderSubtle),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        AsyncImage(
                            model = R.drawable.img_audit_scan,
                            contentDescription = stringResource(R.string.cd_audit_illustration),
                            placeholder = previewPainter,
                            error = previewPainter,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(150.dp)
                                .clip(RoundedCornerShape(14.dp))
                        )
                        Text(
                            text = if (isHi) "अभी कोई रिपोर्ट नहीं है" else "No reports saved yet",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            text = if (isHi) {
                                "Audit या Home tab से पहला Static Scan चलाएं।"
                            } else {
                                "Run a static scan from Home or Audit to save your first report."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        } else {
            items(reports, key = { it.id }) { report ->
                val dateStr = SimpleDateFormat("dd MMM yyyy • HH:mm", Locale.getDefault())
                    .format(Date(report.createdAt))
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, RitikTheme.colors.borderSubtle),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .clickable { onOpenDetail(report.id) }
                        .testTag("report_item_${report.id}")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        HealthScoreGauge(
                            score = report.healthScore,
                            size = 56.dp,
                            strokeWidth = 6.dp
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = report.projectName,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${report.fileName} • $dateStr",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                MiniCountPill("H:${report.healthCount}", DiagnosticCategory.HEALTH)
                                MiniCountPill("D:${report.depsCount}", DiagnosticCategory.DEPENDENCIES)
                                MiniCountPill("B:${report.buildCount}", DiagnosticCategory.BUILD)
                                MiniCountPill("S:${report.securityCount}", DiagnosticCategory.SECURITY)
                            }
                        }
                        IconButton(
                            onClick = { onDeleteReport(report.id) },
                            modifier = Modifier.testTag("delete_report_${report.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Delete,
                                contentDescription = "Delete report",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
        item { Spacer(modifier = Modifier.height(12.dp)) }
    }
}

@Composable
private fun MiniCountPill(text: String, category: DiagnosticCategory) {
    val accent = categoryAccent(category)
    Surface(
        shape = RoundedCornerShape(6.dp),
        color = accent.copy(alpha = 0.14f)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = accent,
            modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
        )
    }
}

@Composable
private fun ReportDetailView(
    report: AuditReport,
    issues: List<AuditIssue>,
    isHi: Boolean,
    onBack: () -> Unit,
    onLoadInAudit: () -> Unit,
    onDelete: () -> Unit,
    onToggleResolved: (AuditIssue) -> Unit,
    onAskAgentFix: (AuditIssue) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("report_detail_back")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Back to reports"
                        )
                    }
                    Text(
                        text = report.projectName,
                        style = MaterialTheme.typography.titleLarge,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                IconButton(
                    onClick = onDelete,
                    modifier = Modifier.testTag("detail_delete_report")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Delete,
                        contentDescription = "Delete report",
                        tint = RitikTheme.colors.critical
                    )
                }
            }
        }

        item {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, RitikTheme.colors.borderSubtle),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        HealthScoreGauge(
                            score = report.healthScore,
                            size = 86.dp,
                            strokeWidth = 8.dp,
                            label = "/ 100"
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(report.fileName, style = MaterialTheme.typography.titleMedium)
                            Text(
                                text = "${report.linesScanned} lines • ${issues.size} findings",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                MiniCountPill("H:${report.healthCount}", DiagnosticCategory.HEALTH)
                                MiniCountPill("D:${report.depsCount}", DiagnosticCategory.DEPENDENCIES)
                                MiniCountPill("B:${report.buildCount}", DiagnosticCategory.BUILD)
                                MiniCountPill("S:${report.securityCount}", DiagnosticCategory.SECURITY)
                            }
                        }
                    }
                    Button(
                        onClick = onLoadInAudit,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("open_in_audit_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.OpenInNew,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(if (isHi) "Audit tab में खोलें" else "Open in Audit Scanner")
                    }
                }
            }
        }

        items(issues, key = { it.id }) { issue ->
            AuditIssueCard(
                issue = issue,
                isHi = isHi,
                onToggleResolved = { onToggleResolved(issue) },
                onAskAgentFix = { onAskAgentFix(issue) }
            )
        }
        item { Spacer(modifier = Modifier.height(12.dp)) }
    }
}
