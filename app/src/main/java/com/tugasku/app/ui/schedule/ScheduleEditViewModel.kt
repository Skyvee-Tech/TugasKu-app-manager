package com.tugasku.app.ui.schedule

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tugasku.app.data.ClassScheduleEntity
import com.tugasku.app.data.CourseEntity
import com.tugasku.app.data.SettingsRepository
import com.tugasku.app.data.TaskRepository
import java.time.LocalDate
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ScheduleEditUiState(
    val loading: Boolean = true,
    val isNew: Boolean = true,
    val courses: List<CourseEntity> = emptyList(),
    val courseId: Long? = null,
    val weekday: Int = LocalDate.now().dayOfWeek.value,
    val startMinutes: Int = 8 * 60,
    val endMinutes: Int = 9 * 60 + 30,
    val room: String = "",
    val lecturer: String = "",
    val remindMinutes: Int = 30,
    val courseError: Boolean = false,
    val timeError: Boolean = false,
    val saved: Boolean = false,
    val deleted: Boolean = false,
)

class ScheduleEditViewModel(
    savedStateHandle: SavedStateHandle,
    private val repository: TaskRepository,
    private val settings: SettingsRepository,
) : ViewModel() {
    private val scheduleId: Long = savedStateHandle["scheduleId"] ?: -1L
    private val _uiState = MutableStateFlow(
        ScheduleEditUiState(
            isNew = scheduleId <= 0,
            weekday = LocalDate.now().dayOfWeek.value,
        ),
    )
    val uiState: StateFlow<ScheduleEditUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            val courses = repository.courses.first()
            val defaultRemind = settings.classRemindMinutes.first()
            if (scheduleId > 0) {
                val schedule = repository.schedule(scheduleId)
                if (schedule == null) {
                    _uiState.update { it.copy(loading = false, deleted = true) }
                    return@launch
                }
                _uiState.update {
                    it.copy(
                        loading = false,
                        isNew = false,
                        courses = courses,
                        courseId = schedule.courseId,
                        weekday = schedule.weekday,
                        startMinutes = schedule.startMinutes,
                        endMinutes = schedule.endMinutes,
                        room = schedule.room,
                        lecturer = schedule.lecturer.orEmpty(),
                        remindMinutes = schedule.remindMinutes,
                    )
                }
            } else {
                _uiState.update {
                    it.copy(
                        loading = false,
                        courses = courses,
                        courseId = courses.firstOrNull()?.id,
                        remindMinutes = defaultRemind,
                    )
                }
            }
        }
    }

    fun onCourseChange(value: Long) {
        _uiState.update { it.copy(courseId = value, courseError = false) }
    }

    fun onWeekdayChange(value: Int) {
        _uiState.update { it.copy(weekday = value) }
    }

    fun onStartChange(value: Int) {
        _uiState.update { it.copy(startMinutes = value, timeError = false) }
    }

    fun onEndChange(value: Int) {
        _uiState.update { it.copy(endMinutes = value, timeError = false) }
    }

    fun onRoomChange(value: String) {
        _uiState.update { it.copy(room = value.take(60)) }
    }

    fun onLecturerChange(value: String) {
        _uiState.update { it.copy(lecturer = value.take(80)) }
    }

    fun onRemindChange(value: Int) {
        _uiState.update { it.copy(remindMinutes = value) }
    }

    fun save() {
        val state = _uiState.value
        val courseId = state.courseId
        if (courseId == null) {
            _uiState.update { it.copy(courseError = true) }
            return
        }
        if (state.endMinutes <= state.startMinutes) {
            _uiState.update { it.copy(timeError = true) }
            return
        }
        val schedule = ClassScheduleEntity(
            id = if (state.isNew) 0 else scheduleId,
            courseId = courseId,
            weekday = state.weekday,
            startMinutes = state.startMinutes,
            endMinutes = state.endMinutes,
            room = state.room.trim(),
            lecturer = state.lecturer.trim().ifBlank { null },
            remindMinutes = state.remindMinutes,
        )
        viewModelScope.launch {
            repository.saveSchedule(schedule)
            _uiState.update { it.copy(saved = true) }
        }
    }

    fun delete() {
        if (_uiState.value.isNew) return
        viewModelScope.launch {
            repository.schedule(scheduleId)?.let { repository.deleteSchedule(it) }
            _uiState.update { it.copy(deleted = true) }
        }
    }
}
