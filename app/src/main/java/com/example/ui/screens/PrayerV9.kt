package com.example.ui.screens

import com.example.ui.displayName

import com.example.R

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.PrayerType
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.MihrabArch
import com.example.ui.theme.MihrabType
import com.example.ui.theme.mihrabPanel
import com.example.ui.theme.mihrabTextPrimary
import com.example.ui.theme.PlexFamily
import com.example.ui.theme.mihrabHairline
import com.example.ui.theme.mihrabTextSecondary

private val P9Cream = Color(0xFFF7F1E4)
private val P9Gold = Color(0xFFC8A85A)
private val P9Emerald = Color(0xFF2FA37F)
private val P9HeroTop = Color(0xFF1C674B)
private val P9HeroMid = Color(0xFF0E4635)
private val P9HeroBottom = Color(0xFF08291F)
private val P9Rail = Color(0xFF3C4B44)

/** Small arch tick that sits on the hero's top and bottom centre edge. */
@Composable
private fun ArchTick(modifier: Modifier = Modifier) {
    Canvas(modifier.size(width = 30.dp, height = 16.dp)) {
        val w = size.width
        val h = size.height
        val p = Path().apply {
            moveTo(w * 0.16f, h)
            lineTo(w * 0.16f, h * 0.55f)
            cubicTo(w * 0.16f, h * 0.1f, w * 0.84f, h * 0.1f, w * 0.84f, h * 0.55f)
            lineTo(w * 0.84f, h)
        }
        drawPath(p, P9Gold.copy(alpha = 0.55f), style = Stroke(width = 1.2f, cap = StrokeCap.Round))
        drawCircle(P9Gold.copy(alpha = 0.75f), radius = 2f, center = Offset(w * 0.5f, h * 0.34f))
    }
}

/**
 * v9 prayer hero: the arch holds the countdown, the next prayer sits under it and the
 * day's first and last times sit in the arch's bottom corners. Gold marks the next prayer.
 */
@Composable
fun PrayerV9Hero(
    remaining: String,
    nextName: String,
    nextTime: String,
    sunriseTime: String,
    ishaTime: String,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(232.dp)
            .clip(MihrabArch)
            .background(
                Brush.verticalGradient(
                    listOf(P9HeroTop, P9HeroMid, P9HeroBottom),
                    startY = 0f,
                    endY = 1000f
                )
            )
            .border(1.dp, P9Gold.copy(alpha = 0.42f), MihrabArch)
            .testTag("prayer_v9_hero")
    ) {
        // Inner hairline that follows the arch instead of boxing it.
        Canvas(Modifier.fillMaxSize()) {
            val inset = 12.dp.toPx()
            val w = size.width - inset * 2f
            val h = size.height - inset * 2f
            val bottom = inset + h
            val p = Path().apply {
                moveTo(inset, bottom)
                lineTo(inset, inset + h * 0.52f)
                cubicTo(inset + w * 0.10f, inset + h * 0.20f, inset + w * 0.38f, inset + h * 0.03f, inset + w * 0.5f, inset)
                cubicTo(inset + w * 0.62f, inset + h * 0.03f, inset + w * 0.90f, inset + h * 0.20f, inset + w, inset + h * 0.52f)
                lineTo(inset + w, bottom)
            }
            drawPath(p, P9Gold.copy(alpha = 0.20f), style = Stroke(width = 1.4f))
        }
        ArchTick(Modifier.align(Alignment.TopCenter))
        ArchTick(Modifier.align(Alignment.BottomCenter))

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(start = 24.dp, end = 24.dp, top = 44.dp, bottom = 22.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = stringResource(R.string.prayer_time_left),
                fontFamily = PlexFamily,
                fontSize = 12.sp,
                color = P9Cream.copy(alpha = 0.62f)
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = remaining,
                fontFamily = PlexFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 34.sp,
                color = P9Cream
            )
            Spacer(Modifier.height(10.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = nextName,
                    fontFamily = AmiriFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp,
                    color = P9Cream
                )
                Spacer(Modifier.width(8.dp))
                Box(
                    Modifier
                        .size(5.dp)
                        .clip(CircleShape)
                        .background(P9Gold)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = nextTime,
                    fontFamily = PlexFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 16.sp,
                    color = P9Cream.copy(alpha = 0.9f)
                )
            }
        }

        Row(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(start = 22.dp, end = 22.dp, bottom = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = stringResource(R.string.prayer_sunrise_time, sunriseTime),
                fontFamily = PlexFamily,
                fontSize = 11.sp,
                color = P9Cream.copy(alpha = 0.55f)
            )
            Text(
                text = stringResource(R.string.prayer_isha_time, ishaTime),
                fontFamily = PlexFamily,
                fontSize = 11.sp,
                color = P9Cream.copy(alpha = 0.55f)
            )
        }
    }
}

