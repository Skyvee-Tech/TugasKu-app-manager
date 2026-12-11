package com.tugasku.app.ui.history

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tugasku.app.data.CourseEntity
import com.tugasku.app.data.TaskEntity
import com.tugasku.app.data.TaskRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.stateIn

data class CourseProgressUi(
    val course: CourseEntity,
    val done: Int,
    val total: Int,
)

data class DoneTaskUi(
    val task: TaskEntity,
    val courseName: String?,
)

data class HistoryUiState(
    val loading: Boolean = true,
    val total: Int = 0,
    val done: Int = 0,
    val active: Int = 0,
    val onTimePercent: Int = 0,
    val courseProgress: List<CourseProgressUi> = emptyList(),
    val recentDone: List<DoneTaskUi> = emptyList(),
)

class HistoryViewModel(private val repository: TaskRepository) : ViewModel() {
    val uiState: StateFlow<HistoryUiState> = combine(
        repository.tasks,
        repository.courses,
    ) { tasks, courses ->
        val courseById = courses.associateBy { it.id }
        val doneTasks = tasks.filter { it.isDone }
        val onTime = doneTasks.count { task ->
            val doneAt = task.doneAt ?: return@count false
            doneAt <= task.deadline
        }
        HistoryUiState(
            loading = false,
            total = tasks.size,
            done = doneTasks.size,
            active = tasks.count { !it.isDone },
            onTimePercent = if (doneTasks.isEmpty()) 0 else onTime * 100 / doneTasks.size,
            courseProgress = courses.map { course ->
                val courseTasks = tasks.filter { it.courseId == course.id }
                CourseProgressUi(
                    course = course,
                    done = courseTasks.count { it.isDone },
                    total = courseTasks.size,
                )
            }.filter { it.total > 0 },
            recentDone = doneTasks
                .sortedByDescending { it.doneAt ?: it.deadline }
                .take(10)
                .map { task ->
                    DoneTaskUi(task, task.courseId?.let { courseById[it]?.name })
                },
        )
    }.flowOn(Dispatchers.Default)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), HistoryUiState())
}
