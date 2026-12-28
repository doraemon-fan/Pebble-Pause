package com.pebblepause.app.core.data

import com.pebblepause.app.core.database.AppGroupEntity
import com.pebblepause.app.core.database.FocusWindowEntity
import com.pebblepause.app.core.database.MonitoredAppEntity
import com.pebblepause.app.core.database.PebbleDatabase
import com.pebblepause.app.core.database.SessionJournalEntity
import com.pebblepause.app.core.domain.AppGroup
import com.pebblepause.app.core.domain.CheckInOutcome
import com.pebblepause.app.core.domain.FeelingOutcome
import com.pebblepause.app.core.domain.FocusWindow
import com.pebblepause.app.core.domain.FrictionMode
import com.pebblepause.app.core.domain.MonitoredAppConfig
import com.pebblepause.app.core.domain.SessionIntention
import com.pebblepause.app.core.domain.SessionJournalEntry
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

class PebbleRepository(
    private val db: PebbleDatabase,
    val preferences: PreferencesStore
) {
    val monitoredApps: Flow<List<MonitoredAppConfig>> = db.monitoredAppDao().observeAll().map { list ->
        list.map { it.toDomain() }
    }

    val appGroups: Flow<List<AppGroup>> = db.appGroupDao().observeAll().map { list ->
        list.map { it.toDomain() }
    }

    val focusWindows: Flow<List<FocusWindow>> = db.focusWindowDao().observeAll().map { list ->
        list.map { it.toDomain() }
    }

    val journalEntries: Flow<List<SessionJournalEntry>> = db.sessionJournalDao().observeAll().map { list ->
        list.map { it.toDomain() }
    }

    suspend fun upsertMonitoredApp(config: MonitoredAppConfig) {
        db.monitoredAppDao().upsert(config.toEntity())
    }

    suspend fun removeMonitoredApp(packageName: String) {
        db.monitoredAppDao().deleteByPackage(packageName)
    }

    suspend fun upsertGroup(group: AppGroup) {
        db.appGroupDao().upsert(group.toEntity())
    }

    suspend fun deleteGroup(id: String) {
        db.appGroupDao().deleteById(id)
    }

    suspend fun upsertFocusWindow(window: FocusWindow) {
        db.focusWindowDao().upsert(window.toEntity())
    }

    suspend fun deleteFocusWindow(id: String) {
        db.focusWindowDao().deleteById(id)
    }

    suspend fun recordSession(entry: SessionJournalEntry): Long {
        return db.sessionJournalDao().insert(entry.toEntity())
    }

    suspend fun exportJournalAsJson(): String {
        val entries = journalEntries.first()
        val sb = StringBuilder("[\n")
        entries.forEachIndexed { idx, e ->
            sb.append("  {")
            sb.append("\"id\":${e.id},")
            sb.append("\"packageName\":\"${e.packageName}\",")
            sb.append("\"appDisplayName\":\"${e.appDisplayName.replace("\"", "\\\"")}\",")
            sb.append("\"startedAtMillis\":${e.startedAtMillis},")
            sb.append("\"plannedDurationMinutes\":${e.plannedDurationMinutes},")
            sb.append("\"actualDurationSeconds\":${e.actualDurationSeconds},")
            sb.append("\"intention\":\"${e.intention.name}\",")
            sb.append("\"extensionsUsed\":${e.extensionsUsed},")
            sb.append("\"accomplishedOutcome\":\"${e.accomplishedOutcome?.name ?: ""}\",")
            sb.append("\"feelingOutcome\":\"${e.feelingOutcome?.name ?: ""}\"")
            sb.append("}")
            if (idx < entries.lastIndex) sb.append(",")
            sb.append("\n")
        }
        sb.append("]")
        return sb.toString()
    }

    suspend fun deleteAllLocalData() {
        db.sessionJournalDao().clearAll()
    }
}

