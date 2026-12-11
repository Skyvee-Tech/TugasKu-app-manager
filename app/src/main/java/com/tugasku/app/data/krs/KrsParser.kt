package com.tugasku.app.data.krs

import java.util.Locale

data class KrsScheduleEntry(
    val weekday: Int,
    val startMinutes: Int,
    val endMinutes: Int,
    val room: String,
)

data class KrsCourseEntry(
    val name: String,
    val sks: Int,
    val section: String,
    val schedules: List<KrsScheduleEntry>,
)

data class KrsParseResult(
    val semester: String?,
    val courses: List<KrsCourseEntry>,
    val unreadable: List<String>,
)

// Parser teks KRS. PDF dibaca lokal dan hanya area tabel yang disentuh;
// baris NIM/nama/prodi/dosen selalu dilewati dan tidak pernah disimpan.
object KrsParser {
    private val dayRegex = Regex(
        "(?i)(senin|selasa|rabu|kamis|jum'?at|sabtu|minggu)\\s*,?\\s*" +
            "(\\d{1,2})[.:](\\d{2})\\s*[-–—]\\s*(\\d{1,2})[.:](\\d{2})",
    )
    private val ordinalRegex = Regex("^\\s*(\\d{1,3})[.)]?\\s+(.+)$")
    private val dayStartRegex = Regex(
        "(?i)\\b(senin|selasa|rabu|kamis|jum'?at|sabtu|minggu)\\b",
    )
    private val sectionRegex = Regex("[A-Za-z0-9]{1,3}")
    private val identityRegex = Regex(
        "(?i)\\b(nim|nama\\s+mahasiswa|program\\s+studi|dosen\\s+pembimbing)\\b",
    )
    private val footerRegex = Regex("(?i)^\\s*sks\\s*ambil\\b")

    fun parse(rawText: String): KrsParseResult {
        val lines = rawText.lineSequence().map { it.trim() }.filter { it.isNotEmpty() }.toList()
        val semester = parseSemester(lines)
        // Tabel KRS mulai setelah baris header "No Mata kuliah SKS Kls ...".
        val headerIndex = lines.indexOfFirst {
            it.contains("mata kuliah", ignoreCase = true) && it.contains("sks", ignoreCase = true)
        }
        // Tanpa header tabel, jangan tampilkan teks apa pun dari PDF.
        if (headerIndex < 0) return KrsParseResult(semester, emptyList(), emptyList())
        val start = headerIndex + 1
        val end = lines.indexOfFirst { footerRegex.containsMatchIn(it) }
            .let { if (it >= 0) it else lines.size }

        val courses = mutableListOf<KrsCourseEntry>()
        val unreadable = mutableListOf<String>()
        var pending: PendingCourse? = null

        fun finishPending() {
            val current = pending ?: return
            if (current.schedules.isEmpty()) {
                unreadable += current.raw
            } else {
                courses += KrsCourseEntry(
                    name = current.header.name,
                    sks = current.header.sks,
                    section = current.header.section,
                    schedules = current.schedules,
                )
            }
            pending = null
        }

        for (index in start until end) {
            val line = lines[index]
            if (isIgnored(line)) continue
            val schedules = parseSchedules(line)
            val ordinal = ordinalRegex.matchEntire(line)
            if (ordinal != null) {
                // Baris bernomor = mata kuliah baru. Baris sebelumnya diselesaikan dulu.
                finishPending()
                val header = parseCourseHeader(ordinal.groupValues[2])
                if (header == null) {
                    unreadable += line
                } else {
                    pending = PendingCourse(header, schedules, line)
                }
            } else if (schedules.isNotEmpty() && pending != null) {
                // Jadwal tambahan untuk mata kuliah di baris sebelumnya.
                val current = pending!!
                pending = current.copy(
                    schedules = (current.schedules + schedules).distinctBy { it.key() },
                )
            } else {
                unreadable += line
            }
        }
        finishPending()
        return KrsParseResult(semester, courses, unreadable)
    }

