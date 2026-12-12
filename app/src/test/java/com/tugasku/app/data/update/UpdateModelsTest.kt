package com.tugasku.app.data.update

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class UpdateModelsTest {
    private val sampleJson = """
        {
          "tag_name": "v0.4.0",
          "body": "# Rilis 0.4.0\n- Perbaikan jadwal\n- Fitur **baru**",
          "assets": [
            { "name": "catatan.txt", "size": 12, "browser_download_url": "https://example.test/catatan.txt" },
            { "name": "app-release.APK", "size": 8239687, "browser_download_url": "https://example.test/app-release.apk" }
          ]
        }
    """.trimIndent()

    @Test
    fun `release version tolerates tags with or without v`() {
        assertEquals("0.3.0", normalizedVersion("v0.3.0"))
        assertEquals("0.3.0", normalizedVersion("V0.3.0"))
        assertEquals("0.3.0", normalizedVersion("0.3.0"))
        assertNull(normalizedVersion("bukan-versi"))
    }

    @Test
    fun `only strictly newer versions are offered`() {
        assertTrue(isNewerVersion("0.3.0", "0.2.9"))
        assertTrue(isNewerVersion("v0.3.1", "0.3.0"))
        assertTrue(isNewerVersion("v0.4", "0.3.9"))
        assertFalse(isNewerVersion("0.3.0", "0.3.0"))
        assertFalse(isNewerVersion("v0.3.0", "0.3.0"))
        assertFalse(isNewerVersion("0.2.9", "0.3.0"))
        assertFalse(isNewerVersion("bukan-versi", "0.3.0"))
    }

    @Test
    fun `missing patch is treated as zero`() {
        assertFalse(isNewerVersion("v0.3", "0.3.0"))
        assertTrue(isNewerVersion("v0.3.1", "0.3"))
    }

    @Test
    fun `release json picks first apk and cleans notes`() {
        val release = parseRelease(sampleJson)

        assertNotNull(release)
        assertEquals("0.4.0", release?.version)
        assertEquals("app-release.APK", release?.apk?.name)
        assertEquals(8239687L, release?.apk?.size)
        assertEquals("https://example.test/app-release.apk", release?.apk?.downloadUrl)
        assertTrue(release?.notes.orEmpty().contains("Perbaikan jadwal"))
        assertFalse(release?.notes.orEmpty().contains("#"))
        assertFalse(release?.notes.orEmpty().contains("**"))
    }

    @Test
    fun `release json finds sibling sha256 checksum`() {
        val json = """
            {
              "tag_name": "v0.4.0",
              "body": "Rilis",
              "assets": [
                { "name": "app-release.apk", "size": 100, "browser_download_url": "https://example.test/app-release.apk" },
                { "name": "app-release.apk.sha256", "size": 80, "browser_download_url": "https://example.test/app-release.apk.sha256" },
                { "name": "catatan.txt", "size": 12, "browser_download_url": "https://example.test/catatan.txt" }
              ]
            }
        """.trimIndent()

        val release = parseRelease(json)

        assertEquals("app-release.apk.sha256", release?.checksum?.name)
        assertEquals("https://example.test/app-release.apk.sha256", release?.checksum?.downloadUrl)
    }

    @Test
    fun `release json accepts sha256 txt and ignores unrelated checksum`() {
        val json = """
            {
              "tag_name": "v0.4.0",
              "body": "Rilis",
              "assets": [
                { "name": "app-release.apk", "size": 100, "browser_download_url": "https://example.test/app-release.apk" },
                { "name": "app-release.apk.SHA256.txt", "size": 80, "browser_download_url": "https://example.test/app-release.apk.SHA256.txt" },
                { "name": "lain.apk.sha256", "size": 80, "browser_download_url": "https://example.test/lain.apk.sha256" }
              ]
            }
        """.trimIndent()

        val release = parseRelease(json)

        assertEquals("https://example.test/app-release.apk.SHA256.txt", release?.checksum?.downloadUrl)
    }

    @Test
    fun `release without checksum asset is allowed`() {
        val release = parseRelease(sampleJson)

        assertNull(release?.checksum)
    }

    @Test
    fun `release without apk is not installable`() {
        val json = """
            {
              "tag_name": "0.4.0",
              "body": "Tanpa APK",
              "assets": [
                { "name": "catatan.txt", "size": 12, "browser_download_url": "https://example.test/catatan.txt" }
              ]
            }
        """.trimIndent()

        val release = parseRelease(json)

        assertNotNull(release)
        assertNull(release?.apk)
    }

    @Test
    fun `malformed json is ignored`() {
        assertNull(parseRelease("{ bukan json"))
        assertNull(parseRelease("""{"tag_name":"","assets":[]}"""))
    }

    @Test
    fun `file size is shown in readable units`() {
        assertEquals("8.2 MB", formatFileSize(8_239_687L))
        assertEquals("524 KB", formatFileSize(524_288L))
        assertEquals("ukuran tidak diketahui", formatFileSize(0L))
    }

    @Test
    fun `plain notes remove heading and bullet markers`() {
        val notes = plainReleaseNotes("# Judul\n- Satu\n* Dua\n**Tebal**")

        assertEquals("Judul\n• Satu\n• Dua\nTebal", notes)
    }
}
