package com.tugasku.app.ui.tasks

import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AssistChip
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Surface
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.tugasku.app.data.ClassScheduleEntity
import com.tugasku.app.data.CourseEntity
import com.tugasku.app.data.TaskEntity
import com.tugasku.app.ui.AppViewModelProvider
import com.tugasku.app.ui.components.CourseChip
import com.tugasku.app.ui.components.EmptyStateCard
import com.tugasku.app.ui.components.HeroTaskCard
import com.tugasku.app.ui.components.SectionHeader
import com.tugasku.app.ui.components.TaskCard
import com.tugasku.app.ui.components.TugasKuHeader
import com.tugasku.app.ui.components.TugasKuHeaderAction
import com.tugasku.app.ui.components.TugasKuIcons
import com.tugasku.app.ui.components.bottomBarContentPadding
import com.tugasku.app.ui.theme.LocalTugasKuColors
import kotlinx.coroutines.flow.collectLatest

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TaskListScreen(
    snackbarHostState: SnackbarHostState,
    onOpenTask: (Long) -> Unit,
    onAddTask: () -> Unit,
    onOpenSchedule: () -> Unit,
    onOpenHistory: () -> Unit,
    searchMode: Boolean = false,
    viewModel: TaskListViewModel = viewModel(factory = AppViewModelProvider.Factory),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val extras = LocalTugasKuColors.current
    val bottomPadding = bottomBarContentPadding()
    val searchFocus = remember { FocusRequester() }
    val keyboard = LocalSoftwareKeyboardController.current

    LaunchedEffect(searchMode) {
        if (searchMode) {
            searchFocus.requestFocus()
            keyboard?.show()
        }
    }

    LaunchedEffect(Unit) {
        viewModel.lastDeleted.collectLatest { deleted ->
            if (deleted == null) return@collectLatest
            val result = snackbarHostState.showSnackbar(
                message = "Tugas \"${deleted.task.title}\" dihapus",
                actionLabel = "Urungkan",
                withDismissAction = true,
                duration = androidx.compose.material3.SnackbarDuration.Long,
            )
            if (result == SnackbarResult.ActionPerformed) {
                viewModel.undoDelete(deleted)
            } else {
                viewModel.dismissUndo()
            }
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        TugasKuHeader(
            title = if (searchMode) "Cari Tugas" else "Assalamu'alaikum",
            subtitle = null,
            actions = {
                if (!searchMode) {
                    TugasKuHeaderAction(
                        icon = Icons.Filled.Add,
                        contentDescription = "Tambah tugas",
                        onClick = onAddTask,
                    )
                }
            },
        ) {
            if (!searchMode) {
                Text(
                    text = weeklySummary(state.activeThisWeek, extras.gold),
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White.copy(alpha = 0.78f),
                )
            } else {
                Spacer(Modifier.height(12.dp))
                OutlinedTextField(
                    value = state.query,
                    onValueChange = viewModel::setQuery,
                    modifier = Modifier
                        .fillMaxWidth()
                        .focusRequester(searchFocus),
                    placeholder = {
                        Text(
                            "Cari judul atau catatan",
                            color = Color.White.copy(alpha = 0.65f),
                            style = MaterialTheme.typography.bodyMedium,
                        )
                    },
                    leadingIcon = {
                        Icon(
                            Icons.Filled.Search,
                            contentDescription = null,
                            tint = Color.White.copy(alpha = 0.8f),
                        )
                    },
                    trailingIcon = {
                        if (state.query.isNotEmpty()) {
                            IconButton(onClick = { viewModel.setQuery("") }) {
                                Icon(
                                    Icons.Filled.Clear,
                                    contentDescription = "Hapus pencarian",
                                    tint = Color.White.copy(alpha = 0.8f),
                                )
                            }
                        }
                    },
                    singleLine = true,
                    shape = CircleShape,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = Color.White.copy(alpha = 0.12f),
                        unfocusedContainerColor = Color.White.copy(alpha = 0.12f),
                        focusedBorderColor = Color.White.copy(alpha = 0.4f),
                        unfocusedBorderColor = Color.White.copy(alpha = 0.25f),
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        cursorColor = extras.gold,
                    ),
                )
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 20.dp, bottom = bottomPadding),
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            if (!searchMode) {
                item(key = "hero") {
                    state.hero?.let { hero ->
                        HeroTaskCard(
                            task = hero.task,
                            courseName = hero.course?.name,
                            now = state.now,
                            onClick = { onOpenTask(hero.task.id) },
                            onComplete = { viewModel.toggleDone(hero.task) },
                        )
                    }
                }

                item(key = "today-classes") {
                    TodayClassCard(
                        classes = state.todayClasses,
                        nextClass = state.nextClass,
                        courses = state.courses,
                        onClick = onOpenSchedule,
                    )
                }
            }

            item(key = "filters") {
                FilterRow(
                    state = state,
                    onStatus = viewModel::setStatus,
                    onCourse = viewModel::setCourseFilter,
                )
            }

            when {
                state.loading -> item(key = "loading") {
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .height(160.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        CircularProgressIndicator()
                    }
                }

                state.totalCount == 0 -> item(key = "empty") {
                    EmptyStateCard(
                        title = "Belum Ada Tugas Aktif",
                        body = "Semua tugas sudah selesai atau belum ada tugas baru. Waktunya istirahat sejenak atau catat tugas mandiri.",
                        onAdd = onAddTask,
                        onHistory = onOpenHistory,
                    )
                }

                state.groups.isEmpty() -> item(key = "no-match") {
                    Surface(
                        shape = MaterialTheme.shapes.large,
                        color = MaterialTheme.colorScheme.surfaceContainerLowest,
                        border = androidx.compose.foundation.BorderStroke(
                            1.dp,
                            MaterialTheme.colorScheme.outlineVariant,
                        ),
                    ) {
                        Column(
                            Modifier.padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Text(
                                "Tidak ada yang cocok",
                                style = MaterialTheme.typography.titleMedium,
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                "Coba ubah pencarian atau filter.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            TextButton(onClick = viewModel::resetFilters) {
                                Text("Reset filter")
                            }
                        }
                    }
                }

                else -> state.groups.forEach { group ->
                    item(key = "header-${group.bucket}", contentType = "header") {
                        SectionHeader(
                            title = group.bucket.label,
                            trailing = "${group.items.size} tugas",
                            titleColor = when (group.bucket) {
                                TaskBucket.OVERDUE -> MaterialTheme.colorScheme.error
                                TaskBucket.TODAY -> MaterialTheme.colorScheme.primary
                                else -> MaterialTheme.colorScheme.onSurface
                            },
                        )
                    }
                    items(
                        items = group.items,
                        key = { it.task.id },
                        contentType = { "task" },
                    ) { item ->
                        SwipeTaskCard(
                            task = item.task,
                            course = item.course,
                            now = state.now,
                            onClick = { onOpenTask(item.task.id) },
                            onToggleDone = { viewModel.toggleDone(item.task) },
                            modifier = Modifier.animateItem(),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun weeklySummary(count: Int, gold: Color): AnnotatedString =
    buildAnnotatedString {
        if (count == 0) {
            append("Semua tugas minggu ini sudah beres!")
        } else {
            append("Ada ")
            withStyle(
                SpanStyle(color = gold, fontWeight = FontWeight.Bold),
            ) { append(count.toString()) }
            append(" tugas yang harus kamu selesaikan minggu ini")
        }
    }

@Composable
private fun TodayClassCard(
    classes: List<ClassScheduleEntity>,
    nextClass: ClassScheduleEntity?,
    courses: List<CourseEntity>,
    onClick: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val nextCourse = nextClass?.let { schedule ->
        courses.firstOrNull { it.id == schedule.courseId }
    }
    val subtitle = when {
        classes.isEmpty() -> "Belum ada jadwal kuliah hari ini"
        nextClass != null -> {
            val time = "%02d:%02d".format(nextClass.startMinutes / 60, nextClass.startMinutes % 60)
            "${classes.size} kelas • Berikutnya ${nextCourse?.name ?: "kelas"}, $time"
        }
        else -> "${classes.size} kelas hari ini • Semua sudah lewat"
    }
    Surface(
        onClick = onClick,
        shape = MaterialTheme.shapes.large,
        color = colors.surfaceContainerLowest,
        border = androidx.compose.foundation.BorderStroke(1.dp, colors.outlineVariant),
        modifier = Modifier
            .fillMaxWidth()
            .shadow(2.dp, MaterialTheme.shapes.large),
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = colors.primaryContainer,
                contentColor = colors.primary,
                modifier = Modifier.size(40.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        TugasKuIcons.CalendarMonth,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp),
                    )
                }
            }
            Column(Modifier.weight(1f)) {
                Text(
                    "Kuliah hari ini",
                    style = MaterialTheme.typography.titleSmall,
                    color = colors.onSurface,
                )
                Text(
                    subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant,
                )
            }
            Text(
                "Lihat jadwal",
                style = MaterialTheme.typography.labelSmall,
                color = colors.primary,
            )
            Icon(
                Icons.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = colors.primary,
                modifier = Modifier.size(18.dp),
            )
        }
    }
}

@Composable
private fun FilterRow(
    state: TaskListUiState,
    onStatus: (StatusFilter) -> Unit,
    onCourse: (Long?) -> Unit,
) {
    var expanded by remember { mutableStateOf(false) }
    val selectedCourse = state.courses.firstOrNull { it.id == state.courseId }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        StatusFilter.entries.forEach { filter ->
            FilterPill(
                text = filter.label,
                selected = state.status == filter,
                onClick = { onStatus(filter) },
            )
        }
        Box {
            FilterPill(
                text = selectedCourse?.name ?: "Mata kuliah",
                selected = selectedCourse != null,
                onClick = { expanded = true },
            )
            DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                DropdownMenuItem(
                    text = { Text("Semua mata kuliah") },
                    onClick = {
                        onCourse(null)
                        expanded = false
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
                                Text(course.name)
                            }
                        },
                        onClick = {
                            onCourse(course.id)
                            expanded = false
                        },
                    )
                }
            }
        }
    }
}

