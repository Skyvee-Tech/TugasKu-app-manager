package com.tugasku.app.ui.schedule

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tugasku.app.data.ClassScheduleEntity
import com.tugasku.app.data.ClassStatusEntity
import com.tugasku.app.data.CourseEntity
import com.tugasku.app.data.TaskRepository
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class ScheduleItemUi(
    val schedule: ClassScheduleEntity,
    val course: CourseEntity,
    val status: String?,
)

data class NextClassUi(
    val schedule: ClassScheduleEntity,
    val course: CourseEntity,
    val startMillis: Long,
    val date: LocalDate,
)

data class ScheduleUiState(
    val selectedDate: LocalDate = LocalDate.now(),
    val items: List<ScheduleItemUi> = emptyList(),
    val todayItems: List<ScheduleItemUi> = emptyList(),
    val nextClass: NextClassUi? = null,
    val selectedIsToday: Boolean = true,
    val loading: Boolean = true,
    val now: Long = System.currentTimeMillis(),
    val weekdaysWithClasses: Set<Int> = emptySet(),
)

@OptIn(ExperimentalCoroutinesApi::class)
class ScheduleViewModel(private val repository: TaskRepository) : ViewModel() {
    private val selectedDate = MutableStateFlow(LocalDate.now())

    private val clock = flow {
        while (true) {
            emit(System.currentTimeMillis())
            delay(60_000)
        }
    }

    private val statuses = selectedDate.flatMapLatest { date ->
        repository.statusesFor(date.toString())
    }

    val uiState: StateFlow<ScheduleUiState> = combine(
        repository.schedules,
        repository.courses,
        selectedDate,
        statuses,
        clock,
    ) { schedules, courses, date, statusList, now ->
        val courseById = courses.associateBy { it.id }
        val statusById = statusList.associateBy { it.scheduleId }
        val today = LocalDate.now()

        fun itemsFor(day: LocalDate): List<ScheduleItemUi> =
            schedules
                .filter { it.weekday == day.dayOfWeek.value }
                .sortedBy { it.startMinutes }
                .mapNotNull { schedule ->
                    val course = courseById[schedule.courseId] ?: return@mapNotNull null
                    ScheduleItemUi(schedule, course, statusById[schedule.id]?.status)
                }

        val nowZoned = Instant.ofEpochMilli(now).atZone(ZoneId.systemDefault())
        var next: NextClassUi? = null
        for (offset in 0..7L) {
            val day = nowZoned.toLocalDate().plusDays(offset)
            schedules.filter { it.weekday == day.dayOfWeek.value }.forEach { schedule ->
                val course = courseById[schedule.courseId] ?: return@forEach
                val start = day.atTime(schedule.startMinutes / 60, schedule.startMinutes % 60)
                    .atZone(ZoneId.systemDefault())
                if (start.isAfter(nowZoned)) {
                    val millis = start.toInstant().toEpochMilli()
                    if (next == null || millis < next!!.startMillis) {
                        next = NextClassUi(schedule, course, millis, day)
                    }
                }
            }
        }

        ScheduleUiState(
            selectedDate = date,
            items = itemsFor(date),
            todayItems = itemsFor(today),
            nextClass = next,
            selectedIsToday = date == today,
            loading = false,
            now = now,
            weekdaysWithClasses = schedules.map { it.weekday }.toSet(),
        )
    }.flowOn(Dispatchers.Default)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ScheduleUiState())

    fun selectDate(date: LocalDate) {
        selectedDate.value = date
    }

    fun setStatus(scheduleId: Long, status: String?) {
        viewModelScope.launch {
            repository.setClassStatus(scheduleId, selectedDate.value.toString(), status)
        }
    }

    fun setAllToday(status: String) {
        viewModelScope.launch {
            repository.setAllClassStatuses(
                LocalDate.now().toString(),
                status,
                uiState.value.todayItems.map { it.schedule },
            )
        }
    }

    fun delete(schedule: ClassScheduleEntity) {
        viewModelScope.launch { repository.deleteSchedule(schedule) }
    }
}
