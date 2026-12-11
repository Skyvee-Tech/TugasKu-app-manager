package com.tugasku.app.ui.schedule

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.tugasku.app.data.CLASS_KOSONG
import com.tugasku.app.data.CLASS_LIBUR
import com.tugasku.app.data.CLASS_MASUK
import com.tugasku.app.data.CLASS_ONLINE
import com.tugasku.app.data.CLASS_SAKIT
import com.tugasku.app.ui.AppViewModelProvider
import com.tugasku.app.ui.components.BatikPattern
import com.tugasku.app.ui.components.GoldPill
import com.tugasku.app.ui.components.SectionHeader
import com.tugasku.app.ui.components.TugasKuHeader
import com.tugasku.app.ui.components.TugasKuHeaderAction
import com.tugasku.app.ui.components.TugasKuIcons
import com.tugasku.app.ui.components.bottomBarContentPadding
import com.tugasku.app.ui.theme.LocalTugasKuColors
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale

private val idLocale = Locale.forLanguageTag("id-ID")

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ScheduleScreen(
    onEditSchedule: (Long) -> Unit,
    onImportKrs: () -> Unit,
    weekStart: Int = 1,
    viewModel: ScheduleViewModel = viewModel(factory = AppViewModelProvider.Factory),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val colors = MaterialTheme.colorScheme
    val extras = LocalTugasKuColors.current
    val bottomPadding = bottomBarContentPadding()
    val today = LocalDate.now()
    val startDay = if (weekStart == 7) DayOfWeek.SUNDAY else DayOfWeek.MONDAY
    val weekStartDate = today.with(java.time.temporal.TemporalAdjusters.previousOrSame(startDay))
    val weekDays = (0..6L).map { weekStartDate.plusDays(it) }
    val monthLabel = today.format(DateTimeFormatter.ofPattern("MMMM yyyy", idLocale))

    Column(Modifier.fillMaxSize()) {
        TugasKuHeader(
            title = "Jadwal Kuliah",
            subtitle = "$monthLabel • Jadwal mingguan dan status harian",
            actions = {
                Surface(
                    onClick = onImportKrs,
                    shape = CircleShape,
                    color = extras.heroGreen,
                    border = BorderStroke(1.dp, extras.gold.copy(alpha = 0.3f)),
                    contentColor = Color.White,
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 9.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            TugasKuIcons.UploadFile,
                            contentDescription = null,
                            tint = extras.gold,
                            modifier = Modifier.size(16.dp),
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            "Impor KRS (PDF)",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White,
                        )
                    }
                }
                TugasKuHeaderAction(
                    icon = Icons.Filled.Add,
                    contentDescription = "Tambah jadwal",
                    onClick = { onEditSchedule(-1L) },
                )
            },
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(start = 16.dp, end = 16.dp, top = 20.dp, bottom = bottomPadding),
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            Surface(
                shape = MaterialTheme.shapes.large,
                color = colors.surfaceContainerLowest,
                border = BorderStroke(1.dp, colors.outlineVariant),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier.padding(6.dp),
                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    weekDays.forEach { date ->
                        DayCell(
                            date = date,
                            selected = date == state.selectedDate,
                            hasClass = state.weekdaysWithClasses.contains(date.dayOfWeek.value),
                            onClick = { viewModel.selectDate(date) },
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }

            state.nextClass?.let { next ->
                NextClassCard(
                    next = next,
                    now = state.now,
                    onClick = { onEditSchedule(next.schedule.id) },
                )
            }

            if (state.selectedIsToday && state.todayItems.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    SectionHeader("Atur semua kelas hari ini")
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        ActionPill(
                            text = "Masuk semua",
                            container = extras.statusMasuk,
                            content = Color.White,
                            onClick = { viewModel.setAllToday(CLASS_MASUK) },
                        )
                        ActionPill(
                            text = "Online semua",
                            container = extras.statusOnline,
                            content = Color.White,
                            onClick = { viewModel.setAllToday(CLASS_ONLINE) },
                        )
                        ActionPill(
                            text = "Libur semua",
                            container = extras.statusLibur,
                            content = extras.onGold,
                            onClick = { viewModel.setAllToday(CLASS_LIBUR) },
                        )
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                SectionHeader(
                    title = dayTitle(state.selectedDate, today),
                    trailing = if (state.items.isEmpty()) null else "${state.items.size} kelas",
                )
                if (state.loading) {
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .height(120.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        CircularProgressIndicator()
                    }
                } else if (state.items.isEmpty()) {
                    Surface(
                        shape = MaterialTheme.shapes.large,
                        color = colors.surfaceContainerLowest,
                        border = BorderStroke(1.dp, colors.outlineVariant),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            Modifier.padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = colors.primary,
                                modifier = Modifier.size(56.dp),
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        TugasKuIcons.CalendarMonth,
                                        contentDescription = null,
                                        tint = colors.onPrimary,
                                    )
                                }
                            }
                            Spacer(Modifier.height(10.dp))
                            Text(
                                "Belum ada jadwal kuliah",
                                style = MaterialTheme.typography.titleMedium,
                            )
                            Text(
                                if (state.selectedIsToday) {
                                    "Tambahkan jadwal dengan tombol +, atau impor dari PDF KRS SIKADU."
                                } else {
                                    "Tidak ada kelas di hari ini."
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.onSurfaceVariant,
                            )
                        }
                    }
                } else {
                    state.items.forEach { item ->
                        ClassCard(
                            item = item,
                            showStatus = state.selectedIsToday,
                            onEdit = { onEditSchedule(item.schedule.id) },
                            onStatus = { status -> viewModel.setStatus(item.schedule.id, status) },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DayCell(
    date: LocalDate,
    selected: Boolean,
    hasClass: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    val extras = LocalTugasKuColors.current
    val dark = colors.surface.luminance() < 0.5f
    val dayLabel = date.dayOfWeek.getDisplayName(TextStyle.SHORT, idLocale)
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(if (selected) colors.primary else Color.Transparent)
            .clickable(onClick = onClick)
            .padding(vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            dayLabel,
            style = MaterialTheme.typography.labelSmall,
            color = if (selected) {
                if (dark) colors.onPrimary.copy(alpha = 0.8f) else Color.White.copy(alpha = 0.8f)
            } else {
                colors.onSurfaceVariant
            },
        )
        Text(
            date.dayOfMonth.toString(),
            style = MaterialTheme.typography.titleSmall,
            color = if (selected) {
                if (dark) colors.onPrimary else extras.gold
            } else {
                colors.onSurface
            },
        )
        Box(
            Modifier
                .padding(top = 3.dp)
                .size(5.dp)
                .background(
                    when {
                        !hasClass -> Color.Transparent
                        selected -> if (dark) colors.onPrimary else extras.gold
                        else -> colors.primary
                    },
                    CircleShape,
                ),
        )
    }
}

@Composable
private fun NextClassCard(next: NextClassUi, now: Long, onClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    val extras = LocalTugasKuColors.current
    val start = "%02d:%02d".format(next.schedule.startMinutes / 60, next.schedule.startMinutes % 60)
    val end = "%02d:%02d".format(next.schedule.endMinutes / 60, next.schedule.endMinutes % 60)
    Surface(
        onClick = onClick,
        shape = NextClassShape,
        color = extras.heroGreenEnd,
        contentColor = Color.White,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Box(Modifier.background(Color.Transparent).padding(18.dp)) {
            BatikPattern(Modifier.matchParentSize(), color = extras.gold, alpha = 0.08f)
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        "Kelas berikutnya",
                        style = MaterialTheme.typography.labelMedium,
                        color = Color.White.copy(alpha = 0.72f),
                        modifier = Modifier.weight(1f),
                    )
                    GoldPill(countdown(next.startMillis, now))
                }
                Text(
                    next.course.name,
                    style = MaterialTheme.typography.titleLarge,
                    color = Color.White,
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        TugasKuIcons.Schedule,
                        contentDescription = null,
                        tint = Color.White.copy(alpha = 0.8f),
                        modifier = Modifier.size(15.dp),
                    )
                    Spacer(Modifier.width(5.dp))
                    Text(
                        "$start-$end" + if (next.schedule.room.isBlank()) "" else " • ${next.schedule.room}",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.8f),
                    )
                    Spacer(Modifier.weight(1f))
                    Icon(
                        Icons.Filled.KeyboardArrowRight,
                        contentDescription = null,
                        tint = extras.gold,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }
        }
    }
}

