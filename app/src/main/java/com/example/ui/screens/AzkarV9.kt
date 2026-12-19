package com.example.ui.screens

import com.example.R

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.MihrabType
import com.example.ui.theme.mihrabPanel
import com.example.ui.theme.PlexFamily
import com.example.ui.theme.mihrabGold
import com.example.ui.theme.mihrabHairline
import com.example.ui.theme.mihrabTextPrimary
import com.example.ui.theme.mihrabTextSecondary

private val A9Cream = Color(0xFFF7F1E4)
private val A9Gold = Color(0xFFC8A85A)
private val A9Emerald = Color(0xFF2FA37F)

/** v9 azkar header: title and the day's count at the start edge. */
@Composable
fun AzkarV9Header(totalToday: Int, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column {
            Text(stringResource(R.string.nav_azkar), fontFamily = AmiriFontFamily, fontWeight = FontWeight.Bold, fontSize = 28.sp, color = mihrabTextPrimary())
            Text(
                text = stringResource(R.string.azkar_today_count, totalToday),
                style = MihrabType.caption,
                color = mihrabTextSecondary()
            )
        }
    }
}

/** v9 wird card: the ring sits at the end edge, the action under the text. */
@Composable
fun AzkarV9WirdCard(
    done: Int,
    total: Int,
    note: String,
    onStart: () -> Unit,
    modifier: Modifier = Modifier
) {
    val fraction = if (total == 0) 0f else done.toFloat() / total.toFloat()
    val gold = mihrabGold()
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(mihrabPanel())
            .border(1.dp, gold.copy(alpha = 0.40f), RoundedCornerShape(24.dp))
            .padding(16.dp)
            .testTag("azkar_v9_wird_card"),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(stringResource(R.string.home_wird_title), fontFamily = AmiriFontFamily, fontWeight = FontWeight.Bold, fontSize = 20.sp, color = mihrabTextPrimary())
            Text(
                text = stringResource(R.string.azkar_wird_progress, done, total, note),
                style = MihrabType.caption,
                color = mihrabTextSecondary()
            )
            Spacer(Modifier.height(8.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(4.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(A9Gold.copy(alpha = 0.16f))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(fraction.coerceIn(0f, 1f))
                        .height(4.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(A9Gold)
                )
            }
            Spacer(Modifier.height(10.dp))
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(999.dp))
                    .background(A9Emerald.copy(alpha = 0.22f))
                    .border(1.dp, A9Emerald.copy(alpha = 0.5f), RoundedCornerShape(999.dp))
                    .clickable(onClick = onStart)
                    .padding(horizontal = 14.dp, vertical = 8.dp)
                    .testTag("azkar_v9_start_wird"),
                contentAlignment = Alignment.Center
            ) {
                Text(stringResource(R.string.azkar_start_wird), style = MihrabType.label, color = mihrabTextPrimary())
            }
        }
        Spacer(Modifier.width(16.dp))
        Box(modifier = Modifier.size(58.dp), contentAlignment = Alignment.Center) {
            Canvas(Modifier.size(58.dp)) {
                val stroke = 4.dp.toPx()
                val r = size.minDimension / 2f - stroke
                drawCircle(color = A9Gold.copy(alpha = 0.18f), radius = r, style = Stroke(width = stroke))
                drawArc(
                    color = A9Gold,
                    startAngle = -90f,
                    sweepAngle = 360f * fraction.coerceIn(0f, 1f),
                    useCenter = false,
                    topLeft = Offset(size.width / 2f - r, size.height / 2f - r),
                    size = androidx.compose.ui.geometry.Size(r * 2f, r * 2f),
                    style = Stroke(width = stroke, cap = StrokeCap.Round)
                )
            }
            Text(
                text = "${(fraction * 100).toInt()}%",
                fontFamily = PlexFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 13.sp,
                color = mihrabTextPrimary()
            )
        }
    }
}

