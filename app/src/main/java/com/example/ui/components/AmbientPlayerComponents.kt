package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import com.example.ui.theme.MihrabSpace
import com.example.ui.theme.MihrabRadius
import com.example.ui.theme.MihrabType
import com.example.ui.theme.mihrabGold
import com.example.ui.theme.mihrabHairline
import com.example.ui.theme.mihrabEmerald
import com.example.ui.theme.mihrabProgressTrack
import com.example.ui.theme.mihrabTextPrimary
import com.example.ui.theme.mihrabTextSecondary
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Air
import androidx.compose.material.icons.rounded.BookmarkAdd
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CloudDownload
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Fullscreen
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.StopCircle
import androidx.compose.material.icons.rounded.Water
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material.icons.rounded.Waves
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.displayName
import com.example.ui.isArabicUi
import com.example.ui.displaySubtitle
import com.example.ui.displayTitle
import com.example.audio.AMBIENT_VOLUME_MAX
import com.example.audio.AmbientChannelState
import com.example.audio.AmbientDownloadState
import com.example.audio.AmbientMixerState
import com.example.audio.AmbientPreset
import com.example.audio.AmbientPresetsCatalog
import com.example.audio.AmbientSoundId
import com.example.audio.AudioPlayerState
import com.example.data.local.QuranMetadata
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.AnisSpacing
import com.example.ui.theme.AnisThemeTokens
import com.example.ui.theme.ScheherazadeFontFamily
import kotlin.math.PI
import kotlin.math.sin

@Composable
fun AmbientMotionOverlay(
    enabled: Boolean,
    isActiveAudio: Boolean,
    modifier: Modifier = Modifier
) {
    if (!enabled) return
    val tokens = AnisThemeTokens.colors
    val transition = rememberInfiniteTransition(label = "ambient_motion")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = if (isActiveAudio) 9000 else 15000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "phase"
    )
    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        val xShift = sin(phase.toDouble()).toFloat() * w * 0.08f
        val yShift = kotlin.math.cos(phase.toDouble()).toFloat() * h * 0.05f
        val intensity = if (isActiveAudio) 0.16f else 0.08f
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(tokens.emeraldGlow.copy(alpha = intensity), Color.Transparent),
                center = Offset(w * 0.78f + xShift, h * 0.22f + yShift),
                radius = w * 0.62f
            ),
            radius = w * 0.62f,
            center = Offset(w * 0.78f + xShift, h * 0.22f + yShift)
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(tokens.gold.copy(alpha = intensity * 0.85f), Color.Transparent),
                center = Offset(w * 0.22f - xShift, h * 0.68f - yShift),
                radius = w * 0.52f
            ),
            radius = w * 0.52f,
            center = Offset(w * 0.22f - xShift, h * 0.68f - yShift)
        )
    }
}

@Composable
fun AudioHarmonicVisualizer(
    isPlaying: Boolean,
    ambientCount: Int,
    modifier: Modifier = Modifier
) {
    val tokens = AnisThemeTokens.colors
    val active = isPlaying || ambientCount > 0
    val transition = rememberInfiniteTransition(label = "visualizer")
    val wavePhase by transition.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "wavePhase"
    )
    val energy by animateFloatAsState(
        targetValue = when {
            isPlaying && ambientCount > 0 -> 1.0f
            isPlaying -> 0.82f
            ambientCount > 0 -> 0.50f
            else -> 0.15f
        },
        animationSpec = spring(),
        label = "energy"
    )

    Canvas(modifier = modifier.height(34.dp)) {
        val barCount = 24
        val totalWidth = size.width
        val slotWidth = totalWidth / barCount
        val barWidth = (slotWidth * 0.54f).coerceAtLeast(3.dp.toPx())
        val midY = size.height / 2f

        for (i in 0 until barCount) {
            val centerFactor = 1f - (kotlin.math.abs(i - barCount / 2f) / (barCount / 2f)) * 0.55f
            val osc = if (active) {
                0.35f + 0.65f * ((sin(wavePhase + i * 0.55f) + 1f) * 0.5f)
            } else {
                0.22f
            }
            val barH = (size.height * osc * energy * centerFactor).coerceIn(4.dp.toPx(), size.height)
            val x = i * slotWidth + (slotWidth - barWidth) / 2f
            val y = midY - barH / 2f
            val barColor = if (i % 3 == 0) tokens.gold else tokens.emeraldGlow
            drawRoundRect(
                color = barColor.copy(alpha = if (active) 0.88f else 0.35f),
                topLeft = Offset(x, y),
                size = Size(barWidth, barH),
                cornerRadius = CornerRadius(barWidth / 2f, barWidth / 2f)
            )
        }
    }
}

