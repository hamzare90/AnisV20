package com.example

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.performSemanticsAction
import org.robolectric.annotation.GraphicsMode
import java.io.File
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.printToString
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToIndex
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeUp
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.AnisDatabase
import com.example.data.local.CachedJsonEntity
import com.example.data.model.MoshafEdition
import com.example.data.model.PrayerTimesDay
import com.example.data.model.RadioStation
import com.example.data.model.ReciterItem
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.flow.first
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "ar-rSA-w412dp-h915dp-xxhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class ExampleRobolectricTest {

    @get:Rule(order = 1)
    val composeTestRule = createAndroidComposeRule<MainActivity>()

    companion object {
        private var seeded = false
    }

    init {
        if (!seeded) {
            seeded = true
            val context = ApplicationProvider.getApplicationContext<Context>()
            val db = AnisDatabase.getInstance(context)
            val json = Json { ignoreUnknownKeys = true }
            val todayKey = SimpleDateFormat("dd-MM-yyyy", Locale.US).format(Date())
            val sampleDay = PrayerTimesDay(
                dateKey = todayKey,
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
            val sampleReciters = listOf(
                ReciterItem(
                    id = 123,
                    name = "مشاري راشد العفاسي",
                    letter = "م",
                    moshafList = listOf(
                        MoshafEdition(1, "حفص عن عاصم", "https://server8.mp3quran.net/afs/", 114, (1..114).toList())
                    )
                )
            )
            val sampleRadios = listOf(
                RadioStation(1, "إذاعة القرآن الكريم", "https://livestream.mp3quran.net:8443/radio")
            )
            runBlocking {
                val now = System.currentTimeMillis()
                db.cacheDao().upsertJson(CachedJsonEntity("prayer_${todayKey}_Makkah_4_0", json.encodeToString(sampleDay), now))
                db.cacheDao().upsertJson(CachedJsonEntity("prayer_latest", json.encodeToString(sampleDay), now))
                db.cacheDao().upsertJson(CachedJsonEntity("reciters_ar", json.encodeToString(sampleReciters), now))
                db.cacheDao().upsertJson(CachedJsonEntity("radios_ar", json.encodeToString(sampleRadios), now))
            }
        }
    }

    /** Runs before the Compose rule launches MainActivity, so the first-run screen is skipped. */
    @get:org.junit.Rule(order = 0)
    val markWelcomeSeen: org.junit.rules.TestRule = object : org.junit.rules.TestRule {
        override fun apply(base: org.junit.runners.model.Statement, description: org.junit.runner.Description): org.junit.runners.model.Statement =
            object : org.junit.runners.model.Statement() {
                override fun evaluate() {
                    val app = androidx.test.core.app.ApplicationProvider.getApplicationContext<com.example.AnisApplication>()
                    kotlinx.coroutines.runBlocking { app.preferencesRepo.updateWelcomeSeen(true) }
                    base.evaluate()
                }
            }
    }

    @Before
    fun setupClock() {
        composeTestRule.mainClock.autoAdvance = true
    }

    @Test
    fun navigationAndThemeAndTasbihCujWork() {
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("home_prayer_card").assertIsDisplayed()

        // Navigate across all 5 main tabs
        composeTestRule.onNodeWithTag("nav_listen").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("listening_v6").assertIsDisplayed()
        composeTestRule.runOnUiThread { composeTestRule.activity.onBackPressedDispatcher.onBackPressed() }
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("nav_home").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("home_lazy_column").performScrollToNode(hasTestTag("shortcut_quran"))
        composeTestRule.onNodeWithTag("shortcut_quran").performSemanticsAction(SemanticsActions.OnClick)
        composeTestRule.mainClock.advanceTimeBy(1000)
        composeTestRule.onNodeWithTag("quran_resume_banner").assertIsDisplayed()

        composeTestRule.onNodeWithTag("nav_prayer").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("prayer_clock_pill").assertIsDisplayed()
        composeTestRule.onNodeWithTag("prayer_v9_timeline").assertIsDisplayed()
        composeTestRule.onNodeWithTag("prayer_v9_week_strip").assertIsDisplayed()

        composeTestRule.onNodeWithTag("nav_library").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("library_weekly_stats_card").assertIsDisplayed()

        composeTestRule.onNodeWithTag("nav_home").performClick()
        composeTestRule.waitForIdle()

        // Verify Khatmah card & open Tasbih
        composeTestRule.onNodeWithTag("home_lazy_column")
            .performScrollToNode(hasTestTag("home_khatmah_card"))
        composeTestRule.onNodeWithTag("home_khatmah_card").assertIsDisplayed()
        composeTestRule.onNodeWithTag("home_lazy_column")
            .performScrollToNode(hasTestTag("shortcut_tasbih"))
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("shortcut_tasbih").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("tasbih_tap_button").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("top_bar_back_button").performClick()
        composeTestRule.waitForIdle()

        // Scroll back to top and open Settings to toggle Light/Dark theme
        composeTestRule.onNodeWithTag("home_lazy_column").performScrollToIndex(0)
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("home_settings_button").performSemanticsAction(SemanticsActions.OnClick)
        composeTestRule.waitForIdle()
        composeTestRule.mainClock.advanceTimeBy(1500)
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("settings_list").performScrollToNode(hasTestTag("theme_mode_light"))
        composeTestRule.onNodeWithTag("theme_mode_light").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("theme_mode_dark").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("settings_list").performScrollToNode(hasTestTag("settings_export_backup"))
        composeTestRule.waitForIdle()
        System.getProperty("anis.screenshot.dir")?.let(::File)?.let { out ->
            val bmp = composeTestRule.runOnIdle {
                val view = composeTestRule.activity.window.decorView
                Bitmap.createBitmap(view.width, view.height, Bitmap.Config.ARGB_8888).also { b ->
                    view.draw(Canvas(b))
                }
            }
            File(out, "Anis20-settings-backup.png").outputStream().use { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) }
        }

        // Qibla dial with the new مِحراب watermark.
        composeTestRule.runOnUiThread {
            composeTestRule.activity.onBackPressedDispatcher.onBackPressed()
        }
        composeTestRule.waitForIdle()
        composeTestRule.mainClock.advanceTimeBy(600)
        composeTestRule.onNodeWithTag("nav_prayer").performSemanticsAction(SemanticsActions.OnClick)
        composeTestRule.waitForIdle()
        composeTestRule.mainClock.advanceTimeBy(1200)
        composeTestRule.onNodeWithTag("prayer_v9_qibla_card").performSemanticsAction(SemanticsActions.OnClick)
        composeTestRule.waitForIdle()
        composeTestRule.mainClock.advanceTimeBy(1500)
        composeTestRule.waitForIdle()
        System.getProperty("anis.screenshot.dir")?.let(::File)?.let { out ->
            val bmp = composeTestRule.runOnIdle {
                val view = composeTestRule.activity.window.decorView
                Bitmap.createBitmap(view.width, view.height, Bitmap.Config.ARGB_8888).also { b ->
                    view.draw(Canvas(b))
                }
            }
            File(out, "Anis20-qibla.png").outputStream().use { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) }
        }
    }

    @Test
    fun opensListeningScreenAndCaptureActualPixels() {
        composeTestRule.waitForIdle()
        System.getProperty("anis.screenshot.dir")?.let(::File)?.let { out ->
            val bmp = composeTestRule.runOnIdle {
                val view = composeTestRule.activity.window.decorView
                Bitmap.createBitmap(view.width, view.height, Bitmap.Config.ARGB_8888).also { view.draw(Canvas(it)) }
            }
            File(out, "Anis20-home.png").outputStream().use { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) }
        }
        composeTestRule.onNodeWithTag("home_lazy_column")
            .performScrollToNode(hasTestTag("shortcut_listen"))
        composeTestRule.onNodeWithTag("shortcut_listen").performSemanticsAction(SemanticsActions.OnClick)
        composeTestRule.mainClock.advanceTimeBy(1200)
        composeTestRule.waitForIdle()
        val out = System.getProperty("anis.screenshot.dir")?.let(::File)
        fun screenshot(name: String) {
            if (out == null) return
            val bmp = composeTestRule.runOnIdle {
                val view = composeTestRule.activity.window.decorView
                Bitmap.createBitmap(view.width, view.height, Bitmap.Config.ARGB_8888).also { view.draw(Canvas(it)) }
            }
            File(out, name).outputStream().use { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) }
        }
        screenshot("Anis-native-dark.png")
        composeTestRule.onNodeWithTag("listening_v6").assertIsDisplayed()
        composeTestRule.onNodeWithTag("listen_v6_play_pause").assertIsDisplayed()
        screenshot("Anis-native-ambient.png")
        screenshot("Anis20-listening-v6.png")
        val app = composeTestRule.activity.application as AnisApplication
        composeTestRule.onNodeWithTag("listen_v6_scene_pill").performSemanticsAction(SemanticsActions.OnClick)
        composeTestRule.mainClock.advanceTimeBy(800)
        composeTestRule.waitForIdle()
        screenshot("Anis20-scene-picker.png")
        composeTestRule.onNodeWithTag("scene_sea").performSemanticsAction(SemanticsActions.OnClick)
        composeTestRule.mainClock.advanceTimeBy(900)
        composeTestRule.waitForIdle()
        screenshot("Anis20-listening-sea.png")
        runBlocking { app.preferencesRepo.updateListeningScene("mountains") }
        composeTestRule.mainClock.advanceTimeBy(600)
        composeTestRule.waitForIdle()
        runBlocking { app.preferencesRepo.updateThemeMode(com.example.ui.theme.ThemeMode.LIGHT) }
        composeTestRule.mainClock.advanceTimeBy(1200)
        composeTestRule.waitForIdle()
        screenshot("Anis-native-light.png")
    }
    @Test
    fun welcomeScreenRenders() {
        val app = composeTestRule.activity.application as AnisApplication
        runBlocking { app.preferencesRepo.updateWelcomeSeen(false) }
        composeTestRule.activityRule.scenario.recreate()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("welcome_continue").assertIsDisplayed()
        System.getProperty("anis.screenshot.dir")?.let(::File)?.let { out ->
            val bmp = composeTestRule.runOnIdle {
                val view = composeTestRule.activity.window.decorView
                Bitmap.createBitmap(view.width, view.height, Bitmap.Config.ARGB_8888).also { b ->
                    view.draw(Canvas(b))
                }
            }
            File(out, "Anis20-welcome-dark.png").outputStream().use { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) }
        }
        runBlocking { app.preferencesRepo.updateWelcomeSeen(true) }
    }

    @Test
    fun opensAdhanButtonAndSavesChoice() {
        composeTestRule.onNodeWithTag("nav_prayer").performSemanticsAction(SemanticsActions.OnClick)
        composeTestRule.mainClock.advanceTimeBy(1200)
        composeTestRule.onNodeWithTag("open_adhan_picker").assertIsDisplayed()
        fun shot(name: String) {
            val out = System.getProperty("anis.screenshot.dir")?.let(::File) ?: return
            val bmp = composeTestRule.runOnIdle {
                val base = composeTestRule.activity.window.decorView
                Bitmap.createBitmap(base.width, base.height, Bitmap.Config.ARGB_8888).also { b ->
                    val c = Canvas(b)
                    base.draw(c)
                    org.robolectric.shadows.ShadowDialog.getLatestDialog()?.window?.decorView?.let { overlay ->
                        val location = IntArray(2)
                        overlay.getLocationOnScreen(location)
                        c.save()
                        c.translate(location[0].toFloat(), location[1].toFloat())
                        overlay.draw(c)
                        c.restore()
                    }
                }
            }
            File(out, name).outputStream().use { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) }
        }
        shot("Anis14-prayer.png")
        composeTestRule.onNodeWithTag("open_adhan_picker").performSemanticsAction(SemanticsActions.OnClick)
        composeTestRule.mainClock.advanceTimeBy(1200)
        val picker = composeTestRule.onNodeWithTag("adhan_picker_list")
        picker.assertIsDisplayed()
        shot("Anis14-picker.png")
        picker.performScrollToNode(hasTestTag("adhan_select_makkah_maghrib_recording"))
        composeTestRule.onNodeWithTag("adhan_select_makkah_maghrib_recording").performSemanticsAction(SemanticsActions.OnClick)
        composeTestRule.waitForIdle()
        val app = composeTestRule.activity.application as AnisApplication
        // The choice is written on an IO dispatcher, so wait for it instead of reading once.
        var saved = ""
        val deadline = System.currentTimeMillis() + 5_000
        while (System.currentTimeMillis() < deadline) {
            saved = runBlocking { app.preferencesRepo.settingsFlow.first().defaultAdhanToneId }
            if (saved == "makkah_maghrib_recording") break
            Thread.sleep(50)
        }
        org.junit.Assert.assertEquals("makkah_maghrib_recording", saved)
        picker.performScrollToNode(hasTestTag("adhan_online_catalogue"))
        composeTestRule.onNodeWithTag("adhan_online_catalogue").assertIsDisplayed()
        shot("Anis14-catalogue.png")
        picker.performScrollToNode(hasTestTag("adhan_recording_commons_aaqib"))
        composeTestRule.onNodeWithTag("adhan_recording_commons_aaqib").assertIsDisplayed()
        composeTestRule.onNodeWithTag("adhan_select_commons_aaqib").assertIsDisplayed()
        shot("Anis14-named-adhan.png")
        picker.performScrollToNode(hasTestTag("adhan_recording_omar_hisham_recording"))
        composeTestRule.onNodeWithTag("adhan_recording_omar_hisham_recording").assertIsDisplayed()
        shot("Anis14-supplied-adhan.png")
        picker.performScrollToIndex(0)
        composeTestRule.onNodeWithTag("open_adhan_credits").performSemanticsAction(SemanticsActions.OnClick)
        composeTestRule.mainClock.advanceTimeBy(900)
        composeTestRule.onNodeWithTag("adhan_credits_page").assertIsDisplayed()
        shot("Anis14-credits.png")
        composeTestRule.onNodeWithTag("adhan_credits_close").performSemanticsAction(SemanticsActions.OnClick)
        composeTestRule.mainClock.advanceTimeBy(600)
        composeTestRule.onNodeWithTag("adhan_picker_list").assertIsDisplayed()
    }

    @Test
    fun capturesAzkarV9() {
        val out = System.getProperty("anis.screenshot.dir")?.let(::File) ?: return
        val app = composeTestRule.activity.application as AnisApplication
        runBlocking { app.preferencesRepo.updateThemeMode(com.example.ui.theme.ThemeMode.DARK) }
        composeTestRule.mainClock.advanceTimeBy(800)
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("home_lazy_column")
            .performScrollToNode(hasTestTag("shortcut_azkar"))
        composeTestRule.onNodeWithTag("shortcut_azkar").performSemanticsAction(SemanticsActions.OnClick)
        composeTestRule.mainClock.advanceTimeBy(1600)
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("azkar_v9_wird_card").assertIsDisplayed()
        val bmp = composeTestRule.runOnIdle {
            val view = composeTestRule.activity.window.decorView
            Bitmap.createBitmap(view.width, view.height, Bitmap.Config.ARGB_8888).also { view.draw(Canvas(it)) }
        }
        File(out, "Anis20-azkar.png").outputStream().use { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) }
        composeTestRule.onNodeWithTag("azkar_list")
            .performScrollToNode(hasTestTag("azkar_v9_dhikr_of_day"))
        composeTestRule.mainClock.advanceTimeBy(700)
        composeTestRule.waitForIdle()
        val bmp2 = composeTestRule.runOnIdle {
            val view = composeTestRule.activity.window.decorView
            Bitmap.createBitmap(view.width, view.height, Bitmap.Config.ARGB_8888).also { view.draw(Canvas(it)) }
        }
        File(out, "Anis20-azkar-bottom.png").outputStream().use { bmp2.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

    @Test
    fun capturesLibraryV9() {
        val out = System.getProperty("anis.screenshot.dir")?.let(::File) ?: return
        val app = composeTestRule.activity.application as AnisApplication
        runBlocking { app.preferencesRepo.updateThemeMode(com.example.ui.theme.ThemeMode.DARK) }
        composeTestRule.mainClock.advanceTimeBy(800)
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("nav_library").performSemanticsAction(SemanticsActions.OnClick)
        composeTestRule.mainClock.advanceTimeBy(1600)
        composeTestRule.waitForIdle()
        val bmp = composeTestRule.runOnIdle {
            val view = composeTestRule.activity.window.decorView
            Bitmap.createBitmap(view.width, view.height, Bitmap.Config.ARGB_8888).also { view.draw(Canvas(it)) }
        }
        File(out, "Anis20-library.png").outputStream().use { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

    @Test
    fun capturesPrayerV9() {
        val out = System.getProperty("anis.screenshot.dir")?.let(::File) ?: return
        val app = composeTestRule.activity.application as AnisApplication
        runBlocking { app.preferencesRepo.updateThemeMode(com.example.ui.theme.ThemeMode.DARK) }
        composeTestRule.mainClock.advanceTimeBy(800)
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("nav_prayer").performSemanticsAction(SemanticsActions.OnClick)
        composeTestRule.mainClock.advanceTimeBy(1600)
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("prayer_v9_timeline").assertIsDisplayed()
        val bmp = composeTestRule.runOnIdle {
            val view = composeTestRule.activity.window.decorView
            Bitmap.createBitmap(view.width, view.height, Bitmap.Config.ARGB_8888).also { view.draw(Canvas(it)) }
        }
        File(out, "Anis20-prayer.png").outputStream().use { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) }
        composeTestRule.onNodeWithTag("prayer_main_list")
            .performScrollToNode(hasTestTag("prayer_v9_week_strip"))
        composeTestRule.onNodeWithTag("prayer_main_list").performTouchInput { swipeUp() }
        composeTestRule.mainClock.advanceTimeBy(600)
        composeTestRule.waitForIdle()
        val bmp2 = composeTestRule.runOnIdle {
            val view = composeTestRule.activity.window.decorView
            Bitmap.createBitmap(view.width, view.height, Bitmap.Config.ARGB_8888).also { view.draw(Canvas(it)) }
        }
        File(out, "Anis20-prayer-bottom.png").outputStream().use { bmp2.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

    @Test
    fun capturesPolishScreens() {
        val out = System.getProperty("anis.screenshot.dir")?.let(::File) ?: return
        val app = composeTestRule.activity.application as AnisApplication
        fun shot(name: String) {
            composeTestRule.waitForIdle()
            val bmp = composeTestRule.runOnIdle {
                val view = composeTestRule.activity.window.decorView
                Bitmap.createBitmap(view.width, view.height, Bitmap.Config.ARGB_8888).also { view.draw(Canvas(it)) }
            }
            File(out, name).outputStream().use { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) }
        }
        fun theme(dark: Boolean) {
            runBlocking {
                app.preferencesRepo.updateThemeMode(
                    if (dark) com.example.ui.theme.ThemeMode.DARK else com.example.ui.theme.ThemeMode.LIGHT
                )
            }
            composeTestRule.mainClock.advanceTimeBy(1400)
            composeTestRule.waitForIdle()
        }
        composeTestRule.onNodeWithTag("nav_prayer").performSemanticsAction(SemanticsActions.OnClick)
        composeTestRule.mainClock.advanceTimeBy(1200)
        theme(true)
        shot("Anis16-prayer-dark.png")
        theme(false)
        shot("Anis16-prayer-light.png")
        composeTestRule.onNodeWithTag("nav_home").performSemanticsAction(SemanticsActions.OnClick)
        composeTestRule.mainClock.advanceTimeBy(1200)
        composeTestRule.onNodeWithTag("home_lazy_column").performScrollToNode(hasTestTag("shortcut_listen"))
        composeTestRule.onNodeWithTag("shortcut_listen").performSemanticsAction(SemanticsActions.OnClick)
        composeTestRule.mainClock.advanceTimeBy(1400)
        shot("Anis16-listening-light.png")
        theme(true)
        shot("Anis16-listening-dark.png")
        composeTestRule.mainClock.advanceTimeBy(800)
        shot("Anis16-mixer-dark.png")
        theme(false)
        shot("Anis16-mixer-light.png")
    }

    @Test
    fun showsImportedAdhanFromPhone() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val dir = File(context.filesDir, "adhan_tones").apply { mkdirs() }
        File(dir, "custom_seed1.audio").writeBytes(ByteArray(4096) { (it % 64).toByte() })
        com.example.data.local.CustomAdhanStore.save(context, listOf(
            com.example.data.local.CustomAdhanStore.Entry("custom_seed1", "أذان من هاتفي", "custom_seed1.audio", 4096L, 0L)
        ))
        composeTestRule.onNodeWithTag("nav_prayer").performSemanticsAction(SemanticsActions.OnClick)
        composeTestRule.mainClock.advanceTimeBy(1200)
        composeTestRule.onNodeWithTag("open_adhan_picker").performSemanticsAction(SemanticsActions.OnClick)
        composeTestRule.mainClock.advanceTimeBy(1200)
        val picker = composeTestRule.onNodeWithTag("adhan_picker_list")
        picker.performScrollToNode(hasTestTag("adhan_heading_custom"))
        composeTestRule.onNodeWithTag("adhan_heading_custom").assertIsDisplayed()
        composeTestRule.onNodeWithTag("adhan_recording_custom_seed1").assertIsDisplayed()
        composeTestRule.onNodeWithTag("import_adhan_from_phone").assertIsDisplayed()
    }
}
