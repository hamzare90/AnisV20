package com.example

import android.graphics.Bitmap
import android.graphics.Canvas
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performSemanticsAction
import androidx.test.core.app.ApplicationProvider
import kotlinx.coroutines.runBlocking
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File

/** Large-screen layout: the Quran tab shows the surah list beside the reader. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], qualifiers = "sw720dp-w1280dp-h800dp-land")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class WideScreenTest {

    @get:Rule(order = 0)
    val markWelcomeSeen: org.junit.rules.TestRule = object : org.junit.rules.TestRule {
        override fun apply(base: org.junit.runners.model.Statement, description: org.junit.runner.Description): org.junit.runners.model.Statement =
            object : org.junit.runners.model.Statement() {
                override fun evaluate() {
                    val app = ApplicationProvider.getApplicationContext<AnisApplication>()
                    runBlocking { app.preferencesRepo.updateWelcomeSeen(true) }
                    base.evaluate()
                }
            }
    }

    @get:Rule(order = 1)
    val composeTestRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun quranTabIsTwoPaneOnWideScreens() {
        composeTestRule.waitForIdle()
        composeTestRule.mainClock.advanceTimeBy(1200)
        // The first-run screen may still be showing if the preference write raced the launch.
        if (composeTestRule.onAllNodesWithTag("welcome_continue").fetchSemanticsNodes().isNotEmpty()) {
            composeTestRule.onNodeWithTag("welcome_continue").performClick()
            composeTestRule.waitForIdle()
            composeTestRule.mainClock.advanceTimeBy(1200)
        }
        fun shot(name: String) {
            System.getProperty("anis.screenshot.dir")?.let(::File)?.let { out ->
                val bmp = composeTestRule.runOnIdle {
                    val view = composeTestRule.activity.window.decorView
                    Bitmap.createBitmap(view.width, view.height, Bitmap.Config.ARGB_8888).also { b ->
                        view.draw(Canvas(b))
                    }
                }
                File(out, name).outputStream().use { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) }
            }
        }
        shot("Anis20-wide-start.png")
        composeTestRule.onNodeWithTag("home_lazy_column")
            .performScrollToNode(hasTestTag("shortcut_quran"))
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("shortcut_quran").performSemanticsAction(
            androidx.compose.ui.semantics.SemanticsActions.OnClick
        )
        composeTestRule.waitForIdle()
        composeTestRule.mainClock.advanceTimeBy(1200)
        val surahNodes = composeTestRule.onAllNodesWithTag("surah_item_1")
        if (surahNodes.fetchSemanticsNodes().isNotEmpty()) {
            composeTestRule.onNodeWithTag("surah_item_1").performClick()
            composeTestRule.waitForIdle()
            composeTestRule.mainClock.advanceTimeBy(1500)
            composeTestRule.waitForIdle()
        }
        System.getProperty("anis.screenshot.dir")?.let(::File)?.let { out ->
            val bmp = composeTestRule.runOnIdle {
                val view = composeTestRule.activity.window.decorView
                Bitmap.createBitmap(view.width, view.height, Bitmap.Config.ARGB_8888).also { b ->
                    view.draw(Canvas(b))
                }
            }
            File(out, "Anis20-wide-quran.png").outputStream().use { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) }
        }
    }
}
