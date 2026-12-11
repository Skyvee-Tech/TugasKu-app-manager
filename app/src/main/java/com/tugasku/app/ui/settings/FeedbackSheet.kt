package com.tugasku.app.ui.settings

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import com.tugasku.app.BuildConfig
import com.tugasku.app.ui.components.GoldButton
import com.tugasku.app.ui.components.TugasKuField
import com.tugasku.app.ui.components.TugasKuSwitch
import com.tugasku.app.ui.theme.LocalTugasKuColors
import com.tugasku.app.util.AppLog
import com.tugasku.app.util.FEEDBACK_WA_NUMBER

private val feedbackCategories = listOf("Saran", "Bug", "Ide Fitur", "Lainnya")

@OptIn(ExperimentalMaterial3Api::class, androidx.compose.foundation.layout.ExperimentalLayoutApi::class)
@Composable
fun FeedbackSheet(onDismiss: () -> Unit) {
    val context = LocalContext.current
    var category by remember { mutableStateOf("Saran") }
    var message by remember { mutableStateOf("") }
    var includeDevice by remember { mutableStateOf(true) }
    var includeError by remember { mutableStateOf(false) }
    var attachLog by remember { mutableStateOf(false) }
    var showPreview by remember { mutableStateOf(false) }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val deviceInfo = remember {
        "${Build.MANUFACTURER} ${Build.MODEL} • Android ${Build.VERSION.RELEASE} • " +
            "TugasKu ${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE})"
    }

    fun buildMessage(): String = buildString {
        append("Kategori: ")
        append(category)
        append("\n\n")
        append(message.trim())
        if (includeDevice) {
            append("\n\n-- Info perangkat --\n")
            append(deviceInfo)
        }
        if (includeError) {
            val summary = AppLog.readSummary()
            if (summary.isNotBlank()) {
                append("\n\n-- Ringkasan log teknis --\n")
                append(summary)
            }
        }
        if (attachLog) {
            append("\n\n-- File log lengkap dilampirkan lewat menu bagikan --")
        }
    }.take(1000)

    fun send() {
        if (message.isBlank()) {
            Toast.makeText(context, "Tulis feedback dulu ya.", Toast.LENGTH_SHORT).show()
            return
        }
        if (attachLog) {
            val file = AppLog.exportToCache(context)
            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                file,
            )
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, buildMessage())
                putExtra(Intent.EXTRA_STREAM, uri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            runCatching {
                context.startActivity(
                    Intent.createChooser(intent, "Bagikan log lewat")
                        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
                )
            }.onFailure {
                Toast.makeText(context, "Tidak ada aplikasi untuk membagikan log.", Toast.LENGTH_LONG).show()
            }
        } else {
            val url = "https://wa.me/$FEEDBACK_WA_NUMBER?text=${Uri.encode(buildMessage())}"
            try {
                context.startActivity(
                    Intent(Intent.ACTION_VIEW, Uri.parse(url))
                        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
                )
            } catch (_: ActivityNotFoundException) {
                Toast.makeText(
                    context,
                    "WhatsApp atau browser tidak ditemukan. Coba pasang WhatsApp dulu.",
                    Toast.LENGTH_LONG,
                ).show()
            }
        }
        onDismiss()
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(start = 20.dp, end = 20.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Text("Kirim Feedback", style = MaterialTheme.typography.titleLarge)
            Text(
                "Pesanmu akan dikirim lewat WhatsApp ke developer.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            androidx.compose.foundation.layout.FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                feedbackCategories.forEach { option ->
                    val selected = category == option
                    Surface(
                        onClick = {
                            category = option
                            includeError = option == "Bug"
                        },
                        shape = CircleShape,
                        color = if (selected) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.surfaceContainerLow
                        },
                        contentColor = if (selected) {
                            MaterialTheme.colorScheme.onPrimary
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                        border = if (selected) null else BorderStroke(
                            1.dp,
                            MaterialTheme.colorScheme.outlineVariant,
                        ),
                        modifier = Modifier.minimumInteractiveComponentSize(),
                    ) {
                        Text(
                            option,
                            style = MaterialTheme.typography.labelMedium,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                        )
                    }
                }
            }

            TugasKuField(
                label = "Isi feedback",
                value = message,
                onValueChange = { message = it.take(1000) },
                placeholder = "Tulis saran, bug, atau ide fitur di sini...",
                minLines = 3,
                maxLines = 6,
            )

            Surface(
                shape = MaterialTheme.shapes.large,
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            ) {
                Column {
                    Text(
                        "Sertakan data diagnostik",
                        style = MaterialTheme.typography.titleSmall,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    DiagRow(
                        title = "Info perangkat & versi aplikasi",
                        subtitle = "Model HP, versi Android, dan versi aplikasi.",
                        checked = includeDevice,
                        onChange = { includeDevice = it },
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    DiagRow(
                        title = "Ringkasan log error terakhir",
                        subtitle = "Hanya catatan teknis, tanpa isi tugasmu.",
                        checked = includeError,
                        onChange = { includeError = it },
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    DiagRow(
                        title = "Lampirkan file log lengkap",
                        subtitle = "Dikirim lewat menu bagikan, pilih WhatsApp.",
                        checked = attachLog,
                        onChange = { attachLog = it },
                        badge = "Opsional",
                    )
                }
            }

            Surface(
                onClick = { showPreview = true },
                shape = MaterialTheme.shapes.medium,
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        "Lihat data yang akan dikirim",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.weight(1f),
                    )
                    Icon(
                        Icons.Filled.KeyboardArrowRight,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }

            Row(verticalAlignment = Alignment.Top) {
                Icon(
                    Icons.Filled.Lock,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(14.dp),
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    "Log tidak berisi judul atau isi tugas, dan hanya dikirim kalau kamu menekan tombol kirim.",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            if (FEEDBACK_WA_NUMBER.isBlank()) {
                Text(
                    "Nomor WhatsApp developer belum diatur. Isi FEEDBACK_WA_NUMBER di kode untuk mengaktifkan tombol kirim.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error,
                )
            }

            GoldButton(
                text = if (attachLog) "Lanjut ke WhatsApp" else "Kirim lewat WhatsApp",
                onClick = ::send,
                enabled = message.isNotBlank() && FEEDBACK_WA_NUMBER.isNotBlank(),
                icon = Icons.Filled.Email,
            )
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text("Batal", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }

    if (showPreview) {
        val preview = buildString {
            append("Kategori: ").append(category)
            append("\n\n").append(message.ifBlank { "(belum diisi)" })
            if (includeDevice) append("\n\n-- Info perangkat --\n").append(deviceInfo)
            if (includeError) {
                append("\n\n-- Ringkasan log --\n")
                append(AppLog.readSummary().ifBlank { "(belum ada log error)" })
            }
            if (attachLog) append("\n\nFile log lengkap akan dilampirkan.")
        }
        AlertDialog(
            onDismissRequest = { showPreview = false },
            title = { Text("Data yang akan dikirim") },
            text = {
                Text(
                    preview,
                    style = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            },
            confirmButton = {
                TextButton(onClick = { showPreview = false }) { Text("Tutup") }
            },
        )
    }
}

@Composable
private fun DiagRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onChange: (Boolean) -> Unit,
    badge: String? = null,
) {
    Row(
        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(title, style = MaterialTheme.typography.labelMedium)
                if (badge != null) {
                    Spacer(Modifier.width(6.dp))
                    Surface(
                        shape = CircleShape,
                        color = LocalTugasKuColors.current.gold,
                        contentColor = LocalTugasKuColors.current.onGold,
                    ) {
                        Text(
                            badge,
                            style = MaterialTheme.typography.labelSmall,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                        )
                    }
                }
            }
            Text(
                subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        TugasKuSwitch(checked = checked, onCheckedChange = onChange)
    }
}
