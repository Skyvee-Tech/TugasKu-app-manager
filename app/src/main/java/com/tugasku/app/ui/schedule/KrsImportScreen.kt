package com.tugasku.app.ui.schedule

import android.app.TimePickerDialog
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.tugasku.app.ui.AppViewModelProvider
import com.tugasku.app.ui.components.GoldButton
import com.tugasku.app.ui.components.SecondaryButton
import com.tugasku.app.ui.components.SectionHeader
import com.tugasku.app.ui.components.TugasKuField
import com.tugasku.app.ui.components.TugasKuHeader
import com.tugasku.app.ui.components.TugasKuIcons

private val krsDayNames = listOf(
    1 to "Senin",
    2 to "Selasa",
    3 to "Rabu",
    4 to "Kamis",
    5 to "Jumat",
    6 to "Sabtu",
    7 to "Minggu",
)

@Composable
fun KrsImportScreen(
    onBack: () -> Unit,
    onManualAdd: () -> Unit,
    viewModel: KrsImportViewModel = viewModel(factory = AppViewModelProvider.Factory),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val picker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
    ) { uri ->
        if (uri != null) viewModel.load(uri)
    }
    var pickerOpened by rememberSaveable { mutableStateOf(false) }

    // Picker langsung terbuka sekali saat layar dibuka. Kalau dibatalkan,
    // pengguna tetap bisa memilih lewat tombol di layar.
    LaunchedEffect(Unit) {
        if (!pickerOpened && state.phase == KrsImportPhase.Pick) {
            pickerOpened = true
            picker.launch(arrayOf("application/pdf"))
        }
    }
    LaunchedEffect(state.saved) {
        if (state.saved) onBack()
    }

    fun pickFile() {
        pickerOpened = true
        picker.launch(arrayOf("application/pdf"))
    }

    Column(Modifier.fillMaxSize()) {
        TugasKuHeader(
            title = when (state.phase) {
                KrsImportPhase.Preview, KrsImportPhase.Empty -> "Pratinjau Impor Jadwal"
                else -> "Impor dari KRS"
            },
            subtitle = state.semester ?: "File PDF KRS SIKADU, dibaca di perangkat",
            onBack = onBack,
            showBrand = false,
        )
        when (state.phase) {
            KrsImportPhase.Pick -> PickContent(onPick = ::pickFile, onManualAdd = onManualAdd)
            KrsImportPhase.Parsing -> ParsingContent()
            KrsImportPhase.Failed -> FailedContent(onPick = ::pickFile, onManualAdd = onManualAdd)
            KrsImportPhase.Empty -> EmptyContent(
                unreadable = state.unreadable,
                onPick = ::pickFile,
                onManualAdd = onManualAdd,
            )
            KrsImportPhase.Preview -> PreviewContent(
                state = state,
                viewModel = viewModel,
                onCancel = onBack,
            )
        }
    }
}

@Composable
private fun PickContent(onPick: () -> Unit, onManualAdd: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .navigationBarsPadding()
            .padding(start = 16.dp, end = 16.dp, top = 20.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Surface(
            shape = MaterialTheme.shapes.large,
            color = colors.surfaceContainerLowest,
            border = BorderStroke(1.dp, colors.outlineVariant),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                Modifier.padding(22.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Surface(
                    shape = CircleShape,
                    color = colors.primary,
                    modifier = Modifier.size(56.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            TugasKuIcons.UploadFile,
                            contentDescription = null,
                            tint = colors.onPrimary,
                        )
                    }
                }
                Text(
                    "Impor dari KRS (PDF)",
                    style = MaterialTheme.typography.titleMedium,
                    textAlign = TextAlign.Center,
                )
                Text(
                    "Pilih file PDF KRS yang kamu unduh dari SIKADU. Nama mata kuliah, " +
                        "SKS, kelas, dan jadwal akan dibaca otomatis untuk kamu periksa dulu.",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                )
                GoldButton(
                    text = "Pilih file PDF",
                    onClick = onPick,
                    icon = TugasKuIcons.UploadFile,
                )
                SecondaryButton(text = "Tambah jadwal manual", onClick = onManualAdd)
            }
        }
        PrivacyNote()
    }
}

