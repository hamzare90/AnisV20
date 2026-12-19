package com.example.ui.components

import androidx.compose.foundation.Image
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
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.AnisThemeTokens

/**
 * Anis 3.0 home: the night-mosque artwork, the gold wordmark, the continue-listening card,
 * the 2x3 service grid, the du'a card and the prayer strip.
 */

private val glassShape = RoundedCornerShape(26.dp)

@Composable
fun Anis3GlassCard(
    modifier: Modifier = Modifier,
    borderGold: Boolean = false,
    content: @Composable () -> Unit
) {
    val glass = AnisThemeTokens.colors.glassIntensity.coerceIn(0.35f, 1f)
    Box(
        modifier = modifier
            .clip(glassShape)
            .background(
                Brush.verticalGradient(
                    listOf(
                        AnisThemeTokens.colors.cardElevated.copy(alpha = 0.60f + 0.34f * glass),
                        AnisThemeTokens.colors.backgroundGradientBottom.copy(alpha = 0.52f + 0.36f * glass)
                    )
                )
            )
            .border(
                width = 1.dp,
                brush = Brush.verticalGradient(
                    listOf(
                        if (borderGold) AnisThemeTokens.colors.gold.copy(alpha = 0.45f)
                        else if (AnisThemeTokens.colors.isDark) Color.White.copy(alpha = 0.14f)
                        else MaterialTheme.colorScheme.outline.copy(alpha = 0.55f),
                        MaterialTheme.colorScheme.primary.copy(alpha = 0.18f)
                    )
                ),
                shape = glassShape
            )
    ) { content() }
}

/** Hero artwork with the wordmark and the two top actions. */
@Composable
fun Anis3HomeHero(
    name: String,
    hijri: String,
    onSettings: () -> Unit,
    onCalendar: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier.fillMaxWidth().height(360.dp)) {
        Image(
            painter = painterResource(R.drawable.img_anis3_hero),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        // Fade the artwork into the app background at the bottom.
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0.45f to Color.Transparent,
                        0.78f to AnisThemeTokens.colors.backgroundGradientBottom.copy(alpha = 0.55f),
                        1f to AnisThemeTokens.colors.backgroundGradientBottom
                    )
                )
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 18.dp, end = 18.dp, top = 14.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            HeroCircleIcon(Icons.Rounded.Settings, stringResource(R.string.cd_settings), "home_settings_button", onSettings)
            HeroCircleIcon(Icons.Rounded.Notifications, stringResource(R.string.cd_calendar), "home_calendar_button", onCalendar)
        }
        Column(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 58.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "أنيس",
                style = TextStyle(
                    brush = Brush.verticalGradient(listOf(Color(0xFFF6E3AE), AnisThemeTokens.colors.gold, Color(0xFFB98F3E))),
                    fontSize = 54.sp,
                    fontWeight = FontWeight.Bold
                )
            )
            Text(
                text = "Anis",
                color = AnisThemeTokens.colors.gold.copy(alpha = 0.85f),
                fontSize = 15.sp,
                letterSpacing = 6.sp,
                fontWeight = FontWeight.Medium
            )
            Spacer(Modifier.height(6.dp))
            Box(
                modifier = Modifier
                    .width(120.dp)
                    .height(1.dp)
                    .background(Brush.horizontalGradient(listOf(Color.Transparent, AnisThemeTokens.colors.gold.copy(alpha = 0.7f), Color.Transparent)))
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = androidx.compose.ui.res.stringResource(R.string.home_v3_tagline),
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.9f),
                fontSize = 13.sp
            )
        }
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = hijri, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp)
        }
    }
}

@Composable
private fun HeroCircleIcon(icon: ImageVector, label: String, tag: String, onClick: () -> Unit) {
    // 48 dp touch target; the 40 dp disc stays the visible size.
    Box(
        modifier = Modifier
            .size(48.dp)
            .clip(CircleShape)
            .clickable(onClick = onClick)
            .testTag(tag),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(AnisThemeTokens.colors.backgroundGradientBottom.copy(alpha = 0.45f))
                .border(1.dp, Color.White.copy(alpha = 0.16f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = label, tint = MaterialTheme.colorScheme.onSurface, modifier = Modifier.size(19.dp))
        }
    }
}

