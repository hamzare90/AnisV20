package com.example.ui.screens

import com.example.R

import androidx.compose.ui.res.stringResource

import com.example.ui.errorText

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.PlaylistAdd
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.AnisApplication
import com.example.data.local.QuranMetadata
import com.example.data.model.AudioQualityOption
import com.example.data.model.UiState
import com.example.ui.components.AnisCard
import com.example.ui.components.AnisEmptyState
import com.example.ui.components.AnisTopBar
import com.example.ui.components.anisFilterChipBorder
import com.example.ui.components.anisFilterChipColors
import com.example.ui.components.anisOutlinedFieldColors
import com.example.ui.theme.AnisThemeTokens
import com.example.ui.viewmodel.MainViewModel
import com.example.ui.viewmodel.RecitersViewModel
import kotlinx.coroutines.launch

@Composable
fun RecitersScreen(
    app: AnisApplication,
    mainVm: MainViewModel,
    recitersVm: RecitersViewModel,
    onBack: () -> Unit,
    onOpenReciter: (Int) -> Unit
) {
    val recitersState by recitersVm.recitersState.collectAsStateWithLifecycle()
    val searchQuery by recitersVm.searchQuery.collectAsStateWithLifecycle()
    val riwayahFilter by recitersVm.selectedRiwayahFilter.collectAsStateWithLifecycle()
    val favoriteReciters by mainVm.favoriteReciters.collectAsStateWithLifecycle()
    val favIds = favoriteReciters.map { it.reciterId }.toSet()
    val scope = rememberCoroutineScope()

    val riwayahOptions = listOf(stringResource(R.string.action_all), stringResource(R.string.riwayah_hafs), stringResource(R.string.riwayah_warsh), stringResource(R.string.riwayah_qalun), stringResource(R.string.riwayah_mujawwad), stringResource(R.string.riwayah_muallim))

    val tokens = AnisThemeTokens.colors
    Column(modifier = Modifier.fillMaxSize()) {
        AnisTopBar(
            title = stringResource(R.string.reciters_title),
            subtitle = stringResource(R.string.reciters_subtitle),
            onBack = onBack,
            actions = {
                IconButton(
                    onClick = { recitersVm.loadReciters(forceRefresh = true) },
                    modifier = Modifier.minimumInteractiveComponentSize()
                ) {
                    Icon(Icons.Rounded.Refresh, contentDescription = stringResource(R.string.cd_refresh_list), tint = tokens.gold)
                }
            }
        )

        OutlinedTextField(
            value = searchQuery,
            onValueChange = { recitersVm.updateSearch(it) },
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .testTag("reciters_search_input"),
            placeholder = { Text(stringResource(R.string.reciters_search_hint)) },
            leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = tokens.gold) },
            trailingIcon = {
                if (searchQuery.isNotEmpty()) {
                    IconButton(
                        onClick = { recitersVm.updateSearch("") },
                        modifier = Modifier.minimumInteractiveComponentSize()
                    ) {
                        Icon(Icons.Rounded.Clear, contentDescription = stringResource(R.string.cd_clear))
                    }
                }
            },
            singleLine = true,
            shape = RoundedCornerShape(18.dp),
            colors = anisOutlinedFieldColors()
        )

        Spacer(modifier = Modifier.height(8.dp))

        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(riwayahOptions) { r ->
                val selected = riwayahFilter == r
                FilterChip(
                    selected = selected,
                    onClick = { recitersVm.updateRiwayahFilter(r) },
                    label = { Text(r) },
                    colors = anisFilterChipColors(),
                    border = anisFilterChipBorder(selected)
                )
            }
        }

        when (val state = recitersState) {
            is UiState.Loading -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = AnisThemeTokens.colors.gold)
                }
            }

            is UiState.Error -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    AnisEmptyState(
                        icon = Icons.Rounded.Mic,
                        title = stringResource(R.string.reciters_load_failed),
                        subtitle = errorText(state)
                    )
                    Button(onClick = { recitersVm.loadReciters(true) }) {
                        Text(stringResource(R.string.action_retry))
                    }
                }
            }

            is UiState.Success -> {
                val filtered = remember(state.data, searchQuery, riwayahFilter) {
                    state.data.filter { reciter ->
                        val matchesName = searchQuery.isBlank() || reciter.name.contains(searchQuery.trim(), ignoreCase = true)
                        val matchesRiwayah = riwayahFilter == "الكل" ||
                            reciter.moshafList.any { it.name.contains(riwayahFilter) }
                        matchesName && matchesRiwayah
                    }.sortedBy { it.name }
                }

                if (filtered.isEmpty()) {
                    AnisEmptyState(
                        icon = Icons.Rounded.Mic,
                        title = stringResource(R.string.reciters_none),
                        subtitle = stringResource(R.string.reciters_none_body)
                    )
                } else {
                    val bottomPadding = com.example.ui.theme.LocalAnisBottomOverlayPadding.current
                    LazyColumn(
                        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 16.dp + bottomPadding),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(filtered, key = { it.id }) { reciter ->
                            val isFav = favIds.contains(reciter.id)
                            val totalMaxSurahs = reciter.moshafList.maxOfOrNull { it.surahTotal } ?: 0
                            AnisCard(
                                onClick = { onOpenReciter(reciter.id) },
                                contentPadding = PaddingValues(14.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Surface(
                                        shape = CircleShape,
                                        color = Color.Transparent,
                                        border = BorderStroke(1.dp, tokens.gold.copy(alpha = 0.50f)),
                                        modifier = Modifier.size(48.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .background(
                                                    Brush.linearGradient(
                                                        listOf(
                                                            tokens.gold.copy(alpha = if (tokens.isDark) 0.22f else 0.16f),
                                                            MaterialTheme.colorScheme.primary.copy(alpha = 0.18f)
                                                        )
                                                    )
                                                ),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = reciter.letter.ifBlank { reciter.name.take(1) },
                                                style = MaterialTheme.typography.titleLarge,
                                                fontWeight = FontWeight.Bold,
                                                color = tokens.gold
                                            )
                                        }
                                    }
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = reciter.name,
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = stringResource(R.string.reciters_moshaf_count, reciter.moshafList.size, totalMaxSurahs),
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Text(
                                            text = reciter.moshafList.joinToString(" • ") { it.name },
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.secondary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    IconButton(
                                        onClick = {
                                            scope.launch { app.libraryRepo.toggleFavoriteReciter(reciter, isFav) }
                                        },
                                        modifier = Modifier.minimumInteractiveComponentSize()
                                    ) {
                                        Icon(
                                            imageVector = if (isFav) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                                            contentDescription = stringResource(R.string.cd_fav_reciter),
                                            tint = if (isFav) AnisThemeTokens.colors.gold else MaterialTheme.colorScheme.onSurfaceVariant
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

@Composable
fun ReciterDetailScreen(
    app: AnisApplication,
    mainVm: MainViewModel,
    recitersVm: RecitersViewModel,
    reciterId: Int,
    onBack: () -> Unit
) {
    val reciter = recitersVm.findReciterById(reciterId)
    val settings by mainVm.settings.collectAsStateWithLifecycle()
    val downloads by mainVm.downloads.collectAsStateWithLifecycle()
    val playlists by mainVm.playlists.collectAsStateWithLifecycle()
    val sizePreviewMap by recitersVm.surahSizePreviewBytes.collectAsStateWithLifecycle()
    val favoriteReciters by mainVm.favoriteReciters.collectAsStateWithLifecycle()
    val isFav = favoriteReciters.any { it.reciterId == reciterId }
    val scope = rememberCoroutineScope()

    var selectedMoshafIndex by remember(reciterId) { mutableIntStateOf(0) }
    var surahSearch by remember { mutableStateOf("") }
    var multiSelectMode by remember { mutableStateOf(false) }
    var selectedSurahs by remember { mutableStateOf(setOf<Int>()) }

    val tokens = AnisThemeTokens.colors
    Column(modifier = Modifier.fillMaxSize()) {
        AnisTopBar(
            title = reciter?.name ?: stringResource(R.string.reciters_default_name),
            subtitle = reciter?.let { stringResource(R.string.reciters_moshaf_meta, it.moshafList.size) },
            onBack = onBack,
            actions = {
                if (reciter != null) {
                    IconButton(
                        onClick = {
                            scope.launch { app.libraryRepo.toggleFavoriteReciter(reciter, isFav) }
                        },
                        modifier = Modifier.minimumInteractiveComponentSize()
                    ) {
                        Icon(
                            imageVector = if (isFav) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                            contentDescription = stringResource(R.string.cd_fav_reciter),
                            tint = tokens.gold
                        )
                    }
                }
            }
        )

        if (reciter == null) {
            AnisEmptyState(
                icon = Icons.Rounded.Mic,
                title = stringResource(R.string.reciters_loading),
                subtitle = stringResource(R.string.reciters_loading_body)
            )
            return@Column
        }

        val moshaf = reciter.moshafList.getOrElse(selectedMoshafIndex) { reciter.moshafList.first() }

        // Riwayah / Moshaf selector
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(reciter.moshafList.size) { idx ->
                val m = reciter.moshafList[idx]
                val selected = idx == selectedMoshafIndex
                FilterChip(
                    selected = selected,
                    onClick = { selectedMoshafIndex = idx },
                    label = { Text("${m.name} (${m.surahTotal})") },
                    colors = anisFilterChipColors(),
                    border = anisFilterChipBorder(selected)
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Batch download & quality controls
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilledTonalButton(
                onClick = {
                    recitersVm.downloadAllAvailable(reciter, moshaf, settings.downloadQuality)
                },
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(16.dp)
            ) {
                Icon(Icons.Rounded.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(stringResource(R.string.reciters_download_all, moshaf.availableSurahs.size))
            }
            OutlinedButton(
                onClick = {
                    if (multiSelectMode && selectedSurahs.isNotEmpty()) {
                        recitersVm.downloadSelectedSurahs(reciter, moshaf, selectedSurahs.toList(), settings.downloadQuality)
                        multiSelectMode = false
                        selectedSurahs = emptySet()
                    } else {
                        multiSelectMode = !multiSelectMode
                        selectedSurahs = emptySet()
                    }
                },
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, tokens.gold.copy(alpha = 0.52f)),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = tokens.glassFillTop,
                    contentColor = MaterialTheme.colorScheme.onSurface
                )
            ) {
                Text(if (multiSelectMode) stringResource(R.string.reciters_download_selected, selectedSurahs.size) else stringResource(R.string.reciters_multi_select))
            }
        }

        // Quality selector chips
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            AudioQualityOption.entries.forEach { q ->
                val selected = settings.downloadQuality == q
                FilterChip(
                    selected = selected,
                    onClick = { scope.launch { app.preferencesRepo.updateDownloadQuality(q) } },
                    label = { Text(q.label) },
                    colors = anisFilterChipColors(),
                    border = anisFilterChipBorder(selected)
                )
            }
        }

        OutlinedTextField(
            value = surahSearch,
            onValueChange = { surahSearch = it },
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 4.dp),
            placeholder = { Text(stringResource(R.string.reciters_surah_search)) },
            leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = tokens.gold) },
            singleLine = true,
            shape = RoundedCornerShape(16.dp),
            colors = anisOutlinedFieldColors()
        )

        val visibleSurahs = remember(moshaf, surahSearch) {
            moshaf.availableSurahs.filter { num ->
                val info = QuranMetadata.getSurah(num)
                surahSearch.isBlank() || info.arabicName.contains(surahSearch.trim()) || num.toString() == surahSearch.trim()
            }
        }

        val bottomPadding = com.example.ui.theme.LocalAnisBottomOverlayPadding.current
        LazyColumn(
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 16.dp + bottomPadding),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(visibleSurahs, key = { it }) { surahNum ->
                val info = QuranMetadata.getSurah(surahNum)
                val dlId = "${reciter.id}_${moshaf.id}_${surahNum}"
                val dl = downloads.firstOrNull { it.id == dlId }
                val sizeKey = dlId
                val remoteSize = sizePreviewMap[sizeKey]
                var showPlaylistMenu by remember { mutableStateOf(false) }

                LaunchedEffect(sizeKey) {
                    if (dl == null) {
                        recitersVm.prefetchFileSize(reciter.id, moshaf, surahNum)
                    }
                }

                AnisCard(
                    onClick = {
                        if (multiSelectMode) {
                            selectedSurahs = if (selectedSurahs.contains(surahNum)) selectedSurahs - surahNum else selectedSurahs + surahNum
                        } else {
                            app.audioManager.playSurah(reciter, moshaf, surahNum)
                        }
                    },
                    contentPadding = PaddingValues(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val isSelected = selectedSurahs.contains(surahNum)
                        Surface(
                            shape = CircleShape,
                            color = if (isSelected) tokens.gold else Color.Transparent,
                            border = BorderStroke(1.dp, tokens.gold.copy(alpha = if (isSelected) 0.9f else 0.45f)),
                            modifier = Modifier.size(40.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        if (isSelected) Brush.linearGradient(listOf(tokens.gold, tokens.gold))
                                        else Brush.linearGradient(
                                            listOf(
                                                tokens.gold.copy(alpha = if (tokens.isDark) 0.20f else 0.14f),
                                                MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)
                                            )
                                        )
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "$surahNum",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isSelected) MaterialTheme.colorScheme.background else tokens.gold
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(R.string.home_surah_prefix, info.arabicName),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = when {
                                    dl?.status == "COMPLETED" -> stringResource(R.string.reciters_saved, formatBytes(dl.totalBytes))
                                    dl?.status == "DOWNLOADING" -> stringResource(R.string.reciters_downloading, if (dl.totalBytes > 0) "${(dl.downloadedBytes * 100 / dl.totalBytes)}%" else "")
                                    remoteSize != null -> stringResource(R.string.reciters_approx_size, formatBytes(remoteSize))
                                    else -> stringResource(R.string.library_ayah_count, info.ayahCount)
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        if (playlists.isNotEmpty()) {
                            Box {
                                IconButton(
                                    onClick = { showPlaylistMenu = true },
                                    modifier = Modifier.minimumInteractiveComponentSize()
                                ) {
                                    Icon(Icons.Rounded.PlaylistAdd, contentDescription = stringResource(R.string.cd_add_playlist))
                                }
                                DropdownMenu(expanded = showPlaylistMenu, onDismissRequest = { showPlaylistMenu = false }) {
                                    playlists.forEach { pl ->
                                        DropdownMenuItem(
                                            text = { Text(stringResource(R.string.reciters_add_to, pl.name)) },
                                            onClick = {
                                                showPlaylistMenu = false
                                                scope.launch {
                                                    app.libraryRepo.addTrackToPlaylist(
                                                        playlistId = pl.id,
                                                        reciterId = reciter.id,
                                                        reciterName = reciter.name,
                                                        moshafId = moshaf.id,
                                                        moshafName = moshaf.name,
                                                        surahNumber = surahNum,
                                                        audioUrl = moshaf.buildAudioUrl(surahNum)
                                                    )
                                                }
                                            }
                                        )
                                    }
                                }
                            }
                        }
                        IconButton(
                            onClick = {
                                if (dl?.status == "COMPLETED") {
                                    app.audioManager.playSurah(reciter, moshaf, surahNum)
                                } else {
                                    recitersVm.downloadSurah(reciter, moshaf, surahNum, settings.downloadQuality)
                                }
                            },
                            modifier = Modifier.minimumInteractiveComponentSize()
                        ) {
                            Icon(
                                imageVector = when (dl?.status) {
                                    "COMPLETED" -> Icons.Rounded.CheckCircle
                                    else -> Icons.Rounded.Download
                                },
                                contentDescription = stringResource(R.string.cd_download_surah),
                                tint = if (dl?.status == "COMPLETED") MaterialTheme.colorScheme.secondary else tokens.gold
                            )
                        }
                        IconButton(
                            onClick = { app.audioManager.playSurah(reciter, moshaf, surahNum) },
                            modifier = Modifier.minimumInteractiveComponentSize()
                        ) {
                            Icon(Icons.Rounded.PlayArrow, contentDescription = stringResource(R.string.cd_play), tint = MaterialTheme.colorScheme.secondary)
                        }
                    }
                }
            }
        }
    }
}

fun formatBytes(bytes: Long): String {
    if (bytes <= 0L) return "0 MB"
    val kb = bytes / 1024.0
    val mb = kb / 1024.0
    return if (mb >= 1.0) String.format(java.util.Locale.US, "%.1f MB", mb)
    else String.format(java.util.Locale.US, "%.0f KB", kb)
}
