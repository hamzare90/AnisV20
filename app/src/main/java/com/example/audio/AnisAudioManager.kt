package com.example.audio

import android.content.ComponentName
import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.Uri
import android.os.Bundle
import androidx.core.content.ContextCompat
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.PlaybackException
import androidx.media3.common.PlaybackParameters
import androidx.media3.common.Player
import androidx.media3.session.MediaController
import androidx.media3.session.SessionCommand
import androidx.media3.session.SessionToken
import com.example.data.local.AnisDatabase
import com.example.data.local.QuranMetadata
import com.example.data.model.AyahItem
import com.example.data.model.AyahTiming
import com.example.data.model.MoshafEdition
import com.example.data.model.RadioStation
import com.example.data.model.ReciterItem
import com.example.data.model.UiState
import com.example.data.preferences.UserPreferencesRepository
import com.example.data.preferences.UserSettings
import com.example.data.repository.LibraryRepository
import com.example.data.repository.QuranRepository
import com.example.data.repository.RecitersRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.File

enum class RepeatSetting(val label: String, val labelEn: String) {
    NONE("بدون تكرار", "No repeat"),
    REPEAT_SURAH("تكرار السورة", "Repeat surah"),
    CONTINUOUS_ALL("تشغيل متواصل", "Continuous play"),
    REPEAT_AYAH("تكرار الآية الحالية", "Repeat ayah")
}

data class AudioTrackInfo(
    val title: String,
    val subtitle: String,
    val reciterId: Int = 0,
    val moshafId: Int = 0,
    val surahNumber: Int = 0,
    val serverUrl: String = "",
    val uri: String = "",
    val isRadio: Boolean = false,
    val isOfflineFile: Boolean = false
)

data class AudioPlayerState(
    val isVisible: Boolean = false,
    val isPlaying: Boolean = false,
    val isBuffering: Boolean = false,
    val isRadio: Boolean = false,
    val radioStatusText: String = "",
    val currentTrack: AudioTrackInfo? = null,
    val queue: List<AudioTrackInfo> = emptyList(),
    val currentIndex: Int = 0,
    val positionMs: Long = 0L,
    val durationMs: Long = 0L,
    val playbackSpeed: Float = 1.0f,
    val repeatSetting: RepeatSetting = RepeatSetting.CONTINUOUS_ALL,
    val sleepTimerRemainingSec: Int? = null,
    val activeAyahTimings: List<AyahTiming> = emptyList(),
    val activeSurahAyahs: List<AyahItem> = emptyList(),
    val activeAyahNumber: Int? = null,
    val hifzLoopEnabled: Boolean = false,
    val hifzStartAyah: Int = 1,
    val hifzEndAyah: Int = 5,
    val hifzRepeatTarget: Int = 3, // 0 = continuous
    val hifzCompletedLoops: Int = 0,
    val errorMessage: String? = null
)

