package com.tugasku.app.ui.history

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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.tugasku.app.ui.AppViewModelProvider
import com.tugasku.app.ui.components.BatikPattern
import com.tugasku.app.ui.components.SectionHeader
import com.tugasku.app.ui.components.TugasKuHeader
import com.tugasku.app.ui.components.bottomBarContentPadding
import com.tugasku.app.ui.theme.LocalTugasKuColors
import com.tugasku.app.util.TimeUtils
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

private val historyFormatter = DateTimeFormatter.ofPattern("EEE, d MMM", Locale.forLanguageTag("id-ID"))

@Composable
fun HistoryScreen(
    onBack: () -> Unit,
    onOpenTask: (Long) -> Unit,
    viewModel: HistoryViewModel = viewModel(factory = AppViewModelProvider.Factory),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val colors = MaterialTheme.colorScheme
    val extras = LocalTugasKuColors.current
    val bottomPadding = bottomBarContentPadding()

    Column(Modifier.fillMaxSize()) {
        TugasKuHeader(
            title = "Riwayat & Progres",
            subtitle = "Rekap tugas selesai dan pencapaian tiap mata kuliah",
            onBack = onBack,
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
                .padding(start = 16.dp, end = 16.dp, top = 20.dp, bottom = bottomPadding),
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            Surface(
                shape = MaterialTheme.shapes.large,
                color = extras.heroGreenEnd,
                contentColor = Color.White,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Box(Modifier.padding(18.dp)) {
                    BatikPattern(Modifier.matchParentSize(), color = extras.gold, alpha = 0.08f)
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(verticalAlignment = Alignment.Top) {
                            Column(Modifier.weight(1f)) {
                                Text(
                                    "Progres Tugas",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Color.White.copy(alpha = 0.72f),
                                )
                                Text(
                                    "${state.done} dari ${state.total} Tugas Selesai",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = Color.White,
                                )
                            }
                            Surface(
                                shape = CircleShape,
                                color = extras.gold,
                                contentColor = extras.onGold,
                            ) {
                                Text(
                                    "${if (state.total == 0) 0 else state.done * 100 / state.total}%",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                                )
                            }
                        }
                        Box(
                            Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .background(colors.primary, CircleShape),
                        ) {
                            Box(
                                Modifier
                                    .fillMaxWidth(
                                        if (state.total == 0) 0f else state.done.toFloat() / state.total,
                                    )
                                    .height(8.dp)
                                    .background(extras.gold, CircleShape),
                            )
                        }
                        Row(Modifier.fillMaxWidth()) {
                            Text(
                                "${state.active} tugas masih aktif",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.75f),
                                modifier = Modifier.weight(1f),
                            )
                            Text(
                                "Tepat waktu: ${state.onTimePercent}%",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.75f),
                            )
                        }
                    }
                }
            }

            if (state.courseProgress.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    SectionHeader("Progres per Mata Kuliah")
                    Surface(
                        shape = MaterialTheme.shapes.large,
                        color = colors.surfaceContainerLowest,
                        border = BorderStroke(1.dp, colors.outlineVariant),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp),
                        ) {
                            state.courseProgress.forEach { item ->
                                Column {
                                    Row(Modifier.fillMaxWidth()) {
                                        Text(
                                            item.course.name,
                                            style = MaterialTheme.typography.titleSmall,
                                            color = colors.onSurface,
                                            modifier = Modifier.weight(1f),
                                        )
                                        Text(
                                            "${item.done} / ${item.total} selesai",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = colors.onSurfaceVariant,
                                        )
                                    }
                                    Spacer(Modifier.height(6.dp))
                                    ProgressBar(
                                        fraction = if (item.total == 0) 0f else {
                                            item.done.toFloat() / item.total
                                        },
                                        complete = item.done == item.total && item.total > 0,
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                SectionHeader("Baru Diselesaikan")
                if (state.recentDone.isEmpty()) {
                    Surface(
                        shape = MaterialTheme.shapes.large,
                        color = colors.surfaceContainerLowest,
                        border = BorderStroke(1.dp, colors.outlineVariant),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            "Belum ada tugas yang diselesaikan. Tandai tugas selesai dari Beranda.",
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
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column {
                            state.recentDone.forEachIndexed { index, done ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { onOpenTask(done.task.id) }
                                        .padding(14.dp),
                                    verticalAlignment = Alignment.Top,
                                ) {
                                    Icon(
                                        Icons.Filled.CheckCircle,
                                        contentDescription = null,
                                        tint = colors.primary,
                                        modifier = Modifier
                                            .padding(top = 2.dp)
                                            .size(18.dp),
                                    )
                                    Spacer(Modifier.width(10.dp))
                                    Column(Modifier.weight(1f)) {
                                        Text(
                                            done.task.title,
                                            style = MaterialTheme.typography.titleSmall,
                                            color = colors.onSurface,
                                        )
                                        Text(
                                            buildString {
                                                if (done.courseName != null) {
                                                    append(done.courseName)
                                                    append(" • ")
                                                }
                                                append("Selesai ")
                                                append(doneDate(done.task.doneAt ?: done.task.deadline))
                                            },
                                            style = MaterialTheme.typography.bodySmall,
                                            color = colors.onSurfaceVariant,
                                        )
                                    }
                                }
                                if (index != state.recentDone.lastIndex) {
                                    HorizontalDivider(color = colors.outlineVariant)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ProgressBar(fraction: Float, complete: Boolean) {
    val colors = MaterialTheme.colorScheme
    val extras = LocalTugasKuColors.current
    Box(
        Modifier
            .fillMaxWidth()
            .height(8.dp)
            .background(colors.surfaceContainer, CircleShape),
    ) {
        Box(
            Modifier
                .fillMaxWidth(fraction.coerceIn(0f, 1f))
                .height(8.dp)
                .background(if (complete) extras.gold else colors.primary, CircleShape),
        )
    }
}

private fun doneDate(millis: Long): String =
    Instant.ofEpochMilli(millis).atZone(ZoneId.systemDefault()).format(historyFormatter)
