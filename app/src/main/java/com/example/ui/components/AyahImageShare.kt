package com.example.ui.components

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import androidx.core.content.FileProvider
import androidx.core.content.res.ResourcesCompat
import com.example.R
import java.io.File
import java.io.FileOutputStream

/**
 * Renders one ayah into a مِحراب share card and opens the system share sheet with the PNG.
 * The card is drawn on a plain Canvas so it never depends on the screen size or the current theme.
 */
fun shareAyahAsImage(
    context: Context,
    ayahText: String,
    surahName: String,
    ayahNumber: Int
) {
    val bitmap = renderAyahCard(context, ayahText, surahName, ayahNumber)
    val dir = File(context.cacheDir, "share").apply { mkdirs() }
    val file = File(dir, "ayah-$ayahNumber.png")
    FileOutputStream(file).use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }

    val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "image/png"
        putExtra(Intent.EXTRA_STREAM, uri)
        putExtra(Intent.EXTRA_TEXT, "﴿$ayahText﴾\n[سورة $surahName: $ayahNumber] — تطبيق أنيس")
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }
    context.startActivity(Intent.createChooser(intent, context.getString(R.string.share_ayah_image)))
}

internal fun renderAyahCard(
    context: Context,
    ayahText: String,
    surahName: String,
    ayahNumber: Int
): Bitmap {
    val width = 1080
    val sidePadding = 96f
    val topPadding = 150f
    val bottomPadding = 210f

    val amiri = ResourcesCompat.getFont(context, R.font.amiri) ?: Typeface.SERIF
    val plex = ResourcesCompat.getFont(context, R.font.ibm_plex_sans_arabic) ?: Typeface.SANS_SERIF

    val ayahPaint = TextPaint().apply {
        typeface = amiri
        textSize = 52f
        color = Color.parseColor("#F4EFE4")
        isAntiAlias = true
    }
    val layout = StaticLayout.Builder
        .obtain(ayahText, 0, ayahText.length, ayahPaint, (width - sidePadding * 2).toInt())
        .setAlignment(Layout.Alignment.ALIGN_CENTER)
        .setTextDirection(android.text.TextDirectionHeuristics.RTL)
        .setLineSpacing(18f, 1f)
        .setIncludePad(false)
        .build()

    val height = (topPadding + layout.height + bottomPadding).toInt()
    val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)

    canvas.drawColor(Color.parseColor("#05110E"))

    // Hairline frame in gold, matching the app's cards.
    val frame = Paint().apply {
        style = Paint.Style.STROKE
        strokeWidth = 3f
        color = Color.parseColor("#4DC8A85A")
        isAntiAlias = true
    }
    canvas.drawRoundRect(
        RectF(36f, 36f, width - 36f, height - 36f),
        48f,
        48f,
        frame
    )

    val labelPaint = TextPaint().apply {
        typeface = plex
        textSize = 34f
        color = Color.parseColor("#C8A85A")
        isAntiAlias = true
        textAlign = Paint.Align.CENTER
    }
    canvas.drawText(context.getString(R.string.share_card_meta, surahName, ayahNumber), width / 2f, 108f, labelPaint)

    canvas.save()
    canvas.translate(sidePadding, topPadding)
    layout.draw(canvas)
    canvas.restore()

    val footerPaint = TextPaint().apply {
        typeface = plex
        textSize = 28f
        color = Color.parseColor("#829890")
        isAntiAlias = true
        textAlign = Paint.Align.CENTER
    }
    canvas.drawText(context.getString(R.string.share_card_footer), width / 2f, height - 96f, footerPaint)

    return bitmap
}
