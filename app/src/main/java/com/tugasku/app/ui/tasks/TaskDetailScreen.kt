package com.tugasku.app.ui.tasks

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.tugasku.app.data.CLASS_MASUK
import com.tugasku.app.data.PRIORITY_HIGH
import com.tugasku.app.data.PRIORITY_LOW
import com.tugasku.app.data.SubtaskEntity
import com.tugasku.app.ui.AppViewModelProvider
import com.tugasku.app.ui.components.CourseChip
import com.tugasku.app.ui.components.GoldButton
import com.tugasku.app.ui.components.SectionHeader
import com.tugasku.app.ui.components.TugasKuHeader
import com.tugasku.app.ui.components.TugasKuIcons
import com.tugasku.app.ui.components.bottomBarContentPadding
import com.tugasku.app.ui.components.deadlineLabel
import com.tugasku.app.ui.theme.LocalTugasKuColors

@Composable
fun TaskDetailScreen(
    onBack: () -> Unit,
    onEdit: () -> Unit,
    viewModel: TaskDetailViewModel = viewModel(factory = AppViewModelProvider.Factory),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val colors = MaterialTheme.colorScheme
    val extras = LocalTugasKuColors.current
    val bottomPadding = bottomBarContentPadding()

    Column(Modifier.fillMaxSize()) {
        TugasKuHeader(
            title = "Detail Tugas",
            onBack = onBack,
            showBrand = false,
            centerTitle = true,
            actions = {
                Surface(
                    onClick = onEdit,
                    shape = CircleShape,
                    color = extras.heroGreen,
                    border = BorderStroke(1.dp, extras.gold.copy(alpha = 0.3f)),
                    modifier = Modifier.size(40.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            Icons.Filled.Edit,
                            contentDescription = "Ubah tugas",
                            tint = extras.gold,
                            modifier = Modifier.size(19.dp),
                        )
                    }
                }
            },
        )

        when {
            state.loading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }

            state.task == null -> Box(
                Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center,
            ) {
                Text("Tugas tidak ditemukan", style = MaterialTheme.typography.bodyMedium)
            }

            else -> {
                val task = state.task!!
                val doneSubtasks = state.subtasks.count { it.isDone }
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(start = 16.dp, end = 16.dp, top = 20.dp, bottom = bottomPadding),
                    verticalArrangement = Arrangement.spacedBy(24.dp),
                ) {
                    Surface(
                        shape = MaterialTheme.shapes.large,
                        color = colors.surfaceContainerLowest,
                        border = BorderStroke(1.dp, colors.outlineVariant),
                        modifier = Modifier
                            .fillMaxWidth()
                            .shadow(2.dp, MaterialTheme.shapes.large),
                    ) {
                        Column(Modifier.padding(20.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                if (state.course != null) {
                                    CourseChip(state.course!!.name, Color(state.course!!.color))
                                } else {
                                    Text(
                                        "Tanpa mata kuliah",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = colors.onSurfaceVariant,
                                    )
                                }
                                Spacer(Modifier.weight(1f))
                                PriorityBadge(task.priority)
                            }
                            Spacer(Modifier.height(12.dp))
                            Text(
                                task.title,
                                style = MaterialTheme.typography.headlineMedium,
                                color = colors.onSurface,
                                textDecoration = if (task.isDone) TextDecoration.LineThrough else null,
                            )
                            Spacer(Modifier.height(16.dp))
                            HorizontalDivider(color = colors.outlineVariant)
                            Spacer(Modifier.height(14.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(16.dp),
                            ) {
                                DetailMeta(
                                    icon = TugasKuIcons.CalendarMonth,
                                    label = "Batas Waktu",
                                    value = deadlineLabel(task.deadline, System.currentTimeMillis(), task.isDone),
                                    modifier = Modifier.weight(1f),
                                )
                                DetailMeta(
                                    icon = TugasKuIcons.Schedule,
                                    label = "Pengingat",
                                    value = if (state.reminderCount > 0) {
                                        "${state.reminderCount} pengingat aktif"
                                    } else {
                                        "Tidak ada pengingat"
                                    },
                                    modifier = Modifier.weight(1f),
                                )
                            }
                        }
                    }

                    if (task.note.isNotBlank()) {
                        Column {
                            SectionHeader("Deskripsi & Instruksi")
                            Spacer(Modifier.height(8.dp))
                            Surface(
                                shape = MaterialTheme.shapes.large,
                                color = colors.surfaceContainerLowest,
                                border = BorderStroke(1.dp, colors.outlineVariant),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .shadow(2.dp, MaterialTheme.shapes.large),
                            ) {
                                Text(
                                    task.note,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = colors.onSurfaceVariant,
                                    modifier = Modifier.padding(16.dp),
                                )
                            }
                        }
                    }

                    Column {
                        SectionHeader(
                            title = "Sub-tugas",
                            trailing = if (state.subtasks.isEmpty()) {
                                null
                            } else {
                                "$doneSubtasks / ${state.subtasks.size} selesai"
                            },
                        )
                        Spacer(Modifier.height(8.dp))
                        if (state.subtasks.isEmpty()) {
                            Surface(
                                shape = MaterialTheme.shapes.large,
                                color = colors.surfaceContainerLowest,
                                border = BorderStroke(1.dp, colors.outlineVariant),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .shadow(2.dp, MaterialTheme.shapes.large),
                            ) {
                                Text(
                                    "Belum ada sub-tugas. Tambahkan dari tombol ubah.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.onSurfaceVariant,
                                    modifier = Modifier.padding(16.dp),
                                )
                            }
                        } else {
                            Surface(
                                shape = MaterialTheme.shapes.large,
                                color = colors.surfaceContainerLowest,
                                border = BorderStroke(1.dp, colors.outlineVariant),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .shadow(2.dp, MaterialTheme.shapes.large),
                            ) {
                                Column {
                                    state.subtasks.forEachIndexed { index, subtask ->
                                        SubtaskRow(
                                            subtask = subtask,
                                            onToggle = { viewModel.toggleSubtask(subtask) },
                                        )
                                        if (index != state.subtasks.lastIndex) {
                                            HorizontalDivider(color = colors.outlineVariant)
                                        }
                                    }
                                }
                            }
                        }
                    }

                    GoldButton(
                        text = if (task.isDone) "Tandai belum selesai" else "Tandai selesai",
                        onClick = viewModel::toggleDone,
                        icon = Icons.Filled.CheckCircle,
                    )
                }
            }
        }
    }
}

