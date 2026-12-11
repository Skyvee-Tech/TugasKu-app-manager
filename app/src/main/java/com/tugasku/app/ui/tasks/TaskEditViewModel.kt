package com.tugasku.app.ui.tasks

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tugasku.app.data.CourseEntity
import com.tugasku.app.data.PRIORITY_MEDIUM
import com.tugasku.app.data.ReminderEntity
import com.tugasku.app.data.SettingsRepository
import com.tugasku.app.data.TaskEntity
import com.tugasku.app.data.TaskRepository
import com.tugasku.app.util.DAY_MS
import com.tugasku.app.util.HOUR_MS
import com.tugasku.app.util.TimeUtils
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class EditableSubtask(
    val id: Long,
    val title: String,
    val isDone: Boolean,
)

data class TaskEditUiState(
    val loading: Boolean = true,
    val isNew: Boolean = true,
    val title: String = "",
    val courseId: Long? = null,
    val deadline: Long = TimeUtils.defaultDeadline(),
    val priority: Int = PRIORITY_MEDIUM,
    val note: String = "",
    val isDone: Boolean = false,
    val reminderOffsets: List<Long> = emptyList(),
    val subtasks: List<EditableSubtask> = emptyList(),
    val courses: List<CourseEntity> = emptyList(),
    val titleError: Boolean = false,
    val saved: Boolean = false,
    val deleted: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
    val doneAt: Long? = null,
)

class TaskEditViewModel(
    savedStateHandle: SavedStateHandle,
    private val repository: TaskRepository,
    private val settings: SettingsRepository,
) : ViewModel() {
    private val taskId: Long = savedStateHandle["taskId"] ?: -1L
    private val _uiState = MutableStateFlow(TaskEditUiState(isNew = taskId <= 0))
    val uiState: StateFlow<TaskEditUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            val courses = repository.courses.first()
            if (taskId > 0) {
                val task = repository.task(taskId)
                if (task == null) {
                    _uiState.update { it.copy(loading = false, deleted = true) }
                    return@launch
                }
                val reminders = repository.remindersFor(taskId)
                val subtasks = repository.subtasks(taskId)
                _uiState.update {
                    it.copy(
                        loading = false,
                        isNew = false,
                        title = task.title,
                        courseId = task.courseId,
                        deadline = task.deadline,
                        priority = task.priority,
                        note = task.note,
                        isDone = task.isDone,
                        reminderOffsets = reminders
                            .map { reminder -> task.deadline - reminder.triggerAt }
                            .distinct()
                            .sortedDescending(),
                        subtasks = subtasks.map { subtask ->
                            EditableSubtask(subtask.id, subtask.title, subtask.isDone)
                        },
                        courses = courses,
                        createdAt = task.createdAt,
                        doneAt = task.doneAt,
                    )
                }
            } else {
                val defaults = buildList {
                    if (settings.defaultDayBefore.first()) add(DAY_MS)
                    if (settings.defaultTwoHours.first()) add(2 * HOUR_MS)
                }.sortedDescending()
                _uiState.update {
                    it.copy(
                        loading = false,
                        isNew = true,
                        reminderOffsets = defaults,
                        courses = courses,
                    )
                }
            }
        }
    }

    fun onTitleChange(value: String) {
        _uiState.update { it.copy(title = value.take(100), titleError = false) }
    }

    fun onCourseChange(value: Long?) {
        _uiState.update { it.copy(courseId = value) }
    }

    fun onDeadlineChange(value: Long) {
        _uiState.update { it.copy(deadline = value) }
    }

    fun onPriorityChange(value: Int) {
        _uiState.update { it.copy(priority = value) }
    }

    fun onNoteChange(value: String) {
        _uiState.update { it.copy(note = value) }
    }

    fun onDoneChange(value: Boolean) {
        _uiState.update { it.copy(isDone = value) }
    }

    fun addReminder(offset: Long) {
        _uiState.update {
            if (it.reminderOffsets.contains(offset)) it
            else it.copy(reminderOffsets = (it.reminderOffsets + offset).sortedDescending())
        }
    }

    fun removeReminder(offset: Long) {
        _uiState.update { it.copy(reminderOffsets = it.reminderOffsets - offset) }
    }

    fun addSubtask() {
        _uiState.update {
            val nextId = (it.subtasks.minOfOrNull { subtask -> subtask.id } ?: 0L) - 1
            it.copy(subtasks = it.subtasks + EditableSubtask(nextId, "", false))
        }
    }

    fun updateSubtask(id: Long, title: String) {
        _uiState.update { state ->
            state.copy(
                subtasks = state.subtasks.map { subtask ->
                    if (subtask.id == id) subtask.copy(title = title.take(120)) else subtask
                },
            )
        }
    }

    fun removeSubtask(id: Long) {
        _uiState.update { state ->
            state.copy(subtasks = state.subtasks.filterNot { it.id == id })
        }
    }

    fun toggleSubtask(id: Long) {
        _uiState.update { state ->
            state.copy(
                subtasks = state.subtasks.map { subtask ->
                    if (subtask.id == id) subtask.copy(isDone = !subtask.isDone) else subtask
                },
            )
        }
    }

    fun save() {
        val state = _uiState.value
        val title = state.title.trim()
        if (title.isEmpty()) {
            _uiState.update { it.copy(titleError = true) }
            return
        }
        val now = System.currentTimeMillis()
        val task = TaskEntity(
            id = if (state.isNew) 0 else taskId,
            title = title,
            courseId = state.courseId,
            deadline = state.deadline,
            priority = state.priority,
            note = state.note.trim(),
            isDone = state.isDone,
            doneAt = when {
                !state.isDone -> null
                state.doneAt != null -> state.doneAt
                else -> now
            },
            createdAt = state.createdAt,
        )
        val reminders = state.reminderOffsets.distinct().map {
            ReminderEntity(taskId = task.id, triggerAt = state.deadline - it)
        }
        val subtasks = state.subtasks
            .filter { it.title.isNotBlank() }
            .map {
                com.tugasku.app.data.SubtaskEntity(
                    id = if (it.id > 0) it.id else 0,
                    taskId = task.id,
                    title = it.title.trim(),
                    isDone = it.isDone,
                )
            }
        viewModelScope.launch {
            repository.saveTask(task, reminders, subtasks)
            _uiState.update { it.copy(saved = true) }
        }
    }

    fun delete() {
        if (_uiState.value.isNew) return
        viewModelScope.launch {
            repository.deleteTask(taskId)
            _uiState.update { it.copy(deleted = true) }
        }
    }
}
