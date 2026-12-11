package com.tugasku.app.data.krs

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class KrsParserTest {
    private val sample = """
        KARTU RENCANA STUDI
        NIM : 2400000001
        Nama mahasiswa : CONTOH MAHASISWA
        Program studi : INFORMATIKA
        Dosen pembimbing akademik : AHMAD SUKRON, M.E.I.
        Tahun akademik - semester : 2026/2027 SEMESTER GASAL
        No Mata kuliah SKS Kls Jadwal kuliah
        1 Fuzzy Logic 2 A Selasa, 07.50 - 09.30 Ruang: GPT 3.07
        2 Basis Data 3 D Selasa, 13.20 - 15.50 Ruang: L.3.2
        3 Logika Matematika 3 D Rabu, 10.20 - 12.50 Ruang: GPT 3.07
        4 Sistem Operasi 2 C Rabu, 13.20 - 15.00 Ruang: GPT 3.07
        5 Pemograman Berorientasi Objek 3 A Kamis, 07.50 - 10.20 Ruang: L.3.1
        6 Pemograman Web I 3 D Jumat, 13.20 - 15.50 Ruang: L.3.1
        7 Aljabar Linier 3 C Sabtu, 07.50 - 10.20 Ruang: GPT 3.06
        8 Bahasa Inggris 2 D Sabtu, 11.10 - 12.50 Ruang: GPT 3.01
        SKS ambil: 23/22
    """.trimIndent()

    @Test
    fun `parses all rows and semester label`() {
        val result = KrsParser.parse(sample)

        assertEquals("2026/2027 Semester Gasal", result.semester)
        assertEquals(8, result.courses.size)
        assertTrue(result.unreadable.isEmpty())

        val fuzzy = result.courses.first()
        assertEquals("Fuzzy Logic", fuzzy.name)
        assertEquals(2, fuzzy.sks)
        assertEquals("A", fuzzy.section)
        assertEquals(1, fuzzy.schedules.size)
        assertEquals(2, fuzzy.schedules[0].weekday)
        assertEquals(7 * 60 + 50, fuzzy.schedules[0].startMinutes)
        assertEquals(9 * 60 + 30, fuzzy.schedules[0].endMinutes)
        assertEquals("GPT 3.07", fuzzy.schedules[0].room)

        val english = result.courses.last()
        assertEquals("Bahasa Inggris", english.name)
        assertEquals("GPT 3.01", english.schedules.single().room)
    }

    @Test
    fun `ignores student identity lines`() {
        val result = KrsParser.parse(sample)
        val allText = result.unreadable.joinToString("\n")
        assertTrue(!allText.contains("NIM"))
        assertTrue(!allText.contains("CONTOH MAHASISWA"))
        assertTrue(!allText.contains("AHMAD SUKRON"))
    }

    @Test
    fun `parses multiple schedules in one row and continuation line`() {
        val text = """
            Tahun akademik - semester : 2025/2026 SEMESTER GENAP
            No Mata kuliah SKS Kls Jadwal kuliah
            1 Jaringan Komputer 3 B Senin, 07.50 - 09.30 Ruang: L.2.1; Rabu, 13.20 - 15.00 Ruang: L.2.2
            2 Kecerdasan Buatan 3 A
            Selasa, 10.20 - 12.50 Ruang: GPT 4.01
            Kamis, 07.50 - 09.30 Ruang: GPT 4.02
            SKS ambil: 6/22
        """.trimIndent()

        val result = KrsParser.parse(text)

        assertEquals("2025/2026 Semester Genap", result.semester)
        assertEquals(2, result.courses.size)
        assertEquals(2, result.courses[0].schedules.size)
        assertEquals("L.2.1", result.courses[0].schedules[0].room)
        assertEquals("L.2.2", result.courses[0].schedules[1].room)
        assertEquals(2, result.courses[1].schedules.size)
        assertEquals("GPT 4.02", result.courses[1].schedules[1].room)
    }

    @Test
    fun `keeps unreadable rows instead of dropping them`() {
        val text = """
            Tahun akademik - semester : 2026/2027 SEMESTER GASAL
            No Mata kuliah SKS Kls Jadwal kuliah
            1 Fuzzy Logic 2 A Selasa, 07.50 - 09.30 Ruang: GPT 3.07
            2 Baris yang rusak total
            3 Basis Data 3 D Selasa, 13.20 - 15.50 Ruang: L.3.2
            SKS ambil: 5/22
        """.trimIndent()

        val result = KrsParser.parse(text)

        assertEquals(2, result.courses.size)
        assertEquals(listOf("2 Baris yang rusak total"), result.unreadable)
    }

    @Test
    fun `course without schedule is flagged unreadable`() {
        val text = """
            No Mata kuliah SKS Kls Jadwal kuliah
            1 Tanpa Jadwal 2 A
            SKS ambil: 2/22
        """.trimIndent()

        val result = KrsParser.parse(text)

        assertTrue(result.courses.isEmpty())
        assertEquals(listOf("1 Tanpa Jadwal 2 A"), result.unreadable)
    }

    @Test
    fun `no table returns no rows`() {
        val result = KrsParser.parse("Dokumen lain tanpa tabel KRS")

        assertTrue(result.courses.isEmpty())
        assertTrue(result.unreadable.isEmpty())
    }
}
