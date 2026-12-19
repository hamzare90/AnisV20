package com.example.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.foundation.Image
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import com.example.R
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.PlexFamily

private val Gold = Color(0xFFC8A85A)
private val HeroTop = Color(0xFF1C674B)
private val HeroBottom = Color(0xFF08291F)
private val HeroFrame = Color(0xFFC8A85A)
private val MosqueTint = Color(0xFF083026)
private val WarmGold = Color(0xFFE8B258)
private val Cream9 = Color(0xFFF7F1E4)

/** v9 header: greeting + name at the start edge, Hijri pill at the end edge. */
@Composable
fun HomeV9Header(name: String, hijri: String, onCalendar: () -> Unit, onSettings: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(
            modifier = Modifier
                .clickable(onClick = onSettings)
                .testTag("home_settings_button"),
            horizontalAlignment = Alignment.Start
        ) {
            Text(stringResource(R.string.home_greeting), fontFamily = PlexFamily, fontSize = 13.sp, color = Cream9.copy(alpha = 0.62f))
            Text(
                text = name,
                fontFamily = AmiriFontFamily,
                fontSize = 30.sp,
                fontWeight = FontWeight.Bold,
                color = Cream9
            )
        }
        Row(
            modifier = Modifier
                .height(44.dp)
                .clip(RoundedCornerShape(22.dp))
                .border(1.dp, Gold.copy(alpha = 0.38f), RoundedCornerShape(22.dp))
                .clickable(onClick = onCalendar)
                .padding(horizontal = 14.dp)
                .testTag("home_hijri_pill"),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Rounded.DarkMode, contentDescription = null, tint = Gold, modifier = Modifier.size(15.dp))
            Spacer(Modifier.width(7.dp))
            Text(hijri, fontFamily = PlexFamily, fontSize = 12.sp, color = Cream9.copy(alpha = 0.88f))
        }
    }
}

