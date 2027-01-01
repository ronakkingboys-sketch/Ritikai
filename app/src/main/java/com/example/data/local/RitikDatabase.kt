package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        AuditReportEntity::class,
        AuditIssueEntity::class,
        AgentMessageEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class RitikDatabase : RoomDatabase() {
    abstract fun auditDao(): AuditDao
    abstract fun agentMessageDao(): AgentMessageDao

    companion object {
        @Volatile
        private var INSTANCE: RitikDatabase? = null

        fun getInstance(context: Context): RitikDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    RitikDatabase::class.java,
                    "ritik_ai_workspace.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
