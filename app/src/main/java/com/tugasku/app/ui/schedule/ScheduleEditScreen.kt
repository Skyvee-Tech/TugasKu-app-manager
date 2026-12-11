package com.tugasku.app.ui.schedule

import android.app.TimePickerDialog
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.tugasku.app.ui.AppViewModelProvider
import com.tugasku.app.ui.components.GoldButton
import com.tugasku.app.ui.components.SecondaryButton
import com.tugasku.app.ui.components.TugasKuField
import com.tugasku.app.ui.components.TugasKuHeader
import com.tugasku.app.ui.components.TugasKuIcons
import com.tugasku.app.ui.theme.LocalTugasKuColors
import java.time.DayOfWeek
import java.time.format.TextStyle
import java.util.Locale

private val dayNames = listOf(
    1 to "Senin",
    2 to "Selasa",
    3 to "Rabu",
    4 to "Kamis",
    5 to "Jumat",
    6 to "Sabtu",
    7 to "Minggu",
)

private val scheduleReminderOptions = listOf(15, 30, 60)

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ScheduleEditScreen(
    onBack: () -> Unit,
    viewModel: ScheduleEditViewModel = viewModel(factory = AppViewModelProvider.Factory),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    var showDeleteConfirm by remember { mutableStateOf(false) }
    var showCourseMenu by remember { mutableStateOf(false) }

    LaunchedEffect(state.saved) {
        if (state.saved) onBack()
    }
    LaunchedEffect(state.deleted) {
        if (state.deleted) onBack()
    }

    fun openStartPicker() {
        TimePickerDialog(
            context,
            { _, hour, minute -> viewModel.onStartChange(hour * 60 + minute) },
            state.startMinutes / 60,
            state.startMinutes % 60,
            true,
        ).show()
    }

    fun openEndPicker() {
        TimePickerDialog(
            context,
            { _, hour, minute -> viewModel.onEndChange(hour * 60 + minute) },
            state.endMinutes / 60,
            state.endMinutes % 60,
            true,
        ).show()
    }

    Column(Modifier.fillMaxSize()) {
        TugasKuHeader(
            title = if (state.isNew) "Tambah Jadwal" else "Ubah Jadwal",
            subtitle = "Atur jadwal kuliah mingguan dan pengingatnya",
            onBack = onBack,
            showBrand = false,
            actions = {
                if (!state.isNew) {
                    Surface(
                        onClick = { showDeleteConfirm = true },
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.errorContainer,
                        contentColor = MaterialTheme.colorScheme.onErrorContainer,
                        modifier = Modifier.size(40.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                Icons.Filled.Delete,
                                contentDescription = "Hapus jadwal",
                                modifier = Modifier.size(19.dp),
                            )
                        }
                    }
                }
            },
        )

        if (state.loading) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
            return@Column
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .imePadding()
                .navigationBarsPadding()
                .padding(start = 16.dp, end = 16.dp, top = 20.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            if (state.courses.isEmpty()) {
                Surface(
                    shape = MaterialTheme.shapes.medium,
                    color = MaterialTheme.colorScheme.errorContainer,
                    contentColor = MaterialTheme.colorScheme.onErrorContainer,
                ) {
                    Text(
                        "Belum ada mata kuliah. Tambahkan mata kuliah dulu di tab Mata Kuliah.",
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(14.dp),
                    )
                }
            }

            Column {
                Text(
                    "Mata Kuliah",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Spacer(Modifier.height(6.dp))
                val selected = state.courses.firstOrNull { it.id == state.courseId }
                Box {
                    Surface(
                        onClick = { showCourseMenu = true },
                        shape = MaterialTheme.shapes.medium,
                        color = MaterialTheme.colorScheme.surfaceContainerLowest,
                        border = BorderStroke(
                            1.dp,
                            if (state.courseError) {
                                MaterialTheme.colorScheme.error
                            } else {
                                MaterialTheme.colorScheme.outlineVariant
                            },
                        ),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            if (selected != null) {
                                Box(
                                    Modifier
                                        .size(10.dp)
                                        .background(Color(selected.color), CircleShape),
                                )
                                Spacer(Modifier.width(8.dp))
                            }
                            Text(
                                selected?.name ?: "Pilih mata kuliah",
                                style = MaterialTheme.typography.bodyMedium,
                                color = if (selected == null) {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                } else {
                                    MaterialTheme.colorScheme.onSurface
                                },
                                modifier = Modifier.weight(1f),
                            )
                            Icon(
                                Icons.Filled.KeyboardArrowDown,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                    DropdownMenu(
                        expanded = showCourseMenu,
                        onDismissRequest = { showCourseMenu = false },
                    ) {
                        state.courses.forEach { course ->
                            DropdownMenuItem(
                                text = {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Box(
                                            Modifier
                                                .size(10.dp)
                                                .background(Color(course.color), CircleShape),
                                        )
                                        Spacer(Modifier.width(8.dp))
                                        Text(course.name)
                                    }
                                },
                                onClick = {
                                    viewModel.onCourseChange(course.id)
                                    showCourseMenu = false
                                },
                            )
                        }
                    }
                }
                if (state.courseError) {
                    Text(
                        "Pilih mata kuliah dulu.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.padding(top = 4.dp),
                    )
                }
            }

            Column {
                Text(
                    "Hari",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Spacer(Modifier.height(8.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    dayNames.forEach { (value, label) ->
                        ChoicePill(
                            text = label,
                            selected = state.weekday == value,
                            onClick = { viewModel.onWeekdayChange(value) },
                        )
                    }
                }
            }

            Column {
                Text(
                    "Jam",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Spacer(Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TimeField(
                        value = formatMinutes(state.startMinutes),
                        onClick = { openStartPicker() },
                        modifier = Modifier.weight(1f),
                    )
                    TimeField(
                        value = formatMinutes(state.endMinutes),
                        onClick = { openEndPicker() },
                        modifier = Modifier.weight(1f),
                    )
                }
                if (state.timeError) {
                    Text(
                        "Jam selesai harus lebih dari jam mulai.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.padding(top = 4.dp),
                    )
                }
            }

            TugasKuField(
                label = "Ruang",
                value = state.room,
                onValueChange = viewModel::onRoomChange,
                placeholder = "Contoh: Lab Basis Data",
                singleLine = true,
            )

            TugasKuField(
                label = "Dosen (opsional)",
                value = state.lecturer,
                onValueChange = viewModel::onLecturerChange,
                placeholder = "Contoh: Dr. Hendra Wijaya, M.Kom",
                singleLine = true,
            )

            Column {
                Text(
                    "Pengingat",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Spacer(Modifier.height(8.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    scheduleReminderOptions.forEach { minutes ->
                        ChoicePill(
                            text = if (minutes == 60) "1 jam sebelum" else "$minutes menit sebelum",
                            selected = state.remindMinutes == minutes,
                            onClick = { viewModel.onRemindChange(minutes) },
                        )
                    }
                }
                Spacer(Modifier.height(4.dp))
                Text(
                    "Pengingat selalu berulang tiap minggu. Status Sakit/Kosong/Libur bisa membatalkan pengingat hari itu.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            GoldButton(
                text = if (state.isNew) "Simpan Jadwal" else "Simpan Perubahan",
                onClick = viewModel::save,
                enabled = state.courses.isNotEmpty(),
                icon = Icons.Filled.Check,
            )
            SecondaryButton(text = "Batal", onClick = onBack)
        }
    }

    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = { Text("Hapus jadwal?") },
            text = { Text("Jadwal dan pengingat kelas ini akan dihapus.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteConfirm = false
                        viewModel.delete()
                    },
                ) { Text("Hapus") }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) { Text("Batal") }
            },
        )
    }
}

@Composable
private fun TimeField(value: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Surface(
        onClick = onClick,
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                TugasKuIcons.Schedule,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(18.dp),
            )
            Spacer(Modifier.width(8.dp))
            Text(value, style = MaterialTheme.typography.bodyMedium)
        }
    }
}

@Composable
private fun ChoicePill(text: String, selected: Boolean, onClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = if (selected) colors.primary else colors.surfaceContainerLowest,
        contentColor = if (selected) colors.onPrimary else colors.onSurfaceVariant,
        border = if (selected) null else BorderStroke(1.dp, colors.outlineVariant),
        modifier = Modifier.minimumInteractiveComponentSize(),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (selected) {
                Icon(
                    Icons.Filled.Check,
                    contentDescription = null,
                    modifier = Modifier.size(14.dp),
                )
                Spacer(Modifier.width(4.dp))
            }
            Text(text, style = MaterialTheme.typography.labelMedium)
        }
    }
}

private fun formatMinutes(minutes: Int): String = "%02d:%02d".format(minutes / 60, minutes % 60)
