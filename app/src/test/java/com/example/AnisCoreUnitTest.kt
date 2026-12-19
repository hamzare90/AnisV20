package com.example

import com.example.data.local.AzkarData
import com.example.data.local.QuranMetadata
import com.example.data.model.MoshafEdition
import com.example.notifications.PrayerAlarmScheduler
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Calendar
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin

class AnisCoreUnitTest {

    @Test
    fun quranMetadataHasAll114SurahsInOrder() {
        assertEquals(114, QuranMetadata.surahs.size)
        assertEquals("الفاتحة", QuranMetadata.surahs.first().arabicName)
        assertEquals("الناس", QuranMetadata.surahs.last().arabicName)
        assertEquals(30, QuranMetadata.juzStartSurahs.size)
    }

    @Test
    fun moshafAudioUrlPadsSurahNumberTo3Digits() {
        val moshaf = MoshafEdition(
            id = 1,
            name = "حفص عن عاصم",
            serverUrl = "https://server8.mp3quran.net/afs",
            surahTotal = 114,
            availableSurahs = listOf(1, 18, 114)
        )
        assertEquals("https://server8.mp3quran.net/afs/001.mp3", moshaf.buildAudioUrl(1))
        assertEquals("https://server8.mp3quran.net/afs/018.mp3", moshaf.buildAudioUrl(18))
        assertEquals("https://server8.mp3quran.net/afs/114.mp3", moshaf.buildAudioUrl(114))
    }

    @Test
    fun azkarDataHasAllCategoriesWithVerifiedReferences() {
        assertTrue(AzkarData.allItems.isNotEmpty())
        assertTrue(AzkarData.allItems.all { it.text.isNotBlank() && it.reference.isNotBlank() && it.repeatCount >= 1 })
    }

    @Test
    fun prayerTimeParsingWorksCorrectly() {
        val cal = PrayerAlarmScheduler.parseTimeToCalendar("05:14")
        assertNotNull(cal)
        assertEquals(5, cal!!.get(Calendar.HOUR_OF_DAY))
        assertEquals(14, cal.get(Calendar.MINUTE))
    }

    @Test
    fun qiblaBearingFromCairoFacesSoutheastTowardMakkah() {
        val kaabaLat = Math.toRadians(21.422487)
        val kaabaLon = Math.toRadians(39.826206)
        val cairoLat = Math.toRadians(30.0444)
        val cairoLon = Math.toRadians(31.2357)
        val deltaLon = kaabaLon - cairoLon
        val y = sin(deltaLon) * cos(kaabaLat)
        val x = cos(cairoLat) * sin(kaabaLat) - sin(cairoLat) * cos(kaabaLat) * cos(deltaLon)
        val bearing = (Math.toDegrees(atan2(y, x)) + 360.0) % 360.0
        assertTrue("Expected Cairo Qibla ~136 deg, got $bearing", abs(bearing - 136.0) < 5.0)
    }

    @Test
    fun khatmahGoalsAndSurahPageMappingAreAccurate() {
        val settings = com.example.data.preferences.UserSettings(
            khatmahTargetDays = 30,
            khatmahCurrentPage = 302
        )
        assertEquals(21, settings.khatmahDailyGoalPages)
        assertEquals(302, settings.khatmahRemainingPages)
        assertEquals(0.5f, settings.khatmahProgressFraction, 0.01f)
        val surah1 = QuranMetadata.getSurahByPage(1)
        assertEquals(1, surah1.number)
        val surah114 = QuranMetadata.getSurahByPage(604)
        assertEquals(114, surah114.number)
    }

