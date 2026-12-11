package com.tugasku.app.ui.tasks

import com.tugasku.app.data.CourseEntity
import com.tugasku.app.data.TaskEntity
import com.tugasku.app.util.TimeUtils
import java.time.ZoneId

enum class TaskBucket(val label: String) {
    OVERDUE("Terlambat"),
    TODAY("Hari ini"),
    WEEK("Minggu ini"),
    LATER("Nanti"),
    DONE("Selesai"),
}

enum class StatusFilter(val label: String) {
    ALL("Semua"),
    ACTIVE("Belum selesai"),
    DONE("Selesai"),
}

data class TaskItemUi(
    val task: TaskEntity,
    val course: CourseEntity?,
)

data class TaskGroupUi(
    val bucket: TaskBucket,
    val items: List<TaskItemUi>,
)

data class TaskListUiState(
    val groups: List<TaskGroupUi> = emptyList(),
    val courses: List<CourseEntity> = emptyList(),
    val query: String = "",
    val status: StatusFilter = StatusFilter.ALL,
    val courseId: Long? = null,
    val now: Long = 0L,
    val totalCount: Int = 0,
    val loading: Boolean = true,
    val hero: TaskItemUi? = null,
    val todayClasses: List<com.tugasku.app.data.ClassScheduleEntity> = emptyList(),
    val nextClass: com.tugasku.app.data.ClassScheduleEntity? = null,
    val activeThisWeek: Int = 0,
)

fun bucketFor(task: TaskEntity, now: Long, zone: ZoneId, weekStart: Int = 1): TaskBucket {
    if (task.isDone) return TaskBucket.DONE
    val today = TimeUtils.toLocalDate(now, zone)
    val deadlineDate = TimeUtils.toLocalDate(task.deadline, zone)
    return when {
        task.deadline < now -> TaskBucket.OVERDUE
        deadlineDate == today -> TaskBucket.TODAY
        deadlineDate <= TimeUtils.endOfWeek(today, weekStart) -> TaskBucket.WEEK
        else -> TaskBucket.LATER
    }
}

fun buildTaskGroups(
    tasks: List<TaskEntity>,
    courses: List<CourseEntity>,
    query: String,
    status: StatusFilter,
    courseId: Long?,
    now: Long,
    zone: ZoneId,
    weekStart: Int = 1,
): List<TaskGroupUi> {
    val normalizedQuery = query.trim()
    val courseById = courses.associateBy { it.id }
    val filtered = tasks.filter { task ->
        val matchesStatus = when (status) {
            StatusFilter.ALL -> true
            StatusFilter.ACTIVE -> !task.isDone
            StatusFilter.DONE -> task.isDone
        }
        val matchesCourse = courseId == null || task.courseId == courseId
        val matchesQuery = normalizedQuery.isEmpty() ||
            task.title.contains(normalizedQuery, ignoreCase = true) ||
            task.note.contains(normalizedQuery, ignoreCase = true)
        matchesStatus && matchesCourse && matchesQuery
    }

    val grouped = filtered.groupBy { bucketFor(it, now, zone, weekStart) }
    return TaskBucket.entries.mapNotNull { bucket ->
        val items = grouped[bucket].orEmpty()
            .sortedBy { it.deadline }
            .map { TaskItemUi(it, it.courseId?.let(courseById::get)) }
        if (items.isEmpty()) null else TaskGroupUi(bucket, items)
    }
}