@Composable
private fun FilterPill(text: String, selected: Boolean, onClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = if (selected) colors.primary else colors.surfaceContainerLowest,
        contentColor = if (selected) colors.onPrimary else colors.onSurfaceVariant,
        border = if (selected) null else androidx.compose.foundation.BorderStroke(
            1.dp,
            colors.outlineVariant,
        ),
        modifier = Modifier.minimumInteractiveComponentSize(),
    ) {
        Text(
            text,
            style = MaterialTheme.typography.labelMedium,
            maxLines = 1,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SwipeTaskCard(
    task: TaskEntity,
    course: CourseEntity?,
    now: Long,
    onClick: () -> Unit,
    onToggleDone: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val currentToggle by rememberUpdatedState(onToggleDone)
    val dismissState = rememberSwipeToDismissBoxState(
        confirmValueChange = { value ->
            if (value != SwipeToDismissBoxValue.Settled) currentToggle()
            false
        },
    )
    SwipeToDismissBox(
        state = dismissState,
        enableDismissFromStartToEnd = true,
        enableDismissFromEndToStart = false,
        modifier = modifier,
        backgroundContent = {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.primary, MaterialTheme.shapes.large)
                    .padding(horizontal = 20.dp),
                contentAlignment = Alignment.CenterStart,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Filled.Check,
                        contentDescription = null,
                        tint = LocalTugasKuColors.current.gold,
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        if (task.isDone) "Batalkan" else "Selesai",
                        color = LocalTugasKuColors.current.gold,
                        style = MaterialTheme.typography.labelLarge,
                    )
                }
            }
        },
    ) {
        TaskCard(
            task = task,
            course = course,
            now = now,
            onClick = onClick,
            onToggleDone = onToggleDone,
        )
    }
}
