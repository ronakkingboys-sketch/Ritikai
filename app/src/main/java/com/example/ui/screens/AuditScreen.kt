package com.example.ui.screens

import android.net.Uri
import android.provider.OpenableColumns
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.FileOpen
import androidx.compose.material.icons.rounded.AutoFixHigh
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Radar
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.analyzer.SampleWorkspaces
import com.example.data.model.AppLanguage
import com.example.data.model.AuditIssue
import com.example.data.model.AuditReport
import com.example.data.model.DiagnosticCategory
import com.example.data.model.SampleWorkspace
import com.example.ui.components.DiffBlock
import com.example.ui.components.HealthScoreGauge
import com.example.ui.components.SeverityBadge
import com.example.ui.components.categoryAccent
import com.example.ui.components.categoryIcon
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.RitikTheme

@Composable
fun AuditScreen(
    language: AppLanguage,
    projectName: String,
    fileName: String,
    code: String,
    isSample: Boolean,
    isScanning: Boolean,
    activeReport: AuditReport?,
    issues: List<AuditIssue>,
    selectedFilter: DiagnosticCategory?,
    onProjectNameChange: (String) -> Unit,
    onFileNameChange: (String) -> Unit,
    onCodeChange: (String) -> Unit,
    onLoadSample: (SampleWorkspace) -> Unit,
    onImportFile: (String, String) -> Unit,
    onRunScan: () -> Unit,
    onSelectFilter: (DiagnosticCategory?) -> Unit,
    onToggleResolved: (AuditIssue) -> Unit,
    onAskAgentFix: (AuditIssue) -> Unit,
    modifier: Modifier = Modifier
) {
    val isHi = language == AppLanguage.HINGLISH
    val context = LocalContext.current
    var showEditor by remember { mutableStateOf(activeReport == null) }

    val openDocLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            val resolvedName = runCatching {
                context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
                    val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    if (cursor.moveToFirst() && idx >= 0) cursor.getString(idx) else null
                }
            }.getOrNull() ?: "ImportedFile.kt"
            val content = runCatching {
                context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
            }.getOrNull().orEmpty()
            if (content.isNotBlank()) {
                onImportFile(resolvedName, content)
            }
        }
    }

    val filteredIssues = remember(issues, selectedFilter) {
        if (selectedFilter == null) issues else issues.filter { it.category == selectedFilter }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Editor & File Import Card
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, RitikTheme.colors.borderSubtle)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { showEditor = !showEditor },
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = if (isHi) "Live Static Code Scanner" else "Live Static Scanner",
                                    style = MaterialTheme.typography.titleMedium
                                )
                                if (isSample) {
                                    Surface(
                                        shape = RoundedCornerShape(6.dp),
                                        color = MaterialTheme.colorScheme.primaryContainer
                                    ) {
                                        Text(
                                            text = "SAMPLE",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                            }
                            Text(
                                text = "$projectName • $fileName (${code.lines().size} lines)",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Icon(
                            imageVector = if (showEditor) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                            contentDescription = "Toggle code editor",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    AnimatedVisibility(visible = showEditor) {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            // Sample workspace chips
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                SampleWorkspaces.all.forEach { sample ->
                                    FilterChip(
                                        selected = isSample && fileName == sample.fileName,
                                        onClick = { onLoadSample(sample) },
                                        label = { Text(sample.fileName) },
                                        modifier = Modifier.testTag("sample_${sample.id}")
                                    )
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedTextField(
                                    value = projectName,
                                    onValueChange = onProjectNameChange,
                                    label = { Text(if (isHi) "प्रोजेक्ट" else "Project") },
                                    singleLine = true,
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("project_name_input")
                                )
                                OutlinedTextField(
                                    value = fileName,
                                    onValueChange = onFileNameChange,
                                    label = { Text(if (isHi) "फ़ाइल" else "File") },
                                    singleLine = true,
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("file_name_input")
                                )
                            }

                            OutlinedTextField(
                                value = code,
                                onValueChange = onCodeChange,
                                label = {
                                    Text(
                                        if (isHi) {
                                            "Kotlin, build.gradle.kts या Manifest paste करें"
                                        } else {
                                            "Paste Kotlin, build.gradle.kts, or Manifest"
                                        }
                                    )
                                },
                                textStyle = MaterialTheme.typography.bodySmall.copy(
                                    fontFamily = JetBrainsMonoFontFamily
                                ),
                                minLines = 6,
                                maxLines = 12,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("code_source_input")
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = { openDocLauncher.launch(arrayOf("*/*")) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("import_file_button")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.FileOpen,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(if (isHi) "Import File" else "Import File")
                        }
                        Button(
                            onClick = onRunScan,
                            enabled = !isScanning,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("run_audit_scan_button")
                        ) {
                            if (isScanning) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(16.dp),
                                    strokeWidth = 2.dp,
                                    color = MaterialTheme.colorScheme.onPrimary
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Rounded.Radar,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(if (isHi) "Scan चलाएं" else "Run Scan")
                        }
                    }
                }
            }
        }

        // Active Report Summary Strip
        if (activeReport != null) {
            item {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, RitikTheme.colors.borderSubtle)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        HealthScoreGauge(
                            score = activeReport.healthScore,
                            size = 74.dp,
                            strokeWidth = 7.dp
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = activeReport.fileName,
                                style = MaterialTheme.typography.titleMedium
                            )
                            val openCount = issues.count { !it.isResolved }
                            val resolvedCount = issues.count { it.isResolved }
                            Text(
                                text = if (isHi) {
                                    "$openCount खुले issues • $resolvedCount ठीक किए गए • ${activeReport.linesScanned} lines"
                                } else {
                                    "$openCount open • $resolvedCount resolved • ${activeReport.linesScanned} lines"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }

        // Category filter chips
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = selectedFilter == null,
                    onClick = { onSelectFilter(null) },
                    label = { Text("${if (isHi) "सभी" else "All"} (${issues.size})") },
                    modifier = Modifier.testTag("filter_all")
                )
                DiagnosticCategory.entries.forEach { cat ->
                    val count = issues.count { it.category == cat }
                    FilterChip(
                        selected = selectedFilter == cat,
                        onClick = { onSelectFilter(cat) },
                        leadingIcon = {
                            Icon(
                                imageVector = categoryIcon(cat),
                                contentDescription = null,
                                tint = categoryAccent(cat),
                                modifier = Modifier.size(16.dp)
                            )
                        },
                        label = { Text("${if (isHi) cat.labelHi else cat.labelEn} ($count)") },
                        modifier = Modifier.testTag("filter_${cat.name.lowercase()}")
                    )
                }
            }
        }

        if (activeReport == null) {
            item {
                AuditEmptyState(isHi = isHi)
            }
        } else if (filteredIssues.isEmpty()) {
            item {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = RitikTheme.colors.healthyContainer.copy(alpha = 0.35f),
                    border = BorderStroke(1.dp, RitikTheme.colors.healthy.copy(alpha = 0.4f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(18.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = "No issues",
                            tint = RitikTheme.colors.healthy,
                            modifier = Modifier.size(28.dp)
                        )
                        Column {
                            Text(
                                text = if (isHi) "कोई issue नहीं मिला!" else "Clean check — zero issues!",
                                style = MaterialTheme.typography.titleMedium,
                                color = RitikTheme.colors.healthy
                            )
                            Text(
                                text = if (isHi) {
                                    "इस category में सभी checks पास हो गए हैं।"
                                } else {
                                    "All static checks passed for this filter."
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        } else {
            items(filteredIssues, key = { it.id }) { issue ->
                AuditIssueCard(
                    issue = issue,
                    isHi = isHi,
                    onToggleResolved = { onToggleResolved(issue) },
                    onAskAgentFix = { onAskAgentFix(issue) }
                )
            }
        }

        item { Spacer(modifier = Modifier.height(12.dp)) }
    }
}

@Composable
private fun AuditEmptyState(isHi: Boolean) {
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
            verticalArrangement = Arrangement.spacedBy(12.dp)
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
                text = if (isHi) "पहली प्रोजेक्ट जाँच शुरू करें" else "Run Your First Code Audit",
                style = MaterialTheme.typography.titleMedium
            )
            Text(
                text = if (isHi) {
                    "ऊपर 'Run Scan' दबाएं ताकि Ritik AI Project Health, Dependencies, Build Errors और Security issues तुरंत जाँच सके।"
                } else {
                    "Tap 'Run Scan' above to inspect health, missing dependencies, build errors, and security vulnerabilities."
                },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun AuditIssueCard(
    issue: AuditIssue,
    isHi: Boolean,
    onToggleResolved: () -> Unit,
    onAskAgentFix: () -> Unit,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }
    val catAccent = categoryAccent(issue.category)

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable { expanded = !expanded }
            .testTag("issue_card_${issue.ruleId}_${issue.lineNumber}"),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface.copy(alpha = if (issue.isResolved) 0.55f else 1f),
        border = BorderStroke(
            width = 1.dp,
            color = if (issue.isResolved) RitikTheme.colors.healthy.copy(alpha = 0.4f)
            else RitikTheme.colors.borderSubtle
        )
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
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    SeverityBadge(issue.severity)
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = catAccent.copy(alpha = 0.14f)
                    ) {
                        Text(
                            text = "${issue.ruleId} • L${issue.lineNumber}",
                            style = MaterialTheme.typography.labelSmall,
                            color = catAccent,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                        )
                    }
                }
                Icon(
                    imageVector = if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                    contentDescription = "Expand issue",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(20.dp)
                )
            }

            Text(
                text = if (isHi) issue.titleHi else issue.titleEn,
                style = MaterialTheme.typography.titleSmall,
                textDecoration = if (issue.isResolved) TextDecoration.LineThrough else null,
                fontWeight = FontWeight.SemiBold
            )

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(RitikTheme.colors.codeSurface, RoundedCornerShape(8.dp))
                    .padding(horizontal = 10.dp, vertical = 6.dp)
            ) {
                Text(
                    text = issue.snippet,
                    fontFamily = JetBrainsMonoFontFamily,
                    style = MaterialTheme.typography.bodySmall,
                    color = RitikTheme.colors.codeOnSurface,
                    maxLines = if (expanded) 8 else 2
                )
            }

            AnimatedVisibility(visible = expanded) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = if (isHi) issue.descriptionHi else issue.descriptionEn,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = if (isHi) "प्रस्तावित Patch (Diff)" else "Suggested Patch (Diff)",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    DiffBlock(beforeCode = issue.beforeFix, afterCode = issue.afterFix)

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = onToggleResolved,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("resolve_issue_${issue.id}")
                        ) {
                            Icon(
                                imageVector = if (issue.isResolved) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                                contentDescription = null,
                                tint = if (issue.isResolved) RitikTheme.colors.healthy else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (issue.isResolved) {
                                    if (isHi) "Resolved" else "Resolved"
                                } else {
                                    if (isHi) "Mark Fixed" else "Mark Fixed"
                                }
                            )
                        }
                        Button(
                            onClick = onAskAgentFix,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("ask_agent_fix_${issue.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AutoFixHigh,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(if (isHi) "AI Fix पूछें" else "Ask Agent")
                        }
                    }
                }
            }
        }
    }
}