/** v9 prayer card: ornamented emerald panel, countdown, arch card for the next prayer. */
@Composable
fun PrayerHeroCard(
    remaining: String,
    prayerName: String,
    prayerTime: String,
    nextLabel: String,
    city: String,
    onOpenTimes: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(250.dp)
            .clip(RoundedCornerShape(24.dp))
            .background(Brush.verticalGradient(listOf(HeroTop, Color(0xFF0E4635), HeroBottom), startY = 0f, endY = 900f))
            .testTag("home_prayer_card")
    ) {
        // Inner glow along the top edge.
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(120.dp)
                .background(
                    Brush.verticalGradient(
                        listOf(Color.White.copy(alpha = 0.035f), Color.Transparent)
                    )
                )
        )
        // Mosque silhouette at the end edge with a warm glow behind the dome.
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(WarmGold.copy(alpha = 0.30f), Color.Transparent),
                    center = Offset(w * 0.20f, h * 0.78f),
                    radius = w * 0.28f
                ),
                radius = w * 0.28f,
                center = Offset(w * 0.20f, h * 0.78f)
            )
            val unit = (w * 0.44f) / 240f
            val originX = w * 0.04f
            val originY = h * 0.985f
            fun dy(v: Float) = originY - (210f - v) * unit
            fun rect(l: Float, top: Float, r: Float, b: Float) {
                drawRect(
                    MosqueTint,
                    Offset(originX + l * unit, originY - (210f - top) * unit),
                    androidx.compose.ui.geometry.Size((r - l) * unit, (b - top) * unit)
                )
            }
            // Main hall, dome, minarets.
            rect(44f, 138f, 196f, 210f)
            val dome = Path().apply {
                moveTo(originX + 62 * unit, dy(138f))
                cubicTo(originX + 62 * unit, dy(100f), originX + 88 * unit, dy(80f), originX + 120 * unit, dy(72f))
                cubicTo(originX + 152 * unit, dy(80f), originX + 178 * unit, dy(100f), originX + 178 * unit, dy(138f))
                close()
            }
            drawPath(dome, MosqueTint)
            rect(28f, 92f, 50f, 210f)
            rect(190f, 92f, 212f, 210f)
            drawCircle(MosqueTint, radius = 11 * unit, center = Offset(originX + 39 * unit, dy(92f)))
            drawCircle(MosqueTint, radius = 11 * unit, center = Offset(originX + 201 * unit, dy(92f)))
        }
        // Gold hairline frame inset 10 dp, with the card ornament top and bottom centre.
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(10.dp)
                .border(1.dp, HeroFrame.copy(alpha = 0.42f), RoundedCornerShape(18.dp))
        )
        CardOrnament(Modifier.align(Alignment.TopCenter))
        CardOrnament(Modifier.align(Alignment.BottomCenter))
        Row(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(start = 14.dp, bottom = 10.dp)
                .height(34.dp)
                .clip(RoundedCornerShape(17.dp))
                .background(Color(0xFF04150F).copy(alpha = 0.80f))
                .border(1.dp, Gold.copy(alpha = 0.30f), RoundedCornerShape(17.dp))
                .clickable(onClick = onOpenTimes)
                .padding(horizontal = 14.dp)
                .testTag("home_prayer_times_pill"),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(stringResource(R.string.home_prayer_times), fontFamily = PlexFamily, fontSize = 12.sp, color = Cream9.copy(alpha = 0.9f))
            Spacer(Modifier.width(8.dp))
            CalendarGlyph(Modifier.size(14.dp))
        }

                Box(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(top = 16.dp, end = 20.dp)
                        .width(112.dp)
                        .height(150.dp)
                        .testTag("home_next_prayer_arch")
                ) {
                    Canvas(Modifier.fillMaxSize()) {
                        val w = size.width
                        val h = size.height
                        val p = Path().apply {
                            moveTo(0f, h)
                            lineTo(0f, h * 0.34f)
                            cubicTo(0f, h * 0.10f, w * 0.5f, 0f, w * 0.5f, 0f)
                            cubicTo(w * 0.5f, 0f, w, h * 0.10f, w, h * 0.34f)
                            lineTo(w, h)
                        }
                        drawPath(p, Brush.verticalGradient(listOf(Color(0xFF0B3A2C), Color(0xFF061F19))), style = androidx.compose.ui.graphics.drawscope.Fill)
                        drawPath(p, HeroFrame.copy(alpha = 0.55f), style = Stroke(1.2.dp.toPx()))
                    }
                    Column(
                        modifier = Modifier.fillMaxSize().padding(top = 22.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        MihrabArchGlyph(tint = Gold, size = 20.dp)
                        Spacer(Modifier.height(10.dp))
                        Text(prayerName, fontFamily = PlexFamily, fontSize = 17.sp, fontWeight = FontWeight.Bold, color = Cream9)
                        Spacer(Modifier.height(6.dp))
                        Text(prayerTime, fontFamily = PlexFamily, fontSize = 19.sp, fontWeight = FontWeight.Bold, color = Gold)
                    }
                }
            Column(
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .padding(start = 20.dp, end = 132.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(nextLabel, fontFamily = PlexFamily, fontSize = 11.sp, color = Cream9.copy(alpha = 0.60f))
                Text(
                    text = if (remaining.length >= 5) remaining.take(5) else remaining,
                    fontFamily = PlexFamily,
                    fontSize = 34.sp,
                    fontWeight = FontWeight.Bold,
                    color = Cream9,
                    modifier = Modifier.testTag("home_countdown")
                )
                Text(city, fontFamily = PlexFamily, fontSize = 11.sp, color = Cream9.copy(alpha = 0.62f))
            }
        }
    }

/** Small calendar glyph; the icon jar has no calendar, so it is drawn. */
@Composable
private fun CalendarGlyph(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val stroke = 1.2.dp.toPx()
        drawRoundRect(
            color = Gold,
            topLeft = Offset(0f, h * 0.14f),
            size = androidx.compose.ui.geometry.Size(w, h * 0.86f),
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(w * 0.16f),
            style = Stroke(stroke)
        )
        drawLine(Gold, Offset(0f, h * 0.42f), Offset(w, h * 0.42f), stroke)
        drawLine(Gold, Offset(w * 0.26f, 0f), Offset(w * 0.26f, h * 0.26f), stroke)
        drawLine(Gold, Offset(w * 0.74f, 0f), Offset(w * 0.74f, h * 0.26f), stroke)
    }
}

