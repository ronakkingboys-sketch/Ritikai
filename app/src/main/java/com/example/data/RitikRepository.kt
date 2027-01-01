package com.example.data

import com.example.data.analyzer.LocalProjectAnalyzer
import com.example.data.local.AgentMessageDao
import com.example.data.local.AgentMessageEntity
import com.example.data.local.AuditDao
import com.example.data.local.AuditIssueEntity
import com.example.data.local.AuditReportEntity
import com.example.data.model.AgentMessage
import com.example.data.model.AgentMode
import com.example.data.model.AuditIssue
import com.example.data.model.AuditReport
import com.example.data.model.DiagnosticCategory
import com.example.data.model.Severity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class RitikRepository(
    private val auditDao: AuditDao,
    private val messageDao: AgentMessageDao
) {
    val reportsFlow: Flow<List<AuditReport>> = auditDao.observeReports().map { list ->
        list.map { it.toDomain() }
    }

    val messagesFlow: Flow<List<AgentMessage>> = messageDao.observeMessages().map { list ->
        list.map { it.toDomain() }
    }

    fun observeIssues(reportId: Long): Flow<List<AuditIssue>> {
        return auditDao.observeIssuesForReport(reportId).map { entities ->
            entities.map { it.toDomain() }
        }
    }

    suspend fun runAndSaveAudit(
        projectName: String,
        fileName: String,
        sourceCode: String,
        isSampleWorkspace: Boolean
    ): Long {
        val result = LocalProjectAnalyzer.analyze(fileName, sourceCode)
        val issues = result.issues

        val reportEntity = AuditReportEntity(
            projectName = projectName.ifBlank { "Untitled Project" },
            fileName = fileName.ifBlank { "Source.kt" },
            sourceCode = sourceCode,
            healthScore = result.healthScore,
            healthCount = issues.count { it.category == DiagnosticCategory.HEALTH },
            depsCount = issues.count { it.category == DiagnosticCategory.DEPENDENCIES },
            buildCount = issues.count { it.category == DiagnosticCategory.BUILD },
            securityCount = issues.count { it.category == DiagnosticCategory.SECURITY },
            linesScanned = result.linesScanned,
            createdAt = System.currentTimeMillis(),
            isSampleWorkspace = isSampleWorkspace
        )

        val issueEntities = issues.map { it.toEntity(reportId = 0L) }
        return auditDao.insertReportWithIssues(reportEntity, issueEntities)
    }

    suspend fun toggleIssueResolved(reportId: Long, issueId: Long, resolved: Boolean) {
        auditDao.setIssueResolved(issueId, resolved)
        val updatedIssues = auditDao.getIssuesForReport(reportId).map { it.toDomain() }
        val newScore = LocalProjectAnalyzer.computeHealthScore(updatedIssues)
        auditDao.updateReportScore(reportId, newScore)
    }

    suspend fun deleteReport(reportId: Long) {
        auditDao.deleteReport(reportId)
    }

    suspend fun clearAllReports() {
        auditDao.clearAllReports()
    }

    suspend fun saveMessage(message: AgentMessage): Long {
        return messageDao.insertMessage(message.toEntity())
    }

    suspend fun clearMessages() {
        messageDao.clearMessages()
    }
}

private fun AuditReportEntity.toDomain() = AuditReport(
    id = id,
    projectName = projectName,
    fileName = fileName,
    sourceCode = sourceCode,
    healthScore = healthScore,
    healthCount = healthCount,
    depsCount = depsCount,
    buildCount = buildCount,
    securityCount = securityCount,
    linesScanned = linesScanned,
    createdAt = createdAt,
    isSampleWorkspace = isSampleWorkspace
)

private fun AuditIssueEntity.toDomain() = AuditIssue(
    id = id,
    reportId = reportId,
    ruleId = ruleId,
    category = runCatching { DiagnosticCategory.valueOf(category) }.getOrDefault(DiagnosticCategory.HEALTH),
    severity = runCatching { Severity.valueOf(severity) }.getOrDefault(Severity.INFO),
    titleEn = titleEn,
    titleHi = titleHi,
    descriptionEn = descriptionEn,
    descriptionHi = descriptionHi,
    lineNumber = lineNumber,
    snippet = snippet,
    beforeFix = beforeFix,
    afterFix = afterFix,
    isResolved = isResolved
)

private fun AuditIssue.toEntity(reportId: Long) = AuditIssueEntity(
    id = id,
    reportId = reportId,
    ruleId = ruleId,
    category = category.name,
    severity = severity.name,
    titleEn = titleEn,
    titleHi = titleHi,
    descriptionEn = descriptionEn,
    descriptionHi = descriptionHi,
    lineNumber = lineNumber,
    snippet = snippet,
    beforeFix = beforeFix,
    afterFix = afterFix,
    isResolved = isResolved
)

private fun AgentMessageEntity.toDomain() = AgentMessage(
    id = id,
    role = role,
    mode = runCatching { AgentMode.valueOf(mode) }.getOrDefault(AgentMode.FIX),
    text = text,
    codeBlock = codeBlock,
    codeLanguage = codeLanguage,
    isPlaceholder = isPlaceholder,
    timestamp = timestamp
)

private fun AgentMessage.toEntity() = AgentMessageEntity(
    id = id,
    role = role,
    mode = mode.name,
    text = text,
    codeBlock = codeBlock,
    codeLanguage = codeLanguage,
    isPlaceholder = isPlaceholder,
    timestamp = timestamp
)
