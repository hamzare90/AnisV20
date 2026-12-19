package com.example.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.SelectableChipColors
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextFieldColors
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.ui.unit.Dp
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.AnisSpacing
import com.example.ui.theme.AnisThemeTokens
import com.example.ui.theme.MihrabLattice
import com.example.ui.theme.MihrabOctagon
import com.example.ui.theme.MihrabRadius
import com.example.ui.theme.MihrabType
import com.example.ui.theme.mihrabBg
import com.example.ui.theme.mihrabEmerald
import com.example.ui.theme.mihrabGold
import com.example.ui.theme.mihrabHairline
import com.example.ui.theme.mihrabIsDark
import com.example.ui.theme.mihrabSurface
import com.example.ui.theme.mihrabTextPrimary
import com.example.ui.theme.mihrabTextSecondary
import androidx.compose.foundation.layout.heightIn
import androidx.compose.ui.text.style.TextAlign

/**
 * Full-bleed atmospheric gradient + ambient glowing orbs that give frosted glass surfaces rich depth.
 */
@Composable
fun AnisGlassBackdrop(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(mihrabBg())
    ) {
        // مِحراب: one emerald glow behind the arch, then the eight-point gold lattice, faded low.
        val glowColor = mihrabEmerald().copy(alpha = if (mihrabIsDark()) 0.17f else 0.10f)
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val glow = glowColor
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(glow, Color.Transparent),
                    center = Offset(w * 0.5f, h * 0.04f),
                    radius = w * 0.9f
                ),
                radius = w * 0.9f,
                center = Offset(w * 0.5f, h * 0.04f)
            )
        }
        MihrabLattice(modifier = Modifier.fillMaxSize())
        content()
    }
}

/**
 * Samsung One UI inspired luxury Glassmorphism card with frosted gradient translucency and specular border.
 */
@Composable
fun AnisCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    containerColor: Color = MaterialTheme.colorScheme.surface,
    borderColor: Color = Color.Unspecified,
    contentPadding: PaddingValues = PaddingValues(AnisSpacing.cardPadding),
    enableGlass: Boolean = true,
    content: @Composable ColumnScope.() -> Unit
) {
    val shape = RoundedCornerShape(AnisSpacing.cardRadius)
    val tokens = com.example.ui.theme.AnisThemeTokens.colors
    val resolvedContainer = if (containerColor == MaterialTheme.colorScheme.surface) mihrabSurface() else containerColor
    val resolvedBorder = if (borderColor != Color.Unspecified) borderColor else mihrabHairline()
    // enableGlass and the saved glass intensity decide how much of the backdrop shows through.
    val intensity = if (enableGlass) tokens.glassIntensity.coerceIn(0.35f, 1f) else 1f
    val glassTop = tokens.glassFillTop.copy(alpha = if (enableGlass) 0.55f + 0.35f * intensity else 1f)
    val glassBottom = tokens.glassFillBottom.copy(alpha = if (enableGlass) 0.45f + 0.35f * intensity else 1f)
    val clickable = if (onClick != null) modifier.clip(shape).clickable(onClick = onClick) else modifier
    if (enableGlass) {
        Column(
            modifier = clickable
                .clip(shape)
                .background(Brush.verticalGradient(listOf(glassTop, glassBottom)))
                .border(1.dp, resolvedBorder, shape)
                .padding(contentPadding)
        ) { content() }
    } else {
        Card(
            modifier = clickable,
            shape = shape,
            colors = CardDefaults.cardColors(containerColor = resolvedContainer),
            border = BorderStroke(1.dp, resolvedBorder),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
        ) {
            Column(modifier = Modifier.padding(contentPadding), content = content)
        }
    }
}

@Composable
fun AnisTopBar(
    title: String,
    subtitle: String? = null,
    onBack: (() -> Unit)? = null,
    actions: @Composable () -> Unit = {}
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (onBack != null) {
            IconButton(
                onClick = onBack,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("top_bar_back_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = stringResource(R.string.cd_back),
                    tint = MaterialTheme.colorScheme.onBackground
                )
            }
            Spacer(modifier = Modifier.width(6.dp))
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MihrabType.h1,
                color = mihrabTextPrimary(),
                // Two lines so a long title is not cut in half by the actions on the right.
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            if (!subtitle.isNullOrBlank()) {
                Text(
                    text = subtitle,
                    style = MihrabType.bodySm,
                    color = mihrabTextSecondary(),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        actions()
    }
}

@Composable
fun AnisSectionHeader(
    title: String,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .width(3.dp)
                    .height(18.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(mihrabGold())
            )
            Spacer(modifier = Modifier.width(AnisSpacing.listGap))
            Text(
                text = title,
                style = MihrabType.section,
                color = mihrabTextPrimary()
            )
        }
        if (actionLabel != null && onAction != null) {
            Text(
                text = actionLabel,
                style = MihrabType.label,
                color = mihrabGold(),
                modifier = Modifier
                    .clip(RoundedCornerShape(MihrabRadius.pill))
                    .mihrabPressable(onClick = onAction)
                    .padding(horizontal = AnisSpacing.listGap, vertical = AnisSpacing.listGap)
            )
        }
    }
}