    private fun parseCourseHeader(rest: String): CourseHeader? {
        // Buang bagian jadwal supaya SKS dan kelas diambil dari akhir nama saja.
        val headerText = rest
            .substring(0, dayStartRegex.find(rest)?.range?.first ?: rest.length)
            .trim()
        val tokens = headerText.split(Regex("\\s+")).filter { it.isNotBlank() }
        if (tokens.size < 3) return null
        val section = tokens.last()
        val sks = tokens[tokens.size - 2].toIntOrNull() ?: return null
        if (sks !in 1..24 || !section.matches(sectionRegex)) return null
        val name = tokens.dropLast(2).joinToString(" ").trim()
        if (name.isBlank()) return null
        return CourseHeader(name, sks, section)
    }

    private fun parseSchedules(line: String): List<KrsScheduleEntry> {
        val matches = dayRegex.findAll(line).toList()
        if (matches.isEmpty()) return emptyList()
        val result = mutableListOf<KrsScheduleEntry>()
        matches.forEachIndexed { index, match ->
            val weekday = dayToWeekday(match.groupValues[1]) ?: return@forEachIndexed
            val startHour = match.groupValues[2].toIntOrNull() ?: return@forEachIndexed
            val startMinute = match.groupValues[3].toIntOrNull() ?: return@forEachIndexed
            val endHour = match.groupValues[4].toIntOrNull() ?: return@forEachIndexed
            val endMinute = match.groupValues[5].toIntOrNull() ?: return@forEachIndexed
            if (startHour !in 0..23 || endHour !in 0..23) return@forEachIndexed
            if (startMinute !in 0..59 || endMinute !in 0..59) return@forEachIndexed
            val start = startHour * 60 + startMinute
            val end = endHour * 60 + endMinute
            if (end <= start) return@forEachIndexed
            // Ruang diambil dari teks setelah jam sampai entri hari berikutnya.
            val nextStart = matches.getOrNull(index + 1)?.range?.first ?: line.length
            val room = cleanRoom(line.substring(match.range.last + 1, nextStart))
            result += KrsScheduleEntry(weekday, start, end, room)
        }
        return result.distinctBy { it.key() }
    }

    private fun cleanRoom(tail: String): String {
        var value = tail.trim().trim(';', '|', ',', '-', '–', '—').trim()
        val roomIndex = value.indexOf("ruang", ignoreCase = true)
        if (roomIndex >= 0) {
            value = value.substring(roomIndex + "ruang".length)
                .trim()
                .removePrefix(":")
                .trim()
        }
        return value.trim(';', '|', ',').trim()
    }

    private fun parseSemester(lines: List<String>): String? {
        val line = lines.firstOrNull {
            it.contains("tahun akademik", ignoreCase = true) &&
                it.contains("semester", ignoreCase = true)
        } ?: return null
        val value = line.substringAfterLast(':', "")
            .trim()
            .ifBlank {
                val index = line.indexOf("semester", ignoreCase = true)
                if (index >= 0) {
                    line.substring(index + "semester".length).trim(' ', '-', ':')
                } else {
                    ""
                }
            }
        if (value.isBlank()) return null
        return value.split(Regex("\\s+")).joinToString(" ") { word ->
            word.lowercase(Locale.ROOT).replaceFirstChar { it.titlecase(Locale.ROOT) }
        }
    }

    private fun isIgnored(line: String): Boolean {
        if (identityRegex.containsMatchIn(line)) return true
        if (line.contains("kartu rencana studi", ignoreCase = true)) return true
        if (line.contains("tahun akademik", ignoreCase = true)) return true
        if (footerRegex.containsMatchIn(line)) return true
        if (line.contains("mata kuliah", ignoreCase = true) &&
            line.contains("sks", ignoreCase = true) &&
            ordinalRegex.matchEntire(line) == null
        ) {
            return true
        }
        return line.matches(Regex("^\\d{1,4}$"))
    }

    private fun dayToWeekday(raw: String): Int? = when (
        raw.lowercase(Locale.ROOT).replace("'", "").trim()
    ) {
        "senin" -> 1
        "selasa" -> 2
        "rabu" -> 3
        "kamis" -> 4
        "jumat" -> 5
        "sabtu" -> 6
        "minggu" -> 7
        else -> null
    }

    private fun KrsScheduleEntry.key(): String =
        "$weekday-$startMinutes-$endMinutes-${room.lowercase(Locale.ROOT)}"

    private data class CourseHeader(val name: String, val sks: Int, val section: String)

    private data class PendingCourse(
        val header: CourseHeader,
        val schedules: List<KrsScheduleEntry>,
        val raw: String,
    )
}