/** Continue listening: play, the ayah, and its reference. */
@Composable
fun Anis3ContinueCard(
    ayahText: String,
    ayahReference: String,
    progress: Float,
    onPlay: () -> Unit,
    onOpen: () -> Unit,
    modifier: Modifier = Modifier
) {
    Anis3GlassCard(modifier = modifier.fillMaxWidth().clickable(onClick = onOpen), borderGold = true) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(Brush.verticalGradient(listOf(MaterialTheme.colorScheme.primary, Color(0xFF4A2FA8))))
                    .clickable(onClick = onPlay),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Rounded.PlayArrow, contentDescription = stringResource(R.string.cd_play), tint = Color.White, modifier = Modifier.size(24.dp))
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = ayahText,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontSize = 15.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Start
                )
                Spacer(Modifier.height(4.dp))
                Text(text = ayahReference, color = AnisThemeTokens.colors.gold.copy(alpha = 0.85f), fontSize = 11.sp)
            }
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(3.dp)
                .background(
                    if (AnisThemeTokens.colors.isDark) Color.White.copy(alpha = 0.10f)
                    else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f)
                )
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(progress.coerceIn(0.04f, 1f))
                    .height(3.dp)
                    .background(Brush.horizontalGradient(listOf(MaterialTheme.colorScheme.primary, AnisThemeTokens.colors.gold)))
            )
        }
    }
}

/** One of the six large home tiles: icon in a soft circle, title, one-line subtitle. */
@Composable
fun Anis3ServiceTile(
    title: String,
    subtitle: String,
    icon: ImageVector? = null,
    iconRes: Int? = null,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    testTag: String = "",
    highlighted: Boolean = false
) {
    Box(
        modifier = modifier
            .height(120.dp)
            .clip(RoundedCornerShape(24.dp))
            .background(
                if (highlighted) {
                    Brush.verticalGradient(listOf(Color(0xFF3A2B7A), Color(0xFF241B54)))
                } else {
                    Brush.verticalGradient(listOf(AnisThemeTokens.colors.cardElevated.copy(alpha = 0.92f), AnisThemeTokens.colors.backgroundGradientBottom.copy(alpha = 0.92f)))
                }
            )
            .border(
                1.dp,
                if (highlighted) MaterialTheme.colorScheme.primary.copy(alpha = 0.55f)
                else if (AnisThemeTokens.colors.isDark) Color.White.copy(alpha = 0.10f)
                else MaterialTheme.colorScheme.outline.copy(alpha = 0.45f),
                RoundedCornerShape(24.dp)
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 10.dp)
            .then(if (testTag.isNotEmpty()) Modifier.testTag(testTag) else Modifier)
    ) {
        Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.Center) {
            Box(
                modifier = Modifier.size(46.dp),
                contentAlignment = Alignment.Center
            ) {
                if (iconRes != null) {
                    Image(
                        painter = painterResource(iconRes),
                        contentDescription = null,
                        // The gold engravings need the darker gold to read on a light card.
                        colorFilter = if (AnisThemeTokens.colors.isDark) null
                        else ColorFilter.tint(AnisThemeTokens.colors.gold),
                        modifier = Modifier.size(44.dp)
                    )
                } else if (icon != null) {
                    Icon(icon, contentDescription = null, tint = if (highlighted) AnisThemeTokens.colors.gold else AnisThemeTokens.colors.gold.copy(alpha = 0.9f), modifier = Modifier.size(19.dp))
                }
            }
            Spacer(Modifier.height(6.dp))
            Text(
                text = title,
                color = if (highlighted) Color.White else MaterialTheme.colorScheme.onSurface,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = subtitle,
                color = if (highlighted) Color.White.copy(alpha = 0.82f) else MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 10.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

/** The slim prayer strip above the bottom bar. */
@Composable
fun Anis3PrayerStrip(
    city: String,
    nextPrayerName: String,
    nextPrayerTime: String,
    onOpen: () -> Unit,
    modifier: Modifier = Modifier
) {
    Anis3GlassCard(modifier = modifier.fillMaxWidth().testTag("home_prayer_strip").clickable(onClick = onOpen), borderGold = true) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(AnisThemeTokens.colors.gold.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Rounded.Notifications, contentDescription = null, tint = AnisThemeTokens.colors.gold, modifier = Modifier.size(17.dp))
            }
            Spacer(Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(text = nextPrayerName, color = MaterialTheme.colorScheme.onSurface, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                Text(text = city, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp)
            }
            Text(text = nextPrayerTime, color = AnisThemeTokens.colors.gold, fontSize = 20.sp, fontWeight = FontWeight.Bold)
        }
    }
}

/** Du'a card: the day's ayah or dhikr with its source. */
@Composable
fun Anis3DuaCard(
    title: String,
    text: String,
    source: String,
    modifier: Modifier = Modifier
) {
    Anis3GlassCard(modifier = modifier.fillMaxWidth()) {
        Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
            Text(text = title, color = AnisThemeTokens.colors.gold, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(8.dp))
            Text(text = text, color = MaterialTheme.colorScheme.onSurface, fontSize = 15.sp, maxLines = 3, overflow = TextOverflow.Ellipsis)
            Spacer(Modifier.height(6.dp))
            Text(text = source, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp)
        }
    }
}
