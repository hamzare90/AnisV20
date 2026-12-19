package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp

enum class ThemeMode(val key: String, val label: String, val englishLabel: String) {
    AUTO("auto", "تلقائي حسب النظام", "Follow the system"),
    DARK("dark", "الوضع الداكن", "Dark"),
    LIGHT("light", "الوضع الفاتح", "Light")
}

enum class AccentTheme(val key: String, val label: String, val englishLabel: String) {
    EMERALD_GOLD("emerald_gold", "الزمرد والذهب", "Emerald and gold"),
    SAPPHIRE_GOLD("sapphire_gold", "الياقوت والذهب", "Sapphire and gold"),
    TEAL_BRONZE("teal_bronze", "الفيروز والبرونز", "Teal and bronze"),
    /** Anis 3.0: night navy, deep purple, gold. The default palette. */
    NIGHT_PURPLE("night_purple", "الليل البنفسجي", "Night navy and purple")
}

data class AnisExtendedColors(
    val gold: Color,
    val emeraldGlow: Color,
    val cardElevated: Color,
    val isDark: Boolean,
    val backgroundGradientTop: Color,
    val backgroundGradientBottom: Color,
    val glassFillTop: Color,
    val glassFillBottom: Color,
    val glassBorderTop: Color,
    val glassBorderBottom: Color,
    val navBarGlassFill: Color,
    val navBarActivePill: Color,
    val ambientGlowPrimary: Color,
    val ambientGlowGold: Color,
    val glassIntensity: Float
)

val LocalAnisBottomOverlayPadding = compositionLocalOf { 0.dp }

val LocalAnisColors = staticCompositionLocalOf {
    AnisExtendedColors(
        gold = AnisDarkGold,
        emeraldGlow = AnisDarkPrimaryLight,
        cardElevated = AnisDarkSurfaceElevated,
        isDark = true,
        backgroundGradientTop = AnisDarkBackground,
        backgroundGradientBottom = AnisDarkBackgroundSecondary,
        glassFillTop = Color(0xCC17333B),
        glassFillBottom = Color(0xB30D1F25),
        glassBorderTop = Color(0x5CEAC87A),
        glassBorderBottom = Color(0x2E45DFC0),
        navBarGlassFill = Color(0xD910262D),
        navBarActivePill = Color(0x3D45DFC0),
        ambientGlowPrimary = Color(0x47118A74),
        ambientGlowGold = Color(0x2CEAC87A),
        glassIntensity = 0.75f
    )
}

val AnisShapes = Shapes(
    extraSmall = RoundedCornerShape(MihrabRadius.thumb),
    small = RoundedCornerShape(MihrabRadius.inner),
    medium = RoundedCornerShape(MihrabRadius.card),
    large = RoundedCornerShape(MihrabRadius.sheet),
    extraLarge = RoundedCornerShape(MihrabRadius.sheet)
)

private fun accentPrimary(accent: AccentTheme, dark: Boolean): Color = when (accent) {
    // مِحراب: one emerald primary; the accent setting only shifts its hue.
    AccentTheme.EMERALD_GOLD -> if (dark) MihrabColor.emerald else MihrabColor.emeraldLight
    AccentTheme.SAPPHIRE_GOLD -> if (dark) Color(0xFF3E93C8) else Color(0xFF1B5F87)
    AccentTheme.TEAL_BRONZE -> if (dark) Color(0xFF2FA89C) else Color(0xFF0E635D)
    AccentTheme.NIGHT_PURPLE -> if (dark) Anis3PurpleLight else Anis3PurpleDeep
}

