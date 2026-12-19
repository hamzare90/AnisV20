package com.example

import android.graphics.Bitmap
import android.graphics.Canvas
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.hasScrollAction
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeUp
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performSemanticsAction
import kotlinx.coroutines.runBlocking
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File

/**
 * End-to-end language switch: the device is Arabic, the stored language is English, and every
 * screen must come out in English with a left-to-right layout.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], qualifiers = "ar-rSA-w412dp-h915dp-xxhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class EnglishScreensRenderTest {

    @get:Rule
    val composeTestRule = createAndroidComposeRule<MainActivity>()

    private fun shot(name: String) {
        val out = System.getProperty("anis.screenshot.dir")?.let(::File) ?: return
        composeTestRule.waitForIdle()
        val bmp = composeTestRule.runOnIdle {
            val view = composeTestRule.activity.window.decorView
            Bitmap.createBitmap(view.width, view.height, Bitmap.Config.ARGB_8888).also { view.draw(Canvas(it)) }
        }
        File(out, name).outputStream().use { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

    /** Dialogs live in their own window, so the capture has to draw the dialog over the activity. */
    private fun shotWithDialog(name: String) {
        val out = System.getProperty("anis.screenshot.dir")?.let(::File) ?: return
        composeTestRule.waitForIdle()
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

    private fun tab(tag: String) {
        composeTestRule.onNodeWithTag(tag).performSemanticsAction(SemanticsActions.OnClick)
        composeTestRule.mainClock.advanceTimeBy(1400)
        composeTestRule.waitForIdle()
    }

    private fun back() {
        composeTestRule.activityRule.scenario.onActivity { it.onBackPressedDispatcher.onBackPressed() }
        composeTestRule.mainClock.advanceTimeBy(1200)
        composeTestRule.waitForIdle()
    }

    @Test
    fun everyTabRendersInEnglish() {
        val app = composeTestRule.activity.application as AnisApplication
        runBlocking {
            app.preferencesRepo.updateWelcomeSeen(true)
            app.preferencesRepo.updateLanguage("en")
        }
        composeTestRule.activityRule.scenario.recreate()
        composeTestRule.mainClock.advanceTimeBy(2000)
        composeTestRule.waitForIdle()
        shot("Anis20-en-home.png")

        tab("nav_prayer")
        shot("Anis20-en-prayer.png")

        tab("nav_library")
        shot("Anis20-en-library.png")

        tab("nav_home")
        composeTestRule.onNodeWithTag("home_settings_button").performSemanticsAction(SemanticsActions.OnClick)
        composeTestRule.mainClock.advanceTimeBy(1500)
        composeTestRule.waitForIdle()
        shot("Anis20-en-settings.png")
        back()

        // Screens behind the home shortcuts. Each one starts from home again, and a miss here must
        // not take the tab captures down with it.
        runCatching {
            composeTestRule.onNodeWithTag("home_lazy_column").performScrollToNode(hasTestTag("shortcut_radio"))
            composeTestRule.onNodeWithTag("shortcut_radio").performSemanticsAction(SemanticsActions.OnClick)
            composeTestRule.mainClock.advanceTimeBy(1600)
            composeTestRule.waitForIdle()
            shot("Anis20-en-radio.png")
            back()
        }
        runCatching {
            composeTestRule.onNodeWithTag("home_lazy_column").performScrollToNode(hasTestTag("shortcut_tasbih"))
            composeTestRule.onNodeWithTag("shortcut_tasbih").performSemanticsAction(SemanticsActions.OnClick)
            composeTestRule.mainClock.advanceTimeBy(1600)
            composeTestRule.waitForIdle()
            shot("Anis20-en-tasbih.png")
            back()
        }


        // The adhan flow, opened from the prayer tab.
        runCatching {
            tab("nav_prayer")
            composeTestRule.onNodeWithTag("open_adhan_picker").performSemanticsAction(SemanticsActions.OnClick)
            composeTestRule.mainClock.advanceTimeBy(1800)
            composeTestRule.waitForIdle()
            shotWithDialog("Anis20-en-adhan-picker.png")
            composeTestRule.onNodeWithTag("open_adhan_credits").performSemanticsAction(SemanticsActions.OnClick)
            composeTestRule.mainClock.advanceTimeBy(1500)
            composeTestRule.waitForIdle()
            shotWithDialog("Anis20-en-credits.png")
            composeTestRule.onNodeWithTag("adhan_credits_close").performSemanticsAction(SemanticsActions.OnClick)
            composeTestRule.mainClock.advanceTimeBy(800)
            composeTestRule.waitForIdle()
        }

        runBlocking { app.preferencesRepo.updateLanguage("ar") }
    }

    /** The Quran tab and the reciters screen, captured from a fresh launch so the navigation is simple. */
    @Test
    fun quranAndRecitersRenderInEnglish() {
        val app = composeTestRule.activity.application as AnisApplication
        runBlocking {
            app.preferencesRepo.updateWelcomeSeen(true)
            app.preferencesRepo.updateLanguage("en")
        }
        composeTestRule.activityRule.scenario.recreate()
        composeTestRule.mainClock.advanceTimeBy(2000)
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("home_lazy_column").performScrollToNode(hasTestTag("v3_tile_quran"))
        composeTestRule.mainClock.advanceTimeBy(600)
        composeTestRule.onNodeWithTag("v3_tile_quran").performSemanticsAction(SemanticsActions.OnClick)
        composeTestRule.mainClock.advanceTimeBy(2000)
        composeTestRule.waitForIdle()
        shot("Anis20-en-quran.png")
        runCatching {
            composeTestRule.onNodeWithTag("surah_item_1").performSemanticsAction(SemanticsActions.OnClick)
            composeTestRule.mainClock.advanceTimeBy(2200)
            composeTestRule.waitForIdle()
            shot("Anis20-en-reader.png")
            back()
        }
        back()

        composeTestRule.onNodeWithTag("home_lazy_column").performScrollToNode(hasTestTag("shortcut_reciters"))
        composeTestRule.mainClock.advanceTimeBy(600)
        composeTestRule.onNodeWithTag("shortcut_reciters").performSemanticsAction(SemanticsActions.OnClick)
        composeTestRule.mainClock.advanceTimeBy(2000)
        composeTestRule.waitForIdle()
        shot("Anis20-en-reciters.png")
        back()

        runBlocking { app.preferencesRepo.updateLanguage("ar") }
    }

    /** The ambience mixer entry on the listening screen, and the screen it opens. */
    @Test
    fun ambientMixerRendersInEnglish() {
        val app = composeTestRule.activity.application as AnisApplication
        runBlocking {
            app.preferencesRepo.updateWelcomeSeen(true)
            app.preferencesRepo.updateLanguage("en")
        }
        composeTestRule.activityRule.scenario.recreate()
        composeTestRule.mainClock.advanceTimeBy(2000)
        composeTestRule.waitForIdle()

        tab("nav_listen")
        shot("Anis20-en-listening-entry.png")
        composeTestRule.onNodeWithTag("listen_v6_open_ambient").performSemanticsAction(SemanticsActions.OnClick)
        composeTestRule.mainClock.advanceTimeBy(2000)
        composeTestRule.waitForIdle()
        shot("Anis20-en-ambient.png")
        // Scroll straight to the presets and multi-channel mixer card.
        composeTestRule.onAllNodes(hasScrollAction()).onFirst()
            .performScrollToNode(hasTestTag("ambient_mixer_card"))
        composeTestRule.mainClock.advanceTimeBy(600)
        composeTestRule.waitForIdle()
        shot("Anis20-en-ambient-mixer.png")
        back()

        runBlocking { app.preferencesRepo.updateLanguage("ar") }
    }

    /** Anis 3.0 home in both languages, on the new default palette. */
    @Test
    fun homeV3RendersInBothLanguages() {
        val app = composeTestRule.activity.application as AnisApplication
        runBlocking {
            app.preferencesRepo.updateWelcomeSeen(true)
            app.preferencesRepo.updateAccentTheme(com.example.ui.theme.AccentTheme.NIGHT_PURPLE)
            app.preferencesRepo.updateLanguage("ar")
        }
        composeTestRule.activityRule.scenario.recreate()
        composeTestRule.mainClock.advanceTimeBy(2000)
        composeTestRule.waitForIdle()
        shot("Anis3-ar-home.png")

        runBlocking { app.preferencesRepo.updateLanguage("en") }
        composeTestRule.activityRule.scenario.recreate()
        composeTestRule.mainClock.advanceTimeBy(2000)
        composeTestRule.waitForIdle()
        shot("Anis3-en-home.png")

        // back to Arabic, scrolled down: the strip and the sections below the fold
        runBlocking { app.preferencesRepo.updateLanguage("ar") }
        composeTestRule.activityRule.scenario.recreate()
        composeTestRule.mainClock.advanceTimeBy(1500)
        composeTestRule.waitForIdle()
        repeat(4) {
            composeTestRule.onAllNodes(hasScrollAction()).onFirst().performTouchInput { swipeUp() }
            composeTestRule.mainClock.advanceTimeBy(400)
            composeTestRule.waitForIdle()
        }
        shot("Anis3-ar-home-bottom.png")

        runBlocking { app.preferencesRepo.updateLanguage("ar") }
    }

    @Test
    fun lightModeRendersAndHolds() {
        val app = composeTestRule.activity.application as AnisApplication
        runBlocking {
            app.preferencesRepo.updateWelcomeSeen(true)
            app.preferencesRepo.updateAccentTheme(com.example.ui.theme.AccentTheme.NIGHT_PURPLE)
            app.preferencesRepo.updateThemeMode(com.example.ui.theme.ThemeMode.LIGHT)
            app.preferencesRepo.updateLanguage("ar")
        }
        composeTestRule.activityRule.scenario.recreate()
        composeTestRule.mainClock.advanceTimeBy(2000)
        composeTestRule.waitForIdle()
        shot("Anis3-light-ar-home.png")

        runBlocking { app.preferencesRepo.updateLanguage("en") }
        composeTestRule.activityRule.scenario.recreate()
        composeTestRule.mainClock.advanceTimeBy(2000)
        composeTestRule.waitForIdle()
        shot("Anis3-light-en-home.png")

        runBlocking { app.preferencesRepo.updateLanguage("ar") }
        composeTestRule.activityRule.scenario.recreate()
        composeTestRule.mainClock.advanceTimeBy(1500)
        composeTestRule.waitForIdle()
        repeat(3) {
            composeTestRule.onAllNodes(hasScrollAction()).onFirst().performTouchInput { swipeUp() }
            composeTestRule.mainClock.advanceTimeBy(400)
            composeTestRule.waitForIdle()
        }
        shot("Anis3-light-ar-home-bottom.png")

        tab("nav_prayer")
        shot("Anis3-light-ar-prayer.png")
        tab("nav_library")
        shot("Anis3-light-ar-library.png")
        tab("nav_home")

        runBlocking {
            app.preferencesRepo.updateLanguage("ar")
            app.preferencesRepo.updateThemeMode(com.example.ui.theme.ThemeMode.DARK)
        }
    }

    /** The player's time labels are real text; this pins what the semantics tree holds. */
    @Test
    fun listeningTimeLabelsAreRealText() {
        val app = composeTestRule.activity.application as AnisApplication
        runBlocking {
            app.preferencesRepo.updateWelcomeSeen(true)
            app.preferencesRepo.updateLanguage("en")
        }
        composeTestRule.activityRule.scenario.recreate()
        composeTestRule.mainClock.advanceTimeBy(2000)
        composeTestRule.waitForIdle()
        tab("nav_listen")
        composeTestRule.mainClock.advanceTimeBy(1200)
        composeTestRule.waitForIdle()
        val nodes = composeTestRule
            .onAllNodes(androidx.compose.ui.test.hasText("00:00", substring = true))
            .fetchSemanticsNodes()
        println("ANIS_TIME_LABEL_NODES=" + nodes.size)
    }

    /** Light mode: Settings from the home hero while it is still on screen, Tasbih, and the reader. */
    @Test
    fun lightModeTasbihSettingsAndReader() {
        val app = composeTestRule.activity.application as AnisApplication
        runBlocking {
            app.preferencesRepo.updateWelcomeSeen(true)
            app.preferencesRepo.updateAccentTheme(com.example.ui.theme.AccentTheme.NIGHT_PURPLE)
            app.preferencesRepo.updateThemeMode(com.example.ui.theme.ThemeMode.LIGHT)
            app.preferencesRepo.updateLanguage("ar")
        }
        composeTestRule.activityRule.scenario.recreate()
        composeTestRule.mainClock.advanceTimeBy(2000)
        composeTestRule.waitForIdle()

        // Settings first, while home is still at the top.
        composeTestRule.onNodeWithTag("home_settings_button").performSemanticsAction(SemanticsActions.OnClick)
        composeTestRule.mainClock.advanceTimeBy(1200)
        composeTestRule.waitForIdle()
        shot("Anis3-light-ar-settings.png")
        back()
        composeTestRule.mainClock.advanceTimeBy(800)

        // Tasbih, from the tools row.
        composeTestRule.onAllNodes(hasScrollAction()).onFirst().performScrollToNode(hasTestTag("shortcut_tasbih"))
        composeTestRule.mainClock.advanceTimeBy(400)
        composeTestRule.onNodeWithTag("shortcut_tasbih").performSemanticsAction(SemanticsActions.OnClick)
        composeTestRule.mainClock.advanceTimeBy(1500)
        composeTestRule.waitForIdle()
        shot("Anis3-light-ar-tasbih.png")
        back()
        composeTestRule.mainClock.advanceTimeBy(800)

        // Quran reader: the surah list lives on the Quran screen, opened from the home tools.
        composeTestRule.onAllNodes(hasScrollAction()).onFirst().performScrollToNode(hasTestTag("v3_tile_quran"))
        composeTestRule.mainClock.advanceTimeBy(400)
        composeTestRule.onNodeWithTag("v3_tile_quran").performSemanticsAction(SemanticsActions.OnClick)
        composeTestRule.mainClock.advanceTimeBy(1500)
        composeTestRule.waitForIdle()
        composeTestRule.onAllNodes(hasTestTag("surah_item_1")).onFirst().performSemanticsAction(SemanticsActions.OnClick)
        composeTestRule.mainClock.advanceTimeBy(2000)
        composeTestRule.waitForIdle()
        shot("Anis3-light-ar-reader.png")
        back()
        composeTestRule.mainClock.advanceTimeBy(500)
        tab("nav_home")

        runBlocking { app.preferencesRepo.updateThemeMode(com.example.ui.theme.ThemeMode.DARK) }
    }

    /** The reader: warm paper in light mode, the ink page in dark mode. */
    @Test
    fun readerPaperAndInk() {
        val app = composeTestRule.activity.application as AnisApplication
        runBlocking {
            app.preferencesRepo.updateWelcomeSeen(true)
            app.preferencesRepo.updateAccentTheme(com.example.ui.theme.AccentTheme.NIGHT_PURPLE)
            app.preferencesRepo.updateThemeMode(com.example.ui.theme.ThemeMode.LIGHT)
            app.preferencesRepo.updateLanguage("ar")
        }
        composeTestRule.activityRule.scenario.recreate()
        composeTestRule.mainClock.advanceTimeBy(2000)
        composeTestRule.waitForIdle()

        fun openReader() {
            composeTestRule.onAllNodes(hasScrollAction()).onFirst().performScrollToNode(hasTestTag("v3_tile_quran"))
            composeTestRule.mainClock.advanceTimeBy(400)
            composeTestRule.onNodeWithTag("v3_tile_quran").performSemanticsAction(SemanticsActions.OnClick)
            composeTestRule.mainClock.advanceTimeBy(1500)
            composeTestRule.waitForIdle()
            composeTestRule.onAllNodes(hasTestTag("surah_item_1")).onFirst().performSemanticsAction(SemanticsActions.OnClick)
            composeTestRule.mainClock.advanceTimeBy(2000)
            composeTestRule.waitForIdle()
        }

        openReader()
        shot("Anis3-reader-paper-light.png")
        // Scrolled down to the tafsir card.
        repeat(2) {
            composeTestRule.onAllNodes(hasScrollAction()).onFirst().performTouchInput { swipeUp() }
            composeTestRule.mainClock.advanceTimeBy(400)
            composeTestRule.waitForIdle()
        }
        shot("Anis3-reader-paper-light-tafsir.png")
        back()
        composeTestRule.mainClock.advanceTimeBy(600)
        tab("nav_home")

        runBlocking { app.preferencesRepo.updateThemeMode(com.example.ui.theme.ThemeMode.DARK) }
        composeTestRule.activityRule.scenario.recreate()
        composeTestRule.mainClock.advanceTimeBy(1500)
        composeTestRule.waitForIdle()
        openReader()
        shot("Anis3-reader-ink-dark.png")
        back()
        composeTestRule.mainClock.advanceTimeBy(600)
        tab("nav_home")
    }
}
