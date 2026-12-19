package com.example.notifications

import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.media.AudioAttributes
import android.media.AudioFocusRequest
import android.media.AudioManager
import android.media.MediaPlayer
import android.os.Build
import android.os.IBinder
import android.os.PowerManager
import androidx.core.app.NotificationCompat
import androidx.core.app.ServiceCompat
import androidx.core.content.ContextCompat
import com.example.AnisApplication
import com.example.MainActivity
import com.example.R
import com.example.data.local.AdhanToneHelper
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class AdhanPlaybackService : Service() {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val soundAttrs = AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_ALARM)
        .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH).build()
    private var player: MediaPlayer? = null
    private var preparation: Job? = null
    private var focusRequest: AudioFocusRequest? = null
    private var holdFocus = false
    private val focusListener = AudioManager.OnAudioFocusChangeListener { state ->
        if (state == AudioManager.AUDIOFOCUS_LOSS || state == AudioManager.AUDIOFOCUS_LOSS_TRANSIENT) {
            scope.launch { stopSelf() }
        }
    }
    private val audio by lazy { getSystemService(Context.AUDIO_SERVICE) as AudioManager }
    private val ambient by lazy { (application as AnisApplication).ambientSoundManager }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action != PLAY) {
            stopSelf()
            return START_NOT_STICKY
        }
        val prayer = intent.getStringExtra("prayer_name") ?: "الصلاة"
        val requestedTone = intent.getStringExtra("tone_id") ?: AdhanToneHelper.DEFAULT_TONE
        val tone = if (AdhanToneHelper.canPlayOffline(this, requestedTone)) requestedTone else AdhanToneHelper.DEFAULT_TONE
        val vol = intent.getFloatExtra("volume", .85f).coerceIn(0f, 1f)
        val target = PendingIntent.getActivity(this, 4050, Intent(this, MainActivity::class.java)
            .putExtra("anis_nav_target", "prayer"), PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT)
        val stop = PendingIntent.getService(this, 4051, Intent(this, javaClass).setAction(STOP),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT)
        val notif = NotificationCompat.Builder(this, PrayerNotificationChannels.CHANNEL_ADHAN_PLAYBACK)
            .setSmallIcon(R.drawable.ic_stat_anis)
            .setContentTitle("أذان صلاة $prayer")
            .setContentText(AdhanToneHelper.getTone(this, tone).title)
            .setContentIntent(target)
            .addAction(0, "إيقاف الصوت", stop)
            .setOngoing(true).setSilent(true).build()
        PrayerNotificationChannels.ensureCreated(this)
        try {
            ServiceCompat.startForeground(this, NOTIFICATION_ID, notif, ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK)
        } catch (_: RuntimeException) {
            stopSelf()
            return START_NOT_STICKY
        }
        releasePlayback()
        preparation = scope.launch {
            val source = withContext(Dispatchers.IO) { runCatching { AdhanToneHelper.ensureToneFile(this@AdhanPlaybackService, tone) }.getOrNull() }
            if (source == null || vol == 0f || !takeFocus()) {
                stopSelf(startId)
                return@launch
            }
            try {
                val next = MediaPlayer()
                player = next
                next.setAudioAttributes(soundAttrs)
                next.setWakeMode(applicationContext, PowerManager.PARTIAL_WAKE_LOCK)
                next.setDataSource(source.absolutePath)
                next.setVolume(vol, vol)
                next.setOnPreparedListener {
                    if (player == it) {
                        ambient.setAdhanPlaying(true)
                        runCatching { it.start() }.onFailure { stopSelf(startId) }
                    }
                }
                next.setOnCompletionListener { stopSelf(startId) }
                next.setOnErrorListener { _, _, _ -> stopSelf(startId); true }
                next.prepareAsync()
            } catch (_: Exception) { stopSelf(startId) }
        }
        return START_NOT_STICKY
    }

    @Suppress("DEPRECATION")
    private fun takeFocus(): Boolean {
        val result = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val request = AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN_TRANSIENT_MAY_DUCK)
                .setAudioAttributes(soundAttrs).setOnAudioFocusChangeListener(focusListener).build()
            focusRequest = request
            audio.requestAudioFocus(request)
        } else audio.requestAudioFocus(focusListener, AudioManager.STREAM_ALARM, AudioManager.AUDIOFOCUS_GAIN_TRANSIENT_MAY_DUCK)
        holdFocus = result == AudioManager.AUDIOFOCUS_REQUEST_GRANTED
        return holdFocus
    }

    @Suppress("DEPRECATION")
    private fun releasePlayback() {
        preparation?.cancel()
        preparation = null
        player?.let { runCatching { it.release() } }
        player = null
        ambient.setAdhanPlaying(false)
        if (holdFocus) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) focusRequest?.let { audio.abandonAudioFocusRequest(it) }
            else audio.abandonAudioFocus(focusListener)
        }
        holdFocus = false
        focusRequest = null
    }

    override fun onDestroy() {
        releasePlayback()
        scope.cancel()
        ServiceCompat.stopForeground(this, ServiceCompat.STOP_FOREGROUND_REMOVE)
        super.onDestroy()
    }

    companion object {
        private const val PLAY = "com.anis.PLAY_ADHAN"
        private const val STOP = "com.anis.STOP_ADHAN"
        private const val NOTIFICATION_ID = 5051
        fun start(context: Context, name: String, tone: String, volume: Float): Boolean = runCatching {
            ContextCompat.startForegroundService(context, Intent(context, AdhanPlaybackService::class.java).setAction(PLAY)
                .putExtra("prayer_name", name).putExtra("tone_id", tone).putExtra("volume", volume))
        }.isSuccess
    }
}