/** One gold mark per category, chosen by what the category is about. */
@Composable
private fun CategoryGlyph(kind: Int, modifier: Modifier = Modifier) {
    Canvas(modifier.size(20.dp)) {
        val w = size.width
        val h = size.height
        val cx = w / 2f
        val cy = h / 2f
        val gold = A9Gold.copy(alpha = 0.85f)
        val stroke = 1.6f
        fun at(angle: Float, r: Float) = Offset(cx + kotlin.math.cos(angle) * r, cy + kotlin.math.sin(angle) * r)
        when (kind) {
            0 -> { // morning: sun
                drawCircle(gold, radius = w * 0.20f, center = Offset(cx, cy), style = Stroke(width = stroke))
                for (i in 0 until 8) {
                    val a = (Math.PI.toFloat() / 4f) * i
                    drawLine(gold, at(a, w * 0.31f), at(a, w * 0.45f), strokeWidth = stroke)
                }
            }
            1 -> { // evening: crescent
                val outer = androidx.compose.ui.geometry.Rect(cx - w * 0.40f, cy - h * 0.40f, cx + w * 0.40f, cy + h * 0.40f)
                val inner = androidx.compose.ui.geometry.Rect(cx - w * 0.18f, cy - h * 0.40f, cx + w * 0.52f, cy + h * 0.40f)
                val path = androidx.compose.ui.graphics.Path()
                path.addArc(outer, 55f, 250f)
                path.arcTo(inner, 305f, -250f, false)
                path.close()
                drawPath(path, gold, style = Stroke(width = stroke))
            }
            2 -> { // sleep: star
                val path = androidx.compose.ui.graphics.Path()
                for (i in 0 until 10) {
                    val r = if (i % 2 == 0) w * 0.44f else w * 0.19f
                    val a = -Math.PI.toFloat() / 2f + i * Math.PI.toFloat() / 5f
                    val o = at(a, r)
                    if (i == 0) path.moveTo(o.x, o.y) else path.lineTo(o.x, o.y)
                }
                path.close()
                drawPath(path, gold, style = Stroke(width = stroke))
            }
            3 -> { // after prayer: mosque
                drawRect(gold, topLeft = Offset(w * 0.20f, h * 0.54f), size = androidx.compose.ui.geometry.Size(w * 0.60f, h * 0.30f), style = Stroke(width = stroke))
                drawArc(
                    color = gold,
                    startAngle = 180f,
                    sweepAngle = 180f,
                    useCenter = false,
                    topLeft = Offset(w * 0.30f, h * 0.28f),
                    size = androidx.compose.ui.geometry.Size(w * 0.40f, h * 0.34f),
                    style = Stroke(width = stroke)
                )
                drawLine(gold, Offset(w * 0.12f, h * 0.84f), Offset(w * 0.12f, h * 0.42f), strokeWidth = stroke)
                drawLine(gold, Offset(w * 0.88f, h * 0.84f), Offset(w * 0.88f, h * 0.42f), strokeWidth = stroke)
            }
            4 -> { // duas: open book
                drawRect(gold, topLeft = Offset(w * 0.12f, h * 0.26f), size = androidx.compose.ui.geometry.Size(w * 0.34f, h * 0.48f), style = Stroke(width = stroke))
                drawRect(gold, topLeft = Offset(w * 0.54f, h * 0.26f), size = androidx.compose.ui.geometry.Size(w * 0.34f, h * 0.48f), style = Stroke(width = stroke))
                drawLine(gold, Offset(cx, h * 0.30f), Offset(cx, h * 0.74f), strokeWidth = stroke)
            }
            6 -> { // wake up: sun rising over a horizon
                drawArc(
                    color = gold,
                    startAngle = 180f,
                    sweepAngle = 180f,
                    useCenter = false,
                    topLeft = Offset(w * 0.24f, h * 0.30f),
                    size = androidx.compose.ui.geometry.Size(w * 0.52f, h * 0.52f),
                    style = Stroke(width = stroke)
                )
                drawLine(gold, Offset(w * 0.08f, h * 0.70f), Offset(w * 0.92f, h * 0.70f), strokeWidth = stroke)
                drawLine(gold, Offset(cx, h * 0.18f), Offset(cx, h * 0.06f), strokeWidth = stroke)
                drawLine(gold, Offset(w * 0.24f, h * 0.24f), Offset(w * 0.16f, h * 0.14f), strokeWidth = stroke)
                drawLine(gold, Offset(w * 0.76f, h * 0.24f), Offset(w * 0.84f, h * 0.14f), strokeWidth = stroke)
            }
            7 -> { // entry and exit: doorway arch
                drawLine(gold, Offset(w * 0.20f, h * 0.86f), Offset(w * 0.20f, h * 0.48f), strokeWidth = stroke)
                drawLine(gold, Offset(w * 0.80f, h * 0.86f), Offset(w * 0.80f, h * 0.48f), strokeWidth = stroke)
                drawArc(
                    color = gold,
                    startAngle = 180f,
                    sweepAngle = 180f,
                    useCenter = false,
                    topLeft = Offset(w * 0.20f, h * 0.22f),
                    size = androidx.compose.ui.geometry.Size(w * 0.60f, h * 0.52f),
                    style = Stroke(width = stroke)
                )
                drawLine(gold, Offset(w * 0.10f, h * 0.86f), Offset(w * 0.90f, h * 0.86f), strokeWidth = stroke)
            }
            8 -> { // prophetic duas: lantern
                drawLine(gold, Offset(cx, h * 0.08f), Offset(cx, h * 0.20f), strokeWidth = stroke)
                drawRect(gold, topLeft = Offset(w * 0.28f, h * 0.20f), size = androidx.compose.ui.geometry.Size(w * 0.44f, h * 0.18f), style = Stroke(width = stroke))
                drawRect(gold, topLeft = Offset(w * 0.22f, h * 0.38f), size = androidx.compose.ui.geometry.Size(w * 0.56f, h * 0.42f), style = Stroke(width = stroke))
                drawLine(gold, Offset(w * 0.34f, h * 0.80f), Offset(w * 0.66f, h * 0.80f), strokeWidth = stroke)
                drawCircle(gold, radius = w * 0.07f, center = Offset(cx, h * 0.58f))
            }
            else -> { // ruqyah: shield
                val path = androidx.compose.ui.graphics.Path().apply {
                    moveTo(cx, h * 0.10f)
                    lineTo(w * 0.82f, h * 0.26f)
                    lineTo(w * 0.74f, h * 0.68f)
                    cubicTo(w * 0.62f, h * 0.84f, cx, h * 0.92f, cx, h * 0.92f)
                    cubicTo(cx, h * 0.92f, w * 0.38f, h * 0.84f, w * 0.26f, h * 0.68f)
                    lineTo(w * 0.18f, h * 0.26f)
                    close()
                }
                drawPath(path, gold, style = Stroke(width = stroke))
                drawLine(gold, Offset(cx, h * 0.34f), Offset(cx, h * 0.66f), strokeWidth = stroke)
                drawLine(gold, Offset(w * 0.36f, h * 0.50f), Offset(w * 0.64f, h * 0.50f), strokeWidth = stroke)
            }
        }
    }
}

