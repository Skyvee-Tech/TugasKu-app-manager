package com.tugasku.app.ui.courses

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.tugasku.app.data.COURSE_COLORS
import com.tugasku.app.data.ClassScheduleEntity
import com.tugasku.app.data.CourseEntity
import com.tugasku.app.ui.AppViewModelProvider
import com.tugasku.app.ui.components.GoldButton
import com.tugasku.app.ui.components.TugasKuField
import com.tugasku.app.ui.components.TugasKuHeader
import com.tugasku.app.ui.components.TugasKuHeaderAction
import com.tugasku.app.ui.components.TugasKuIcons
import com.tugasku.app.ui.components.bottomBarContentPadding
import com.tugasku.app.ui.components.readableTextColorOnTint
import com.tugasku.app.ui.theme.LocalTugasKuColors
import java.time.DayOfWeek

private val courseColors = COURSE_COLORS

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CoursesScreen(
    viewModel: CoursesViewModel = viewModel(factory = AppViewModelProvider.Factory),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var editing by remember { mutableStateOf<CourseEntity?>(null) }
    val bottomPadding = bottomBarContentPadding()
    var editingScheduleCount by remember { mutableStateOf(0) }
    var showEditor by remember { mutableStateOf(false) }
    var deleteTarget by remember { mutableStateOf<CourseEntity?>(null) }
    var deleteScheduleCount by remember { mutableStateOf(0) }

    Column(Modifier.fillMaxSize()) {
        TugasKuHeader(
            title = "Mata Kuliah",
            subtitle = if (state.loading) {
                "Memuat mata kuliah..."
            } else {
                "${state.items.size} mata kuliah • Kelola kode, dosen, dan warna label"
            },
            actions = {
                TugasKuHeaderAction(
                    icon = Icons.Filled.Add,
                    contentDescription = "Tambah mata kuliah",
                    onClick = {
                        editing = null
                        editingScheduleCount = 0
                        showEditor = true
                    },
                )
            },
        )

        when {
            state.loading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }

            state.items.isEmpty() -> Box(
                Modifier
                    .fillMaxSize()
                    .padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = bottomPadding),
                contentAlignment = Alignment.Center,
            ) {
                Surface(
                    shape = MaterialTheme.shapes.large,
                    color = MaterialTheme.colorScheme.surfaceContainerLowest,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(64.dp),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    TugasKuIcons.MenuBook,
                                    contentDescription = null,
                                    tint = LocalTugasKuColors.current.gold,
                                    modifier = Modifier.size(30.dp),
                                )
                            }
                        }
                        Spacer(Modifier.height(12.dp))
                        Text("Belum ada mata kuliah", style = MaterialTheme.typography.titleLarge)
                        Spacer(Modifier.height(4.dp))
                        Text(
                            "Tambahkan mata kuliah dengan tombol + untuk mengelompokkan tugas dan jadwal.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }

            else -> LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 20.dp, bottom = bottomPadding),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                items(state.items, key = { it.course.id }) { item ->
                    CourseCard(
                        item = item,
                        onClick = {
                            editing = item.course
                            editingScheduleCount = item.scheduleCount
                            showEditor = true
                        },
                    )
                }
            }
        }
    }

    if (showEditor) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { showEditor = false },
            sheetState = sheetState,
            containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
        ) {
            CourseEditorSheet(
                course = editing,
                scheduleCount = editingScheduleCount,
                onDismiss = { showEditor = false },
                onSave = { code, name, lecturer, color ->
                    viewModel.save(
                        editing?.copy(code = code, name = name, lecturer = lecturer, color = color)
                            ?: CourseEntity(code = code, name = name, lecturer = lecturer, color = color),
                    )
                    showEditor = false
                },
                onDelete = editing?.let { course ->
                    {
                        showEditor = false
                        deleteScheduleCount = editingScheduleCount
                        deleteTarget = course
                    }
                },
            )
        }
    }

    deleteTarget?.let { course ->
        AlertDialog(
            onDismissRequest = { deleteTarget = null },
            title = { Text("Hapus mata kuliah?") },
            text = {
                Text(
                    buildString {
                        append("Tugas di mata kuliah ini tetap ada, tetapi akan menjadi \"Tanpa mata kuliah\".")
                        if (deleteScheduleCount > 0) {
                            append(" $deleteScheduleCount jadwal kuliah terkait juga akan terhapus.")
                        }
                    },
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.delete(course)
                        deleteTarget = null
                    },
                ) { Text("Hapus") }
            },
            dismissButton = {
                TextButton(onClick = { deleteTarget = null }) { Text("Batal") }
            },
        )
    }
}

