package com.example.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.FullscreenExit
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.audio.AmbientMixerState
import com.example.audio.AmbientSoundId
import com.example.audio.AudioPlayerState
import com.example.data.local.QuranMetadata
import com.example.ui.theme.AnisThemeTokens
import com.example.ui.theme.ScheherazadeFontFamily
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

@Composable
fun ImmersiveAmbientSceneDialog(
    initialSoundId: AmbientSoundId,
    audioState: AudioPlayerState,
    ambientState: AmbientMixerState,
    onDismiss: () -> Unit,
    onToggleQuranPlayPause: () -> Unit,
    onSkipNextSurah: () -> Unit,
    onSkipPreviousSurah: () -> Unit,
    onToggleAmbientSound: (AmbientSoundId) -> Unit,
    onChangeAmbientVolume: (AmbientSoundId, Float) -> Unit
) {
    var selectedSound by remember(initialSoundId) { mutableStateOf(initialSoundId) }
    var showHud by remember { mutableStateOf(true) }

    val tokens = AnisThemeTokens.colors
    val heroGold = Color(0xFFEAC87A)
    val channel = ambientState.channels[selectedSound]
    val isSceneSoundPlaying = channel?.isPlaying == true

    val track = audioState.currentTrack
    val surahNum = (track?.surahNumber ?: 1).coerceIn(1, 114)
    val surahInfo = QuranMetadata.getSurah(surahNum)
    val activeAyahNum = audioState.activeAyahNumber ?: 1
    val activeAyahItem = audioState.activeSurahAyahs.firstOrNull { it.numberInSurah == activeAyahNum }

    val motionTransition = rememberInfiniteTransition(label = "immersive_ken_burns")
    val zoomScale by motionTransition.animateFloat(
        initialValue = 1.03f,
        targetValue = 1.12f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 18000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "ken_burns_scale"
    )
    val panProgress by motionTransition.animateFloat(
        initialValue = -1f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 22000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "ken_burns_pan"
    )

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false
        )
    ) {
        BackHandler(onBack = onDismiss)

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFF040D0B))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null
                ) { showHud = !showHud }
                .testTag("immersive_scene_root")
        ) {
            // 1. High-resolution scenic backdrop with living Ken Burns cinematic motion
            Crossfade(
                targetState = selectedSound,
                animationSpec = tween(durationMillis = 650),
                label = "scene_crossfade"
            ) { scene ->
                Image(
                    painter = painterResource(id = scene.thumbnailRes),
                    contentDescription = scene.titleAr,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            scaleX = zoomScale
                            scaleY = zoomScale
                            translationX = panProgress * 22f
                            translationY = -panProgress * 14f
                        }
                )
            }

            // 2. Real-time animated living video-like atmosphere overlay
            ImmersiveAtmosphereCanvas(
                soundId = selectedSound,
                isSoundActive = isSceneSoundPlaying || audioState.isPlaying,
                modifier = Modifier.fillMaxSize()
            )

            // 3. Soft cinematic edge vignette so text stays effortless to read
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colorStops = arrayOf(
                                0.00f to Color(0xB3040E0C),
                                0.25f to Color(0x1F040E0C),
                                0.58f to Color(0x33040E0C),
                                1.00f to Color(0xDF040D0B)
                            )
                        )
                    )
            )

            // 4. Minimal hint pill when HUD is hidden
            AnimatedVisibility(
                visible = !showHud,
                enter = fadeIn(tween(260)),
                exit = fadeOut(tween(220)),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
                    .padding(bottom = 22.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = Color(0x99061A15),
                    border = BorderStroke(0.8.dp, heroGold.copy(alpha = 0.4f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            Icons.Rounded.Visibility,
                            contentDescription = null,
                            tint = heroGold,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "المس الشاشة لإظهار أدوات التحكم",
                            style = MaterialTheme.typography.labelMedium,
                            color = Color(0xFFFDFBF4)
                        )
                    }
                }
            }

            // 5. Full interactive HUD (top bar + scene selector + floating Quran & mix glass card)
            AnimatedVisibility(
                visible = showHud,
                enter = fadeIn(tween(260)),
                exit = fadeOut(tween(220)),
                modifier = Modifier.fillMaxSize()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .statusBarsPadding()
                        .navigationBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.SpaceBetween,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Top Bar: Exit Fullscreen + Scene Status Pill + Sound Toggle
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 680.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = Color(0xAA071D17),
                            border = BorderStroke(1.dp, heroGold.copy(alpha = 0.45f))
                        ) {
                            IconButton(
                                onClick = onDismiss,
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("immersive_close_btn")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.FullscreenExit,
                                    contentDescription = "إغلاق ملء الشاشة",
                                    tint = Color(0xFFFDFBF4)
                                )
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(22.dp),
                            color = Color(0xB3071D17),
                            border = BorderStroke(1.dp, heroGold.copy(alpha = 0.42f))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = ambientIconFor(selectedSound),
                                    contentDescription = null,
                                    tint = heroGold,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = "مشهد ${selectedSound.titleAr}",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFFFDFBF4)
                                )
                            }
                        }

                        Surface(
                            onClick = { onToggleAmbientSound(selectedSound) },
                            shape = RoundedCornerShape(22.dp),
                            color = if (isSceneSoundPlaying) heroGold else Color(0xB3071D17),
                            border = BorderStroke(
                                1.dp,
                                if (isSceneSoundPlaying) heroGold else Color.White.copy(alpha = 0.28f)
                            ),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("immersive_sound_toggle_btn")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Icon(
                                    imageVector = if (isSceneSoundPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                    contentDescription = null,
                                    tint = if (isSceneSoundPlaying) Color(0xFF0A241E) else heroGold,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = if (isSceneSoundPlaying) "صوت نشط" else "شغّل الصوت",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isSceneSoundPlaying) Color(0xFF0A241E) else Color(0xFFFDFBF4)
                                )
                            }
                        }
                    }

                    // Bottom Section: Scene Switcher + Floating Quran Player & Live Ayah
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 680.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        // 5 Scenes Selector Strip
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            contentPadding = PaddingValues(horizontal = 4.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            items(AmbientSoundId.entries, key = { it.key }) { sceneItem ->
                                val isCurrentScene = sceneItem == selectedSound
                                val isPlayingThis = ambientState.channels[sceneItem]?.isPlaying == true
                                Surface(
                                    onClick = { selectedSound = sceneItem },
                                    shape = RoundedCornerShape(20.dp),
                                    color = when {
                                        isCurrentScene -> heroGold.copy(alpha = 0.92f)
                                        isPlayingThis -> Color(0xCC0D4B38)
                                        else -> Color(0x99061A15)
                                    },
                                    border = BorderStroke(
                                        width = if (isCurrentScene) 1.3.dp else 0.8.dp,
                                        color = if (isCurrentScene) Color(0xFFFFE599) else Color.White.copy(alpha = 0.25f)
                                    ),
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .testTag("immersive_scene_pill_${sceneItem.key}")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(
                                            imageVector = ambientIconFor(sceneItem),
                                            contentDescription = null,
                                            tint = if (isCurrentScene) Color(0xFF0A241E) else heroGold,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Text(
                                            text = sceneItem.titleAr,
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isCurrentScene) Color(0xFF0A241E) else Color(0xFFFDFBF4)
                                        )
                                        if (isPlayingThis && !isCurrentScene) {
                                            Icon(
                                                imageVector = Icons.Rounded.GraphicEq,
                                                contentDescription = null,
                                                tint = Color(0xFF56EBC8),
                                                modifier = Modifier.size(14.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        // Glass Overlay Card: Live Ayah + Quran Transport + Ambient Volume
                        Surface(
                            shape = RoundedCornerShape(26.dp),
                            color = Color(0xCC071E18),
                            border = BorderStroke(
                                1.dp,
                                Brush.linearGradient(
                                    listOf(heroGold.copy(alpha = 0.58f), Color.White.copy(alpha = 0.20f))
                                )
                            ),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 14.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                // Current Surah & Reciter
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = track?.title ?: "سورة ${surahInfo.arabicName}",
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = heroGold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = if (track?.isRadio == true) {
                                                audioState.radioStatusText.ifBlank { "إذاعة أنيس المباشرة" }
                                            } else {
                                                track?.subtitle ?: "مشغل القرآن الكريم"
                                            },
                                            style = MaterialTheme.typography.bodySmall,
                                            color = Color(0xFFE5EFEA),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    if (track?.isRadio != true) {
                                        Surface(
                                            shape = RoundedCornerShape(10.dp),
                                            color = heroGold.copy(alpha = 0.16f)
                                        ) {
                                            Text(
                                                text = "آية $activeAyahNum",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = heroGold,
                                                fontWeight = FontWeight.Bold,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                            )
                                        }
                                    }
                                }

                                // Live Ayah text
                                if (track?.isRadio != true) {
                                    Text(
                                        text = activeAyahItem?.uthmaniText ?: "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ",
                                        fontFamily = ScheherazadeFontFamily,
                                        fontSize = 20.sp,
                                        lineHeight = 32.sp,
                                        color = Color(0xFFFDFBF4),
                                        textAlign = TextAlign.Center,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }

                                // Compact Quran Transport Controls
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceEvenly,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    IconButton(
                                        onClick = onSkipNextSurah,
                                        modifier = Modifier.minimumInteractiveComponentSize()
                                    ) {
                                        Icon(
                                            Icons.Rounded.SkipNext,
                                            contentDescription = "السورة التالية",
                                            tint = Color(0xFFFDFBF4)
                                        )
                                    }
                                    FilledIconButton(
                                        onClick = onToggleQuranPlayPause,
                                        colors = IconButtonDefaults.filledIconButtonColors(
                                            containerColor = tokens.emeraldGlow,
                                            contentColor = Color(0xFF042219)
                                        ),
                                        modifier = Modifier
                                            .size(54.dp)
                                            .testTag("immersive_play_pause_btn")
                                    ) {
                                        Icon(
                                            imageVector = if (audioState.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                            contentDescription = if (audioState.isPlaying) "إيقاف مؤقت" else "تشغيل التلاوة",
                                            modifier = Modifier.size(30.dp)
                                        )
                                    }
                                    IconButton(
                                        onClick = onSkipPreviousSurah,
                                        modifier = Modifier.minimumInteractiveComponentSize()
                                    ) {
                                        Icon(
                                            Icons.Rounded.SkipPrevious,
                                            contentDescription = "السورة السابقة",
                                            tint = Color(0xFFFDFBF4)
                                        )
                                    }
                                }

                                // Quick Ambient Volume Slider when viewed scene sound is active
                                if (channel != null && isSceneSoundPlaying) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Icon(
                                            Icons.AutoMirrored.Rounded.VolumeUp,
                                            contentDescription = null,
                                            tint = heroGold,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Slider(
                                            value = channel.volume,
                                            onValueChange = { onChangeAmbientVolume(selectedSound, it) },
                                            valueRange = 0f..1f,
                                            colors = SliderDefaults.colors(
                                                thumbColor = heroGold,
                                                activeTrackColor = heroGold,
                                                inactiveTrackColor = Color.White.copy(alpha = 0.25f)
                                            ),
                                            modifier = Modifier.weight(1f)
                                        )
                                        Text(
                                            text = "${(channel.volume * 100).toInt()}%",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = heroGold
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

private data class SceneParticle(
    val xFrac: Float,
    val yOffset: Float,
    val speed: Float,
    val sizePx: Float,
    val alpha: Float,
    val swayPhase: Float
)

@Composable
private fun ImmersiveAtmosphereCanvas(
    soundId: AmbientSoundId,
    isSoundActive: Boolean,
    modifier: Modifier = Modifier
) {
    val transition = rememberInfiniteTransition(label = "scene_video_fx")
    val progress by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = if (isSoundActive) 6000 else 9500, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "fx_progress"
    )
    val slowPulse by transition.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 8000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "fx_pulse"
    )

    val particles = remember(soundId) {
        val rng = Random(soundId.ordinal * 7919 + 13)
        List(72) {
            SceneParticle(
                xFrac = rng.nextFloat(),
                yOffset = rng.nextFloat(),
                speed = 0.65f + rng.nextFloat() * 1.15f,
                sizePx = 2f + rng.nextFloat() * 5.5f,
                alpha = 0.20f + rng.nextFloat() * 0.55f,
                swayPhase = rng.nextFloat() * (2f * PI).toFloat()
            )
        }
    }

    Canvas(modifier = modifier) {
        when (soundId) {
            AmbientSoundId.RAIN -> drawRainEffects(particles, progress, slowPulse)
            AmbientSoundId.FIRE -> drawFireEffects(particles, progress, slowPulse)
            AmbientSoundId.OCEAN -> drawOceanEffects(particles, progress, slowPulse)
            AmbientSoundId.BIRDS -> drawBirdsEffects(particles, progress, slowPulse)
            AmbientSoundId.THUNDER -> drawWaterfallEffects(particles, progress, slowPulse)
        }
    }
}

private fun DrawScope.drawRainEffects(
    particles: List<SceneParticle>,
    progress: Float,
    pulse: Float
) {
    val w = size.width
    val h = size.height
    particles.forEachIndexed { idx, p ->
        val y = ((p.yOffset + progress * p.speed * 2.2f) % 1.15f) * h - h * 0.08f
        val x = ((p.xFrac + (y / h) * 0.07f) % 1.0f) * w
        val streakLen = (16f + p.sizePx * 4.5f) * p.speed
        drawLine(
            color = Color(0xFFD7F2FF).copy(alpha = p.alpha * 0.62f),
            start = Offset(x, y),
            end = Offset(x - streakLen * 0.14f, y + streakLen),
            strokeWidth = (p.sizePx * 0.28f).coerceIn(1f, 2.4f),
            cap = StrokeCap.Round
        )
        // Subtle puddle ripple rings near bottom
        if (idx % 9 == 0) {
            val ripplePhase = (p.yOffset + progress * 1.3f) % 1f
            val rx = p.xFrac * w
            val ry = h * (0.72f + (idx % 4) * 0.05f)
            drawOval(
                color = Color(0xFFCDEEFF).copy(alpha = (1f - ripplePhase) * 0.28f),
                topLeft = Offset(rx - ripplePhase * 28f, ry - ripplePhase * 8f),
                size = androidx.compose.ui.geometry.Size(ripplePhase * 56f, ripplePhase * 16f),
                style = Stroke(width = 1.4f)
            )
        }
    }
    // Soft mist glow
    val mistAlpha = 0.08f + 0.04f * sin(pulse)
    drawRect(color = Color(0xFF8AB5C9).copy(alpha = mistAlpha))
}

private fun DrawScope.drawFireEffects(
    particles: List<SceneParticle>,
    progress: Float,
    pulse: Float
) {
    val w = size.width
    val h = size.height
    val glowPulse = 0.22f + 0.08f * sin(pulse * 2f)
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(Color(0xFFFF8C2B).copy(alpha = glowPulse), Color.Transparent),
            center = Offset(w * 0.5f, h * 0.88f),
            radius = w * 0.85f
        ),
        radius = w * 0.85f,
        center = Offset(w * 0.5f, h * 0.88f)
    )
    particles.take(52).forEach { p ->
        val travel = (p.yOffset + progress * p.speed * 1.1f) % 1.0f
        val y = h * (1.02f - travel * 0.92f)
        val sway = sin(pulse * 1.5f + p.swayPhase + travel * 6f) * 26f
        val x = p.xFrac * w + sway
        val fade = (1f - travel).coerceIn(0f, 1f)
        val emberColor = if (p.sizePx > 4.5f) Color(0xFFFFB74D) else Color(0xFFFF7043)
        drawCircle(
            color = emberColor.copy(alpha = p.alpha * fade * 0.92f),
            radius = p.sizePx * (0.4f + fade * 0.6f),
            center = Offset(x, y)
        )
    }
}

private fun DrawScope.drawOceanEffects(
    particles: List<SceneParticle>,
    progress: Float,
    pulse: Float
) {
    val w = size.width
    val h = size.height
    // Shimmering wave crest highlights on water surface
    for (row in 0 until 10) {
        val yBase = h * (0.48f + row * 0.046f)
        val waveShift = sin(pulse + row * 0.8f) * 24f
        val shimmerAlpha = (0.14f + 0.10f * cos(pulse * 1.4f + row)).coerceIn(0.04f, 0.28f)
        drawLine(
            brush = Brush.horizontalGradient(
                listOf(
                    Color.Transparent,
                    Color(0xFFE0F7FA).copy(alpha = shimmerAlpha),
                    Color(0xFFFFE0A3).copy(alpha = shimmerAlpha * 0.7f),
                    Color.Transparent
                )
            ),
            start = Offset(w * 0.1f + waveShift, yBase),
            end = Offset(w * 0.9f + waveShift, yBase),
            strokeWidth = (2.5f + row * 0.4f),
            cap = StrokeCap.Round
        )
    }
    // Gentle floating sea mist motes
    particles.take(36).forEach { p ->
        val x = ((p.xFrac + progress * p.speed * 0.35f) % 1f) * w
        val y = h * (0.55f + p.yOffset * 0.35f) + sin(pulse + p.swayPhase) * 10f
        drawCircle(
            color = Color(0xFFE0F7FA).copy(alpha = p.alpha * 0.38f),
            radius = p.sizePx * 0.65f,
            center = Offset(x, y)
        )
    }
}

private fun DrawScope.drawBirdsEffects(
    particles: List<SceneParticle>,
    progress: Float,
    pulse: Float
) {
    val w = size.width
    val h = size.height
    // Warm sunlit god-rays swaying gently from top-right
    val rayShift = sin(pulse * 0.6f) * w * 0.06f
    for (r in 0 until 3) {
        val path = Path().apply {
            moveTo(w * (0.65f + r * 0.14f) + rayShift, 0f)
            lineTo(w * (0.82f + r * 0.14f) + rayShift, 0f)
            lineTo(w * (0.28f + r * 0.16f) - rayShift, h * 0.82f)
            lineTo(w * (0.12f + r * 0.16f) - rayShift, h * 0.82f)
            close()
        }
        drawPath(
            path = path,
            brush = Brush.verticalGradient(
                listOf(
                    Color(0xFFFFE599).copy(alpha = 0.11f),
                    Color(0xFFFFE599).copy(alpha = 0.02f),
                    Color.Transparent
                )
            )
        )
    }
    // Sunlit golden pollen/leaf motes drifting gently
    particles.take(40).forEach { p ->
        val x = ((p.xFrac + progress * p.speed * 0.25f) % 1f) * w
        val y = ((p.yOffset + sin(pulse + p.swayPhase) * 0.04f + 1f) % 1f) * h * 0.78f
        drawCircle(
            color = Color(0xFFFFEAAC).copy(alpha = p.alpha * 0.55f),
            radius = p.sizePx * 0.55f,
            center = Offset(x, y)
        )
    }
    // Subtle distant gliding bird silhouettes
    for (b in 0 until 4) {
        val bx = ((0.15f * b + progress * (0.45f + b * 0.08f)) % 1.2f) * w - w * 0.1f
        val by = h * (0.18f + b * 0.055f) + sin(pulse * 2f + b) * 12f
        val flap = sin(pulse * 5f + b * 1.7f) * 6f
        val birdPath = Path().apply {
            moveTo(bx - 14f, by + flap)
            quadraticTo(bx - 6f, by - 7f, bx, by)
            quadraticTo(bx + 6f, by - 7f, bx + 14f, by + flap)
        }
        drawPath(
            path = birdPath,
            color = Color(0xFF1A2B24).copy(alpha = 0.45f),
            style = Stroke(width = 2.2f, cap = StrokeCap.Round)
        )
    }
}

private fun DrawScope.drawWaterfallEffects(
    particles: List<SceneParticle>,
    progress: Float,
    pulse: Float
) {
    val w = size.width
    val h = size.height
    // Vertical cascading water shimmer streams
    particles.take(44).forEach { p ->
        val y = ((p.yOffset + progress * p.speed * 2.1f) % 1.15f) * h - h * 0.08f
        val x = w * (0.18f + p.xFrac * 0.64f)
        val len = 28f + p.sizePx * 9f
        drawLine(
            color = Color(0xFFE1FAF6).copy(alpha = p.alpha * 0.42f),
            start = Offset(x, y),
            end = Offset(x, y + len),
            strokeWidth = (p.sizePx * 0.55f).coerceIn(1.2f, 3.6f),
            cap = StrokeCap.Round
        )
    }
    // Rising cool mist spray near plunge pool
    val mistPulse = 0.24f + 0.08f * sin(pulse)
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(Color(0xFFBDF7EC).copy(alpha = mistPulse), Color.Transparent),
            center = Offset(w * 0.5f, h * 0.80f),
            radius = w * 0.72f
        ),
        radius = w * 0.72f,
        center = Offset(w * 0.5f, h * 0.80f)
    )
    particles.drop(44).forEach { p ->
        val rise = (p.yOffset + progress * p.speed * 0.85f) % 1f
        val x = w * (0.15f + p.xFrac * 0.7f) + sin(pulse + p.swayPhase) * 16f
        val y = h * (0.90f - rise * 0.28f)
        drawCircle(
            color = Color(0xFFE0FFFA).copy(alpha = (1f - rise) * p.alpha * 0.48f),
            radius = p.sizePx * 0.9f,
            center = Offset(x, y)
        )
    }
}
