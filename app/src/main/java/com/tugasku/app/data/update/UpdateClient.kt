package com.tugasku.app.data.update

import java.net.HttpURLConnection
import java.net.URL
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject

class UpdateClient(
    private val endpoint: String = UPDATE_API_URL,
) {
    // Semua kegagalan jaringan dianggap "tidak ada info" supaya aplikasi tetap jalan offline.
    suspend fun fetchLatest(): AppRelease? = withContext(Dispatchers.IO) {
        get(endpoint, "application/vnd.github+json")?.let(::parseRelease)
    }

    // File checksum sangat kecil; cukup dibaca sebagai teks biasa.
    suspend fun fetchChecksum(url: String): String? = withContext(Dispatchers.IO) {
        get(url, "text/plain")
    }

    private fun get(url: String, accept: String): String? {
        var connection: HttpURLConnection? = null
        return try {
            connection = (URL(url).openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = UPDATE_TIMEOUT_MS
                readTimeout = UPDATE_TIMEOUT_MS
                instanceFollowRedirects = true
                setRequestProperty("Accept", accept)
                // GitHub menolak request tanpa User-Agent.
                setRequestProperty("User-Agent", "TugasKu")
            }
            val opened = connection
            if (opened.responseCode != HttpURLConnection.HTTP_OK) {
                null
            } else {
                opened.inputStream.bufferedReader().use { it.readText() }
            }
        } catch (e: Exception) {
            null
        } finally {
            connection?.disconnect()
        }
    }
}

internal fun parseRelease(json: String): AppRelease? {
    return try {
        val root = JSONObject(json)
        val version = normalizedVersion(root.optString("tag_name")) ?: return null
        val assets = root.optJSONArray("assets") ?: return null
        val parsedAssets = buildList {
            for (index in 0 until assets.length()) {
                val asset = assets.optJSONObject(index) ?: continue
                val name = asset.optString("name")
                val url = asset.optString("browser_download_url")
                if (name.isBlank() || url.isBlank()) continue
                add(
                    ApkAsset(
                        name = name,
                        size = asset.optLong("size", 0L).coerceAtLeast(0L),
                        downloadUrl = url,
                    ),
                )
            }
        }
        val apk = parsedAssets.firstOrNull { it.name.endsWith(".apk", ignoreCase = true) }
        val checksum = apk?.let { found ->
            val candidates = listOf("${found.name}.sha256", "${found.name}.sha256.txt")
            parsedAssets.firstOrNull { asset ->
                candidates.any { it.equals(asset.name, ignoreCase = true) }
            }
        }
        AppRelease(
            version = version,
            notes = plainReleaseNotes(root.optString("body")),
            apk = apk,
            checksum = checksum,
        )
    } catch (e: Exception) {
        null
    }
}