private fun buildDarkColorScheme(accent: AccentTheme): ColorScheme {
    val primary = accentPrimary(accent, dark = true)
    return darkColorScheme(
        primary = primary,
        onPrimary = MihrabColor.bgDark,
        primaryContainer = MihrabColor.emeraldDeep,
        onPrimaryContainer = MihrabColor.textPrimaryDark,
        secondary = MihrabColor.gold,
        onSecondary = MihrabColor.bgDark,
        secondaryContainer = Color(0xFF123A31),
        onSecondaryContainer = MihrabColor.textPrimaryDark,
        tertiary = MihrabColor.emeraldTop,
        onTertiary = MihrabColor.bgDark,
        tertiaryContainer = Color(0xFF14453A),
        onTertiaryContainer = MihrabColor.textPrimaryDark,
        background = MihrabColor.bgDark,
        onBackground = MihrabColor.textPrimaryDark,
        surface = Color(0xFF0C1F1A),
        onSurface = MihrabColor.textPrimaryDark,
        surfaceVariant = Color(0xFF102A23),
        onSurfaceVariant = MihrabColor.textSecondaryDark,
        surfaceTint = primary,
        outline = Color(0xFF2A4A40),
        outlineVariant = MihrabColor.hairlineDark,
        error = Color(0xFFE4806F),
        onError = MihrabColor.bgDark,
        scrim = Color(0xFF000000),
        inverseSurface = MihrabColor.textPrimaryDark,
        inverseOnSurface = MihrabColor.bgDark,
        inversePrimary = MihrabColor.emeraldLight
    )
}

private fun buildLightColorScheme(accent: AccentTheme): ColorScheme {
    val primary = accentPrimary(accent, dark = false)
    return lightColorScheme(
        primary = primary,
        onPrimary = Color.White,
        primaryContainer = Color(0xFFD4EFE7),
        onPrimaryContainer = MihrabColor.textPrimaryLight,
        secondary = MihrabColor.goldLight,
        onSecondary = Color.White,
        secondaryContainer = Color(0xFFE7F1EC),
        onSecondaryContainer = MihrabColor.textPrimaryLight,
        tertiary = MihrabColor.emeraldTopLight,
        onTertiary = Color.White,
        tertiaryContainer = Color(0xFFDCF2EA),
        onTertiaryContainer = Color(0xFF0B2A22),
        background = MihrabColor.bgLight,
        onBackground = MihrabColor.textPrimaryLight,
        surface = Color(0xFFFFFDF8),
        onSurface = MihrabColor.textPrimaryLight,
        surfaceVariant = Color(0xFFF1E9DA),
        onSurfaceVariant = MihrabColor.textSecondaryLight,
        surfaceTint = primary,
        outline = Color(0xFFC9B994),
        outlineVariant = MihrabColor.hairlineLight,
        error = Color(0xFFA8392A),
        onError = Color.White,
        scrim = Color(0xFF000000),
        inverseSurface = MihrabColor.textPrimaryLight,
        inverseOnSurface = MihrabColor.bgLight,
        inversePrimary = MihrabColor.emeraldTop
    )
}

// ---- Anis 3.0 identity: night navy, deep purple, gold -------------------------------

val Anis3Navy: Color = Color(0xFF0A1024)
val Anis3NavyDeep: Color = Color(0xFF070B1A)
val Anis3NavyCard: Color = Color(0xFF141B3A)
val Anis3Purple: Color = Color(0xFF6C4CE0)
val Anis3PurpleLight: Color = Color(0xFF9B7BFF)
val Anis3PurpleDeep: Color = Color(0xFF4A2FA8)
val Anis3Gold: Color = Color(0xFFE7C87D)
val Anis3GoldSoft: Color = Color(0xFFD9BE86)
val Anis3Ivory: Color = Color(0xFFF6F2FF)
val Anis3Muted: Color = Color(0xFFA9A5C8)

