package com.tugasku.app.ui.schedule

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class KrsImportModelsTest {
    private fun course(
        id: Long,
        name: String,
        schedules: List<KrsDraftSchedule>,
    ) = KrsDraftCourse(id = id, name = name, sks = 3, section = "A", schedules = schedules)

    private fun schedule(
        id: Long,
        weekday: Int = 2,
        start: Int = 7 * 60 + 50,
        end: Int = 9 * 60 + 30,
    ) = KrsDraftSchedule(id, weekday, start, end, room = "GPT 3.07")

    @Test
    fun `marks existing and repeated schedules as duplicate`() {
        val rows = listOf(
            course(1, "Fuzzy Logic", listOf(schedule(10))),
            course(2, "fuzzy logic ", listOf(schedule(11))),
        )
        val existing = mapOf("fuzzy logic" to 99L)
        val existingKeys = setOf(scheduleKey("Fuzzy Logic", 2, 7 * 60 + 50))

        val marked = markDuplicates(rows, existing, existingKeys)

        assertEquals(99L, marked[0].existingCourseId)
        assertEquals(99L, marked[1].existingCourseId)
        assertTrue(marked[0].schedules.single().duplicate)
        assertTrue(marked[1].schedules.single().duplicate)
    }

    @Test
    fun `different time is not duplicate`() {
        val rows = listOf(
            course(1, "Basis Data", listOf(schedule(10, weekday = 2, start = 13 * 60 + 20, end = 15 * 60 + 50))),
        )
        val marked = markDuplicates(rows, mapOf("basis data" to 5L), emptySet())

        assertFalse(marked.single().schedules.single().duplicate)
        assertEquals(5L, marked.single().existingCourseId)
    }

    @Test
    fun `same course day and start is duplicate even if end differs`() {
        val rows = listOf(
            course(1, "Basis Data", listOf(schedule(10, start = 13 * 60 + 20, end = 15 * 60 + 50))),
        )
        val existingKeys = setOf(scheduleKey("basis data", 2, 13 * 60 + 20))

        val marked = markDuplicates(rows, mapOf("basis data" to 5L), existingKeys)

        assertTrue(marked.single().schedules.single().duplicate)
    }

    @Test
    fun `duplicates are skipped unless forced`() {
        val rows = listOf(
            course(1, "Basis Data", listOf(schedule(10).copy(duplicate = true, force = false))),
            course(2, "Logika", listOf(schedule(11).copy(duplicate = true, force = true))),
        )

        val saveable = saveableSchedules(rows)

        assertEquals(1, saveable.size)
        assertEquals("Logika", saveable.single().first.name)
    }

    @Test
    fun `invalid time and blank name are not saved`() {
        val rows = listOf(
            course(1, "Sistem Operasi", listOf(schedule(10, start = 10 * 60, end = 9 * 60))),
            course(2, "  ", listOf(schedule(11))),
            course(3, "Jaringan", listOf(schedule(12, weekday = 8))),
        )

        assertTrue(saveableSchedules(rows).isEmpty())
    }
}
