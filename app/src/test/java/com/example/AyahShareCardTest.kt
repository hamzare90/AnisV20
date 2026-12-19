package com.example

import android.graphics.Bitmap
import androidx.test.core.app.ApplicationProvider
import com.example.ui.components.renderAyahCard
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class AyahShareCardTest {

    @Test
    fun rendersAyahCardBitmap() {
        val context = ApplicationProvider.getApplicationContext<AnisApplication>()
        val bitmap = renderAyahCard(
            context = context,
            ayahText = "فَإِنَّ مَعَ الْعُسْرِ يُسْرًا",
            surahName = "الشرح",
            ayahNumber = 5
        )
        assertTrue(bitmap.width > 0 && bitmap.height > 0)
        System.getProperty("anis.screenshot.dir")?.let(::File)?.let { out ->
            File(out, "Anis20-ayah-card.png").outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
        }
    }
}
