package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface AuditDao {
    @Query("SELECT * FROM audit_reports ORDER BY createdAt DESC")
    fun observeReports(): Flow<List<AuditReportEntity>>

    @Query("SELECT * FROM audit_issues WHERE reportId = :reportId ORDER BY id ASC")
    fun observeIssuesForReport(reportId: Long): Flow<List<AuditIssueEntity>>

    @Query("SELECT * FROM audit_issues WHERE reportId = :reportId ORDER BY id ASC")
    suspend fun getIssuesForReport(reportId: Long): List<AuditIssueEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReport(report: AuditReportEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertIssues(issues: List<AuditIssueEntity>)

    @Transaction
    suspend fun insertReportWithIssues(
        report: AuditReportEntity,
        issues: List<AuditIssueEntity>
    ): Long {
        val id = insertReport(report)
        insertIssues(issues.map { it.copy(reportId = id) })
        return id
    }

    @Query("UPDATE audit_issues SET isResolved = :resolved WHERE id = :issueId")
    suspend fun setIssueResolved(issueId: Long, resolved: Boolean)

    @Query("UPDATE audit_reports SET healthScore = :newScore WHERE id = :reportId")
    suspend fun updateReportScore(reportId: Long, newScore: Int)

    @Query("DELETE FROM audit_reports WHERE id = :reportId")
    suspend fun deleteReport(reportId: Long)

    @Query("DELETE FROM audit_reports")
    suspend fun clearAllReports()
}

@Dao
interface AgentMessageDao {
    @Query("SELECT * FROM agent_messages ORDER BY timestamp ASC")
    fun observeMessages(): Flow<List<AgentMessageEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessage(message: AgentMessageEntity): Long

    @Query("DELETE FROM agent_messages")
    suspend fun clearMessages()
}
