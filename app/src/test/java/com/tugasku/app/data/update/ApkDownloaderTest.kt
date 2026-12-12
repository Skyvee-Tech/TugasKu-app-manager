package com.tugasku.app.data.update

import com.sun.net.httpserver.HttpExchange
import com.sun.net.httpserver.HttpServer
import java.io.File
import java.io.IOException
import java.net.InetSocketAddress
import java.nio.file.Files
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.fail
import org.junit.Test

class ApkDownloaderTest {
    private val servers = mutableListOf<HttpServer>()
    private val tempDirs = mutableListOf<File>()

    @After
    fun tearDown() {
        servers.forEach { it.stop(0) }
        tempDirs.forEach { it.deleteRecursively() }
    }

    private fun serve(handler: HttpExchange.() -> Unit): String {
        val server = HttpServer.create(InetSocketAddress("127.0.0.1", 0), 0)
        server.createContext("/") { exchange -> exchange.handler() }
        server.start()
        servers += server
        return "http://127.0.0.1:${server.address.port}"
    }

    private fun tempDir(): File = Files.createTempDirectory("tugasku-download").toFile().also {
        tempDirs += it
    }

    private fun HttpExchange.respond(bytes: ByteArray) {
        sendResponseHeaders(200, bytes.size.toLong())
        responseBody.use { it.write(bytes) }
    }

    @Test
    fun `download writes all bytes and reports final progress`() = runBlocking {
        val bytes = ByteArray(300_000) { (it % 251).toByte() }
        val base = serve { respond(bytes) }
        val target = File(tempDir(), "app-release.apk")
        val progress = mutableListOf<Pair<Long, Long>>()

        ApkDownloader().download("$base/app-release.apk", target, bytes.size.toLong()) { done, total ->
            progress += done to total
        }

        assertArrayEquals(bytes, target.readBytes())
        assertEquals(bytes.size.toLong(), progress.last().first)
        assertEquals(bytes.size.toLong(), progress.last().second)
    }

    @Test
    fun `download follows redirect to cdn`() = runBlocking {
        val bytes = "isi apk".toByteArray()
        val base = serve { respond(bytes) }
        val redirectServer = HttpServer.create(InetSocketAddress("127.0.0.1", 0), 0)
        redirectServer.createContext("/redirect.apk") { exchange ->
            exchange.responseHeaders.add("Location", "$base/app-release.apk")
            exchange.sendResponseHeaders(302, -1)
            exchange.close()
        }
        redirectServer.start()
        servers += redirectServer
        val target = File(tempDir(), "app-release.apk")

        ApkDownloader().download(
            "http://127.0.0.1:${redirectServer.address.port}/redirect.apk",
            target,
            bytes.size.toLong(),
        ) { _, _ -> }

        assertArrayEquals(bytes, target.readBytes())
    }

    @Test
    fun `http failure leaves no partial file`() = runBlocking {
        val base = serve {
            sendResponseHeaders(404, -1)
            close()
        }
        val target = File(tempDir(), "app-release.apk")

        try {
            ApkDownloader().download("$base/missing.apk", target, 0) { _, _ -> }
            fail("unduhan harus gagal")
        } catch (_: IOException) {
            // diharapkan
        }

        assertFalse(target.exists())
    }

    @Test
    fun `size mismatch leaves no partial file`() = runBlocking {
        val bytes = ByteArray(1_000) { 1 }
        val base = serve { respond(bytes) }
        val target = File(tempDir(), "app-release.apk")

        try {
            ApkDownloader().download("$base/app.apk", target, bytes.size.toLong() + 10) { _, _ -> }
            fail("unduhan harus gagal")
        } catch (_: IOException) {
            // diharapkan: ukuran tidak cocok dengan info rilis
        }

        assertFalse(target.exists())
    }

    @Test
    fun `cancellation removes partial file`() = runBlocking {
        val bytes = ByteArray(1_000_000)
        val base = serve { respond(bytes) }
        val target = File(tempDir(), "app-release.apk")

        try {
            ApkDownloader().download("$base/app.apk", target, bytes.size.toLong()) { _, _ ->
                throw CancellationException("dibatalkan")
            }
            fail("unduhan harus dibatalkan")
        } catch (_: CancellationException) {
            // diharapkan
        }

        assertFalse(target.exists())
    }

    @Test
    fun `sha256 helper matches known digest`() {
        val file = File(tempDir(), "abc.txt").apply { writeText("abc") }

        assertEquals(
            "ba7816bf8f01cfea414140de5dae2223b00361a396177a9cb410ff61f20015ad",
            sha256Of(file),
        )
    }

    @Test
    fun `sha256 checksum text may include filename`() {
        val hex = "ba7816bf8f01cfea414140de5dae2223b00361a396177a9cb410ff61f20015ad"

        assertEquals(hex, parseSha256("$hex  app-release.apk\n"))
        assertEquals(hex, parseSha256(hex))
        assertNull(parseSha256("bukan-checksum"))
    }
}
