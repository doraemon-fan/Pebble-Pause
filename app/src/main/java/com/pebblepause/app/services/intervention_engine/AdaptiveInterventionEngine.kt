package com.pebblepause.app.services.intervention_engine

import com.pebblepause.app.core.domain.BedtimeRule
import com.pebblepause.app.core.domain.FocusWindow
import com.pebblepause.app.core.domain.FrictionMode
import com.pebblepause.app.core.domain.MonitoredAppConfig
import java.time.LocalDateTime

data class InterventionDecision(
    val shouldPause: Boolean,
    val pauseSeconds: Int,
    val reasonTitle: String,
    val reasonExplanation: String,
    val budgetWarning: String? = null
)

/**
 * Deterministic, explainable, 100% local adaptive intervention evaluator.
 */
object AdaptiveInterventionEngine {

    fun evaluateLaunch(
        config: MonitoredAppConfig,
        now: LocalDateTime,
        recentReopenCount: Int,
        todayUsedMinutes: Int,
        focusWindows: List<FocusWindow>,
        bedtimeRule: BedtimeRule
    ): InterventionDecision {
        val dayOfWeek = now.dayOfWeek.value
        val activeFocus = if (config.applyFocusWindow) {
            focusWindows.firstOrNull { it.enabled && dayOfWeek in it.daysOfWeek && isTimeInWindow(now, it.startHour, it.startMinute, it.endHour, it.endMinute) }
        } else null

        val activeBedtime = if (config.applyBedtimeGuard && bedtimeRule.enabled && dayOfWeek in bedtimeRule.daysOfWeek) {
            isTimeInWindow(now, bedtimeRule.startHour, bedtimeRule.startMinute, bedtimeRule.endHour, bedtimeRule.endMinute)
        } else false

        val isRapidReopen = recentReopenCount >= config.rapidReopenCount
        val budgetRemaining = config.dailyBudgetMinutes - todayUsedMinutes
        val budgetWarning = when {
            budgetRemaining <= 0 -> "You've reached your ${config.dailyBudgetMinutes}m daily budget for ${config.displayName}."
            budgetRemaining <= 5 -> "Only ${budgetRemaining}m left in today's ${config.displayName} budget."
            else -> null
        }

        if (config.frictionMode == FrictionMode.OFF && activeFocus == null && !activeBedtime) {
            return InterventionDecision(
                shouldPause = false,
                pauseSeconds = 0,
                reasonTitle = "Friction is off",
                reasonExplanation = "You configured no pause for ${config.displayName}.",
                budgetWarning = budgetWarning
            )
        }

        if (activeBedtime) {
            return InterventionDecision(
                shouldPause = true,
                pauseSeconds = bedtimeRule.pauseSeconds,
                reasonTitle = "Bedtime guard active",
                reasonExplanation = "It's within your bedtime wind-down window. Take a quiet moment before opening ${config.displayName}.",
                budgetWarning = budgetWarning
            )
        }

        if (activeFocus != null) {
            return InterventionDecision(
                shouldPause = true,
                pauseSeconds = activeFocus.pauseSeconds,
                reasonTitle = "Focus window: ${activeFocus.name}",
                reasonExplanation = "This window is set aside for focus. Take ${activeFocus.pauseSeconds}s to confirm your intention.",
                budgetWarning = budgetWarning
            )
        }

        if (isRapidReopen) {
            val escalatedPause = (config.pauseDurationSeconds * 2).coerceAtMost(45)
            return InterventionDecision(
                shouldPause = true,
                pauseSeconds = escalatedPause,
                reasonTitle = "Rapid reopening noticed",
                reasonExplanation = "You reopened this app $recentReopenCount times in ${config.rapidReopenWindowMinutes} minutes. Take a moment before continuing.",
                budgetWarning = budgetWarning
            )
        }

        if (config.frictionMode == FrictionMode.ALWAYS) {
            return InterventionDecision(
                shouldPause = config.pauseDurationSeconds > 0,
                pauseSeconds = config.pauseDurationSeconds,
                reasonTitle = "Intentional pause",
                reasonExplanation = "A brief ${config.pauseDurationSeconds}s pause helps you decide how long you'd like to spend.",
                budgetWarning = budgetWarning
            )
        }

        return InterventionDecision(
            shouldPause = false,
            pauseSeconds = 0,
            reasonTitle = "Smooth opening",
            reasonExplanation = "No active focus window or rapid-reopen trigger.",
            budgetWarning = budgetWarning
        )
    }

    internal fun isTimeInWindow(
        now: LocalDateTime,
        startHour: Int,
        startMinute: Int,
        endHour: Int,
        endMinute: Int
    ): Boolean {
        val currentMinutes = now.hour * 60 + now.minute
        val startMinutes = startHour * 60 + startMinute
        val endMinutes = endHour * 60 + endMinute
        return if (startMinutes <= endMinutes) {
            currentMinutes in startMinutes until endMinutes
        } else {
            // Crosses midnight (e.g., 22:30 -> 07:00)
            currentMinutes >= startMinutes || currentMinutes < endMinutes
        }
    }
}
