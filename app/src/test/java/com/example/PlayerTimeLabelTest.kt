package com.example

import android.graphics.Bitmap
import androidx.activity.ComponentActivity
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.screens.ProgressBlock
import com.example.ui.theme.AnisTheme
import com.example.ui.theme.PlexFamily
import com.example.ui.theme.ThemeMode
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File

/**
 * The player's time labels, driven with a fixed position and duration so the text is known:
 * 01:05 elapsed of 03:00 total. Asserts the nodes hold the formatted values, then captures the
 * same labels in the Plex font and in the platform default font so a glyph problem can be told
 * apart from missing text.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], qualifiers = "en-rUS-w412dp-h915dp-xxhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class PlayerTimeLabelTest {

    @get:Rule
    val rule = createAndroidComposeRule<ComponentActivity>()

    /** captureToImage needs a redraw the Robolectric window never performs, so draw the window. */
    private fun saveWindow(name: String) {
        val bmp = rule.runOnIdle {
            val view = rule.activity.window.decorView
            Bitmap.createBitmap(view.width, view.height, Bitmap.Config.ARGB_8888).also {
                view.draw(android.graphics.Canvas(it))
            }
        }
        save(name, bmp)
    }

    private fun save(name: String, bmp: Bitmap) {
        val out = System.getProperty("anis.screenshot.dir")?.let(::File) ?: return
        File(out, name).outputStream().use { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

    @Test
    fun realProgressBlockLabelsHoldTheirText() {
        rule.setContent {
            AnisTheme(themeMode = ThemeMode.DARK) {
                Column(Modifier.background(Color(0xFF0B1420)).padding(16.dp)) {
                    androidx.compose.foundation.layout.Box(Modifier.testTag("progress_under_test")) {
                        ProgressBlock(
                            positionMs = 65_000L,
                            durationMs = 180_000L,
                            juzTicks = emptyList(),
                            onSeek = {}
                        )
                    }
                }
            }
        }
        rule.waitForIdle()
        rule.onAllNodesWithText("01:05").assertCountEquals(1)
        rule.onAllNodesWithText("03:00").assertCountEquals(1)
        saveWindow("player-labels-real.png")
    }

    /** The state the app is actually in on a fresh open: position 0, duration 0. */
    @Test
    fun zeroStateLabelsHoldTheirText() {
        rule.setContent {
            AnisTheme(themeMode = ThemeMode.DARK) {
                Column(Modifier.background(Color(0xFF0B1420)).padding(16.dp)) {
                    ProgressBlock(
                        positionMs = 0L,
                        durationMs = 0L,
                        juzTicks = emptyList(),
                        onSeek = {}
                    )
                }
            }
        }
        rule.waitForIdle()
        rule.onAllNodesWithText("00:00").assertCountEquals(2)
        saveWindow("player-labels-zero.png")
    }

    @Test
    fun sameLabelsInBothFonts() {
        rule.setContent {
            Column(Modifier.background(Color(0xFF0B1420)).padding(16.dp)) {
                Text("01:05", fontFamily = PlexFamily, fontSize = 13.sp, color = Color.White,
                    modifier = Modifier.testTag("plex_left"))
                Text("03:00", fontFamily = PlexFamily, fontSize = 13.sp, color = Color.White,
                    modifier = Modifier.testTag("plex_right"))
                Text("01:05", fontFamily = FontFamily.Default, fontSize = 13.sp, color = Color.White,
                    modifier = Modifier.testTag("default_left"))
                Text("03:00", fontFamily = FontFamily.Default, fontSize = 13.sp, color = Color.White,
                    modifier = Modifier.testTag("default_right"))
            }
        }
        rule.waitForIdle()
        rule.onAllNodesWithText("01:05").assertCountEquals(2)
        rule.onAllNodesWithText("03:00").assertCountEquals(2)
        saveWindow("player-labels-both-fonts.png")
    }
}
