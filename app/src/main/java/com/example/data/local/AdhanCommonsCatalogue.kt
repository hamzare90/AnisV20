package com.example.data.local

import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URI
import java.net.URL

/** A small editorial allowlist. Query metadata live; do not import arbitrary public uploads. */
object AdhanCommonsCatalogue {
    const val API_POLICY = "https://foundation.wikimedia.org/wiki/Policy:Wikimedia_Foundation_API_Usage_Guidelines"
    const val USER_AGENT = "AnisAndroid/1.3 (com.anis.islamic; licensed audio catalogue; https://github.com/hamzare90)"
    internal const val API_URL = "https://commons.wikimedia.org/w/api.php"
    data class Entry(val wikiTitle: String, val bytes: Long, val sha1: String, val sha256: String, val licenseShortName: String,
        val mime: String, val extension: String) {
        val sourceUrl: String get() = "https://commons.wikimedia.org/wiki/" + Uri.encode(wikiTitle.replace(' ', '_'), ":")
    }
    val aaqib = Entry("File:The Adhan - Muslim Call to Prayer - Aaqib Azeez.mp3", 1_448_294,
        "971bced4b0bf6067358afc78cac6e9d219226c19", "0faa59e2028bbb2f60a670b53ec89ffcf628f3c195b43fb41d9bdbc99000c1b3", "CC0", "audio/mpeg", "mp3")
    val madinah = Entry("File:33937 ejaz215 call-to-prayer-from-the-prophet-s-mo.ogg", 2_974_689,
        "4aa432b9e44804e7d72af4429bd743aa5fa9e3a4", "4d0fabe0e0ef52186646a256220f74a972ba698ac269165fed5d52de3202d656", "CC BY 3.0", "application/ogg", "ogg")
    val openAdhan = Entry("File:Beautiful adhan.ogg", 1_229_032,
        "a1fa4fd942401922c5c3301816384aae86956522", "35fe06b08fe80505c550c33fed8a783fa9901ddc81ac884958b4be048f5b2a79", "CC0", "application/ogg", "ogg")
    val entries = listOf(aaqib, madinah, openAdhan)
    private val mutex = kotlinx.coroutines.sync.Mutex()
    private var checkedAt = 0L
    private var cache = emptyMap<Entry, AdhanToneHelper.RemoteAudio>()

    internal fun parse(payload: String): Map<Entry, AdhanToneHelper.RemoteAudio> {
        val pages = JSONObject(payload).getJSONObject("query").getJSONArray("pages")
        return buildMap {
            for (index in 0 until pages.length()) {
                val page = pages.optJSONObject(index) ?: continue
                val expected = AdhanCommonsCatalogue.entries.find { it.wikiTitle == page.optString("title") } ?: continue
                val info = page.optJSONArray("imageinfo")?.optJSONObject(0) ?: continue
                val metadata = info.optJSONObject("extmetadata") ?: continue
                val license = metadata.optJSONObject("LicenseShortName")?.optString("value")
                val restricted = metadata.optJSONObject("Restrictions")?.optString("value").orEmpty()
                val url = info.optString("url").substringBefore('?')
                val uri = runCatching { URI(url) }.getOrNull() ?: continue
                if (uri.scheme != "https" || uri.host != "upload.wikimedia.org" || uri.userInfo != null ||
                    uri.port != -1 || !uri.path.startsWith("/wikipedia/commons/") ||
                    info.optString("mime") != expected.mime || info.optLong("size") != expected.bytes ||
                    info.optString("sha1") != expected.sha1 || license != expected.licenseShortName || restricted.isNotBlank()) continue
                put(expected, AdhanToneHelper.RemoteAudio(url, expected.bytes, expected.sha256, "SHA-256", expected.mime))
            }
        }
    }

    suspend fun refresh(force: Boolean = false): Map<Entry, AdhanToneHelper.RemoteAudio> = withContext(Dispatchers.IO) {
        mutex.lock()
        try {
            if (!force && checkedAt > 0 && System.currentTimeMillis() - checkedAt < 12 * 3_600_000L) return@withContext cache
            val url = Uri.parse(API_URL).buildUpon()
                .appendQueryParameter("action", "query")
                .appendQueryParameter("titles", entries.joinToString("|") { it.wikiTitle })
                .appendQueryParameter("prop", "imageinfo")
                .appendQueryParameter("iiprop", "url|mime|size|sha1|extmetadata")
                .appendQueryParameter("iiextmetadatafilter", "LicenseShortName|Restrictions")
                .appendQueryParameter("format", "json")
                .appendQueryParameter("formatversion", "2")
                .build().toString()
            val connection = URL(url).openConnection() as HttpURLConnection
            connection.setRequestProperty("User-Agent", USER_AGENT)
            connection.connectTimeout = 9_000
            connection.readTimeout = 12_000
            connection.instanceFollowRedirects = false
            try {
                check(connection.responseCode == 200 && connection.contentType.orEmpty().startsWith("application/json"))
                val data = connection.inputStream.use { stream ->
                    val out = java.io.ByteArrayOutputStream()
                    val buffer = ByteArray(4096)
                    while (true) {
                        val count = stream.read(buffer)
                        if (count < 0) break
                        check(out.size() + count <= 192_000)
                        out.write(buffer, 0, count)
                    }
                    out.toString("UTF-8")
                }
                cache = parse(data)
                checkedAt = System.currentTimeMillis()
                cache
            } finally { connection.disconnect() }
        } finally { mutex.unlock() }
    }
}
