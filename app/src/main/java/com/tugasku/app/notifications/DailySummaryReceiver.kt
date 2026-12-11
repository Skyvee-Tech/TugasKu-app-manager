package com.tugasku.app.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.tugasku.app.TugasKuApp
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class DailySummaryReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val app = context.applicationContext as TugasKuApp
        val pendingResult = goAsync()
        app.appScope.launch {
            try {
                if (app.settings.dailySummary.first()) {
                    val (tasks, classes) = app.repository.todayCounts()
                    NotificationHelper.showDailySummary(context, tasks, classes)
                }
                app.dailySummaryScheduler.scheduleNext()
            } finally {
                pendingResult.finish()
            }
        }
    }
}
