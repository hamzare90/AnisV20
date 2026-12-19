package com.example.ui.theme

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R

/**
 * مِحراب design tokens. Values are fixed by the approved brief: gold marks state only,
 * emerald marks the single primary action, the arch is the only decorative shape.
 */
object MihrabColor {
    val bgDark = Color(0xFF05110E)
    val bgLight = Color(0xFFF8F2E7)
    val radialDark = Color(0xFF143E34)
    val latticeDark = Color(0x13C8A85A)
    val latticeLight = Color(0x0D7E6019)

    val surfaceDarkTop = Color(0x0F2B2B2B)
    val surfaceLightTop = Color(0xFFFFFEFA)
    val surfaceLightBottom = Color(0xFFFDF8EE)

    val hairlineDark = Color(0x16F4EFE4)
    val hairlineLight = Color(0xFFE6DBC6)
    val goldHairlineDark = Color(0x4DC8A85A)
    val goldHairlineLight = Color(0x577E6019)

    val textPrimaryDark = Color(0xFFF4EFE4)
    val textPrimaryLight = Color(0xFF0B1E19)
    val textSecondaryDark = Color(0xFFB3C5BC)
    val textSecondaryLight = Color(0xFF43554C)
    val textTertiaryDark = Color(0xFF829890)
    val textTertiaryLight = Color(0xFF5E6E65)

    val gold = Color(0xFFC8A85A)
    val goldLight = Color(0xFF7E6019)
    val emerald = Color(0xFF2FA37F)
    val emeraldLight = Color(0xFF0F6B55)
    val emeraldTop = Color(0xFF4FC59C)
    val emeraldTopLight = Color(0xFF2E9C7C)
    val emeraldDeep = Color(0xFF14453A)

    val goldFillActiveDark = Color(0x29C8A85A)
    val goldFillActiveLight = Color(0x1F7E6019)
    val goldFillNextDark = Color(0x16C8A85A)
    val goldFillNextLight = Color(0x127E6019)

    val progressTrackDark = Color(0x1FF4EFE4)
    val progressTrackLight = Color(0x1A0C1F1A)
}

object MihrabSpace {
    val xs = 4.dp
    val s = 8.dp
    val m = 12.dp
    val l = 16.dp
    val xl = 20.dp
    val xxl = 24.dp
    val xxxl = 32.dp
    val screen = 20.dp
    val cardPadding = 14.dp
    val cardGap = 12.dp
    val sectionGap = 16.dp
}

object MihrabRadius {
    val card = 22.dp
    val inner = 14.dp
    val thumb = 12.dp
    val cover = 18.dp
    val pill = 999.dp
    val sheet = 28.dp
}

object MihrabMotion {
    const val standardMs = 220
    const val archMs = 380
    const val pressMs = 120
    const val progressMs = 400
}

val MihrabArch = RoundedCornerShape(
    topStart = androidx.compose.foundation.shape.CornerSize(50),
    topEnd = androidx.compose.foundation.shape.CornerSize(50),
    bottomStart = androidx.compose.foundation.shape.CornerSize(26.dp),
    bottomEnd = androidx.compose.foundation.shape.CornerSize(26.dp)
)

val KufiFamily = FontFamily(Font(R.font.noto_kufi_arabic, FontWeight.Medium))
val PlexFamily = FontFamily(
    Font(R.font.ibm_plex_sans_arabic, FontWeight.Normal),
    Font(R.font.ibm_plex_sans_arabic, FontWeight.Medium),
    Font(R.font.ibm_plex_sans_arabic, FontWeight.SemiBold)
)
val AmiriFamily = FontFamily(Font(R.font.amiri, FontWeight.Normal))

