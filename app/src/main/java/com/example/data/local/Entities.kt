package com.example.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "audit_reports")
data class AuditReportEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val projectName: String,
    val fileName: String,
    val sourceCode: String,
    val healthScore: Int,
    val healthCount: Int,
    val depsCount: Int,
    val buildCount: Int,
    val securityCount: Int,
    val linesScanned: Int,
    val createdAt: Long,
    val isSampleWorkspace: Boolean
)

@Entity(
    tableName = "audit_issues",
    foreignKeys = [
        ForeignKey(
            entity = AuditReportEntity::class,
            parentColumns = ["id"],
            childColumns = ["reportId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("reportId")]
)
data class AuditIssueEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val reportId: Long,
    val ruleId: String,
    val category: String,
    val severity: String,
    val titleEn: String,
    val titleHi: String,
    val descriptionEn: String,
    val descriptionHi: String,
    val lineNumber: Int,
    val snippet: String,
    val beforeFix: String,
    val afterFix: String,
    val isResolved: Boolean
)

@Entity(tableName = "agent_messages")
data class AgentMessageEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val role: String,
    val mode: String,
    val text: String,
    val codeBlock: String?,
    val codeLanguage: String,
    val isPlaceholder: Boolean,
    val timestamp: Long
)