class AnisAudioManager(
    private val context: Context,
    private val db: AnisDatabase,
    private val quranRepo: QuranRepository,
    private val recitersRepo: RecitersRepository,
    private val libraryRepo: LibraryRepository,
    private val prefsRepo: UserPreferencesRepository,
    private val ambientSoundManager: AmbientSoundManager? = null
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var controller: MediaController? = null
    private var isConnecting = false
    private val pendingActions = mutableListOf<(MediaController) -> Unit>()
    private var progressJob: Job? = null
    private var sleepJob: Job? = null
    private var reconnectJob: Job? = null
    private var controllerReconnectJob: Job? = null
    private var radioReconnectAttempts = 0
    private var verseFetchJob: Job? = null
    private var currentQuranVolume = 0.92f

    private companion object {
        const val MAX_RADIO_RECONNECTS = 6
        const val MAX_CONTROLLER_RECONNECTS = 5
    }

    private val _state = MutableStateFlow(AudioPlayerState())
    val state: StateFlow<AudioPlayerState> = _state.asStateFlow()

    init {
        ambientSoundManager?.attachQuranSync(
            isQuranPlaying = { controller?.playWhenReady == true || _state.value.isPlaying },
            onApplyQuranVolume = { vol -> setQuranVolume(vol) }
        )
    }

    private fun withController(action: (MediaController) -> Unit) {
        val current = controller
        if (current != null) {
            action(current)
            return
        }
        pendingActions.add(action)
        if (isConnecting) return
        isConnecting = true
        runCatching {
            val sessionToken = SessionToken(context, ComponentName(context, AnisPlaybackService::class.java))
            val future = MediaController.Builder(context, sessionToken)
                .setListener(object : MediaController.Listener {
                    override fun onDisconnected(controller: MediaController) {
                        if (this@AnisAudioManager.controller === controller) {
                            this@AnisAudioManager.controller = null
                            _state.update { it.copy(isPlaying = false, isBuffering = false) }
                            scheduleControllerReconnect()
                        }
                    }
                })
                .buildAsync()
            future.addListener({
                isConnecting = false
                val mc = runCatching { future.get() }.getOrNull()
                if (mc != null) {
                    controller = mc
                    attachListener(mc)
                    applyQuranVolumeToController(mc, currentQuranVolume)
                    val queued = pendingActions.toList()
                    pendingActions.clear()
                    queued.forEach { it(mc) }
                } else {
                    pendingActions.clear()
                }
            }, ContextCompat.getMainExecutor(context))
        }.onFailure {
            isConnecting = false
            pendingActions.clear()
        }
    }

    private fun attachListener(player: Player) {
        player.addListener(object : Player.Listener {
            override fun onPlayWhenReadyChanged(playWhenReady: Boolean, reason: Int) {
                ambientSoundManager?.onQuranPlaybackStateChanged()
            }

            override fun onIsPlayingChanged(isPlaying: Boolean) {
                _state.update {
                    it.copy(
                        isPlaying = isPlaying,
                        radioStatusText = if (it.isRadio && isPlaying) "بث مباشر متصل" else it.radioStatusText
                    )
                }
                ambientSoundManager?.onQuranPlaybackStateChanged()
                if (isPlaying && _state.value.isRadio) radioReconnectAttempts = 0
                if (isPlaying) startProgressPolling() else saveCurrentPosition()
            }

            override fun onPlaybackStateChanged(playbackState: Int) {
                val buffering = playbackState == Player.STATE_BUFFERING
                _state.update {
                    it.copy(
                        isBuffering = buffering,
                        radioStatusText = when {
                            it.isRadio && buffering -> "جاري الاتصال بالبث..."
                            it.isRadio && player.isPlaying -> "بث مباشر متصل"
                            else -> it.radioStatusText
                        }
                    )
                }
                if (playbackState == Player.STATE_ENDED && _state.value.sleepTimerRemainingSec == -1) {
                    pause()
                    _state.update { it.copy(sleepTimerRemainingSec = null) }
                }
            }

            override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int) {
                val idx = player.currentMediaItemIndex
                val q = _state.value.queue
                val track = q.getOrNull(idx)
                if (track != null) {
                    _state.update {
                        it.copy(
                            currentIndex = idx,
                            currentTrack = track,
                            activeAyahNumber = 1,
                            hifzLoopEnabled = false,
                            hifzCompletedLoops = 0
                        )
                    }
                    if (!track.isRadio && track.surahNumber > 0) {
                        fetchTimingsAndAyahs(track.surahNumber, track.moshafId)
                        persistLastListened(track, 0L)
                    }
                }
            }

            override fun onPlayerError(error: PlaybackException) {
                val current = _state.value
                if (current.isRadio && current.currentTrack != null) {
                    _state.update { it.copy(radioStatusText = "انقطع البث، جاري إعادة الاتصال...") }
                    scheduleRadioReconnect(current.currentTrack)
                } else {
                    _state.update {
                        it.copy(
                            isBuffering = false,
                            errorMessage = "تعذر تشغيل المقطع الصوتي. تحقق من الاتصال أو حمّل السورة."
                        )
                    }
                }
            }
        })
    }

    private fun scheduleControllerReconnect() {
        if (controllerReconnectJob?.isActive == true) return
        controllerReconnectJob = scope.launch {
            repeat(MAX_CONTROLLER_RECONNECTS) { attempt ->
                delay((1_000L shl attempt.coerceAtMost(4)).coerceAtMost(15_000L))
                if (controller != null) return@launch
                withController { }
                if (controller != null) return@launch
            }
        }
    }

    private fun hasNetwork(): Boolean {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager ?: return true
        val caps = cm.getNetworkCapabilities(cm.activeNetwork) ?: return false
        return caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
    }

    /** Exponential backoff, a bounded number of attempts and a connectivity check before each try. */
    private fun scheduleRadioReconnect(track: AudioTrackInfo) {
        reconnectJob?.cancel()
        if (radioReconnectAttempts >= MAX_RADIO_RECONNECTS) {
            _state.update {
                it.copy(isRadio = false, isBuffering = false, radioStatusText = "تعذر الاتصال بالبث. حاول مرة أخرى.")
            }
            return
        }
        val attempt = radioReconnectAttempts++
        val backoff = (2_000L shl attempt.coerceAtMost(4)).coerceAtMost(60_000L)
        reconnectJob = scope.launch {
            delay(backoff)
            if (!_state.value.isRadio || _state.value.currentTrack?.uri != track.uri) return@launch
            if (!hasNetwork()) {
                scheduleRadioReconnect(track)
                return@launch
            }
            _state.update { it.copy(radioStatusText = "إعادة الاتصال بالبث… (${attempt + 1})") }
            playRadio(RadioStation(track.reciterId, track.title, track.uri))
        }
    }

    fun setQuranVolume(volume: Float) {
        currentQuranVolume = volume.coerceIn(0f, 1f)
        controller?.let { applyQuranVolumeToController(it, currentQuranVolume) }
    }

    private fun applyQuranVolumeToController(mc: MediaController, vol: Float) {
        runCatching {
            val args = Bundle().apply { putFloat(AnisPlaybackService.ARG_VOLUME, vol) }
            mc.sendCustomCommand(
                SessionCommand(AnisPlaybackService.CMD_SET_QURAN_VOLUME, Bundle.EMPTY),
                args
            )
        }
    }

    fun ensureReadyFromLastSession(settings: UserSettings, reciters: List<ReciterItem>) {
        if (_state.value.currentTrack != null) return
        val matchedReciter = reciters.firstOrNull { it.id == settings.lastReciterId }
        val reciter = matchedReciter ?: ReciterItem(
            id = settings.lastReciterId,
            name = settings.lastReciterName,
            letter = settings.lastReciterName.take(1),
            moshafList = listOf(
                MoshafEdition(
                    id = settings.lastMoshafId,
                    name = settings.lastMoshafName,
                    serverUrl = settings.lastServerUrl,
                    surahTotal = 114,
                    availableSurahs = (1..114).toList()
                )
            )
        )
        val moshaf = reciter.moshafList.firstOrNull { it.id == settings.lastMoshafId } ?: reciter.moshafList.first()
        val available = moshaf.availableSurahs.ifEmpty { (1..114).toList() }
        val startIdx = available.indexOf(settings.lastSurahNumber).coerceAtLeast(0)
        scope.launch {
            val tracks = buildQueueTracks(reciter, moshaf, available)
            val currentTrack = tracks.getOrNull(startIdx) ?: return@launch
            _state.update {
                it.copy(
                    isVisible = false,
                    isRadio = false,
                    queue = tracks,
                    currentIndex = startIdx,
                    currentTrack = currentTrack,
                    positionMs = settings.lastPositionMs,
                    activeAyahNumber = 1
                )
            }
            fetchTimingsAndAyahs(currentTrack.surahNumber, currentTrack.moshafId)
        }
    }

    fun playSurah(
        reciter: ReciterItem,
        moshaf: MoshafEdition,
        surahNumber: Int,
        startPositionMs: Long = 0L
    ) {
        val available = moshaf.availableSurahs.ifEmpty { (1..114).toList() }
        val startIndex = available.indexOf(surahNumber).coerceAtLeast(0)

        scope.launch {
            val queueTracks = buildQueueTracks(reciter, moshaf, available)
            playQueueInternal(queueTracks, startIndex, startPositionMs)
            libraryRepo.logActivity(
                title = "استماع: سورة ${QuranMetadata.getSurah(surahNumber).arabicName}",
                subtitle = reciter.name,
                type = "AUDIO"
            )
        }
    }

    private suspend fun buildQueueTracks(
        reciter: ReciterItem,
        moshaf: MoshafEdition,
        surahs: List<Int>
    ): List<AudioTrackInfo> {
        return surahs.map { sNum ->
            val surahInfo = QuranMetadata.getSurah(sNum)
            val downloaded = db.downloadDao().getCompletedDownload(reciter.id, moshaf.id, sNum)
            val localFile = downloaded?.localFilePath?.let { File(it) }?.takeIf { it.exists() && it.length() > 0 }
            val uri = localFile?.let { Uri.fromFile(it).toString() } ?: moshaf.buildAudioUrl(sNum)
            AudioTrackInfo(
                title = "سورة ${surahInfo.arabicName}",
                subtitle = "${reciter.name} • ${moshaf.name}",
                reciterId = reciter.id,
                moshafId = moshaf.id,
                surahNumber = sNum,
                serverUrl = moshaf.serverUrl,
                uri = uri,
                isRadio = false,
                isOfflineFile = localFile != null
            )
        }
    }

    fun playTracksQueue(tracks: List<AudioTrackInfo>, startIndex: Int = 0, startPosMs: Long = 0L) {
        if (tracks.isEmpty()) return
        scope.launch {
            playQueueInternal(tracks, startIndex.coerceIn(0, tracks.lastIndex), startPosMs)
        }
    }

    private fun buildMediaItem(track: AudioTrackInfo): MediaItem {
        return MediaItem.Builder()
            .setUri(track.uri)
            .setMediaId("${track.reciterId}_${track.moshafId}_${track.surahNumber}")
            .setMediaMetadata(
                MediaMetadata.Builder()
                    .setTitle(track.title)
                    .setArtist(track.subtitle)
                    .setAlbumTitle("أنيس القرآن الكريم")
                    .setExtras(Bundle().apply { putInt("surahNumber", track.surahNumber) })
                    .build()
            )
            .build()
    }

    private fun playQueueInternal(tracks: List<AudioTrackInfo>, startIndex: Int, startPosMs: Long) {
        reconnectJob?.cancel()
        val currentTrack = tracks[startIndex]
        _state.update {
            it.copy(
                isVisible = true,
                isRadio = false,
                radioStatusText = "",
                queue = tracks,
                currentIndex = startIndex,
                currentTrack = currentTrack,
                errorMessage = null,
                activeAyahTimings = emptyList(),
                activeSurahAyahs = emptyList(),
                activeAyahNumber = 1,
                hifzLoopEnabled = false,
                hifzCompletedLoops = 0
            )
        }
        if (currentTrack.surahNumber > 0) {
            fetchTimingsAndAyahs(currentTrack.surahNumber, currentTrack.moshafId)
            persistLastListened(currentTrack, startPosMs)
        }

        withController { mc ->
            val mediaItems = tracks.map { buildMediaItem(it) }
            mc.setMediaItems(mediaItems, startIndex, startPosMs)
            applyRepeatModeToPlayer(mc, _state.value.repeatSetting)
            mc.playbackParameters = PlaybackParameters(_state.value.playbackSpeed)
            applyQuranVolumeToController(mc, currentQuranVolume)
            mc.prepare()
            mc.play()
        }
    }

    fun playRadio(station: RadioStation) {
        reconnectJob?.cancel()
        val track = AudioTrackInfo(
            title = station.name,
            subtitle = "إذاعة مباشرة • بث حي",
            reciterId = station.id,
            uri = station.streamUrl,
            isRadio = true
        )
        _state.update {
            it.copy(
                isVisible = true,
                isRadio = true,
                radioStatusText = "جاري الاتصال بالبث...",
                currentTrack = track,
                queue = listOf(track),
                currentIndex = 0,
                activeAyahTimings = emptyList(),
                activeSurahAyahs = emptyList(),
                activeAyahNumber = null,
                errorMessage = null
            )
        }
        scope.launch {
            libraryRepo.logActivity(title = station.name, subtitle = "بث إذاعي مباشر", type = "RADIO")
        }

        withController { mc ->
            val item = MediaItem.Builder()
                .setUri(station.streamUrl)
                .setMediaMetadata(
                    MediaMetadata.Builder()
                        .setTitle(station.name)
                        .setArtist("إذاعة أنيس المباشرة")
                        .build()
                )
                .build()

            mc.setMediaItem(item)
            mc.repeatMode = Player.REPEAT_MODE_OFF
            applyQuranVolumeToController(mc, currentQuranVolume)
            mc.prepare()
            mc.play()
        }
    }

    fun togglePlayPause() {
        val snap = _state.value
        val mc = controller
        if (mc == null || mc.mediaItemCount == 0) {
            if (snap.queue.isNotEmpty() && !snap.isRadio) {
                playQueueInternal(snap.queue, snap.currentIndex.coerceIn(0, snap.queue.lastIndex), snap.positionMs)
                return
            }
        }
        if (mc == null) return
        if (mc.isPlaying) mc.pause() else mc.play()
    }

    fun pause() {
        controller?.pause()
    }

    fun seekTo(positionMs: Long) {
        val clamped = positionMs.coerceAtLeast(0L)
        controller?.seekTo(clamped)
        _state.update { it.copy(positionMs = clamped) }
    }

    fun seekBy(deltaMs: Long) {
        val mc = controller ?: return
        val target = (mc.currentPosition + deltaMs).coerceIn(0L, mc.duration.coerceAtLeast(0L))
        mc.seekTo(target)
    }

    fun skipToNext() {
        val mc = controller
        if (mc != null && mc.hasNextMediaItem()) {
            mc.seekToNextMediaItem()
        } else {
            val q = _state.value.queue
            val nextIdx = _state.value.currentIndex + 1
            if (nextIdx in q.indices) {
                playQueueInternal(q, nextIdx, 0L)
            }
        }
    }

    fun skipToPrevious() {
        val mc = controller
        if (mc != null && mc.hasPreviousMediaItem()) {
            mc.seekToPreviousMediaItem()
        } else {
            val q = _state.value.queue
            val prevIdx = _state.value.currentIndex - 1
            if (prevIdx in q.indices) {
                playQueueInternal(q, prevIdx, 0L)
            }
        }
    }

    fun jumpToQueueIndex(index: Int) {
        val q = _state.value.queue
        if (index !in q.indices) return
        val mc = controller
        if (mc != null && mc.mediaItemCount == q.size) {
            mc.seekTo(index, 0L)
            mc.play()
        } else {
            playQueueInternal(q, index, 0L)
        }
    }

    fun addSurahToQueue(surahNumber: Int) {
        val current = _state.value.currentTrack ?: return
        if (current.isRadio || surahNumber !in 1..114) return
        scope.launch {
            val info = QuranMetadata.getSurah(surahNumber)
            val downloaded = db.downloadDao().getCompletedDownload(current.reciterId, current.moshafId, surahNumber)
            val localFile = downloaded?.localFilePath?.let { File(it) }?.takeIf { it.exists() && it.length() > 0 }
            val padded = surahNumber.toString().padStart(3, '0')
            val cleanBase = current.serverUrl.trimEnd('/')
            val uri = localFile?.let { Uri.fromFile(it).toString() } ?: "$cleanBase/$padded.mp3"
            val newTrack = AudioTrackInfo(
                title = "سورة ${info.arabicName}",
                subtitle = current.subtitle,
                reciterId = current.reciterId,
                moshafId = current.moshafId,
                surahNumber = surahNumber,
                serverUrl = current.serverUrl,
                uri = uri,
                isRadio = false,
                isOfflineFile = localFile != null
            )
            _state.update { it.copy(queue = it.queue + newTrack) }
            controller?.addMediaItem(buildMediaItem(newTrack))
        }
    }

    fun removeQueueItem(index: Int) {
        val q = _state.value.queue
        if (q.size <= 1 || index !in q.indices) return
        val curIdx = _state.value.currentIndex
        val updated = q.toMutableList().apply { removeAt(index) }
        val nextCurIdx = when {
            index < curIdx -> curIdx - 1
            index == curIdx -> curIdx.coerceAtMost(updated.lastIndex)
            else -> curIdx
        }
        _state.update {
            it.copy(
                queue = updated,
                currentIndex = nextCurIdx,
                currentTrack = updated.getOrNull(nextCurIdx)
            )
        }
        val mc = controller
        if (mc != null && index < mc.mediaItemCount) {
            mc.removeMediaItem(index)
        }
    }

    fun moveQueueItem(fromIndex: Int, toIndex: Int) {
        val q = _state.value.queue
        if (fromIndex !in q.indices || toIndex !in q.indices || fromIndex == toIndex) return
        val curIdx = _state.value.currentIndex
        val mutable = q.toMutableList()
        val moved = mutable.removeAt(fromIndex)
        mutable.add(toIndex, moved)
        val newCurIdx = when (curIdx) {
            fromIndex -> toIndex
            in (toIndex until fromIndex) -> curIdx + 1
            in ((fromIndex + 1)..toIndex) -> curIdx - 1
            else -> curIdx
        }
        _state.update {
            it.copy(
                queue = mutable,
                currentIndex = newCurIdx
            )
        }
        val mc = controller
        if (mc != null && fromIndex < mc.mediaItemCount && toIndex < mc.mediaItemCount) {
            mc.moveMediaItem(fromIndex, toIndex)
        }
    }

    fun saveCurrentQueueAsPlaylist(name: String) {
        val tracks = _state.value.queue.filter { !it.isRadio && it.surahNumber > 0 }
        if (tracks.isEmpty()) return
        val cleanName = name.trim().ifBlank { "قائمة استماع أنيس" }
        scope.launch {
            val playlistId = libraryRepo.createPlaylist(cleanName)
            tracks.take(30).forEach { track ->
                val reciterName = track.subtitle.substringBefore(" • ")
                val moshafName = track.subtitle.substringAfter(" • ", "")
                libraryRepo.addTrackToPlaylist(
                    playlistId = playlistId,
                    reciterId = track.reciterId,
                    reciterName = reciterName,
                    moshafId = track.moshafId,
                    moshafName = moshafName,
                    surahNumber = track.surahNumber,
                    audioUrl = track.uri
                )
            }
        }
    }

    fun jumpToAyah(ayahNumber: Int) {
        val timings = _state.value.activeAyahTimings
        val timing = timings.firstOrNull { it.ayah == ayahNumber }
        if (timing != null) {
            seekTo(timing.startTimeMs)
            return
        }
        val ayahs = _state.value.activeSurahAyahs
        val dur = _state.value.durationMs
        if (ayahs.isNotEmpty() && dur > 0L) {
            val clampedAyah = ayahNumber.coerceIn(1, ayahs.size)
            val estMs = ((clampedAyah - 1).toFloat() / ayahs.size.toFloat() * dur).toLong()
            seekTo(estMs)
            _state.update { it.copy(activeAyahNumber = clampedAyah) }
        }
    }

    fun nextAyah() {
        val current = _state.value.activeAyahNumber ?: 1
        jumpToAyah(current + 1)
    }

    fun previousAyah() {
        val current = _state.value.activeAyahNumber ?: 1
        if (current > 1) jumpToAyah(current - 1)
    }

    fun setPlaybackSpeed(speed: Float) {
        val clamped = speed.coerceIn(0.75f, 1.5f)
        controller?.playbackParameters = PlaybackParameters(clamped)
        _state.update { it.copy(playbackSpeed = clamped) }
    }

    fun cycleRepeatSetting() {
        val entries = RepeatSetting.entries
        val current = _state.value
        val next = (1..entries.size).map { entries[(entries.indexOf(current.repeatSetting) + it) % entries.size] }
            .first { it != RepeatSetting.REPEAT_AYAH || current.activeAyahTimings.isNotEmpty() }
        _state.update { it.copy(repeatSetting = next) }
        controller?.let { applyRepeatModeToPlayer(it, next) }
    }

    fun setRepeatSetting(setting: RepeatSetting) {
        _state.update { it.copy(repeatSetting = setting) }
        controller?.let { applyRepeatModeToPlayer(it, setting) }
    }

    fun configureHifzRange(enabled: Boolean, startAyah: Int, endAyah: Int, repeatTarget: Int) {
        val timings = _state.value.activeAyahTimings
        val maxAyah = timings.maxOfOrNull { it.ayah } ?: 286
        val safeStart = startAyah.coerceIn(1, maxAyah)
        val safeEnd = endAyah.coerceIn(safeStart, maxAyah)
        val safeRepeat = repeatTarget.coerceAtLeast(0)
        _state.update {
            it.copy(
                hifzLoopEnabled = enabled,
                hifzStartAyah = safeStart,
                hifzEndAyah = safeEnd,
                hifzRepeatTarget = safeRepeat,
                hifzCompletedLoops = 0
            )
        }
        if (enabled && timings.isNotEmpty()) {
            val startTiming = timings.firstOrNull { it.ayah >= safeStart } ?: timings.first()
            val mc = controller
            if (mc != null) {
                val endTiming = timings.lastOrNull { it.ayah <= safeEnd } ?: timings.last()
                val pos = mc.currentPosition
                if (pos < startTiming.startTimeMs || pos > endTiming.endTimeMs) {
                    mc.seekTo(startTiming.startTimeMs)
                }
            }
        }
    }

    private fun applyRepeatModeToPlayer(player: Player, setting: RepeatSetting) {
        player.repeatMode = when (setting) {
            RepeatSetting.NONE -> Player.REPEAT_MODE_OFF
            RepeatSetting.REPEAT_SURAH -> Player.REPEAT_MODE_ONE
            RepeatSetting.CONTINUOUS_ALL -> Player.REPEAT_MODE_ALL
            RepeatSetting.REPEAT_AYAH -> Player.REPEAT_MODE_ONE
        }
    }

    fun setSleepTimerMinutes(minutes: Int?) {
        sleepJob?.cancel()
        if (minutes == null) {
            _state.update { it.copy(sleepTimerRemainingSec = null) }
            return
        }
        if (minutes == -1) {
            _state.update { it.copy(sleepTimerRemainingSec = -1) }
            return
        }
        _state.update { it.copy(sleepTimerRemainingSec = minutes * 60) }
        sleepJob = scope.launch {
            while (true) {
                delay(1000L)
                val rem = _state.value.sleepTimerRemainingSec ?: break
                if (rem <= 1) {
                    pause()
                    _state.update { it.copy(sleepTimerRemainingSec = null) }
                    break
                } else {
                    _state.update { it.copy(sleepTimerRemainingSec = rem - 1) }
                }
            }
        }
    }

    fun dismissError() {
        _state.update { it.copy(errorMessage = null) }
    }

    private fun fetchTimingsAndAyahs(surahNumber: Int, moshafId: Int) {
        verseFetchJob?.cancel()
        _state.update { it.copy(activeAyahTimings = emptyList(), activeSurahAyahs = emptyList(), activeAyahNumber = null) }
        verseFetchJob = scope.launch {
            launch {
                val timings = recitersRepo.getAyatTimings(surahNumber, moshafId)
                _state.update { state ->
                    if (state.currentTrack?.surahNumber != surahNumber || state.currentTrack.moshafId != moshafId) state
                    else state.copy(activeAyahTimings = timings)
                }
            }
            launch {
                val res = quranRepo.getSurahAyahs(surahNumber)
                if (res is UiState.Success) _state.update { state ->
                    if (state.currentTrack?.surahNumber != surahNumber || state.currentTrack.moshafId != moshafId) state
                    else state.copy(activeSurahAyahs = res.data)
                }
            }
        }
    }

    private fun startProgressPolling() {
        progressJob?.cancel()
        progressJob = scope.launch {
            while (true) {
                var pollTight = false
                val mc = controller
                if (mc != null && mc.isPlaying) {
                    val pos = mc.currentPosition.coerceAtLeast(0L)
                    val dur = mc.duration.coerceAtLeast(0L)
                    val stateSnapshot = _state.value
                    val timings = stateSnapshot.activeAyahTimings
                    val currentAyah = when {
                        timings.isNotEmpty() -> timings.firstOrNull { pos in it.startTimeMs..it.endTimeMs }?.ayah
                        stateSnapshot.activeSurahAyahs.isNotEmpty() && dur > 0L -> {
                            val totalAyahs = stateSnapshot.activeSurahAyahs.size
                            (((pos.toFloat() / dur.toFloat()) * totalAyahs).toInt() + 1).coerceIn(1, totalAyahs)
                        }
                        else -> stateSnapshot.activeAyahNumber
                    }

                    if (stateSnapshot.hifzLoopEnabled && timings.isNotEmpty()) {
                        val startTiming = timings.firstOrNull { it.ayah >= stateSnapshot.hifzStartAyah } ?: timings.first()
                        val endTiming = timings.lastOrNull { it.ayah <= stateSnapshot.hifzEndAyah } ?: timings.last()
                        if (pos >= endTiming.endTimeMs - 90L) {
                            val target = stateSnapshot.hifzRepeatTarget
                            val nextCompleted = stateSnapshot.hifzCompletedLoops + 1
                            if (target == 0 || nextCompleted < target) {
                                mc.seekTo(startTiming.startTimeMs)
                                _state.update { it.copy(hifzCompletedLoops = nextCompleted) }
                            } else {
                                mc.pause()
                                _state.update { it.copy(hifzLoopEnabled = false, hifzCompletedLoops = 0) }
                            }
                        }
                    } else if (stateSnapshot.repeatSetting == RepeatSetting.REPEAT_AYAH && timings.isNotEmpty()) {
                        val active = stateSnapshot.activeAyahNumber ?: currentAyah
                        val activeTiming = timings.firstOrNull { it.ayah == active }
                        if (activeTiming != null && pos >= activeTiming.endTimeMs - 80L) {
                            mc.seekTo(activeTiming.startTimeMs)
                        }
                    }

                    val repeatBoundary = when {
                        stateSnapshot.hifzLoopEnabled ->
                            timings.firstOrNull { it.ayah == currentAyah }?.endTimeMs
                        stateSnapshot.repeatSetting == RepeatSetting.REPEAT_AYAH ->
                            timings.firstOrNull { it.ayah == (stateSnapshot.activeAyahNumber ?: currentAyah ?: -1) }?.endTimeMs
                        else -> null
                    }
                    pollTight = repeatBoundary != null && (repeatBoundary - pos) in 0L..1_500L

                    _state.update {
                        it.copy(
                            positionMs = pos,
                            durationMs = dur,
                            activeAyahNumber = currentAyah ?: it.activeAyahNumber
                        )
                    }
                } else {
                    break
                }
                // 40 ms only while a repeat boundary is close so the next ayah never leaks;
                // the idle rate stays at 300 ms.
                delay(if (pollTight) 40L else 300L)
            }
        }
    }

    private fun saveCurrentPosition() {
        val current = _state.value
        val track = current.currentTrack ?: return
        if (!track.isRadio && track.surahNumber > 0) {
            persistLastListened(track, controller?.currentPosition ?: current.positionMs)
        }
    }

    private fun persistLastListened(track: AudioTrackInfo, posMs: Long) {
        scope.launch {
            val reciterName = track.subtitle.substringBefore(" • ")
            val moshafName = track.subtitle.substringAfter(" • ", "")
            val surahName = QuranMetadata.getSurah(track.surahNumber).arabicName
            prefsRepo.saveLastListened(
                reciterId = track.reciterId,
                reciterName = reciterName,
                moshafId = track.moshafId,
                moshafName = moshafName,
                serverUrl = track.serverUrl,
                surahNumber = track.surahNumber,
                surahName = surahName,
                positionMs = posMs
            )
        }
    }
}