/**
 * v9 prayer timeline: one hairline rail with a dot per prayer, the current prayer in a tinted
 * pill marked الآن, the next one carrying التالي in gold.
 */
@Composable
fun PrayerV9Timeline(
    times: (PrayerType) -> String,
    next: PrayerType?,
    modifier: Modifier = Modifier
) {
    val entries = PrayerType.entries
    val nextIndex = if (next == null) -1 else entries.indexOf(next)
    val currentIndex = if (nextIndex < 0) -1 else (nextIndex - 1 + entries.size) % entries.size
    Column(modifier.fillMaxWidth().testTag("prayer_v9_timeline")) {
        entries.forEachIndexed { index, prayer ->
            val isNext = index == nextIndex
            val isCurrent = index == currentIndex
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
            ) {
                Box(
                    modifier = Modifier
                        .align(Alignment.CenterStart)
                        .padding(start = 9.dp)
                        .width(1.dp)
                        .fillMaxSize()
                        .background(P9Rail.copy(alpha = 0.45f))
                )
                Box(
                    modifier = Modifier
                        .align(Alignment.CenterStart)
                        .padding(start = if (isNext || isCurrent) 5.5.dp else 6.5.dp)
                        .size(if (isNext || isCurrent) 9.dp else 7.dp)
                        .clip(CircleShape)
                        .background(
                            when {
                                isNext -> P9Gold
                                isCurrent -> P9Emerald
                                else -> P9Rail
                            }
                        )
                )
                Row(
                    modifier = Modifier
                        .align(Alignment.CenterStart)
                        .fillMaxWidth()
                        .padding(start = 26.dp)
                        .then(
                            if (isCurrent) {
                                Modifier
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(P9Emerald.copy(alpha = 0.13f))
                                    .border(1.dp, P9Emerald.copy(alpha = 0.38f), RoundedCornerShape(16.dp))
                                    .padding(horizontal = 14.dp, vertical = 8.dp)
                            } else {
                                Modifier.padding(horizontal = 4.dp, vertical = 8.dp)
                            }
                        ),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = prayer.displayName(),
                        fontFamily = AmiriFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 19.sp,
                        color = if (isNext) P9Gold else if (isCurrent) P9Cream else P9Cream.copy(alpha = 0.86f)
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (isNext) {
                            Text(
                                text = stringResource(R.string.prayer_badge_next),
                                style = MihrabType.caption,
                                color = P9Gold
                            )
                            Spacer(Modifier.width(6.dp))
                        }
                        if (isCurrent) {
                            Text(
                                text = stringResource(R.string.prayer_badge_now),
                                style = MihrabType.caption,
                                color = P9Emerald
                            )
                            Spacer(Modifier.width(6.dp))
                        }
                        Text(
                            text = times(prayer),
                            fontFamily = PlexFamily,
                            fontWeight = if (isNext || isCurrent) FontWeight.SemiBold else FontWeight.Normal,
                            fontSize = 15.sp,
                            color = if (isNext) P9Cream else mihrabTextSecondary()
                        )
                    }
                }
            }
        }
    }
}

