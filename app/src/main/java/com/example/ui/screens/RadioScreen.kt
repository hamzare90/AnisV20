package com.example.ui.screens

import com.example.ui.errorText

import androidx.compose.ui.res.stringResource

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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Radio
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.AnisApplication
import com.example.R
import com.example.data.model.UiState
import com.example.ui.components.AnisCard
import com.example.ui.components.AnisEmptyState
import com.example.ui.components.AnisIconBadge
import com.example.ui.components.AnisTopBar
import com.example.ui.components.anisFilterChipBorder
import com.example.ui.components.anisFilterChipColors
import com.example.ui.components.anisOutlinedFieldColors
import com.example.ui.theme.AnisThemeTokens
import com.example.ui.viewmodel.MainViewModel
import com.example.ui.viewmodel.RecitersViewModel
import kotlinx.coroutines.launch

@Composable
fun RadioScreen(
    app: AnisApplication,
    mainVm: MainViewModel,
    recitersVm: RecitersViewModel,
    onBack: () -> Unit
) {
    val radiosState by recitersVm.radiosState.collectAsStateWithLifecycle()
    val favoriteRadios by mainVm.favoriteRadios.collectAsStateWithLifecycle()
    val audioState by mainVm.audioState.collectAsStateWithLifecycle()
    val favIds = favoriteRadios.map { it.radioId }.toSet()
    val scope = rememberCoroutineScope()
    val tokens = AnisThemeTokens.colors

    var search by remember { mutableStateOf("") }
    var onlyFavorites by remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxSize()) {
        AnisTopBar(
            title = stringResource(R.string.radio_title),
            subtitle = stringResource(R.string.radio_subtitle),
            onBack = onBack,
            actions = {
                IconButton(
                    onClick = { recitersVm.loadRadios(true) },
                    modifier = Modifier.minimumInteractiveComponentSize()
                ) {
                    Icon(Icons.Rounded.Refresh, contentDescription = stringResource(R.string.cd_refresh_radios), tint = tokens.gold)
                }
            }
        )

        if (audioState.isRadio && audioState.currentTrack != null) {
            AnisCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                borderColor = tokens.gold.copy(alpha = 0.48f),
                contentPadding = PaddingValues(14.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    AnisIconBadge(
                        icon = Icons.Rounded.GraphicEq,
                        accentColor = tokens.gold,
                        size = 42.dp
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(audioState.currentTrack!!.title, fontWeight = FontWeight.Bold)
                        Text(
                            text = audioState.radioStatusText.ifBlank { stringResource(R.string.listen_live) },
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.secondary
                        )
                    }
                    IconButton(
                        onClick = { app.audioManager.togglePlayPause() },
                        modifier = Modifier.minimumInteractiveComponentSize()
                    ) {
                        Icon(
                            if (audioState.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                            contentDescription = stringResource(R.string.cd_play_stop),
                            tint = tokens.gold
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = search,
                onValueChange = { search = it },
                modifier = Modifier.weight(1f),
                placeholder = { Text(stringResource(R.string.radio_search_hint)) },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = tokens.gold) },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                colors = anisOutlinedFieldColors()
            )
            FilterChip(
                selected = onlyFavorites,
                onClick = { onlyFavorites = !onlyFavorites },
                label = { Text(stringResource(R.string.nav_favourites)) },
                colors = anisFilterChipColors(),
                border = anisFilterChipBorder(onlyFavorites)
            )
        }

        when (val state = radiosState) {
            is UiState.Loading -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = tokens.gold)
                }
            }

            is UiState.Error -> {
                Column(
                    modifier = Modifier.fillMaxSize().padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    AnisEmptyState(icon = Icons.Rounded.Radio, title = stringResource(R.string.radio_load_failed), subtitle = errorText(state))
                    Button(onClick = { recitersVm.loadRadios(true) }) { Text(stringResource(R.string.action_retry)) }
                }
            }

            is UiState.Success -> {
                val filtered = remember(state.data, search, onlyFavorites, favIds) {
                    state.data.filter { st ->
                        val matchSearch = search.isBlank() || st.name.contains(search.trim(), ignoreCase = true)
                        val matchFav = !onlyFavorites || favIds.contains(st.id)
                        matchSearch && matchFav
                    }
                }
                if (filtered.isEmpty()) {
                    AnisEmptyState(
                        icon = Icons.Rounded.Radio,
                        title = stringResource(R.string.radio_none_title),
                        subtitle = stringResource(R.string.radio_none_body)
                    )
                } else {
                    val bottomPadding = com.example.ui.theme.LocalAnisBottomOverlayPadding.current
                    LazyColumn(
                        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 16.dp + bottomPadding),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(filtered, key = { it.id }) { station ->
                            val isFav = favIds.contains(station.id)
                            val isCurrent = audioState.isRadio && audioState.currentTrack?.uri == station.streamUrl
                            AnisCard(
                                onClick = { app.audioManager.playRadio(station) },
                                borderColor = if (isCurrent) tokens.gold.copy(alpha = 0.55f) else Color.Unspecified,
                                contentPadding = PaddingValues(14.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    AnisIconBadge(
                                        icon = if (isCurrent && audioState.isPlaying) Icons.Rounded.GraphicEq else null,
                                        iconRes = if (!(isCurrent && audioState.isPlaying)) R.drawable.ic_home_radio else null,
                                        accentColor = if (isCurrent) MaterialTheme.colorScheme.secondary else tokens.gold,
                                        size = 44.dp
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = station.name,
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = if (isCurrent) audioState.radioStatusText.ifBlank { stringResource(R.string.state_playing_now) } else stringResource(R.string.radio_24h),
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = if (isCurrent) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    IconButton(
                                        onClick = {
                                            scope.launch { app.libraryRepo.toggleFavoriteRadio(station, isFav) }
                                        },
                                        modifier = Modifier.minimumInteractiveComponentSize()
                                    ) {
                                        Icon(
                                            if (isFav) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                                            contentDescription = stringResource(R.string.cd_fav_radio),
                                            tint = if (isFav) tokens.gold else MaterialTheme.colorScheme.onSurfaceVariant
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