@Composable
private fun CourseCard(item: CourseItemUi, onClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    val extras = LocalTugasKuColors.current
    val courseColor = Color(item.course.color)
    Surface(
        onClick = onClick,
        shape = MaterialTheme.shapes.large,
        color = colors.surfaceContainerLowest,
        border = BorderStroke(1.dp, colors.outlineVariant),
        modifier = Modifier
            .fillMaxWidth()
            .shadow(2.dp, MaterialTheme.shapes.large),
    ) {
        Column(Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top,
            ) {
                Column(Modifier.weight(1f)) {
                    if (item.course.code.isNotBlank()) {
                        Surface(
                            shape = CircleShape,
                            color = courseColor.copy(alpha = 0.14f),
                            contentColor = readableTextColorOnTint(courseColor),
                        ) {
                            Text(
                                item.course.code,
                                style = MaterialTheme.typography.labelSmall,
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp),
                            )
                        }
                        Spacer(Modifier.height(8.dp))
                    }
                    Text(
                        item.course.name,
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.onSurface,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        listOfNotNull(
                            item.course.sks.takeIf { it > 0 }?.let { "$it SKS" },
                            item.course.section.takeIf { it.isNotBlank() }?.let { "Kelas $it" },
                            item.course.lecturer?.takeIf { it.isNotBlank() },
                        ).joinToString(" • ").ifBlank { "Dosen belum diisi" },
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onSurfaceVariant,
                    )
                }
                Spacer(Modifier.width(8.dp))
                val badge = when {
                    item.overdueTasks > 0 -> "${
                        item.overdueTasks
                    } terlambat" to colors.errorContainer

                    item.activeTasks > 0 -> "${item.activeTasks} aktif" to colors.primaryContainer

                    item.totalTasks > 0 -> "Selesai" to colors.tertiaryContainer

                    else -> "Kosong" to colors.surfaceContainer
                }
                Surface(
                    shape = CircleShape,
                    color = badge.second,
                    contentColor = when {
                        item.overdueTasks > 0 -> colors.onErrorContainer
                        item.activeTasks > 0 -> colors.onPrimaryContainer
                        item.totalTasks > 0 -> colors.onTertiaryContainer
                        else -> colors.onSurfaceVariant
                    },
                ) {
                    Text(
                        badge.first,
                        style = MaterialTheme.typography.labelSmall,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    )
                }
            }
            Spacer(Modifier.height(12.dp))
            HorizontalDivider(color = colors.outlineVariant)
            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    TugasKuIcons.Schedule,
                    contentDescription = null,
                    tint = colors.onSurfaceVariant,
                    modifier = Modifier.size(14.dp),
                )
                Spacer(Modifier.width(5.dp))
                Text(
                    scheduleLabel(item.nextSchedule),
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant,
                    maxLines = 1,
                    modifier = Modifier.weight(1f),
                )
                Text(
                    "${item.scheduleCount} jadwal",
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.onSurfaceVariant,
                )
                Spacer(Modifier.width(4.dp))
                Icon(
                    Icons.Filled.Edit,
                    contentDescription = null,
                    tint = extras.gold,
                    modifier = Modifier.size(15.dp),
                )
            }
        }
    }
}