/** Type scale in sp/lineHeight, exactly as specified. */
object MihrabType {
    val display = TextStyle(fontFamily = KufiFamily, fontWeight = FontWeight.Medium, fontSize = 32.sp, lineHeight = 48.sp)
    val h1 = TextStyle(fontFamily = KufiFamily, fontWeight = FontWeight.Medium, fontSize = 26.sp, lineHeight = 40.sp)
    val h2 = TextStyle(fontFamily = KufiFamily, fontWeight = FontWeight.Medium, fontSize = 22.sp, lineHeight = 34.sp)
    val section = TextStyle(fontFamily = KufiFamily, fontWeight = FontWeight.Medium, fontSize = 18.sp, lineHeight = 29.sp)
    val title = TextStyle(fontFamily = PlexFamily, fontWeight = FontWeight.SemiBold, fontSize = 15.sp, lineHeight = 23.sp)
    val body = TextStyle(fontFamily = PlexFamily, fontWeight = FontWeight.Normal, fontSize = 15.sp, lineHeight = 25.sp)
    val bodySm = TextStyle(fontFamily = PlexFamily, fontWeight = FontWeight.Normal, fontSize = 13.5.sp, lineHeight = 22.sp)
    val label = TextStyle(fontFamily = PlexFamily, fontWeight = FontWeight.Medium, fontSize = 12.sp, lineHeight = 19.sp)
    val caption = TextStyle(fontFamily = PlexFamily, fontWeight = FontWeight.Medium, fontSize = 11.sp, lineHeight = 17.sp)
    val micro = TextStyle(fontFamily = PlexFamily, fontWeight = FontWeight.Medium, fontSize = 10.5.sp, lineHeight = 16.sp)
    val barLabel = TextStyle(fontFamily = PlexFamily, fontWeight = FontWeight.Medium, fontSize = 10.5.sp, lineHeight = 14.sp)
    val bigTime = TextStyle(fontFamily = PlexFamily, fontWeight = FontWeight.SemiBold, fontSize = 40.sp, lineHeight = 52.sp)
    val countdown = TextStyle(fontFamily = PlexFamily, fontWeight = FontWeight.SemiBold, fontSize = 38.sp, lineHeight = 51.sp)
    val quranCover = TextStyle(fontFamily = AmiriFamily, fontWeight = FontWeight.Normal, fontSize = 34.sp, lineHeight = 64.sp)
}

fun mihrabTypography(
    fontChoice: ArabicFontChoice = ArabicFontChoice.CAIRO,
    scale: Float = 1f
): Typography {
    val family = fontChoice.toFontFamily()
    val factor = scale.coerceIn(0.8f, 1.6f)
    fun androidx.compose.ui.text.TextStyle.scaled() = copy(
        fontFamily = family,
        fontSize = fontSize * factor,
        lineHeight = if (lineHeight != androidx.compose.ui.unit.TextUnit.Unspecified) lineHeight * factor else lineHeight
    )
    return Typography(
        displayLarge = MihrabType.display.scaled(),
        headlineLarge = MihrabType.h1.scaled(),
        headlineMedium = MihrabType.h2.scaled(),
        titleLarge = MihrabType.section.scaled(),
        titleMedium = MihrabType.title.scaled(),
        bodyLarge = MihrabType.body.scaled(),
        bodyMedium = MihrabType.bodySm.scaled(),
        labelLarge = MihrabType.label.scaled(),
        labelMedium = MihrabType.caption.scaled(),
        labelSmall = MihrabType.micro.scaled(),
        bodySmall = MihrabType.label.scaled()
    )
}

@Composable
@ReadOnlyComposable
fun mihrabIsDark(): Boolean = AnisThemeTokens.colors.isDark

@Composable
@ReadOnlyComposable
fun mihrabBg(): Color = if (mihrabIsDark()) MihrabColor.bgDark else MihrabColor.bgLight

@Composable
@ReadOnlyComposable
fun mihrabSurface(): Color = AnisThemeTokens.colors.cardElevated

/** Panel fill for the v9 screens: deep emerald at night, a raised surface in light mode. */
@Composable
@ReadOnlyComposable
fun mihrabPanel(alpha: Float = 0.92f): Color =
    if (mihrabIsDark()) Color(0xFF0C1F1A).copy(alpha = alpha)
    else AnisThemeTokens.colors.cardElevated.copy(alpha = alpha)