@Composable
private fun CardOrnament(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.size(width = 44.dp, height = 13.dp)) {
        val w = size.width
        val h = size.height
        val stroke = 1.dp.toPx()
        val p = Path().apply {
            moveTo(w * 0.32f, h)
            lineTo(w * 0.32f, h * 0.50f)
            cubicTo(w * 0.32f, h * 0.10f, w * 0.68f, h * 0.10f, w * 0.68f, h * 0.50f)
            lineTo(w * 0.68f, h)
        }
        drawPath(p, HeroFrame.copy(alpha = 0.55f), style = Stroke(stroke))
        drawLine(HeroFrame.copy(alpha = 0.55f), Offset(0f, h), Offset(w * 0.24f, h), stroke)
        drawLine(HeroFrame.copy(alpha = 0.55f), Offset(w * 0.76f, h), Offset(w, h), stroke)
        drawCircle(HeroFrame.copy(alpha = 0.65f), radius = 1.7.dp.toPx(), center = Offset(w * 0.5f, h * 0.62f))
    }
}

@Composable
private fun MihrabArchGlyph(tint: Color, size: androidx.compose.ui.unit.Dp) {
    Canvas(modifier = Modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val p = Path().apply {
            moveTo(w * 0.12f, h)
            lineTo(w * 0.12f, h * 0.42f)
            cubicTo(w * 0.12f, h * 0.10f, w * 0.88f, h * 0.10f, w * 0.88f, h * 0.42f)
            lineTo(w * 0.88f, h)
        }
        drawPath(p, tint, style = Stroke(1.4.dp.toPx()))
        drawCircle(tint, radius = w * 0.06f, center = Offset(w * 0.5f, h * 0.30f))
    }
}

enum class CoverKind { STAR, ARCH, CRESCENT }

/** v9 cover glyph: the designer's SVG, converted to a vector drawable. */
@Composable
fun CoverGlyph(kind: CoverKind, size: androidx.compose.ui.unit.Dp = 116.dp, modifier: Modifier = Modifier) {
    val res = when (kind) {
        CoverKind.STAR -> R.drawable.cover_star
        CoverKind.ARCH -> R.drawable.cover_arch
        CoverKind.CRESCENT -> R.drawable.cover_crescent
    }
    Image(
        painter = painterResource(id = res),
        contentDescription = null,
        contentScale = ContentScale.Crop,
        modifier = modifier.size(size)
    )
}

