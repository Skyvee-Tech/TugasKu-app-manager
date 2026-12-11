package com.tugasku.app.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface CourseDao {
    @Query("SELECT * FROM courses ORDER BY name COLLATE NOCASE ASC")
    fun observeAll(): Flow<List<CourseEntity>>

    @Query("SELECT * FROM courses")
    suspend fun getAll(): List<CourseEntity>

    @Query("SELECT * FROM courses WHERE id = :id")
    suspend fun getById(id: Long): CourseEntity?

    @Insert
    suspend fun insert(course: CourseEntity): Long

    @Update
    suspend fun update(course: CourseEntity)

    @Delete
    suspend fun delete(course: CourseEntity)
}

@Dao
interface TaskDao {
    @Query("SELECT * FROM tasks ORDER BY deadline ASC")
    fun observeAll(): Flow<List<TaskEntity>>

    @Query("SELECT * FROM tasks ORDER BY deadline ASC")
    suspend fun getAll(): List<TaskEntity>

    @Query("SELECT * FROM tasks WHERE id = :id")
    suspend fun getById(id: Long): TaskEntity?

    @Query("SELECT * FROM tasks WHERE id = :id")
    fun observeById(id: Long): Flow<TaskEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(task: TaskEntity): Long

    @Update
    suspend fun update(task: TaskEntity)

    @Query("UPDATE tasks SET isDone = :done, doneAt = :doneAt WHERE id = :id")
    suspend fun setDone(id: Long, done: Boolean, doneAt: Long?)

    @Query("DELETE FROM tasks WHERE id = :id")
    suspend fun deleteById(id: Long)
}

@Dao
interface SubtaskDao {
    @Query("SELECT * FROM subtasks WHERE taskId = :taskId ORDER BY id ASC")
    fun observeForTask(taskId: Long): Flow<List<SubtaskEntity>>

    @Query("SELECT * FROM subtasks WHERE taskId = :taskId ORDER BY id ASC")
    suspend fun forTask(taskId: Long): List<SubtaskEntity>

    @Insert
    suspend fun insert(subtask: SubtaskEntity): Long

    @Insert
    suspend fun insertAll(subtasks: List<SubtaskEntity>)

    @Update
    suspend fun update(subtask: SubtaskEntity)

    @Delete
    suspend fun delete(subtask: SubtaskEntity)

    @Query("UPDATE subtasks SET isDone = :done WHERE id = :id")
    suspend fun setDone(id: Long, done: Boolean)

    @Query("DELETE FROM subtasks WHERE taskId = :taskId")
    suspend fun deleteForTask(taskId: Long)
}

@Dao
interface ReminderDao {
    @Query("SELECT * FROM reminders WHERE taskId = :taskId ORDER BY triggerAt ASC")
    suspend fun forTask(taskId: Long): List<ReminderEntity>

    @Query("SELECT * FROM reminders WHERE id = :id")
    suspend fun byId(id: Long): ReminderEntity?

    @Query("SELECT COUNT(*) FROM reminders WHERE taskId = :taskId AND isFired = 0")
    fun observeActiveCount(taskId: Long): Flow<Int>

    @Query(
        "SELECT r.* FROM reminders r JOIN tasks t ON t.id = r.taskId " +
            "WHERE t.isDone = 0 AND r.isFired = 0 AND r.triggerAt > :now",
    )
    suspend fun futureForActive(now: Long): List<ReminderEntity>

    @Insert
    suspend fun insert(reminder: ReminderEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(reminders: List<ReminderEntity>)

    @Query("DELETE FROM reminders WHERE taskId = :taskId")
    suspend fun deleteForTask(taskId: Long)

    @Query("UPDATE reminders SET isFired = 1 WHERE id = :id")
    suspend fun markFired(id: Long)
}

@Dao
interface ScheduleDao {
    @Query("SELECT * FROM class_schedules ORDER BY weekday ASC, startMinutes ASC")
    fun observeAll(): Flow<List<ClassScheduleEntity>>

    @Query("SELECT * FROM class_schedules ORDER BY weekday ASC, startMinutes ASC")
    suspend fun getAll(): List<ClassScheduleEntity>

    @Query("SELECT * FROM class_schedules WHERE id = :id")
    suspend fun byId(id: Long): ClassScheduleEntity?

    @Query("SELECT * FROM class_schedules WHERE weekday = :weekday ORDER BY startMinutes ASC")
    suspend fun forWeekday(weekday: Int): List<ClassScheduleEntity>

    @Insert
    suspend fun insert(schedule: ClassScheduleEntity): Long

    @Update
    suspend fun update(schedule: ClassScheduleEntity)

    @Delete
    suspend fun delete(schedule: ClassScheduleEntity)

    @Query("SELECT * FROM class_statuses WHERE date = :date")
    fun observeStatuses(date: String): Flow<List<ClassStatusEntity>>

    @Query("SELECT * FROM class_statuses WHERE date = :date")
    suspend fun statusesFor(date: String): List<ClassStatusEntity>

    @Query("SELECT * FROM class_statuses WHERE scheduleId = :scheduleId AND date = :date")
    suspend fun statusFor(scheduleId: Long, date: String): ClassStatusEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertStatus(status: ClassStatusEntity)

    @Query("DELETE FROM class_statuses WHERE scheduleId = :scheduleId AND date = :date")
    suspend fun deleteStatus(scheduleId: Long, date: String)

    @Query("DELETE FROM class_statuses WHERE scheduleId = :scheduleId")
    suspend fun deleteStatusesForSchedule(scheduleId: Long)
}