@Composable
fun AnisBrandLogo(modifier: Modifier = Modifier) {
    val tokens = AnisThemeTokens.colors
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .shadow(
                    elevation = 10.dp,
                    shape = CircleShape,
                    ambientColor = tokens.gold.copy(alpha = 0.40f),
                    spotColor = tokens.emeraldGlow.copy(alpha = 0.35f)
                )
                .clip(CircleShape)
                .border(1.2.dp, tokens.gold.copy(alpha = 0.75f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painterResource(id = R.drawable.img_anis_logo_1797429141420),
                contentDescription = stringResource(R.string.cd_app_logo),
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .scale(1.16f)
                    .clip(CircleShape)
            )
        }
        Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = stringResource(R.string.app_name),
                    fontFamily = AmiriFontFamily,
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.headlineMedium,
                    color = tokens.gold
                )
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = tokens.gold.copy(alpha = if (tokens.isDark) 0.16f else 0.14f),
                    border = BorderStroke(0.7.dp, tokens.gold.copy(alpha = 0.42f))
                ) {
                    Text(
                        text = "ANIS",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = tokens.gold,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
                    )
                }
            }
            Text(
                text = stringResource(R.string.app_tagline),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun AnisShortcutTile(
    title: String,
    icon: ImageVector? = null,
    accentColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    testTag: String = "",
    @DrawableRes iconRes: Int? = null
) {
    AnisCard(
        modifier = modifier.then(if (testTag.isNotEmpty()) Modifier.testTag(testTag) else Modifier),
        onClick = onClick,
        contentPadding = PaddingValues(vertical = 12.dp, horizontal = 6.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            val tokens = AnisThemeTokens.colors
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(
                        Brush.linearGradient(
                            if (tokens.isDark) {
                                listOf(
                                    Color(0xFF194238),
                                    Color(0xFF0C241F)
                                )
                            } else {
                                listOf(
                                    Color(0xFFFCF6E6),
                                    Color(0xFFF0E1C0)
                                )
                            }
                        )
                    )
                    .border(
                        width = 1.dp,
                        color = accentColor.copy(alpha = if (tokens.isDark) 0.50f else 0.40f),
                        shape = RoundedCornerShape(16.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                when {
                    iconRes != null -> Image(
                        painter = painterResource(id = iconRes),
                        contentDescription = title,
                        modifier = Modifier.size(30.dp)
                    )
                    icon != null -> Icon(
                        imageVector = icon,
                        contentDescription = title,
                        tint = accentColor,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(7.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun AnisEmptyState(
    icon: ImageVector,
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        MihrabOctagon(
            modifier = Modifier.size(72.dp),
            color = mihrabGold().copy(alpha = 0.55f)
        )
        Spacer(modifier = Modifier.height(AnisSpacing.listGap))
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = mihrabGold(),
            modifier = Modifier.size(26.dp)
        )
        Spacer(modifier = Modifier.height(AnisSpacing.listGap))
        Text(
            text = title,
            style = MihrabType.section,
            color = mihrabTextPrimary(),
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = subtitle,
            style = MihrabType.bodySm,
            color = mihrabTextSecondary(),
            textAlign = TextAlign.Center
        )
    }
}

/**
 * Unified rounded-squircle glass icon medallion matching HomeScreen and AmbientPlayerScreen.
 */
@Composable
fun AnisIconBadge(
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    @DrawableRes iconRes: Int? = null,
    accentColor: Color = AnisThemeTokens.colors.gold,
    size: Dp = 44.dp,
    contentDescription: String? = null
) {
    val tokens = AnisThemeTokens.colors
    val corner = (size.value * 0.34f).dp
    Box(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(corner))
            .background(
                Brush.linearGradient(
                    if (tokens.isDark) {
                        listOf(Color(0xFF194238), Color(0xFF0C241F))
                    } else {
                        listOf(Color(0xFFFCF6E6), Color(0xFFF0E1C0))
                    }
                )
            )
            .border(
                width = 1.dp,
                color = accentColor.copy(alpha = if (tokens.isDark) 0.50f else 0.42f),
                shape = RoundedCornerShape(corner)
            ),
        contentAlignment = Alignment.Center
    ) {
        when {
            iconRes != null -> Image(
                painter = painterResource(id = iconRes),
                contentDescription = contentDescription,
                modifier = Modifier.size((size.value * 0.62f).dp)
            )
            icon != null -> Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = accentColor,
                modifier = Modifier.size((size.value * 0.52f).dp)
            )
        }
    }
}

@Composable
fun anisFilterChipColors(): SelectableChipColors {
    val tokens = AnisThemeTokens.colors
    return FilterChipDefaults.filterChipColors(
        containerColor = tokens.glassFillTop,
        labelColor = MaterialTheme.colorScheme.onSurface,
        iconColor = tokens.gold,
        selectedContainerColor = if (tokens.isDark) {
            MaterialTheme.colorScheme.primary.copy(alpha = 0.34f)
        } else {
            tokens.gold.copy(alpha = 0.20f)
        },
        selectedLabelColor = if (tokens.isDark) tokens.gold else MaterialTheme.colorScheme.onSurface,
        selectedLeadingIconColor = tokens.gold
    )
}

@Composable
fun anisFilterChipBorder(selected: Boolean): BorderStroke {
    val tokens = AnisThemeTokens.colors
    return if (selected) {
        BorderStroke(1.dp, tokens.gold.copy(alpha = 0.65f))
    } else {
        BorderStroke(0.8.dp, tokens.glassBorderBottom)
    }
}

@Composable
fun anisOutlinedFieldColors(): TextFieldColors {
    val tokens = AnisThemeTokens.colors
    return OutlinedTextFieldDefaults.colors(
        focusedContainerColor = tokens.glassFillTop,
        unfocusedContainerColor = tokens.glassFillBottom,
        focusedBorderColor = tokens.gold,
        unfocusedBorderColor = tokens.glassBorderBottom,
        focusedLabelColor = tokens.gold,
        unfocusedLabelColor = MaterialTheme.colorScheme.onSurfaceVariant,
        cursorColor = tokens.gold
    )
}

