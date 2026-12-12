package com.tugasku.app.data.update

import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import java.io.File
import java.security.MessageDigest

internal sealed interface SignatureResult {
    data object Match : SignatureResult
    data object Mismatch : SignatureResult
    data object Unavailable : SignatureResult
}

// Bandingkan sertifikat APK unduhan dengan aplikasi yang terpasang. Kalau API tidak
// mendukung atau parsing gagal, biarkan sistem yang menolak (Unavailable).
internal fun checkSignature(context: Context, apk: File): SignatureResult {
    val pm = context.packageManager
    val installed = signerHashes(pm, context.packageName, null) ?: return SignatureResult.Unavailable
    val archive = signerHashes(pm, context.packageName, apk) ?: return SignatureResult.Unavailable
    if (installed.isEmpty() || archive.isEmpty()) return SignatureResult.Unavailable
    return if (installed == archive) SignatureResult.Match else SignatureResult.Mismatch
}

internal fun canInstallPackages(context: Context): Boolean =
    context.packageManager.canRequestPackageInstalls()

// APK harus bisa dibaca PackageManager sebelum diserahkan ke pemasang sistem;
// file terpotong atau bukan APK akan ditolak di sini, bukan di dialog installer.
internal fun isReadableApk(context: Context, apk: File): Boolean =
    runCatching {
        context.packageManager.getPackageArchiveInfo(apk.path, 0) != null
    }.getOrDefault(false)

private fun signerHashes(
    pm: PackageManager,
    packageName: String,
    apk: File?,
): Set<String>? = try {
    @Suppress("DEPRECATION")
    val signatures = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
        val info = if (apk == null) {
            pm.getPackageInfo(packageName, PackageManager.GET_SIGNING_CERTIFICATES)
        } else {
            pm.getPackageArchiveInfo(apk.path, PackageManager.GET_SIGNING_CERTIFICATES)
        }
        info?.signingInfo?.apkContentsSigners?.map { it.toByteArray() }
    } else {
        val info = if (apk == null) {
            pm.getPackageInfo(packageName, PackageManager.GET_SIGNATURES)
        } else {
            pm.getPackageArchiveInfo(apk.path, PackageManager.GET_SIGNATURES)
        }
        info?.signatures?.map { it.toByteArray() }
    }
    signatures?.map { bytes ->
        MessageDigest.getInstance("SHA-256")
            .digest(bytes)
            .joinToString("") { "%02x".format(it.toInt() and 0xFF) }
    }?.toSet()
} catch (e: Exception) {
    null
}
