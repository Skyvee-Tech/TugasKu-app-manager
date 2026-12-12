package com.tugasku.app.ui.update

import android.app.Application
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageInstaller
import android.os.Build
import androidx.core.content.ContextCompat
import com.tugasku.app.util.AppLog
import java.io.File

internal sealed interface InstallOutcome {
    data object UserAction : InstallOutcome
    data object Success : InstallOutcome
    data class Failure(val status: Int, val message: String?) : InstallOutcome
}

// APK disalin ke sesi PackageInstaller milik sistem. Pemasang tidak perlu membuka
// file/URI aplikasi, jadi izin baca FileProvider dan file cache yang terhapus di
// tengah proses tidak lagi bisa menggagalkan pemasangan.
internal class ApkInstaller(private val app: Application) {
    private val packageInstaller = app.packageManager.packageInstaller
    private val action = "${app.packageName}.update.INSTALL_RESULT"
    private var receiver: BroadcastReceiver? = null

    fun install(apk: File, onOutcome: (InstallOutcome) -> Unit): Boolean {
        unregister()
        val statusReceiver = object : BroadcastReceiver() {
            override fun onReceive(context: Context, intent: Intent) {
                val status = intent.getIntExtra(
                    PackageInstaller.EXTRA_STATUS,
                    PackageInstaller.STATUS_FAILURE,
                )
                when (status) {
                    PackageInstaller.STATUS_PENDING_USER_ACTION -> {
                        @Suppress("DEPRECATION")
                        val confirm = intent.getParcelableExtra<Intent>(Intent.EXTRA_INTENT)
                        if (confirm != null) {
                            val opened = runCatching {
                                app.startActivity(confirm.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                            }
                            if (opened.isFailure) {
                                onOutcome(
                                    InstallOutcome.Failure(status, opened.exceptionOrNull()?.message),
                                )
                                return
                            }
                        }
                        onOutcome(InstallOutcome.UserAction)
                    }
                    PackageInstaller.STATUS_SUCCESS -> {
                        unregister()
                        onOutcome(InstallOutcome.Success)
                    }
                    else -> {
                        val message = intent.getStringExtra(PackageInstaller.EXTRA_STATUS_MESSAGE)
                        unregister()
                        onOutcome(InstallOutcome.Failure(status, message))
                    }
                }
            }
        }
        receiver = statusReceiver
        val registered = runCatching {
            ContextCompat.registerReceiver(
                app,
                statusReceiver,
                IntentFilter(action),
                ContextCompat.RECEIVER_NOT_EXPORTED,
            )
        }.isSuccess
        if (!registered) {
            receiver = null
            return false
        }
        return try {
            val params = PackageInstaller.SessionParams(
                PackageInstaller.SessionParams.MODE_FULL_INSTALL,
            ).apply {
                setAppPackageName(app.packageName)
                setSize(apk.length())
            }
            val sessionId = packageInstaller.createSession(params)
            packageInstaller.openSession(sessionId).use { session ->
                session.openWrite("base.apk", 0, apk.length()).use { output ->
                    apk.inputStream().use { input -> input.copyTo(output) }
                    session.fsync(output)
                }
                session.commit(statusIntent().intentSender)
            }
            true
        } catch (e: Exception) {
            AppLog.log("UPDATE", "Sesi pemasangan gagal: ${e.message}")
            unregister()
            false
        }
    }

    fun cancel() = unregister()

    private fun unregister() {
        receiver?.let { runCatching { app.unregisterReceiver(it) } }
        receiver = null
    }

    private fun statusIntent(): PendingIntent {
        val intent = Intent(action).setPackage(app.packageName)
        var flags = PendingIntent.FLAG_UPDATE_CURRENT
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            flags = flags or PendingIntent.FLAG_MUTABLE
        }
        return PendingIntent.getBroadcast(app, 0, intent, flags)
    }
}
