package com.example.downloads

import android.content.Context
import androidx.work.Constraints
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.workDataOf
import com.example.data.local.AnisDatabase
import com.example.data.local.DownloadEntity
import com.example.data.local.QuranMetadata
import com.example.data.model.AudioQualityOption
import com.example.data.model.MoshafEdition
import com.example.data.model.ReciterItem
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File

/**
 * Public API of the download feature. Every transfer runs in [RecitationDownloadWorker] under
 * WorkManager, so it survives the UI, keeps a foreground notification with pause and cancel, and
 * can be retried by the system. Files are written to `.part` and renamed only when complete.
 */
class RecitationDownloadManager(
    private val context: Context,
    private val db: AnisDatabase,
    private val okHttpClient: OkHttpClient
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private val downloadDir: File
        get() = File(context.filesDir, "recitations").apply { mkdirs() }

    private fun workManager(): WorkManager = WorkManager.getInstance(context)

    suspend fun fetchRemoteFileSize(url: String): Long? = withContext(Dispatchers.IO) {
        runCatching {
            val req = Request.Builder().url(url).head().build()
            okHttpClient.newCall(req).execute().use { res ->
                res.header("Content-Length")?.toLongOrNull()
            }
        }.getOrNull()
    }

    fun enqueueSurahDownload(
        reciter: ReciterItem,
        moshaf: MoshafEdition,
        surahNumber: Int,
        quality: AudioQualityOption
    ) {
        val id = "${reciter.id}_${moshaf.id}_$surahNumber"
        val url = moshaf.buildAudioUrl(surahNumber)
        val targetFile = File(downloadDir, "$id.mp3")
        val partFile = File(downloadDir, "$id.mp3.part")
        val surahName = QuranMetadata.getSurah(surahNumber).arabicName

        scope.launch {
            val existing = db.downloadDao().getById(id)
            if (existing?.status == "COMPLETED" && targetFile.exists() && targetFile.length() > 0) return@launch
            val expected = existing?.totalBytes?.takeIf { it > 0 }
                ?: fetchRemoteFileSize(url)
                ?: 0L
            val entity = DownloadEntity(
                id = id,
                reciterId = reciter.id,
                reciterName = reciter.name,
                moshafId = moshaf.id,
                moshafName = moshaf.name,
                surahNumber = surahNumber,
                surahName = surahName,
                url = url,
                localFilePath = targetFile.absolutePath,
                totalBytes = expected,
                downloadedBytes = if (partFile.exists()) partFile.length() else 0L,
                status = "QUEUED",
                qualityLabel = quality.label
            )
            db.downloadDao().upsertDownload(entity)
            enqueue(id, url, targetFile, expected, ExistingWorkPolicy.KEEP)
        }
    }

    fun enqueueMultipleSurahs(
        reciter: ReciterItem,
        moshaf: MoshafEdition,
        surahNumbers: List<Int>,
        quality: AudioQualityOption
    ) {
        surahNumbers.forEach { surahNum ->
            if (moshaf.availableSurahs.isEmpty() || moshaf.availableSurahs.contains(surahNum)) {
                enqueueSurahDownload(reciter, moshaf, surahNum, quality)
            }
        }
    }

    fun pauseDownload(id: String) {
        workManager().cancelUniqueWork(RecitationDownloadWorker.uniqueName(id))
        scope.launch {
            val item = db.downloadDao().getById(id) ?: return@launch
            db.downloadDao().updateProgress(id, item.downloadedBytes, item.totalBytes, "PAUSED")
        }
    }

    fun resumeDownload(id: String) {
        scope.launch {
            val item = db.downloadDao().getById(id) ?: return@launch
            enqueue(id, item.url, File(item.localFilePath), item.totalBytes, ExistingWorkPolicy.REPLACE)
        }
    }

    fun deleteDownload(id: String) {
        workManager().cancelUniqueWork(RecitationDownloadWorker.uniqueName(id))
        scope.launch {
            val item = db.downloadDao().getById(id)
            if (item != null) {
                runCatching { File(item.localFilePath).delete() }
                runCatching { File(item.localFilePath + ".part").delete() }
            }
            db.downloadDao().deleteDownload(id)
        }
    }

    fun clearAllDownloads() {
        workManager().cancelAllWorkByTag(TAG)
        scope.launch {
            downloadDir.listFiles()?.forEach { it.delete() }
            db.downloadDao().deleteAll()
        }
    }

    fun getUsedStorageBytes(): Long =
        downloadDir.listFiles()?.filterNot { it.name.endsWith(".part") }?.sumOf { it.length() } ?: 0L

    private fun enqueue(
        id: String,
        url: String,
        target: File,
        expectedBytes: Long,
        policy: ExistingWorkPolicy
    ) {
        val request = OneTimeWorkRequestBuilder<RecitationDownloadWorker>()
            .setInputData(
                workDataOf(
                    RecitationDownloadWorker.KEY_ID to id,
                    RecitationDownloadWorker.KEY_URL to url,
                    RecitationDownloadWorker.KEY_TARGET to target.absolutePath,
                    RecitationDownloadWorker.KEY_EXPECTED to expectedBytes
                )
            )
            .setConstraints(
                Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED).build()
            )
            .addTag(TAG)
            .build()
        workManager().enqueueUniqueWork(RecitationDownloadWorker.uniqueName(id), policy, request)
    }

    companion object {
        const val TAG = "anis_download"
    }
}
