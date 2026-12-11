package com.tugasku.app.util

import java.time.DayOfWeek
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

const val MINUTE_MS = 60_000L
const val HOUR_MS = 60 * MINUTE_MS
const val DAY_MS = 24 * HOUR_MS

private val locale = Locale.forLanguageTag("id-ID")
private val dateTimeFormatter = DateTimeFormatter.ofPattern("d MMM yyyy, HH:mm", locale)
private val dateFormatter = DateTimeFormatter.ofPattern("d MMM yyyy", locale)
private val shortFormatter = DateTimeFormatter.ofPattern("EEE, d MMM • HH:mm", locale)
private val timeFormatter = DateTimeFormatter.ofPattern("HH:mm", locale)

object TimeUtils {
    fun formatDateTime(millis: Long): String =
        Instant.ofEpochMilli(millis).atZone(ZoneId.systemDefault()).format(dateTimeFormatter)

    fun formatDate(millis: Long): String =
        Instant.ofEpochMilli(millis).atZone(ZoneId.systemDefault()).format(dateFormatter)

    fun formatTime(millis: Long): String =
        Instant.ofEpochMilli(millis).atZone(ZoneId.systemDefault()).format(timeFormatter)

    fun formatShort(millis: Long): String =
        Instant.ofEpochMilli(millis).atZone(ZoneId.systemDefault()).format(shortFormatter)

    fun relativeLabel(deadline: Long, now: Long): String {
        val diff = deadline - now
        return if (diff >= 0) {
            when {
                diff < MINUTE_MS -> "Sebentar lagi"
                diff < HOUR_MS -> "${diff / MINUTE_MS} menit lagi"
                diff < DAY_MS -> "${diff / HOUR_MS} jam lagi"
                diff < 7 * DAY_MS -> "${diff / DAY_MS} hari lagi"
                else -> formatShort(deadline)
            }
        } else {
            val late = -diff
            when {
                late < MINUTE_MS -> "Baru terlambat"
                late < HOUR_MS -> "Terlambat ${late / MINUTE_MS} menit"
                late < DAY_MS -> "Terlambat ${late / HOUR_MS} jam"
                late < 7 * DAY_MS -> "Terlambat ${late / DAY_MS} hari"
                else -> "Terlambat sejak ${formatDate(deadline)}"
            }
        }
    }

    fun defaultDeadline(now: Long = System.currentTimeMillis(), zone: ZoneId = ZoneId.systemDefault()): Long {
        val tomorrow = Instant.ofEpochMilli(now).atZone(zone).toLocalDate().plusDays(1)
        return tomorrow.atTime(23, 59).atZone(zone).toInstant().toEpochMilli()
    }

    fun startOfDay(date: LocalDate, zone: ZoneId = ZoneId.systemDefault()): Long =
        date.atStartOfDay(zone).toInstant().toEpochMilli()

    fun endOfWeek(date: LocalDate): LocalDate =
        date.with(DayOfWeek.SUNDAY)

    fun endOfWeek(date: LocalDate, weekStart: Int): LocalDate {
        val endDay = if (weekStart == 7) DayOfWeek.SATURDAY else DayOfWeek.SUNDAY
        return date.with(java.time.temporal.TemporalAdjusters.nextOrSame(endDay))
    }

    fun startOfWeek(date: LocalDate, weekStart: Int): LocalDate {
        val startDay = if (weekStart == 7) DayOfWeek.SUNDAY else DayOfWeek.MONDAY
        return date.with(java.time.temporal.TemporalAdjusters.previousOrSame(startDay))
    }

    fun toLocalDate(millis: Long, zone: ZoneId = ZoneId.systemDefault()): LocalDate =
        Instant.ofEpochMilli(millis).atZone(zone).toLocalDate()

    fun toLocalDateTime(millis: Long, zone: ZoneId = ZoneId.systemDefault()): LocalDateTime =
        Instant.ofEpochMilli(millis).atZone(zone).toLocalDateTime()

    fun atDateAndTime(dateMillis: Long, hour: Int, minute: Int, zone: ZoneId = ZoneId.systemDefault()): Long {
        val date = toLocalDate(dateMillis, zone)
        return date.atTime(hour, minute).atZone(zone).toInstant().toEpochMilli()
    }

    fun offsetLabel(offset: Long): String = when (offset) {
        DAY_MS -> "H-1"
        2 * HOUR_MS -> "2 jam sebelum"
        HOUR_MS -> "1 jam sebelum"
        MINUTE_MS * 30 -> "30 menit sebelum"
        0L -> "Saat deadline"
        else -> "${offset / HOUR_MS} jam sebelum"
    }
}
