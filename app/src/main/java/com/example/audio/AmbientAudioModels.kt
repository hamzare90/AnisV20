package com.example.audio

import androidx.annotation.DrawableRes
import com.example.R
import kotlinx.serialization.Serializable

const val AMBIENT_VOLUME_MAX = 1.5f
const val MIX_HEADROOM = 0.96f

data class AmbientMixGains(val quran: Float, val channels: Map<AmbientSoundId, Float>)

enum class AmbientSoundId(
    val key: String,
    val titleAr: String,
    val titleEn: String,
    val subtitleAr: String,
    val subtitleEn: String,
    @DrawableRes val thumbnailRes: Int
) {
    RAIN(
        key = "rain",
        titleAr = "المطر",
        titleEn = "Rain",
        subtitleAr = "صوت أمطار هادئة",
        subtitleEn = "Calm rain",
        thumbnailRes = R.drawable.img_ambient_rain_1797427686036
    ),
    FIRE(
        key = "fire",
        titleAr = "النار",
        titleEn = "Fire",
        subtitleAr = "صوت احتراق الحطب والمدفأة",
        subtitleEn = "Crackling wood and hearth",
        thumbnailRes = R.drawable.img_ambient_fire_1797427688244
    ),
    OCEAN(
        key = "ocean",
        titleAr = "البحر",
        titleEn = "Ocean",
        subtitleAr = "صوت أمواج البحر",
        subtitleEn = "Waves on the shore",
        thumbnailRes = R.drawable.img_ambient_ocean_1797427687935
    ),
    BIRDS(
        key = "birds",
        titleAr = "الطيور",
        titleEn = "Birds",
        subtitleAr = "تغريد الطيور في الطبيعة",
        subtitleEn = "Birdsong in the open",
        thumbnailRes = R.drawable.img_ambient_birds_1797427689927
    ),
    THUNDER(
        key = "thunder",
        titleAr = "الرعد",
        titleEn = "Thunder",
        subtitleAr = "رعد بعيد ومطر غزير",
        subtitleEn = "Distant thunder and heavy rain",
        thumbnailRes = R.drawable.img_ambient_ocean_1797427687935
    )
}

enum class AmbientDownloadState {
    NOT_DOWNLOADED,
    DOWNLOADING,
    DOWNLOADED,
    ERROR
}

data class AmbientChannelState(
    val id: AmbientSoundId,
    val isPlaying: Boolean = false,
    val volume: Float = 0.35f,
    val isMuted: Boolean = false,
    val downloadState: AmbientDownloadState = AmbientDownloadState.NOT_DOWNLOADED,
    val downloadProgress: Int = 0,
    val errorMessage: String? = null
)

@Serializable
data class AmbientPreset(
    val id: String,
    val name: String,
    val nameEn: String = "",
    val quranVolume: Float = 0.92f,
    val volumes: Map<String, Float> = emptyMap(),
    val isBuiltIn: Boolean = false,
    val quranMuted: Boolean = false,
    val mutedChannels: Set<String> = emptySet(),
    val allChannelVolumes: Map<String, Float> = emptyMap()
)

@Serializable
data class PersistedAmbientMixerConfig(
    val quranVolume: Float = 0.92f,
    val isQuranMuted: Boolean = false,
    val preserveQuranClarity: Boolean = true,
    val animatedBackdropEnabled: Boolean = true,
    val activePresetId: String? = null,
    val channelVolumes: Map<String, Float> = emptyMap(),
    val mutedChannels: Set<String> = emptySet(),
    val playingChannels: Set<String> = emptySet()
)

object AmbientPresetsCatalog {
    val builtInPresets: List<AmbientPreset> = listOf(
        AmbientPreset(
            id = "rain_mood",
            name = "أجواء المطر",
            nameEn = "Rain ambience",
            quranVolume = 0.92f,
            volumes = mapOf("rain" to 0.46f, "ocean" to 0.14f),
            isBuiltIn = true
        ),
        AmbientPreset(
            id = "ocean_calm",
            name = "هدوء البحر",
            nameEn = "Sea calm",
            quranVolume = 0.92f,
            volumes = mapOf("ocean" to 0.48f, "birds" to 0.18f),
            isBuiltIn = true
        ),
        AmbientPreset(
            id = "nature_vibe",
            name = "أجواء الطبيعة",
            nameEn = "Nature ambience",
            quranVolume = 0.92f,
            volumes = mapOf("birds" to 0.42f, "thunder" to 0.34f, "rain" to 0.14f),
            isBuiltIn = true
        ),
        AmbientPreset(
            id = "quiet_night",
            name = "ليلة هادئة",
            nameEn = "Quiet night",
            quranVolume = 0.95f,
            volumes = mapOf("rain" to 0.28f, "fire" to 0.24f),
            isBuiltIn = true
        ),
        AmbientPreset(
            id = "fire_mood",
            name = "أجواء النار",
            nameEn = "Fire ambience",
            quranVolume = 0.92f,
            volumes = mapOf("fire" to 0.48f, "rain" to 0.16f),
            isBuiltIn = true
        )
    )
}

data class AmbientMixerState(
    val quranVolume: Float = 0.92f,
    val isQuranMuted: Boolean = false,
    val preserveQuranClarity: Boolean = true,
    val animatedBackdropEnabled: Boolean = true,
    val activePresetId: String? = null,
    val channels: Map<AmbientSoundId, AmbientChannelState> = AmbientSoundId.entries.associateWith {
        AmbientChannelState(id = it)
    },
    val customPresets: List<AmbientPreset> = emptyList(),
    val globalError: String? = null
) {
    val playingChannels: List<AmbientChannelState>
        get() = channels.values.filter { it.isPlaying }

    val activeCount: Int
        get() = channels.values.count { it.isPlaying && !it.isMuted }

    val anyAmbientPlaying: Boolean
        get() = channels.values.any { it.isPlaying }

    val effectiveQuranVolume: Float
        get() = if (isQuranMuted) 0f else quranVolume.coerceIn(0f, 1f)

    fun mixGains(quranActive: Boolean): AmbientMixGains {
        val quran = if (quranActive) effectiveQuranVolume else 0f
        val requested = channels.mapValues { (_, ch) ->
            if (!ch.isPlaying || ch.isMuted) 0f else ch.volume.coerceIn(0f, AMBIENT_VOLUME_MAX) / AMBIENT_VOLUME_MAX
        }
        val totalAmbient = requested.values.sum()
        // Retain each channel's level relative to the others, reducing the whole bed when necessary.
        val clarityScale = if (preserveQuranClarity && quran > 0f && totalAmbient > 0f) {
            (quran * 0.87f / totalAmbient).coerceAtMost(1f)
        } else 1f
        val total = quran + totalAmbient * clarityScale
        val safetyScale = if (total > MIX_HEADROOM) MIX_HEADROOM / total else 1f
        return AmbientMixGains(quran * safetyScale, requested.mapValues { it.value * clarityScale * safetyScale })
    }

    fun effectiveAmbientVolume(id: AmbientSoundId, quranActive: Boolean): Float =
        mixGains(quranActive).channels[id] ?: 0f
}
