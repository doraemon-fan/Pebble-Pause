package com.pebblepause.app.services.intervention_engine

import com.pebblepause.app.core.domain.BedtimeRule
import com.pebblepause.app.core.domain.FocusWindow
import com.pebblepause.app.core.domain.FrictionMode
import com.pebblepause.app.core.domain.MonitoredAppConfig
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDateTime

class AdaptiveInterventionEngineTest {

    @Test
    fun frictionOffProducesNoPauseWhenNoScheduleActive() {
        val config = MonitoredAppConfig(
            packageName = "com.instagram.android",
            displayName = "Instagram",
            frictionMode = FrictionMode.OFF
        )
        val decision = AdaptiveInterventionEngine.evaluateLaunch(
            config = config,
            now = LocalDateTime.of(2026, 12, 28, 14, 0),
            recentReopenCount = 4,
            todayUsedMinutes = 10,
            focusWindows = emptyList(),
            bedtimeRule = BedtimeRule(enabled = false)
        )
        assertFalse(decision.shouldPause)
        assertEquals(0, decision.pauseSeconds)
    }

    @Test
    fun rapidReopenEscalatesPause() {
        val config = MonitoredAppConfig(
            packageName = "com.instagram.android",
            displayName = "Instagram",
            frictionMode = FrictionMode.BEHAVIORAL,
            pauseDurationSeconds = 15,
            rapidReopenCount = 3
        )
        val decision = AdaptiveInterventionEngine.evaluateLaunch(
            config = config,
            now = LocalDateTime.of(2026, 12, 28, 14, 0),
            recentReopenCount = 3,
            todayUsedMinutes = 10,
            focusWindows = emptyList(),
            bedtimeRule = BedtimeRule(enabled = false)
        )
        assertTrue(decision.shouldPause)
        assertEquals(30, decision.pauseSeconds)
    }

    @Test
    fun focusWindowTriggersConfiguredPause() {
        val config = MonitoredAppConfig(
            packageName = "com.instagram.android",
            displayName = "Instagram",
            frictionMode = FrictionMode.TIME_WINDOWS
        )
        val monday = LocalDateTime.of(2026, 12, 28, 10, 0) // Monday = 1
        val focus = FocusWindow("1", "Study", 9, 0, 12, 0, setOf(1), enabled = true, pauseSeconds = 20)
        val decision = AdaptiveInterventionEngine.evaluateLaunch(
            config = config,
            now = monday,
            recentReopenCount = 0,
            todayUsedMinutes = 5,
            focusWindows = listOf(focus),
            bedtimeRule = BedtimeRule(enabled = false)
        )
        assertTrue(decision.shouldPause)
        assertEquals(20, decision.pauseSeconds)
    }
}
