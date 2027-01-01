package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.RitikRepository
import com.example.data.ai.AiRepository
import com.example.data.analyzer.SampleWorkspaces
import com.example.data.local.PreferencesRepository
import com.example.data.model.AgentMessage
import com.example.data.model.AgentMode
import com.example.data.model.AppLanguage
import com.example.data.model.AppTab
import com.example.data.model.AuditIssue
import com.example.data.model.AuditReport
import com.example.data.model.DiagnosticCategory
import com.example.data.model.SampleWorkspace
import android.util.Log
import com.example.data.model.ThemeMode
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class RitikUiState(
    val currentTab: AppTab = AppTab.HOME,
    val selectedCategoryFilter: DiagnosticCategory? = null,
    val activeReportId: Long? = null,
    val detailReportId: Long? = null,
    val editorProjectName: String = SampleWorkspaces.all.first().name,
    val editorFileName: String = SampleWorkspaces.all.first().fileName,
    val editorCode: String = SampleWorkspaces.all.first().code,
    val editorIsSample: Boolean = true,
    val isScanning: Boolean = false,
    val agentMode: AgentMode = AgentMode.FIX,
    val agentInput: String = "",
    val isAgentThinking: Boolean = false,
    val streamingAgentText: String? = null,
    val agentError: String? = null,
    val showSettingsDialog: Boolean = false,
    val statusBannerMessage: String? = null
)