internal fun AniseDigits(text: String): String = text.map { c ->
    if (c in '0'..'9') "٠١٢٣٤٥٦٧٨٩"[c - '0'] else c
}.joinToString("")

/** Numerals follow the app language, the same rule the rest of the app follows. */
@Composable
internal fun AniseDigitsLocalized(text: String): String = if (isArabicUi()) AniseDigits(text) else text

@Composable
fun QuranHeroDisplayCard(
    audioState: AudioPlayerState,
    ambientCount: Int,
    onPreviousAyah: () -> Unit,
    onNextAyah: () -> Unit,
    onOpenFullscreenScene: () -> Unit
) {
    val tokens = AnisThemeTokens.colors
    val track = audioState.currentTrack
    val radio = track?.isRadio == true
    val surah = QuranMetadata.getSurah((track?.surahNumber ?: 1).coerceIn(1, 114))
    val ayah = audioState.activeAyahNumber
    val timed = audioState.activeAyahTimings.isNotEmpty()
    val verse = audioState.activeSurahAyahs.firstOrNull { it.numberInSurah == ayah }?.uthmaniText
    val gold = AnisThemeTokens.colors.gold
    val emerald = MaterialTheme.colorScheme.primary
    val shape = RoundedCornerShape(AnisSpacing.cardRadius)
    Column(verticalArrangement = Arrangement.spacedBy(AnisSpacing.listGap)) {
        Surface(
            modifier = Modifier.fillMaxWidth().height(214.dp).testTag("listen_hero_card"),
            shape = shape, color = Color(0xFF0E1330),
            border = BorderStroke(1.dp, gold.copy(alpha = .32f))
        ) {
            Box(Modifier.fillMaxSize().background(Brush.linearGradient(listOf(
                Color(0xFF2A1F5E), Color(0xFF161B3E), Color(0xFF0A0F26)
            )))) {
                Canvas(Modifier.fillMaxSize()) {
                    val w = size.width
                    val h = size.height
                    fun arch(inset: Float) = Path().apply {
                        moveTo(w * (.27f + inset), h * .80f)
                        cubicTo(w * (.27f + inset), h * .45f, w * .32f, h * .24f, w * .50f, h * (.10f + inset))
                        cubicTo(w * .68f, h * .24f, w * (.73f - inset), h * .45f, w * (.73f - inset), h * .80f)
                        close()
                    }
                    drawPath(arch(0f), gold.copy(alpha = .18f), style = androidx.compose.ui.graphics.drawscope.Stroke(1.5f))
                    drawPath(arch(.04f), gold.copy(alpha = .10f), style = androidx.compose.ui.graphics.drawscope.Stroke(1f))
                    drawCircle(gold.copy(alpha = .08f), h * .17f, Offset(w / 2f, h * .47f),
                        style = androidx.compose.ui.graphics.drawscope.Stroke(1f))
                }
                Text(if (radio) stringResource(R.string.app_name) else surah.arabicName,
                    modifier = Modifier.align(Alignment.Center), color = gold.copy(alpha = .55f),
                    fontFamily = AmiriFontFamily, fontWeight = FontWeight.Bold, fontSize = 49.sp,
                    textAlign = TextAlign.Center, maxLines = 1)
                Surface(shape = CircleShape, color = Color(0xB6061D17),
                    modifier = Modifier.align(Alignment.TopStart).padding(13.dp),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = .15f))) {
                    Text(when {
                        ambientCount > 0 && audioState.isPlaying -> stringResource(R.string.listen_now_with_ambient)
                        ambientCount > 0 -> stringResource(R.string.listen_ambient_now)
                        radio -> stringResource(R.string.listen_live)
                        else -> stringResource(R.string.listen_quran)
                    }, color = Color(0xFFF0E6D0), style = MaterialTheme.typography.labelMedium,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp))
                }
                AudioHarmonicVisualizer(isPlaying = audioState.isPlaying, ambientCount = ambientCount,
                    modifier = Modifier.align(Alignment.BottomEnd).padding(13.dp).width(70.dp))
                IconButton(onClick = onOpenFullscreenScene,
                    modifier = Modifier.align(Alignment.BottomStart).padding(4.dp).testTag("hero_fullscreen_scene_btn")) {
                    Icon(Icons.Rounded.Fullscreen, contentDescription = stringResource(R.string.cd_fullscreen_ambient), tint = gold)
                }
            }
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(track?.title ?: stringResource(R.string.default_surah_fatiha), style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                Text(track?.subtitle ?: stringResource(R.string.listen_pick_reciter), style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            if (!radio && ayah != null && timed) Surface(shape = CircleShape,
                color = tokens.gold.copy(alpha = .10f), border = BorderStroke(1.dp, tokens.gold.copy(alpha = .30f))) {
                Text(AniseDigitsLocalized(stringResource(R.string.listen_ayah_of, ayah, surah.ayahCount)), modifier = Modifier.padding(8.dp),
                    style = MaterialTheme.typography.labelMedium, color = tokens.gold)
            }
        }
        if (!radio) Surface(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(21.dp),
            color = tokens.gold.copy(alpha = .075f), border = BorderStroke(1.dp, tokens.gold.copy(alpha = .27f))) {
            Column(Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 9.dp),
                horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    if (timed && verse != null) verse else when {
                        track == null -> stringResource(R.string.listen_pick_reciter_for_ayah)
                        !timed -> stringResource(R.string.listen_sync_unavailable)
                        else -> stringResource(R.string.listen_loading_ayah)
                    }, color = MaterialTheme.colorScheme.onSurface,
                    fontFamily = if (verse != null && timed) ScheherazadeFontFamily else null,
                    fontSize = if (verse != null && timed) 25.sp else 14.sp,
                    lineHeight = 36.sp, textAlign = TextAlign.Center
                )
                if (timed) Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    TextButton(onClick = onPreviousAyah) { Text(stringResource(R.string.action_previous_ayah)) }
                    TextButton(onClick = onNextAyah) { Text(stringResource(R.string.action_next_ayah)) }
                }
            }
        }
    }
}

@OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)
@Composable
fun AmbientQuickTile(channel: AmbientChannelState, onToggle: () -> Unit, onDetails: () -> Unit, modifier: Modifier = Modifier) {
    val active = channel.isPlaying
    val tokens = AnisThemeTokens.colors
    val emerald = if (tokens.isDark) MaterialTheme.colorScheme.primary else Color(0xFF4A2FA8)
    val shape = RoundedCornerShape(AnisSpacing.innerRadius)
    Surface(modifier = modifier.clip(shape).combinedClickable(
        onClickLabel = if (active) stringResource(R.string.listen_stop_channel, channel.id.displayTitle()) else stringResource(R.string.listen_start_channel, channel.id.displayTitle()),
        onLongClickLabel = stringResource(R.string.listen_offline_options), onLongClick = onDetails, onClick = onToggle
    ).testTag("ambient_quick_${channel.id.key}"), shape = shape,
        color = if (active) emerald.copy(alpha = .15f) else MaterialTheme.colorScheme.surface.copy(alpha = .78f),
        border = BorderStroke(1.dp, if (active) emerald.copy(alpha = .65f) else MaterialTheme.colorScheme.outline.copy(alpha = .30f))
    ) {
        Column(Modifier.padding(horizontal = 4.dp, vertical = 6.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Box(Modifier.fillMaxWidth().height(49.dp).clip(RoundedCornerShape(11.dp))) {
                Image(painterResource(channel.id.thumbnailRes), contentDescription = null, contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize())
                Icon(if (active) Icons.Rounded.Pause else Icons.Rounded.PlayArrow, contentDescription = null,
                    tint = if (active) Color(0xFF12082B) else Color.White,
                    modifier = Modifier.align(Alignment.TopEnd).padding(3.dp).size(19.dp)
                        .background(if (active) MaterialTheme.colorScheme.primary else Color(0xB30A0F26), CircleShape).padding(1.dp))
            }
            Spacer(Modifier.height(4.dp))
            Text(channel.id.displayTitle(), maxLines = 1, overflow = TextOverflow.Ellipsis,
                style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurface)
            Text(when {
                !active -> stringResource(R.string.state_stopped)
                channel.isMuted -> stringResource(R.string.state_muted)
                else -> AniseDigitsLocalized(stringResource(R.string.percent_ar, (channel.volume * 100).toInt()))
            }, style = MaterialTheme.typography.labelSmall, color = if (active) emerald else MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

fun ambientIconFor(id: AmbientSoundId): ImageVector = when (id) {
    AmbientSoundId.RAIN -> Icons.Rounded.WaterDrop
    AmbientSoundId.FIRE -> Icons.Rounded.LocalFireDepartment
    AmbientSoundId.OCEAN -> Icons.Rounded.Waves
    AmbientSoundId.BIRDS -> Icons.Rounded.Air
    AmbientSoundId.THUNDER -> Icons.Rounded.GraphicEq
}

@Composable
fun AmbientSoundCard(
    channel: AmbientChannelState,
    onTogglePlay: () -> Unit,
    onDownloadClick: () -> Unit,
    onDeleteDownload: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tokens = AnisThemeTokens.colors
    val sound = channel.id
    val isActive = channel.isPlaying
    val borderColor by animateColorAsState(
        targetValue = if (isActive) tokens.gold else tokens.glassBorderBottom,
        animationSpec = spring(),
        label = "ambientCardBorder"
    )
    val transition = rememberInfiniteTransition(label = "pulse")
    val pulseAlpha by transition.animateFloat(
        initialValue = 0.45f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(tween(1100), RepeatMode.Reverse),
        label = "pulseAlpha"
    )

    AnisCard(
        modifier = modifier.testTag("ambient_card_${sound.key}"),
        onClick = onTogglePlay,
        borderColor = borderColor,
        contentPadding = PaddingValues(0.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(106.dp)
        ) {
            Image(
                painter = painterResource(id = sound.thumbnailRes),
                contentDescription = sound.displayTitle(),
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.horizontalGradient(
                            listOf(
                                Color(0xD9071F1B),
                                Color(0xAD0A2822),
                                Color(0x66061916)
                            )
                        )
                    )
            )

            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    shape = CircleShape,
                    color = if (isActive) tokens.gold.copy(alpha = 0.28f) else Color.White.copy(alpha = 0.14f),
                    border = BorderStroke(
                        1.dp,
                        if (isActive) tokens.gold.copy(alpha = pulseAlpha) else Color.White.copy(alpha = 0.25f)
                    ),
                    modifier = Modifier.size(44.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = ambientIconFor(sound),
                            contentDescription = null,
                            tint = if (isActive) tokens.gold else Color(0xFFFDFBF4),
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }

                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = sound.displayTitle(),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFFDFBF4)
                        )
                        if (isActive) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = tokens.gold.copy(alpha = 0.26f)
                            ) {
                                Text(
                                    text = if (channel.isMuted) stringResource(R.string.state_muted) else "${(channel.volume * 100).toInt()}%",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = tokens.gold,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }
                    Text(
                        text = channel.errorMessage ?: sound.displaySubtitle(),
                        style = MaterialTheme.typography.bodySmall,
                        color = if (channel.errorMessage != null) Color(0xFFFFB4AB) else Color(0xFFE7F2EE),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                // Offline Download Control
                when (channel.downloadState) {
                    AmbientDownloadState.DOWNLOADING -> {
                        Box(
                            modifier = Modifier.size(48.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(
                                progress = { (channel.downloadProgress / 100f).coerceIn(0.05f, 1f) },
                                modifier = Modifier.size(24.dp),
                                color = tokens.gold,
                                strokeWidth = 2.5.dp
                            )
                        }
                    }
                    AmbientDownloadState.DOWNLOADED -> {
                        IconButton(
                            onClick = onDeleteDownload,
                            modifier = Modifier.minimumInteractiveComponentSize()
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = stringResource(R.string.cd_saved_offline),
                                tint = Color(0xFF45DFC0)
                            )
                        }
                    }
                    AmbientDownloadState.ERROR -> {
                        IconButton(
                            onClick = onDownloadClick,
                            modifier = Modifier.minimumInteractiveComponentSize()
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Refresh,
                                contentDescription = stringResource(R.string.cd_redownload),
                                tint = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                    AmbientDownloadState.NOT_DOWNLOADED -> {
                        IconButton(
                            onClick = onDownloadClick,
                            modifier = Modifier.minimumInteractiveComponentSize()
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CloudDownload,
                                contentDescription = stringResource(R.string.cd_save_offline),
                                tint = Color(0xFFFDFBF4).copy(alpha = 0.85f)
                            )
                        }
                    }
                }

                // Play/Stop Toggle Button
                FilledIconButton(
                    onClick = onTogglePlay,
                    colors = IconButtonDefaults.filledIconButtonColors(
                        containerColor = if (isActive) tokens.gold else MaterialTheme.colorScheme.primary
                    ),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("ambient_toggle_${sound.key}")
                ) {
                    Icon(
                        imageVector = if (isActive) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                        contentDescription = if (isActive) stringResource(R.string.listen_stop_channel, sound.displayTitle()) else stringResource(R.string.listen_start_channel, sound.displayTitle()),
                        tint = if (isActive) Color(0xFF0A241E) else Color.White
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AmbientPresetsAndMixerCard(
    mixerState: AmbientMixerState,
    onApplyPreset: (AmbientPreset) -> Unit,
    onDeleteCustomPreset: (String) -> Unit,
    onRequestSavePreset: () -> Unit,
    onQuranVolumeChange: (Float) -> Unit,
    onToggleQuranMute: () -> Unit,
    onChannelVolumeChange: (AmbientSoundId, Float) -> Unit,
    onToggleChannelMute: (AmbientSoundId) -> Unit,
    onToggleQuranClarity: () -> Unit,
    onStopAllAmbient: () -> Unit
) {
    val tokens = AnisThemeTokens.colors
    val allPresets = AmbientPresetsCatalog.builtInPresets + mixerState.customPresets

    val emerald = if (tokens.isDark) MaterialTheme.colorScheme.primary else Color(0xFF4A2FA8)
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        AnisSectionHeader(title = stringResource(R.string.mixer_title), actionLabel = stringResource(R.string.mixer_new), onAction = onRequestSavePreset)
        Text(stringResource(R.string.mixer_hint), style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant)
        AnisCard(modifier = Modifier.testTag("ambient_mixer_card"), borderColor = tokens.gold.copy(alpha = .22f)) {
            MixerChannelSliderRow(stringResource(R.string.mixer_quran), stringResource(R.string.mixer_recitation), Icons.Rounded.GraphicEq,
                mixerState.quranVolume, mixerState.isQuranMuted, tokens.gold, onQuranVolumeChange,
                onToggleQuranMute, "mixer_quran_slider")
            AmbientSoundId.entries.forEach { id ->
                val ch = mixerState.channels.getValue(id)
                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = .22f))
                MixerChannelSliderRow(id.displayTitle(), if (ch.isPlaying) stringResource(R.string.state_playing_now) else stringResource(R.string.state_stopped), ambientIconFor(id),
                    ch.volume, ch.isMuted, emerald, { onChannelVolumeChange(id, it) },
                    { onToggleChannelMute(id) }, "mixer_slider_${id.key}", maxVolume = AMBIENT_VOLUME_MAX)
            }
        }
        AnisSectionHeader(title = stringResource(R.string.mixer_presets_title))
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            allPresets.forEach { preset ->
                FilterChip(selected = mixerState.activePresetId == preset.id, onClick = { onApplyPreset(preset) },
                    label = { Text(preset.displayName()) }, modifier = Modifier.testTag("preset_${preset.id}"),
                    trailingIcon = if (preset.isBuiltIn) null else { {
                        IconButton(onClick = { onDeleteCustomPreset(preset.id) }) {
                            Icon(Icons.Rounded.Close, contentDescription = stringResource(R.string.cd_delete_mix, preset.name), modifier = Modifier.size(16.dp))
                        }
                    } })
            }
        }
        Surface(shape = RoundedCornerShape(18.dp), color = emerald.copy(alpha = .12f),
            border = BorderStroke(1.dp, emerald.copy(alpha = .36f))) {
            Row(Modifier.fillMaxWidth().padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(if (mixerState.activeCount == 0) stringResource(R.string.mixer_no_active) else AniseDigitsLocalized(stringResource(R.string.mixer_active_count, mixerState.activeCount)),
                        style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
                    Text(if (mixerState.preserveQuranClarity) stringResource(R.string.mixer_clarity_on) else stringResource(R.string.mixer_clarity_off),
                        style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                FilledTonalButton(onClick = onRequestSavePreset) { Text(stringResource(R.string.mixer_save)) }
            }
        }
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text(stringResource(R.string.mixer_clarity_title), Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium)
            Switch(checked = mixerState.preserveQuranClarity, onCheckedChange = { onToggleQuranClarity() })
        }
        if (mixerState.anyAmbientPlaying) TextButton(onClick = onStopAllAmbient,
            modifier = Modifier.testTag("stop_all_ambient_btn")) { Text(stringResource(R.string.mixer_stop_all)) }
    }
}

@Composable
private fun MixerChannelSliderRow(
    label: String, detail: String, icon: ImageVector, volume: Float, isMuted: Boolean, accentColor: Color,
    onVolumeChange: (Float) -> Unit, onToggleMute: () -> Unit, sliderTestTag: String, maxVolume: Float = 1f
) {
    Row(Modifier.fillMaxWidth().heightIn(min = 55.dp), verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        // مِحراب: a hairline medallion for the channel, gold reserved for its value.
        Box(
            modifier = Modifier
                .size(28.dp)
                .clip(RoundedCornerShape(MihrabRadius.thumb))
                .border(1.dp, mihrabHairline(), RoundedCornerShape(MihrabRadius.thumb)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = mihrabGold(), modifier = Modifier.size(17.dp))
        }
        Column(Modifier.width(52.dp)) {
            Text(label, style = MihrabType.label, color = mihrabTextPrimary(), maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(
                detail,
                style = MihrabType.micro,
                color = mihrabTextSecondary(),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Slider(
            value = volume.coerceIn(0f, maxVolume),
            onValueChange = onVolumeChange,
            valueRange = 0f..maxVolume,
            colors = SliderDefaults.colors(
                thumbColor = mihrabGold(),
                activeTrackColor = mihrabEmerald(),
                inactiveTrackColor = mihrabProgressTrack()
            ),
            modifier = Modifier.weight(1f).testTag(sliderTestTag)
        )
        Text(
            AniseDigitsLocalized(stringResource(R.string.percent_ar, (volume * 100).toInt())),
            style = MihrabType.label,
            color = mihrabGold()
        )
        IconButton(onClick = onToggleMute) {
            Icon(if (isMuted) Icons.AutoMirrored.Rounded.VolumeOff else Icons.AutoMirrored.Rounded.VolumeUp,
                contentDescription = if (isMuted) stringResource(R.string.cd_unmute, label) else stringResource(R.string.cd_mute, label), tint = accentColor,
                modifier = Modifier.size(19.dp))
        }
    }
}
