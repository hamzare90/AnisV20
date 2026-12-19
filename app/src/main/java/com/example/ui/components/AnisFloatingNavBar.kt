package com.example.ui.components

import android.provider.Settings
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.PlexFamily

private val BarFill = Color(0xFF061914).copy(alpha = 0.94f)  // replaced by theme tokens below
private val BarHairline = Color(0xFFF7F1E4).copy(alpha = 0.12f)
private val BarTopLight = Color.White.copy(alpha = 0.055f)
private val ActiveTint = Color(0xFFA8F0D2)
private val InactiveTint = Color(0xFFF7F1E4).copy(alpha = 0.72f)
private val GlowPeak = Color(0xFF1FA87C).copy(alpha = 0.34f)

data class FloatingNavItem(
    val label: String,
    val selectedIconRes: Int,
    val unselectedIconRes: Int,
    val testTag: String
)

/** True when the system asks for reduced motion (animator duration scale 0). */
@Composable
fun reducedMotion(): Boolean {
    val context = LocalContext.current
    val scale = remember {
        Settings.Global.getFloat(context.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f)
    }
    return scale == 0f
}

/**
 * The unselected 3.0 icons are drawn in pale gold for the night bar. On a light bar the same
 * artwork is used, redrawn in a dark ink so it reads. The selected tab keeps its own artwork.
 */
private fun lightUnselectedIcon(resId: Int): Int = when (resId) {
    com.example.R.drawable.ic3_nav_listen_off -> com.example.R.drawable.ic3_nav_listen_off_light
    com.example.R.drawable.ic3_nav_library_off -> com.example.R.drawable.ic3_nav_library_off_light
    com.example.R.drawable.ic3_nav_home_off -> com.example.R.drawable.ic3_nav_home_off_light
    com.example.R.drawable.ic3_nav_prayer_off -> com.example.R.drawable.ic3_nav_prayer_off_light
    com.example.R.drawable.ic3_nav_fav_off -> com.example.R.drawable.ic3_nav_fav_off_light
    else -> resId
}

/**
 * Floating bottom bar (sheet: bar-scenes, frames 1 and 3).
 * 64 dp tall, 12 dp side insets, radius 28, floating 40 dp above the bottom edge,
 * soft violet/blue glass glow travelling between the five slots.
 */