@Composable
private fun ParsingContent() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        CircularProgressIndicator()
        Spacer(Modifier.height(16.dp))
        Text("Membaca file KRS di perangkat...", style = MaterialTheme.typography.bodyMedium)
        Spacer(Modifier.height(4.dp))
        Text(
            "Tidak ada file yang diunggah ke internet.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun FailedContent(onPick: () -> Unit, onManualAdd: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .navigationBarsPadding()
            .padding(start = 16.dp, end = 16.dp, top = 20.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        MessageCard(
            icon = Icons.Filled.Warning,
            title = "File KRS tidak bisa dibaca",
            message = "Pastikan file yang dipilih benar-benar PDF KRS dari SIKADU. " +
                "Kalau masih gagal, unduh ulang KRS dari SIKADU lalu coba lagi.",
            container = colors.errorContainer,
            content = colors.onErrorContainer,
        )
        GoldButton(
            text = "Pilih file lain",
            onClick = onPick,
            icon = TugasKuIcons.UploadFile,
        )
        SecondaryButton(text = "Tambah jadwal manual", onClick = onManualAdd)
        PrivacyNote()
    }
}

@Composable
private fun EmptyContent(
    unreadable: List<String>,
    onPick: () -> Unit,
    onManualAdd: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .navigationBarsPadding()
            .padding(start = 16.dp, end = 16.dp, top = 20.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        MessageCard(
            icon = Icons.Filled.Warning,
            title = "Tidak ada jadwal yang terbaca, bisa isi manual",
            message = "Pastikan file adalah PDF KRS dari SIKADU. Kamu juga bisa " +
                "mengunduh ulang KRS dari SIKADU, atau menambah jadwal sendiri.",
            container = colors.secondaryContainer,
            content = colors.onSecondaryContainer,
        )
        GoldButton(
            text = "Tambah Jadwal",
            onClick = onManualAdd,
            icon = Icons.Filled.Add,
        )
        SecondaryButton(text = "Pilih file lain", onClick = onPick)
        if (unreadable.isNotEmpty()) {
            UnreadableSection(unreadable)
        }
        PrivacyNote()
    }
}

@Composable
private fun PreviewContent(
    state: KrsImportUiState,
    viewModel: KrsImportViewModel,
    onCancel: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val count = saveableSchedules(state.courses).size
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .imePadding()
            .navigationBarsPadding()
            .padding(start = 16.dp, end = 16.dp, top = 20.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        if (state.saveError) {
            Surface(
                shape = MaterialTheme.shapes.medium,
                color = colors.errorContainer,
                contentColor = colors.onErrorContainer,
            ) {
                Text(
                    "Jadwal gagal disimpan. Coba tekan Simpan sekali lagi.",
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(14.dp),
                )
            }
        }

        Surface(
            shape = MaterialTheme.shapes.large,
            color = colors.surfaceContainerLowest,
            border = BorderStroke(1.dp, colors.outlineVariant),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                if (!state.semester.isNullOrBlank()) {
                    Surface(
                        shape = CircleShape,
                        color = colors.primaryContainer,
                        contentColor = colors.onPrimaryContainer,
                    ) {
                        Text(
                            state.semester,
                            style = MaterialTheme.typography.labelMedium,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        )
                    }
                }
                Text(
                    "${state.courses.size} mata kuliah • $count jadwal siap disimpan",
                    style = MaterialTheme.typography.titleSmall,
                )
                Text(
                    "Periksa nama, SKS, kelas, hari, jam, dan ruang. Baris yang " +
                        "sudah ada dilewati kecuali kamu pilih tetap tambahkan.",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant,
                )
            }
        }

        SectionHeader(title = "Mata kuliah", trailing = "${state.courses.size} baris")
        state.courses.forEachIndexed { index, row ->
            CourseDraftCard(
                number = index + 1,
                row = row,
                viewModel = viewModel,
            )
        }
        SecondaryButton(
            text = "Tambah baris manual",
            onClick = viewModel::addCourse,
        )

        if (state.unreadable.isNotEmpty()) {
            UnreadableSection(state.unreadable)
        }

        GoldButton(
            text = if (state.saving) "Menyimpan..." else "Simpan $count jadwal",
            onClick = viewModel::save,
            enabled = count > 0 && !state.saving,
            icon = Icons.Filled.Check,
        )
        SecondaryButton(text = "Batal", onClick = onCancel)
        PrivacyNote()
    }
}

