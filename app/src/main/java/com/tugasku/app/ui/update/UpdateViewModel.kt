package com.tugasku.app.ui.update

import android.app.Application
import android.content.pm.PackageInstaller
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tugasku.app.data.update.ApkDownloader
import com.tugasku.app.data.update.AppRelease
import com.tugasku.app.data.update.SignatureResult
import com.tugasku.app.data.update.UpdateCheckResult
import com.tugasku.app.data.update.UpdateChecker
import com.tugasku.app.data.update.UpdateClient
import com.tugasku.app.data.update.canInstallPackages
import com.tugasku.app.data.update.checkSignature
import com.tugasku.app.data.update.isReadableApk
import com.tugasku.app.data.update.parseSha256
import com.tugasku.app.data.update.sha256Of
import com.tugasku.app.util.AppLog
import java.io.File
import java.io.IOException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

enum class UpdateCheckStatus {
    Idle,
    Checking,
    UpToDate,
    UpdateAvailable,
    Failed,
}

sealed interface UpdateInstallState {
    data object None : UpdateInstallState
    data class Downloading(val downloaded: Long, val total: Long) : UpdateInstallState {
        val percent: Int?
            get() = if (total > 0) ((downloaded * 100) / total).toInt().coerceIn(0, 100) else null
    }
    data object Verifying : UpdateInstallState
    data object NeedsInstallPermission : UpdateInstallState
    data object Installing : UpdateInstallState
    data class Failed(val reason: UpdateFailure) : UpdateInstallState
}

enum class UpdateFailure {
    Network,
    Storage,
    Checksum,
    Corrupt,
    SignatureMismatch,
    Installer,
    InstallFailed,
}

data class UpdateUiState(
    val status: UpdateCheckStatus = UpdateCheckStatus.Idle,
    val release: AppRelease? = null,
    val showSheet: Boolean = false,
    val install: UpdateInstallState = UpdateInstallState.None,
)

