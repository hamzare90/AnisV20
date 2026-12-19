package com.example

import android.graphics.Bitmap
import android.graphics.Canvas
import android.view.LayoutInflater
import android.view.View
import android.widget.FrameLayout
import androidx.test.core.app.ApplicationProvider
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
class WidgetRenderTest {

    @Test
    fun rendersWidgetAtThreeSizes() {
        val context = ApplicationProvider.getApplicationContext<AnisApplication>()
        val density = context.resources.displayMetrics.density
        // small (2x1), medium (4x2, the default) and large (4x4) home-screen cells
        val sizes = listOf(
            "widget-small" to (180 to 90),
            "widget-medium" to (320 to 140),
            "widget-large" to (320 to 300)
        )
        val out = System.getProperty("anis.screenshot.dir")?.let(::File) ?: return
        sizes.forEach { (name, wh) ->
            val view = LayoutInflater.from(context).inflate(R.layout.widget_anis_prayer, null)
            val width = (wh.first * density).toInt()
            val height = (wh.second * density).toInt()
            val parent = FrameLayout(context)
            parent.addView(view)
            parent.measure(
                View.MeasureSpec.makeMeasureSpec(width, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(height, View.MeasureSpec.EXACTLY)
            )
            parent.layout(0, 0, width, height)
            val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
            parent.draw(Canvas(bitmap))
            assertTrue(bitmap.width > 0)
            File(out, "Anis20-$name.png").outputStream().use {
                bitmap.compress(Bitmap.CompressFormat.PNG, 100, it)
            }
        }
    }
}
