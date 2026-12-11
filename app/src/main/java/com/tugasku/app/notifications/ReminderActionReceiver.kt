package com.tugasku.app.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.tugasku.app.TugasKuApp
import kotlinx.coroutines.launch

class ReminderActionReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val taskId = intent.getLongExtra(EXTRA_TASK_ID, -1)
        val reminderId = intent.getLongExtra(EXTRA_REMINDER_ID, -1)
        if (taskId <= 0) return

        val pendingResult = goAsync()
        val app = context.applicationContext as TugasKuApp
        app.appScope.launch {
            try {
                when (intent.action) {
                    ACTION_MARK_DONE -> app.repository.setDone(taskId, true)
                    ACTION_SNOOZE -> app.repository.snooze(taskId, reminderId)
                }
                NotificationHelper.cancel(context, taskId)
            } finally {
                pendingResult.finish()
            }
        }
    }
}
