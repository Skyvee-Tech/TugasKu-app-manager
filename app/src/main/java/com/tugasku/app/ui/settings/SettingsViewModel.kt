package com.tugasku.app.ui.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tugasku.app.data.NAV_STYLE_LITE
import com.tugasku.app.data.SettingsRepository
import com.tugasku.app.data.TaskRepository
import com.tugasku.app.notifications.DailySummaryScheduler
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class SettingsUiState(
    val theme: String = "system",
    val navStyle: String = NAV_STYLE_LITE,
    val taskReminders: Boolean = true,
    val dailySummary: Boolean = true,
    val classReminders: Boolean = true,
    val classRemindMinutes: Int = 30,
    val muteOnAbsent: Boolean = true,
    val dayBefore: Boolean = true,
    val twoHours: Boolean = true,
    val weekStart: Int = 1,
    val profileName: String = "",
    val profileNim: String = "",
    val profileProdi: String = "",
)

private data class ReminderPrefs(
    val taskReminders: Boolean,
    val dailySummary: Boolean,
    val classReminders: Boolean,
    val classRemindMinutes: Int,
    val muteOnAbsent: Boolean,
)

private data class DefaultPrefs(
    val dayBefore: Boolean,
    val twoHours: Boolean,
    val weekStart: Int,
)

private data class ProfilePrefs(
    val name: String,
    val nim: String,
    val prodi: String,
)

class SettingsViewModel(
    private val settings: SettingsRepository,
    private val repository: TaskRepository,
    private val dailySummaryScheduler: DailySummaryScheduler,
) : ViewModel() {
    private val reminders = combine(
        settings.taskReminders,
        settings.dailySummary,
        settings.classReminders,
        settings.classRemindMinutes,
        settings.muteOnAbsent,
    ) { task, daily, classReminders, minutes, mute ->
        ReminderPrefs(task, daily, classReminders, minutes, mute)
    }

    private val defaults = combine(
        settings.defaultDayBefore,
        settings.defaultTwoHours,
        settings.weekStart,
    ) { dayBefore, twoHours, weekStart ->
        DefaultPrefs(dayBefore, twoHours, weekStart)
    }

    private val profile = combine(
        settings.profileName,
        settings.profileNim,
        settings.profileProdi,
    ) { name, nim, prodi ->
        ProfilePrefs(name, nim, prodi)
    }

    val uiState: StateFlow<SettingsUiState> = combine(
        settings.theme,
        settings.navStyle,
        reminders,
        defaults,
        profile,
    ) { theme, navStyle, reminderPrefs, defaultPrefs, profilePrefs ->
        SettingsUiState(
            theme = theme,
            navStyle = navStyle,
            taskReminders = reminderPrefs.taskReminders,
            dailySummary = reminderPrefs.dailySummary,
            classReminders = reminderPrefs.classReminders,
            classRemindMinutes = reminderPrefs.classRemindMinutes,
            muteOnAbsent = reminderPrefs.muteOnAbsent,
            dayBefore = defaultPrefs.dayBefore,
            twoHours = defaultPrefs.twoHours,
            weekStart = defaultPrefs.weekStart,
            profileName = profilePrefs.name,
            profileNim = profilePrefs.nim,
            profileProdi = profilePrefs.prodi,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), SettingsUiState())

    val lastSuccessfulCheck: StateFlow<Long> = settings.lastSuccessfulCheck
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), 0L)

    fun setTheme(value: String) {
        viewModelScope.launch { settings.setTheme(value) }
    }

    fun setNavStyle(value: String) {
        viewModelScope.launch { settings.setNavStyle(value) }
    }

    fun setTaskReminders(value: Boolean) {
        viewModelScope.launch {
            settings.setTaskReminders(value)
            repository.rescheduleTaskReminders()
        }
    }

    fun setDailySummary(value: Boolean) {
        viewModelScope.launch {
            settings.setDailySummary(value)
            if (value) dailySummaryScheduler.scheduleNext() else dailySummaryScheduler.cancel()
        }
    }

    fun setClassReminders(value: Boolean) {
        viewModelScope.launch {
            settings.setClassReminders(value)
            repository.rescheduleClassReminders()
        }
    }

    fun setClassRemindMinutes(value: Int) {
        viewModelScope.launch {
            settings.setClassRemindMinutes(value)
            repository.rescheduleClassReminders()
        }
    }

    fun setMuteOnAbsent(value: Boolean) {
        viewModelScope.launch {
            settings.setMuteOnAbsent(value)
            repository.rescheduleClassReminders()
        }
    }

    fun setDayBefore(value: Boolean) {
        viewModelScope.launch { settings.setDefaultDayBefore(value) }
    }

    fun setTwoHours(value: Boolean) {
        viewModelScope.launch { settings.setDefaultTwoHours(value) }
    }

    fun setWeekStart(value: Int) {
        viewModelScope.launch { settings.setWeekStart(value) }
    }

    fun saveProfile(name: String, nim: String, prodi: String) {
        viewModelScope.launch { settings.setProfile(name, nim, prodi) }
    }
}
