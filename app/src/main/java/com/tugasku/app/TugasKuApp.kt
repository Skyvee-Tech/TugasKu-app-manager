package com.tugasku.app

import android.app.Application
import com.tom_roush.pdfbox.android.PDFBoxResourceLoader
import com.tugasku.app.data.AppDatabase
import com.tugasku.app.data.SettingsRepository
import com.tugasku.app.data.TaskRepository
import com.tugasku.app.data.update.UpdateChecker
import com.tugasku.app.data.update.UpdateClient
import com.tugasku.app.notifications.ClassReminderScheduler
import com.tugasku.app.notifications.DailySummaryScheduler
import com.tugasku.app.notifications.NotificationHelper
import com.tugasku.app.notifications.ReminderScheduler
import com.tugasku.app.util.AppLog
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class TugasKuApp : Application() {
    val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private val database by lazy { AppDatabase.build(this) }

    val settings by lazy { SettingsRepository(this) }

    val repository by lazy {
        TaskRepository(
            database = database,
            reminderScheduler = ReminderScheduler(this),
            classScheduler = ClassReminderScheduler(this),
            settings = settings,
        )
    }

    val dailySummaryScheduler by lazy { DailySummaryScheduler(this) }

    val updateClient by lazy { UpdateClient() }

    val updateChecker by lazy {
        UpdateChecker(
            client = updateClient,
            settings = settings,
            currentVersion = BuildConfig.VERSION_NAME,
        )
    }

    override fun onCreate() {
        super.onCreate()
        PDFBoxResourceLoader.init(this)
        AppLog.init(this)
        NotificationHelper.ensureChannels(this)
        appScope.launch {
            AppLog.logStartup()
            repository.rescheduleAll()
            dailySummaryScheduler.scheduleNext()
        }
    }
}
