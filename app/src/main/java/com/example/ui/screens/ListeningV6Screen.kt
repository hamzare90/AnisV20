package com.example.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.List
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material.icons.rounded.Waves
import androidx.compose.material.icons.rounded.Air
import androidx.compose.material.icons.rounded.LocalFireDepartment
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.CloudDownload
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.components.AmbientQuickPanel
import com.example.AnisApplication
import com.example.R
import com.example.ui.components.AniseDigits
import com.example.data.local.QuranMetadata
import com.example.ui.theme.AmiriFamily
import com.example.ui.theme.MihrabOctagon
import com.example.ui.theme.PlexFamily
import com.example.ui.viewmodel.MainViewModel

/**
 * Full-bleed listening player, built to the approved v6 brief: art behind everything, a nine-stop
 * scrim drawn in code, the bottom cluster anchored to the bottom edge.
 */
private val ScrimColor = Color(0xFF040E0B)

/** Scene writes are one-shot preference updates, so they do not need the screen's lifecycle. */
private val sceneWriteScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
private val Gold = Color(0xFFC8A85A)
/** Anis 3.0 purple, used for the playhead and its progress fill. */
private val PlayPurple = Color(0xFF9B7BFF)
private val GoldLight = Color(0xFFE3CB92)
private val Cream = Color(0xFFF7F1E4)
private val KnobColor = Color(0xFFFBF6EA)

/** Standard juz start ayahs (surah to ayah), used to place the boundary ticks on the surah track. */
private val JuzStartAyahs: List<Pair<Int, Int>> = listOf(
    1 to 1, 2 to 142, 2 to 253, 3 to 93, 4 to 24, 4 to 148, 5 to 82, 6 to 111, 7 to 88, 8 to 41,
    9 to 93, 11 to 6, 12 to 53, 15 to 1, 17 to 1, 18 to 75, 21 to 1, 23 to 1, 25 to 21, 27 to 56,
    29 to 46, 33 to 31, 36 to 28, 39 to 32, 41 to 47, 46 to 1, 51 to 31, 58 to 1, 67 to 1, 78 to 1
)