@OptIn(ExperimentalCoroutinesApi::class)
class RitikViewModel(
    private val repository: RitikRepository,
    private val aiRepository: AiRepository,
    private val preferences: PreferencesRepository
) : ViewModel() {

    val isLiveAiConnected: Boolean get() = aiRepository.isLiveAiConnected

    private val _uiState = MutableStateFlow(RitikUiState())
    val uiState: StateFlow<RitikUiState> = _uiState.asStateFlow()

    val language: StateFlow<AppLanguage> = preferences.languageFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), AppLanguage.HINGLISH)

    val themeMode: StateFlow<ThemeMode> = preferences.themeModeFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ThemeMode.DARK)

    val reports: StateFlow<List<AuditReport>> = repository.reportsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val messages: StateFlow<List<AgentMessage>> = repository.messagesFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    private val selectedAuditReportId = MutableStateFlow<Long?>(null)
    val activeIssues: StateFlow<List<AuditIssue>> = selectedAuditReportId
        .flatMapLatest { id ->
            if (id != null) repository.observeIssues(id) else flowOf(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    private val detailReportIdFlow = MutableStateFlow<Long?>(null)
    val detailIssues: StateFlow<List<AuditIssue>> = detailReportIdFlow
        .flatMapLatest { id ->
            if (id != null) repository.observeIssues(id) else flowOf(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    init {
        viewModelScope.launch {
            reports.collect { list ->
                val current = _uiState.value.activeReportId
                if (current == null && list.isNotEmpty()) {
                    val newest = list.first().id
                    _uiState.update { it.copy(activeReportId = newest) }
                    selectedAuditReportId.value = newest
                } else if (current != null && list.none { it.id == current }) {
                    val fallback = list.firstOrNull()?.id
                    _uiState.update { it.copy(activeReportId = fallback) }
                    selectedAuditReportId.value = fallback
                }
            }
        }
    }

    fun selectTab(tab: AppTab) {
        _uiState.update { it.copy(currentTab = tab) }
    }

    fun openCategoryAudit(category: DiagnosticCategory?) {
        _uiState.update {
            it.copy(
                currentTab = AppTab.AUDIT,
                selectedCategoryFilter = category
            )
        }
    }

    fun selectCategoryFilter(category: DiagnosticCategory?) {
        _uiState.update { it.copy(selectedCategoryFilter = category) }
    }

    fun updateEditorProjectName(name: String) {
        _uiState.update { it.copy(editorProjectName = name, editorIsSample = false) }
    }

    fun updateEditorFileName(fileName: String) {
        _uiState.update { it.copy(editorFileName = fileName, editorIsSample = false) }
    }

    fun updateEditorCode(code: String) {
        _uiState.update { it.copy(editorCode = code, editorIsSample = false) }
    }

    fun loadSampleWorkspace(workspace: SampleWorkspace) {
        _uiState.update {
            it.copy(
                editorProjectName = workspace.name,
                editorFileName = workspace.fileName,
                editorCode = workspace.code,
                editorIsSample = true,
                statusBannerMessage = if (language.value == AppLanguage.HINGLISH) {
                    "Sample workspace loaded: ${workspace.fileName}"
                } else {
                    "Loaded sample workspace: ${workspace.fileName}"
                }
            )
        }
    }

    fun loadImportedFile(fileName: String, content: String) {
        _uiState.update {
            it.copy(
                editorProjectName = fileName.substringBeforeLast(".").ifBlank { "Imported Project" },
                editorFileName = fileName,
                editorCode = content.take(40_000),
                editorIsSample = false,
                currentTab = AppTab.AUDIT,
                statusBannerMessage = if (language.value == AppLanguage.HINGLISH) {
                    "File imported: $fileName — Scan करने के लिए तैयार"
                } else {
                    "Imported $fileName — ready to scan"
                }
            )
        }
    }

    fun runAuditScan(navigateToAudit: Boolean = true) {
        val snapshot = _uiState.value
        if (snapshot.editorCode.isBlank()) {
            _uiState.update {
                it.copy(
                    statusBannerMessage = if (language.value == AppLanguage.HINGLISH) {
                        "कृपया पहले code paste करें या file import करें।"
                    } else {
                        "Paste code or import a file before scanning."
                    }
                )
            }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isScanning = true) }
            val newId = repository.runAndSaveAudit(
                projectName = snapshot.editorProjectName,
                fileName = snapshot.editorFileName,
                sourceCode = snapshot.editorCode,
                isSampleWorkspace = snapshot.editorIsSample
            )
            selectedAuditReportId.value = newId
            _uiState.update {
                it.copy(
                    activeReportId = newId,
                    isScanning = false,
                    currentTab = if (navigateToAudit) AppTab.AUDIT else it.currentTab,
                    statusBannerMessage = if (language.value == AppLanguage.HINGLISH) {
                        "Static scan पूरा हुआ — रिपोर्ट सेव हो गई"
                    } else {
                        "Static scan complete — report saved locally"
                    }
                )
            }
        }
    }

    fun toggleIssueResolved(issue: AuditIssue) {
        viewModelScope.launch {
            repository.toggleIssueResolved(issue.reportId, issue.id, !issue.isResolved)
        }
    }

    fun openReportDetail(reportId: Long) {
        detailReportIdFlow.value = reportId
        _uiState.update { it.copy(detailReportId = reportId) }
    }

    fun closeReportDetail() {
        _uiState.update { it.copy(detailReportId = null) }
    }

    fun setActiveReport(reportId: Long) {
        selectedAuditReportId.value = reportId
        _uiState.update {
            it.copy(
                activeReportId = reportId,
                detailReportId = null,
                currentTab = AppTab.AUDIT
            )
        }
    }

    fun deleteReport(reportId: Long) {
        viewModelScope.launch {
            repository.deleteReport(reportId)
            if (_uiState.value.detailReportId == reportId) {
                _uiState.update { it.copy(detailReportId = null) }
            }
        }
    }

    fun clearAllReports() {
        viewModelScope.launch {
            repository.clearAllReports()
            selectedAuditReportId.value = null
            _uiState.update { it.copy(activeReportId = null, detailReportId = null) }
        }
    }

    fun selectAgentMode(mode: AgentMode) {
        _uiState.update { it.copy(agentMode = mode) }
    }

    fun updateAgentInput(text: String) {
        _uiState.update { it.copy(agentInput = text) }
    }

    fun askAgentAboutIssue(issue: AuditIssue) {
        val isHi = language.value == AppLanguage.HINGLISH
        val prompt = if (isHi) {
            "Line ${issue.lineNumber} (${issue.ruleId}) का fix समझाएं और patch दें: ${issue.titleHi}\n${issue.snippet}"
        } else {
            "Explain and patch ${issue.ruleId} on line ${issue.lineNumber}: ${issue.titleEn}\n${issue.snippet}"
        }
        _uiState.update {
            it.copy(
                currentTab = AppTab.AGENT,
                agentMode = AgentMode.FIX,
                agentInput = prompt
            )
        }
        sendAgentMessage(prompt, AgentMode.FIX)
    }

    fun dismissAgentError() {
        _uiState.update { it.copy(agentError = null) }
    }

    fun sendAgentMessage(
        overridePrompt: String? = null,
        overrideMode: AgentMode? = null
    ) {
        val state = _uiState.value
        val prompt = (overridePrompt ?: state.agentInput).trim()
        if (prompt.isEmpty() || state.isAgentThinking) return
        val mode = overrideMode ?: state.agentMode

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    agentInput = "",
                    isAgentThinking = true,
                    streamingAgentText = null,
                    agentError = null
                )
            }
            val historySnapshot = messages.value.map { msg ->
                val role = if (msg.role == "user") "user" else "model"
                role to msg.text
            }
            repository.saveMessage(
                AgentMessage(
                    role = "user",
                    mode = mode,
                    text = prompt,
                    isPlaceholder = false
                )
            )
            try {
                val reply = aiRepository.sendAgentPrompt(
                    prompt = prompt,
                    mode = mode,
                    language = language.value,
                    contextCode = state.editorCode.ifBlank { null },
                    history = historySnapshot,
                    onPartialText = { partial ->
                        _uiState.update { it.copy(streamingAgentText = partial) }
                    }
                )
                repository.saveMessage(
                    AgentMessage(
                        role = "assistant",
                        mode = mode,
                        text = reply.text,
                        codeBlock = reply.codeBlock,
                        codeLanguage = reply.codeLanguage,
                        isPlaceholder = reply.isPlaceholder
                    )
                )
            } catch (e: TimeoutCancellationException) {
                Log.e("RitikViewModel", "Gemini request timed out", e)
                _uiState.update {
                    it.copy(
                        agentError = if (language.value == AppLanguage.HINGLISH) {
                            "Request समय-सीमा समाप्त (timeout)। कृपया दोबारा प्रयास करें।"
                        } else {
                            "Generation timed out. Please try again."
                        }
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("RitikViewModel", "Gemini generation failed", e)
                _uiState.update {
                    it.copy(
                        agentError = e.localizedMessage
                            ?: "Failed to get response from Gemini."
                    )
                }
            } finally {
                _uiState.update {
                    it.copy(
                        isAgentThinking = false,
                        streamingAgentText = null
                    )
                }
            }
        }
    }

    fun clearChat() {
        viewModelScope.launch { repository.clearMessages() }
    }

    fun toggleLanguage() {
        val next = if (language.value == AppLanguage.HINGLISH) {
            AppLanguage.ENGLISH
        } else {
            AppLanguage.HINGLISH
        }
        viewModelScope.launch { preferences.setLanguage(next) }
    }

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch { preferences.setThemeMode(mode) }
    }

    fun setShowSettingsDialog(show: Boolean) {
        _uiState.update { it.copy(showSettingsDialog = show) }
    }

    fun consumeBannerMessage() {
        _uiState.update { it.copy(statusBannerMessage = null) }
    }
}

class RitikViewModelFactory(
    private val repository: RitikRepository,
    private val aiRepository: AiRepository,
    private val preferences: PreferencesRepository
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(RitikViewModel::class.java)) {
            return RitikViewModel(repository, aiRepository, preferences) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
}
