package com.tugasku.app.data.update

import com.tugasku.app.data.SettingsRepository
import kotlinx.coroutines.flow.first

sealed interface UpdateCheckResult {
    data class Available(val release: AppRelease) : UpdateCheckResult
    data object UpToDate : UpdateCheckResult
    data object Failed : UpdateCheckResult
    data object Throttled : UpdateCheckResult
}

class UpdateChecker(
    private val client: UpdateClient,
    private val settings: SettingsRepository,
    private val currentVersion: String,
    private val now: () -> Long = System::currentTimeMillis,
) {
    suspend fun check(force: Boolean): UpdateCheckResult {
        val nowMs = now()
        val lastCheck = settings.lastUpdateCheck.first()
        val elapsed = nowMs - lastCheck
        if (!force && elapsed in 0 until UPDATE_CHECK_INTERVAL_MS) {
            return UpdateCheckResult.Throttled
        }

        // Catat percobaan, termasuk yang gagal, agar pemeriksaan otomatis tidak
        // mencoba terus saat HP sedang offline.
        settings.setLastUpdateCheck(nowMs)

        val release = try {
            client.fetchLatest()
        } catch (e: Exception) {
            null
        } ?: return UpdateCheckResult.Failed

        settings.setLastSuccessfulCheck(nowMs)

        // Rilis tanpa asset APK tidak bisa dipasang, jadi jangan ditawarkan.
        if (release.apk == null) return UpdateCheckResult.UpToDate

        return if (isNewerVersion(release.version, currentVersion)) {
            UpdateCheckResult.Available(release)
        } else {
            UpdateCheckResult.UpToDate
        }
    }
}
