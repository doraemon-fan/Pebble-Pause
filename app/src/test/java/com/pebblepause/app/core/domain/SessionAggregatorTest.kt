package com.pebblepause.app.core.domain

import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate
import java.time.ZoneId

class SessionAggregatorTest {

    private val zone = ZoneId.of("UTC")

    @Test
    fun groupBudgetDoesNotDoubleCountOverlappingIntervals() {
        val day = LocalDate.of(2026, 12, 28)
        val dayStart = day.atStartOfDay(zone).toInstant().toEpochMilli()

        val events = listOf(
            RawUsageEvent("com.instagram.android", dayStart + 60_000L, true),
            RawUsageEvent("com.instagram.android", dayStart + 360_000L, false), // 5 min
            RawUsageEvent("com.google.android.youtube", dayStart + 240_000L, true),
            RawUsageEvent("com.google.android.youtube", dayStart + 540_000L, false) // overlaps 2 min
        )

        val intervals = SessionAggregator.buildIntervals(events, dayStart + 600_000L)
        val groupTotal = SessionAggregator.totalDurationMillisForDate(
            intervals,
            setOf("com.instagram.android", "com.google.android.youtube"),
            day,
            zone
        )

        // Merged interval: [60s..540s] = 480s = 8 minutes (not 5 + 5 = 10 minutes)
        assertEquals(480_000L, groupTotal)
    }

    @Test
    fun rapidReopenCountsEventsWithinWindow() {
        val now = 1_000_000L
        val events = listOf(
            RawUsageEvent("com.instagram.android", now - 20 * 60_000L, true), // outside 15m
            RawUsageEvent("com.instagram.android", now - 10 * 60_000L, true),
            RawUsageEvent("com.instagram.android", now - 5 * 60_000L, true),
            RawUsageEvent("com.instagram.android", now - 1 * 60_000L, true)
        )
        val count = SessionAggregator.countRapidReopens(events, setOf("com.instagram.android"), now, 15)
        assertEquals(3, count)
    }
}
