package com.pebblepause.app.core.domain

/**
 * Generates non-judgmental personal insights from locally stored journal entries.
 * Never generates insights from insufficient sample sizes.
 */
object InsightsGenerator {

    fun generate(entries: List<SessionJournalEntry>): List<String> {
        if (entries.size < 3) {
            return listOf("Log a few more intentional sessions to unlock personal pattern insights.")
        }

        val insights = mutableListOf<String>()

        val breakSessions = entries.filter { it.intention == SessionIntention.TAKE_A_BREAK }
        val avoidSessions = entries.filter { it.intention == SessionIntention.AVOIDING_WORK }
        if (breakSessions.size >= 2 && avoidSessions.size >= 2) {
            val avgBreak = breakSessions.map { it.actualDurationSeconds }.average()
            val avgAvoid = avoidSessions.map { it.actualDurationSeconds }.average()
            if (avgBreak < avgAvoid) {
                insights.add("Your sessions marked as taking a break are generally shorter than sessions marked as avoiding work.")
            }
        }

        val exceededCount = entries.count { it.actualDurationSeconds > it.plannedDurationMinutes * 60L }
        if (exceededCount >= 2) {
            insights.add("$exceededCount of your recent ${entries.size} sessions lasted longer than your planned duration.")
        }

        val drainedByApp = entries
            .filter { it.feelingOutcome == FeelingOutcome.DRAINED }
            .groupingBy { it.appDisplayName }
            .eachCount()
            .maxByOrNull { it.value }
        if (drainedByApp != null && drainedByApp.value >= 2) {
            insights.add("You reported feeling drained after ${drainedByApp.value} recent ${drainedByApp.key} sessions.")
        }

        val topIntention = entries
            .groupingBy { it.intention }
            .eachCount()
            .maxByOrNull { it.value }
        if (topIntention != null) {
            insights.add("Your most frequent opening intention is \"${topIntention.key.label}\".")
        }

        return insights.ifEmpty {
            listOf("Your recent sessions look balanced and aligned with your intentions.")
        }
    }
}