@Composable
private fun DetailMeta(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    value: String,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    Row(modifier = modifier, verticalAlignment = Alignment.CenterVertically) {
        Icon(
            icon,
            contentDescription = null,
            tint = colors.primary,
            modifier = Modifier.size(20.dp),
        )
        Spacer(Modifier.width(8.dp))
        Column {
            Text(
                label,
                style = MaterialTheme.typography.labelSmall,
                color = colors.onSurfaceVariant,
            )
            Text(
                value,
                style = MaterialTheme.typography.titleSmall,
                color = colors.onSurface,
            )
        }
    }
}

@Composable
private fun PriorityBadge(priority: Int) {
    val colors = MaterialTheme.colorScheme
    val extras = LocalTugasKuColors.current
    val (container, content, dot, label) = when (priority) {
        PRIORITY_LOW -> Quad(colors.primaryContainer, colors.onPrimaryContainer, extras.success, "Prioritas Rendah")
        PRIORITY_HIGH -> Quad(colors.errorContainer, colors.onErrorContainer, colors.error, "Prioritas Tinggi")
        else -> Quad(
            colors.secondaryContainer,
            colors.onSecondaryContainer,
            extras.warning,
            "Prioritas Sedang",
        )
    }
    Surface(shape = CircleShape, color = container, contentColor = content) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            Box(Modifier.size(7.dp).background(dot, CircleShape))
            Text(label, style = MaterialTheme.typography.labelSmall)
        }
    }
}

private data class Quad<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)

@Composable
private fun SubtaskRow(subtask: SubtaskEntity, onToggle: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onToggle)
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Checkbox(
            checked = subtask.isDone,
            onCheckedChange = { onToggle() },
            colors = CheckboxDefaults.colors(
                checkedColor = colors.primary,
                uncheckedColor = colors.outline,
            ),
        )
        Text(
            subtask.title,
            style = MaterialTheme.typography.bodyMedium,
            color = if (subtask.isDone) colors.onSurfaceVariant else colors.onSurface,
            textDecoration = if (subtask.isDone) TextDecoration.LineThrough else null,
            fontWeight = FontWeight.Normal,
        )
    }
}