private fun buildAnis3DarkScheme(): ColorScheme = darkColorScheme(
    primary = Anis3PurpleLight,
    onPrimary = Color(0xFF12082B),
    primaryContainer = Anis3PurpleDeep,
    onPrimaryContainer = Anis3Ivory,
    secondary = Anis3Gold,
    onSecondary = Color(0xFF1A1206),
    secondaryContainer = Color(0xFF2A2450),
    onSecondaryContainer = Anis3Ivory,
    tertiary = Anis3GoldSoft,
    onTertiary = Color(0xFF1A1206),
    tertiaryContainer = Color(0xFF241E45),
    onTertiaryContainer = Anis3Ivory,
    background = Anis3NavyDeep,
    onBackground = Anis3Ivory,
    surface = Anis3Navy,
    onSurface = Anis3Ivory,
    surfaceVariant = Anis3NavyCard,
    onSurfaceVariant = Anis3Muted,
    surfaceTint = Anis3PurpleLight,
    outline = Color(0xFF3B3A63),
    outlineVariant = Color(0x33E7C87D),
    error = Color(0xFFFF8A80),
    onError = Color(0xFF2A0A08),
    scrim = Color(0xFF000000),
    inverseSurface = Anis3Ivory,
    inverseOnSurface = Anis3NavyDeep,
    inversePrimary = Anis3PurpleDeep
)

private fun buildAnis3LightScheme(): ColorScheme = lightColorScheme(
    primary = Anis3PurpleDeep,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFEDE7FF),
    onPrimaryContainer = Color(0xFF241357),
    secondary = Color(0xFF8A6A1F),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFFBF0D4),
    onSecondaryContainer = Color(0xFF3A2A08),
    tertiary = Color(0xFF6C4CE0),
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFEDE7FF),
    onTertiaryContainer = Color(0xFF241357),
    background = Color(0xFFF7F4FF),
    onBackground = Color(0xFF191430),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF191430),
    surfaceVariant = Color(0xFFF1EDFF),
    onSurfaceVariant = Color(0xFF5B5678),
    surfaceTint = Anis3PurpleDeep,
    outline = Color(0xFFC9C2E4),
    outlineVariant = Color(0xFFE3DDF6),
    error = Color(0xFFA8392A),
    onError = Color.White,
    scrim = Color(0xFF000000),
    inverseSurface = Color(0xFF191430),
    inverseOnSurface = Color(0xFFF7F4FF),
    inversePrimary = Anis3PurpleLight
)

private fun Anis3ExtendedColors(dark: Boolean, glass: Float): AnisExtendedColors = if (dark) {
    AnisExtendedColors(
        gold = Anis3Gold,
        emeraldGlow = Anis3PurpleLight,
        cardElevated = Anis3NavyCard,
        isDark = true,
        backgroundGradientTop = Anis3NavyDeep,
        backgroundGradientBottom = Color(0xFF120A2A),
        glassFillTop = Color(0xE6141B3A),
        glassFillBottom = Color(0xD10E1330),
        glassBorderTop = Color(0x66E7C87D),
        glassBorderBottom = Color(0x339B7BFF),
        navBarGlassFill = Color(0xF00C1230),
        navBarActivePill = Color(0x4D9B7BFF),
        ambientGlowPrimary = Color(0x556C4CE0),
        ambientGlowGold = Color(0x33E7C87D),
        glassIntensity = glass
    )
} else {
    AnisExtendedColors(
        gold = Color(0xFF8A6A1F),
        emeraldGlow = Anis3PurpleDeep,
        cardElevated = Color(0xFFFFFFFF),
        isDark = false,
        backgroundGradientTop = Color(0xFFF7F4FF),
        backgroundGradientBottom = Color(0xFFEFE9FF),
        glassFillTop = Color(0xFFFFFFFF),
        glassFillBottom = Color(0xFFF7F3FF),
        glassBorderTop = Color(0x66C9C2E4),
        glassBorderBottom = Color(0x336C4CE0),
        navBarGlassFill = Color(0xFFFDFBFF),
        navBarActivePill = Color(0x336C4CE0),
        ambientGlowPrimary = Color(0x1F6C4CE0),
        ambientGlowGold = Color(0x1F8A6A1F),
        glassIntensity = glass
    )
}

