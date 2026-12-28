package com.pebblepause.app.core.database

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "monitored_apps")
data class MonitoredAppEntity(
    @PrimaryKey val packageName: String,
    val displayName: String,
    val isEnabled: Boolean,
    val dailyBudgetMinutes: Int,
    val sessionPresetsCsv: String,
    val prolongedThresholdMinutes: Int,
    val maxExtensions: Int,
    val extensionStepMinutes: Int,
    val rapidReopenCount: Int,
    val rapidReopenWindowMinutes: Int,
    val frictionMode: String,
    val pauseDurationSeconds: Int,
    val applyFocusWindow: Boolean,
    val applyBedtimeGuard: Boolean,
    val notificationsEnabled: Boolean
)

@Entity(tableName = "app_groups")
data class AppGroupEntity(
    @PrimaryKey val id: String,
    val name: String,
    val packagesCsv: String,
    val combinedDailyBudgetMinutes: Int
)

@Entity(tableName = "focus_windows")
data class FocusWindowEntity(
    @PrimaryKey val id: String,
    val name: String,
    val startHour: Int,
    val startMinute: Int,
    val endHour: Int,
    val endMinute: Int,
    val daysCsv: String,
    val enabled: Boolean,
    val pauseSeconds: Int
)

@Entity(tableName = "session_journal")
data class SessionJournalEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val packageName: String,
    val appDisplayName: String,
    val startedAtMillis: Long,
    val endedAtMillis: Long,
    val plannedDurationMinutes: Int,
    val actualDurationSeconds: Long,
    val intention: String,
    val customIntentionText: String?,
    val extensionsUsed: Int,
    val accomplishedOutcome: String?,
    val feelingOutcome: String?,
    val note: String?
)
