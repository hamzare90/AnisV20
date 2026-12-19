package com.example.ui.screens

import android.content.Intent
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.ui.platform.LocalContext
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
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.PlaylistPlay
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.BookmarkAdd
import androidx.compose.material.icons.rounded.CloudDownload
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Forward10
import androidx.compose.material.icons.rounded.Fullscreen
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PersonSearch
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.RepeatOne
import androidx.compose.material.icons.rounded.Replay10
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.AnisApplication
import com.example.audio.AmbientSoundId
import com.example.audio.AudioTrackInfo
import com.example.audio.RepeatSetting
import com.example.data.local.QuranMetadata
import com.example.ui.components.AmbientQuickPanel
import com.example.ui.components.AmbientMotionOverlay
import com.example.ui.components.AmbientPresetsAndMixerCard
import com.example.ui.components.AmbientSoundCard
import com.example.ui.components.AmbientQuickTile
import com.example.ui.components.AniseDigits
import com.example.ui.components.AnisCard
import com.example.ui.components.AnisSectionHeader
import com.example.ui.components.AnisTopBar
import com.example.ui.components.QuranHeroDisplayCard
import com.example.ui.components.formatDurationMs
import com.example.ui.theme.AnisSpacing
import com.example.ui.theme.AnisThemeTokens
import com.example.ui.viewmodel.MainViewModel
import kotlinx.coroutines.launch
import androidx.compose.ui.res.stringResource
import com.example.R
import com.example.ui.displayLabel
import com.example.ui.displayTitle

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun AmbientPlayerScreen(
    app: AnisApplication,
    mainVm: MainViewModel,
    onBack: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenSyncedSurah: (Int) -> Unit
) {
    val audioState by mainVm.audioState.collectAsStateWithLifecycle()
    val ambientState by mainVm.ambientState.collectAsStateWithLifecycle()
    val favoriteSurahs by mainVm.favoriteSurahs.collectAsStateWithLifecycle()
    val recitersPreview by mainVm.recitersPreview.collectAsStateWithLifecycle()
    val playlists by mainVm.playlists.collectAsStateWithLifecycle()
    val allPlaylistTracks by mainVm.allPlaylistTracks.collectAsStateWithLifecycle()
    val scope = rememberCoroutineScope()

    LaunchedEffect(recitersPreview.size) {
        mainVm.ensureAudioSessionReady()
    }

    var ambientDetails by remember { mutableStateOf<AmbientSoundId?>(null) }
    var dragPosition by remember { mutableStateOf<Float?>(null) }
    var showReciterSheet by remember { mutableStateOf(false) }
    var showAddSurahSheet by remember { mutableStateOf(false) }
    var showSettingsSheet by remember { mutableStateOf(false) }
    var showSavePresetDialog by remember { mutableStateOf(false) }
    var showSavePlaylistDialog by remember { mutableStateOf(false) }
    var presetNameInput by remember { mutableStateOf("") }
    var playlistNameInput by remember { mutableStateOf("") }
    var showAmbiencePanel by remember { mutableStateOf(false) }
    val listState = rememberLazyListState()
    val context = LocalContext.current
    val userSettings by mainVm.settings.collectAsStateWithLifecycle()

    fun downloadCurrentSurah() {
        val track = audioState.currentTrack ?: return
        if (track.isRadio) return
        val reciter = recitersPreview.firstOrNull { it.id == track.reciterId } ?: return
        val moshaf = reciter.moshafList.firstOrNull { it.id == track.moshafId }
            ?: reciter.moshafList.firstOrNull() ?: return
        app.downloadManager.enqueueSurahDownload(reciter, moshaf, track.surahNumber, userSettings.downloadQuality)
    }

    fun shareCurrentSurah() {
        val track = audioState.currentTrack
        val text = if (track != null) "${track.title} — ${track.subtitle}\nتطبيق أنيس" else "تطبيق أنيس"
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, text)
        }
        context.startActivity(Intent.createChooser(intent, context.getString(R.string.cd_share)))
    }

    fun openImmersiveScene() {
        // The old full-screen animated scene is gone; this button opens the mixer details instead.
        ambientDetails = ambientState.playingChannels.firstOrNull()?.id ?: AmbientSoundId.RAIN
    }

    val currentSurahNum = audioState.currentTrack?.surahNumber ?: 1
    val isFavSurah = favoriteSurahs.any { it.surahNumber == currentSurahNum }
    val tokens = AnisThemeTokens.colors
    val bottomPadding = com.example.ui.theme.LocalAnisBottomOverlayPadding.current

    CompositionLocalProvider(LocalContentColor provides MaterialTheme.colorScheme.onSurface) {
    Box(modifier = Modifier.fillMaxSize().background(Brush.verticalGradient(
        if (tokens.isDark) listOf(Color(0xFF0A1024), Color(0xFF070B1A), Color(0xFF120A2A))
        else listOf(Color(0xFFF7F4FF), Color(0xFFEFE9FF), Color(0xFFF7F4FF))
    ))) {
        // Anis 3.0 header: the arch artwork with the gold medallion, fading into the screen.
        if (tokens.isDark) {
            Box(modifier = Modifier.fillMaxWidth().height(392.dp)) {
                Image(
                    painter = androidx.compose.ui.res.painterResource(R.drawable.img_anis3_arch),
                    contentDescription = null,
                    contentScale = androidx.compose.ui.layout.ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier.fillMaxSize().background(
                        Brush.verticalGradient(
                            0.40f to Color.Transparent,
                            0.82f to Color(0xFF070B1A).copy(alpha = 0.75f),
                            1f to Color(0xFF070B1A)
                        )
                    )
                )
                Image(
                    painter = androidx.compose.ui.res.painterResource(R.drawable.img_anis3_medallion),
                    contentDescription = null,
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .padding(top = 54.dp)
                        .size(132.dp)
                        .alpha(0.95f)
                )
            }
        }
        AmbientMotionOverlay(
            enabled = ambientState.animatedBackdropEnabled,
            isActiveAudio = audioState.isPlaying || ambientState.anyAmbientPlaying
        )

        Column(modifier = Modifier.fillMaxSize()) {
            AnisTopBar(
                title = stringResource(R.string.nav_listen),
                onBack = onBack,
                actions = {
                    if (audioState.currentTrack?.isRadio != true) {
                        IconButton(
                            onClick = {
                                scope.launch {
                                    app.libraryRepo.toggleFavoriteSurah(currentSurahNum, isFavSurah)
                                }
                            },
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("listen_favorite_button")
                        ) {
                            Icon(
                                imageVector = if (isFavSurah) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                                contentDescription = stringResource(R.string.cd_fav_surah),
                                tint = if (isFavSurah) tokens.gold else MaterialTheme.colorScheme.onBackground
                            )
                        }
                    }
                    IconButton(
                        onClick = { openImmersiveScene() },
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("listen_fullscreen_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Fullscreen,
                            contentDescription = stringResource(R.string.cd_fullscreen_ambient),
                            tint = tokens.gold
                        )
                    }
                    IconButton(
                        onClick = { showSettingsSheet = true },
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("listen_settings_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Settings,
                            contentDescription = stringResource(R.string.cd_listen_settings),
                            tint = MaterialTheme.colorScheme.onBackground
                        )
                    }
                }
            )

            LazyColumn(
                state = listState,
                modifier = Modifier
                    .fillMaxSize()
                    .testTag("ambient_player_list"),
                contentPadding = PaddingValues(start = AnisSpacing.screenHorizontal, end = AnisSpacing.screenHorizontal, top = 6.dp, bottom = 24.dp + bottomPadding),
                verticalArrangement = Arrangement.spacedBy(AnisSpacing.listGap)
            ) {
                // 1. Hero Artwork + Surah/Reciter + Live Ayah + Visualizer
                item {
                    QuranHeroDisplayCard(
                        audioState = audioState,
                        ambientCount = ambientState.activeCount,
                        onPreviousAyah = { app.audioManager.previousAyah() },
                        onNextAyah = { app.audioManager.nextAyah() },
                        onOpenFullscreenScene = { openImmersiveScene() }
                    )
                }

                // 2. Quran Transport Controls Card
                item {
                    AnisCard(
                        borderColor = tokens.gold.copy(alpha = 0.35f),
                        contentPadding = PaddingValues(AnisSpacing.cardPadding)
                    ) {
                        if (!audioState.isRadio) {
                            val dur = audioState.durationMs.coerceAtLeast(1L)
                            val pos = audioState.positionMs.coerceIn(0L, dur)
                            Slider(
                                value = (dragPosition ?: pos.toFloat()).coerceIn(0f, dur.toFloat()),
                                onValueChange = { dragPosition = it },
                                onValueChangeFinished = {
                                    dragPosition?.let { app.audioManager.seekTo(it.toLong()) }
                                    dragPosition = null
                                },
                                enabled = audioState.durationMs > 0,
                                valueRange = 0f..dur.toFloat(),
                                colors = SliderDefaults.colors(
                                    thumbColor = Color(0xFF9B7BFF),
                                    activeTrackColor = Color(0xFF9B7BFF),
                                    inactiveTrackColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f)
                                ),
                                modifier = Modifier.fillMaxWidth()
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(AniseDigits(formatDurationMs(dragPosition?.toLong() ?: pos)), style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text(AniseDigits(formatDurationMs(audioState.durationMs.coerceAtLeast(0))), style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(
                                onClick = { app.audioManager.skipToPrevious() },
                                modifier = Modifier.minimumInteractiveComponentSize()
                            ) {
                                Icon(Icons.Rounded.SkipPrevious, contentDescription = stringResource(R.string.cd_previous_surah),
                                    tint = MaterialTheme.colorScheme.onSurface)
                            }
                            IconButton(
                                onClick = { app.audioManager.seekBy(-10_000L) },
                                modifier = Modifier.minimumInteractiveComponentSize()
                            ) {
                                Icon(Icons.Rounded.Replay10, contentDescription = stringResource(R.string.cd_back_10),
                                    tint = MaterialTheme.colorScheme.onSurface)
                            }
                            FilledIconButton(
                                onClick = { app.audioManager.togglePlayPause() },
                                modifier = Modifier
                                    .size(64.dp)
                                    .testTag("listen_play_pause_btn"),
                                colors = IconButtonDefaults.filledIconButtonColors(
                                    containerColor = Color(0xFF9B7BFF)
                                )
                            ) {
                                Icon(
                                    imageVector = if (audioState.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                    contentDescription = if (audioState.isPlaying) stringResource(R.string.cd_pause) else stringResource(R.string.cd_play),
                                    tint = Color(0xFF12082B),
                                    modifier = Modifier.size(34.dp)
                                )
                            }
                            IconButton(
                                onClick = { app.audioManager.seekBy(10_000L) },
                                modifier = Modifier.minimumInteractiveComponentSize()
                            ) {
                                Icon(Icons.Rounded.Forward10, contentDescription = stringResource(R.string.cd_forward_10),
                                    tint = MaterialTheme.colorScheme.onSurface)
                            }
                            IconButton(
                                onClick = { app.audioManager.skipToNext() },
                                modifier = Modifier.minimumInteractiveComponentSize()
                            ) {
                                Icon(Icons.Rounded.SkipNext, contentDescription = stringResource(R.string.cd_next_surah),
                                    tint = MaterialTheme.colorScheme.onSurface)
                            }
                        }

                        if (!audioState.isRadio) {
                            Spacer(modifier = Modifier.height(10.dp))
                            FlowRow(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                val speeds = listOf(0.75f, 1.0f, 1.25f, 1.5f)
                                FilterChip(
                                    selected = audioState.playbackSpeed != 1.0f,
                                    onClick = {
                                        val idx = speeds.indexOfFirst { kotlin.math.abs(it - audioState.playbackSpeed) < 0.05f }
                                        app.audioManager.setPlaybackSpeed(speeds[(idx + 1) % speeds.size])
                                    },
                                    leadingIcon = { Icon(Icons.Rounded.Speed, contentDescription = null, modifier = Modifier.size(16.dp)) },
                                    label = { Text(AniseDigits(stringResource(R.string.listen_speed, audioState.playbackSpeed))) }
                                )

                                FilterChip(
                                    selected = false,
                                    onClick = { showReciterSheet = true },
                                    leadingIcon = { Icon(Icons.Rounded.PersonSearch, contentDescription = null, modifier = Modifier.size(16.dp)) },
                                    label = { Text(stringResource(R.string.action_change_reciter)) }
                                )

                                FilterChip(
                                    selected = audioState.repeatSetting != RepeatSetting.NONE,
                                    onClick = { app.audioManager.cycleRepeatSetting() },
                                    leadingIcon = {
                                        Icon(
                                            if (audioState.repeatSetting == RepeatSetting.REPEAT_AYAH ||
                                                audioState.repeatSetting == RepeatSetting.REPEAT_SURAH
                                            ) Icons.Rounded.RepeatOne else Icons.Rounded.Repeat,
                                            contentDescription = null,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    },
                                    label = { Text(audioState.repeatSetting.displayLabel()) }
                                )

                                FilterChip(
                                    selected = false,
                                    onClick = { onOpenSyncedSurah(currentSurahNum) },
                                    label = { Text(stringResource(R.string.action_show_mushaf)) }
                                )
                            }
                        }

                        // Second action row: queue, favourite, download, share.
                        if (!audioState.isRadio) {
                            Spacer(modifier = Modifier.height(10.dp))
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("listen_action_row"),
                                horizontalArrangement = Arrangement.SpaceEvenly,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                IconButton(
                                    onClick = { scope.launch { listState.animateScrollToItem(4) } },
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .testTag("listen_queue_btn")
                                ) {
                                    Icon(
                                        Icons.AutoMirrored.Rounded.PlaylistPlay,
                                        contentDescription = stringResource(R.string.cd_queue),
                                        tint = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                                IconButton(
                                    onClick = {
                                        scope.launch {
                                            app.libraryRepo.toggleFavoriteSurah(currentSurahNum, isFavSurah)
                                        }
                                    },
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .testTag("listen_row_favorite_btn")
                                ) {
                                    Icon(
                                        imageVector = if (isFavSurah) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                                        contentDescription = stringResource(R.string.cd_fav_surah),
                                        tint = if (isFavSurah) tokens.gold else MaterialTheme.colorScheme.onSurface
                                    )
                                }
                                IconButton(
                                    onClick = { downloadCurrentSurah() },
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .testTag("listen_download_btn")
                                ) {
                                    Icon(
                                        Icons.Rounded.CloudDownload,
                                        contentDescription = stringResource(R.string.cd_save_offline),
                                        tint = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                                IconButton(
                                    onClick = { shareCurrentSurah() },
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .testTag("listen_share_btn")
                                ) {
                                    Icon(
                                        Icons.Rounded.Share,
                                        contentDescription = stringResource(R.string.cd_share),
                                        tint = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                            TextButton(
                                onClick = { showAmbiencePanel = true },
                                modifier = Modifier.testTag("listen_ambience_entry")
                            ) {
                                Icon(
                                    Icons.Rounded.GraphicEq,
                                    contentDescription = null,
                                    tint = tokens.gold,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(stringResource(R.string.ambient_default_title), color = tokens.gold)
                            }
                        }

                        if (audioState.errorMessage != null) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = audioState.errorMessage ?: "",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.error,
                                    modifier = Modifier.weight(1f)
                                )
                                TextButton(onClick = {
                                    app.audioManager.dismissError()
                                    app.audioManager.togglePlayPause()
                                }) {
                                    Text(stringResource(R.string.action_retry))
                                }
                            }
                        }
                    }
                }

                item {
                    AnisSectionHeader(
                        title = stringResource(R.string.ambient_default_title),
                        actionLabel = stringResource(R.string.action_stop_all),
                        onAction = { app.ambientSoundManager.stopAllAmbientSounds() }
                    )
                    Spacer(Modifier.height(8.dp))
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                        AmbientSoundId.entries.forEach { id ->
                            val channel = ambientState.channels.getValue(id)
                            AmbientQuickTile(channel, { app.ambientSoundManager.toggleSound(id) },
                                { ambientDetails = id }, Modifier.weight(1f))
                        }
                    }
                    TextButton(onClick = { showSettingsSheet = true }) { Text(stringResource(R.string.action_offline_sound_settings)) }
                    val failure = ambientState.channels.values.firstNotNullOfOrNull { it.errorMessage }
                    if (failure != null) Text(failure, color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall)
                }

                // 4 & 5. Presets & Multi-Channel Audio Mixer
                item {
                    AmbientPresetsAndMixerCard(
                        mixerState = ambientState,
                        onApplyPreset = { app.ambientSoundManager.applyPreset(it) },
                        onDeleteCustomPreset = { app.ambientSoundManager.deleteCustomPreset(it) },
                        onRequestSavePreset = {
                            presetNameInput = ""
                            showSavePresetDialog = true
                        },
                        onQuranVolumeChange = { app.ambientSoundManager.setQuranVolume(it) },
                        onToggleQuranMute = { app.ambientSoundManager.toggleQuranMute() },
                        onChannelVolumeChange = { id, vol -> app.ambientSoundManager.setChannelVolume(id, vol) },
                        onToggleChannelMute = { app.ambientSoundManager.toggleChannelMute(it) },
                        onToggleQuranClarity = { app.ambientSoundManager.toggleQuranClarityPriority() },
                        onStopAllAmbient = { app.ambientSoundManager.stopAllAmbientSounds() }
                    )
                }

                // 7. Playlist & Upcoming Surahs Section
                item {
                    AnisCard(
                        modifier = Modifier.testTag("listen_playlist_card"),
                        borderColor = MaterialTheme.colorScheme.secondary.copy(alpha = 0.35f)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(Icons.AutoMirrored.Rounded.PlaylistPlay, contentDescription = null, tint = tokens.gold)
                                Text(
                                    text = stringResource(R.string.listen_queue, audioState.queue.size),
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                IconButton(
                                    onClick = { showAddSurahSheet = true },
                                    modifier = Modifier.minimumInteractiveComponentSize()
                                ) {
                                    Icon(Icons.Rounded.Add, contentDescription = stringResource(R.string.cd_add_surah), tint = tokens.gold)
                                }
                                IconButton(
                                    onClick = {
                                        playlistNameInput = ""
                                        showSavePlaylistDialog = true
                                    },
                                    modifier = Modifier.minimumInteractiveComponentSize()
                                ) {
                                    Icon(Icons.Rounded.BookmarkAdd, contentDescription = stringResource(R.string.cd_save_list), tint = MaterialTheme.colorScheme.secondary)
                                }
                            }
                        }

                        if (playlists.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = stringResource(R.string.ambient_my_lists),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                playlists.forEach { pl ->
                                    val tracks = allPlaylistTracks.filter { it.playlistId == pl.id }
                                    FilterChip(
                                        selected = false,
                                        onClick = {
                                            if (tracks.isNotEmpty()) {
                                                val audioTracks = tracks.map { t ->
                                                    AudioTrackInfo(
                                                        title = app.getString(R.string.lib_surah, t.surahName),
                                                        subtitle = "${t.reciterName} • ${t.moshafName}",
                                                        reciterId = t.reciterId,
                                                        moshafId = t.moshafId,
                                                        surahNumber = t.surahNumber,
                                                        uri = t.audioUrl
                                                    )
                                                }
                                                app.audioManager.playTracksQueue(audioTracks, 0)
                                            }
                                        },
                                        label = { Text("${pl.name} (${tracks.size})") }
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))
                        val displayQueue = audioState.queue
                            .mapIndexed { idx, item -> idx to item }
                            .drop(audioState.currentIndex.coerceAtLeast(0))
                            .take(12)

                        displayQueue.forEach { (idx, qItem) ->
                            val isCurrent = idx == audioState.currentIndex
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(
                                        if (isCurrent) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
                                        else Color.Transparent
                                    )
                                    .clickable { app.audioManager.jumpToQueueIndex(idx) }
                                    .padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "${idx + 1}. ${qItem.title}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Normal,
                                    color = if (isCurrent) tokens.gold else MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.weight(1f),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                if (idx > 0) {
                                    IconButton(
                                        onClick = { app.audioManager.moveQueueItem(idx, idx - 1) },
                                        modifier = Modifier.minimumInteractiveComponentSize()
                                    ) {
                                        Icon(Icons.Rounded.ArrowUpward, contentDescription = stringResource(R.string.cd_move_up), modifier = Modifier.size(18.dp))
                                    }
                                }
                                if (idx < audioState.queue.lastIndex) {
                                    IconButton(
                                        onClick = { app.audioManager.moveQueueItem(idx, idx + 1) },
                                        modifier = Modifier.minimumInteractiveComponentSize()
                                    ) {
                                        Icon(Icons.Rounded.ArrowDownward, contentDescription = stringResource(R.string.cd_move_down), modifier = Modifier.size(18.dp))
                                    }
                                }
                                if (audioState.queue.size > 1) {
                                    IconButton(
                                        onClick = { app.audioManager.removeQueueItem(idx) },
                                        modifier = Modifier.minimumInteractiveComponentSize()
                                    ) {
                                        Icon(
                                            Icons.Rounded.DeleteOutline,
                                            contentDescription = stringResource(R.string.cd_remove_from_list),
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.size(18.dp)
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

    // Reciter Selection Modal Sheet
    if (showReciterSheet) {
        ModalBottomSheet(onDismissRequest = { showReciterSheet = false }) {
            var query by remember { mutableStateOf("") }
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(stringResource(R.string.ambient_pick_reciter), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = { Text(stringResource(R.string.ambient_search_reciter)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp)
                )
                val filteredReciters = remember(recitersPreview, query) {
                    recitersPreview.filter {
                        query.isBlank() || it.name.contains(query.trim(), ignoreCase = true)
                    }.take(40)
                }
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 360.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(filteredReciters, key = { it.id }) { reciter ->
                        val moshaf = reciter.moshafList.firstOrNull() ?: return@items
                        AnisCard(
                            onClick = {
                                showReciterSheet = false
                                app.audioManager.playSurah(reciter, moshaf, currentSurahNum, 0L)
                            },
                            contentPadding = PaddingValues(12.dp)
                        ) {
                            Text(reciter.name, fontWeight = FontWeight.Bold)
                            Text(
                                text = stringResource(R.string.listen_moshaf_surahs, moshaf.name, moshaf.availableSurahs.size),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }

    // Add Surah to Queue Sheet
    if (showAddSurahSheet) {
        ModalBottomSheet(onDismissRequest = { showAddSurahSheet = false }) {
            var surahQuery by remember { mutableStateOf("") }
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(stringResource(R.string.ambient_add_surah_title), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                OutlinedTextField(
                    value = surahQuery,
                    onValueChange = { surahQuery = it },
                    placeholder = { Text(stringResource(R.string.ambient_search_surah_hint)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp)
                )
                val surahs = remember(surahQuery) {
                    QuranMetadata.surahs.filter {
                        surahQuery.isBlank() || it.arabicName.contains(surahQuery.trim()) || it.number.toString() == surahQuery.trim()
                    }
                }
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 360.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    items(surahs, key = { it.number }) { s ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable {
                                    app.audioManager.addSurahToQueue(s.number)
                                    showAddSurahSheet = false
                                }
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(stringResource(R.string.listen_surah_numbered, s.number, s.arabicName), fontWeight = FontWeight.SemiBold)
                            Icon(Icons.Rounded.Add, contentDescription = stringResource(R.string.action_add), tint = tokens.gold)
                        }
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }

    // Listening Settings Bottom Sheet
    if (showAmbiencePanel) {
        ModalBottomSheet(onDismissRequest = { showAmbiencePanel = false }) {
            AmbientQuickPanel(
                state = ambientState,
                onToggleSound = { app.ambientSoundManager.toggleSound(it) },
                onRecitationVolume = { app.audioManager.setQuranVolume(it) },
                onAmbienceVolume = { level ->
                    ambientState.channels.values.filter { it.isPlaying }.forEach { ch ->
                        app.ambientSoundManager.setChannelVolume(ch.id, level)
                    }
                },
                modifier = Modifier.padding(start = 20.dp, end = 20.dp, bottom = 20.dp)
            )
        }
    }

    if (showSettingsSheet) {
        ModalBottomSheet(onDismissRequest = { showSettingsSheet = false }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(stringResource(R.string.ambient_settings_title), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(stringResource(R.string.ambient_animated_bg), fontWeight = FontWeight.SemiBold)
                        Text(stringResource(R.string.ambient_animated_bg_body), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Switch(
                        checked = ambientState.animatedBackdropEnabled,
                        onCheckedChange = { app.ambientSoundManager.toggleAnimatedBackdrop() }
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(stringResource(R.string.cd_sleep_timer), fontWeight = FontWeight.SemiBold)
                        Text(stringResource(R.string.ambient_sleep_body), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Icon(Icons.Rounded.Timer, contentDescription = null, tint = tokens.gold)
                }

                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(null to stringResource(R.string.action_cancel), 15 to stringResource(R.string.player_min_15), 30 to stringResource(R.string.player_min_30), 60 to stringResource(R.string.player_min_60), -1 to stringResource(R.string.player_end_of_surah)).forEach { (min, label) ->
                        val rem = audioState.sleepTimerRemainingSec
                        val active = when (min) {
                            null -> rem == null
                            -1 -> rem == -1
                            15 -> rem != null && rem in 1..900
                            30 -> rem != null && rem in 901..1800
                            else -> rem != null && rem > 1800
                        }
                        FilterChip(
                            selected = active,
                            onClick = { app.audioManager.setSleepTimerMinutes(min) },
                            label = { Text(label) }
                        )
                    }
                }

                FilledTonalButton(
                    onClick = { app.ambientSoundManager.downloadAllAmbientSounds() },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Rounded.CloudDownload, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(stringResource(R.string.ambient_download_all_sounds))
                }

                OutlinedButton(
                    onClick = {
                        showSettingsSheet = false
                        onOpenSettings()
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(stringResource(R.string.ambient_all_settings))
                }
                Spacer(modifier = Modifier.height(18.dp))
            }
        }
    }

    // Save Custom Preset Dialog
    ambientDetails?.let { id ->
        AlertDialog(
            onDismissRequest = { ambientDetails = null },
            title = { Text(id.displayTitle()) },
            text = {
                AmbientSoundCard(ambientState.channels.getValue(id),
                    onTogglePlay = { app.ambientSoundManager.toggleSound(id) },
                    onDownloadClick = { app.ambientSoundManager.downloadAmbientSound(id) },
                    onDeleteDownload = { app.ambientSoundManager.deleteOfflineAmbientSound(id) })
            },
            confirmButton = { TextButton(onClick = { ambientDetails = null }) { Text(stringResource(R.string.action_done)) } }
        )
    }

    if (showSavePresetDialog) {
        AlertDialog(
            onDismissRequest = { showSavePresetDialog = false },
            title = { Text(stringResource(R.string.ambient_save_mix_title)) },
            text = {
                OutlinedTextField(
                    value = presetNameInput,
                    onValueChange = { presetNameInput = it },
                    label = { Text(stringResource(R.string.ambient_mix_name)) },
                    placeholder = { Text(stringResource(R.string.listen_preset_hint)) },
                    singleLine = true
                )
            },
            confirmButton = {
                Button(onClick = {
                    app.ambientSoundManager.saveCurrentAsPreset(presetNameInput)
                    showSavePresetDialog = false
                }) {
                    Text(stringResource(R.string.action_save))
                }
            },
            dismissButton = {
                TextButton(onClick = { showSavePresetDialog = false }) { Text(stringResource(R.string.action_cancel)) }
            }
        )
    }

    // Save Personal Playlist Dialog
    if (showSavePlaylistDialog) {
        AlertDialog(
            onDismissRequest = { showSavePlaylistDialog = false },
            title = { Text(stringResource(R.string.ambient_save_playlist_title)) },
            text = {
                OutlinedTextField(
                    value = playlistNameInput,
                    onValueChange = { playlistNameInput = it },
                    label = { Text(stringResource(R.string.ambient_playlist_name)) },
                    placeholder = { Text(stringResource(R.string.listen_playlist_hint)) },
                    singleLine = true
                )
            },
            confirmButton = {
                Button(onClick = {
                    app.audioManager.saveCurrentQueueAsPlaylist(playlistNameInput)
                    showSavePlaylistDialog = false
                }) {
                    Text(stringResource(R.string.action_save))
                }
            },
            dismissButton = {
                TextButton(onClick = { showSavePlaylistDialog = false }) { Text(stringResource(R.string.action_cancel)) }
            }
        )
    }

}