@Composable
private fun CourseDraftCard(
    number: Int,
    row: KrsDraftCourse,
    viewModel: KrsImportViewModel,
) {
    val colors = MaterialTheme.colorScheme
    Surface(
        shape = MaterialTheme.shapes.large,
        color = colors.surfaceContainerLowest,
        border = BorderStroke(1.dp, colors.outlineVariant),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    "$number.",
                    style = MaterialTheme.typography.titleSmall,
                    color = colors.primary,
                    modifier = Modifier.width(26.dp),
                )
                Surface(
                    shape = CircleShape,
                    color = if (row.existingCourseId == null) {
                        colors.primaryContainer
                    } else {
                        colors.surfaceContainer
                    },
                    contentColor = if (row.existingCourseId == null) {
                        colors.onPrimaryContainer
                    } else {
                        colors.onSurfaceVariant
                    },
                ) {
                    Text(
                        if (row.existingCourseId == null) {
                            "Mata kuliah baru"
                        } else {
                            "Sudah ada di Mata Kuliah"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                    )
                }
                Spacer(Modifier.weight(1f))
                IconButton(
                    onClick = { viewModel.removeCourse(row.id) },
                    modifier = Modifier.size(36.dp),
                ) {
                    Icon(
                        Icons.Filled.Delete,
                        contentDescription = "Hapus baris",
                        tint = colors.error,
                        modifier = Modifier.size(19.dp),
                    )
                }
            }

            TugasKuField(
                label = "Nama mata kuliah",
                value = row.name,
                onValueChange = { viewModel.updateName(row.id, it) },
                placeholder = "Contoh: Fuzzy Logic",
                singleLine = true,
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Column(Modifier.weight(1f)) {
                    Text(
                        "SKS",
                        style = MaterialTheme.typography.titleSmall,
                        color = colors.onSurface,
                    )
                    Spacer(Modifier.height(6.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        StepButton(
                            label = "−",
                            description = "Kurangi SKS",
                            enabled = row.sks > 0,
                            onClick = { viewModel.updateSks(row.id, row.sks - 1) },
                        )
                        Text(
                            row.sks.toString(),
                            style = MaterialTheme.typography.titleMedium,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.width(40.dp),
                        )
                        StepButton(
                            label = "+",
                            description = "Tambah SKS",
                            enabled = row.sks < 24,
                            onClick = { viewModel.updateSks(row.id, row.sks + 1) },
                        )
                    }
                }
                TugasKuField(
                    label = "Kelas",
                    value = row.section,
                    onValueChange = { viewModel.updateSection(row.id, it) },
                    placeholder = "A",
                    singleLine = true,
                    modifier = Modifier.width(96.dp),
                )
            }

            if (row.schedules.isEmpty()) {
                Text(
                    "Belum ada jam. Baris ini tidak ikut disimpan.",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.error,
                )
            }
            row.schedules.forEach { schedule ->
                ScheduleDraftEditor(
                    courseId = row.id,
                    schedule = schedule,
                    viewModel = viewModel,
                )
            }
            TextButton(onClick = { viewModel.addSchedule(row.id) }) {
                Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text("Tambah jam")
            }
        }
    }
}

@Composable
private fun StepButton(
    label: String,
    description: String,
    enabled: Boolean,
    onClick: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    Surface(
        onClick = onClick,
        enabled = enabled,
        shape = CircleShape,
        color = colors.surfaceContainerLow,
        contentColor = if (enabled) colors.onSurface else colors.onSurfaceVariant,
        border = BorderStroke(1.dp, colors.outlineVariant),
        modifier = Modifier
            .size(34.dp)
            .semantics { contentDescription = description },
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(label, style = MaterialTheme.typography.titleMedium)
        }
    }
}

