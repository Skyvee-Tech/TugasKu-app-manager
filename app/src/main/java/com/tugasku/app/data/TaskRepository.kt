package com.tugasku.app.data

import androidx.room.withTransaction
import com.tugasku.app.notifications.ClassReminderScheduler
import com.tugasku.app.notifications.ReminderScheduler
import com.tugasku.app.util.HOUR_MS
import com.tugasku.app.util.TimeUtils
import java.time.LocalDate
import java.util.Locale
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first

data class ImportedSchedule(
    val courseName: String,
    val sks: Int,
    val section: String,
    val weekday: Int,
    val startMinutes: Int,
    val endMinutes: Int,
    val room: String,
)

class TaskRepository(
    private val database: AppDatabase,
    private val reminderScheduler: ReminderScheduler,
    private val classScheduler: ClassReminderScheduler,
    private val settings: SettingsRepository,
) {
    private val taskDao = database.taskDao()
    private val courseDao = database.courseDao()
    private val subtaskDao = database.subtaskDao()
    private val reminderDao = database.reminderDao()
    private val scheduleDao = database.scheduleDao()

    val tasks: Flow<List<TaskEntity>> = taskDao.observeAll()
    val courses: Flow<List<CourseEntity>> = courseDao.observeAll()
    val schedules: Flow<List<ClassScheduleEntity>> = scheduleDao.observeAll()

    private val _lastDeleted = MutableStateFlow<DeletedTask?>(null)
    val lastDeleted: StateFlow<DeletedTask?> = _lastDeleted.asStateFlow()

    fun subtasksFor(taskId: Long): Flow<List<SubtaskEntity>> = subtaskDao.observeForTask(taskId)

    fun taskFlow(taskId: Long): Flow<TaskEntity?> = taskDao.observeById(taskId)

    fun statusesFor(date: String): Flow<List<ClassStatusEntity>> =
        scheduleDao.observeStatuses(date)

    suspend fun task(id: Long): TaskEntity? = taskDao.getById(id)

    suspend fun reminder(id: Long): ReminderEntity? = reminderDao.byId(id)

    suspend fun remindersFor(taskId: Long): List<ReminderEntity> = reminderDao.forTask(taskId)

    fun activeReminderCount(taskId: Long): Flow<Int> = reminderDao.observeActiveCount(taskId)

    suspend fun subtasks(taskId: Long): List<SubtaskEntity> = subtaskDao.forTask(taskId)

    suspend fun course(id: Long): CourseEntity? = courseDao.getById(id)

    suspend fun schedule(id: Long): ClassScheduleEntity? = scheduleDao.byId(id)

    suspend fun classStatus(scheduleId: Long, date: String): ClassStatusEntity? =
        scheduleDao.statusFor(scheduleId, date)

    suspend fun classStatuses(date: String): List<ClassStatusEntity> =
        scheduleDao.statusesFor(date)

    suspend fun saveTask(
        task: TaskEntity,
        reminders: List<ReminderEntity>,
        subtasks: List<SubtaskEntity> = emptyList(),
    ): Long {
        val oldReminders = if (task.id != 0L) reminderDao.forTask(task.id) else emptyList()
        oldReminders.forEach { reminderScheduler.cancel(it.id) }
        if (task.id != 0L) reminderScheduler.cancelNotification(task.id)

        val taskId = database.withTransaction {
            val id = if (task.id == 0L) {
                taskDao.insert(task)
            } else {
                taskDao.update(task)
                task.id
            }
            reminderDao.deleteForTask(id)
            if (reminders.isNotEmpty()) {
                reminderDao.insertAll(
                    reminders.map { it.copy(id = 0, taskId = id, isFired = false) },
                )
            }
            subtaskDao.deleteForTask(id)
            val cleanSubtasks = subtasks
                .map { it.copy(id = 0, taskId = id) }
                .filter { it.title.isNotBlank() }
            if (cleanSubtasks.isNotEmpty()) {
                subtaskDao.insertAll(cleanSubtasks)
            }
            id
        }

        if (!task.isDone && settings.taskReminders.first()) {
            val now = System.currentTimeMillis()
            reminderDao.forTask(taskId)
                .filter { it.triggerAt > now }
                .forEach { reminderScheduler.schedule(it) }
        }
        return taskId
    }

    suspend fun setDone(taskId: Long, done: Boolean) {
        taskDao.getById(taskId) ?: return
        taskDao.setDone(taskId, done, if (done) System.currentTimeMillis() else null)
        val reminders = reminderDao.forTask(taskId)
        if (done) {
            reminders.forEach { reminderScheduler.cancel(it.id) }
            reminderScheduler.cancelNotification(taskId)
        } else if (settings.taskReminders.first()) {
            val now = System.currentTimeMillis()
            reminders.filter { !it.isFired && it.triggerAt > now }
                .forEach { reminderScheduler.schedule(it) }
        }
    }

    suspend fun setSubtaskDone(subtaskId: Long, done: Boolean) {
        subtaskDao.setDone(subtaskId, done)
    }

    suspend fun deleteTask(taskId: Long) {
        val task = taskDao.getById(taskId) ?: return
        val reminders = reminderDao.forTask(taskId)
        val subtasks = subtaskDao.forTask(taskId)
        reminders.forEach { reminderScheduler.cancel(it.id) }
        reminderScheduler.cancelNotification(taskId)
        database.withTransaction { taskDao.deleteById(taskId) }
        _lastDeleted.value = DeletedTask(task, reminders, subtasks)
    }

    suspend fun undoDelete(deleted: DeletedTask) {
        val task = database.withTransaction {
            val restoredCourseId = deleted.task.courseId
                ?.takeIf { courseDao.getById(it) != null }
            val restored = taskDao.insert(
                deleted.task.copy(id = 0, courseId = restoredCourseId),
            )
            reminderDao.insertAll(
                deleted.reminders.map {
                    ReminderEntity(taskId = restored, triggerAt = it.triggerAt, isFired = it.isFired)
                },
            )
            if (deleted.subtasks.isNotEmpty()) {
                subtaskDao.insertAll(
                    deleted.subtasks.map { it.copy(id = 0, taskId = restored) },
                )
            }
            restored
        }
        if (!deleted.task.isDone && settings.taskReminders.first()) {
            val now = System.currentTimeMillis()
            reminderDao.forTask(task)
                .filter { !it.isFired && it.triggerAt > now }
                .forEach { reminderScheduler.schedule(it) }
        }
        _lastDeleted.value = null
    }

    fun clearLastDeleted() {
        _lastDeleted.value = null
    }

    suspend fun snooze(taskId: Long, reminderId: Long) {
        if (reminderId > 0) reminderDao.markFired(reminderId)
        val task = taskDao.getById(taskId) ?: return
        if (task.isDone) return
        val reminder = ReminderEntity(
            taskId = taskId,
            triggerAt = System.currentTimeMillis() + HOUR_MS,
        )
        val id = reminderDao.insert(reminder)
        reminderScheduler.schedule(reminder.copy(id = id))
    }

    suspend fun markReminderFired(reminderId: Long) {
        reminderDao.markFired(reminderId)
    }

    suspend fun rescheduleTaskReminders() {
        val now = System.currentTimeMillis()
        val reminders = reminderDao.futureForActive(now)
        if (settings.taskReminders.first()) {
            reminders.forEach { reminderScheduler.schedule(it) }
        } else {
            reminders.forEach { reminderScheduler.cancel(it.id) }
        }
    }

    suspend fun saveCourse(course: CourseEntity): Long =
        if (course.id == 0L) {
            courseDao.insert(course)
        } else {
            courseDao.update(course)
            course.id
        }

    suspend fun deleteCourse(course: CourseEntity) {
        courseDao.delete(course)
    }

    // Simpan hasil impor KRS dalam satu transaksi. Mata kuliah dicocokkan
    // dengan nama (tanpa beda huruf besar/kecil); kalau belum ada, dibuat baru.
    suspend fun importSchedules(entries: List<ImportedSchedule>): Int {
        val clean = entries.mapNotNull { entry ->
            val name = entry.courseName.trim()
            when {
                name.isBlank() -> null
                entry.weekday !in 1..7 -> null
                entry.startMinutes !in 0 until 24 * 60 -> null
                entry.endMinutes !in 0 until 24 * 60 -> null
                entry.endMinutes <= entry.startMinutes -> null
                else -> entry.copy(courseName = name, room = entry.room.trim())
            }
        }
        if (clean.isEmpty()) return 0

        // Pengingat default mengikuti setelan Pengaturan saat ini.
        val remindMinutes = settings.classRemindMinutes.first()
        val saved = database.withTransaction {
            val byName = courseDao.getAll()
                .associateBy { it.name.trim().lowercase(Locale.ROOT) }
                .toMutableMap()
            clean.map { entry ->
                val nameKey = entry.courseName.lowercase(Locale.ROOT)
                val course = byName[nameKey] ?: run {
                    val color = COURSE_COLORS[nameKey.hashCode().mod(COURSE_COLORS.size)]
                    val created = CourseEntity(
                        name = entry.courseName,
                        sks = entry.sks.coerceIn(0, 24),
                        section = entry.section.trim(),
                        color = color,
                    )
                    created.copy(id = courseDao.insert(created)).also { byName[nameKey] = it }
                }
                val schedule = ClassScheduleEntity(
                    courseId = course.id,
                    weekday = entry.weekday,
                    startMinutes = entry.startMinutes,
                    endMinutes = entry.endMinutes,
                    room = entry.room,
                    remindMinutes = remindMinutes,
                )
                schedule.copy(id = scheduleDao.insert(schedule))
            }
        }
        if (settings.classReminders.first()) {
            saved.forEach { classScheduler.schedule(it, fromForTodayStatus(it.id)) }
        }
        return saved.size
    }

    suspend fun saveSchedule(schedule: ClassScheduleEntity): Long {
        if (schedule.id != 0L) classScheduler.cancel(schedule.id)
        val id = if (schedule.id == 0L) {
            scheduleDao.insert(schedule)
        } else {
            scheduleDao.update(schedule)
            schedule.id
        }
        val saved = schedule.copy(id = id)
        if (settings.classReminders.first()) {
            classScheduler.schedule(saved, fromForTodayStatus(saved.id))
        }
        return id
    }

    suspend fun deleteSchedule(schedule: ClassScheduleEntity) {
        classScheduler.cancel(schedule.id)
        classScheduler.cancelNotification(schedule.id)
        scheduleDao.delete(schedule)
    }

    suspend fun setClassStatus(scheduleId: Long, date: String, status: String?) {
        val schedule = scheduleDao.byId(scheduleId) ?: return
        if (status == null) {
            scheduleDao.deleteStatus(scheduleId, date)
        } else {
            scheduleDao.upsertStatus(
                ClassStatusEntity(scheduleId = scheduleId, date = date, status = status),
            )
        }
        classScheduler.cancel(scheduleId)
        val suppress = shouldSuppressForStatus(status)
        if (suppress) classScheduler.cancelNotification(scheduleId)
        if (settings.classReminders.first()) {
            val today = LocalDate.now().toString()
            val from = if (date == today && suppress) {
                TimeUtils.startOfDay(LocalDate.now().plusDays(1))
            } else {
                System.currentTimeMillis()
            }
            classScheduler.schedule(schedule, from)
        }
    }

    suspend fun setAllClassStatuses(
        date: String,
        status: String,
        schedules: List<ClassScheduleEntity>,
    ) {
        val suppress = shouldSuppressForStatus(status)
        schedules.forEach { schedule ->
            scheduleDao.upsertStatus(
                ClassStatusEntity(scheduleId = schedule.id, date = date, status = status),
            )
            classScheduler.cancel(schedule.id)
            if (suppress) classScheduler.cancelNotification(schedule.id)
        }
        if (settings.classReminders.first()) {
            val today = LocalDate.now().toString()
            val from = if (date == today && suppress) {
                TimeUtils.startOfDay(LocalDate.now().plusDays(1))
            } else {
                System.currentTimeMillis()
            }
            schedules.forEach { classScheduler.schedule(it, from) }
        }
    }

    // Status masuk/online selalu menutup pengingat hari itu.
    // Status tidak masuk hanya menutup kalau pengaturan "matikan pengingat" aktif.
    suspend fun shouldSuppressForStatus(status: String?): Boolean = when (status) {
        null -> false
        CLASS_MASUK, CLASS_ONLINE -> true
        CLASS_SAKIT, CLASS_KOSONG, CLASS_LIBUR -> settings.muteOnAbsent.first()
        else -> false
    }

    suspend fun rescheduleClassReminders() {
        val enabled = settings.classReminders.first()
        scheduleDao.getAll().forEach { schedule ->
            classScheduler.cancel(schedule.id)
            if (enabled) classScheduler.schedule(schedule, fromForTodayStatus(schedule.id))
        }
    }

    suspend fun rescheduleClassReminder(scheduleId: Long) {
        val schedule = scheduleDao.byId(scheduleId) ?: return
        classScheduler.cancel(schedule.id)
        if (settings.classReminders.first()) {
            classScheduler.schedule(schedule, fromForTodayStatus(schedule.id))
        }
    }

    suspend fun todayCounts(now: Long = System.currentTimeMillis()): Pair<Int, Int> {
        val today = TimeUtils.toLocalDate(now)
        val taskCount = taskDao.getAll().count {
            !it.isDone && TimeUtils.toLocalDate(it.deadline) == today
        }
        val classCount = scheduleDao.forWeekday(today.dayOfWeek.value).size
        return taskCount to classCount
    }

    private suspend fun fromForTodayStatus(scheduleId: Long): Long {
        val today = LocalDate.now().toString()
        val status = scheduleDao.statusFor(scheduleId, today)
        return if (shouldSuppressForStatus(status?.status)) {
            TimeUtils.startOfDay(LocalDate.now().plusDays(1))
        } else {
            System.currentTimeMillis()
        }
    }

    suspend fun rescheduleAll() {
        rescheduleTaskReminders()
        rescheduleClassReminders()
    }
}
