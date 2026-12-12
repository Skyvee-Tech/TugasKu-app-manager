package com.tugasku.app.data.update

import java.util.Locale

data class ApkAsset(
    val name: String,
    val size: Long,
    val downloadUrl: String,
)

data class AppRelease(
    val version: String,
    val notes: String,
    val apk: ApkAsset?,
    val checksum: ApkAsset? = null,
)

// "v0.3.0", "V0.3.0", dan "0.3.0" dibaca sama. Bagian yang hilang dianggap 0.
internal fun normalizedVersion(raw: String): String? =
    versionParts(raw)?.joinToString(".")

internal fun isNewerVersion(remoteTag: String, currentVersion: String): Boolean {
    val remote = versionParts(remoteTag) ?: return false
    val current = versionParts(currentVersion) ?: return false
    for (index in remote.indices) {
        if (remote[index] != current[index]) return remote[index] > current[index]
    }
    return false
}

private fun versionParts(raw: String): List<Int>? {
    val clean = raw.trim().replaceFirst(Regex("^[vV]"), "")
    if (clean.isBlank()) return null
    val pieces = clean.split('.', '-', '+')
    val major = pieces.getOrNull(0)?.toIntOrNull() ?: return null
    val minor = pieces.getOrNull(1)?.toIntOrNull() ?: 0
    val patch = pieces.getOrNull(2)?.toIntOrNull() ?: 0
    return listOf(major, minor, patch)
}

// Catatan rilis GitHub biasanya markdown. Tampilkan sebagai teks biasa yang rapi.
internal fun plainReleaseNotes(markdown: String): String {
    val cleaned = markdown.replace("\r\n", "\n").lines().joinToString("\n") { raw ->
        var line = raw.trimEnd()
        line = line.replace(Regex("^\\s{0,3}#{1,6}\\s*"), "")
        line = line.replace(Regex("^\\s*[-*+]\\s+"), "• ")
        line = line.replace(Regex("\\*\\*(.+?)\\*\\*"), "$1")
        line = line.replace(Regex("__(.+?)__"), "$1")
        line
    }
    return cleaned.trim().replace(Regex("\n{3,}"), "\n\n")
}

internal fun formatFileSize(bytes: Long): String = when {
    bytes <= 0 -> "ukuran tidak diketahui"
    bytes >= 1_000_000 -> "%.1f MB".format(Locale.ROOT, bytes / 1_000_000.0)
    bytes >= 1_000 -> "%.0f KB".format(Locale.ROOT, bytes / 1_000.0)
    else -> "$bytes byte"
}