@Composable
private fun ScheduleDraftEditor(
    courseId: Long,
    schedule: KrsDraftSchedule,
    viewModel: KrsImportViewModel,
) {
    val colors = MaterialTheme.colorScheme
    var showDayMenu by remember { mutableStateOf(false) }
    Surface(
        shape = MaterialTheme.shapes.medium,
        color = colors.surfaceContainerLow,
        border = BorderStroke(1.dp, colors.outlineVariant),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Box(Modifier.weight(1f)) {
                    Surface(
                        onClick = { showDayMenu = true },
                        shape = CircleShape,
                        color = colors.surfaceContainerLowest,
                        border = BorderStroke(1.dp, colors.outlineVariant),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                krsDayNames.firstOrNull { it.first == schedule.weekday }?.second
                                    ?: "Hari",
                                style = MaterialTheme.typography.labelMedium,
                                color = colors.onSurface,
                                modifier = Modifier.weight(1f),
                            )
                            Icon(
                                Icons.Filled.KeyboardArrowDown,
                                contentDescription = null,
                                tint = colors.onSurfaceVariant,
                                modifier = Modifier.size(16.dp),
                            )
                        }
                    }
                    DropdownMenu(
                        expanded = showDayMenu,
                        onDismissRequest = { showDayMenu = false },
                    ) {
                        krsDayNames.forEach { (value, label) ->
                            DropdownMenuItem(
                                text = { Text(label) },
                                onClick = {
                                    showDayMenu = false
                                    viewModel.updateWeekday(courseId, schedule.id, value)
                                },
                            )
                        }
                    }
                }
                TimePill(
                    minutes = schedule.startMinutes,
                    onPick = { viewModel.updateStart(courseId, schedule.id, it) },
                )
                Text("–", color = colors.onSurfaceVariant)
                TimePill(
                    minutes = schedule.endMinutes,
                    onPick = { viewModel.updateEnd(courseId, schedule.id, it) },
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                TugasKuField(
                    label = "Ruang",
                    value = schedule.room,
                    onValueChange = { viewModel.updateRoom(courseId, schedule.id, it) },
                    placeholder = "Contoh: GPT 3.07",
                    singleLine = true,
                    modifier = Modifier.weight(1f),
                )
                IconButton(
                    onClick = { viewModel.removeSchedule(courseId, schedule.id) },
                    modifier = Modifier.padding(top = 22.dp),
                ) {
                    Icon(
                        Icons.Filled.Delete,
                        contentDescription = "Hapus jam",
                        tint = colors.error,
                        modifier = Modifier.size(19.dp),
                    )
                }
            }

            if (!schedule.valid) {
                Text(
                    "Jam selesai harus setelah jam mulai.",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.error,
                )
            }

            if (schedule.duplicate) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Surface(
                        shape = CircleShape,
                        color = colors.tertiaryContainer,
                        contentColor = colors.onTertiaryContainer,
                    ) {
                        Text(
                            if (schedule.force) "Ditambahkan lagi" else "Sudah ada",
                            style = MaterialTheme.typography.labelSmall,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                        )
                    }
                    Spacer(Modifier.weight(1f))
                    TextButton(
                        onClick = { viewModel.toggleForce(courseId, schedule.id) },
                    ) {
                        Text(
                            if (schedule.force) "Lewati" else "Tetap tambahkan",
                            style = MaterialTheme.typography.labelSmall,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TimePill(minutes: Int, onPick: (Int) -> Unit) {
    val context = LocalContext.current
    val colors = MaterialTheme.colorScheme
    Surface(
        onClick = {
            TimePickerDialog(
                context,
                { _, hour, minute -> onPick(hour * 60 + minute) },
                minutes / 60,
                minutes % 60,
                true,
            ).show()
        },
        shape = CircleShape,
        color = colors.surfaceContainerLowest,
        border = BorderStroke(1.dp, colors.outlineVariant),
    ) {
        Text(
            formatTime(minutes),
            style = MaterialTheme.typography.labelMedium,
            color = colors.onSurface,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
        )
    }
}

@Composable
private fun UnreadableSection(lines: List<String>) {
    val colors = MaterialTheme.colorScheme
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        SectionHeader(title = "Tidak terbaca", trailing = "${lines.size} baris")
        Surface(
            shape = MaterialTheme.shapes.large,
            color = colors.surfaceContainerLowest,
            border = BorderStroke(1.dp, colors.outlineVariant),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    "Baris berikut disimpan apa adanya dan tidak ditebak. Isi manual " +
                        "lewat Tambah Jadwal kalau diperlukan.",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant,
                )
                lines.forEach { raw ->
                    Text(
                        raw,
                        style = MaterialTheme.typography.bodySmall,
                        fontFamily = FontFamily.Monospace,
                        color = colors.onSurface,
                    )
                }
            }
        }
    }
}

@Composable
private fun PrivacyNote() {
    Text(
        "File diproses di perangkat ini. NIM dan nama mahasiswa tidak disimpan, " +
            "tidak ditampilkan, dan tidak dikirim ke mana pun.",
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
}

@Composable
private fun MessageCard(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    message: String,
    container: Color,
    content: Color,
) {
    Surface(
        shape = MaterialTheme.shapes.large,
        color = container,
        contentColor = content,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Icon(icon, contentDescription = null, modifier = Modifier.size(28.dp))
            Text(title, style = MaterialTheme.typography.titleMedium)
            Text(message, style = MaterialTheme.typography.bodySmall)
        }
    }
}

private fun formatTime(minutes: Int): String =
    "%02d:%02d".format(minutes / 60, minutes % 60)
