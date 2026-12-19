package com.example.downloads

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import androidx.work.CoroutineWorker
import androidx.work.ForegroundInfo
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import androidx.work.workDataOf
import com.example.MainActivity
import com.example.R
import com.example.data.local.AnisDatabase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.io.FileOutputStream

/**
 * One surah per worker. Bytes go into a `.part` file and are renamed only after the size is
 * verified, so a killed worker can never leave a half file that looks complete.
 */
class RecitationDownloadWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    companion object {
        const val KEY_ID = "download_id"
        const val KEY_URL = "download_url"
        const val KEY_TARGET = "download_target"
        const val KEY_EXPECTED = "download_expected"
        const val UNIQUE_PREFIX = "anis_dl_"
        const val CHANNEL_ID = "anis_downloads"
        const val NOTIFICATION_ID = 4200

        /** At most two downloads run at once; the rest wait their turn. */
        val concurrency = Semaphore(2)
        fun uniqueName(id: String) = UNIQUE_PREFIX + id
    }

    override suspend fun doWork(): Result = withContext(Dispatchers.IO) {
        val id = inputData.getString(KEY_ID) ?: return@withContext Result.failure()
        val url = inputData.getString(KEY_URL) ?: return@withContext Result.failure()
        val targetPath = inputData.getString(KEY_TARGET) ?: return@withContext Result.failure()
        val expected = inputData.getLong(KEY_EXPECTED, 0L)
        val db = AnisDatabase.getInstance(applicationContext)
        val target = File(targetPath)
        target.parentFile?.mkdirs()
        val part = File(target.parentFile, target.name + ".part")

        if (isStopped) return@withContext Result.failure()

        // Wi-Fi-only mode: on a metered connection the download is postponed instead of spending data.
        val wifiOnly = runCatching {
            (applicationContext as? com.example.AnisApplication)
                ?.preferencesRepo?.settingsFlow?.first()?.wifiOnlyDownloads ?: false
        }.getOrDefault(false)
        if (wifiOnly) {
            val cm = applicationContext.getSystemService(android.content.Context.CONNECTIVITY_SERVICE)
                as? android.net.ConnectivityManager
            val caps = cm?.activeNetwork?.let { cm.getNetworkCapabilities(it) }
            val unmetered = caps?.hasCapability(android.net.NetworkCapabilities.NET_CAPABILITY_NOT_METERED) == true
            if (!unmetered) return@withContext Result.retry()
        }

        val free = target.parentFile?.usableSpace ?: Long.MAX_VALUE
        if (expected > 0 && free < expected + expected / 5) {
            db.downloadDao().updateProgress(id, part.length(), expected, "FAILED")
            return@withContext Result.failure(workDataOf("reason" to "لا توجد مساحة كافية للتنزيل."))
        }

        concurrency.acquire()
        try {
            setForeground(foregroundInfo(id, target.name, 0))
            val client = OkHttpClient()
            var restarted = false
            while (true) {
                if (isStopped) return@withContext Result.retry()
                val already = if (part.exists()) part.length() else 0L
                val builder = Request.Builder().url(url)
                if (already > 0) builder.addHeader("Range", "bytes=$already-")
                client.newCall(builder.build()).execute().use { response ->
                    if (response.code == 416 && !restarted) {
                        // Range is beyond the remote file: drop the partial file and start over once.
                        part.delete()
                        restarted = true
                        return@use
                    }
                    if (!response.isSuccessful && response.code != 206) {
                        db.downloadDao().updateProgress(id, already, expected, "FAILED")
                        return@withContext Result.failure(workDataOf("reason" to "HTTP ${response.code}"))
                    }
                    val body = response.body
                    if (body == null) {
                        db.downloadDao().updateProgress(id, already, expected, "FAILED")
                        return@withContext Result.failure()
                    }
                    val append = response.code == 206 && already > 0
                    val bodyLength = body.contentLength()
                    val total = when {
                        append && bodyLength > 0 -> already + bodyLength
                        bodyLength > 0 -> bodyLength
                        else -> expected
                    }
                    var downloaded = if (append) already else 0L
                    var lastUpdate = 0L
                    body.byteStream().use { input ->
                        FileOutputStream(part, append).use { output ->
                            val buffer = ByteArray(32 * 1024)
                            while (true) {
                                if (isStopped) return@withContext Result.retry()
                                val read = input.read(buffer)
                                if (read < 0) break
                                output.write(buffer, 0, read)
                                downloaded += read
                                val now = System.currentTimeMillis()
                                if (now - lastUpdate > 400L) {
                                    lastUpdate = now
                                    db.downloadDao().updateProgress(id, downloaded, total, "DOWNLOADING")
                                    val pct = if (total > 0) ((downloaded * 100) / total).toInt() else 0
                                    setForeground(foregroundInfo(id, target.name, pct))
                                    setProgress(workDataOf("progress" to pct))
                                }
                            }
                            output.flush()
                        }
                    }
                    val verified = if (expected > 0) downloaded == expected else downloaded > 0
                    if (!verified) {
                        db.downloadDao().updateProgress(id, downloaded, expected.coerceAtLeast(total), "FAILED")
                        return@withContext Result.failure(workDataOf("reason" to "حجم غير مطابق"))
                    }
                    if (target.exists()) target.delete()
                    if (!part.renameTo(target)) {
                        db.downloadDao().updateProgress(id, downloaded, total, "FAILED")
                        return@withContext Result.failure()
                    }
                    db.downloadDao().updateProgress(id, target.length(), target.length(), "COMPLETED")
                    return@withContext Result.success()
                }
                if (restarted) continue
                return@withContext Result.retry()
            }
        } catch (t: Throwable) {
            if (isStopped) return@withContext Result.retry()
            db.downloadDao().updateProgress(id, part.length(), expected, "FAILED")
            return@withContext Result.failure(workDataOf("reason" to (t.localizedMessage ?: "خطأ")))
        } finally {
            concurrency.release()
        }
        @Suppress("UNREACHABLE_CODE")
        Result.retry()
    }

    private fun foregroundInfo(id: String, name: String, percent: Int): ForegroundInfo {
        ensureChannel()
        val open = PendingIntent.getActivity(
            applicationContext, 4300,
            Intent(applicationContext, MainActivity::class.java).putExtra("anis_nav_target", "downloads"),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
        val pause = PendingIntent.getBroadcast(
            applicationContext, 4301,
            Intent(applicationContext, DownloadControlReceiver::class.java)
                .setAction(DownloadControlReceiver.ACTION_PAUSE).putExtra(KEY_ID, id),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
        val cancel = PendingIntent.getBroadcast(
            applicationContext, 4302,
            Intent(applicationContext, DownloadControlReceiver::class.java)
                .setAction(DownloadControlReceiver.ACTION_CANCEL).putExtra(KEY_ID, id),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
        val notification = NotificationCompat.Builder(applicationContext, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_stat_anis)
            .setContentTitle("تنزيل التلاوة")
            .setContentText(if (percent > 0) "$name — $percent٪" else name)
            .setProgress(100, percent, percent <= 0)
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setContentIntent(open)
            .addAction(0, "إيقاف مؤقت", pause)
            .addAction(0, "إلغاء", cancel)
            .build()
        return ForegroundInfo(NOTIFICATION_ID, notification)
    }

    private fun ensureChannel() {
        val manager = applicationContext.getSystemService(NotificationManager::class.java) ?: return
        if (manager.getNotificationChannel(CHANNEL_ID) != null) return
        manager.createNotificationChannel(
            NotificationChannel(CHANNEL_ID, "تنزيل التلاوات", NotificationManager.IMPORTANCE_LOW).apply {
                setShowBadge(false)
                setSound(null, null)
            }
        )
    }
}

/** Pause and cancel actions on the download notification. */
class DownloadControlReceiver : BroadcastReceiver() {
    companion object {
        const val ACTION_PAUSE = "com.anis.download.PAUSE"
        const val ACTION_CANCEL = "com.anis.download.CANCEL"
    }

    override fun onReceive(context: Context, intent: Intent) {
        val id = intent.getStringExtra(RecitationDownloadWorker.KEY_ID) ?: return
        WorkManager.getInstance(context).cancelUniqueWork(RecitationDownloadWorker.uniqueName(id))
    }
}
