package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.automirrored.rounded.QueueMusic
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Radio
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import com.example.data.local.QuranMetadata
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.AnisApplication
import com.example.R
import com.example.audio.AudioTrackInfo
import com.example.data.local.AzkarData
import com.example.data.model.RadioStation
import com.example.ui.components.AnisCard
import com.example.ui.components.AnisEmptyState
import com.example.ui.components.AnisIconBadge
import com.example.ui.components.AnisTopBar
import com.example.ui.components.anisFilterChipBorder
import com.example.ui.components.anisFilterChipColors
import com.example.ui.components.anisOutlinedFieldColors
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.AnisThemeTokens
import com.example.ui.viewmodel.MainViewModel
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import androidx.compose.ui.res.stringResource

@Composable
@OptIn(ExperimentalMaterial3Api::class)
fun LibraryScreen(
    app: AnisApplication,
    mainVm: MainViewModel,
    onOpenSurah: (Int, Int) -> Unit,
    onOpenReciter: (Int) -> Unit,
    onOpenAzkar: (String) -> Unit,
    onOpenDownloads: () -> Unit
) {
    val scope = rememberCoroutineScope()
    val settings by mainVm.settings.collectAsStateWithLifecycle()
    val favReciters by mainVm.favoriteReciters.collectAsStateWithLifecycle()
    val favSurahs by mainVm.favoriteSurahs.collectAsStateWithLifecycle()
    val savedAyahs by mainVm.savedAyahs.collectAsStateWithLifecycle()
    val favAzkar by mainVm.favoriteAzkar.collectAsStateWithLifecycle()
    val favRadios by mainVm.favoriteRadios.collectAsStateWithLifecycle()
    val downloads by mainVm.downloads.collectAsStateWithLifecycle()
    val context = androidx.compose.ui.platform.LocalContext.current
    var surahDurations by remember { mutableStateOf<Map<Int, Long>>(emptyMap()) }
    LaunchedEffect(downloads, settings.lastReciterId) {
        surahDurations = com.example.data.local.SurahDurationStore.measureDownloads(
            context, downloads, settings.lastReciterId
        )
    }
    val playlists by mainVm.playlists.collectAsStateWithLifecycle()
    val allTracks by mainVm.allPlaylistTracks.collectAsStateWithLifecycle()
    val tasbihLogs by mainVm.tasbihLogs.collectAsStateWithLifecycle()
    val recentActivities by mainVm.recentActivities.collectAsStateWithLifecycle()
    val recitersPreview by mainVm.recitersPreview.collectAsStateWithLifecycle()

    var selectedTab by rememberSaveable { mutableIntStateOf(0) }
    var showCreatePlaylistDialog by remember { mutableStateOf(false) }
    var newPlaylistName by remember { mutableStateOf("") }

    val tabs = listOf(stringResource(R.string.library_tab_all), stringResource(R.string.library_tab_surahs), stringResource(R.string.library_tab_reciters), stringResource(R.string.library_tab_azkar), stringResource(R.string.library_tab_playlists))
    var showFilterSheet by remember { mutableStateOf(false) }
    var query by rememberSaveable { mutableStateOf("") }

    val uiLocale = androidx.compose.ui.platform.LocalConfiguration.current.locales.get(0)
        ?: java.util.Locale.getDefault()
    val todayLabel = stringResource(R.string.lib_today)
    val bookmarkTag = stringResource(R.string.lib_tag_bookmark)
    val favTag = stringResource(R.string.lib_tag_favourite)
    val tokens = AnisThemeTokens.colors
    Column(modifier = Modifier.fillMaxSize()) {
        LibraryV9Header(
            subtitle = run {
                val surahs = QuranMetadata.surahs.size
                val surahLabel = when {
                    surahs == 1 -> stringResource(R.string.lib_count_surah_one)
                    surahs == 2 -> stringResource(R.string.lib_count_surah_two)
                    surahs in 3..10 -> stringResource(R.string.lib_count_surah_few, surahs)
                    else -> stringResource(R.string.lib_count_surah_many, surahs)
                }
                val reciters = recitersPreview.size
                val reciterLabel = when {
                    reciters == 0 -> stringResource(R.string.lib_count_reciter_none)
                    reciters == 1 -> stringResource(R.string.lib_count_reciter_one)
                    reciters == 2 -> stringResource(R.string.lib_count_reciter_two)
                    reciters in 3..10 -> stringResource(R.string.lib_count_reciter_few, reciters)
                    else -> stringResource(R.string.lib_count_reciter_many, reciters)
                }
                "$surahLabel · $reciterLabel"
            },
            downloads = downloads.count { it.status == "COMPLETED" },
            onFilter = { showFilterSheet = true },
            onDownloads = onOpenDownloads
        )

        val bottomPadding = com.example.ui.theme.LocalAnisBottomOverlayPadding.current
        LazyColumn(
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 16.dp + bottomPadding),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Weekly Worship Statistics & Resume Cards
            if (selectedTab == 0) {
                item {
                    val todayKey = remember { SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date()) }
                    val weekDays = remember(recentActivities, tasbihLogs, settings.khatmahPagesToday, settings.khatmahLastDate) {
                        val keyFmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
                        val labelFmt = SimpleDateFormat("E", uiLocale)
                        val activityDates = recentActivities.groupBy { keyFmt.format(Date(it.timestamp)) }
                        val tasbihDates = tasbihLogs.groupBy { keyFmt.format(Date(it.timestamp)) }
                        (6 downTo 0).map { daysAgo ->
                            val cal = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, -daysAgo) }
                            val key = keyFmt.format(cal.time)
                            val label = if (daysAgo == 0) todayLabel else labelFmt.format(cal.time)
                            val actCount = activityDates[key]?.size ?: 0
                            val tasCount = tasbihDates[key]?.size ?: 0
                            val qPages = if (key == todayKey && settings.khatmahLastDate == todayKey) settings.khatmahPagesToday else 0
                            Triple(label, actCount + tasCount + qPages, key)
                        }
                    }
                    val maxScore = weekDays.maxOfOrNull { it.second }?.coerceAtLeast(1) ?: 1
                    val activeDays = weekDays.count { it.second > 0 }
                    val totalTasbih = tasbihLogs.sumOf { it.count } + settings.tasbihCount
                    val pagesToday = if (settings.khatmahLastDate == todayKey) settings.khatmahPagesToday else 0
                    val azkarCompletedToday = if (settings.azkarProgressDate == todayKey) {
                        AzkarData.allItems.count { (settings.azkarProgressMap[it.id] ?: 0) >= it.repeatCount }
                    } else 0

                    AnisCard(
                        modifier = Modifier.testTag("library_weekly_stats_card"),
                        borderColor = AnisThemeTokens.colors.gold.copy(alpha = 0.4f)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                modifier = Modifier.weight(1f),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                AnisIconBadge(
                                    iconRes = R.drawable.ic_nav_library_filled,
                                    accentColor = tokens.gold,
                                    size = 42.dp
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text(stringResource(R.string.lib_stats_title), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                    Text(
                                        text = stringResource(R.string.lib_stats_body),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = AnisThemeTokens.colors.gold.copy(alpha = 0.16f)
                            ) {
                                Text(
                                    text = stringResource(R.string.lib_days_progress, activeDays),
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = AnisThemeTokens.colors.gold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(14.dp))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(88.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Bottom
                        ) {
                            weekDays.forEach { (label, score, _) ->
                                val barFraction = (score.toFloat() / maxScore.toFloat()).coerceIn(0.22f, 1f)
                                Column(
                                    modifier = Modifier.weight(1f),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Bottom
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .width(16.dp)
                                            .height(if (score == 0) 3.dp else (56f * barFraction).dp)
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(
                                                if (score > 0) AnisThemeTokens.colors.gold
                                                else MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)
                                            )
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(1.dp)
                                .background(MaterialTheme.colorScheme.outline.copy(alpha = 0.28f))
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            StatPill(stringResource(R.string.lib_stat_tasbih), "$totalTasbih", Modifier.weight(1f))
                            StatPill(stringResource(R.string.lib_stat_pages), "$pagesToday", Modifier.weight(1f))
                            StatPill(stringResource(R.string.lib_stat_azkar), "$azkarCompletedToday", Modifier.weight(1f))
                        }
                    }
                }
            }
            item { LibraryV9Search(query = query, onQueryChange = { query = it }) }
            item { LibraryV9Chips(tabs = tabs, selected = selectedTab, onSelect = { selectedTab = it }) }
            if (selectedTab == 0) {
                item {
                    AnisCard(
                        onClick = { onOpenSurah(settings.lastReadSurah, settings.lastReadAyah) },
                        borderColor = tokens.gold.copy(alpha = 0.42f)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            AnisIconBadge(
                                iconRes = R.drawable.ic_nav_quran_filled,
                                accentColor = tokens.gold,
                                size = 42.dp
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(stringResource(R.string.lib_last_read), style = MaterialTheme.typography.labelSmall, color = tokens.gold, fontWeight = FontWeight.Bold)
                                Text(stringResource(R.string.lib_surah_ayah, settings.lastReadSurahName, settings.lastReadAyah), fontWeight = FontWeight.Bold)
                            }
                            Text(stringResource(R.string.action_continue), color = MaterialTheme.colorScheme.secondary, fontWeight = FontWeight.Bold)
                        }
                    }
                }
                item {
                    AnisCard(onClick = { mainVm.resumeLastAudio() }) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            AnisIconBadge(
                                icon = Icons.Rounded.PlayArrow,
                                accentColor = tokens.gold,
                                size = 42.dp
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(stringResource(R.string.lib_last_listen_title), style = MaterialTheme.typography.labelSmall, color = tokens.gold, fontWeight = FontWeight.Bold)
                                Text(stringResource(R.string.lib_last_listen, settings.lastSurahName, settings.lastReciterName), fontWeight = FontWeight.Bold)
                            }
                            Text(stringResource(R.string.cd_play), color = MaterialTheme.colorScheme.secondary, fontWeight = FontWeight.Bold)
                        }
                    }
                }
                item {
                    LibraryV9SurahList(
                        query = query,
                        reciter = settings.lastReciterName,
                        onOpenSurah = { onOpenSurah(it, 1) },
                        durations = surahDurations
                    )
                }
            }


            // Favorite Reciters
            if (selectedTab == 0 || selectedTab == 2) {
                if (favReciters.isNotEmpty()) {
                    item { Text(stringResource(R.string.home_fav_reciters), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold) }
                    items(favReciters.size, key = { "rec_${favReciters[it].reciterId}" }) { idx ->
                        val rec = favReciters[idx]
                        AnisCard(onClick = { onOpenReciter(rec.reciterId) }, contentPadding = PaddingValues(14.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                AnisIconBadge(icon = Icons.Rounded.Mic, accentColor = tokens.gold, size = 40.dp)
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(rec.name, fontWeight = FontWeight.Bold)
                                    Text(stringResource(R.string.lib_moshaf_count, rec.moshafCount), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                    }
                } else if (selectedTab == 2) {
                    item {
                        AnisEmptyState(Icons.Rounded.Mic, stringResource(R.string.lib_empty_fav_reciters), stringResource(R.string.lib_empty_fav_reciters_body))
                    }
                }
            }

            // Favorite Surahs & Saved Ayahs
            if (selectedTab == 0 || selectedTab == 1) {
                if (favSurahs.isNotEmpty()) {
                    item { Text(stringResource(R.string.fav_surahs), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold) }
                    items(favSurahs.size, key = { "sur_${favSurahs[it].surahNumber}" }) { idx ->
                        val s = favSurahs[idx]
                        AnisCard(onClick = { onOpenSurah(s.surahNumber, 1) }, contentPadding = PaddingValues(14.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                AnisIconBadge(iconRes = R.drawable.ic_nav_quran_outlined, accentColor = tokens.gold, size = 40.dp)
                                Spacer(modifier = Modifier.width(12.dp))
                                Text(stringResource(R.string.lib_surah, s.arabicName), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
                if (savedAyahs.isNotEmpty()) {
                    item { Text(stringResource(R.string.lib_saved_ayahs), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold) }
                    items(savedAyahs.size, key = { "ay_${savedAyahs[it].key}" }) { idx ->
                        val ay = savedAyahs[idx]
                        AnisCard(onClick = { onOpenSurah(ay.surahNumber, ay.numberInSurah) }, contentPadding = PaddingValues(14.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(stringResource(R.string.lib_surah_ayah, ay.surahName, ay.numberInSurah), color = tokens.gold, fontWeight = FontWeight.Bold)
                                Text(
                                    text = buildString {
                                        if (ay.isBookmark) append(bookmarkTag)
                                        if (ay.isFavorite) append(favTag)
                                    },
                                    style = MaterialTheme.typography.labelSmall
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(ay.text, fontFamily = AmiriFontFamily, style = MaterialTheme.typography.titleMedium)
                        }
                    }
                } else if (selectedTab == 1 && favSurahs.isEmpty()) {
                    item {
                        AnisEmptyState(Icons.Rounded.Bookmark, stringResource(R.string.lib_empty_saved), stringResource(R.string.lib_empty_saved_body))
                    }
                }
            }

            // Favorite Azkar & Radios
            if (selectedTab == 0 || selectedTab == 3) {
                if (favAzkar.isNotEmpty()) {
                    item { Text(stringResource(R.string.fav_azkar), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold) }
                    items(favAzkar.size, key = { "zikr_${favAzkar[it].zikrId}" }) { idx ->
                        val z = favAzkar[idx]
                        AnisCard(onClick = { onOpenAzkar(z.categoryKey) }, contentPadding = PaddingValues(14.dp)) {
                            Text(z.text, fontFamily = AmiriFontFamily, style = MaterialTheme.typography.titleMedium)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(z.reference, style = MaterialTheme.typography.labelSmall, color = tokens.gold)
                        }
                    }
                }
                if (favRadios.isNotEmpty()) {
                    item { Text(stringResource(R.string.fav_radios), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold) }
                    items(favRadios.size, key = { "rad_${favRadios[it].radioId}" }) { idx ->
                        val rad = favRadios[idx]
                        AnisCard(
                            onClick = { app.audioManager.playRadio(RadioStation(rad.radioId, rad.name, rad.streamUrl)) },
                            contentPadding = PaddingValues(14.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                AnisIconBadge(icon = Icons.Rounded.Radio, accentColor = tokens.gold, size = 40.dp)
                                Spacer(modifier = Modifier.width(12.dp))
                                Text(rad.name, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                                Icon(Icons.Rounded.PlayArrow, contentDescription = stringResource(R.string.cd_play), tint = tokens.gold)
                            }
                        }
                    }
                } else if (selectedTab == 3 && favAzkar.isEmpty()) {
                    item {
                        AnisEmptyState(Icons.Rounded.Favorite, stringResource(R.string.lib_empty_fav_azkar), stringResource(R.string.lib_empty_fav_azkar_body))
                    }
                }
            }

            // Custom Playlists
            if (selectedTab == 0 || selectedTab == 4) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(stringResource(R.string.lib_playlists_title), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                        Button(onClick = { showCreatePlaylistDialog = true }, shape = RoundedCornerShape(14.dp)) {
                            Icon(Icons.Rounded.Add, contentDescription = null)
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(stringResource(R.string.lib_playlist_new))
                        }
                    }
                }
                if (playlists.isEmpty()) {
                    item {
                        AnisEmptyState(
                            icon = Icons.AutoMirrored.Rounded.QueueMusic,
                            title = stringResource(R.string.lib_playlists_empty),
                            subtitle = stringResource(R.string.lib_playlists_empty_body)
                        )
                    }
                } else {
                    items(playlists.size, key = { "pl_${playlists[it].id}" }) { idx ->
                        val pl = playlists[idx]
                        val tracks = allTracks.filter { it.playlistId == pl.id }
                        AnisCard(contentPadding = PaddingValues(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                AnisIconBadge(icon = Icons.AutoMirrored.Rounded.QueueMusic, accentColor = tokens.gold, size = 40.dp)
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(pl.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                    Text(stringResource(R.string.lib_playlist_tracks, tracks.size), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                if (tracks.isNotEmpty()) {
                                    IconButton(
                                        onClick = {
                                            val queue = tracks.map { t ->
                                                AudioTrackInfo(
                                                    title = app.getString(R.string.lib_surah, t.surahName),
                                                    subtitle = "${t.reciterName} • ${t.moshafName}",
                                                    reciterId = t.reciterId,
                                                    moshafId = t.moshafId,
                                                    surahNumber = t.surahNumber,
                                                    uri = t.audioUrl
                                                )
                                            }
                                            app.audioManager.playTracksQueue(queue, 0)
                                        },
                                        modifier = Modifier.minimumInteractiveComponentSize()
                                    ) {
                                        Icon(Icons.Rounded.PlayArrow, contentDescription = stringResource(R.string.cd_play_playlist), tint = MaterialTheme.colorScheme.secondary)
                                    }
                                }
                                IconButton(
                                    onClick = { scope.launch { app.libraryRepo.deletePlaylist(pl.id) } },
                                    modifier = Modifier.minimumInteractiveComponentSize()
                                ) {
                                    Icon(Icons.Rounded.Delete, contentDescription = stringResource(R.string.cd_delete_playlist))
                                }
                            }
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(24.dp)) }
        }
    }

    if (showFilterSheet) {
        ModalBottomSheet(onDismissRequest = { showFilterSheet = false }) {
            Column(modifier = Modifier.fillMaxWidth().padding(20.dp)) {
                Text(stringResource(R.string.lib_filter_title), style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(8.dp))
                tabs.forEachIndexed { index, label ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable {
                                selectedTab = index
                                showFilterSheet = false
                            }
                            .padding(vertical = 12.dp, horizontal = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(label, style = MaterialTheme.typography.titleMedium)
                        if (selectedTab == index) {
                            Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = AnisThemeTokens.colors.gold)
                        }
                    }
                }
            }
        }
    }

    if (showCreatePlaylistDialog) {
        AlertDialog(
            onDismissRequest = { showCreatePlaylistDialog = false },
            title = { Text(stringResource(R.string.lib_playlist_create_title)) },
            text = {
                OutlinedTextField(
                    value = newPlaylistName,
                    onValueChange = { newPlaylistName = it },
                    label = { Text(stringResource(R.string.lib_playlist_name_hint)) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = anisOutlinedFieldColors()
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    val name = newPlaylistName.trim()
                    if (name.isNotEmpty()) {
                        scope.launch { app.libraryRepo.createPlaylist(name) }
                    }
                    newPlaylistName = ""
                    showCreatePlaylistDialog = false
                }) {
                    Text(stringResource(R.string.action_create))
                }
            },
            dismissButton = {
                TextButton(onClick = { showCreatePlaylistDialog = false }) { Text(stringResource(R.string.action_cancel)) }
            }
        )
    }
}

@Composable
private fun StatPill(label: String, value: String, modifier: Modifier = Modifier) {
    val tokens = AnisThemeTokens.colors
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = tokens.glassFillTop,
        border = BorderStroke(0.8.dp, tokens.glassBorderBottom)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = tokens.gold
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1
            )
        }
    }
}
