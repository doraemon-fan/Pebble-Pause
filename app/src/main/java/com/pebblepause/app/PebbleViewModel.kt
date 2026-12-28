package com.pebblepause.app

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.pebblepause.app.core.data.GeneralSettings
import com.pebblepause.app.core.domain.AppGroup
import com.pebblepause.app.core.domain.BedtimeRule
import com.pebblepause.app.core.domain.CheckInOutcome
import com.pebblepause.app.core.domain.FeelingOutcome
import com.pebblepause.app.core.domain.FocusWindow
import com.pebblepause.app.core.domain.InsightsGenerator
import com.pebblepause.app.core.domain.MonitoredAppConfig
import com.pebblepause.app.core.domain.SessionAggregator
import com.pebblepause.app.core.domain.SessionIntention
import com.pebblepause.app.core.domain.SessionJournalEntry
import com.pebblepause.app.core.permissions.PermissionHelper
import com.pebblepause.app.services.intervention_engine.AdaptiveInterventionEngine
import com.pebblepause.app.services.intervention_engine.InterventionDecision
import com.pebblepause.app.services.notifications.NotificationHelper
import com.pebblepause.app.services.usage_tracking.LaunchableAppInfo
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId

enum class SessionStage {
    IDLE,
    INTENT_AND_PRESET,
    PAUSING,
    ACTIVE,
    CHECK_IN
}

data class ActiveSessionState(
    val stage: SessionStage = SessionStage.IDLE,
    val app: MonitoredAppConfig? = null,
    val intention: SessionIntention = SessionIntention.TAKE_A_BREAK,
    val customIntentionText: String = "",
    val plannedMinutes: Int = 10,
    val pauseRemainingSeconds: Int = 0,
    val decision: InterventionDecision? = null,
    val startedAtMillis: Long = 0L,
    val elapsedSeconds: Long = 0L,
    val extensionsUsed: Int = 0,
    val prolongedNotified: Boolean = false
)

data class MainUiState(
    val hasUsagePermission: Boolean = false,
    val hasNotificationPermission: Boolean = false,
    val settings: GeneralSettings = GeneralSettings(),
    val monitoredApps: List<MonitoredAppConfig> = emptyList(),
    val appGroups: List<AppGroup> = emptyList(),
    val focusWindows: List<FocusWindow> = emptyList(),
    val bedtimeRule: BedtimeRule = BedtimeRule(),
    val journalEntries: List<SessionJournalEntry> = emptyList(),
    val todayUsageMillisByPackage: Map<String, Long> = emptyMap(),
    val weeklyTotalMillis: Long = 0L,
    val insights: List<String> = emptyList(),
    val installedApps: List<LaunchableAppInfo> = emptyList(),
    val activeSession: ActiveSessionState = ActiveSessionState(),
    val exportedJsonPreview: String? = null
)

class PebbleViewModel(application: Application) : AndroidViewModel(application) {
    private val app = application as PebblePauseApp
    private val repo = app.repository

    private val _permissionState = MutableStateFlow(
        PermissionHelper.hasUsageStatsPermission(app) to PermissionHelper.hasNotificationPermission(app)
    )
    private val _usageByPkg = MutableStateFlow<Map<String, Long>>(emptyMap())
    private val _weeklyTotal = MutableStateFlow(0L)
    private val _installedApps = MutableStateFlow<List<LaunchableAppInfo>>(emptyList())
    private val _activeSession = MutableStateFlow(ActiveSessionState())
    private val _exportedJson = MutableStateFlow<String?>(null)

    private var timerJob: Job? = null

    val uiState: StateFlow<MainUiState> = combine(
        _permissionState,
        repo.preferences.generalSettings,
        repo.monitoredApps,
        repo.appGroups,
        repo.focusWindows,
        repo.preferences.bedtimeRule,
        repo.journalEntries,
        _usageByPkg,
        _weeklyTotal,
        _installedApps,
        _activeSession,
        _exportedJson
    ) { values ->
        @Suppress("UNCHECKED_CAST")
        val perms = values[0] as Pair<Boolean, Boolean>
        val settings = values[1] as GeneralSettings
        val apps = values[2] as List<MonitoredAppConfig>
        val groups = values[3] as List<AppGroup>
        val windows = values[4] as List<FocusWindow>
        val bedtime = values[5] as BedtimeRule
        val journal = values[6] as List<SessionJournalEntry>
        val usageMap = values[7] as Map<String, Long>
        val weekly = values[8] as Long
        val installed = values[9] as List<LaunchableAppInfo>
        val session = values[10] as ActiveSessionState
        val exported = values[11] as String?

        MainUiState(
            hasUsagePermission = perms.first,
            hasNotificationPermission = perms.second,
            settings = settings,
            monitoredApps = apps,
            appGroups = groups,
            focusWindows = windows,
            bedtimeRule = bedtime,
            journalEntries = journal,
            todayUsageMillisByPackage = usageMap,
            weeklyTotalMillis = weekly,
            insights = InsightsGenerator.generate(journal),
            installedApps = installed,
            activeSession = session,
            exportedJsonPreview = exported
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), MainUiState())

