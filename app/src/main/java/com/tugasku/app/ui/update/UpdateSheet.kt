package com.tugasku.app.ui.update

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.tugasku.app.data.update.AppRelease
import com.tugasku.app.data.update.formatFileSize
import com.tugasku.app.ui.components.GoldButton
import com.tugasku.app.ui.components.SecondaryButton
import com.tugasku.app.ui.components.TugasKuIcons

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UpdateSheet(
    release: AppRelease,
    installedVersion: String,
    installState: UpdateInstallState,
    onDismiss: () -> Unit,
    onUpdateNow: () -> Unit,
    onCancelDownload: () -> Unit,
    onRetry: () -> Unit,
    onOpenInstallPermission: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = colors.surfaceContainerLowest,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(start = 20.dp, end = 20.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = colors.primary,
                    modifier = Modifier.size(48.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            TugasKuIcons.Download,
                            contentDescription = null,
                            tint = colors.onPrimary,
                        )
                    }
                }
                Column(Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Pembaruan Aplikasi", style = MaterialTheme.typography.titleLarge)
                        Spacer(Modifier.width(8.dp))
                        Surface(
                            shape = CircleShape,
                            color = colors.primary,
                            contentColor = colors.onPrimary,
                        ) {
                            Text(
                                "v${release.version}",
                                style = MaterialTheme.typography.labelSmall,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                            )
                        }
                    }
                    Text(
                        "Versi $installedVersion terpasang di perangkat ini",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onSurfaceVariant,
                    )
                }
            }

            when (installState) {
                UpdateInstallState.None -> {
                    NotesCard(release)
                    Text(
                        "APK diunduh ke penyimpanan privat aplikasi lalu diverifikasi sebelum dipasang. " +
                            "Pemasangan tetap memakai konfirmasi dari sistem Android.",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onSurfaceVariant,
                    )
                    GoldButton(
                        text = "Perbarui sekarang",
                        onClick = onUpdateNow,
                        icon = TugasKuIcons.Download,
                    )
                    SecondaryButton(text = "Nanti", onClick = onDismiss)
                }

                is UpdateInstallState.Downloading -> {
                    Text("Mengunduh pembaruan...", style = MaterialTheme.typography.titleSmall)
                    val fraction = installState.percent?.let { it / 100f }
                    if (fraction != null) {
                        LinearProgressIndicator(
                            progress = { fraction },
                            modifier = Modifier.fillMaxWidth(),
                        )
                    } else {
                        LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                    }
                    Text(
                        buildString {
                            installState.percent?.let { append("$it% • ") }
                            append(progressSize(installState.downloaded))
                            if (installState.total > 0) append(" / ${formatFileSize(installState.total)}")
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onSurfaceVariant,
                    )
                    SecondaryButton(text = "Batal", onClick = onCancelDownload)
                }

                UpdateInstallState.Verifying -> {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            strokeWidth = 2.dp,
                            color = colors.primary,
                        )
                        Text("Memeriksa file pembaruan...", style = MaterialTheme.typography.bodyMedium)
                    }
                }

                UpdateInstallState.NeedsInstallPermission -> {
                    Text(
                        "Izin diperlukan supaya TugasKu bisa memasang pembaruan sendiri.",
                        style = MaterialTheme.typography.bodyMedium,
                    )
                    Text(
                        "Aktifkan \"Izinkan dari sumber ini\" di Pengaturan, lalu kembali ke aplikasi. " +
                            "Proses akan dilanjutkan otomatis.",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onSurfaceVariant,
                    )
                    GoldButton(
                        text = "Buka Pengaturan Izin",
                        onClick = onOpenInstallPermission,
                    )
                    SecondaryButton(text = "Nanti", onClick = onDismiss)
                }

                UpdateInstallState.Installing -> {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            strokeWidth = 2.dp,
                            color = colors.primary,
                        )
                        Text(
                            "Menunggu konfirmasi pemasangan dari sistem...",
                            style = MaterialTheme.typography.bodyMedium,
                        )
                    }
                }

                is UpdateInstallState.Failed -> {
                    Text(
                        failureMessage(installState.reason),
                        style = MaterialTheme.typography.bodyMedium,
                    )
                    if (installState.reason != UpdateFailure.SignatureMismatch) {
                        GoldButton(text = "Coba lagi", onClick = onRetry)
                        SecondaryButton(text = "Nanti", onClick = onDismiss)
                    } else {
                        SecondaryButton(text = "Tutup", onClick = onDismiss)
                    }
                }
            }
        }
    }
}

@Composable
private fun NotesCard(release: AppRelease) {
    val colors = MaterialTheme.colorScheme
    Surface(
        shape = MaterialTheme.shapes.large,
        color = colors.surfaceContainerLow,
        border = BorderStroke(1.dp, colors.outlineVariant),
    ) {
        Column(
            Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                "Apa yang baru di versi ${release.version}",
                style = MaterialTheme.typography.titleSmall,
            )
            Text(
                release.notes.ifBlank { "Tidak ada catatan rilis." },
                style = MaterialTheme.typography.bodySmall,
                color = colors.onSurface,
            )
            HorizontalDivider(color = colors.outlineVariant)
            Text(
                "Ukuran file: ${formatFileSize(release.apk?.size ?: 0L)}",
                style = MaterialTheme.typography.bodySmall,
                color = colors.onSurfaceVariant,
            )
        }
    }
}

private fun progressSize(bytes: Long): String = if (bytes <= 0L) "0 B" else formatFileSize(bytes)

private fun failureMessage(reason: UpdateFailure): String = when (reason) {
    UpdateFailure.Network -> "Unduhan gagal. Periksa koneksi internet lalu coba lagi."
    UpdateFailure.Storage -> "Penyimpanan tidak cukup"
    UpdateFailure.Checksum -> "Verifikasi gagal, coba unduh ulang"
    UpdateFailure.Corrupt -> "File pembaruan tidak valid (unduhan rusak). Coba unduh ulang."
    UpdateFailure.SignatureMismatch ->
        "Pembaruan tidak bisa dipasang karena ditandatangani kunci berbeda dari aplikasi yang " +
            "terpasang. Copot aplikasi lama secara manual lalu pasang ulang " +
            "(data tugas lokal akan hilang)."
    UpdateFailure.Installer -> "Tidak bisa membuka pemasang aplikasi."
    UpdateFailure.InstallFailed -> "Pemasangan gagal. Coba lagi; kalau tetap gagal, kirim log lewat menu Feedback."
}
