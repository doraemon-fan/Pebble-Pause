package com.pebblepause.app.core.domain

enum class SessionIntention(
    val label: String,
    val reflectiveMessage: String
) {
    TAKE_A_BREAK(
        label = "I want to take a break",
        reflectiveMessage = "Enjoy your break. Just make sure it's the break you intended."
    ),
    AVOIDING_WORK(
        label = "I'm avoiding work",
        reflectiveMessage = "Are you taking a genuine break, or looking for a way to postpone something?"
    ),
    JUST_BROWSING(
        label = "Just browsing",
        reflectiveMessage = "Take a moment. Decide how much time you'd like to spend."
    ),
    CUSTOM(
        label = "Custom intention",
        reflectiveMessage = "Notice what you're hoping to get out of this session."
    )
}

enum class CheckInOutcome(val label: String) {
    YES("Yes"),
    PARTIALLY("Partially"),
    NO("No")
}

enum class FeelingOutcome(val label: String) {
    REFRESHED("Refreshed"),
    NEUTRAL("Neutral"),
    DRAINED("Drained")
}

enum class FrictionMode(val label: String) {
    OFF("Off"),
    ALWAYS("Always enabled"),
    TIME_WINDOWS("During time windows"),
    BEHAVIORAL("On behavioral triggers")
}

data class MonitoredAppConfig(
    val packageName: String,
    val displayName: String,
    val isEnabled: Boolean = true,
    val dailyBudgetMinutes: Int = 40,
    val sessionPresetsMinutes: List<Int> = listOf(5, 10, 15, 20),
    val prolongedThresholdMinutes: Int = 20,
    val maxExtensions: Int = 2,
    val extensionStepMinutes: Int = 5,
    val rapidReopenCount: Int = 3,
    val rapidReopenWindowMinutes: Int = 15,
    val frictionMode: FrictionMode = FrictionMode.TIME_WINDOWS,
    val pauseDurationSeconds: Int = 15,
    val applyFocusWindow: Boolean = true,
    val applyBedtimeGuard: Boolean = true,
    val notificationsEnabled: Boolean = true
)

data class AppGroup(
    val id: String,
    val name: String,
    val packageNames: Set<String>,
    val combinedDailyBudgetMinutes: Int
)

data class FocusWindow(
    val id: String,
    val name: String,
    val startHour: Int,
    val startMinute: Int,
    val endHour: Int,
    val endMinute: Int,
    val daysOfWeek: Set<Int>, // java.time.DayOfWeek.value (1..7)
    val enabled: Boolean = true,
    val pauseSeconds: Int = 15
)

data class BedtimeRule(
    val enabled: Boolean = false,
    val startHour: Int = 22,
    val startMinute: Int = 30,
    val endHour: Int = 7,
    val endMinute: Int = 0,
    val daysOfWeek: Set<Int> = setOf(1, 2, 3, 4, 5, 6, 7),
    val pauseSeconds: Int = 25
)

data class SessionJournalEntry(
    val id: Long = 0,
    val packageName: String,
    val appDisplayName: String,
    val startedAtMillis: Long,
    val endedAtMillis: Long,
    val plannedDurationMinutes: Int,
    val actualDurationSeconds: Long,
    val intention: SessionIntention,
    val customIntentionText: String? = null,
    val extensionsUsed: Int = 0,
    val accomplishedOutcome: CheckInOutcome? = null,
    val feelingOutcome: FeelingOutcome? = null,
    val note: String? = null
)
