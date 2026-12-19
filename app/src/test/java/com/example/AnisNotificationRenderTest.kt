package com.example

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.view.View
import android.widget.FrameLayout
import androidx.test.core.app.ApplicationProvider
import com.example.audio.AnisMediaNotificationProvider
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w393dp-h852dp-xxhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class AnisNotificationRenderTest {

    private fun artwork(): Bitmap {
        val bitmap = Bitmap.createBitmap(256, 256, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        canvas.drawColor(0xFF0B3B33.toInt())
        canvas.drawCircle(128f, 128f, 82f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFFEAC87A.toInt() })
        canvas.drawCircle(156f, 106f, 68f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFF0B3B33.toInt() })
        return bitmap
    }

    private fun render(context: Context, views: android.widget.RemoteViews, widthDp: Int, backdrop: Int): Bitmap {
        val host = FrameLayout(context)
        val view = views.apply(context, host)
        val density = context.resources.displayMetrics.density
        val widthPx = (widthDp * density).toInt()
        val pad = (6 * density).toInt()
        view.measure(
            View.MeasureSpec.makeMeasureSpec(widthPx, View.MeasureSpec.EXACTLY),
            View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED)
        )
        view.layout(0, 0, view.measuredWidth, view.measuredHeight)
        val bitmap = Bitmap.createBitmap(widthPx + pad * 2, view.measuredHeight + pad * 2, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        canvas.drawColor(backdrop)
        canvas.translate(pad.toFloat(), pad.toFloat())
        view.draw(canvas)
        return bitmap
    }

    @Test
    fun rendersShadePlayerLayouts() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val out = System.getProperty("anis.screenshot.dir")?.let(::File) ?: return
        val art = artwork()
        val cases = listOf(
            Triple(false, true, "playing"), Triple(true, true, "playing"),
            Triple(false, false, "paused"), Triple(true, false, "paused")
        )
        for ((expanded, playing, state) in cases) {
            val model = AnisMediaNotificationProvider.State(
                title = "سورة الرحمن",
                subtitle = "مشاري راشد العفاسي",
                artwork = art,
                playing = playing,
                progress = 42,
                durationMs = 312_000
            )
            val views = AnisMediaNotificationProvider.buildViews(context, model, expanded)
            val name = if (expanded) "expanded" else "collapsed"
            val dark = render(context, views, 368, 0xFF061013.toInt())
            val light = render(context, views, 368, 0xFFF2F6F4.toInt())
            File(out, "Anis15-notif-$name-$state-dark.png").outputStream().use { dark.compress(Bitmap.CompressFormat.PNG, 100, it) }
            File(out, "Anis15-notif-$name-$state-light.png").outputStream().use { light.compress(Bitmap.CompressFormat.PNG, 100, it) }
            assertTrue(dark.height > 20 && light.height > 20)
        }
    }
}
