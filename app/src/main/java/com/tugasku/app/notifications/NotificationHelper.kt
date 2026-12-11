package com.tugasku.app.notifications

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.tugasku.app.MainActivity
import com.tugasku.app.R
import com.tugasku.app.data.ClassScheduleEntity
import com.tugasku.app.data.TaskEntity
import com.tugasku.app.util.TimeUtils

object NotificationHelper {
    private const val CLASS_NOTIFICATION_BASE = 100_000
    private const val SUMMARY_NOTIFICATION_ID = 900_001

    private fun canPost(context: Context): Boolean {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) !=
            PackageManager.PERMISSION_GRANTED
        ) {
            return false
        }
        return NotificationManagerCompat.from(context).areNotificationsEnabled()
    }

    fun ensureChannels(context: Context) {
        val manager = context.getSystemService(NotificationManager::class.java)
        manager.createNotificationChannel(
            NotificationChannel(
                NOTIFICATION_CHANNEL_TASK,
                "Pengingat tugas",
                NotificationManager.IMPORTANCE_HIGH,
            ).apply {
                description = "Notifikasi sebelum deadline tugas"
                enableVibration(true)
            },
        )
        manager.createNotificationChannel(
            NotificationChannel(
                NOTIFICATION_CHANNEL_CLASS,
                "Pengingat kuliah",
                NotificationManager.IMPORTANCE_HIGH,
            ).apply {
                description = "Notifikasi sebelum kelas dimulai"
                enableVibration(true)
            },
        )
        manager.createNotificationChannel(
            NotificationChannel(
                NOTIFICATION_CHANNEL_SUMMARY,
                "Ringkasan harian",
                NotificationManager.IMPORTANCE_DEFAULT,
            ).apply {
                description = "Ringkasan tugas dan kuliah setiap pagi"
            },
        )
    }

    fun show(
        context: Context,
        task: TaskEntity,
        reminderId: Long,
        courseName: String?,
    ) {
        if (!canPost(context)) return
        ensureChannels(context)

        val contentIntent = PendingIntent.getActivity(
            context,
            task.id.toInt(),
            Intent(context, MainActivity::class.java).apply {
                putExtra(EXTRA_TASK_ID, task.id)
                flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        fun actionIntent(action: String): PendingIntent = PendingIntent.getBroadcast(
            context,
            task.id.toInt() * 31 + action.hashCode(),
            Intent(context, ReminderActionReceiver::class.java).apply {
                this.action = action
                putExtra(EXTRA_TASK_ID, task.id)
                putExtra(EXTRA_REMINDER_ID, reminderId)
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        val detail = buildString {
            append("Deadline ")
            append(TimeUtils.formatDateTime(task.deadline))
            if (!courseName.isNullOrBlank()) {
                append(" • ")
                append(courseName)
            }
        }
        val notification = NotificationCompat.Builder(context, NOTIFICATION_CHANNEL_TASK)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(task.title)
            .setContentText(detail)
            .setStyle(
                NotificationCompat.BigTextStyle().bigText(
                    if (task.note.isBlank()) detail else "$detail\n${task.note}",
                ),
            )
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setVisibility(NotificationCompat.VISIBILITY_PRIVATE)
            .setAutoCancel(true)
            .setContentIntent(contentIntent)
            .addAction(0, "Tandai selesai", actionIntent(ACTION_MARK_DONE))
            .addAction(0, "Tunda 1 jam", actionIntent(ACTION_SNOOZE))
            .build()

        try {
            NotificationManagerCompat.from(context).notify(task.id.toInt(), notification)
        } catch (_: SecurityException) {
            // Permission can be revoked between the check and notify().
        }
    }

    fun showClass(
        context: Context,
        schedule: ClassScheduleEntity,
        courseName: String,
        date: String,
    ) {
        if (!canPost(context)) return
        ensureChannels(context)

        val contentIntent = PendingIntent.getActivity(
            context,
            CLASS_NOTIFICATION_BASE + schedule.id.toInt(),
            Intent(context, MainActivity::class.java).apply {
                putExtra(EXTRA_ROUTE, ROUTE_JADWAL)
                flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        fun actionIntent(action: String): PendingIntent = PendingIntent.getBroadcast(
            context,
            CLASS_NOTIFICATION_BASE + schedule.id.toInt() * 31 + action.hashCode(),
            Intent(context, ClassActionReceiver::class.java).apply {
                this.action = action
                putExtra(EXTRA_SCHEDULE_ID, schedule.id)
                putExtra(EXTRA_CLASS_DATE, date)
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        val time = formatMinutes(schedule.startMinutes)
        val end = formatMinutes(schedule.endMinutes)
        val title = if (schedule.remindMinutes > 0) {
            "Kuliah ${schedule.remindMinutes} menit lagi"
        } else {
            "Kuliah segera dimulai"
        }
        val detail = buildString {
            append(courseName)
            append(" • ")
            append(time)
            append("-")
            append(end)
            if (schedule.room.isNotBlank()) {
                append(" • ")
                append(schedule.room)
            }
        }
        val notification = NotificationCompat.Builder(context, NOTIFICATION_CHANNEL_CLASS)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(title)
            .setContentText(detail)
            .setStyle(NotificationCompat.BigTextStyle().bigText(detail))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setVisibility(NotificationCompat.VISIBILITY_PRIVATE)
            .setAutoCancel(true)
            .setContentIntent(contentIntent)
            .addAction(0, "Masuk", actionIntent(ACTION_CLASS_MASUK))
            .addAction(0, "Online", actionIntent(ACTION_CLASS_ONLINE))
            .addAction(0, "Sakit", actionIntent(ACTION_CLASS_SAKIT))
            .build()

        try {
            NotificationManagerCompat.from(context)
                .notify(CLASS_NOTIFICATION_BASE + schedule.id.toInt(), notification)
        } catch (_: SecurityException) {
            // Permission can be revoked between the check and notify().
        }
    }

    fun showDailySummary(context: Context, taskCount: Int, classCount: Int) {
        if (!canPost(context)) return
        ensureChannels(context)
        val contentIntent = PendingIntent.getActivity(
            context,
            SUMMARY_NOTIFICATION_ID,
            Intent(context, MainActivity::class.java).apply {
                putExtra(EXTRA_ROUTE, "tasks")
                flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        val detail = "$taskCount tugas • $classCount kelas hari ini"
        val notification = NotificationCompat.Builder(context, NOTIFICATION_CHANNEL_SUMMARY)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle("Ringkasan pagi")
            .setContentText(detail)
            .setStyle(NotificationCompat.BigTextStyle().bigText(detail))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .setContentIntent(contentIntent)
            .build()
        try {
            NotificationManagerCompat.from(context).notify(SUMMARY_NOTIFICATION_ID, notification)
        } catch (_: SecurityException) {
            // Permission can be revoked between the check and notify().
        }
    }

    fun cancel(context: Context, taskId: Long) {
        NotificationManagerCompat.from(context).cancel(taskId.toInt())
    }

    fun cancelClass(context: Context, scheduleId: Long) {
        NotificationManagerCompat.from(context).cancel(CLASS_NOTIFICATION_BASE + scheduleId.toInt())
    }

    private fun formatMinutes(minutes: Int): String =
        String.format(java.util.Locale.getDefault(), "%02d:%02d", minutes / 60, minutes % 60)
}
