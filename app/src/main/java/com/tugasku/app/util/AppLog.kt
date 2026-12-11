package com.tugasku.app.util

import android.content.Context
import com.tugasku.app.BuildConfig
import java.io.File
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

// Log teknis lokal. Tidak boleh berisi judul tugas, catatan, nama mata kuliah,
// dosen, atau data pribadi. Hanya jenis error, stack trace, versi, dan perangkat.
object AppLog {
    private const val FILE_NAME = "tugasku.log"
    private const val MAX_LINES = 500
    private val lock = Any()
    private var logFile: File? = null

    fun init(context: Context) {
        logFile = File(context.filesDir, FILE_NAME)
        val previous = Thread.getDefaultUncaughtExceptionHandler()
        Thread.setDefaultUncaughtExceptionHandler { thread, throwable ->
            log("CRASH", throwable.stackTraceToString())
            previous?.uncaughtException(thread, throwable)
        }
    }

    // Dipanggil dari coroutine IO saat aplikasi start, bukan di main thread.
    fun logStartup() {
        trim()
        log("APP", "Mulai ${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE})")
    }

    fun log(tag: String, message: String) {
        val file = logFile ?: return
        synchronized(lock) {
            runCatching {
                val stamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"))
                file.appendText("[$stamp] [$tag] ${message.take(4000)}\n")
            }
        }
    }

    fun read(): String {
        val file = logFile ?: return ""
        return runCatching { file.readText() }.getOrDefault("")
    }

    fun readSummary(maxLines: Int = 25): String =
        read().lineSequence().filter { it.isNotBlank() }.toList().takeLast(maxLines).joinToString("\n")

    fun exportToCache(context: Context): File {
        val dir = File(context.cacheDir, "feedback").apply { mkdirs() }
        val target = File(dir, "tugasku-log.txt")
        target.writeText(read())
        return target
    }

    private fun trim() {
        val file = logFile ?: return
        runCatching {
            if (!file.exists()) {
                file.createNewFile()
                return
            }
            val lines = file.readLines()
            if (lines.size > MAX_LINES) {
                file.writeText(lines.takeLast(MAX_LINES).joinToString("\n") + "\n")
            }
        }
    }
}
