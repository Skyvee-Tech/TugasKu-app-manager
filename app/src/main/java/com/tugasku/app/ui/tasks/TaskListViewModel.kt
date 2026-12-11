package com.tugasku.app.ui.tasks

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tugasku.app.data.DeletedTask
import com.tugasku.app.data.TaskEntity
import com.tugasku.app.data.TaskRepository
import com.tugasku.app.util.TimeUtils
import java.time.ZoneId
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

private data class FilterState(
    val query: String,
    val status: StatusFilter,
    val courseId: Long?,
    val now: Long,
    val weekStart: Int,
)

class TaskListViewModel(
    private val repository: TaskRepository,
    settings: com.tugasku.app.data.SettingsRepository,
) : ViewModel() {
    private val query = MutableStateFlow("")
    private val status = MutableStateFlow(StatusFilter.ALL)
    private val courseId = MutableStateFlow<Long?>(null)

    private val clock = flow {
        while (true) {
            emit(System.currentTimeMillis())
            delay(60_000)
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), System.currentTimeMillis())

    private val data = combine(
        repository.tasks,
        repository.courses,
        repository.schedules,
    ) { tasks, courses, schedules ->
        Triple(tasks, courses, schedules)
    }
    private val filters = combine(
        query,
        status,
        courseId,
        clock,
        settings.weekStart,
    ) { query, status, courseId, now, weekStart ->
        FilterState(query, status, courseId, now, weekStart)
    }

    val uiState: StateFlow<TaskListUiState> = combine(data, filters) { (tasks, courses, schedules), filter ->
        val activeCourseId = filter.courseId?.takeIf { id -> courses.any { it.id == id } }
        val courseById = courses.associateBy { it.id }
        val activeTasks = tasks.filter { !it.isDone }
        val today = TimeUtils.toLocalDate(filter.now)
        val nowMinutes = TimeUtils.toLocalDateTime(filter.now).let { it.hour * 60 + it.minute }
        val todayClasses = schedules
            .filter { it.weekday == today.dayOfWeek.value }
            .sortedBy { it.startMinutes }
        TaskListUiState(
            groups = buildTaskGroups(
                tasks = tasks,
                courses = courses,
                query = filter.query,
                status = filter.status,
                courseId = activeCourseId,
                now = filter.now,
                zone = ZoneId.systemDefault(),
                weekStart = filter.weekStart,
            ),
            courses = courses,
            query = filter.query,
            status = filter.status,
            courseId = activeCourseId,
            now = filter.now,
            totalCount = tasks.size,
            loading = false,
            hero = activeTasks.minByOrNull { it.deadline }?.let { task ->
                TaskItemUi(task, task.courseId?.let(courseById::get))
            },
            todayClasses = todayClasses,
            nextClass = todayClasses.firstOrNull { it.endMinutes > nowMinutes },
            activeThisWeek = activeTasks.count {
                TimeUtils.toLocalDate(it.deadline) <= TimeUtils.endOfWeek(today, filter.weekStart)
            },
        )
    }.flowOn(Dispatchers.Default)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), TaskListUiState())

    val lastDeleted: StateFlow<DeletedTask?> = repository.lastDeleted

    fun setQuery(value: String) {
        query.value = value
    }

    fun setStatus(value: StatusFilter) {
        status.value = value
    }

    fun setCourseFilter(value: Long?) {
        courseId.value = value
    }

    fun resetFilters() {
        query.value = ""
        status.value = StatusFilter.ALL
        courseId.value = null
    }

    fun toggleDone(task: TaskEntity) {
        viewModelScope.launch { repository.setDone(task.id, !task.isDone) }
    }

    fun undoDelete(deleted: DeletedTask) {
        viewModelScope.launch { repository.undoDelete(deleted) }
    }

    fun dismissUndo() {
        repository.clearLastDeleted()
    }
}