/** v9 category grid: two columns, count at the start edge, gold glyph, hairline progress. */
@Composable
fun AzkarV9CategoryCard(
    title: String,
    count: Int,
    done: Int,
    selected: Boolean,
    glyph: Int,
    onSelect: () -> Unit,
    modifier: Modifier = Modifier
) {
    val gold = mihrabGold()
    val fraction = if (count == 0) 0f else done.toFloat() / count.toFloat()
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .background(mihrabPanel())
            .border(
                1.dp,
                if (selected) gold.copy(alpha = 0.6f) else mihrabHairline(),
                RoundedCornerShape(20.dp)
            )
            .clickable(onClick = onSelect)
            .padding(14.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "$count",
                fontFamily = PlexFamily,
                fontSize = 12.sp,
                color = mihrabTextSecondary()
            )
            CategoryGlyph(glyph)
        }
        Spacer(Modifier.height(6.dp))
        Text(
            text = title,
            fontFamily = AmiriFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 18.sp,
            color = mihrabTextPrimary(),
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(10.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(2.dp)
                .clip(RoundedCornerShape(1.dp))
                .background(A9Gold.copy(alpha = 0.16f))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(fraction.coerceIn(0f, 1f))
                    .height(2.dp)
                    .background(gold)
            )
        }
    }
}

/** v9 dhikr of the day: one dhikr, its counter, tap to count. */
@Composable
fun AzkarV9DhikrOfDay(
    text: String,
    done: Int,
    total: Int,
    onTap: () -> Unit,
    modifier: Modifier = Modifier
) {
    val gold = mihrabGold()
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(mihrabPanel())
            .border(1.dp, gold.copy(alpha = 0.35f), RoundedCornerShape(24.dp))
            .clickable(onClick = onTap)
            .padding(18.dp)
            .testTag("azkar_v9_dhikr_of_day")
    ) {
        Text(stringResource(R.string.azkar_dhikr_of_day), style = MihrabType.caption, color = gold)
        Spacer(Modifier.height(10.dp))
        Text(
            text = text,
            fontFamily = AmiriFontFamily,
            fontSize = 22.sp,
            lineHeight = 38.sp,
            color = mihrabTextPrimary(),
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(12.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(stringResource(R.string.azkar_done_of_total, done, total), style = MihrabType.micro, color = mihrabTextSecondary())
            Text(stringResource(R.string.azkar_tap_to_count), style = MihrabType.micro, color = mihrabTextSecondary())
        }
    }
}
