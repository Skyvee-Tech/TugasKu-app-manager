package com.tugasku.app.util

import java.time.LocalDateTime
import java.time.ZoneId
import org.junit.Assert.assertEquals
import org.junit.Test

class TimeUtilsTest {
    private val zone = ZoneId.of("Asia/Jakarta")
    private val now = LocalDateTime.of(2026, 12, 9, 10, 0).atZone(zone).toInstant().toEpochMilli()

    @Test
    fun `relative labels for upcoming and overdue`() {
        assertEquals("2 jam lagi", TimeUtils.relativeLabel(now + 2 * HOUR_MS, now))
        assertEquals("30 menit lagi", TimeUtils.relativeLabel(now + 30 * MINUTE_MS, now))
        assertEquals("Terlambat 1 jam", TimeUtils.relativeLabel(now - HOUR_MS, now))
        assertEquals("Terlambat 2 hari", TimeUtils.relativeLabel(now - 2 * DAY_MS, now))
    }

    @Test
    fun `default deadline is tomorrow at 2359 local time`() {
        val deadline = TimeUtils.defaultDeadline(now, zone)
        assertEquals(
            LocalDateTime.of(2026, 12, 10, 23, 59),
            TimeUtils.toLocalDateTime(deadline, zone),
        )
    }

    @Test
    fun `reminder offset labels`() {
        assertEquals("H-1", TimeUtils.offsetLabel(DAY_MS))
        assertEquals("2 jam sebelum", TimeUtils.offsetLabel(2 * HOUR_MS))
        assertEquals("30 menit sebelum", TimeUtils.offsetLabel(30 * MINUTE_MS))
        assertEquals("Saat deadline", TimeUtils.offsetLabel(0L))
    }
}
