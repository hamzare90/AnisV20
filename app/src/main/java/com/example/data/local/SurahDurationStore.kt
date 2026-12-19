package com.example.data.local

import android.content.Context
import android.media.MediaMetadataRetriever
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

/**
 * Real recitation lengths, learned rather than invented.
 *
 * A length is only ever stored when it was measured: from a downloaded file's own metadata, or
 * from the player reporting how long the surah actually ran. Rows without a measured length keep
 * showing the ayah count, so nothing in the library pretends to know a duration it does not have.
 */
object SurahDurationStore {
    private const val PREFS = "anis_surah_durations"

    private fun key(reciterId: Int, surahNumber: Int) = "${reciterId}_$surahNumber"

    /** Measured lengths for one reciter, keyed by surah number. */
    fun durationsFor(context: Context, reciterId: Int): Map<Int, Long> {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        return prefs.all.mapNotNull { (k, v) ->
            val parts = k.split('_')
            if (parts.size != 2 || parts[0].toIntOrNull() != reciterId) return@mapNotNull null
            val surah = parts[1].toIntOrNull() ?: return@mapNotNull null
            val ms = (v as? Long) ?: return@mapNotNull null
            if (ms > 0) surah to ms else null
        }.toMap()
    }

    /** Store a length the player measured while playing this surah. */
    fun remember(context: Context, reciterId: Int, surahNumber: Int, durationMs: Long) {
        if (reciterId <= 0 || surahNumber <= 0 || durationMs <= 0) return
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        if (prefs.getLong(key(reciterId, surahNumber), 0L) == durationMs) return
        prefs.edit().putLong(key(reciterId, surahNumber), durationMs).apply()
    }

    /**
     * Read the length out of every completed download that has a local file and no stored length
     * yet, then return the reciter's full set of measured lengths.
     */
    suspend fun measureDownloads(
        context: Context,
        downloads: List<DownloadEntity>,
        reciterId: Int
    ): Map<Int, Long> = withContext(Dispatchers.IO) {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        downloads.forEach { download ->
            if (download.status != "COMPLETED" || download.reciterId != reciterId) return@forEach
            val k = key(download.reciterId, download.surahNumber)
            if (prefs.contains(k)) return@forEach
            val file = download.localFilePath.takeIf { it.isNotBlank() }?.let(::File)
            if (file == null || !file.isFile || file.length() <= 0L) return@forEach
            val retriever = MediaMetadataRetriever()
            val ms = runCatching {
                retriever.setDataSource(file.absolutePath)
                retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)?.toLongOrNull() ?: 0L
            }.getOrDefault(0L)
            runCatching { retriever.release() }
            if (ms > 0L) prefs.edit().putLong(k, ms).apply()
        }
        durationsFor(context, reciterId)
    }

    /** "32:08" for a measured length; null when there is nothing measured to show. */
    fun format(durationMs: Long?): String? {
        val ms = durationMs ?: return null
        if (ms <= 0L) return null
        val totalSeconds = ms / 1000
        val minutes = totalSeconds / 60
        val seconds = totalSeconds % 60
        return String.format(java.util.Locale.US, "%d:%02d", minutes, seconds)
    }
}
