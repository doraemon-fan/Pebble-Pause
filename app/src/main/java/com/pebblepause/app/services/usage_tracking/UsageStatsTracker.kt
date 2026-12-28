package com.pebblepause.app.services.usage_tracking

import android.app.usage.UsageEvents
import android.app.usage.UsageStatsManager
import android.content.Context
import com.pebblepause.app.core.domain.RawUsageEvent
import com.pebblepause.app.core.domain.SessionAggregator
import com.pebblepause.app.core.domain.UsageInterval
import com.pebblepause.app.core.permissions.PermissionHelper
import java.time.LocalDate
import java.time.ZoneId

/**
 * Reads package-level foreground/background events via Android UsageStatsManager.
 */
class UsageStatsTracker(private val context: Context) {

    fun queryTodayUsageByPackage(
        monitoredPackages: Set<String>,
        zoneId: ZoneId = ZoneId.systemDefault()
    ): Map<String, Long> {
        if (monitoredPackages.isEmpty() || !PermissionHelper.hasUsageStatsPermission(context)) {
            return emptyMap()
        }
        val now = System.currentTimeMillis()
        val today = LocalDate.now(zoneId)
        val startMillis = today.minusDays(1).atStartOfDay(zoneId).toInstant().toEpochMilli()
        val events = queryRawEvents(monitoredPackages, startMillis, now)
        val intervals = SessionAggregator.buildIntervals(events, now)

        return monitoredPackages.associateWith { pkg ->
            SessionAggregator.totalDurationMillisForDate(intervals, setOf(pkg), today, zoneId)
        }
    }

    fun queryRawEvents(
        monitoredPackages: Set<String>,
        startMillis: Long,
        endMillis: Long
    ): List<RawUsageEvent> {
        if (!PermissionHelper.hasUsageStatsPermission(context)) return emptyList()
        val usm = context.getSystemService(Context.USAGE_STATS_SERVICE) as UsageStatsManager
        val usageEvents = usm.queryEvents(startMillis, endMillis)
        val event = UsageEvents.Event()
        val result = mutableListOf<RawUsageEvent>()

        while (usageEvents.hasNextEvent()) {
            usageEvents.getNextEvent(event)
            if (event.packageName in monitoredPackages) {
                when (event.eventType) {
                    UsageEvents.Event.ACTIVITY_RESUMED -> {
                        result.add(RawUsageEvent(event.packageName, event.timeStamp, isForegroundResume = true))
                    }
                    UsageEvents.Event.ACTIVITY_PAUSED -> {
                        result.add(RawUsageEvent(event.packageName, event.timeStamp, isForegroundResume = false))
                    }
                }
            }
        }
        return result
    }

    fun queryIntervalsForDays(
        monitoredPackages: Set<String>,
        days: Int,
        zoneId: ZoneId = ZoneId.systemDefault()
    ): List<UsageInterval> {
        if (monitoredPackages.isEmpty() || !PermissionHelper.hasUsageStatsPermission(context)) {
            return emptyList()
        }
        val now = System.currentTimeMillis()
        val startMillis = LocalDate.now(zoneId).minusDays(days.toLong()).atStartOfDay(zoneId).toInstant().toEpochMilli()
        val events = queryRawEvents(monitoredPackages, startMillis, now)
        return SessionAggregator.buildIntervals(events, now)
    }
}