    init {
        refreshEnvironment()
    }

    fun refreshEnvironment() {
        _permissionState.value =
            PermissionHelper.hasUsageStatsPermission(app) to PermissionHelper.hasNotificationPermission(app)
        viewModelScope.launch(Dispatchers.IO) {
            _installedApps.value = app.packageDiscovery.getLaunchableApps()
            refreshUsageStats()
        }
    }

    fun refreshUsageStats() {
        viewModelScope.launch(Dispatchers.IO) {
            val pkgs = uiState.value.monitoredApps.filter { it.isEnabled }.map { it.packageName }.toSet()
            if (pkgs.isEmpty()) {
                _usageByPkg.value = emptyMap()
                _weeklyTotal.value = 0L
                return@launch
            }
            val todayMap = app.usageTracker.queryTodayUsageByPackage(pkgs)
            _usageByPkg.value = todayMap

            val intervals = app.usageTracker.queryIntervalsForDays(pkgs, 7)
            val zone = ZoneId.systemDefault()
            val today = LocalDate.now(zone)
            val totalWeek = (0L..6L).sumOf { offset ->
                SessionAggregator.totalDurationMillisForDate(intervals, pkgs, today.minusDays(offset), zone)
            }
            _weeklyTotal.value = totalWeek
        }
    }

    fun completeOnboarding() {
        viewModelScope.launch { repo.preferences.setOnboardingCompleted(true) }
    }

    fun toggleAppMonitoring(info: LaunchableAppInfo, enable: Boolean) {
        viewModelScope.launch {
            if (enable) {
                repo.upsertMonitoredApp(MonitoredAppConfig(packageName = info.packageName, displayName = info.displayName))
            } else {
                repo.removeMonitoredApp(info.packageName)
            }
            refreshUsageStats()
        }
    }

    fun saveAppConfig(config: MonitoredAppConfig) {
        viewModelScope.launch {
            repo.upsertMonitoredApp(config)
            refreshUsageStats()
        }
    }

    fun saveGroup(group: AppGroup) {
        viewModelScope.launch { repo.upsertGroup(group) }
    }

    fun deleteGroup(id: String) {
        viewModelScope.launch { repo.deleteGroup(id) }
    }

    fun saveFocusWindow(window: FocusWindow) {
        viewModelScope.launch { repo.upsertFocusWindow(window) }
    }

    fun deleteFocusWindow(id: String) {
        viewModelScope.launch { repo.deleteFocusWindow(id) }
    }

    fun saveBedtimeRule(rule: BedtimeRule) {
        viewModelScope.launch { repo.preferences.updateBedtimeRule(rule) }
    }

    fun startIntentFlow(config: MonitoredAppConfig) {
        _activeSession.value = ActiveSessionState(
            stage = SessionStage.INTENT_AND_PRESET,
            app = config,
            plannedMinutes = config.sessionPresetsMinutes.firstOrNull() ?: 10
        )
    }

    fun updateSessionSetup(intention: SessionIntention, customText: String, plannedMinutes: Int) {
        _activeSession.update {
            it.copy(intention = intention, customIntentionText = customText, plannedMinutes = plannedMinutes)
        }
    }

    fun beginLaunchSequence() {
        val current = _activeSession.value
        val config = current.app ?: return
        val nowMillis = System.currentTimeMillis()
        val windowStart = nowMillis - config.rapidReopenWindowMinutes * 60_000L

        viewModelScope.launch(Dispatchers.IO) {
            val rawEvents = app.usageTracker.queryRawEvents(setOf(config.packageName), windowStart, nowMillis)
            val reopenCount = SessionAggregator.countRapidReopens(
                rawEvents, setOf(config.packageName), nowMillis, config.rapidReopenWindowMinutes
            )
            val usedMinutes = ((_usageByPkg.value[config.packageName] ?: 0L) / 60_000L).toInt()
            val decision = AdaptiveInterventionEngine.evaluateLaunch(
                config = config,
                now = LocalDateTime.now(),
                recentReopenCount = reopenCount,
                todayUsedMinutes = usedMinutes,
                focusWindows = uiState.value.focusWindows,
                bedtimeRule = uiState.value.bedtimeRule
            )

            if (decision.shouldPause && decision.pauseSeconds > 0) {
                _activeSession.update {
                    it.copy(stage = SessionStage.PAUSING, pauseRemainingSeconds = decision.pauseSeconds, decision = decision)
                }
                startPauseCountdown()
            } else {
                _activeSession.update { it.copy(decision = decision) }
                launchTargetAndStartTimer()
            }
        }
    }

