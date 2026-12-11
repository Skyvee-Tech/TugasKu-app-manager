package com.tugasku.app.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.tugasku.app.TugasKuApp
import com.tugasku.app.data.CLASS_MASUK
import com.tugasku.app.data.CLASS_ONLINE
import com.tugasku.app.data.CLASS_SAKIT
import java.time.LocalDate
import kotlinx.coroutines.launch

class ClassActionReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val scheduleId = intent.getLongExtra(EXTRA_SCHEDULE_ID, -1)
        if (scheduleId <= 0) return
        val status = when (intent.action) {
            ACTION_CLASS_MASUK -> CLASS_MASUK
            ACTION_CLASS_ONLINE -> CLASS_ONLINE
            ACTION_CLASS_SAKIT -> CLASS_SAKIT
            else -> return
        }
        val date = intent.getStringExtra(EXTRA_CLASS_DATE) ?: LocalDate.now().toString()

        val app = context.applicationContext as TugasKuApp
        val pendingResult = goAsync()
        app.appScope.launch {
            try {
                app.repository.setClassStatus(scheduleId, date, status)
                NotificationHelper.cancelClass(context, scheduleId)
            } finally {
                pendingResult.finish()
            }
        }
    }
}
