package com.tugasku.app.ui.schedule

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tugasku.app.data.ImportedSchedule
import com.tugasku.app.data.TaskRepository
import com.tugasku.app.data.krs.KrsParser
import com.tugasku.app.data.krs.KrsPdfReader
import java.time.LocalDate
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class KrsImportUiState(
    val phase: KrsImportPhase = KrsImportPhase.Pick,
    val semester: String? = null,
    val courses: List<KrsDraftCourse> = emptyList(),
    val unreadable: List<String> = emptyList(),
    val saving: Boolean = false,
    val saved: Boolean = false,
    val saveError: Boolean = false,
)

class KrsImportViewModel(
    private val context: Context,
    private val repository: TaskRepository,
) : ViewModel() {
    private val _uiState = MutableStateFlow(KrsImportUiState())
    val uiState: StateFlow<KrsImportUiState> = _uiState.asStateFlow()

    private var nextId = 0L
    private var existingIds: Map<String, Long> = emptyMap()
    private var existingKeys: Set<String> = emptySet()

    // Baca PDF di thread IO. Isi file hanya hidup di memori selama parsing,
    // tidak disalin ke file sementara dan tidak pernah diunggah.
    fun load(uri: Uri) {
        val state = _uiState.value
        if (state.phase == KrsImportPhase.Parsing || state.saving) return
        _uiState.value = KrsImportUiState(phase = KrsImportPhase.Parsing)
        viewModelScope.launch {
            try {
                val parsed = withContext(Dispatchers.IO) {
                    val text = context.contentResolver.openInputStream(uri)?.use { stream ->
                        KrsPdfReader.readText(stream)
                    } ?: error("File KRS tidak bisa dibuka")
                    KrsParser.parse(text)
                }
                val courses = repository.courses.first()
                val schedules = repository.schedules.first()
                existingIds = courses.associate { normalizeCourseName(it.name) to it.id }
                existingKeys = schedules.mapNotNullTo(mutableSetOf()) { schedule ->
                    courses.firstOrNull { it.id == schedule.courseId }?.let { course ->
                        scheduleKey(
                            courseName = course.name,
                            weekday = schedule.weekday,
                            startMinutes = schedule.startMinutes,
                        )
                    }
                }
                nextId = 0
                val drafts = parsed.courses.map { entry ->
                    KrsDraftCourse(
                        id = newId(),
                        name = entry.name,
                        sks = entry.sks,
                        section = entry.section,
                        schedules = entry.schedules.map { schedule ->
                            KrsDraftSchedule(
                                id = newId(),
                                weekday = schedule.weekday,
                                startMinutes = schedule.startMinutes,
                                endMinutes = schedule.endMinutes,
                                room = schedule.room,
                            )
                        },
                    )
                }
                val marked = markDuplicates(drafts, existingIds, existingKeys)
                _uiState.value = KrsImportUiState(
                    phase = if (marked.isEmpty()) KrsImportPhase.Empty else KrsImportPhase.Preview,
                    semester = parsed.semester,
                    courses = marked,
                    unreadable = parsed.unreadable,
                )
            } catch (e: Exception) {
                // Tidak ada isi file atau identitas yang ditulis ke log.
                _uiState.value = KrsImportUiState(phase = KrsImportPhase.Failed)
            }
        }
    }

    fun updateName(courseId: Long, name: String) = updateCourses { rows ->
        rows.map { row ->
            if (row.id == courseId) row.copy(name = name.take(80)) else row
        }
    }

    fun updateSks(courseId: Long, sks: Int) = updateCourses { rows ->
        rows.map { row ->
            if (row.id == courseId) row.copy(sks = sks.coerceIn(0, 24)) else row
        }
    }

    fun updateSection(courseId: Long, section: String) = updateCourses { rows ->
        rows.map { row ->
            if (row.id == courseId) row.copy(section = section.take(5)) else row
        }
    }

    fun removeCourse(courseId: Long) = updateCourses { rows ->
        rows.filterNot { it.id == courseId }
    }

    fun addCourse() {
        val today = LocalDate.now().dayOfWeek.value
        val row = KrsDraftCourse(
            id = newId(),
            name = "",
            sks = 2,
            section = "",
            schedules = listOf(
                KrsDraftSchedule(
                    id = newId(),
                    weekday = today,
                    startMinutes = 8 * 60,
                    endMinutes = 9 * 60 + 30,
                    room = "",
                ),
            ),
        )
        updateCourses { it + row }
    }

    fun addSchedule(courseId: Long) = updateCourses { rows ->
        rows.map { row ->
            if (row.id != courseId) {
                row
            } else {
                val last = row.schedules.lastOrNull()
                val start = (last?.endMinutes ?: (8 * 60)).coerceAtMost(21 * 60 + 30)
                row.copy(
                    schedules = row.schedules + KrsDraftSchedule(
                        id = newId(),
                        weekday = last?.weekday ?: LocalDate.now().dayOfWeek.value,
                        startMinutes = start,
                        endMinutes = (start + 90).coerceAtMost(23 * 60 + 59),
                        room = "",
                    ),
                )
            }
        }
    }

    fun updateWeekday(courseId: Long, scheduleId: Long, weekday: Int) =
        updateSchedule(courseId, scheduleId) { it.copy(weekday = weekday) }

    fun updateStart(courseId: Long, scheduleId: Long, minutes: Int) =
        updateSchedule(courseId, scheduleId) { it.copy(startMinutes = minutes) }

    fun updateEnd(courseId: Long, scheduleId: Long, minutes: Int) =
        updateSchedule(courseId, scheduleId) { it.copy(endMinutes = minutes) }

    fun updateRoom(courseId: Long, scheduleId: Long, room: String) =
        updateSchedule(courseId, scheduleId) { it.copy(room = room.take(60)) }

    fun removeSchedule(courseId: Long, scheduleId: Long) = updateCourses { rows ->
        rows.map { row ->
            if (row.id == courseId) {
                row.copy(schedules = row.schedules.filterNot { it.id == scheduleId })
            } else {
                row
            }
        }
    }

    fun toggleForce(courseId: Long, scheduleId: Long) =
        updateSchedule(courseId, scheduleId) { it.copy(force = !it.force) }

    fun save() {
        val state = _uiState.value
        if (state.saving) return
        val entries = saveableSchedules(state.courses).map { (row, schedule) ->
            ImportedSchedule(
                courseName = row.name.trim(),
                sks = row.sks,
                section = row.section,
                weekday = schedule.weekday,
                startMinutes = schedule.startMinutes,
                endMinutes = schedule.endMinutes,
                room = schedule.room,
            )
        }
        if (entries.isEmpty()) return
        _uiState.update { it.copy(saving = true, saveError = false) }
        viewModelScope.launch {
            try {
                repository.importSchedules(entries)
                _uiState.update { it.copy(saving = false, saved = true) }
            } catch (e: Exception) {
                _uiState.update { it.copy(saving = false, saveError = true) }
            }
        }
    }

    private fun updateCourses(transform: (List<KrsDraftCourse>) -> List<KrsDraftCourse>) {
        _uiState.update { state ->
            if (state.phase != KrsImportPhase.Preview) {
                state
            } else {
                state.copy(courses = markDuplicates(transform(state.courses), existingIds, existingKeys))
            }
        }
    }

    private fun updateSchedule(
        courseId: Long,
        scheduleId: Long,
        transform: (KrsDraftSchedule) -> KrsDraftSchedule,
    ) = updateCourses { rows ->
        rows.map { row ->
            if (row.id != courseId) {
                row
            } else {
                row.copy(
                    schedules = row.schedules.map { schedule ->
                        if (schedule.id == scheduleId) transform(schedule) else schedule
                    },
                )
            }
        }
    }

    private fun newId(): Long = ++nextId
}
