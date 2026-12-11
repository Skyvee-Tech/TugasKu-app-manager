package com.tugasku.app.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.tugasku.app.TugasKuApp
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class ClassReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val scheduleId = intent.getLongExtra(EXTRA_SCHEDULE_ID, -1)
        val date = intent.getStringExtra(EXTRA_CLASS_DATE) ?: return
        if (scheduleId <= 0) return

        val app = context.applicationContext as TugasKuApp
        val pendingResult = goAsync()
        app.appScope.launch {
            try {
                if (!app.settings.classReminders.first()) return@launch
                val schedule = app.repository.schedule(scheduleId) ?: return@launch
                val course = app.repository.course(schedule.courseId) ?: return@launch
                val status = app.repository.classStatus(scheduleId, date)
                // Status masuk/online menutup pengingat. Sakit/Kosong/Libur
                // menutup hanya jika pengaturan "matikan pengingat" aktif.
                if (!app.repository.shouldSuppressForStatus(status?.status)) {
                    NotificationHelper.showClass(context, schedule, course.name, date)
                }
                app.repository.rescheduleClassReminder(scheduleId)
            } finally {
                pendingResult.finish()
            }
        }
    }
}
