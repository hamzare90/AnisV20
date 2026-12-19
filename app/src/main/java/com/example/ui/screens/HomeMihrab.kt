package com.example.ui.screens

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DateRange
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.MihrabArch
import com.example.ui.theme.MihrabMotion
import com.example.ui.theme.MihrabRadius
import com.example.ui.theme.MihrabSpace
import com.example.ui.theme.MihrabType
import com.example.ui.theme.mihrabBg
import com.example.ui.theme.mihrabEmerald
import com.example.ui.theme.mihrabGold
import com.example.ui.theme.mihrabGoldFillActive
import com.example.ui.theme.mihrabGoldHairline
import com.example.ui.theme.mihrabHairline
import com.example.ui.theme.mihrabIsDark
import com.example.ui.theme.mihrabSurface
import com.example.ui.theme.mihrabTextPrimary
import com.example.ui.theme.mihrabTextSecondary
import com.example.ui.theme.mihrabTextTertiary
import androidx.compose.animation.core.tween

@Composable
fun MihrabHomeHeader(
    greeting: String,
    subtitle: String,
    online: Boolean,
    onCalendar: () -> Unit,
    onBell: () -> Unit,
    onSearch: () -> Unit,
    onCustomize: () -> Unit,
    onSettings: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(top = 4.dp, bottom = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(greeting, style = MihrabType.h1.copy(fontSize = 21.sp, lineHeight = 32.sp), color = mihrabTextPrimary())
            Text(
                subtitle,
                style = MihrabType.caption,
                color = mihrabTextTertiary(),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (!online) Text(stringResource(R.string.state_offline), style = MihrabType.micro, color = mihrabGold())
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            MihrabIconButton(Icons.Rounded.DateRange, stringResource(R.string.cd_calendar), onCalendar, "home_calendar_button")
            MihrabIconButton(Icons.Rounded.Notifications, stringResource(R.string.cd_notifications), onBell, "home_bell_button")
            MihrabIconButton(Icons.Rounded.Search, stringResource(R.string.cd_search), onSearch, "home_search_button")
            MihrabIconButton(Icons.Rounded.Settings, stringResource(R.string.cd_settings), onSettings, "home_settings_button")
        }
    }
}

@Composable
private fun MihrabIconButton(icon: ImageVector, label: String, onClick: () -> Unit, tag: String) {
    Box(
        modifier = Modifier
            .size(40.dp)
            .clip(RoundedCornerShape(MihrabRadius.inner))
            .background(mihrabSurface())
            .border(1.dp, mihrabHairline(), RoundedCornerShape(MihrabRadius.inner))
            .clickable(onClick = onClick)
            .testTag(tag),
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, contentDescription = label, tint = mihrabTextSecondary(), modifier = Modifier.size(19.dp))
    }
}

@Composable
fun MihrabArchHero(
    prayerName: String,
    time: String,
    remaining: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val glow = if (mihrabIsDark()) mihrabGold().copy(alpha = 0.0f) else mihrabGold().copy(alpha = 0.16f)
    Box(modifier = modifier.fillMaxWidth().height(196.dp)) {
        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .offset(y = (-70).dp)
                .size(300.dp)
                .clip(CircleShape)
                .background(
                    Brush.radialGradient(
                        listOf(
                            if (mihrabIsDark()) mihrabEmerald().copy(alpha = 0.34f) else glow,
                            Color.Transparent
                        )
                    )
                )
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .clip(MihrabArch)
                .background(
                    if (mihrabIsDark()) {
                        Brush.verticalGradient(listOf(Color(0xFF0E2E27), Color(0xFF0A211C)))
                    } else {
                        Brush.verticalGradient(listOf(Color(0xFFFFFDF8), Color(0xFFF6EEDC)))
                    }
                )
                .border(1.dp, mihrabGoldHairline(), MihrabArch)
                .clickable(onClick = onClick)
                .testTag("home_prayer_hero_card")
                .padding(horizontal = 18.dp, vertical = 22.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                stringResource(R.string.home_next_prayer),
                style = MihrabType.caption.copy(letterSpacing = 0.9.sp),
                color = mihrabTextTertiary()
            )
            Text(prayerName, style = MihrabType.h1, color = mihrabTextPrimary(), maxLines = 1)
            Text(time, style = MihrabType.bigTime.copy(fontFeatureSettings = "tnum"), color = mihrabTextPrimary())
            Box(
                modifier = Modifier
                    .padding(top = 6.dp)
                    .clip(RoundedCornerShape(MihrabRadius.pill))
                    .border(1.dp, mihrabGoldHairline(), RoundedCornerShape(MihrabRadius.pill))
                    .padding(horizontal = 14.dp, vertical = 5.dp)
            ) {
                Text(remaining, style = MihrabType.label, color = mihrabGold())
            }
        }
    }
}

@Composable
fun MihrabSectionRow(title: String, actionLabel: String, onAction: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(title, style = MihrabType.section, color = mihrabTextPrimary())
        Text(
            actionLabel,
            style = MihrabType.label.copy(fontWeight = FontWeight.SemiBold, fontSize = 12.5.sp),
            color = mihrabGold(),
            modifier = Modifier.clickable(onClick = onAction)
        )
    }
}