private fun MonitoredAppEntity.toDomain() = MonitoredAppConfig(
    packageName = packageName,
    displayName = displayName,
    isEnabled = isEnabled,
    dailyBudgetMinutes = dailyBudgetMinutes,
    sessionPresetsMinutes = sessionPresetsCsv.split(",").mapNotNull { it.trim().toIntOrNull() }.ifEmpty { listOf(5, 10, 15, 20) },
    prolongedThresholdMinutes = prolongedThresholdMinutes,
    maxExtensions = maxExtensions,
    extensionStepMinutes = extensionStepMinutes,
    rapidReopenCount = rapidReopenCount,
    rapidReopenWindowMinutes = rapidReopenWindowMinutes,
    frictionMode = FrictionMode.entries.firstOrNull { it.name == frictionMode } ?: FrictionMode.TIME_WINDOWS,
    pauseDurationSeconds = pauseDurationSeconds,
    applyFocusWindow = applyFocusWindow,
    applyBedtimeGuard = applyBedtimeGuard,
    notificationsEnabled = notificationsEnabled
)

private fun MonitoredAppConfig.toEntity() = MonitoredAppEntity(
    packageName = packageName,
    displayName = displayName,
    isEnabled = isEnabled,
    dailyBudgetMinutes = dailyBudgetMinutes,
    sessionPresetsCsv = sessionPresetsMinutes.joinToString(","),
    prolongedThresholdMinutes = prolongedThresholdMinutes,
    maxExtensions = maxExtensions,
    extensionStepMinutes = extensionStepMinutes,
    rapidReopenCount = rapidReopenCount,
    rapidReopenWindowMinutes = rapidReopenWindowMinutes,
    frictionMode = frictionMode.name,
    pauseDurationSeconds = pauseDurationSeconds,
    applyFocusWindow = applyFocusWindow,
    applyBedtimeGuard = applyBedtimeGuard,
    notificationsEnabled = notificationsEnabled
)

private fun AppGroupEntity.toDomain() = AppGroup(
    id = id,
    name = name,
    packageNames = packagesCsv.split(",").map { it.trim() }.filter { it.isNotEmpty() }.toSet(),
    combinedDailyBudgetMinutes = combinedDailyBudgetMinutes
)

private fun AppGroup.toEntity() = AppGroupEntity(
    id = id,
    name = name,
    packagesCsv = packageNames.joinToString(","),
    combinedDailyBudgetMinutes = combinedDailyBudgetMinutes
)

private fun FocusWindowEntity.toDomain() = FocusWindow(
    id = id,
    name = name,
    startHour = startHour,
    startMinute = startMinute,
    endHour = endHour,
    endMinute = endMinute,
    daysOfWeek = daysCsv.split(",").mapNotNull { it.trim().toIntOrNull() }.toSet(),
    enabled = enabled,
    pauseSeconds = pauseSeconds
)

private fun FocusWindow.toEntity() = FocusWindowEntity(
    id = id,
    name = name,
    startHour = startHour,
    startMinute = startMinute,
    endHour = endHour,
    endMinute = endMinute,
    daysCsv = daysOfWeek.joinToString(","),
    enabled = enabled,
    pauseSeconds = pauseSeconds
)

private fun SessionJournalEntity.toDomain() = SessionJournalEntry(
    id = id,
    packageName = packageName,
    appDisplayName = appDisplayName,
    startedAtMillis = startedAtMillis,
    endedAtMillis = endedAtMillis,
    plannedDurationMinutes = plannedDurationMinutes,
    actualDurationSeconds = actualDurationSeconds,
    intention = SessionIntention.entries.firstOrNull { it.name == intention } ?: SessionIntention.JUST_BROWSING,
    customIntentionText = customIntentionText,
    extensionsUsed = extensionsUsed,
    accomplishedOutcome = accomplishedOutcome?.let { name -> CheckInOutcome.entries.firstOrNull { it.name == name } },
    feelingOutcome = feelingOutcome?.let { name -> FeelingOutcome.entries.firstOrNull { it.name == name } },
    note = note
)

private fun SessionJournalEntry.toEntity() = SessionJournalEntity(
    id = id,
    packageName = packageName,
    appDisplayName = appDisplayName,
    startedAtMillis = startedAtMillis,
    endedAtMillis = endedAtMillis,
    plannedDurationMinutes = plannedDurationMinutes,
    actualDurationSeconds = actualDurationSeconds,
    intention = intention.name,
    customIntentionText = customIntentionText,
    extensionsUsed = extensionsUsed,
    accomplishedOutcome = accomplishedOutcome?.name,
    feelingOutcome = feelingOutcome?.name,
    note = note
)
