package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.AdhanToneHelper
import com.example.data.local.AnisDatabase
import com.example.data.local.CachedSurahEntity
import com.example.data.model.AyahItem
import com.example.data.model.PrayerTimesDay
import com.example.data.model.UiState
import com.example.data.preferences.UserSettings
import com.example.data.remote.ConnectivityObserver
import com.example.data.remote.NetworkModule
import com.example.data.repository.QuranRepository
import com.example.notifications.PrayerAlarmScheduler
import com.example.notifications.PrayerNotificationChannels
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.flow.first
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "ar")
class AnisServiceRobolectricTest {

    @Test
    fun defaultAdhanAndAmbientAreBundledRecordings() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        assertEquals("makkah_style", AdhanToneHelper.DEFAULT_TONE)
        assertEquals(12, AdhanToneHelper.recordings.size)
        val resourceIds = listOf(R.raw.ambient_rain, R.raw.ambient_fire, R.raw.ambient_ocean,
            R.raw.ambient_birds, R.raw.ambient_waterfall) + AdhanToneHelper.recordings.values.mapNotNull { it.raw }
        resourceIds.forEach { id ->
            val bytes = context.resources.openRawResource(id).use { it.readBytes() }
            assertTrue(bytes.size > 10_000)
            val header = String(bytes, 0, 4, Charsets.US_ASCII)
            val brand = if (bytes.size > 8) String(bytes, 4, 4, Charsets.US_ASCII) else ""
            assertTrue("unexpected container $header", header == "OggS" || header.startsWith("ID3") || brand == "ftyp")
        }
        val cached = AdhanToneHelper.ensureToneFile(context, AdhanToneHelper.DEFAULT_TONE)
        assertTrue(cached.name.endsWith(".ogg"))
        assertEquals("OggS", cached.inputStream().use { String(it.readNBytes(4), Charsets.US_ASCII) })
    }

    @Test
    fun commonsCatalogAcceptsOnlyVerifiedItemVersionsAndLicenses() {
        val payload = javaClass.classLoader!!.getResourceAsStream("adhan-commons-api.json")!!
            .bufferedReader().use { it.readText() }
        val api = com.example.data.local.AdhanCommonsCatalogue
        assertEquals(3, api.parse(payload).size)
        assertEquals(0, api.parse(payload.replace("upload.wikimedia.org", "example.invalid")).size)
        val corrupted = payload.replace(api.aaqib.sha1, "0".repeat(40))
        assertFalse(api.parse(corrupted).containsKey(api.aaqib))
        val wrongLicense = payload.replace("CC BY 3.0", "CC BY-NC-ND 3.0")
        assertFalse(api.parse(wrongLicense).containsKey(api.madinah))
        assertEquals("CC BY-SA 4.0", AdhanToneHelper.recordings.getValue("commons_aaqib").licenseLabel)
    }

    @Test
    fun defaultAdhanIsPersistedWithoutOverwritingPrayerOverride() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val repo = com.example.data.preferences.UserPreferencesRepository(context)
        runBlocking {
            repo.setAdhanToneForPrayer(com.example.data.model.PrayerType.FAJR, "makkah_style")
            repo.setDefaultAdhanTone("makkah_maghrib_recording")
            val result = repo.settingsFlow.first()
            assertEquals("makkah_style", result.toneForPrayer(com.example.data.model.PrayerType.FAJR))
            assertEquals("makkah_maghrib_recording", result.toneForPrayer(com.example.data.model.PrayerType.DHUHR))
            assertFalse(AdhanToneHelper.canPlayOffline(context, "aroumd_recording"))
        }
    }

    @Test
    fun prayerAlarmUsesApiDateAndTimeZone() {
        val day = PrayerTimesDay("16-12-2026", "test", "test", 0.0, 0.0,
            "", "", "", "", "", "", "05:20", "06:40", "12:25", "15:00", "18:15", "19:30", 4, "", "Africa/Casablanca",
            mapOf("maghrib" to java.time.Instant.parse("2026-12-16T17:15:00Z").toEpochMilli()))
        val trigger = PrayerAlarmScheduler.triggerForPrayer(day, com.example.data.model.PrayerType.MAGHRIB, 5)
        assertEquals(java.time.Instant.parse("2026-12-16T17:20:00Z").toEpochMilli(), trigger)
        assertTrue(PrayerAlarmScheduler.scheduleSignature(UserSettings()) !=
            PrayerAlarmScheduler.scheduleSignature(UserSettings(enabledAdhanPrayers = emptySet())))
    }

    @Test
    fun dailyScheduleUsesAbsoluteProviderTimeAndPrayerSwitch() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val epoch = System.currentTimeMillis() + 60 * 60 * 1000L
        val dayKey = java.text.SimpleDateFormat("dd-MM-yyyy", java.util.Locale.US).format(java.util.Date(epoch))
        val settings = UserSettings(enabledAdhanPrayers = setOf("maghrib"), prePrayerAlertMinutes = 0)
        val day = PrayerTimesDay(dayKey, settings.cityName, settings.countryEn, 0.0, 0.0,
            "", "", "", "", "", "", "05:20", "06:40", "12:25", "15:00", "18:15", "19:30", 4, "", "Africa/Casablanca",
            mapOf("maghrib" to epoch, "isha" to (epoch + 60_000L)))
        val system = context.getSystemService(android.app.AlarmManager::class.java)
        val alarms = org.robolectric.Shadows.shadowOf(system)
        PrayerAlarmScheduler.scheduleDailyPrayers(context, day, settings)
        assertTrue(alarms.scheduledAlarms.any { it.triggerAtTime == epoch })
        assertFalse(alarms.scheduledAlarms.any { it.triggerAtTime == epoch + 60_000L })
        PrayerAlarmScheduler.scheduleDailyPrayers(context, day, settings.copy(enabledAdhanPrayers = emptySet()))
        assertFalse(alarms.scheduledAlarms.any { it.triggerAtTime == epoch })
    }

    @Test
    fun appNameIsArabicAnis() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        assertEquals("أنيس", context.getString(R.string.app_name))
    }

    @Test
    fun adhanToneGenerationDownloadAndDeletionWorkOffline() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        PrayerNotificationChannels.ensureCreated(context)
        val file = AdhanToneHelper.ensureToneFile(context, "makkah_style")
        assertTrue(file.exists() && file.length() > 1024)
        assertTrue(AdhanToneHelper.isToneDownloaded(context, "makkah_style"))
        assertTrue(AdhanToneHelper.deleteToneFile(context, "makkah_style"))
        assertFalse(AdhanToneHelper.isToneDownloaded(context, "makkah_style"))
    }

    @Test
    fun prayerAlarmSchedulerRunsCleanly() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val sampleDay = PrayerTimesDay(
            dateKey = "15-12-2026",
            city = "مكة المكرمة",
            country = "Saudi Arabia",
            latitude = 21.4225,
            longitude = 39.8262,
            hijriReadable = "٦ رجب ١٤٤٨ هـ",
            hijriDay = "06",
            hijriMonthAr = "رجب",
            hijriYear = "1448",
            hijriWeekdayAr = "الثلاثاء",
            gregorianReadable = "15 Dec 2026",
            fajr = "05:30",
            sunrise = "06:50",
            dhuhr = "12:20",
            asr = "15:30",
            maghrib = "17:45",
            isha = "19:15",
            methodId = 4,
            methodName = "Umm Al-Qura"
        )
        PrayerAlarmScheduler.scheduleDailyPrayers(context, sampleDay, UserSettings())
    }

    @Test
    fun quranRepositoryReturnsOfflineCachedSurah() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = AnisDatabase.getInstance(context)
        val json = Json { ignoreUnknownKeys = true }
        val ayahs = listOf(
            AyahItem(1, 1, 1, "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ", "تفسير", "In the name of Allah", 1, 1, 1, false)
        )
        db.cacheDao().upsertSurah(CachedSurahEntity(1, json.encodeToString(ayahs), System.currentTimeMillis()))

        val repo = QuranRepository(db, NetworkModule(context), ConnectivityObserver(context))
        val result = repo.getSurahAyahs(1)
        assertTrue(result is UiState.Success)
        assertEquals(1, (result as UiState.Success).data.size)
    }
}
