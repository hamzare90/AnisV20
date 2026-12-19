package com.example.audio

import android.content.Context
import android.net.Uri
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import com.example.R
import com.example.data.preferences.UserPreferencesRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.File
import kotlin.math.abs

/**
 * Manages the 5 ambient ExoPlayer channels independently from Android AudioFocus
 * so Quran recitation stays primary, supports simultaneous multi-channel mixing,
 * smooth volume crossfades, offline downloads, presets, and DataStore persistence.
 */
class AmbientSoundManager(
    private val context: Context,
    private val prefsRepo: UserPreferencesRepository
) {
    private val json = Json { ignoreUnknownKeys = true }
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    private val players = mutableMapOf<AmbientSoundId, ExoPlayer>()
    private val startingJobs = mutableMapOf<AmbientSoundId, Job>()
    private val stopJobs = mutableMapOf<AmbientSoundId, Job>()
    private var mixerFade: Job? = null
    private var lastAppliedQuranGain = 0f
    private var quranVolumeListener: ((Float) -> Unit)? = null
    private var isQuranPlayingProvider: () -> Boolean = { false }
    private var pausedChannelsBySystemFocus = setOf<AmbientSoundId>()
    private var systemDuckMultiplier = 1.0f
    private var adhanDuckMultiplier = 1.0f

    private fun isArabicUi(): Boolean =
        context.resources.configuration.locales.get(0)?.language?.let { it == "ar" } ?: true

    private fun playbackErrorMessage(id: AmbientSoundId, detail: String?): String =
        if (isArabicUi()) "تعذر تشغيل صوت ${id.titleAr}: ${detail ?: "خطأ"}"
        else "Could not play ${id.titleEn}: ${detail ?: "unknown error"}"

    private fun saveErrorMessage(id: AmbientSoundId, detail: String?): String =
        if (isArabicUi()) "فشل حفظ صوت ${id.titleAr}: ${detail ?: "خطأ تخزين"}"
        else "Could not save ${id.titleEn}: ${detail ?: "storage error"}"

    private val _state = MutableStateFlow(AmbientMixerState())
    val state: StateFlow<AmbientMixerState> = _state.asStateFlow()

    init {
        refreshDownloadStatuses()
        restorePersistedMixer()
    }

    fun attachQuranSync(
        isQuranPlaying: () -> Boolean,
        onApplyQuranVolume: (Float) -> Unit
    ) {
        isQuranPlayingProvider = isQuranPlaying
        quranVolumeListener = onApplyQuranVolume
        onApplyQuranVolume(lastAppliedQuranGain)
        rebalanceAllActiveChannels(smooth = false)
    }

    fun onQuranPlaybackStateChanged() {
        rebalanceAllActiveChannels(smooth = true)
    }

    fun refreshDownloadStatuses() {
        _state.update { current ->
            val updated = current.channels.mapValues { (id, ch) ->
                val offlineFile = getOfflineFile(id)
                val isSaved = offlineFile.exists() && offlineFile.length() >= 1_024L
                ch.copy(
                    downloadState = when {
                        ch.downloadState == AmbientDownloadState.DOWNLOADING -> AmbientDownloadState.DOWNLOADING
                        isSaved -> AmbientDownloadState.DOWNLOADED
                        else -> AmbientDownloadState.NOT_DOWNLOADED
                    },
                    downloadProgress = if (isSaved) 100 else ch.downloadProgress
                )
            }
            current.copy(channels = updated)
        }
    }

    private fun restorePersistedMixer() {
        scope.launch {
            val s = runCatching { prefsRepo.settingsFlow.first() }.getOrNull() ?: return@launch
            val savedConfig = s.ambientMixerJson.takeIf { it.isNotBlank() }?.let {
                runCatching { json.decodeFromString<PersistedAmbientMixerConfig>(it) }.getOrNull()
            }
            val savedPresets = s.ambientCustomPresetsJson.takeIf { it.isNotBlank() }?.let {
                runCatching { json.decodeFromString<List<AmbientPreset>>(it) }.getOrNull()
            }.orEmpty()

            if (savedConfig != null) {
                _state.update { current ->
                    val nextChannels = current.channels.mapValues { (id, ch) ->
                        val vol = savedConfig.channelVolumes[id.key]?.coerceIn(0f, AMBIENT_VOLUME_MAX) ?: ch.volume
                        val muted = savedConfig.mutedChannels.contains(id.key)
                        ch.copy(volume = vol, isMuted = muted, isPlaying = false)
                    }
                    current.copy(
                        quranVolume = savedConfig.quranVolume.coerceIn(0f, 1f),
                        isQuranMuted = savedConfig.isQuranMuted,
                        preserveQuranClarity = savedConfig.preserveQuranClarity,
                        animatedBackdropEnabled = savedConfig.animatedBackdropEnabled,
                        activePresetId = savedConfig.activePresetId,
                        channels = nextChannels,
                        customPresets = savedPresets
                    )
                }
                rebalanceAllActiveChannels(smooth = false)
            } else if (savedPresets.isNotEmpty()) {
                _state.update { it.copy(customPresets = savedPresets) }
            }
        }
    }

    fun toggleSound(id: AmbientSoundId) {
        val current = _state.value.channels[id] ?: return
        if (current.isPlaying || startingJobs[id]?.isActive == true) {
            stopSound(id)
        } else {
            startSound(id)
        }
    }

    fun startSound(id: AmbientSoundId) {
        stopJobs.remove(id)?.cancel()
        if (startingJobs[id]?.isActive == true) return
        val start = scope.launch(start = CoroutineStart.LAZY) {
            try {
                val playFile = resolvePlayableFile(id)
                _state.update { state ->
                    val ch = state.channels[id] ?: return@update state
                    state.copy(
                        channels = state.channels + (id to ch.copy(isPlaying = true, errorMessage = null)),
                        globalError = null
                    )
                }
                val player = getOrCreatePlayer(id)
                val currentUri = player.currentMediaItem?.localConfiguration?.uri?.toString()
                val targetUri = Uri.fromFile(playFile).toString()
                if (currentUri != targetUri) {
                    player.setMediaItem(MediaItem.fromUri(targetUri))
                    player.prepare()
                }
                player.volume = 0f
                player.playWhenReady = true
                rebalanceAllActiveChannels(smooth = true)
                persistConfig()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _state.update { state ->
                    val ch = state.channels[id] ?: return@update state
                    state.copy(
                        channels = state.channels + (
                            id to ch.copy(
                                isPlaying = false,
                                errorMessage = playbackErrorMessage(id, e.localizedMessage)
                            )
                        )
                    )
                }
            }
        }
        startingJobs[id] = start
        start.start()
    }

    fun stopSound(id: AmbientSoundId) {
        startingJobs.remove(id)?.cancel()
        if (stopJobs[id]?.isActive == true) return
        val ch = _state.value.channels[id] ?: return
        if (!ch.isPlaying) return

        _state.update { state -> state.copy(channels = state.channels + (id to ch.copy(isPlaying = false))) }
        rebalanceAllActiveChannels(smooth = true)
        stopJobs[id] = scope.launch {
            delay(325L)
            players.remove(id)?.let { runCatching { it.release() } }
            rebalanceAllActiveChannels(smooth = true)
            persistConfig()
        }
    }

    fun stopAllAmbientSounds() {
        AmbientSoundId.entries.forEach { id ->
            startingJobs.remove(id)?.cancel()
            stopJobs.remove(id)?.cancel()
            players[id]?.let { p ->
                runCatching {
                    p.pause()
                    p.release()
                }
            }
            players.remove(id)
        }
        pausedChannelsBySystemFocus = emptySet()
        _state.update { state ->
            state.copy(
                activePresetId = null,
                channels = state.channels.mapValues { (_, ch) -> ch.copy(isPlaying = false) }
            )
        }
        rebalanceAllActiveChannels(smooth = true)
        persistConfig()
    }

    fun setChannelVolume(id: AmbientSoundId, volume: Float) {
        val clamped = volume.coerceIn(0f, AMBIENT_VOLUME_MAX)
        _state.update { state ->
            val ch = state.channels[id] ?: return@update state
            state.copy(
                activePresetId = null,
                channels = state.channels + (id to ch.copy(volume = clamped, isMuted = if (clamped > 0f) false else ch.isMuted))
            )
        }
        rebalanceAllActiveChannels(smooth = false)
        persistConfig()
    }

    fun toggleChannelMute(id: AmbientSoundId) {
        _state.update { state ->
            val ch = state.channels[id] ?: return@update state
            state.copy(
                channels = state.channels + (id to ch.copy(isMuted = !ch.isMuted))
            )
        }
        rebalanceAllActiveChannels(smooth = true)
        persistConfig()
    }

    fun setQuranVolume(volume: Float) {
        val clamped = volume.coerceIn(0f, 1f)
        _state.update {
            it.copy(
                quranVolume = clamped,
                isQuranMuted = if (clamped > 0f) false else it.isQuranMuted
            )
        }
        rebalanceAllActiveChannels(smooth = false)
        persistConfig()
    }

    fun toggleQuranMute() {
        _state.update { it.copy(isQuranMuted = !it.isQuranMuted) }
        rebalanceAllActiveChannels(smooth = true)
        persistConfig()
    }

    fun toggleQuranClarityPriority() {
        _state.update { it.copy(preserveQuranClarity = !it.preserveQuranClarity) }
        rebalanceAllActiveChannels(smooth = true)
        persistConfig()
    }

    fun toggleAnimatedBackdrop() {
        _state.update { it.copy(animatedBackdropEnabled = !it.animatedBackdropEnabled) }
        persistConfig()
    }

    fun applyPreset(preset: AmbientPreset) {
        _state.update { state ->
            val updatedChannels = state.channels.mapValues { (id, ch) ->
                val targetVol = preset.allChannelVolumes[id.key] ?: preset.volumes[id.key]
                if (targetVol != null) {
                    ch.copy(volume = targetVol.coerceIn(0f, AMBIENT_VOLUME_MAX), isMuted = id.key in preset.mutedChannels)
                } else {
                    ch
                }
            }
            state.copy(
                quranVolume = preset.quranVolume.coerceIn(0f, 1f),
                isQuranMuted = preset.quranMuted,
                activePresetId = preset.id,
                channels = updatedChannels
            )
        }

        // Start channels included in preset, smoothly stop others
        AmbientSoundId.entries.forEach { id ->
            val shouldPlay = preset.volumes.containsKey(id.key)
            val isCurrentlyPlaying = _state.value.channels[id]?.isPlaying == true
            if (shouldPlay && !isCurrentlyPlaying) {
                startSound(id)
            } else if (!shouldPlay && (isCurrentlyPlaying || startingJobs[id]?.isActive == true)) {
                stopSound(id)
            }
        }
        rebalanceAllActiveChannels(smooth = true)
        persistConfig()
    }

    fun saveCurrentAsPreset(name: String) {
        val cleanName = name.trim().ifBlank { "مزيجي المفضل" }
        val snap = _state.value
        val activeMap = snap.channels.values
            .filter { it.isPlaying }
            .associate { it.id.key to it.volume }

        val newPreset = AmbientPreset(
            id = "custom_${System.currentTimeMillis()}",
            name = cleanName,
            quranVolume = snap.quranVolume,
            volumes = activeMap,
            isBuiltIn = false,
            quranMuted = snap.isQuranMuted,
            mutedChannels = snap.channels.values.filter { it.isMuted }.map { it.id.key }.toSet(),
            allChannelVolumes = snap.channels.values.associate { it.id.key to it.volume }
        )
        _state.update {
            it.copy(
                activePresetId = newPreset.id,
                customPresets = listOf(newPreset) + it.customPresets
            )
        }
        persistCustomPresets()
        persistConfig()
    }

    fun deleteCustomPreset(presetId: String) {
        _state.update {
            it.copy(
                activePresetId = if (it.activePresetId == presetId) null else it.activePresetId,
                customPresets = it.customPresets.filterNot { p -> p.id == presetId }
            )
        }
        persistCustomPresets()
        persistConfig()
    }

    fun downloadAmbientSound(id: AmbientSoundId) {
        scope.launch {
            _state.update { state ->
                val ch = state.channels[id] ?: return@update state
                state.copy(
                    channels = state.channels + (
                        id to ch.copy(
                            downloadState = AmbientDownloadState.DOWNLOADING,
                            downloadProgress = 5,
                            errorMessage = null
                        )
                    )
                )
            }
            val result = withContext(Dispatchers.IO) {
                runCatching {
                    val target = getOfflineFile(id)
                    copyBundledRecording(target, id) { pct ->
                        _state.update { state ->
                            val ch = state.channels[id] ?: return@update state
                            state.copy(
                                channels = state.channels + (id to ch.copy(downloadProgress = pct))
                            )
                        }
                    }
                    target
                }
            }
            result.onSuccess {
                _state.update { state ->
                    val ch = state.channels[id] ?: return@update state
                    state.copy(
                        channels = state.channels + (
                            id to ch.copy(
                                downloadState = AmbientDownloadState.DOWNLOADED,
                                downloadProgress = 100,
                                errorMessage = null
                            )
                        )
                    )
                }
            }.onFailure { err ->
                _state.update { state ->
                    val ch = state.channels[id] ?: return@update state
                    state.copy(
                        channels = state.channels + (
                            id to ch.copy(
                                downloadState = AmbientDownloadState.ERROR,
                                errorMessage = saveErrorMessage(id, err.localizedMessage)
                            )
                        )
                    )
                }
            }
        }
    }

    fun deleteOfflineAmbientSound(id: AmbientSoundId) {
        val file = getOfflineFile(id)
        if (file.exists()) file.delete()
        _state.update { state ->
            val ch = state.channels[id] ?: return@update state
            state.copy(
                channels = state.channels + (
                    id to ch.copy(
                        downloadState = AmbientDownloadState.NOT_DOWNLOADED,
                        downloadProgress = 0
                    )
                )
            )
        }
    }

    fun downloadAllAmbientSounds() {
        AmbientSoundId.entries.forEach { id ->
            val ch = _state.value.channels[id]
            if (ch?.downloadState != AmbientDownloadState.DOWNLOADED) {
                downloadAmbientSound(id)
            }
        }
    }

    fun setAdhanPlaying(playing: Boolean) {
        adhanDuckMultiplier = if (playing) 0.15f else 1.0f
        rebalanceAllActiveChannels(smooth = true)
    }

    fun onSystemAudioFocusLost(duckOnly: Boolean) {
        if (duckOnly) {
            systemDuckMultiplier = 0.28f
            rebalanceAllActiveChannels(smooth = true)
        } else {
            val activeNow = _state.value.channels.values.filter { it.isPlaying }.map { it.id }.toSet()
            if (activeNow.isNotEmpty()) {
                pausedChannelsBySystemFocus = activeNow
                activeNow.forEach { id ->
                    players[id]?.pause()
                }
                _state.update { state ->
                    state.copy(
                        channels = state.channels.mapValues { (id, ch) ->
                            if (activeNow.contains(id)) ch.copy(isPlaying = false) else ch
                        }
                    )
                }
            }
        }
    }

    fun onSystemAudioFocusGained() {
        systemDuckMultiplier = 1.0f
        val toResume = pausedChannelsBySystemFocus
        pausedChannelsBySystemFocus = emptySet()
        if (toResume.isNotEmpty()) {
            toResume.forEach { startSound(it) }
        } else {
            rebalanceAllActiveChannels(smooth = true)
        }
    }

    fun releaseAll() {
        startingJobs.values.forEach { it.cancel() }
        startingJobs.clear()
        stopJobs.values.forEach { it.cancel() }
        stopJobs.clear()
        mixerFade?.cancel()
        mixerFade = null
        players.values.forEach { runCatching { it.release() } }
        players.clear()
    }

    private fun getOfflineFile(id: AmbientSoundId): File {
        val dir = File(context.filesDir, "ambient_sounds").apply { mkdirs() }
        val legacy = File(dir, "${id.key}.wav")
        if (legacy.exists()) runCatching { legacy.delete() }
        return File(dir, "${id.key}_recorded_v2.ogg")
    }

    private suspend fun resolvePlayableFile(id: AmbientSoundId): File = withContext(Dispatchers.IO) {
        val offline = getOfflineFile(id)
        if (offline.exists() && offline.length() >= 1_024L) return@withContext offline
        val cache = File(context.cacheDir, "ambient_stream").apply { mkdirs() }
        File(cache, "${id.key}_quranify_v1.mp3").also { copyBundledRecording(it, id) }
    }

    private fun copyBundledRecording(target: File, id: AmbientSoundId, progress: ((Int) -> Unit)? = null) {
        if (target.exists() && target.length() >= 1_024L) { progress?.invoke(100); return }
        val resId = when (id) {
            AmbientSoundId.RAIN -> R.raw.quranify_rain
            AmbientSoundId.FIRE -> R.raw.quranify_fire
            AmbientSoundId.OCEAN -> R.raw.quranify_beach
            AmbientSoundId.BIRDS -> R.raw.quranify_birds
            AmbientSoundId.THUNDER -> R.raw.quranify_thunder
        }
        val staging = File.createTempFile("ambient_", ".tmp", target.parentFile)
        try {
            context.resources.openRawResource(resId).use { input -> staging.outputStream().use { input.copyTo(it) } }
            check(staging.renameTo(target)) { "تعذر حفظ الصوت" }
            progress?.invoke(100)
        } finally { staging.delete() }
    }

    private fun getOrCreatePlayer(id: AmbientSoundId): ExoPlayer {
        return players[id] ?: ExoPlayer.Builder(context)
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setContentType(C.AUDIO_CONTENT_TYPE_MUSIC)
                    .setUsage(C.USAGE_MEDIA)
                    .build(),
                false // Do NOT compete with Quran ExoPlayer for AudioFocus
            )
            .build()
            .apply {
                repeatMode = Player.REPEAT_MODE_ALL
                // Keep the CPU awake for local ambient playback while the screen is off.
                setWakeMode(C.WAKE_MODE_LOCAL)
                players[id] = this
            }
    }

    private fun rebalanceAllActiveChannels(smooth: Boolean) {
        mixerFade?.cancel()
        val snap = _state.value
        val quranActive = isQuranPlayingProvider()
        val gains = snap.mixGains(quranActive)
        // Prepare Quran gain for starts from Bluetooth/lock screen before it becomes audible.
        val targetQuran = if (quranActive) gains.quran else snap.mixGains(true).quran
        val targets = players.keys.associateWith { (gains.channels[it] ?: 0f) * systemDuckMultiplier * adhanDuckMultiplier }
        val from = players.mapValues { it.value.volume }
        val fromQuran = lastAppliedQuranGain
        fun apply(quran: Float, channels: Map<AmbientSoundId, Float>) {
            // Attenuate first, then raise remaining tracks. This avoids transient overshoot when moving sliders.
            if (quran < lastAppliedQuranGain) applyQuranGain(quran)
            channels.forEach { (id, v) -> players[id]?.let { if (v < it.volume) it.volume = v } }
            if (quran > lastAppliedQuranGain) applyQuranGain(quran)
            channels.forEach { (id, v) -> players[id]?.let { if (v > it.volume) it.volume = v } }
        }
        if (!smooth || quranActive && from.values.sum() + fromQuran > MIX_HEADROOM) {
            apply(targetQuran, targets)
            return
        }
        mixerFade = scope.launch {
            for (step in 1..10) {
                val t = step / 10f
                val ramped = targets.mapValues { (id, target) ->
                    val previous = from[id] ?: 0f
                    previous + (target - previous) * t
                }
                apply(fromQuran + (targetQuran - fromQuran) * t, ramped)
                delay(27L)
            }
        }
    }

    private fun applyQuranGain(value: Float) {
        lastAppliedQuranGain = value
        quranVolumeListener?.invoke(value)
    }

    private fun persistConfig() {
        val snap = _state.value
        val cfg = PersistedAmbientMixerConfig(
            quranVolume = snap.quranVolume,
            isQuranMuted = snap.isQuranMuted,
            preserveQuranClarity = snap.preserveQuranClarity,
            animatedBackdropEnabled = snap.animatedBackdropEnabled,
            activePresetId = snap.activePresetId,
            channelVolumes = snap.channels.mapKeys { it.key.key }.mapValues { it.value.volume },
            mutedChannels = snap.channels.values.filter { it.isMuted }.map { it.id.key }.toSet(),
            playingChannels = snap.channels.values.filter { it.isPlaying }.map { it.id.key }.toSet()
        )
        scope.launch {
            runCatching { prefsRepo.saveAmbientMixerJson(json.encodeToString(cfg)) }
        }
    }

    private fun persistCustomPresets() {
        val presets = _state.value.customPresets
        scope.launch {
            runCatching { prefsRepo.saveAmbientCustomPresetsJson(json.encodeToString(presets)) }
        }
    }
}