@Composable
fun MihrabCoverCard(
    surahName: String,
    reciter: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Box(
        modifier = modifier
            .height(156.dp)
            .clip(RoundedCornerShape(MihrabRadius.cover))
            .background(
                if (mihrabIsDark()) {
                    Brush.verticalGradient(listOf(Color(0xFF123029), Color(0xFF0A1E19)))
                } else {
                    Brush.verticalGradient(listOf(Color(0xFFEDF3EC), Color(0xFFE3EAD9)))
                }
            )
            .border(1.dp, mihrabHairline(), RoundedCornerShape(MihrabRadius.cover))
            .clickable(onClick = onClick)
    ) {
        com.example.ui.theme.MihrabOctagon(
            modifier = Modifier.align(Alignment.Center).size(104.dp),
            color = mihrabGold().copy(alpha = if (mihrabIsDark()) 0.22f else 0.28f),
            strokeDp = 1f
        )
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .height(74.dp)
                .background(
                    Brush.verticalGradient(
                        listOf(
                            Color.Transparent,
                            if (mihrabIsDark()) Color(0xE60A1E19) else Color(0xF2F6EFE0)
                        )
                    )
                )
        )
        Column(
            modifier = Modifier.align(Alignment.BottomStart).padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(1.dp)
        ) {
            Text(surahName, style = MihrabType.bodySm.copy(fontWeight = FontWeight.SemiBold), color = mihrabTextPrimary(), maxLines = 1)
            Text(reciter, style = MihrabType.micro, color = mihrabTextSecondary(), maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

@Composable
fun MihrabAmbientCard(
    title: String,
    subtitle: String,
    enabled: Boolean,
    onToggle: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(MihrabRadius.card))
            .background(mihrabSurface())
            .border(1.dp, mihrabHairline(), RoundedCornerShape(MihrabRadius.card))
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(RoundedCornerShape(MihrabRadius.thumb))
                .border(1.dp, mihrabGoldHairline(), RoundedCornerShape(MihrabRadius.thumb)),
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painterResource(id = R.drawable.ic_nav_listen_filled),
                contentDescription = null,
                colorFilter = ColorFilter.tint(mihrabGold()),
                modifier = Modifier.size(18.dp)
            )
        }
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(title, style = MihrabType.title.copy(fontSize = 14.5.sp), color = mihrabTextPrimary(), maxLines = 1)
            Text(subtitle, style = MihrabType.caption, color = mihrabTextTertiary(), maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        MihrabToggle(enabled = enabled, onToggle = onToggle)
    }
}

@Composable
private fun MihrabToggle(enabled: Boolean, onToggle: () -> Unit) {
    val knob by animateDpAsState(
        targetValue = if (enabled) 20.dp else 2.dp,
        animationSpec = tween(MihrabMotion.standardMs), label = "knob"
    )
    Box(
        modifier = Modifier
            .width(44.dp)
            .height(26.dp)
            .clip(RoundedCornerShape(MihrabRadius.pill))
            .background(if (enabled) mihrabEmerald() else mihrabProgressTrackColor())
            .clickable(onClick = onToggle)
            .padding(3.dp)
    ) {
        Box(
            modifier = Modifier
                .offset(x = knob)
                .size(20.dp)
                .clip(CircleShape)
                .background(Color(0xFFFFFDF8))
        )
    }
}

@Composable
private fun mihrabProgressTrackColor(): Color =
    if (mihrabIsDark()) Color(0x1FF4EFE4) else Color(0x1A0C1F1A)

@Composable
fun MihrabQuickTile(
    icon: Painter,
    name: String,
    value: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(MihrabRadius.card))
            .background(mihrabSurface())
            .border(1.dp, mihrabHairline(), RoundedCornerShape(MihrabRadius.card))
            .clickable(onClick = onClick)
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Image(
            painter = icon,
            contentDescription = null,
            colorFilter = ColorFilter.tint(mihrabGold()),
            modifier = Modifier.size(19.dp)
        )
        Text(name, style = MihrabType.bodySm.copy(fontWeight = FontWeight.SemiBold, fontSize = 13.sp), color = mihrabTextPrimary(), maxLines = 1)
        Text(value, style = MihrabType.caption, color = mihrabTextTertiary(), maxLines = 1)
    }
}

data class MihrabTab(val label: String, val icon: Int, val tag: String)

@Composable
fun MihrabBottomBar(
    tabs: List<MihrabTab>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                if (mihrabIsDark()) Color(0xF205100D) else Color(0xF7FCF8F0)
            )
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(if (mihrabIsDark()) MihrabColorHairline() else Color(0xFFE6DBC6))
        )
        Row(
            modifier = Modifier.fillMaxWidth().height(80.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            tabs.forEachIndexed { index, tab ->
                val active = index == selectedIndex
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clickable { onSelect(index) }
                        .testTag(tab.tag),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(width = 42.dp, height = 28.dp)
                            .clip(RoundedCornerShape(MihrabRadius.pill))
                            .background(if (active) mihrabGoldFillActive() else Color.Transparent),
                        contentAlignment = Alignment.Center
                    ) {
                        Image(
                            painter = painterResource(id = tab.icon),
                            contentDescription = tab.label,
                            colorFilter = ColorFilter.tint(if (active) mihrabGold() else mihrabTextTertiary()),
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    Text(
                        tab.label,
                        style = MihrabType.barLabel,
                        color = if (active) mihrabGold() else mihrabTextTertiary(),
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(top = 5.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun MihrabColorHairline(): Color = Color(0x16F4EFE4)
