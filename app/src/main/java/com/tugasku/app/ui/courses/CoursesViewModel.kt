package com.tugasku.app.ui.courses

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tugasku.app.data.ClassScheduleEntity
import com.tugasku.app.data.CourseEntity
import com.tugasku.app.data.TaskRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class CourseItemUi(
    val course: CourseEntity,
    val activeTasks: Int,
    val overdueTasks: Int,
    val totalTasks: Int,
    val scheduleCount: Int,
    val nextSchedule: ClassScheduleEntity?,
)

data class CoursesUiState(
    val items: List<CourseItemUi> = emptyList(),
    val loading: Boolean = true,
)

class CoursesViewModel(private val repository: TaskRepository) : ViewModel() {
    val uiState: StateFlow<CoursesUiState> = combine(
        repository.courses,
        repository.tasks,
        repository.schedules,
    ) { courses, tasks, schedules ->
        CoursesUiState(
            items = courses.map { course ->
                val courseTasks = tasks.filter { it.courseId == course.id }
                val courseSchedules = schedules
                    .filter { it.courseId == course.id }
                    .sortedWith(compareBy({ it.weekday }, { it.startMinutes }))
                CourseItemUi(
                    course = course,
                    activeTasks = courseTasks.count { !it.isDone },
                    overdueTasks = courseTasks.count { !it.isDone && it.deadline < System.currentTimeMillis() },
                    totalTasks = courseTasks.size,
                    scheduleCount = courseSchedules.size,
                    nextSchedule = courseSchedules.firstOrNull(),
                )
            },
            loading = false,
        )
    }.flowOn(Dispatchers.Default)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), CoursesUiState())

    fun save(course: CourseEntity) {
        viewModelScope.launch { repository.saveCourse(course) }
    }

    fun delete(course: CourseEntity) {
        viewModelScope.launch { repository.deleteCourse(course) }
    }
}
