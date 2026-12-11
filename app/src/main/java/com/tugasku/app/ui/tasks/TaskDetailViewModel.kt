package com.tugasku.app.ui.tasks

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tugasku.app.data.CourseEntity
import com.tugasku.app.data.SubtaskEntity
import com.tugasku.app.data.TaskEntity
import com.tugasku.app.data.TaskRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class TaskDetailUiState(
    val loading: Boolean = true,
    val task: TaskEntity? = null,
    val course: CourseEntity? = null,
    val subtasks: List<SubtaskEntity> = emptyList(),
    val reminderCount: Int = 0,
)

class TaskDetailViewModel(
    savedStateHandle: SavedStateHandle,
    private val repository: TaskRepository,
) : ViewModel() {
    private val taskId: Long = savedStateHandle["taskId"] ?: -1L

    val uiState: StateFlow<TaskDetailUiState> = combine(
        repository.taskFlow(taskId),
        repository.courses,
        repository.subtasksFor(taskId),
        repository.activeReminderCount(taskId),
    ) { task, courses, subtasks, reminders ->
        TaskDetailUiState(
            loading = false,
            task = task,
            course = task?.courseId?.let { id -> courses.firstOrNull { it.id == id } },
            subtasks = subtasks,
            reminderCount = if (task?.isDone == true) 0 else reminders,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), TaskDetailUiState())

    fun toggleDone() {
        val task = uiState.value.task ?: return
        viewModelScope.launch { repository.setDone(task.id, !task.isDone) }
    }

    fun toggleSubtask(subtask: SubtaskEntity) {
        viewModelScope.launch { repository.setSubtaskDone(subtask.id, !subtask.isDone) }
    }
}