/** v9 action pair: the adhan state card and the qibla card, one emerald action between them. */
@Composable
fun PrayerV9AdhanCard(
    toneTitle: String,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .background(mihrabPanel())
            .border(1.dp, mihrabHairline(), RoundedCornerShape(20.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 14.dp)
            .testTag("open_adhan_picker"),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Rounded.NotificationsActive,
                contentDescription = null,
                tint = P9Gold,
                modifier = Modifier.size(20.dp)
            )
            if (enabled) {
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .background(P9Emerald.copy(alpha = 0.22f))
                        .padding(horizontal = 8.dp, vertical = 3.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(stringResource(R.string.prayer_adhan_on), style = MihrabType.micro, color = P9Emerald)
                    Spacer(Modifier.width(3.dp))
                    Text("✓", style = MihrabType.micro, color = P9Emerald)
                }
            } else {
                Spacer(Modifier.width(1.dp))
            }
        }
        Spacer(Modifier.height(10.dp))
        Text(stringResource(R.string.prayer_adhan_title), fontFamily = AmiriFontFamily, fontWeight = FontWeight.Bold, fontSize = 19.sp, color = mihrabTextPrimary())
        Text(
            text = toneTitle,
            style = MihrabType.caption,
            color = mihrabTextSecondary(),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun PrayerV9QiblaCard(
    bearing: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .background(mihrabPanel())
            .border(1.dp, mihrabHairline(), RoundedCornerShape(20.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 14.dp)
            .testTag("prayer_v9_qibla_card"),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
            Icon(
                imageVector = Icons.Rounded.Explore,
                contentDescription = stringResource(R.string.prayer_qibla_title),
                tint = P9Gold,
                modifier = Modifier.size(20.dp)
            )
        }
        Spacer(Modifier.height(10.dp))
        Text(stringResource(R.string.prayer_qibla_title), fontFamily = AmiriFontFamily, fontWeight = FontWeight.Bold, fontSize = 19.sp, color = mihrabTextPrimary())
        Text(
            text = stringResource(R.string.prayer_qibla_direction, bearing),
            style = MihrabType.caption,
            color = mihrabTextSecondary(),
            maxLines = 1
        )
    }
}

/**
 * v9 week strip: Saturday to Friday around today. The selected day carries the gold ring,
 * today keeps a gold dot when another day is selected. Tapping a day loads that day's times.
 */
@Composable
fun PrayerV9WeekStrip(
    today: java.time.LocalDate,
    selected: java.time.LocalDate?,
    onSelect: (java.time.LocalDate) -> Unit,
    modifier: Modifier = Modifier
) {
    val sinceSaturday = ((today.dayOfWeek.value + 1) % 7).toLong()
    val start = today.minusDays(sinceSaturday)
    val uiLocale = androidx.compose.ui.platform.LocalConfiguration.current.locales.get(0)
        ?: java.util.Locale.getDefault()
    val names = java.time.format.DateTimeFormatter.ofPattern("EEE", uiLocale)
    val activeDay = selected ?: today
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(mihrabPanel())
            .border(1.dp, mihrabHairline(), RoundedCornerShape(18.dp))
            .padding(horizontal = 6.dp, vertical = 8.dp)
            .testTag("prayer_v9_week_strip"),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        (0 until 7).forEach { offset ->
            val day = start.plusDays(offset.toLong())
            val isSelected = day == activeDay
            val isToday = day == today
            Column(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(12.dp))
                    .then(
                        if (isSelected) Modifier
                            .border(1.dp, P9Gold.copy(alpha = 0.55f), RoundedCornerShape(12.dp))
                            .background(P9Gold.copy(alpha = 0.10f))
                        else Modifier
                    )
                    .clickable { onSelect(day) }
                    .padding(vertical = 6.dp)
                    .testTag("prayer_day_${day}"),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = day.format(names),
                    style = MihrabType.micro,
                    color = if (isSelected) P9Gold else mihrabTextSecondary(),
                    maxLines = 1
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = day.dayOfMonth.toString(),
                    fontFamily = PlexFamily,
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                    fontSize = 14.sp,
                    color = if (isSelected) mihrabTextPrimary() else mihrabTextSecondary()
                )
                Spacer(Modifier.height(2.dp))
                Box(
                    Modifier
                        .size(4.dp)
                        .clip(CircleShape)
                        .background(if (isToday && !isSelected) P9Gold else Color.Transparent)
                )
            }
        }
    }
}