/** v9 continue card: 56 dp cover in the ring, gold progress, emerald play circle. */
@Composable
fun ContinueCard(
    surahName: String,
    reciter: String,
    ayah: Int,
    progress: Float,
    onPlay: () -> Unit,
    onOpen: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(88.dp)
            .clip(RoundedCornerShape(22.dp))
            .background(Color(0xFF071C16).copy(alpha = 0.92f))
            .border(1.dp, Color.White.copy(alpha = 0.07f), RoundedCornerShape(22.dp))
            .clickable(onClick = onOpen)
            .padding(horizontal = 16.dp)
            .testTag("home_continue_card")
    ) {
        Row(modifier = Modifier.fillMaxSize(), verticalAlignment = Alignment.CenterVertically) {
            // Play circle at the end edge.
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .clip(CircleShape)
                    .background(Brush.radialGradient(listOf(Color(0xFF2EA07C), Color(0xFF0B3A2C))))
                    .clickable(onClick = onPlay)
                    .testTag("home_continue_play"),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Rounded.PlayArrow, contentDescription = stringResource(R.string.cd_play), tint = Color.White, modifier = Modifier.size(26.dp))
            }
            Spacer(Modifier.weight(1f))
            Column(horizontalAlignment = Alignment.End) {
                Text(surahName, fontFamily = AmiriFontFamily, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Cream9)
                Text(
                    stringResource(R.string.home_reciter_ayah, reciter, ayah),
                    fontFamily = PlexFamily,
                    fontSize = 12.sp,
                    color = Cream9.copy(alpha = 0.58f)
                )
                Spacer(Modifier.height(10.dp))
                Box(
                    modifier = Modifier
                        .width(150.dp)
                        .height(3.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(Color.White.copy(alpha = 0.10f))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(progress.coerceIn(0f, 1f))
                            .fillMaxSize()
                            .clip(RoundedCornerShape(2.dp))
                            .background(Gold)
                    )
                }
            }
            Spacer(Modifier.width(14.dp))
            Box(
                modifier = Modifier.size(64.dp),
                contentAlignment = Alignment.Center
            ) {
                Canvas(Modifier.fillMaxSize()) {
                    val r = this.size.minDimension / 2f
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(Color.Transparent, WarmGold.copy(alpha = 0.20f), WarmGold.copy(alpha = 0.46f)),
                            center = center,
                            radius = r
                        ),
                        radius = r
                    )
                    drawCircle(Gold.copy(alpha = 0.86f), radius = r - 0.8.dp.toPx(), style = Stroke(1.5.dp.toPx()))
                }
                Box(
                    modifier = Modifier
                        .size(50.dp)
                        .clip(CircleShape)
                        .background(Brush.radialGradient(listOf(Color(0xFF2E7F66), Color(0xFF0A2C24))))
                )
                Icon(Icons.Rounded.Headphones, contentDescription = null, tint = Cream9.copy(alpha = 0.9f), modifier = Modifier.size(20.dp))
            }
        }
    }
}

/** v9 wird card: circular gold ring plus a linear bar. */
@Composable
fun WirdCard(title: String, subtitle: String, fraction: Float, onStart: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(Color(0xFF071C16).copy(alpha = 0.92f))
            .border(1.dp, Color.White.copy(alpha = 0.07f), RoundedCornerShape(22.dp))
            .clickable(onClick = onStart)
            .padding(16.dp)
            .testTag("home_wird_card")
    ) {
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(modifier = Modifier.size(58.dp), contentAlignment = Alignment.Center) {
                    Canvas(Modifier.fillMaxSize()) {
                        val r = this.size.minDimension / 2f - 2.dp.toPx()
                        drawCircle(Color.White.copy(alpha = 0.10f), radius = r, style = Stroke(3.dp.toPx()))
                        drawArc(
                            color = Gold,
                            startAngle = -90f,
                            sweepAngle = 360f * fraction.coerceIn(0.02f, 1f),
                            useCenter = false,
                            style = Stroke(3.dp.toPx(), cap = androidx.compose.ui.graphics.StrokeCap.Round),
                            topLeft = Offset(center.x - r, center.y - r),
                            size = androidx.compose.ui.geometry.Size(r * 2, r * 2)
                        )
                    }
                    Text(
                        "${(fraction * 100).toInt()}%",
                        fontFamily = PlexFamily,
                        fontSize = 12.sp,
                        color = Gold
                    )
                }
                Spacer(Modifier.weight(1f))
                Column(horizontalAlignment = Alignment.End) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(title, fontFamily = PlexFamily, fontSize = 17.sp, fontWeight = FontWeight.Bold, color = Cream9)
                        Spacer(Modifier.width(8.dp))
                        Icon(Icons.Rounded.AutoStories, contentDescription = null, tint = Gold, modifier = Modifier.size(16.dp))
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(subtitle, fontFamily = PlexFamily, fontSize = 12.sp, color = Cream9.copy(alpha = 0.58f))
                }
            }
            Spacer(Modifier.height(14.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(3.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(Color.White.copy(alpha = 0.10f))
            ) {
                Row(modifier = Modifier.fillMaxSize()) {
                    Box(modifier = Modifier.weight(1f).fillMaxSize())
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxSize()
                            .clip(RoundedCornerShape(2.dp))
                            .background(Gold)
                    )
                }
            }
        }
    }
}
