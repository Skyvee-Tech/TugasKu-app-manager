package com.tugasku.app.data.update

import java.io.File
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import java.security.MessageDigest
import kotlin.coroutines.coroutineContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext

class ApkDownloader {
    // Redirect GitHub release ke CDN tetap diikuti. File sementara dihapus kalau gagal/batal.
    suspend fun download(
        url: String,
        target: File,
        expectedBytes: Long,
        onProgress: (downloaded: Long, total: Long) -> Unit,
    ): File = withContext(Dispatchers.IO) {
        var connection: HttpURLConnection? = null
        try {
            connection = (URL(url).openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = UPDATE_TIMEOUT_MS
                readTimeout = UPDATE_TIMEOUT_MS
                instanceFollowRedirects = true
                setRequestProperty("User-Agent", "TugasKu")
            }
            val opened = connection
            if (opened.responseCode !in 200..299) throw IOException("HTTP ${opened.responseCode}")
            val total = opened.contentLengthLong.takeIf { it > 0 } ?: expectedBytes
            target.parentFile?.mkdirs()
            opened.inputStream.use { input ->
                target.outputStream().use { output ->
                    val buffer = ByteArray(64 * 1024)
                    var downloaded = 0L
                    var lastReported = 0L
                    while (true) {
                        coroutineContext.ensureActive()
                        val read = input.read(buffer)
                        if (read < 0) break
                        output.write(buffer, 0, read)
                        downloaded += read
                        if (downloaded - lastReported >= PROGRESS_STEP_BYTES || (total > 0 && downloaded >= total)) {
                            lastReported = downloaded
                            onProgress(downloaded, total)
                        }
                    }
                    if (downloaded <= 0L) throw IOException("File kosong")
                    // Info rilis GitHub memuat ukuran persis; file yang tidak sama berarti
                    // unduhan terpotong/diintersepsi dan tidak boleh diserahkan ke installer.
                    if (expectedBytes > 0 && downloaded != expectedBytes) {
                        throw IOException("Ukuran file tidak sesuai: $downloaded/$expectedBytes")
                    }
                    output.flush()
                    onProgress(downloaded, total)
                }
            }
            target
        } catch (e: Exception) {
            target.delete()
            throw e
        } finally {
            connection?.disconnect()
        }
    }

    private companion object {
        const val PROGRESS_STEP_BYTES = 256L * 1024L
    }
}

internal fun sha256Of(file: File): String {
    val digest = MessageDigest.getInstance("SHA-256")
    file.inputStream().use { input ->
        val buffer = ByteArray(64 * 1024)
        while (true) {
            val read = input.read(buffer)
            if (read < 0) break
            digest.update(buffer, 0, read)
        }
    }
    return digest.digest().joinToString("") { "%02x".format(it.toInt() and 0xFF) }
}

private val sha256Regex = Regex("\\b[0-9a-fA-F]{64}\\b")

// File .sha256 biasanya berisi "<hash>  <nama-file>". Ambil hash-nya saja.
internal fun parseSha256(text: String): String? =
    sha256Regex.find(text)?.value?.lowercase()
