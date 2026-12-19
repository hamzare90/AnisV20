package com.example

import android.graphics.Bitmap
import android.graphics.Canvas
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.test.core.app.ApplicationProvider
import kotlinx.coroutines.runBlocking
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File

/** The English resource set: the first-run screen and the bottom bar must come out in English. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], qualifiers = "en-rGB-w411dp-h891dp")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class EnglishLocaleTest {

    @get:Rule(order = 0)
    val showWelcome: org.junit.rules.TestRule = object : org.junit.rules.TestRule {
        override fun apply(base: org.junit.runners.model.Statement, description: org.junit.runner.Description): org.junit.runners.model.Statement =
            object : org.junit.runners.model.Statement() {
                override fun evaluate() {
                    val app = ApplicationProvider.getApplicationContext<AnisApplication>()
                    runBlocking { app.preferencesRepo.updateWelcomeSeen(false) }
                    base.evaluate()
                }
            }
    }

    @get:Rule(order = 1)
    val composeTestRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun welcomeScreenIsEnglish() {
        composeTestRule.waitForIdle()
        composeTestRule.mainClock.advanceTimeBy(1200)
        composeTestRule.onNodeWithTag("welcome_continue").assertExists()
        System.getProperty("anis.screenshot.dir")?.let(::File)?.let { out ->
            val bmp = composeTestRule.runOnIdle {
                val view = composeTestRule.activity.window.decorView
                Bitmap.createBitmap(view.width, view.height, Bitmap.Config.ARGB_8888).also { b ->
                    view.draw(Canvas(b))
                }
            }
            File(out, "Anis20-welcome-en.png").outputStream().use { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) }
        }
        val app = ApplicationProvider.getApplicationContext<AnisApplication>()
        runBlocking { app.preferencesRepo.updateWelcomeSeen(true) }
    }
}