@Composable
private fun CourseEditorSheet(
    course: CourseEntity?,
    scheduleCount: Int,
    onDismiss: () -> Unit,
    onSave: (code: String, name: String, lecturer: String?, color: Long) -> Unit,
    onDelete: (() -> Unit)?,
) {
    var code by remember { mutableStateOf(course?.code.orEmpty()) }
    var name by remember { mutableStateOf(course?.name.orEmpty()) }
    var lecturer by remember { mutableStateOf(course?.lecturer.orEmpty()) }
    var color by remember { mutableLongStateOf(course?.color ?: courseColors.first()) }
    var showDeleteConfirm by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .navigationBarsPadding()
            .padding(start = 20.dp, end = 20.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text(
            if (course == null) "Mata kuliah baru" else "Ubah mata kuliah",
            style = MaterialTheme.typography.titleLarge,
        )
        TugasKuField(
            label = "Kode Mata Kuliah",
            value = code,
            onValueChange = { code = it.uppercase().take(12) },
            placeholder = "Contoh: IF-301",
            singleLine = true,
        )
        TugasKuField(
            label = "Nama Mata Kuliah",
            value = name,
            onValueChange = { name = it.take(60) },
            placeholder = "Contoh: Basis Data",
            singleLine = true,
        )
        TugasKuField(
            label = "Dosen (opsional)",
            value = lecturer,
            onValueChange = { lecturer = it.take(80) },
            placeholder = "Contoh: Dr. Hendra Wijaya, M.Kom",
            singleLine = true,
        )
        Column {
            Text(
                "Warna Label",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                courseColors.forEachIndexed { index, option ->
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .selectable(
                                selected = option == color,
                                onClick = { color = option },
                                role = Role.RadioButton,
                            )
                            .semantics { contentDescription = "Warna label ${index + 1}" },
                        contentAlignment = Alignment.Center,
                    ) {
                        Box(
                            Modifier
                                .size(30.dp)
                                .background(Color(option), CircleShape)
                                .border(
                                    width = if (option == color) 3.dp else 0.dp,
                                    color = if (option == color) {
                                        MaterialTheme.colorScheme.onSurface
                                    } else {
                                        Color.Transparent
                                    },
                                    shape = CircleShape,
                                ),
                        )
                    }
                }
            }
        }
        if (course != null && scheduleCount > 0) {
            Text(
                "$scheduleCount jadwal kuliah terkait akan ikut terhapus jika mata kuliah ini dihapus.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        GoldButton(
            text = "Simpan",
            onClick = {
                onSave(
                    code.trim(),
                    name.trim(),
                    lecturer.trim().ifBlank { null },
                    color,
                )
            },
            enabled = name.isNotBlank(),
            icon = Icons.Filled.Check,
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (onDelete != null) {
                TextButton(onClick = { showDeleteConfirm = true }) {
                    Icon(
                        Icons.Filled.Delete,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(Modifier.width(4.dp))
                    Text("Hapus mata kuliah")
                }
            }
            Spacer(Modifier.weight(1f))
            TextButton(onClick = onDismiss) { Text("Batal") }
        }
    }

    if (showDeleteConfirm && onDelete != null) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = { Text("Hapus mata kuliah?") },
            text = {
                Text(
                    if (scheduleCount > 0) {
                        "Tugas tetap ada sebagai \"Tanpa mata kuliah\". $scheduleCount jadwal kuliah terkait ikut terhapus."
                    } else {
                        "Tugas di mata kuliah ini tetap ada, tetapi akan menjadi \"Tanpa mata kuliah\"."
                    },
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteConfirm = false
                        onDelete()
                    },
                ) { Text("Hapus") }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) { Text("Batal") }
            },
        )
    }
}

private fun scheduleLabel(schedule: ClassScheduleEntity?): String {
    if (schedule == null) return "Belum ada jadwal"
    val day = DayOfWeek.of(schedule.weekday).getDisplayName(
        java.time.format.TextStyle.SHORT,
        java.util.Locale.forLanguageTag("id-ID"),
    )
    val time = "%02d:%02d".format(schedule.startMinutes / 60, schedule.startMinutes % 60)
    val room = if (schedule.room.isBlank()) "" else " • ${schedule.room}"
    return "$day, $time$room"
}