    private fun startPauseCountdown() {
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            while (_activeSession.value.stage == SessionStage.PAUSING && _activeSession.value.pauseRemainingSeconds > 0) {
                delay(1000L)
                _activeSession.update {
                    it.copy(pauseRemainingSeconds = (it.pauseRemainingSeconds - 1).coerceAtLeast(0))
                }
            }
        }
    }

    fun launchTargetAndStartTimer() {
        val config = _activeSession.value.app ?: return
        app.packageDiscovery.launchApp(config.packageName)
        val startMillis = System.currentTimeMillis()
        _activeSession.update {
            it.copy(stage = SessionStage.ACTIVE, startedAtMillis = startMillis, elapsedSeconds = 0L)
        }
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            while (_activeSession.value.stage == SessionStage.ACTIVE) {
                delay(1000L)
                val state = _activeSession.value
                val nextElapsed = state.elapsedSeconds + 1L
                val totalPlannedSec = (state.plannedMinutes + state.extensionsUsed * config.extensionStepMinutes) * 60L

                if (config.notificationsEnabled && !state.prolongedNotified && nextElapsed >= config.prolongedThresholdMinutes * 60L) {
                    NotificationHelper.showGentleReminder(
                        app,
                        id = 1001,
                        title = "Gentle check-in (${config.displayName})",
                        message = "You've been here for a while. Still enjoying this session?"
                    )
                    _activeSession.update { it.copy(elapsedSeconds = nextElapsed, prolongedNotified = true) }
                } else {
                    if (config.notificationsEnabled && nextElapsed == totalPlannedSec) {
                        NotificationHelper.showGentleReminder(
                            app,
                            id = 1002,
                            title = "Planned session complete",
                            message = "Your ${state.plannedMinutes}m ${config.displayName} session is up."
                        )
                    }
                    _activeSession.update { it.copy(elapsedSeconds = nextElapsed) }
                }
            }
        }
    }

    fun extendActiveSession() {
        val state = _activeSession.value
        val config = state.app ?: return
        if (state.extensionsUsed < config.maxExtensions) {
            _activeSession.update { it.copy(extensionsUsed = it.extensionsUsed + 1) }
        }
    }

    fun endActiveSessionForCheckIn() {
        timerJob?.cancel()
        _activeSession.update { it.copy(stage = SessionStage.CHECK_IN) }
    }

    fun submitCheckIn(accomplished: CheckInOutcome?, feeling: FeelingOutcome?, note: String?) {
        val state = _activeSession.value
        val config = state.app ?: return
        val endMillis = System.currentTimeMillis()
        val entry = SessionJournalEntry(
            packageName = config.packageName,
            appDisplayName = config.displayName,
            startedAtMillis = state.startedAtMillis.takeIf { it > 0L } ?: endMillis,
            endedAtMillis = endMillis,
            plannedDurationMinutes = state.plannedMinutes + state.extensionsUsed * config.extensionStepMinutes,
            actualDurationSeconds = state.elapsedSeconds,
            intention = state.intention,
            customIntentionText = state.customIntentionText.takeIf { it.isNotBlank() },
            extensionsUsed = state.extensionsUsed,
            accomplishedOutcome = accomplished,
            feelingOutcome = feeling,
            note = note?.takeIf { it.isNotBlank() }
        )
        viewModelScope.launch {
            repo.recordSession(entry)
            _activeSession.value = ActiveSessionState()
            refreshUsageStats()
        }
    }

    fun cancelSessionFlow() {
        timerJob?.cancel()
        _activeSession.value = ActiveSessionState()
    }

    fun exportData() {
        viewModelScope.launch {
            _exportedJson.value = repo.exportJournalAsJson()
        }
    }

    fun clearExportPreview() {
        _exportedJson.value = null
    }

    fun deleteAllData() {
        viewModelScope.launch { repo.deleteAllLocalData() }
    }
}