/** The six graded scenes; the choice is stored in preferences and crossfaded in. */
enum class ListeningScene(
    val id: String,
    val labelRes: Int,
    val icon: androidx.compose.ui.graphics.vector.ImageVector,
    val artRes: Int
) {
    RAIN("rain", R.string.scene_rain, Icons.Rounded.WaterDrop, R.drawable.scene_rain),
    SEA("sea", R.string.scene_sea, Icons.Rounded.Waves, R.drawable.scene_sea),
    MOUNTAINS("mountains", R.string.scene_mountains, Icons.Rounded.Air, R.drawable.scene_mountains),
    CLOUDS("clouds", R.string.scene_clouds, Icons.Rounded.Air, R.drawable.scene_clouds),
    DESERT("desert", R.string.scene_desert, Icons.Rounded.LocalFireDepartment, R.drawable.scene_desert),
    NIGHT("night", R.string.scene_night, Icons.Rounded.DarkMode, R.drawable.scene_night);

    companion object {
        fun fromId(id: String?): ListeningScene = entries.firstOrNull { it.id == id } ?: MOUNTAINS
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ListeningV6Screen(
    app: AnisApplication,
    mainVm: MainViewModel,
    onOpenReader: (surah: Int, ayah: Int) -> Unit,
    onOpenReciters: () -> Unit,
    onOpenSettings: () -> Unit,
    onShareSurah: (surahNumber: Int, surahName: String) -> Unit,
    onOpenFullPlayer: () -> Unit = {},
    onOpenAmbient: () -> Unit = {}
) {
    val context = LocalContext.current
    val audioState by mainVm.audioState.collectAsStateWithLifecycle()
    val configuration = LocalConfiguration.current
    val compactHeight = configuration.screenHeightDp < 720
    val landscape = configuration.screenWidthDp > configuration.screenHeightDp

    var showQueue by remember { mutableStateOf(false) }
    var showOverflow by remember { mutableStateOf(false) }
    var showSleep by remember { mutableStateOf(false) }
    var isFavourite by remember { mutableStateOf(false) }
    var showScenes by remember { mutableStateOf(false) }
    val settings by mainVm.settings.collectAsStateWithLifecycle()
    val scene = ListeningScene.fromId(settings.listeningScene)

    val track = audioState.currentTrack
    val surahInfo = track?.let { QuranMetadata.getSurah(it.surahNumber) }
    val scope = rememberCoroutineScope()
    val favouriteSurahs by mainVm.favoriteSurahs.collectAsStateWithLifecycle()
    // The star reflects the saved surahs and writes through, so it survives leaving the screen.
    LaunchedEffect(track?.surahNumber, favouriteSurahs) {
        val number = track?.surahNumber
        isFavourite = number != null && favouriteSurahs.any { it.surahNumber == number }
    }
    fun downloadCurrent() {
        val t = track ?: return
        if (t.isRadio) return
        val reciter = mainVm.recitersPreview.value.firstOrNull { it.id == t.reciterId } ?: return
        val moshaf = reciter.moshafList.firstOrNull { it.id == t.moshafId }
            ?: reciter.moshafList.firstOrNull() ?: return
        app.downloadManager.enqueueSurahDownload(reciter, moshaf, t.surahNumber, settings.downloadQuality)
    }

    fun toggleFavourite() {
        val number = track?.surahNumber ?: return
        val target = !isFavourite
        isFavourite = target
        scope.launch { app.libraryRepo.toggleFavoriteSurah(number, target) }
    }
    val durationMs = audioState.durationMs.coerceAtLeast(1L)
    val positionMs = audioState.positionMs.coerceIn(0L, durationMs)

    val juzTicks = remember(track?.surahNumber, audioState.activeAyahTimings, durationMs) {
        if (track == null) emptyList() else {
            JuzStartAyahs.filter { it.first == track.surahNumber && it.second > 1 }.mapNotNull { (_, ayah) ->
                audioState.activeAyahTimings.firstOrNull { it.ayah == ayah }?.startTimeMs
            }.filter { it in 0..durationMs }.map { it.toFloat() / durationMs.toFloat() }
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize().testTag("listening_v6")) {
        val clusterHeight = if (landscape) 0.dp else 279.dp

        androidx.compose.animation.Crossfade(
            targetState = scene,
            animationSpec = androidx.compose.animation.core.tween(400),
            modifier = Modifier.fillMaxSize()
        ) { activeScene ->
            Image(
                painter = painterResource(id = activeScene.artRes),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }

        // The scrim is code, not art: nine stops so it stretches to any height.
        Canvas(modifier = Modifier.fillMaxSize()) {
            val h = size.height
            val stops = listOf(
                0.00f to 0.50f, 0.18f to 0.16f, 0.38f to 0.10f, 0.50f to 0.26f, 0.58f to 0.48f,
                0.66f to 0.68f, 0.74f to 0.82f, 0.84f to 0.89f, 1.00f to 0.93f
            )
            drawRect(
                brush = Brush.verticalGradient(
                    colorStops = stops.map { (at, alpha) -> at to ScrimColor.copy(alpha = alpha) }.toTypedArray(),
                    startY = 0f,
                    endY = h
                ),
                size = size
            )
        }

        // Top cluster: handle, queue pill, gear.
        Column(modifier = Modifier.align(Alignment.TopCenter).fillMaxWidth()) {
            if (!landscape) {
                Box(
                    modifier = Modifier
                        .padding(top = 8.dp)
                        .align(Alignment.CenterHorizontally)
                        .size(width = 36.dp, height = 4.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(Color.White.copy(alpha = 0.40f))
                )
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 20.dp, end = 20.dp, top = if (landscape) 12.dp else 50.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    GlassPill(
                        label = stringResource(scene.labelRes),
                        icon = scene.icon,
                        gold = true,
                        onClick = { showScenes = true },
                        tag = "listen_v6_scene_pill"
                    )
                    // Visible entry to the ambience player and mixer.
                    GlassPill(
                        label = stringResource(R.string.mixer_title),
                        icon = Icons.Rounded.Tune,
                        gold = false,
                        onClick = onOpenAmbient,
                        tag = "listen_v6_open_ambient"
                    )
                }
                GlassCircleButton(onClick = onOpenSettings, tag = "listen_v6_settings") {
                    Icon(Icons.Rounded.Settings, contentDescription = stringResource(R.string.listen_v6_settings_cd), tint = Color.White, modifier = Modifier.size(20.dp))
                }
            }
            // Ambience panel: the five sounds and the two volumes, driving the existing mixer.
            val ambientMixer by mainVm.ambientState.collectAsStateWithLifecycle()
            AmbientQuickPanel(
                state = ambientMixer,
                onToggleSound = { app.ambientSoundManager.toggleSound(it) },
                onRecitationVolume = { app.audioManager.setQuranVolume(it) },
                onAmbienceVolume = { level ->
                    ambientMixer.channels.values.filter { it.isPlaying }.forEach { ch ->
                        app.ambientSoundManager.setChannelVolume(ch.id, level)
                    }
                },
                modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 10.dp)
            )
        }

        if (landscape) {
            // Landscape: title block on the start side, controls stacked on the end side.
            Row(
                modifier = Modifier.fillMaxSize().padding(horizontal = 24.dp, vertical = 72.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Box(modifier = Modifier.weight(0.44f)) {
                    TitleBlock(
                        surahName = surahInfo?.arabicName.orEmpty(),
                        reciterName = track?.subtitle.orEmpty(),
                        verseLine = verseLine(audioState.activeAyahNumber, surahInfo?.ayahCount ?: 0),
                        isFavourite = isFavourite,
                        onToggleFavourite = { toggleFavourite() },
                        onOpenFullPlayer = onOpenFullPlayer,
                        compact = true
                    )
                }
                Column(modifier = Modifier.weight(0.52f)) {
                    TransportRow(audioState, app)
                    Spacer(Modifier.height(20.dp))
                    ProgressBlock(positionMs, durationMs, juzTicks) { app.audioManager.seekTo(it) }
                    Spacer(Modifier.height(20.dp))
                    ActionRow(
                        isFavourite = isFavourite,
                        onToggleFavourite = { toggleFavourite() },
                        onDownload = { downloadCurrent() },
                        onQueue = { showQueue = true },
                        onShare = { onShareSurah(track?.surahNumber ?: 1, surahInfo?.arabicName.orEmpty()) }
                    )
                }
            }
        } else {
            // Portrait: the whole cluster is anchored to the bottom edge.
            Column(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .padding(bottom = 132.dp)
                    .height(clusterHeight)
                    .padding(horizontal = 20.dp)
            ) {
                Spacer(Modifier.weight(1f))
                TitleBlock(
                    surahName = surahInfo?.arabicName.orEmpty(),
                    reciterName = track?.subtitle.orEmpty(),
                    verseLine = verseLine(audioState.activeAyahNumber, surahInfo?.ayahCount ?: 0),
                    isFavourite = isFavourite,
                    onToggleFavourite = { toggleFavourite() },
                    onOpenFullPlayer = onOpenFullPlayer,
                    compact = compactHeight
                )
                Spacer(Modifier.height(12.dp))
                Hairline()
                Spacer(Modifier.height(6.dp))
                TransportRow(audioState, app, onOverflow = { showOverflow = true })
                Spacer(Modifier.height(18.dp))
                ProgressBlock(positionMs, durationMs, juzTicks) { app.audioManager.seekTo(it) }
                Spacer(Modifier.height(10.dp))
                Hairline()
                Spacer(Modifier.height(14.dp))
                ActionRow(
                    isFavourite = isFavourite,
                    onToggleFavourite = { toggleFavourite() },
                    onDownload = { downloadCurrent() },
                    onQueue = { showQueue = true },
                    onShare = { onShareSurah(track?.surahNumber ?: 1, surahInfo?.arabicName.orEmpty()) }
                )
            }
        }

        DropdownMenu(expanded = showOverflow, onDismissRequest = { showOverflow = false }) {
            DropdownMenuItem(
                text = { Text(stringResource(R.string.listen_v6_speed, formatSpeed(audioState.playbackSpeed))) },
                onClick = {
                    showOverflow = false
                    val next = when (audioState.playbackSpeed) {
                        0.75f -> 1f
                        1f -> 1.25f
                        1.25f -> 1.5f
                        1.5f -> 2f
                        else -> 0.75f
                    }
                    app.audioManager.setPlaybackSpeed(next)
                }
            )
            DropdownMenuItem(
                text = { Text(stringResource(R.string.listen_v6_reciters)) },
                onClick = { showOverflow = false; onOpenReciters() }
            )
            DropdownMenuItem(
                text = { Text(stringResource(R.string.listen_v6_action_tafsir)) },
                onClick = {
                    showOverflow = false
                    onOpenReader(track?.surahNumber ?: 1, audioState.activeAyahNumber ?: 1)
                }
            )
            DropdownMenuItem(
                text = { Text(stringResource(R.string.listen_v6_action_repeat)) },
                onClick = {
                    showOverflow = false
                    app.audioManager.cycleRepeatSetting()
                }
            )
            DropdownMenuItem(
                text = { Text(stringResource(R.string.listen_v6_sleep)) },
                onClick = { showOverflow = false; showSleep = true }
            )
            DropdownMenuItem(
                text = { Text(stringResource(R.string.listen_v6_queue)) },
                onClick = { showOverflow = false; showQueue = true }
            )
        }

        if (showSleep) {
            ModalBottomSheet(onDismissRequest = { showSleep = false }, sheetState = rememberModalBottomSheetState()) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text(stringResource(R.string.listen_v6_sleep), fontFamily = PlexFamily, fontSize = 16.sp, color = Cream)
                    listOf(15, 30, 60).forEach { minutes ->
                        DropdownMenuItem(
                            text = { Text(stringResource(R.string.listen_v6_minutes, AniseDigits("$minutes"))) },
                            onClick = { app.audioManager.setSleepTimerMinutes(minutes); showSleep = false }
                        )
                    }
                    DropdownMenuItem(
                        text = { Text(stringResource(R.string.listen_v6_sleep_off)) },
                        onClick = { app.audioManager.setSleepTimerMinutes(null); showSleep = false }
                    )
                }
            }
        }

        if (showScenes) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clickable(
                        interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() },
                        indication = null
                    ) { showScenes = false }
            )
            Column(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .padding(start = 12.dp, end = 12.dp, bottom = 116.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .background(Color(0xFF0B1E18).copy(alpha = 0.97f))
                    .border(1.dp, Cream.copy(alpha = 0.12f), RoundedCornerShape(24.dp))
                    .padding(14.dp)
                    .testTag("scene_panel")
            ) {
                Text(
                    text = stringResource(R.string.scene_picker_title),
                    fontFamily = PlexFamily,
                    fontSize = 15.sp,
                    color = Cream,
                    modifier = Modifier.padding(start = 4.dp, bottom = 10.dp)
                )
                ListeningScene.entries.chunked(3).forEach { row ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        row.forEach { option ->
                            val selected = option == scene
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(14.dp))
                                    .clickable {
                                        showScenes = false
                                        sceneWriteScope.launch {
                                            app.preferencesRepo.updateListeningScene(option.id)
                                        }
                                    }
                                    .testTag("scene_${option.id}")
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(84.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .border(
                                            if (selected) 1.5.dp else 1.dp,
                                            if (selected) Gold else Color.White.copy(alpha = 0.14f),
                                            RoundedCornerShape(14.dp)
                                        )
                                ) {
                                    Image(
                                        painter = painterResource(id = option.artRes),
                                        contentDescription = null,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                    if (selected) {
                                        Box(
                                            modifier = Modifier
                                                .align(Alignment.TopEnd)
                                                .padding(5.dp)
                                                .size(18.dp)
                                                .clip(CircleShape)
                                                .background(Gold),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                Icons.Rounded.CheckCircle,
                                                contentDescription = null,
                                                tint = Color(0xFF08251C),
                                                modifier = Modifier.size(13.dp)
                                            )
                                        }
                                    }
                                }
                                Row(
                                    modifier = Modifier.padding(top = 6.dp, start = 2.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        option.icon,
                                        contentDescription = null,
                                        tint = if (selected) Gold else Color.White.copy(alpha = 0.8f),
                                        modifier = Modifier.size(13.dp)
                                    )
                                    Spacer(Modifier.width(4.dp))
                                    Text(
                                        text = stringResource(option.labelRes),
                                        fontFamily = PlexFamily,
                                        fontSize = 11.sp,
                                        color = if (selected) Cream else Color.White.copy(alpha = 0.8f),
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                        repeat(3 - row.size) { Spacer(Modifier.weight(1f)) }
                    }
                    Spacer(Modifier.height(10.dp))
                }
                Text(
                    text = stringResource(R.string.scene_picker_footer),
                    fontFamily = PlexFamily,
                    fontSize = 10.sp,
                    color = Color.White.copy(alpha = 0.5f),
                    modifier = Modifier.padding(horizontal = 4.dp)
                )
            }
        }

        if (showQueue) {
            ModalBottomSheet(onDismissRequest = { showQueue = false }, sheetState = rememberModalBottomSheetState()) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text(
                        text = stringResource(R.string.listen_queue, audioState.queue.size),
                        fontFamily = PlexFamily,
                        fontSize = 16.sp,
                        color = Cream
                    )
                    audioState.queue.forEachIndexed { index, item ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .clickable {
                                    app.audioManager.playTracksQueue(audioState.queue, index)
                                    showQueue = false
                                },
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = stringResource(R.string.listen_surah_numbered, index + 1, item.title),
                                fontFamily = PlexFamily,
                                fontSize = 14.sp,
                                color = Cream,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun verseLine(activeAyah: Int?, ayahCount: Int): String =
    if (activeAyah == null || ayahCount == 0) "" else "$activeAyah / $ayahCount"

@Composable
private fun Hairline() {
    Box(modifier = Modifier.fillMaxWidth().height(1.dp).background(Color.White.copy(alpha = 0.08f)))
}

@Composable
private fun GlassPill(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    gold: Boolean,
    onClick: () -> Unit,
    tag: String
) {
    Row(
        modifier = Modifier
            .height(44.dp)
            .clip(RoundedCornerShape(999.dp))
            .background(Color.White.copy(alpha = 0.09f))
            .border(1.dp, Color.White.copy(alpha = 0.20f), RoundedCornerShape(999.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 18.dp)
            .testTag(tag),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Icon(icon, contentDescription = null, tint = if (gold) Gold else Color.White, modifier = Modifier.size(16.dp))
        Text(
            text = label,
            fontFamily = PlexFamily,
            fontSize = 13.sp,
            color = if (gold) Gold else Color.White.copy(alpha = 0.96f),
            maxLines = 1
        )
    }
}

@Composable
private fun GlassCircleButton(onClick: () -> Unit, tag: String, content: @Composable () -> Unit) {
    Box(
        modifier = Modifier
            .size(44.dp)
            .clip(CircleShape)
            .background(Color.White.copy(alpha = 0.09f))
            .border(1.dp, Color.White.copy(alpha = 0.20f), CircleShape)
            .clickable(onClick = onClick)
            .testTag(tag),
        contentAlignment = Alignment.Center
    ) { content() }
}

@Composable
private fun TitleBlock(
    surahName: String,
    reciterName: String,
    verseLine: String,
    isFavourite: Boolean,
    onToggleFavourite: () -> Unit,
    compact: Boolean,
    onOpenFullPlayer: () -> Unit = {}
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Avatar()
        Spacer(Modifier.width(13.dp))
        Column(
            modifier = Modifier
                .weight(1f)
                .clip(RoundedCornerShape(12.dp))
                .clickable(onClick = onOpenFullPlayer)
                .testTag("listen_v6_open_full_player")
        ) {
            Text(
                text = surahName,
                fontFamily = AmiriFamily,
                fontSize = if (compact) 26.sp else 30.sp,
                lineHeight = (if (compact) 26 else 30).sp,
                color = Cream,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = reciterName,
                fontFamily = PlexFamily,
                fontSize = if (compact) 14.sp else 15.sp,
                color = Color.White.copy(alpha = 0.72f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (verseLine.isNotEmpty() && !compact) {
                Spacer(Modifier.height(3.dp))
                Text(
                    text = stringResource(R.string.listen_v6_verse, verseLine),
                    fontFamily = PlexFamily,
                    fontSize = 12.sp,
                    color = Color.White.copy(alpha = 0.52f),
                    maxLines = 1
                )
            }
        }
        Spacer(Modifier.width(8.dp))
        Box(
            modifier = Modifier
                .size(48.dp)
                .clickable(onClick = onToggleFavourite)
                .testTag("listen_v6_favourite"),
            contentAlignment = Alignment.Center
        ) {
            StarGlyph(
                filled = isFavourite,
                description = stringResource(R.string.listen_v6_favourite_cd)
            )
        }
    }
}

/** Five-point star: 1.5 dp stroke when off, solid when saved (brief §2, title block). */
@Composable
private fun StarGlyph(filled: Boolean, description: String) {
    Canvas(
        modifier = Modifier
            .size(24.dp)
            .semantics { contentDescription = description }
    ) {
        val c = center
        val outer = size.minDimension / 2f - 1.dp.toPx()
        val inner = outer * 0.42f
        val path = androidx.compose.ui.graphics.Path()
        for (i in 0 until 10) {
            val radius = if (i % 2 == 0) outer else inner
            val angle = Math.toRadians((-90 + i * 36).toDouble())
            val point = Offset(
                c.x + (radius * Math.cos(angle)).toFloat(),
                c.y + (radius * Math.sin(angle)).toFloat()
            )
            if (i == 0) path.moveTo(point.x, point.y) else path.lineTo(point.x, point.y)
        }
        path.close()
        if (filled) {
            drawPath(path, Cream.copy(alpha = 0.92f))
        } else {
            drawPath(path, Cream.copy(alpha = 0.92f), style = Stroke(1.5.dp.toPx()))
        }
    }
}

@Composable
private fun Avatar() {
    Box(contentAlignment = Alignment.Center) {
        Box(
            modifier = Modifier
                .size(64.dp)
                .clip(CircleShape)
                .border(1.5.dp, Gold.copy(alpha = 0.78f), CircleShape)
        )
        Box(
            modifier = Modifier
                .size(56.dp)
                .clip(CircleShape)
                .background(
                    Brush.radialGradient(
                        colors = listOf(Color(0xFF2C7A64), Color(0xFF0A2620)),
                        center = Offset(0.38f, 0.22f),
                        radius = 0.72f * 56f
                    )
                )
                .border(1.dp, Gold.copy(alpha = 0.60f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.size(56.dp)) {
                val pitch = 13.dp.toPx()
                val tile = Gold.copy(alpha = 0.26f)
                var x = -size.width
                while (x < size.width * 2f) {
                    drawLine(tile, Offset(x, 0f), Offset(x + size.height, size.height), 0.55.dp.toPx())
                    drawLine(tile, Offset(x, size.height), Offset(x + size.height, 0f), 0.55.dp.toPx())
                    x += pitch
                }
                val c = center
                val r = 11.dp.toPx()
                // Eight-point star: two squares, the second rotated 45 degrees.
                for (rotation in listOf(0f, 45f)) {
                    val pts = (0 until 4).map { i ->
                        val a = Math.toRadians((rotation + i * 90).toDouble())
                        Offset(c.x + (r * Math.cos(a)).toFloat(), c.y + (r * Math.sin(a)).toFloat())
                    }
                    val path = androidx.compose.ui.graphics.Path().apply {
                        moveTo(pts[0].x, pts[0].y)
                        pts.drop(1).forEach { lineTo(it.x, it.y) }
                        close()
                    }
                    drawPath(path, GoldLight.copy(alpha = 0.50f), style = Stroke(0.75.dp.toPx()))
                }
                drawCircle(GoldLight.copy(alpha = 0.55f), radius = 2.2.dp.toPx(), center = c)
            }
        }
    }
}

@Composable
private fun TransportRow(
    audioState: com.example.audio.AudioPlayerState,
    app: AnisApplication,
    onOverflow: () -> Unit = {}
) {
    Row(
        modifier = Modifier.fillMaxWidth().height(48.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = stringResource(R.string.listen_v6_speed, formatSpeed(audioState.playbackSpeed)),
            fontFamily = PlexFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 14.sp,
            color = Color.White.copy(alpha = 0.92f),
            modifier = Modifier.padding(horizontal = 2.dp, vertical = 6.dp)
        )
        // In RTL the Row puts "previous" on the right, so the glyphs swap to keep
        // previous pointing right and next pointing left (brief §3).
        val rtlLayout = androidx.compose.ui.platform.LocalLayoutDirection.current == androidx.compose.ui.unit.LayoutDirection.Rtl
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(30.dp)) {
            TransportButton(onClick = { app.audioManager.skipToPrevious() }, cd = stringResource(R.string.listen_v6_prev_cd)) {
                Icon(
                    if (rtlLayout) Icons.Rounded.SkipNext else Icons.Rounded.SkipPrevious,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(30.dp)
                )
            }
            PlayPauseCircle(
                isPlaying = audioState.isPlaying,
                onClick = { app.audioManager.togglePlayPause() }
            )
            TransportButton(onClick = { app.audioManager.skipToNext() }, cd = stringResource(R.string.listen_v6_next_cd)) {
                Icon(
                    if (rtlLayout) Icons.Rounded.SkipPrevious else Icons.Rounded.SkipNext,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(30.dp)
                )
            }
        }
        Box(
            modifier = Modifier.size(48.dp).clickable(onClick = onOverflow).testTag("listen_v6_overflow"),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Rounded.MoreVert, contentDescription = stringResource(R.string.listen_v6_more_cd), tint = Color.White, modifier = Modifier.size(20.dp))
        }
    }
}

@Composable
private fun TransportButton(onClick: () -> Unit, cd: String, content: @Composable () -> Unit) {
    Box(modifier = Modifier.size(48.dp).clickable(onClick = onClick), contentAlignment = Alignment.Center) {
        content()
    }
}

@Composable
private fun PlayPauseCircle(isPlaying: Boolean, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .size(48.dp)
            .clip(CircleShape)
            .background(
                Brush.radialGradient(
                    colors = listOf(Color(0xFF309876).copy(alpha = 0.60f), Color(0xFF092820).copy(alpha = 0.96f)),
                    center = Offset(0.5f, 0.32f),
                    radius = 0.74f * 48f
                )
            )
            .border(1.dp, Gold.copy(alpha = 0.26f), CircleShape)
            .clickable(onClick = onClick)
            .testTag("listen_v6_play_pause"),
        contentAlignment = Alignment.Center
    ) {
        if (isPlaying) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                repeat(2) {
                    Box(
                        modifier = Modifier
                            .size(width = 8.5.dp, height = 30.dp)
                            .clip(RoundedCornerShape(2.5.dp))
                            .background(Color.White)
                    )
                }
            }
        } else {
            Icon(Icons.Rounded.PlayArrow, contentDescription = null, tint = Color.White, modifier = Modifier.size(26.dp))
        }
    }
}

@Composable
internal fun ProgressBlock(
    positionMs: Long,
    durationMs: Long,
    juzTicks: List<Float>,
    onSeek: (Long) -> Unit
) {
    var dragFraction by remember { mutableStateOf<Float?>(null) }
    val fraction = dragFraction ?: (positionMs.toFloat() / durationMs.toFloat()).coerceIn(0f, 1f)

    Column {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(24.dp)
                .pointerInput(durationMs) {
                    detectHorizontalDragGestures(
                        onDragStart = { offset -> dragFraction = (1f - offset.x / size.width).coerceIn(0f, 1f) },
                        onDragEnd = {
                            dragFraction?.let { onSeek((it * durationMs).toLong()) }
                            dragFraction = null
                        }
                    ) { change, _ ->
                        dragFraction = (1f - change.position.x / size.width).coerceIn(0f, 1f)
                    }
                }
                .testTag("listen_v6_progress")
        ) {
            val trackHeight = 3.dp.toPx()
            val top = (size.height - trackHeight) / 2f
            val w = size.width
            // RTL: the track fills from the start (right) edge.
            drawRoundRect(
                color = Color.White.copy(alpha = 0.14f),
                topLeft = Offset(0f, top),
                size = androidx.compose.ui.geometry.Size(w, trackHeight),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(trackHeight / 2f)
            )
            drawRoundRect(
                color = PlayPurple,
                topLeft = Offset(w * (1f - fraction), top),
                size = androidx.compose.ui.geometry.Size(w * fraction, trackHeight),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(trackHeight / 2f)
            )
            // Juz boundary ticks, computed from the real ayah timings.
            juzTicks.forEach { tick ->
                drawRoundRect(
                    color = Color.White.copy(alpha = 0.42f),
                    topLeft = Offset(w * (1f - tick) - 1.dp.toPx(), top - 3.dp.toPx()),
                    size = androidx.compose.ui.geometry.Size(2.dp.toPx(), 9.dp.toPx()),
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(1.dp.toPx())
                )
            }
            drawCircle(
                color = KnobColor,
                radius = 6.5.dp.toPx(),
                center = Offset(w * (1f - fraction), size.height / 2f)
            )
            drawCircle(
                color = PlayPurple.copy(alpha = 0.28f),
                radius = 9.5.dp.toPx(),
                center = Offset(w * (1f - fraction), size.height / 2f),
                style = Stroke(3.dp.toPx())
            )
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(
                text = formatTime(positionMs),
                fontFamily = PlexFamily,
                fontSize = 13.sp,
                color = Color.White.copy(alpha = 0.92f)
            )
            Text(
                text = formatTime(durationMs),
                fontFamily = PlexFamily,
                fontSize = 13.sp,
                color = Color.White.copy(alpha = 0.92f)
            )
        }
    }
}

private fun formatSpeed(speed: Float): String =
    if (speed % 1f == 0f) speed.toInt().toString() else "%.1f".format(speed)

private fun formatTime(ms: Long): String {
    val totalSeconds = (ms / 1000).coerceAtLeast(0)
    val minutes = totalSeconds / 60
    val seconds = totalSeconds % 60
    return "%02d:%02d".format(minutes, seconds)
}

@Composable
private fun ActionRow(
    isFavourite: Boolean,
    onToggleFavourite: () -> Unit,
    onDownload: () -> Unit,
    onQueue: () -> Unit,
    onShare: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceEvenly
    ) {
        ActionItem(Icons.Rounded.List, stringResource(R.string.listen_v6_action_queue), onQueue, "listen_v6_queue")
        ActionItem(
            if (isFavourite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
            stringResource(R.string.nav_favourites),
            onToggleFavourite,
            "listen_v6_favourite"
        )
        ActionItem(Icons.Rounded.CloudDownload, stringResource(R.string.cd_save_offline), onDownload, "listen_v6_download")
        ActionItem(Icons.Rounded.Share, stringResource(R.string.listen_v6_action_share), onShare, "listen_v6_share")
    }
}

@Composable
private fun ActionItem(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    onClick: () -> Unit,
    tag: String
) {
    Column(
        modifier = Modifier
            .width(56.dp)
            .heightIn(min = 48.dp)
            .clickable(onClick = onClick)
            .testTag(tag),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(icon, contentDescription = label, tint = Color.White.copy(alpha = 0.94f), modifier = Modifier.size(24.dp))
        Spacer(Modifier.height(6.dp))
        Text(
            text = label,
            fontFamily = PlexFamily,
            fontSize = 10.sp,
            fontWeight = FontWeight.Medium,
            color = Color.White.copy(alpha = 0.58f),
            maxLines = 1,
            textAlign = TextAlign.Center
        )
    }
}