@Composable
@ReadOnlyComposable
fun mihrabHairline(): Color = if (mihrabIsDark()) MihrabColor.hairlineDark else MihrabColor.hairlineLight

@Composable
@ReadOnlyComposable
fun mihrabGold(): Color = if (mihrabIsDark()) MihrabColor.gold else MihrabColor.goldLight

@Composable
@ReadOnlyComposable
fun mihrabGoldHairline(): Color = if (mihrabIsDark()) MihrabColor.goldHairlineDark else MihrabColor.goldHairlineLight

@Composable
@ReadOnlyComposable
fun mihrabEmerald(): Color = if (mihrabIsDark()) MihrabColor.emerald else MihrabColor.emeraldLight

@Composable
@ReadOnlyComposable
fun mihrabTextPrimary(): Color = if (mihrabIsDark()) MihrabColor.textPrimaryDark else MihrabColor.textPrimaryLight

@Composable
@ReadOnlyComposable
fun mihrabTextSecondary(): Color = if (mihrabIsDark()) MihrabColor.textSecondaryDark else MihrabColor.textSecondaryLight

@Composable
@ReadOnlyComposable
fun mihrabTextTertiary(): Color = if (mihrabIsDark()) MihrabColor.textTertiaryDark else MihrabColor.textTertiaryLight

@Composable
@ReadOnlyComposable
fun mihrabGoldFillActive(): Color = if (mihrabIsDark()) MihrabColor.goldFillActiveDark else MihrabColor.goldFillActiveLight

@Composable
@ReadOnlyComposable
fun mihrabGoldFillNext(): Color = if (mihrabIsDark()) MihrabColor.goldFillNextDark else MihrabColor.goldFillNextLight

@Composable
@ReadOnlyComposable
fun mihrabProgressTrack(): Color = if (mihrabIsDark()) MihrabColor.progressTrackDark else MihrabColor.progressTrackLight

/** Eight-point gold lattice on an 84dp tile, faded out below 42% of the height. */
@Composable
fun MihrabLattice(modifier: Modifier = Modifier) {
    val color = if (mihrabIsDark()) MihrabColor.latticeDark else MihrabColor.latticeLight
    Canvas(modifier = modifier) {
        val tile = 84.dp.toPx()
        val fadeBelow = size.height * 0.42f
        var y = 0f
        while (y < size.height) {
            var x = 0f
            while (x < size.width) {
                val fade = if (y <= fadeBelow) 1f else ((size.height - y) / (size.height - fadeBelow)).coerceIn(0f, 1f)
                if (fade > 0.02f) {
                    val side = tile * 0.34f
                    val centre = Offset(x + tile / 2f, y + tile / 2f)
                    val topLeft = Offset(centre.x - side / 2f, centre.y - side / 2f)
                    val stroke = Stroke(width = 1.dp.toPx())
                    drawRect(color.copy(alpha = color.alpha * fade), topLeft, Size(side, side), style = stroke)
                    rotate(45f, centre) {
                        drawRect(color.copy(alpha = color.alpha * fade), topLeft, Size(side, side), style = stroke)
                    }
                }
                x += tile
            }
            y += tile
        }
    }
}

/** Rub el Hizb: two squares, the second rotated 45 degrees, as a hairline watermark. */
@Composable
fun MihrabOctagon(modifier: Modifier = Modifier, color: Color = MihrabColor.gold, strokeDp: Float = 1f) {
    Canvas(modifier = modifier) {
        val side = size.minDimension * 0.86f
        val half = side / 2f
        val centre = Offset(size.width / 2f, size.height / 2f)
        val topLeft = Offset(centre.x - half, centre.y - half)
        val stroke = Stroke(width = strokeDp.dp.toPx())
        drawRect(color = color, topLeft = topLeft, size = Size(side, side), style = stroke)
        rotate(45f, centre) {
            drawRect(color = color, topLeft = topLeft, size = Size(side, side), style = stroke)
        }
    }
}
