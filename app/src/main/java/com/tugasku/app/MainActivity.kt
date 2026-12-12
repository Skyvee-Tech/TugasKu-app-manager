package com.tugasku.app

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import com.tugasku.app.notifications.EXTRA_ROUTE
import com.tugasku.app.notifications.EXTRA_TASK_ID
import com.tugasku.app.ui.TugasKuRoot

class MainActivity : ComponentActivity() {
    private var pendingTaskId by mutableStateOf<Long?>(null)
    private var pendingRoute by mutableStateOf<String?>(null)
    private var contentReady = false

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen().setKeepOnScreenCondition { !contentReady }
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        pendingTaskId = intent.taskId()
        pendingRoute = intent.route()
        setContent {
            TugasKuRoot(
                initialTaskId = pendingTaskId,
                initialRoute = pendingRoute,
                onIntentHandled = {
                    pendingTaskId = null
                    pendingRoute = null
                    intent.removeExtra(EXTRA_TASK_ID)
                    intent.removeExtra(EXTRA_ROUTE)
                },
                onReady = { contentReady = true },
            )
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        pendingTaskId = intent.taskId()
        pendingRoute = intent.route()
    }
}

private fun Intent?.taskId(): Long? =
    this?.getLongExtra(EXTRA_TASK_ID, -1L)?.takeIf { it > 0 }

private fun Intent?.route(): String? = this?.getStringExtra(EXTRA_ROUTE)
