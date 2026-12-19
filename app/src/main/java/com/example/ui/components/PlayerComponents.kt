package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.QueueMusic
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Forward10
import androidx.compose.material.icons.rounded.Loop
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Radio
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.RepeatOne
import androidx.compose.material.icons.rounded.Replay10
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.audio.AnisAudioManager
import com.example.audio.AudioPlayerState
import com.example.audio.RepeatSetting
import com.example.ui.displayLabel
import com.example.ui.theme.AnisThemeTokens
import java.util.Locale

@Composable
fun MiniAudioPlayerBar(
    audioState: AudioPlayerState,
    onTogglePlayPause: () -> Unit,
    onExpand: () -> Unit,
    modifier: Modifier = Modifier,
    onNext: () -> Unit = {},
    ambientActiveCount: Int = 0
) {
    val track = audioState.currentTrack
    if (track == null && ambientActiveCount <= 0) return
    val tokens = AnisThemeTokens.colors
    val shape = RoundedCornerShape(24.dp)
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 4.dp)
            .clip(shape)
            .clickable(onClick = onExpand)
            .testTag("mini_audio_player"),
        shape = shape,
        color = Color.Transparent,
        border = BorderStroke(
            1.dp,
            Brush.linearGradient(listOf(tokens.glassBorderTop, tokens.glassBorderBottom))
        ),
        tonalElevation = 0.dp
    ) {
        Column(
            modifier = Modifier.background(
                Brush.linearGradient(listOf(tokens.navBarGlassFill, tokens.glassFillBottom))
            )
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 9.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Image(
                    painter = painterResource(
                        id = when {
                            audioState.isRadio -> R.drawable.cover_crescent
                            track?.title != null -> R.drawable.cover_arch
                            else -> R.drawable.cover_star
                        }
                    ),
                    contentDescription = track?.title ?: stringResource(R.string.ambient_default_title),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.size(62.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = track?.title ?: stringResource(R.string.ambient_default_title_long),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = run {
                            val ambientIdle = stringResource(R.string.player_ambient_active_count, ambientActiveCount)
                            val ayahSuffix = stringResource(R.string.player_ayah_suffix, audioState.activeAyahNumber ?: 0)
                            val ambientPlus = stringResource(R.string.player_ambient_plus, ambientActiveCount)
                            buildString {
                                if (track == null) {
                                    append(ambientIdle)
                                } else if (audioState.isRadio && audioState.radioStatusText.isNotBlank()) {
                                    append(audioState.radioStatusText)
                                } else {
                                    append(track.subtitle)
                                    if (audioState.activeAyahNumber != null) {
                                        append(ayahSuffix)
                                    }
                                    if (ambientActiveCount > 0) {
                                        append(ambientPlus)
                                    }
                                }
                            }
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                if (track != null && !audioState.isRadio) {
                    IconButton(
                        onClick = onNext,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("mini_player_next")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.SkipNext,
                            contentDescription = stringResource(R.string.cd_next_surah),
                            tint = tokens.gold
                        )
                    }
                }
                FilledIconButton(
                    onClick = if (track != null) onTogglePlayPause else onExpand,
                    colors = IconButtonDefaults.filledIconButtonColors(
                        containerColor = MaterialTheme.colorScheme.primary
                    ),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("mini_player_play_pause")
                ) {
                    Icon(
                        imageVector = if (audioState.isPlaying || (track == null && ambientActiveCount > 0))
                            Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                        contentDescription = if (audioState.isPlaying) stringResource(R.string.cd_pause) else stringResource(R.string.cd_play),
                        tint = Color.White
                    )
                }
            }
            if (track != null && !audioState.isRadio && audioState.durationMs > 0L) {
                val progress = (audioState.positionMs.toFloat() / audioState.durationMs.toFloat()).coerceIn(0f, 1f)
                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(3.dp),
                    color = tokens.gold,
                    trackColor = Color.Transparent
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun FullAudioPlayerSheet(
    audioState: AudioPlayerState,
    audioManager: AnisAudioManager,
    onDismiss: () -> Unit,
    onOpenSyncedSurah: ((Int) -> Unit)? = null
) {
    val track = audioState.currentTrack ?: return
    var showQueue by remember { mutableStateOf(false) }
    var showSleepDialog by remember { mutableStateOf(false) }
    var showHifzPanel by remember { mutableStateOf(audioState.hifzLoopEnabled) }

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = track.title,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = if (audioState.isRadio) audioState.radioStatusText.ifBlank { stringResource(R.string.player_live_radio) } else track.subtitle,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            if (track.isOfflineFile) {
                Text(
                    text = stringResource(R.string.player_play_offline),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.secondary
                )
            }

            if (audioState.activeAyahNumber != null) {
                val tokens = AnisThemeTokens.colors
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = tokens.glassFillTop,
                    border = BorderStroke(1.dp, tokens.gold.copy(alpha = 0.48f)),
                    modifier = Modifier
                        .clip(RoundedCornerShape(16.dp))
                        .clickable {
                            onDismiss()
                            onOpenSyncedSurah?.invoke(track.surahNumber)
                        }
                ) {
                    Text(
                        text = stringResource(R.string.player_current_ayah, audioState.activeAyahNumber),
                        style = MaterialTheme.typography.labelLarge,
                        color = tokens.gold,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                    )
                }
            }

            if (!audioState.isRadio) {
                val dur = audioState.durationMs.coerceAtLeast(1L)
                val pos = audioState.positionMs.coerceIn(0L, dur)
                Column(modifier = Modifier.fillMaxWidth()) {
                    Slider(
                        value = pos.toFloat(),
                        onValueChange = { audioManager.seekTo(it.toLong()) },
                        valueRange = 0f..dur.toFloat(),
                        colors = SliderDefaults.colors(
                            thumbColor = AnisThemeTokens.colors.gold,
                            activeTrackColor = AnisThemeTokens.colors.gold
                        )
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(formatDurationMs(pos), style = MaterialTheme.typography.labelSmall)
                        Text(formatDurationMs(dur), style = MaterialTheme.typography.labelSmall)
                    }
                }

                // Main transport controls
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = { audioManager.skipToNext() },
                        modifier = Modifier.minimumInteractiveComponentSize()
                    ) {
                        Icon(Icons.Rounded.SkipNext, contentDescription = stringResource(R.string.cd_next_surah))
                    }
                    IconButton(
                        onClick = { audioManager.seekBy(10_000L) },
                        modifier = Modifier.minimumInteractiveComponentSize()
                    ) {
                        Icon(Icons.Rounded.Forward10, contentDescription = stringResource(R.string.cd_forward_10))
                    }
                    FilledIconButton(
                        onClick = { audioManager.togglePlayPause() },
                        modifier = Modifier.size(64.dp),
                        colors = IconButtonDefaults.filledIconButtonColors(containerColor = MaterialTheme.colorScheme.primary)
                    ) {
                        Icon(
                            imageVector = if (audioState.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                            contentDescription = if (audioState.isPlaying) stringResource(R.string.cd_stop) else stringResource(R.string.cd_play),
                            tint = Color.White,
                            modifier = Modifier.size(34.dp)
                        )
                    }
                    IconButton(
                        onClick = { audioManager.seekBy(-10_000L) },
                        modifier = Modifier.minimumInteractiveComponentSize()
                    ) {
                        Icon(Icons.Rounded.Replay10, contentDescription = stringResource(R.string.cd_back_10))
                    }
                    IconButton(
                        onClick = { audioManager.skipToPrevious() },
                        modifier = Modifier.minimumInteractiveComponentSize()
                    ) {
                        Icon(Icons.Rounded.SkipPrevious, contentDescription = stringResource(R.string.cd_previous_surah))
                    }
                }

                // Ayah navigation & Hifz range loop if timings available
                if (audioState.activeAyahTimings.isNotEmpty()) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TextButton(onClick = { audioManager.previousAyah() }) { Text(stringResource(R.string.action_previous_ayah)) }
                        val hifzSelected = showHifzPanel || audioState.hifzLoopEnabled
                        FilterChip(
                            selected = hifzSelected,
                            onClick = { showHifzPanel = !showHifzPanel },
                            leadingIcon = {
                                Icon(Icons.Rounded.Loop, contentDescription = null, modifier = Modifier.size(18.dp))
                            },
                            label = {
                                Text(
                                    if (audioState.hifzLoopEnabled) stringResource(R.string.player_hifz_range, audioState.hifzStartAyah, audioState.hifzEndAyah)
                                    else stringResource(R.string.player_hifz_mode)
                                )
                            },
                            colors = anisFilterChipColors(),
                            border = anisFilterChipBorder(hifzSelected)
                        )
                        TextButton(onClick = { audioManager.nextAyah() }) { Text(stringResource(R.string.action_next_ayah)) }
                    }
                }

                if (showHifzPanel && audioState.activeAyahTimings.isNotEmpty()) {
                    val maxAyah = audioState.activeAyahTimings.maxOfOrNull { it.ayah } ?: 1
                    var startAyah by remember(audioState.hifzStartAyah, maxAyah) {
                        mutableIntStateOf(audioState.hifzStartAyah.coerceIn(1, maxAyah))
                    }
                    var endAyah by remember(audioState.hifzEndAyah, maxAyah) {
                        mutableIntStateOf(audioState.hifzEndAyah.coerceIn(startAyah, maxAyah))
                    }
                    var repeatTarget by remember(audioState.hifzRepeatTarget) {
                        mutableIntStateOf(audioState.hifzRepeatTarget)
                    }

                    AnisCard(
                        contentPadding = PaddingValues(14.dp),
                        borderColor = AnisThemeTokens.colors.gold.copy(alpha = 0.45f)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(stringResource(R.string.player_hifz_repeat_title), fontWeight = FontWeight.Bold)
                                if (audioState.hifzLoopEnabled) {
                                    val targetLabel = if (audioState.hifzRepeatTarget == 0) stringResource(R.string.player_continuous) else "${audioState.hifzRepeatTarget}"
                                    Text(
                                        text = stringResource(R.string.player_loop_progress, audioState.hifzCompletedLoops + 1, targetLabel),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = AnisThemeTokens.colors.gold
                                    )
                                }
                            }
                            Switch(
                                checked = audioState.hifzLoopEnabled,
                                onCheckedChange = { enabled ->
                                    audioManager.configureHifzRange(enabled, startAyah, endAyah, repeatTarget)
                                }
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        FlowRow(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(stringResource(R.string.player_range_from), style = MaterialTheme.typography.bodyMedium)
                                IconButton(
                                    onClick = {
                                        if (startAyah > 1) {
                                            startAyah--
                                            if (audioState.hifzLoopEnabled) audioManager.configureHifzRange(true, startAyah, endAyah, repeatTarget)
                                        }
                                    },
                                    modifier = Modifier.minimumInteractiveComponentSize()
                                ) { Icon(Icons.Rounded.Remove, contentDescription = stringResource(R.string.cd_dec_start), modifier = Modifier.size(20.dp)) }
                                Text("$startAyah", fontWeight = FontWeight.Bold, color = AnisThemeTokens.colors.gold)
                                IconButton(
                                    onClick = {
                                        if (startAyah < endAyah) {
                                            startAyah++
                                            if (audioState.hifzLoopEnabled) audioManager.configureHifzRange(true, startAyah, endAyah, repeatTarget)
                                        }
                                    },
                                    modifier = Modifier.minimumInteractiveComponentSize()
                                ) { Icon(Icons.Rounded.Add, contentDescription = stringResource(R.string.cd_inc_start), modifier = Modifier.size(20.dp)) }
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(stringResource(R.string.player_range_to), style = MaterialTheme.typography.bodyMedium)
                                IconButton(
                                    onClick = {
                                        if (endAyah > startAyah) {
                                            endAyah--
                                            if (audioState.hifzLoopEnabled) audioManager.configureHifzRange(true, startAyah, endAyah, repeatTarget)
                                        }
                                    },
                                    modifier = Modifier.minimumInteractiveComponentSize()
                                ) { Icon(Icons.Rounded.Remove, contentDescription = stringResource(R.string.cd_dec_end), modifier = Modifier.size(20.dp)) }
                                Text("$endAyah", fontWeight = FontWeight.Bold, color = AnisThemeTokens.colors.gold)
                                IconButton(
                                    onClick = {
                                        if (endAyah < maxAyah) {
                                            endAyah++
                                            if (audioState.hifzLoopEnabled) audioManager.configureHifzRange(true, startAyah, endAyah, repeatTarget)
                                        }
                                    },
                                    modifier = Modifier.minimumInteractiveComponentSize()
                                ) { Icon(Icons.Rounded.Add, contentDescription = stringResource(R.string.cd_inc_end), modifier = Modifier.size(20.dp)) }
                            }
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            listOf(3 to stringResource(R.string.player_repeat_3), 5 to stringResource(R.string.player_repeat_5), 10 to stringResource(R.string.player_repeat_10), 0 to stringResource(R.string.player_repeat_continuous)).forEach { (rep, label) ->
                                val selected = repeatTarget == rep
                                FilterChip(
                                    selected = selected,
                                    onClick = {
                                        repeatTarget = rep
                                        audioManager.configureHifzRange(true, startAyah, endAyah, rep)
                                    },
                                    label = { Text(label) },
                                    colors = anisFilterChipColors(),
                                    border = anisFilterChipBorder(selected)
                                )
                            }
                        }
                    }
                }

                // Repeat, Speed, Sleep Timer, Queue
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        IconButton(
                            onClick = { audioManager.cycleRepeatSetting() },
                            modifier = Modifier.minimumInteractiveComponentSize()
                        ) {
                            Icon(
                                imageVector = if (audioState.repeatSetting == RepeatSetting.REPEAT_SURAH || audioState.repeatSetting == RepeatSetting.REPEAT_AYAH)
                                    Icons.Rounded.RepeatOne else Icons.Rounded.Repeat,
                                contentDescription = stringResource(R.string.cd_repeat),
                                tint = if (audioState.repeatSetting == RepeatSetting.NONE)
                                    MaterialTheme.colorScheme.onSurfaceVariant else AnisThemeTokens.colors.gold
                            )
                        }
                        Text(audioState.repeatSetting.displayLabel(), style = MaterialTheme.typography.labelSmall)
                    }

                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        val speeds = listOf(0.75f, 1.0f, 1.25f, 1.5f)
                        IconButton(
                            onClick = {
                                val idx = speeds.indexOfFirst { kotlin.math.abs(it - audioState.playbackSpeed) < 0.05f }
                                val next = speeds[(idx + 1) % speeds.size]
                                audioManager.setPlaybackSpeed(next)
                            },
                            modifier = Modifier.minimumInteractiveComponentSize()
                        ) {
                            Icon(Icons.Rounded.Speed, contentDescription = stringResource(R.string.cd_playback_speed))
                        }
                        Text("${audioState.playbackSpeed}x", style = MaterialTheme.typography.labelSmall)
                    }

                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        IconButton(
                            onClick = { showSleepDialog = !showSleepDialog },
                            modifier = Modifier.minimumInteractiveComponentSize()
                        ) {
                            Icon(
                                Icons.Rounded.Timer,
                                contentDescription = stringResource(R.string.cd_sleep_timer),
                                tint = if (audioState.sleepTimerRemainingSec != null) AnisThemeTokens.colors.gold
                                else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Text(
                            text = when (val rem = audioState.sleepTimerRemainingSec) {
                                null -> stringResource(R.string.player_timer)
                                -1 -> stringResource(R.string.player_end_of_surah)
                                else -> stringResource(R.string.player_minutes_short, (rem / 60) + 1)
                            },
                            style = MaterialTheme.typography.labelSmall
                        )
                    }

                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        IconButton(
                            onClick = { showQueue = !showQueue },
                            modifier = Modifier.minimumInteractiveComponentSize()
                        ) {
                            Icon(
                                Icons.AutoMirrored.Rounded.QueueMusic,
                                contentDescription = stringResource(R.string.cd_queue),
                                tint = if (showQueue) AnisThemeTokens.colors.gold else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Text(stringResource(R.string.player_queue_count, audioState.queue.size), style = MaterialTheme.typography.labelSmall)
                    }
                }
            } else {
                FilledIconButton(
                    onClick = { audioManager.togglePlayPause() },
                    modifier = Modifier.size(64.dp),
                    colors = IconButtonDefaults.filledIconButtonColors(containerColor = MaterialTheme.colorScheme.primary)
                ) {
                    Icon(
                        imageVector = if (audioState.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                        contentDescription = stringResource(R.string.cd_toggle_radio),
                        tint = Color.White,
                        modifier = Modifier.size(34.dp)
                    )
                }
            }

            if (showSleepDialog) {
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf(null to stringResource(R.string.action_cancel), 15 to stringResource(R.string.player_min_15), 30 to stringResource(R.string.player_min_30), 60 to stringResource(R.string.player_min_60), -1 to stringResource(R.string.player_end_of_surah)).forEach { (min, label) ->
                        val selected = audioState.sleepTimerRemainingSec != null &&
                            ((min == -1 && audioState.sleepTimerRemainingSec == -1) || (min != null && min > 0 && audioState.sleepTimerRemainingSec in ((min - 1) * 60 + 1)..(min * 60)))
                        FilterChip(
                            selected = selected,
                            onClick = {
                                audioManager.setSleepTimerMinutes(min)
                                showSleepDialog = false
                            },
                            label = { Text(label) },
                            colors = anisFilterChipColors(),
                            border = anisFilterChipBorder(selected)
                        )
                    }
                }
            }

            if (showQueue && audioState.queue.isNotEmpty()) {
                val tokens = AnisThemeTokens.colors
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 220.dp),
                    contentPadding = PaddingValues(vertical = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    itemsIndexed(audioState.queue) { index, qItem ->
                        val isCurrent = index == audioState.currentIndex
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(
                                    if (isCurrent) tokens.glassFillTop else Color.Transparent
                                )
                                .clickable { audioManager.jumpToQueueIndex(index) }
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${index + 1}. ${qItem.title}",
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Normal,
                                color = if (isCurrent) tokens.gold else MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.weight(1f)
                            )
                            if (qItem.isOfflineFile) {
                                Text(stringResource(R.string.player_saved), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary)
                            }
                        }
                    }
                }
            }

            if (audioState.errorMessage != null) {
                Text(
                    text = audioState.errorMessage,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.error
                )
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

fun formatDurationMs(ms: Long): String {
    val totalSec = (ms / 1000L).coerceAtLeast(0L)
    val hrs = totalSec / 3600L
    val mins = (totalSec % 3600L) / 60L
    val secs = totalSec % 60L
    return if (hrs > 0) String.format(Locale.US, "%d:%02d:%02d", hrs, mins, secs)
    else String.format(Locale.US, "%02d:%02d", mins, secs)
}
