package com.tugasku.app.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.tugasku.app.TugasKuApp
import kotlinx.coroutines.launch

class ReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val taskId = intent.getLongExtra(EXTRA_TASK_ID, -1)
        val reminderId = intent.getLongExtra(EXTRA_REMINDER_ID, -1)
        if (taskId <= 0 || reminderId <= 0) return

        val pendingResult = goAsync()
        val app = context.applicationContext as TugasKuApp
        app.appScope.launch {
            try {
                val reminder = app.repository.reminder(reminderId) ?: return@launch
                if (reminder.isFired) return@launch
                val task = app.repository.task(taskId) ?: return@launch
                if (task.isDone) return@launch
                app.repository.markReminderFired(reminderId)
                val courseName = task.courseId?.let { app.repository.course(it)?.name }
                NotificationHelper.show(context, task, reminderId, courseName)
            } finally {
                pendingResult.finish()
            }
        }
    }
}
