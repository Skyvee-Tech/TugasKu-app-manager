package com.tugasku.app.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "settings")

class SettingsRepository(private val context: Context) {
    val theme: Flow<String> = context.dataStore.data.map { it[THEME] ?: "system" }
    val navStyle: Flow<String> = context.dataStore.data.map { it[NAV_STYLE] ?: NAV_STYLE_LITE }
    val taskReminders: Flow<Boolean> = context.dataStore.data.map { it[TASK_REMINDERS] ?: true }
    val dailySummary: Flow<Boolean> = context.dataStore.data.map { it[DAILY_SUMMARY] ?: true }
    val classReminders: Flow<Boolean> = context.dataStore.data.map { it[CLASS_REMINDERS] ?: true }
    val classRemindMinutes: Flow<Int> = context.dataStore.data.map { it[CLASS_REMIND_MINUTES] ?: 30 }
    val muteOnAbsent: Flow<Boolean> = context.dataStore.data.map { it[MUTE_ON_ABSENT] ?: true }
    val defaultDayBefore: Flow<Boolean> = context.dataStore.data.map { it[DAY_BEFORE] ?: true }
    val defaultTwoHours: Flow<Boolean> = context.dataStore.data.map { it[TWO_HOURS] ?: true }
    val weekStart: Flow<Int> = context.dataStore.data.map { it[WEEK_START] ?: 1 }
    val profileName: Flow<String> = context.dataStore.data.map { it[PROFILE_NAME] ?: "" }
    val profileNim: Flow<String> = context.dataStore.data.map { it[PROFILE_NIM] ?: "" }
    val profileProdi: Flow<String> = context.dataStore.data.map { it[PROFILE_PRODI] ?: "" }
    val onboardingDone: Flow<Boolean> = context.dataStore.data.map { it[ONBOARDING] ?: false }
    val lastUpdateCheck: Flow<Long> = context.dataStore.data.map { it[LAST_UPDATE_CHECK] ?: 0L }
    val lastSuccessfulCheck: Flow<Long> = context.dataStore.data.map { it[LAST_SUCCESSFUL_CHECK] ?: 0L }

    suspend fun setTheme(value: String) {
        context.dataStore.edit { it[THEME] = value }
    }

    suspend fun setNavStyle(value: String) {
        context.dataStore.edit { it[NAV_STYLE] = value }
    }

    suspend fun setTaskReminders(value: Boolean) {
        context.dataStore.edit { it[TASK_REMINDERS] = value }
    }

    suspend fun setDailySummary(value: Boolean) {
        context.dataStore.edit { it[DAILY_SUMMARY] = value }
    }

    suspend fun setClassReminders(value: Boolean) {
        context.dataStore.edit { it[CLASS_REMINDERS] = value }
    }

    suspend fun setClassRemindMinutes(value: Int) {
        context.dataStore.edit { it[CLASS_REMIND_MINUTES] = value }
    }

    suspend fun setMuteOnAbsent(value: Boolean) {
        context.dataStore.edit { it[MUTE_ON_ABSENT] = value }
    }

    suspend fun setDefaultDayBefore(value: Boolean) {
        context.dataStore.edit { it[DAY_BEFORE] = value }
    }

    suspend fun setDefaultTwoHours(value: Boolean) {
        context.dataStore.edit { it[TWO_HOURS] = value }
    }

    suspend fun setWeekStart(value: Int) {
        context.dataStore.edit { it[WEEK_START] = value }
    }

    suspend fun setProfile(name: String, nim: String, prodi: String) {
        context.dataStore.edit {
            it[PROFILE_NAME] = name
            it[PROFILE_NIM] = nim
            it[PROFILE_PRODI] = prodi
        }
    }

    suspend fun setOnboardingDone() {
        context.dataStore.edit { it[ONBOARDING] = true }
    }

    suspend fun setLastUpdateCheck(value: Long) {
        context.dataStore.edit { it[LAST_UPDATE_CHECK] = value }
    }

    suspend fun setLastSuccessfulCheck(value: Long) {
        context.dataStore.edit { it[LAST_SUCCESSFUL_CHECK] = value }
    }

    private companion object {
        val THEME = stringPreferencesKey("theme")
        val NAV_STYLE = stringPreferencesKey("nav_style")
        val TASK_REMINDERS = booleanPreferencesKey("task_reminders")
        val DAILY_SUMMARY = booleanPreferencesKey("daily_summary")
        val CLASS_REMINDERS = booleanPreferencesKey("class_reminders")
        val CLASS_REMIND_MINUTES = intPreferencesKey("class_remind_minutes")
        val MUTE_ON_ABSENT = booleanPreferencesKey("mute_on_absent")
        val DAY_BEFORE = booleanPreferencesKey("default_day_before")
        val TWO_HOURS = booleanPreferencesKey("default_two_hours")
        val WEEK_START = intPreferencesKey("week_start")
        val PROFILE_NAME = stringPreferencesKey("profile_name")
        val PROFILE_NIM = stringPreferencesKey("profile_nim")
        val PROFILE_PRODI = stringPreferencesKey("profile_prodi")
        val ONBOARDING = booleanPreferencesKey("onboarding_done")
        val LAST_UPDATE_CHECK = longPreferencesKey("last_update_check")
        val LAST_SUCCESSFUL_CHECK = longPreferencesKey("last_successful_check")
    }
}
