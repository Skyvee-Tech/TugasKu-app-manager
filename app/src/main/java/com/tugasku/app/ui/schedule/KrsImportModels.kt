package com.tugasku.app.ui.schedule

import java.util.Locale

private const val DAY_MINUTES = 24 * 60

enum class KrsImportPhase {
    Pick,
    Parsing,
    Preview,
    Empty,
    Failed,
}

data class KrsDraftSchedule(
    val id: Long,
    val weekday: Int,
    val startMinutes: Int,
    val endMinutes: Int,
    val room: String,
    val duplicate: Boolean = false,
    val force: Boolean = false,
) {
    val valid: Boolean
        get() = weekday in 1..7 &&
            startMinutes in 0 until DAY_MINUTES &&
            endMinutes in 0 until DAY_MINUTES &&
            endMinutes > startMinutes
}

data class KrsDraftCourse(
    val id: Long,
    val name: String,
    val sks: Int,
    val section: String,
    val schedules: List<KrsDraftSchedule>,
    val existingCourseId: Long? = null,
)

// Nama mata kuliah dicocokkan tanpa beda huruf besar/kecil dan spasi tepi.
internal fun normalizeCourseName(name: String): String =
    name.trim().lowercase(Locale.ROOT)

internal fun scheduleKey(
    courseName: String,
    weekday: Int,
    startMinutes: Int,
): String = "${normalizeCourseName(courseName)}|$weekday|$startMinutes"

// Tandai jadwal yang sudah ada di database atau sudah muncul di baris sebelumnya.
// Tanda ini yang membuat baris duplikat dilewati secara default.
internal fun markDuplicates(
    rows: List<KrsDraftCourse>,
    existingCourseIds: Map<String, Long>,
    existingKeys: Set<String>,
): List<KrsDraftCourse> {
    val seen = mutableSetOf<String>()
    return rows.map { row ->
        val nameKey = normalizeCourseName(row.name)
        row.copy(
            existingCourseId = if (nameKey.isBlank()) null else existingCourseIds[nameKey],
            schedules = row.schedules.map { schedule ->
                val key = scheduleKey(
                    courseName = row.name,
                    weekday = schedule.weekday,
                    startMinutes = schedule.startMinutes,
                )
                val duplicate = nameKey.isNotBlank() && (key in existingKeys || !seen.add(key))
                schedule.copy(duplicate = duplicate)
            },
        )
    }
}

// Daftar jadwal yang benar-benar akan disimpan. Duplikat ikut hanya jika
// pengguna menekan "Tetap tambahkan".
internal fun saveableSchedules(
    rows: List<KrsDraftCourse>,
): List<Pair<KrsDraftCourse, KrsDraftSchedule>> = rows
    .filter { it.name.isNotBlank() }
    .flatMap { row ->
        row.schedules
            .filter { it.valid && (!it.duplicate || it.force) }
            .map { row to it }
    }
