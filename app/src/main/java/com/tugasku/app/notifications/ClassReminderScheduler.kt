package com.tugasku.app.notifications

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import com.tugasku.app.data.ClassScheduleEntity
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

class ClassReminderScheduler(private val context: Context) {
    private val alarmManager = context.getSystemService(AlarmManager::class.java)

    data class Occurrence(val triggerAt: Long, val date: LocalDate)

    fun schedule(schedule: ClassScheduleEntity, fromMillis: Long = System.currentTimeMillis()) {
        val occurrence = nextOccurrence(schedule, fromMillis) ?: return
        val pendingIntent = pendingIntent(schedule.id, occurrence.date.toString())
        try {
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S || alarmManager.canScheduleExactAlarms()) {
                alarmManager.setExactAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    occurrence.triggerAt,
                    pendingIntent,
                )
            } else {
                alarmManager.setAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    occurrence.triggerAt,
                    pendingIntent,
                )
            }
        } catch (_: SecurityException) {
            alarmManager.setAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                occurrence.triggerAt,
                pendingIntent,
            )
        }
    }

    fun cancel(scheduleId: Long) {
        alarmManager.cancel(pendingIntent(scheduleId, LocalDate.now().toString()))
    }

    fun cancelNotification(scheduleId: Long) {
        NotificationHelper.cancelClass(context, scheduleId)
    }

    fun nextOccurrence(
        schedule: ClassScheduleEntity,
        fromMillis: Long = System.currentTimeMillis(),
        remindMinutes: Int = schedule.remindMinutes,
    ): Occurrence? {
        val zone = ZoneId.systemDefault()
        val from = Instant.ofEpochMilli(fromMillis).atZone(zone)
        val today = from.toLocalDate()
        for (offset in 0..7L) {
            val date = today.plusDays(offset)
            if (date.dayOfWeek.value != schedule.weekday) continue
            val start = date.atTime(schedule.startMinutes / 60, schedule.startMinutes % 60)
                .atZone(zone)
            val trigger = start.minusMinutes(remindMinutes.toLong()).toInstant().toEpochMilli()
            if (trigger > fromMillis) {
                return Occurrence(trigger, date)
            }
        }
        return null
    }

    private fun pendingIntent(scheduleId: Long, date: String): PendingIntent {
        val intent = Intent(context, ClassReminderReceiver::class.java)
            .putExtra(EXTRA_SCHEDULE_ID, scheduleId)
            .putExtra(EXTRA_CLASS_DATE, date)
        return PendingIntent.getBroadcast(
            context,
            scheduleId.toInt(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
    }
}
