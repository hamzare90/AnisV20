package com.example.audio

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.PorterDuff
import android.graphics.PorterDuffXfermode
import android.graphics.RectF
import android.view.View
import android.widget.RemoteViews
import androidx.annotation.OptIn
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import androidx.core.graphics.drawable.IconCompat
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.session.CommandButton
import androidx.media3.session.MediaNotification
import androidx.media3.session.MediaSession
import androidx.media3.session.MediaStyleNotificationHelper
import com.example.R
import com.google.common.collect.ImmutableList

/**
 * The app's own player in the notification shade: Anis colours and Arabic typography instead of
 * the platform default look. MediaSession behaviour is untouched; only the notification is drawn here.
 */
@OptIn(UnstableApi::class)
class AnisMediaNotificationProvider(private val context: Context) : MediaNotification.Provider {

    data class State(
        val title: String,
        val subtitle: String,
        val artwork: Bitmap?,
        val playing: Boolean,
        val progress: Int = 0,
        val durationMs: Int = 0
    )

    override fun createNotification(
        mediaSession: MediaSession,
        customLayout: ImmutableList<CommandButton>,
        actionFactory: MediaNotification.ActionFactory,
        onNotificationChangedCallback: MediaNotification.Provider.Callback
    ): MediaNotification {
        ensureChannel()
        val player = mediaSession.player
        val duration = player.duration.takeIf { it > 0 }?.toInt() ?: 0
        val state = State(
            title = player.mediaMetadata.title?.toString()?.trim().orEmpty()
                .ifBlank { context.getString(R.string.app_name) },
            subtitle = player.mediaMetadata.artist?.toString()?.trim().orEmpty(),
            artwork = artworkFor(player),
            playing = player.isPlaying,
            progress = if (duration > 0) ((player.currentPosition.toFloat() / duration) * 100).toInt().coerceIn(0, 100) else 0,
            durationMs = duration
        )
        val collapsed = buildViews(context, state, expanded = false)
        val expanded = buildViews(context, state, expanded = true)
        listOf(collapsed, expanded).forEach { views ->
            views.setOnClickPendingIntent(R.id.notif_play,
                actionFactory.createMediaActionPendingIntent(mediaSession, Player.COMMAND_PLAY_PAUSE.toLong()))
            views.setOnClickPendingIntent(R.id.notif_prev,
                actionFactory.createMediaActionPendingIntent(mediaSession, Player.COMMAND_SEEK_TO_PREVIOUS_MEDIA_ITEM.toLong()))
            views.setOnClickPendingIntent(R.id.notif_next,
                actionFactory.createMediaActionPendingIntent(mediaSession, Player.COMMAND_SEEK_TO_NEXT_MEDIA_ITEM.toLong()))
        }
        val playIcon = if (state.playing) R.drawable.ic_notif_pause else R.drawable.ic_notif_play
        val previous = actionFactory.createMediaAction(mediaSession,
            IconCompat.createWithResource(context, R.drawable.ic_notif_prev),
            context.getString(R.string.notif_prev_cd), Player.COMMAND_SEEK_TO_PREVIOUS_MEDIA_ITEM)
        val playPause = actionFactory.createMediaAction(mediaSession,
            IconCompat.createWithResource(context, playIcon),
            context.getString(R.string.notif_play_cd), Player.COMMAND_PLAY_PAUSE)
        val next = actionFactory.createMediaAction(mediaSession,
            IconCompat.createWithResource(context, R.drawable.ic_notif_next),
            context.getString(R.string.notif_next_cd), Player.COMMAND_SEEK_TO_NEXT_MEDIA_ITEM)
        val builder = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_stat_anis)
            .setContentTitle(state.title)
            .setContentText(state.subtitle)
            .setSubText(context.getString(R.string.app_name))
            .setContentIntent(mediaSession.sessionActivity)
            .setLargeIcon(state.artwork)
            .addAction(previous)
            .addAction(playPause)
            .addAction(next)
            .setCustomContentView(collapsed)
            .setCustomBigContentView(expanded)
            .setStyle(MediaStyleNotificationHelper.MediaStyle(mediaSession))
            .setColor(ContextCompat.getColor(context, R.color.anis_emerald))
            .setCategory(NotificationCompat.CATEGORY_TRANSPORT)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setOnlyAlertOnce(true)
            .setShowWhen(false)
            .setSilent(true)
            .setOngoing(state.playing)
        if (state.durationMs > 0) builder.setProgress(100, state.progress, false)
        return MediaNotification(NOTIFICATION_ID, builder.build())
    }

    override fun handleCustomCommand(session: MediaSession, action: String, extras: android.os.Bundle): Boolean = false

    private fun ensureChannel() {
        val manager = context.getSystemService(NotificationManager::class.java) ?: return
        if (manager.getNotificationChannel(CHANNEL_ID) != null) return
        val channel = NotificationChannel(
            CHANNEL_ID,
            context.getString(R.string.notif_channel_playback),
            NotificationManager.IMPORTANCE_LOW
        ).apply {
            description = context.getString(R.string.notif_channel_playback_desc)
            setShowBadge(false)
            setSound(null, null)
            enableVibration(false)
            lockscreenVisibility = Notification.VISIBILITY_PUBLIC
        }
        manager.createNotificationChannel(channel)
    }

    private fun artworkFor(player: Player): Bitmap? {
        val metadata = player.mediaMetadata
        val decoded = metadata.artworkData?.let { data ->
            runCatching { BitmapFactory.decodeByteArray(data, 0, data.size) }.getOrNull()
        } ?: metadata.artworkUri?.let { uri ->
            runCatching { context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it) } }.getOrNull()
        }
        val source = decoded ?: runCatching {
            BitmapFactory.decodeResource(context.resources, R.drawable.img_anis_logo_1797429141420)
        }.getOrNull()
        return source?.let { rounded(it) }
    }

    private fun rounded(source: Bitmap): Bitmap {
        val size = 192
        val scaled = if (source.width == size && source.height == size) source
        else Bitmap.createScaledBitmap(source, size, size, true)
        val output = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(output)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        canvas.drawRoundRect(RectF(0f, 0f, size.toFloat(), size.toFloat()), size * 0.22f, size * 0.22f, paint)
        paint.xfermode = PorterDuffXfermode(PorterDuff.Mode.SRC_IN)
        canvas.drawBitmap(scaled, 0f, 0f, paint)
        return output
    }

    companion object {
        const val CHANNEL_ID = "anis_playback"
        const val NOTIFICATION_ID = 4101

        fun buildViews(context: Context, state: State, expanded: Boolean): RemoteViews {
            val layout = if (expanded) R.layout.notification_media_expanded else R.layout.notification_media_collapsed
            val views = RemoteViews(context.packageName, layout)
            views.setTextViewText(R.id.notif_title, state.title)
            views.setTextViewText(R.id.notif_subtitle, state.subtitle)
            views.setViewVisibility(R.id.notif_subtitle, if (state.subtitle.isBlank()) View.GONE else View.VISIBLE)
            if (state.artwork != null) {
                views.setImageViewBitmap(R.id.notif_art, state.artwork)
            } else {
                views.setImageViewResource(R.id.notif_art, R.drawable.img_anis_logo_1797429141420)
            }
            views.setImageViewResource(R.id.notif_play,
                if (state.playing) R.drawable.ic_notif_pause else R.drawable.ic_notif_play)
            if (expanded) {
                views.setProgressBar(R.id.notif_progress, 100, state.progress, false)
                views.setViewVisibility(R.id.notif_progress, if (state.durationMs > 0) View.VISIBLE else View.INVISIBLE)
            }
            return views
        }
    }
}