private val NextClassShape = RoundedCornerShape(24.dp)

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ClassCard(
    item: ScheduleItemUi,
    showStatus: Boolean,
    onEdit: () -> Unit,
    onStatus: (String?) -> Unit,
) {    val colors = MaterialTheme.colorScheme
    val extras = LocalTugasKuColors.current
    val color = Color(item.course.color)
    Surface(
        onClick = onEdit,
        shape = MaterialTheme.shapes.large,
        color = colors.surfaceContainerLowest,
        border = BorderStroke(1.dp, colors.outlineVariant),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.Top) {
                Column(
                    modifier = Modifier.width(48.dp),
                    horizontalAlignment = Alignment.Start,
                ) {
                    Text(
                        "%02d:%02d".format(item.schedule.startMinutes / 60, item.schedule.startMinutes % 60),
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.primary,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Text(
                        "%02d:%02d".format(item.schedule.endMinutes / 60, item.schedule.endMinutes % 60),
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.onSurfaceVariant,
                    )
                }
                Box(
                    Modifier
                        .width(4.dp)
                        .height(52.dp)
                        .background(color, CircleShape),
                )
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Surface(
                        shape = CircleShape,
                        color = colors.primaryContainer,
                        contentColor = colors.onPrimaryContainer,
                    ) {
                        Text(
                            "Kuliah",
                            style = MaterialTheme.typography.labelSmall,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                        )
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(
                        item.course.name,
                        style = MaterialTheme.typography.titleSmall,
                        color = colors.onSurface,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        buildString {
                            if (item.schedule.room.isNotBlank()) append(item.schedule.room)
                            val lecturer = item.schedule.lecturer
                                ?: item.course.lecturer
                            if (!lecturer.isNullOrBlank()) {
                                if (isNotEmpty()) append(" • ")
                                append(lecturer)
                            }
                        }.ifBlank { "Ruang dan dosen belum diisi" },
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onSurfaceVariant,
                    )
                }
            }

            if (showStatus) {
                Spacer(Modifier.height(12.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    StatusPill(
                        label = "Masuk",
                        color = extras.statusMasuk,
                        icon = Icons.Filled.CheckCircle,
                        selected = item.status == CLASS_MASUK,
                        onClick = { onStatus(if (item.status == CLASS_MASUK) null else CLASS_MASUK) },
                    )
                    StatusPill(
                        label = "Online",
                        color = extras.statusOnline,
                        icon = Icons.Filled.Email,
                        selected = item.status == CLASS_ONLINE,
                        onClick = { onStatus(if (item.status == CLASS_ONLINE) null else CLASS_ONLINE) },
                    )
                    StatusPill(
                        label = "Sakit",
                        color = extras.statusSakit,
                        icon = Icons.Filled.Warning,
                        selected = item.status == CLASS_SAKIT,
                        onClick = { onStatus(if (item.status == CLASS_SAKIT) null else CLASS_SAKIT) },
                    )
                    StatusPill(
                        label = "Kosong",
                        color = extras.statusKosong,
                        icon = Icons.Filled.Close,
                        selected = item.status == CLASS_KOSONG,
                        onClick = { onStatus(if (item.status == CLASS_KOSONG) null else CLASS_KOSONG) },
                    )
                    StatusPill(
                        label = "Libur",
                        color = extras.statusLibur,
                        icon = Icons.Filled.Star,
                        selected = item.status == CLASS_LIBUR,
                        onClick = { onStatus(if (item.status == CLASS_LIBUR) null else CLASS_LIBUR) },
                    )
                }
            } else {
                Spacer(Modifier.height(8.dp))
                Text(
                    "Status bisa diisi pada hari kuliah",
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun StatusPill(
    label: String,
    color: Color,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val contentColor = if (selected) {
        if (color.luminance() > 0.18f) Color.Black else Color.White
    } else {
        colors.onSurfaceVariant
    }
    val iconTint = if (selected) {
        contentColor
    } else if (color.luminance() > 0.45f) {
        colors.onSurfaceVariant
    } else {
        color
    }
    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = if (selected) color else colors.surfaceContainerLow,
        contentColor = contentColor,
        border = if (selected) null else BorderStroke(1.dp, color.copy(alpha = 0.45f)),
        modifier = Modifier.minimumInteractiveComponentSize(),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                icon,
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(12.dp),
            )
            Spacer(Modifier.width(4.dp))
            Text(label, style = MaterialTheme.typography.labelSmall, color = contentColor)
        }
    }
}

@Composable
private fun ActionPill(
    text: String,
    container: Color,
    content: Color,
    onClick: () -> Unit,
) {
    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = container,
        contentColor = content,
        modifier = Modifier.minimumInteractiveComponentSize(),
    ) {
        Text(
            text,
            style = MaterialTheme.typography.labelMedium,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
        )
    }
}

private fun dayTitle(date: LocalDate, today: LocalDate): String {
    val label = date.format(DateTimeFormatter.ofPattern("EEEE, d MMMM", idLocale))
    return when (date) {
        today -> "Hari ini • $label"
        today.minusDays(1) -> "Kemarin • $label"
        else -> label
    }
}

private fun countdown(startMillis: Long, now: Long): String {
    val diff = (startMillis - now).coerceAtLeast(0)
    val minutes = diff / 60_000
    val hours = minutes / 60
    val days = hours / 24
    return when {
        days > 0 -> "$days hari lagi"
        hours > 0 -> "$hours jam ${minutes % 60} menit lagi"
        minutes > 0 -> "$minutes menit lagi"
        else -> "Segera"
    }
}
