package com.example.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Assessment
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Psychology
import androidx.compose.material.icons.outlined.Radar
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.Assessment
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.Radar
import androidx.compose.material.icons.rounded.Terminal
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.AppLanguage
import com.example.data.model.AppTab
import com.example.ui.components.RitikSettingsDialog
import com.example.ui.screens.AgentScreen
import com.example.ui.screens.AuditScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.ReportsScreen
import com.example.ui.theme.RitikTheme

private data class NavDestination(
    val tab: AppTab,
    val labelEn: String,
    val labelHi: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

private val destinations = listOf(
    NavDestination(AppTab.HOME, "Home", "होम", Icons.Rounded.Home, Icons.Outlined.Home),
    NavDestination(AppTab.AUDIT, "Audit", "जाँच", Icons.Rounded.Radar, Icons.Outlined.Radar),
    NavDestination(AppTab.AGENT, "Agent", "एजेंट", Icons.Rounded.Psychology, Icons.Outlined.Psychology),
    NavDestination(AppTab.REPORTS, "Reports", "रिपोर्ट", Icons.Rounded.Assessment, Icons.Outlined.Assessment)
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RitikAiApp(viewModel: RitikViewModel) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val language by viewModel.language.collectAsStateWithLifecycle()
    val themeMode by viewModel.themeMode.collectAsStateWithLifecycle()
    val reports by viewModel.reports.collectAsStateWithLifecycle()
    val messages by viewModel.messages.collectAsStateWithLifecycle()
    val activeIssues by viewModel.activeIssues.collectAsStateWithLifecycle()
    val detailIssues by viewModel.detailIssues.collectAsStateWithLifecycle()

    val isHi = language == AppLanguage.HINGLISH
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(uiState.statusBannerMessage) {
        val msg = uiState.statusBannerMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            viewModel.consumeBannerMessage()
        }
    }

    if (uiState.showSettingsDialog) {
        RitikSettingsDialog(
            language = language,
            themeMode = themeMode,
            isLiveAiConnected = viewModel.isLiveAiConnected,
            onToggleLanguage = viewModel::toggleLanguage,
            onSelectTheme = viewModel::setThemeMode,
            onClearHistory = viewModel::clearAllReports,
            onDismiss = { viewModel.setShowSettingsDialog(false) }
        )
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = MaterialTheme.colorScheme.background,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            contentWindowInsets = WindowInsets.navigationBars,
            topBar = {
                TopAppBar(
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.background
                    ),
                    title = {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .background(
                                        MaterialTheme.colorScheme.primaryContainer,
                                        RoundedCornerShape(9.dp)
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Terminal,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Text(
                                text = "Ritik AI",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold
                            )
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.14f),
                                border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f))
                            ) {
                                Text(
                                    text = "BETA",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                    },
                    actions = {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, RitikTheme.colors.borderSubtle),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(8.dp))
                                .clickable(onClick = viewModel::toggleLanguage)
                                .testTag("language_toggle_chip")
                        ) {
                            Text(
                                text = language.displayLabel,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(2.dp))
                        IconButton(
                            onClick = { viewModel.setShowSettingsDialog(true) },
                            modifier = Modifier.testTag("settings_button")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Settings,
                                contentDescription = "Settings",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                )
            },
            bottomBar = {
                if (!useRail) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface,
                        windowInsets = WindowInsets.navigationBars
                    ) {
                        destinations.forEach { dest ->
                            val selected = uiState.currentTab == dest.tab
                            NavigationBarItem(
                                selected = selected,
                                onClick = { viewModel.selectTab(dest.tab) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = dest.labelEn
                                    )
                                },
                                label = {
                                    Text(if (isHi) dest.labelHi else dest.labelEn)
                                },
                                modifier = Modifier.testTag("nav_${dest.tab.route}")
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useRail) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface,
                        modifier = Modifier.fillMaxHeight()
                    ) {
                        destinations.forEach { dest ->
                            val selected = uiState.currentTab == dest.tab
                            NavigationRailItem(
                                selected = selected,
                                onClick = { viewModel.selectTab(dest.tab) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = dest.labelEn
                                    )
                                },
                                label = {
                                    Text(if (isHi) dest.labelHi else dest.labelEn)
                                },
                                modifier = Modifier.testTag("rail_${dest.tab.route}")
                            )
                        }
                    }
                }

                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.TopCenter
                ) {
                    val contentModifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 760.dp)

                    val activeReport = reports.firstOrNull { it.id == uiState.activeReportId }
                    val detailReport = reports.firstOrNull { it.id == uiState.detailReportId }

                    when (uiState.currentTab) {
                        AppTab.HOME -> HomeScreen(
                            language = language,
                            isLiveAiConnected = viewModel.isLiveAiConnected,
                            reports = reports,
                            isScanning = uiState.isScanning,
                            onRunQuickScan = { viewModel.runAuditScan(navigateToAudit = true) },
                            onOpenCategory = { viewModel.openCategoryAudit(it) },
                            onOpenAgentMode = { mode ->
                                viewModel.selectAgentMode(mode)
                                viewModel.selectTab(AppTab.AGENT)
                            },
                            onOpenReport = { id ->
                                viewModel.openReportDetail(id)
                                viewModel.selectTab(AppTab.REPORTS)
                            },
                            modifier = contentModifier
                        )

                        AppTab.AUDIT -> AuditScreen(
                            language = language,
                            projectName = uiState.editorProjectName,
                            fileName = uiState.editorFileName,
                            code = uiState.editorCode,
                            isSample = uiState.editorIsSample,
                            isScanning = uiState.isScanning,
                            activeReport = activeReport,
                            issues = activeIssues,
                            selectedFilter = uiState.selectedCategoryFilter,
                            onProjectNameChange = viewModel::updateEditorProjectName,
                            onFileNameChange = viewModel::updateEditorFileName,
                            onCodeChange = viewModel::updateEditorCode,
                            onLoadSample = viewModel::loadSampleWorkspace,
                            onImportFile = viewModel::loadImportedFile,
                            onRunScan = { viewModel.runAuditScan(navigateToAudit = false) },
                            onSelectFilter = viewModel::selectCategoryFilter,
                            onToggleResolved = viewModel::toggleIssueResolved,
                            onAskAgentFix = viewModel::askAgentAboutIssue,
                            modifier = contentModifier
                        )

                        AppTab.AGENT -> AgentScreen(
                            language = language,
                            isLiveAiConnected = viewModel.isLiveAiConnected,
                            selectedMode = uiState.agentMode,
                            input = uiState.agentInput,
                            messages = messages,
                            isThinking = uiState.isAgentThinking,
                            streamingText = uiState.streamingAgentText,
                            agentError = uiState.agentError,
                            onSelectMode = viewModel::selectAgentMode,
                            onInputChange = viewModel::updateAgentInput,
                            onSendMessage = { viewModel.sendAgentMessage(overridePrompt = it) },
                            onDismissError = viewModel::dismissAgentError,
                            onClearChat = viewModel::clearChat,
                            modifier = contentModifier
                        )

                        AppTab.REPORTS -> ReportsScreen(
                            language = language,
                            reports = reports,
                            detailReport = detailReport,
                            detailIssues = detailIssues,
                            onOpenDetail = viewModel::openReportDetail,
                            onCloseDetail = viewModel::closeReportDetail,
                            onLoadInAudit = viewModel::setActiveReport,
                            onDeleteReport = viewModel::deleteReport,
                            onToggleIssueResolved = viewModel::toggleIssueResolved,
                            onAskAgentFix = viewModel::askAgentAboutIssue,
                            modifier = contentModifier
                        )
                    }
                }
            }
        }
    }
}
