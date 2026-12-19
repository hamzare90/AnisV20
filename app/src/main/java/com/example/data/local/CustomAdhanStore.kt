package com.example.data.local

import android.content.Context
import android.media.MediaMetadataRetriever
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.InputStream
import java.util.UUID

/** Adhan audio the user imports from the phone. Files stay in app-private storage and never leave the device. */
object CustomAdhanStore {
    const val ID_PREFIX = "custom_"
    const val MAX_BYTES = 40L * 1024 * 1024
    const val MIN_DURATION_MS = 8_000L
    private const val PREFS = "anis_custom_adhans"
    private const val KEY = "entries_v1"

    data class Entry(val id: String, val displayName: String, val fileName: String, val sizeBytes: Long, val addedAt: Long)

    private fun dir(context: Context): File = File(context.filesDir, "adhan_tones").apply { mkdirs() }
    private fun prefs(context: Context) = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    fun list(context: Context): List<Entry> = runCatching {
        val raw = prefs(context).getString(KEY, null) ?: return emptyList()
        val array = JSONArray(raw)
        buildList {
            for (index in 0 until array.length()) {
                val row = array.optJSONObject(index) ?: continue
                val id = row.optString("id")
                val name = row.optString("name")
                val file = row.optString("file")
                if (!id.startsWith(ID_PREFIX) || name.isBlank() || file.isBlank()) continue
                add(Entry(id, name, file, row.optLong("bytes"), row.optLong("addedAt")))
            }
        }
    }.getOrDefault(emptyList())

    fun file(context: Context, id: String): File? =
        list(context).firstOrNull { it.id == id }?.let { File(dir(context), it.fileName) }?.takeIf { it.isFile }

    fun delete(context: Context, id: String): Boolean {
        val remaining = list(context).filterNot { it.id == id }
        val removed = list(context).firstOrNull { it.id == id }
        save(context, remaining)
        return removed?.let { File(dir(context), it.fileName).delete() } ?: false
    }

    /** Copies, validates and registers an imported recording. Throws when the file is not usable audio. */
    fun import(context: Context, displayName: String?, open: () -> InputStream?): Entry {
        val id = ID_PREFIX + UUID.randomUUID().toString().replace("-", "").take(12)
        val target = File(dir(context), "$id.audio")
        val staging = File.createTempFile("custom_adhan_", ".tmp", dir(context))
        try {
            val input = open() ?: error("empty")
            var total = 0L
            input.use { source ->
                staging.outputStream().use { output ->
                    val buffer = ByteArray(32 * 1024)
                    while (true) {
                        val read = source.read(buffer)
                        if (read < 0) break
                        total += read
                        check(total <= MAX_BYTES) { "too large" }
                        output.write(buffer, 0, read)
                    }
                }
            }
            check(total >= 32_000L) { "too short" }
            check(staging.renameTo(target)) { "cannot store" }
            validate(target)
            val entry = Entry(id, displayName.cleanAdhanName(), target.name, total, System.currentTimeMillis())
            save(context, list(context) + entry)
            return entry
        } catch (t: Throwable) {
            staging.delete()
            target.delete()
            throw t
        }
    }

    private fun validate(file: File) {
        val retriever = MediaMetadataRetriever()
        try {
            retriever.setDataSource(file.absolutePath)
            val duration = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)?.toLongOrNull() ?: 0L
            check(duration >= MIN_DURATION_MS) { "not audio" }
        } finally {
            runCatching { retriever.release() }
        }
    }

    internal fun save(context: Context, entries: List<Entry>) {
        val array = JSONArray()
        entries.forEach { entry ->
            array.put(JSONObject().apply {
                put("id", entry.id)
                put("name", entry.displayName)
                put("file", entry.fileName)
                put("bytes", entry.sizeBytes)
                put("addedAt", entry.addedAt)
            })
        }
        prefs(context).edit().putString(KEY, array.toString()).apply()
    }
}

internal fun String?.cleanAdhanName(): String {
    val base = this?.substringAfterLast('/')?.substringBeforeLast('.')?.trim().orEmpty()
    return base.ifBlank { "أذان من هاتفي" }.take(60)
}
