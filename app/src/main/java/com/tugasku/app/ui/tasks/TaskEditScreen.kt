package com.tugasku.app.ui.tasks

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.tugasku.app.data.PRIORITY_HIGH
import com.tugasku.app.data.PRIORITY_LOW
import com.tugasku.app.data.PRIORITY_MEDIUM
import com.tugasku.app.ui.AppViewModelProvider
import com.tugasku.app.ui.components.GoldButton
import com.tugasku.app.ui.components.SecondaryButton
import com.tugasku.app.ui.components.TugasKuField
import com.tugasku.app.ui.components.TugasKuHeader
import com.tugasku.app.ui.components.TugasKuSwitch
import com.tugasku.app.ui.components.TugasKuIcons
import com.tugasku.app.ui.theme.LocalTugasKuColors
import com.tugasku.app.util.DAY_MS
import com.tugasku.app.util.HOUR_MS
import com.tugasku.app.util.MINUTE_MS
import com.tugasku.app.util.TimeUtils
import java.time.LocalDateTime
import java.time.ZoneId

private data class ReminderOption(val offset: Long, val label: String)

private val reminderOptions = listOf(
    ReminderOption(DAY_MS, "H-1"),
    ReminderOption(2 * HOUR_MS, "2 jam"),
    ReminderOption(HOUR_MS, "1 jam"),
    ReminderOption(30 * MINUTE_MS, "30 menit"),
    ReminderOption(0L, "Saat deadline"),
)

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun TaskEditScreen(
    onBack: () -> Unit,
    viewModel: TaskEditViewModel = viewModel(factory = AppViewModelProvider.Factory),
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

    fun openDatePicker() {
        val current = TimeUtils.toLocalDateTime(state.deadline)
        DatePickerDialog(
            context,
            { _, year, month, day ->
                val updated = LocalDateTime.of(year, month + 1, day, current.hour, current.minute)
                viewModel.onDeadlineChange(
                    updated.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli(),
                )
            },
            current.year,
            current.monthValue - 1,
            current.dayOfMonth,
        ).show()
    }

    fun openTimePicker() {
        val current = TimeUtils.toLocalDateTime(state.deadline)
        TimePickerDialog(
            context,
            { _, hour, minute ->
                viewModel.onDeadlineChange(TimeUtils.atDateAndTime(state.deadline, hour, minute))
            },
            current.hour,
            current.minute,
            true,
        ).show()
    }

    Column(Modifier.fillMaxSize()) {
        TugasKuHeader(
            title = if (state.isNew) "Tambah Tugas Baru" else "Ubah Tugas",
            subtitle = if (state.isNew) {
                "Catat tugas kuliah dan atur pengingatnya"
            } else {
                "Perbarui detail tugas dan pengingatnya"
            },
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
                                contentDescription = "Hapus tugas",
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
            TugasKuField(
                label = "Judul Tugas",
                value = state.title,
                onValueChange = viewModel::onTitleChange,
                placeholder = "Contoh: Laporan Praktikum Basis Data",
                singleLine = true,
                isError = state.titleError,
                supportingText = if (state.titleError) "Judul wajib diisi" else null,
            )

            Column {
                Text(
                    "Mata Kuliah",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Spacer(Modifier.height(6.dp))
                val selectedCourse = state.courses.firstOrNull { it.id == state.courseId }
                Box {
                    Surface(
                        onClick = { showCourseMenu = true },
                        shape = MaterialTheme.shapes.medium,
                        color = MaterialTheme.colorScheme.surfaceContainerLowest,
                        border = BorderStroke(
                            1.dp,
                            MaterialTheme.colorScheme.outlineVariant,
                        ),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            if (selectedCourse != null) {
                                Box(
                                    Modifier
                                        .size(10.dp)
                                        .background(Color(selectedCourse.color), CircleShape),
                                )
                                Spacer(Modifier.width(8.dp))
                            }
                            Text(
                                selectedCourse?.let { course ->
                                    if (course.code.isBlank()) course.name else "${course.code} • ${course.name}"
                                } ?: "Tanpa mata kuliah",
                                style = MaterialTheme.typography.bodyMedium,
                                color = if (selectedCourse == null) {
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
                        DropdownMenuItem(
                            text = { Text("Tanpa mata kuliah") },
                            onClick = {
                                viewModel.onCourseChange(null)
                                showCourseMenu = false
                            },
                        )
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
                                        Text(
                                            if (course.code.isBlank()) {
                                                course.name
                                            } else {
                                                "${course.code} • ${course.name}"
                                            },
                                        )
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
                if (state.courses.isEmpty()) {
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "Belum ada mata kuliah. Tambahkan di tab Mata Kuliah.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            Column {
                Text(
                    "Tanggal & Jam Tenggat",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Spacer(Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FieldButton(
                        value = TimeUtils.formatDate(state.deadline),
                        icon = TugasKuIcons.CalendarMonth,
                        onClick = { openDatePicker() },
                        modifier = Modifier.weight(1f),
                    )
                    FieldButton(
                        value = TimeUtils.formatTime(state.deadline),
                        icon = TugasKuIcons.Schedule,
                        onClick = { openTimePicker() },
                        modifier = Modifier.weight(1f),
                    )
                }
            }

            Column {
                Text(
                    "Tingkat Prioritas",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    PriorityPill(
                        label = "Rendah",
                        dotColor = LocalTugasKuColors.current.success,
                        selected = state.priority == PRIORITY_LOW,
                        onClick = { viewModel.onPriorityChange(PRIORITY_LOW) },
                        modifier = Modifier.weight(1f),
                    )
                    PriorityPill(
                        label = "Sedang",
                        dotColor = LocalTugasKuColors.current.warning,
                        selected = state.priority == PRIORITY_MEDIUM,
                        onClick = { viewModel.onPriorityChange(PRIORITY_MEDIUM) },
                        modifier = Modifier.weight(1f),
                    )
                    PriorityPill(
                        label = "Tinggi",
                        dotColor = MaterialTheme.colorScheme.error,
                        selected = state.priority == PRIORITY_HIGH,
                        onClick = { viewModel.onPriorityChange(PRIORITY_HIGH) },
                        modifier = Modifier.weight(1f),
                    )
                }
            }

            Column {
                Text(
                    "Pengingat Otomatis",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Spacer(Modifier.height(8.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    reminderOptions.forEach { option ->
                        SelectablePill(
                            text = option.label,
                            selected = state.reminderOffsets.contains(option.offset),
                            onClick = {
                                if (state.reminderOffsets.contains(option.offset)) {
                                    viewModel.removeReminder(option.offset)
                                } else {
                                    viewModel.addReminder(option.offset)
                                }
                            },
                        )
                    }
                }
                Spacer(Modifier.height(4.dp))
                Text(
                    "Pilih satu atau lebih. Pengingat dibatalkan otomatis saat tugas selesai atau dihapus.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            TugasKuField(
                label = "Catatan Tambahan",
                value = state.note,
                onValueChange = viewModel::onNoteChange,
                placeholder = "Tulis rincian tugas, format file, atau tautan pengumpulan...",
                minLines = 3,
                maxLines = 6,
            )

            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        "Sub-tugas",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Spacer(Modifier.weight(1f))
                    Text(
                        "${state.subtasks.count { it.isDone }} / ${state.subtasks.size} selesai",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Spacer(Modifier.height(8.dp))
                Surface(
                    shape = MaterialTheme.shapes.large,
                    color = MaterialTheme.colorScheme.surfaceContainerLowest,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column {
                        state.subtasks.forEachIndexed { index, subtask ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(start = 8.dp, end = 8.dp, top = 4.dp, bottom = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Checkbox(
                                    checked = subtask.isDone,
                                    onCheckedChange = { viewModel.toggleSubtask(subtask.id) },
                                    colors = CheckboxDefaults.colors(
                                        checkedColor = MaterialTheme.colorScheme.primary,
                                        uncheckedColor = MaterialTheme.colorScheme.outline,
                                    ),
                                )
                                OutlinedTextField(
                                    value = subtask.title,
                                    onValueChange = { viewModel.updateSubtask(subtask.id, it) },
                                    modifier = Modifier.weight(1f),
                                    placeholder = { Text("Nama sub-tugas") },
                                    singleLine = true,
                                    textStyle = MaterialTheme.typography.bodyMedium,
                                    shape = MaterialTheme.shapes.small,
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedContainerColor = Color.Transparent,
                                        unfocusedContainerColor = Color.Transparent,
                                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                                        unfocusedBorderColor = Color.Transparent,
                                        focusedTextColor = MaterialTheme.colorScheme.onSurface,
                                        unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
                                    ),
                                )
                                IconButton(onClick = { viewModel.removeSubtask(subtask.id) }) {
                                    Icon(
                                        Icons.Filled.Delete,
                                        contentDescription = "Hapus sub-tugas",
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(18.dp),
                                    )
                                }
                            }
                            if (index != state.subtasks.lastIndex) {
                                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                            }
                        }
                        TextButton(
                            onClick = viewModel::addSubtask,
                            modifier = Modifier.padding(horizontal = 8.dp),
                        ) {
                            Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Tambah sub-tugas")
                        }
                    }
                }
            }

            if (!state.isNew) {
                Surface(
                    shape = MaterialTheme.shapes.large,
                    color = MaterialTheme.colorScheme.surfaceContainerLowest,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text(
                                "Sudah selesai",
                                style = MaterialTheme.typography.titleSmall,
                            )
                            Text(
                                "Tandai tugas ini selesai.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        TugasKuSwitch(
                            checked = state.isDone,
                            onCheckedChange = viewModel::onDoneChange,
                        )
                    }
                }
            }

            Spacer(Modifier.height(4.dp))
            GoldButton(
                text = if (state.isNew) "Simpan Tugas" else "Simpan Perubahan",
                onClick = viewModel::save,
                icon = Icons.Filled.Check,
            )
            SecondaryButton(text = "Batal", onClick = onBack)
        }
    }

    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = { Text("Hapus tugas?") },
            text = { Text("Tugas ini akan dihapus. Kamu bisa mengurungkannya sebentar setelahnya.") },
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
private fun FieldButton(
    value: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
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
                icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(18.dp),
            )
            Spacer(Modifier.width(8.dp))
            Text(
                value,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Start,
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun PriorityPill(
    label: String,
    dotColor: Color,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = if (selected) colors.primary else colors.surfaceContainerLowest,
        contentColor = if (selected) colors.onPrimary else colors.onSurfaceVariant,
        border = if (selected) null else BorderStroke(1.dp, colors.outlineVariant),
        modifier = modifier.minimumInteractiveComponentSize(),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            Box(
                Modifier
                    .size(7.dp)
                    .background(if (selected) colors.onPrimary else dotColor, CircleShape),
            )
            Spacer(Modifier.width(5.dp))
            Text(label, style = MaterialTheme.typography.labelMedium, maxLines = 1)
        }
    }
}

@Composable
private fun SelectablePill(text: String, selected: Boolean, onClick: () -> Unit) {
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