class UpdateViewModel(
    private val app: Application,
    private val checker: UpdateChecker,
    private val client: UpdateClient,
) : ViewModel() {
    private val _uiState = MutableStateFlow(UpdateUiState())
    val uiState: StateFlow<UpdateUiState> = _uiState.asStateFlow()

    private val downloader = ApkDownloader()
    private val installer = ApkInstaller(app)
    // filesDir, bukan cacheDir: Android boleh menghapus cache saat penyimpanan menipis,
    // termasuk ketika pemasang sistem masih menyalin APK.
    private val updatesDir = File(app.filesDir, UPDATE_DIR)
    private var downloadJob: Job? = null
    private var pendingInstallFile: File? = null
    private var downloadAttempt = 0

    init {
        // Sisa unduhan dari proses sebelumnya tidak boleh menumpuk di cache.
        cleanupFiles()
        // Pemeriksaan otomatis saat aplikasi dibuka; UpdateChecker yang membatasi 24 jam.
        check(force = false)
    }

    fun checkNow() = check(force = true)

    fun startDownload() {
        val release = _uiState.value.release ?: return
        val apk = release.apk ?: return
        downloadJob?.cancel()
        cleanupFiles()
        pendingInstallFile = null
        _uiState.update {
            it.copy(install = UpdateInstallState.Downloading(0L, apk.size.coerceAtLeast(0L)))
        }
        downloadJob = viewModelScope.launch {
            val target = File(updatesDir, "${++downloadAttempt}-${safeApkName(apk.name)}")
            try {
                updatesDir.mkdirs()
                if (apk.size > 0 && updatesDir.usableSpace < apk.size + apk.size / 10) {
                    _uiState.update { it.copy(install = UpdateInstallState.Failed(UpdateFailure.Storage)) }
                    return@launch
                }
                val file = downloader.download(apk.downloadUrl, target, apk.size) { done, total ->
                    _uiState.update { state ->
                        if (state.install is UpdateInstallState.Downloading) {
                            state.copy(install = UpdateInstallState.Downloading(done, total))
                        } else {
                            state
                        }
                    }
                }
                _uiState.update { it.copy(install = UpdateInstallState.Verifying) }

                // Catat hash walau rilis tidak menyediakan checksum: kalau pemasangan
                // masih gagal, hash ini bisa dibandingkan dengan asset rilis asli.
                val downloadedHash = withContext(Dispatchers.IO) { sha256Of(file) }
                AppLog.log(
                    "UPDATE",
                    "APK terunduh ${file.length()} byte sha256=$downloadedHash",
                )

                val checksumAsset = release.checksum
                if (checksumAsset == null) {
                    AppLog.log("UPDATE", "Rilis tanpa checksum SHA-256, verifikasi dilewati")
                } else {
                    val checksumText = client.fetchChecksum(checksumAsset.downloadUrl)
                    if (checksumText == null) {
                        file.delete()
                        _uiState.update { it.copy(install = UpdateInstallState.Failed(UpdateFailure.Network)) }
                        return@launch
                    }
                    val expectedHash = parseSha256(checksumText)
                    if (expectedHash == null) {
                        file.delete()
                        _uiState.update { it.copy(install = UpdateInstallState.Failed(UpdateFailure.Checksum)) }
                        return@launch
                    }
                    if (!downloadedHash.equals(expectedHash, ignoreCase = true)) {
                        file.delete()
                        _uiState.update { it.copy(install = UpdateInstallState.Failed(UpdateFailure.Checksum)) }
                        return@launch
                    }
                }

                if (!withContext(Dispatchers.IO) { isReadableApk(app, file) }) {
                    AppLog.log("UPDATE", "APK tidak bisa dibaca setelah diunduh (${file.length()} byte)")
                    file.delete()
                    _uiState.update { it.copy(install = UpdateInstallState.Failed(UpdateFailure.Corrupt)) }
                    return@launch
                }

                when (withContext(Dispatchers.IO) { checkSignature(app, file) }) {
                    SignatureResult.Mismatch -> {
                        file.delete()
                        _uiState.update { it.copy(install = UpdateInstallState.Failed(UpdateFailure.SignatureMismatch)) }
                    }
                    SignatureResult.Match, SignatureResult.Unavailable -> {
                        pendingInstallFile = file
                        if (canInstallPackages(app)) {
                            requestInstall(file)
                        } else {
                            _uiState.update { it.copy(install = UpdateInstallState.NeedsInstallPermission) }
                        }
                    }
                }
            } catch (e: CancellationException) {
                target.delete()
                throw e
            } catch (e: Exception) {
                target.delete()
                AppLog.log("UPDATE", "Unduhan pembaruan gagal: ${e.message}")
                val reason = if (isStorageError(e)) UpdateFailure.Storage else UpdateFailure.Network
                _uiState.update { state ->
                    if (state.install is UpdateInstallState.Downloading || state.install is UpdateInstallState.Verifying) {
                        state.copy(install = UpdateInstallState.Failed(reason))
                    } else {
                        state
                    }
                }
            }
        }
    }

    fun retryDownload() = startDownload()

    fun cancelDownload() {
        downloadJob?.cancel()
        downloadJob = null
        cleanupFiles()
        _uiState.update { it.copy(install = UpdateInstallState.None) }
    }

    // Dipanggil setiap aplikasi kembali ke depan. Kalau izin baru diberikan,
    // lanjutkan pemasangan tanpa perlu menekan tombol lagi.
    fun onResumed() {
        if (_uiState.value.install != UpdateInstallState.NeedsInstallPermission) return
        if (!canInstallPackages(app)) return
        val file = pendingInstallFile ?: return
        requestInstall(file)
    }

    fun dismissSheet() {
        // Jangan hapus APK saat pemasang sistem sedang memakainya.
        if (_uiState.value.install == UpdateInstallState.Installing) return
        downloadJob?.cancel()
        downloadJob = null
        pendingInstallFile?.delete()
        pendingInstallFile = null
        cleanupFiles()
        _uiState.update { it.copy(showSheet = false, install = UpdateInstallState.None) }
    }

    private fun requestInstall(file: File) {
        pendingInstallFile = file
        _uiState.update { it.copy(install = UpdateInstallState.Installing) }
        viewModelScope.launch(Dispatchers.IO) {
            val started = installer.install(file) { outcome ->
                handleInstallOutcome(file, outcome)
            }
            if (!started) {
                handleInstallOutcome(file, InstallOutcome.Failure(PackageInstaller.STATUS_FAILURE, null))
            }
        }
    }

    private fun handleInstallOutcome(file: File, outcome: InstallOutcome) {
        when (outcome) {
            InstallOutcome.UserAction -> Unit
            InstallOutcome.Success -> {
                pendingInstallFile = null
                _uiState.update { it.copy(install = UpdateInstallState.None, showSheet = false) }
                scheduleDelete(file)
            }
            is InstallOutcome.Failure -> {
                AppLog.log(
                    "UPDATE",
                    "Pemasangan gagal: status=${outcome.status} ${outcome.message.orEmpty()}",
                )
                val reason = if (outcome.status == PackageInstaller.STATUS_FAILURE_STORAGE) {
                    UpdateFailure.Storage
                } else {
                    UpdateFailure.InstallFailed
                }
                _uiState.update { it.copy(install = UpdateInstallState.Failed(reason)) }
            }
        }
    }

    private fun scheduleDelete(file: File) {
        viewModelScope.launch {
            delay(INSTALL_FILE_GRACE_MS)
            file.delete()
        }
    }

    private fun check(force: Boolean) {
        if (_uiState.value.status == UpdateCheckStatus.Checking) return
        downloadJob?.cancel()
        downloadJob = null
        cleanupFiles()
        pendingInstallFile = null
        _uiState.update { it.copy(status = UpdateCheckStatus.Checking, install = UpdateInstallState.None) }
        viewModelScope.launch {
            val result = try {
                checker.check(force)
            } catch (e: Exception) {
                UpdateCheckResult.Failed
            }
            _uiState.update { state ->
                when (result) {
                    is UpdateCheckResult.Available -> state.copy(
                        status = UpdateCheckStatus.UpdateAvailable,
                        release = result.release,
                        showSheet = true,
                        install = UpdateInstallState.None,
                    )
                    UpdateCheckResult.UpToDate -> state.copy(
                        status = UpdateCheckStatus.UpToDate,
                        release = null,
                        showSheet = false,
                        install = UpdateInstallState.None,
                    )
                    UpdateCheckResult.Failed -> state.copy(
                        status = UpdateCheckStatus.Failed,
                        release = null,
                        showSheet = false,
                        install = UpdateInstallState.None,
                    )
                    UpdateCheckResult.Throttled -> state.copy(status = UpdateCheckStatus.Idle)
                }
            }
        }
    }

    override fun onCleared() {
        downloadJob?.cancel()
        installer.cancel()
    }

    private fun cleanupFiles() {
        runCatching { updatesDir.listFiles()?.forEach { it.delete() } }
    }

    private fun safeApkName(name: String): String {
        val base = name.substringAfterLast('/').substringAfterLast('\\')
        return if (base.endsWith(".apk", ignoreCase = true)) base else "update.apk"
    }

    private fun isStorageError(e: Exception): Boolean {
        if (e !is IOException) return false
        val text = e.message.orEmpty()
        return text.contains("ENOSPC", ignoreCase = true) ||
            text.contains("No space", ignoreCase = true) ||
            text.contains("space left", ignoreCase = true)
    }

    private companion object {
        const val UPDATE_DIR = "updates"
        const val INSTALL_FILE_GRACE_MS = 2 * 60 * 1000L
    }
}
