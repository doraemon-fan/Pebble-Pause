package com.pebblepause.app.core.domain

import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

data class RawUsageEvent(
    val packageName: String,
    val timestampMillis: Long,
    val isForegroundResume: Boolean
)

data class UsageInterval(
    val packageName: String,
    val startMillis: Long,
    val endMillis: Long
) {
    val durationMillis: Long get() = (endMillis - startMillis).coerceAtLeast(0L)
}

/**
 * Pure Kotlin session & usage aggregator.
 * Reconciles UsageEvents into foreground intervals, handles midnight boundaries,
 * and computes group totals without double-counting.
 */
object SessionAggregator {

    fun buildIntervals(
        events: List<RawUsageEvent>,
        windowEndMillis: Long
    ): List<UsageInterval> {
        val sorted = events.sortedBy { it.timestampMillis }
        val openStartByPkg = mutableMapOf<String, Long>()
        val result = mutableListOf<UsageInterval>()

        for (event in sorted) {
            if (event.isForegroundResume) {
                openStartByPkg.putIfAbsent(event.packageName, event.timestampMillis)
            } else {
                val start = openStartByPkg.remove(event.packageName)
                if (start != null && event.timestampMillis > start) {
                    result.add(UsageInterval(event.packageName, start, event.timestampMillis))
                }
            }
        }

        // Close any still-open foreground session at windowEndMillis
        for ((pkg, start) in openStartByPkg) {
            if (windowEndMillis > start) {
                result.add(UsageInterval(pkg, start, windowEndMillis))
            }
        }
        return result
    }

    fun totalDurationMillisForDate(
        intervals: List<UsageInterval>,
        packageNames: Set<String>,
        date: LocalDate,
        zoneId: ZoneId
    ): Long {
        val dayStart = date.atStartOfDay(zoneId).toInstant().toEpochMilli()
        val dayEnd = date.plusDays(1).atStartOfDay(zoneId).toInstant().toEpochMilli()

        val clamped = intervals
            .asSequence()
            .filter { it.packageName in packageNames }
            .mapNotNull { interval ->
                val s = maxOf(interval.startMillis, dayStart)
                val e = minOf(interval.endMillis, dayEnd)
                if (e > s) s to e else null
            }
            .sortedBy { it.first }
            .toList()

        if (clamped.isEmpty()) return 0L

        // Merge overlapping intervals so group totals never double-count
        var mergedTotal = 0L
        var curStart = clamped[0].first
        var curEnd = clamped[0].second
        for (i in 1 until clamped.size) {
            val (s, e) = clamped[i]
            if (s <= curEnd) {
                curEnd = maxOf(curEnd, e)
            } else {
                mergedTotal += (curEnd - curStart)
                curStart = s
                curEnd = e
            }
        }
        mergedTotal += (curEnd - curStart)
        return mergedTotal
    }

    fun countRapidReopens(
        events: List<RawUsageEvent>,
        packageNames: Set<String>,
        nowMillis: Long,
        windowMinutes: Int
    ): Int {
        val cutoff = nowMillis - windowMinutes * 60_000L
        return events.count {
            it.isForegroundResume &&
                it.packageName in packageNames &&
                it.timestampMillis in cutoff..nowMillis
        }
    }
}
