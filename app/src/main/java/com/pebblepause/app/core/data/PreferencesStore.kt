package com.pebblepause.app.core.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.pebblepause.app.core.domain.BedtimeRule
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "pebble_prefs")

data class GeneralSettings(
    val onboardingCompleted: Boolean = false,
    val darkThemeOverride: Boolean? = null,
    val quietHoursEnabled: Boolean = false,
    val quietStartHour: Int = 22,
    val quietEndHour: Int = 7,
    val retentionDays: Int = 90
)

class PreferencesStore(private val context: Context) {

    private object Keys {
        val ONBOARDING_COMPLETED = booleanPreferencesKey("onboarding_completed")
        val BEDTIME_ENABLED = booleanPreferencesKey("bedtime_enabled")
        val BEDTIME_START_H = intPreferencesKey("bedtime_start_h")
        val BEDTIME_START_M = intPreferencesKey("bedtime_start_m")
        val BEDTIME_END_H = intPreferencesKey("bedtime_end_h")
        val BEDTIME_END_M = intPreferencesKey("bedtime_end_m")
        val BEDTIME_PAUSE_S = intPreferencesKey("bedtime_pause_s")
        val QUIET_HOURS_ENABLED = booleanPreferencesKey("quiet_hours_enabled")
        val RETENTION_DAYS = intPreferencesKey("retention_days")
    }

    val generalSettings: Flow<GeneralSettings> = context.dataStore.data.map { prefs ->
        GeneralSettings(
            onboardingCompleted = prefs[Keys.ONBOARDING_COMPLETED] ?: false,
            quietHoursEnabled = prefs[Keys.QUIET_HOURS_ENABLED] ?: false,
            retentionDays = prefs[Keys.RETENTION_DAYS] ?: 90
        )
    }

    val bedtimeRule: Flow<BedtimeRule> = context.dataStore.data.map { prefs ->
        BedtimeRule(
            enabled = prefs[Keys.BEDTIME_ENABLED] ?: false,
            startHour = prefs[Keys.BEDTIME_START_H] ?: 22,
            startMinute = prefs[Keys.BEDTIME_START_M] ?: 30,
            endHour = prefs[Keys.BEDTIME_END_H] ?: 7,
            endMinute = prefs[Keys.BEDTIME_END_M] ?: 0,
            pauseSeconds = prefs[Keys.BEDTIME_PAUSE_S] ?: 25
        )
    }

    suspend fun setOnboardingCompleted(completed: Boolean) {
        context.dataStore.edit { it[Keys.ONBOARDING_COMPLETED] = completed }
    }

    suspend fun updateBedtimeRule(rule: BedtimeRule) {
        context.dataStore.edit {
            it[Keys.BEDTIME_ENABLED] = rule.enabled
            it[Keys.BEDTIME_START_H] = rule.startHour
            it[Keys.BEDTIME_START_M] = rule.startMinute
            it[Keys.BEDTIME_END_H] = rule.endHour
            it[Keys.BEDTIME_END_M] = rule.endMinute
            it[Keys.BEDTIME_PAUSE_S] = rule.pauseSeconds
        }
    }

    suspend fun setQuietHoursEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.QUIET_HOURS_ENABLED] = enabled }
    }

    suspend fun setRetentionDays(days: Int) {
        context.dataStore.edit { it[Keys.RETENTION_DAYS] = days }
    }
}
