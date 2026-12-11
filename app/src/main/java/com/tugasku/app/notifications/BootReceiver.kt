package com.tugasku.app.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.tugasku.app.TugasKuApp
import kotlinx.coroutines.launch

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action !in handledActions) return
        val app = context.applicationContext as TugasKuApp
        val pendingResult = goAsync()
        app.appScope.launch {
            try {
                app.repository.rescheduleAll()
                app.dailySummaryScheduler.scheduleNext()
            } finally {
                pendingResult.finish()
            }
        }
    }

    private companion object {
        val handledActions = setOf(
            Intent.ACTION_BOOT_COMPLETED,
            Intent.ACTION_TIME_CHANGED,
            Intent.ACTION_TIMEZONE_CHANGED,
            Intent.ACTION_MY_PACKAGE_REPLACED,
            "android.app.action.SCHEDULE_EXACT_ALARM_PERMISSION_STATE_CHANGED",
        )
    }
}