@Composable
fun AnisTheme(
    themeMode: ThemeMode = ThemeMode.AUTO,
    accentTheme: AccentTheme = AccentTheme.EMERALD_GOLD,
    arabicFontChoice: ArabicFontChoice = ArabicFontChoice.CAIRO,
    fontScale: Float = 1f,
    glassIntensity: Float = 0.75f,
    content: @Composable () -> Unit
) {
    val systemDark = isSystemInDarkTheme()
    val useDark = when (themeMode) {
        ThemeMode.AUTO -> systemDark
        ThemeMode.DARK -> true
        ThemeMode.LIGHT -> false
    }

    val clampedGlass = glassIntensity.coerceIn(0.35f, 1.0f)

    val colorScheme = when {
        accentTheme == AccentTheme.NIGHT_PURPLE && useDark -> buildAnis3DarkScheme()
        accentTheme == AccentTheme.NIGHT_PURPLE -> buildAnis3LightScheme()
        useDark -> buildDarkColorScheme(accentTheme)
        else -> buildLightColorScheme(accentTheme)
    }
    val accentGlow = when (accentTheme) {
        AccentTheme.EMERALD_GOLD -> if (useDark) AnisDarkPrimaryLight else AnisLightPrimary
        AccentTheme.SAPPHIRE_GOLD -> if (useDark) SapphireLightDark else SapphirePrimaryLight
        AccentTheme.TEAL_BRONZE -> if (useDark) TealBronzeLightDark else TealBronzePrimaryLight
        AccentTheme.NIGHT_PURPLE -> if (useDark) Anis3PurpleLight else Anis3PurpleDeep
    }
    val dark = useDark
    val anis3 = accentTheme == AccentTheme.NIGHT_PURPLE
    val extended = if (anis3) Anis3ExtendedColors(dark, clampedGlass) else AnisExtendedColors(
        gold = if (dark) MihrabColor.gold else MihrabColor.goldLight,
        emeraldGlow = colorScheme.primary,
        cardElevated = if (dark) Color(0xFF0C1F1A) else Color(0xFFFFFDF8),
        isDark = dark,
        backgroundGradientTop = if (dark) MihrabColor.bgDark else MihrabColor.bgLight,
        backgroundGradientBottom = if (dark) Color(0xFF081814) else Color(0xFFF3EADB),
        glassFillTop = if (dark) Color(0xFF0C1F1A) else Color(0xFFFFFDF8),
        glassFillBottom = if (dark) Color(0xFF0A1A16) else Color(0xFFFDF8EE),
        glassBorderTop = if (dark) MihrabColor.hairlineDark else MihrabColor.hairlineLight,
        glassBorderBottom = if (dark) MihrabColor.goldHairlineDark else MihrabColor.goldHairlineLight,
        navBarGlassFill = if (dark) Color(0xFF081814) else Color(0xFFFCF7EC),
        navBarActivePill = if (dark) MihrabColor.goldFillActiveDark else MihrabColor.goldFillActiveLight,
        ambientGlowPrimary = colorScheme.primary.copy(alpha = if (dark) 0.16f else 0.10f),
        ambientGlowGold = (if (dark) MihrabColor.gold else MihrabColor.goldLight).copy(alpha = 0.10f),
        glassIntensity = clampedGlass
    )
    val typography = mihrabTypography(arabicFontChoice, fontScale)

    // Direction follows the active locale, so Arabic stays RTL and English lays out LTR.
    val isRtlLocale = androidx.compose.ui.platform.LocalConfiguration.current.layoutDirection ==
        android.view.View.LAYOUT_DIRECTION_RTL
    val layoutDirection = if (isRtlLocale) LayoutDirection.Rtl else LayoutDirection.Ltr
    CompositionLocalProvider(
        LocalLayoutDirection provides layoutDirection,
        LocalAnisColors provides extended
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = typography,
            shapes = AnisShapes,
            content = content
        )
    }
}

object AnisSpacing {
    val screenHorizontal: Dp = MihrabSpace.screen
    val cardPadding: Dp = MihrabSpace.cardPadding
    val listGap: Dp = MihrabSpace.cardGap
    val cardRadius: Dp = MihrabRadius.card
    val innerRadius: Dp = MihrabRadius.inner
}

object AnisThemeTokens {
    val colors: AnisExtendedColors
        @Composable
        @ReadOnlyComposable
        get() = LocalAnisColors.current
}
