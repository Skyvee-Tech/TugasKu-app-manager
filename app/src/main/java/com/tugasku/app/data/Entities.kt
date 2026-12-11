package com.tugasku.app.data

import androidx.room.Entity
import androidx.room.ColumnInfo
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

const val PRIORITY_LOW = 0
const val PRIORITY_MEDIUM = 1
const val PRIORITY_HIGH = 2

const val CLASS_MASUK = "MASUK"
const val CLASS_ONLINE = "ONLINE"
const val CLASS_SAKIT = "SAKIT"
const val CLASS_KOSONG = "KOSONG"
const val CLASS_LIBUR = "LIBUR"

const val NAV_STYLE_LITE = "LITE"
const val NAV_STYLE_GLASS = "GLASS"

@Entity(tableName = "courses")
data class CourseEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    @ColumnInfo(defaultValue = "") val code: String = "",
    val lecturer: String? = null,
    @ColumnInfo(defaultValue = "0") val sks: Int = 0,
    @ColumnInfo(defaultValue = "") val section: String = "",
    val color: Long,
)

@Entity(
    tableName = "tasks",
    foreignKeys = [
        ForeignKey(
            entity = CourseEntity::class,
            parentColumns = ["id"],
            childColumns = ["courseId"],
            onDelete = ForeignKey.SET_NULL,
        ),
    ],
    indices = [Index("courseId"), Index("deadline")],
)
data class TaskEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val courseId: Long? = null,
    val deadline: Long,
    val priority: Int = PRIORITY_MEDIUM,
    val note: String = "",
    val isDone: Boolean = false,
    val doneAt: Long? = null,
    val createdAt: Long = System.currentTimeMillis(),
)

@Entity(
    tableName = "subtasks",
    foreignKeys = [
        ForeignKey(
            entity = TaskEntity::class,
            parentColumns = ["id"],
            childColumns = ["taskId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("taskId")],
)
data class SubtaskEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val taskId: Long,
    val title: String,
    val isDone: Boolean = false,
)

@Entity(
    tableName = "reminders",
    foreignKeys = [
        ForeignKey(
            entity = TaskEntity::class,
            parentColumns = ["id"],
            childColumns = ["taskId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("taskId"), Index("triggerAt")],
)
data class ReminderEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val taskId: Long,
    val triggerAt: Long,
    val isFired: Boolean = false,
)

// Templat mingguan. Status harian disimpan terpisah di ClassStatusEntity.
@Entity(
    tableName = "class_schedules",
    foreignKeys = [
        ForeignKey(
            entity = CourseEntity::class,
            parentColumns = ["id"],
            childColumns = ["courseId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("courseId")],
)
data class ClassScheduleEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val courseId: Long,
    val weekday: Int, // 1 = Senin ... 7 = Minggu
    val startMinutes: Int, // menit sejak 00:00
    val endMinutes: Int,
    val room: String = "",
    val lecturer: String? = null,
    val remindMinutes: Int = 30,
)

@Entity(
    tableName = "class_statuses",
    foreignKeys = [
        ForeignKey(
            entity = ClassScheduleEntity::class,
            parentColumns = ["id"],
            childColumns = ["scheduleId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index(value = ["scheduleId", "date"], unique = true)],
)
data class ClassStatusEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val scheduleId: Long,
    val date: String, // ISO yyyy-MM-dd
    val status: String,
)

data class DeletedTask(
    val task: TaskEntity,
    val reminders: List<ReminderEntity>,
    val subtasks: List<SubtaskEntity> = emptyList(),
)