@Composable
fun AnisFloatingNavBar(
    items: List<FloatingNavItem>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val instant = reducedMotion()
    val rtl = androidx.compose.ui.platform.LocalLayoutDirection.current == androidx.compose.ui.unit.LayoutDirection.Rtl
    val travel = if (instant) 0 else 220
    val glow by animateFloatAsState(
        targetValue = selectedIndex.toFloat(),
        animationSpec = tween(travel),
        label = "navGlowTravel"
    )
    val shape = RoundedCornerShape(28.dp)
    val tokens = com.example.ui.theme.AnisThemeTokens.colors
    val haptics = LocalHapticFeedback.current
    val centreIndex = items.size / 2
    val centreGlow by animateFloatAsState(
        targetValue = if (selectedIndex == centreIndex) 1f else 0.45f,
        animationSpec = tween(if (instant) 0 else 320),
        label = "navCentreGlow"
    )
    val activeTint = if (tokens.isDark) tokens.gold else MaterialTheme.colorScheme.primary
    val inactiveTint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.72f)
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(
                Brush.verticalGradient(
                    listOf(
                        Color.Transparent,
                        tokens.backgroundGradientBottom.copy(alpha = 0.90f),
                        tokens.backgroundGradientBottom
                    )
                )
            )
            .navigationBarsPadding()
            .padding(start = 12.dp, end = 12.dp, bottom = 40.dp)
    ) {
        Spacer(
            modifier = Modifier
                .fillMaxWidth()
                .height(28.dp)
                .background(
                    Brush.verticalGradient(
                        listOf(Color.Transparent, tokens.backgroundGradientBottom.copy(alpha = 0.94f))
                    )
                )
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(64.dp)
                .clip(shape)
                .background(
                    Brush.verticalGradient(
                        listOf(
                            tokens.navBarGlassFill.copy(alpha = 0.96f),
                            tokens.backgroundGradientBottom.copy(alpha = 0.99f)
                        )
                    )
                )
                .border(
                    1.dp,
                    Brush.verticalGradient(
                        if (tokens.isDark) listOf(Color.White.copy(alpha = 0.24f), Color.White.copy(alpha = 0.06f))
                        else listOf(
                            MaterialTheme.colorScheme.outline.copy(alpha = 0.45f),
                            MaterialTheme.colorScheme.outline.copy(alpha = 0.10f)
                        )
                    ),
                    shape
                )
                .graphicsLayer { shadowElevation = 12.dp.toPx() }
                .padding(horizontal = 4.dp),
            contentAlignment = Alignment.Center
        ) {
            // Glow travels between the slot centres.
            Box(modifier = Modifier.fillMaxWidth().height(64.dp)) {
                androidx.compose.foundation.Canvas(modifier = Modifier.fillMaxWidth().height(64.dp)) {
                    if (items.isEmpty()) return@Canvas
                    val slot = size.width / items.size
                    // The Row lays out RTL, so the glow has to mirror with it.
                    val x = if (rtl) size.width - slot * (glow + 0.5f) else slot * (glow + 0.5f)
                    // purple glow behind the raised centre slot (always the middle slot)
                    val centreX = size.width / 2f
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                tokens.ambientGlowPrimary.copy(alpha = 0.65f * centreGlow),
                                Color.Transparent
                            ),
                            center = Offset(centreX, size.height / 2f),
                            radius = 34.dp.toPx()
                        ),
                        radius = 34.dp.toPx(),
                        center = Offset(centreX, size.height / 2f)
                    )
                    val radius = 22.dp.toPx()
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(tokens.ambientGlowPrimary, Color.Transparent),
                            center = Offset(x, size.height / 2f),
                            radius = radius / 0.72f
                        ),
                        radius = radius / 0.72f,
                        center = Offset(x, size.height / 2f)
                    )
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                items.forEachIndexed { index, item ->
                    val selected = index == selectedIndex
                    val interaction = remember { MutableInteractionSource() }
                    val pressed by interaction.collectIsPressedAsState()
                    val pressScale by animateFloatAsState(
                        targetValue = if (pressed) 0.90f else if (selected) 1.08f else 1f,
                        animationSpec = if (instant) tween(0) else spring(
                            dampingRatio = Spring.DampingRatioMediumBouncy,
                            stiffness = Spring.StiffnessMedium
                        ),
                        label = "navPressScale"
                    )
                    val isCentre = index == items.size / 2
                    val iconRotation by animateFloatAsState(
                        targetValue = if (selected && index == 3) 8f else 0f,
                        animationSpec = if (instant) tween(0) else spring(
                            dampingRatio = Spring.DampingRatioLowBouncy,
                            stiffness = Spring.StiffnessLow
                        ),
                        label = "navIconRotation"
                    )
                    val selectedSurfaceAlpha by animateFloatAsState(
                        targetValue = if (selected) 0.22f else 0f,
                        animationSpec = tween(if (instant) 0 else 220),
                        label = "navSelectedSurface"
                    )

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .selectable(
                                selected = selected,
                                interactionSource = interaction,
                                indication = null,
                                role = Role.Tab,
                                onClick = {
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onSelect(index)
                                }
                            )
                            .testTag(item.testTag)
                            .clip(RoundedCornerShape(18.dp))
                            .background(tokens.navBarActivePill.copy(alpha = selectedSurfaceAlpha))
                            .padding(horizontal = 2.dp, vertical = 6.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Image(
                            painter = painterResource(
                                id = when {
                                    selected -> item.selectedIconRes
                                    // Light mode: the pale night artwork is unreadable on a light bar.
                                    !tokens.isDark -> lightUnselectedIcon(item.unselectedIconRes)
                                    else -> item.unselectedIconRes
                                }
                            ),
                            // The visible label below carries the name; avoid reading it twice.
                            contentDescription = null,
                            colorFilter = null,
                            modifier = Modifier
                                .size(if (isCentre) 34.dp else 29.dp)
                                .scale(pressScale)
                                .graphicsLayer { rotationZ = iconRotation }
                                .then(
                                    if (selected && isCentre) Modifier
                                        .clip(CircleShape)
                                        .background(tokens.navBarActivePill.copy(alpha = 0.72f))
                                    else Modifier
                                )
                        )
                        Text(
                            text = item.label,
                            fontFamily = PlexFamily,
                            fontSize = 11.sp,
                            letterSpacing = 0.sp,
                            fontWeight = FontWeight.Medium,
                            color = if (selected) activeTint else inactiveTint,
                            maxLines = 1,
                            softWrap = false,
                            overflow = androidx.compose.ui.text.style.TextOverflow.Visible,
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }
    }
}
