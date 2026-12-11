package com.tugasku.app.ui.tasks

import com.tugasku.app.data.CourseEntity
import com.tugasku.app.data.PRIORITY_MEDIUM
import com.tugasku.app.data.TaskEntity
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class TaskListBuilderTest {
    private val zone = ZoneId.of("Asia/Jakarta")
    private val now = LocalDateTime.of(2026, 12, 9, 10, 0).atZone(zone).toInstant().toEpochMilli()

    private fun at(month: Int, day: Int, hour: Int, minute: Int = 0): Long =
        LocalDateTime.of(2026, month, day, hour, minute).atZone(zone).toInstant().toEpochMilli()

    private fun task(
        id: Long,
        title: String = "Tugas $id",
        deadline: Long,
        courseId: Long? = null,
        note: String = "",
        isDone: Boolean = false,
    ) = TaskEntity(
        id = id,
        title = title,
        courseId = courseId,
        deadline = deadline,
        priority = PRIORITY_MEDIUM,
        note = note,
        isDone = isDone,
    )

    @Test
    fun `groups tasks into overdue today week later and done`() {
        val tasks = listOf(
            task(1, "Telat", at(12, 9, 9)),
            task(2, "Hari ini", at(12, 9, 20)),
            task(3, "Minggu ini", at(12, 12, 12)),
            task(4, "Nanti", at(12, 20, 12)),
            task(5, "Selesai", at(12, 1, 12), isDone = true),
        )

        val groups = buildTaskGroups(
            tasks = tasks,
            courses = emptyList(),
            query = "",
            status = StatusFilter.ALL,
            courseId = null,
            now = now,
            zone = zone,
        )

        assertEquals(
            listOf("Terlambat", "Hari ini", "Minggu ini", "Nanti", "Selesai"),
            groups.map { it.bucket.label },
        )
        assertEquals(listOf(1L), groups[0].items.map { it.task.id })
        assertEquals(listOf(2L), groups[1].items.map { it.task.id })
        assertEquals(listOf(3L), groups[2].items.map { it.task.id })
        assertEquals(listOf(4L), groups[3].items.map { it.task.id })
        assertEquals(listOf(5L), groups[4].items.map { it.task.id })
    }

    @Test
    fun `filters by query status and course and attaches course`() {
        val course = CourseEntity(id = 7, name = "Basis Data", color = 0xFF006C4C)
        val tasks = listOf(
            task(1, "Laporan Basis Data", at(12, 10, 12), courseId = 7, note = "Bab 3"),
            task(2, "Kuis", at(12, 10, 12), courseId = 7),
            task(3, "Laporan Selesai", at(12, 11, 12), isDone = true),
        )

        val result = buildTaskGroups(
            tasks = tasks,
            courses = listOf(course),
            query = "laporan",
            status = StatusFilter.ACTIVE,
            courseId = 7,
            now = now,
            zone = zone,
        )

        val items = result.flatMap { it.items }
        assertEquals(listOf(1L), items.map { it.task.id })
        assertEquals("Basis Data", items.single().course?.name)
    }

    @Test
    fun `sorts items in a group by nearest deadline`() {
        val tasks = listOf(
            task(1, deadline = at(12, 9, 21)),
            task(2, deadline = at(12, 9, 18)),
        )

        val groups = buildTaskGroups(
            tasks = tasks,
            courses = emptyList(),
            query = "",
            status = StatusFilter.ACTIVE,
            courseId = null,
            now = now,
            zone = zone,
        )

        assertEquals(listOf(2L, 1L), groups.single().items.map { it.task.id })
    }

    @Test
    fun `bucket falls back to week based on end of week`() {
        val sunday = LocalDate.of(2026, 12, 13)
        assertEquals(sunday, com.tugasku.app.util.TimeUtils.endOfWeek(LocalDate.of(2026, 12, 9)))
        assertTrue(sunday.isAfter(LocalDate.of(2026, 12, 9)))
    }

    @Test
    fun `week start sunday moves sunday deadline to later`() {
        val tasks = listOf(
            task(1, "Sabtu", at(12, 12, 12)),
            task(2, "Minggu", at(12, 13, 12)),
        )

        val mondayStart = buildTaskGroups(
            tasks = tasks,
            courses = emptyList(),
            query = "",
            status = StatusFilter.ALL,
            courseId = null,
            now = now,
            zone = zone,
            weekStart = 1,
        )
        val sundayStart = buildTaskGroups(
            tasks = tasks,
            courses = emptyList(),
            query = "",
            status = StatusFilter.ALL,
            courseId = null,
            now = now,
            zone = zone,
            weekStart = 7,
        )

        assertEquals(
            listOf(1L, 2L),
            mondayStart.first { it.bucket == TaskBucket.WEEK }.items.map { it.task.id },
        )
        assertEquals(
            listOf(1L),
            sundayStart.first { it.bucket == TaskBucket.WEEK }.items.map { it.task.id },
        )
        assertEquals(
            listOf(2L),
            sundayStart.first { it.bucket == TaskBucket.LATER }.items.map { it.task.id },
        )
    }
}