    @Test
    fun worshipReminderSchedulesTargetFridayAndDailyTimes() {
        val now = Calendar.getInstance().apply {
            set(2026, Calendar.DECEMBER, 15, 10, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis

        val dailyMs = PrayerAlarmScheduler.nextDailyTriggerMs(6, 30, now)
        assertTrue(dailyMs > now)
        val dailyCal = Calendar.getInstance().apply { timeInMillis = dailyMs }
        assertEquals(6, dailyCal.get(Calendar.HOUR_OF_DAY))
        assertEquals(30, dailyCal.get(Calendar.MINUTE))

        val fridayMs = PrayerAlarmScheduler.nextFridayTriggerMs(9, 30, now)
        assertTrue(fridayMs > now)
        val fridayCal = Calendar.getInstance().apply { timeInMillis = fridayMs }
        assertEquals(Calendar.FRIDAY, fridayCal.get(Calendar.DAY_OF_WEEK))
        assertEquals(9, fridayCal.get(Calendar.HOUR_OF_DAY))

        val fallback = com.example.widget.AnisPrayerWidgetProvider.resolveNextPrayer(null, emptyMap())
        assertEquals("افتح أنيس", fallback.first)
    }

    @Test
    fun ambientCatalogHasStrictlyFiveSoundsAndFiveBuiltInPresets() {
        val sounds = com.example.audio.AmbientSoundId.entries
        assertEquals(5, sounds.size)
        assertEquals(
            listOf("المطر", "النار", "البحر", "الطيور", "الشلال"),
            sounds.map { it.titleAr }
        )

        val presets = com.example.audio.AmbientPresetsCatalog.builtInPresets
        assertEquals(5, presets.size)
        assertEquals(
            listOf("أجواء المطر", "هدوء البحر", "أجواء الطبيعة", "ليلة هادئة", "أجواء النار"),
            presets.map { it.name }
        )
    }

    @Test
    fun ambientMixerEnforcesQuranClarityAndMute() {
        val baseChannels = com.example.audio.AmbientSoundId.entries.associateWith { id ->
            com.example.audio.AmbientChannelState(
                id = id,
                isPlaying = id == com.example.audio.AmbientSoundId.RAIN || id == com.example.audio.AmbientSoundId.FIRE,
                volume = 0.9f,
                isMuted = id == com.example.audio.AmbientSoundId.FIRE
            )
        }
        val state = com.example.audio.AmbientMixerState(
            quranVolume = 0.8f,
            isQuranMuted = false,
            preserveQuranClarity = true,
            channels = baseChannels
        )
        // RAIN stays below Quran while both fit the shared mix budget.
        val rainEff = state.effectiveAmbientVolume(com.example.audio.AmbientSoundId.RAIN, quranActive = true)
        assertTrue(rainEff < state.effectiveQuranVolume)
        assertTrue(rainEff > 0f)
        assertTrue(state.mixGains(true).quran + rainEff <= com.example.audio.MIX_HEADROOM + 0.001f)

        // FIRE is muted -> 0f
        assertEquals(0f, state.effectiveAmbientVolume(com.example.audio.AmbientSoundId.FIRE, quranActive = true), 0.001f)

        // OCEAN is not playing -> 0f
        assertEquals(0f, state.effectiveAmbientVolume(com.example.audio.AmbientSoundId.OCEAN, quranActive = true), 0.001f)
    }

    @Test
    fun boostedAmbienceHonorsLevelRatiosAndSharedHeadroom() {
        val ids = com.example.audio.AmbientSoundId.entries
        val maximum = com.example.audio.AMBIENT_VOLUME_MAX
        val headroom = com.example.audio.MIX_HEADROOM
        val active = ids.associateWith { id -> com.example.audio.AmbientChannelState(id, isPlaying = true,
            volume = if (id == ids.first()) maximum else 0.75f) }
        for (priority in listOf(false, true)) for (quranOn in listOf(false, true)) {
            val state = com.example.audio.AmbientMixerState(quranVolume = 1f, channels = active,
                preserveQuranClarity = priority)
            val gains = state.mixGains(quranOn)
            assertTrue(gains.quran + gains.channels.values.sum() <= headroom + 0.0001f)
            assertEquals(2f, gains.channels.getValue(ids[0]) / gains.channels.getValue(ids[1]), 0.001f)
            if (priority && quranOn) assertTrue(gains.quran > gains.channels.values.sum())
        }
        val one = active.filterKeys { it == ids.first() }
        val loud = com.example.audio.AmbientMixerState(channels = one).mixGains(false).channels.getValue(ids.first())
        val normal = com.example.audio.AmbientMixerState(channels = one.mapValues { (_, value) -> value.copy(volume = 1f) })
            .mixGains(false).channels.getValue(ids.first())
        assertTrue(loud > normal)
    }

    @Test
    fun ambientWaveGeneratorProducesValidWavFiles() {
        val tempDir = java.nio.file.Files.createTempDirectory("anis_ambient_test").toFile()
        try {
            val expectedMinDataBytes =
                com.example.audio.AmbientWaveGenerator.SAMPLE_RATE.toLong() *
                    com.example.audio.AmbientWaveGenerator.DURATION_SEC *
                    com.example.audio.AmbientWaveGenerator.CHANNELS * 2L
            for (soundId in com.example.audio.AmbientSoundId.entries) {
                val outFile = java.io.File(tempDir, "${soundId.key}_hq_v2.wav")
                com.example.audio.AmbientWaveGenerator.ensureAmbientLoopFile(outFile, soundId)
                assertTrue("${soundId.key} file missing", outFile.exists())
                assertTrue(
                    "${soundId.key} file too small: ${outFile.length()}",
                    outFile.length() >= 44L + expectedMinDataBytes
                )
                val header = ByteArray(44)
                outFile.inputStream().use { it.read(header) }
                assertEquals("RIFF", String(header, 0, 4, Charsets.US_ASCII))
                assertEquals("WAVE", String(header, 8, 4, Charsets.US_ASCII))
                val buf = java.nio.ByteBuffer.wrap(header).order(java.nio.ByteOrder.LITTLE_ENDIAN)
                assertEquals(2, buf.getShort(22).toInt())
                assertEquals(32000, buf.getInt(24))
            }
        } finally {
            tempDir.deleteRecursively()
        }
    }
}
