package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Radio
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.AnisApplication
import com.example.R
import com.example.data.model.RadioStation
import com.example.ui.components.AnisCard
import com.example.ui.components.AnisEmptyState
import com.example.ui.components.AnisIconBadge
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.AnisThemeTokens
import com.example.ui.viewmodel.MainViewModel

/** المفضلة: everything the reader starred, in one place. */
@Composable
fun FavouritesScreen(
    app: AnisApplication,
    mainVm: MainViewModel,
    onOpenSurah: (Int, Int) -> Unit,
    onOpenAzkar: (String) -> Unit
) {
    val tokens = AnisThemeTokens.colors
    val favSurahs by mainVm.favoriteSurahs.collectAsStateWithLifecycle()
    val savedAyahs by mainVm.savedAyahs.collectAsStateWithLifecycle()
    val favAzkar by mainVm.favoriteAzkar.collectAsStateWithLifecycle()
    val favRadios by mainVm.favoriteRadios.collectAsStateWithLifecycle()
    val empty = favSurahs.isEmpty() && savedAyahs.isEmpty() &&
        favAzkar.isEmpty() && favRadios.isEmpty()

    LazyColumn(
        modifier = Modifier.fillMaxSize().testTag("favourites_list"),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Text(
                text = stringResource(R.string.nav_favourites),
                style = androidx.compose.material3.MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
        }
        if (empty) {
            item {
                AnisEmptyState(
                    icon = Icons.Rounded.Radio,
                    title = stringResource(R.string.fav_empty_title),
                    subtitle = stringResource(R.string.fav_empty_body)
                )
            }
        }
        if (favSurahs.isNotEmpty()) {
            item { Text(stringResource(R.string.fav_surahs), fontWeight = FontWeight.Bold) }
            items(favSurahs.size) { idx ->
                val s = favSurahs[idx]
                AnisCard(onClick = { onOpenSurah(s.surahNumber, 1) }, contentPadding = PaddingValues(14.dp)) {
                    Text(s.arabicName, fontWeight = FontWeight.Bold)
                }
            }
        }
        if (savedAyahs.isNotEmpty()) {
            item { Text(stringResource(R.string.fav_ayahs), fontWeight = FontWeight.Bold) }
            items(savedAyahs.size) { idx ->
                val ay = savedAyahs[idx]
                AnisCard(onClick = { onOpenSurah(ay.surahNumber, ay.numberInSurah) }, contentPadding = PaddingValues(14.dp)) {
                    Text(
                        text = stringResource(R.string.lib_surah_ayah, ay.surahName, ay.numberInSurah),
                        color = tokens.gold,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(ay.text, fontFamily = AmiriFontFamily)
                }
            }
        }
        if (favAzkar.isNotEmpty()) {
            item { Text(stringResource(R.string.fav_azkar), fontWeight = FontWeight.Bold) }
            items(favAzkar.size) { idx ->
                val z = favAzkar[idx]
                AnisCard(onClick = { onOpenAzkar(z.categoryKey) }, contentPadding = PaddingValues(14.dp)) {
                    Text(z.text, fontFamily = AmiriFontFamily)
                    Spacer(Modifier.height(4.dp))
                    Text(z.reference, color = tokens.gold)
                }
            }
        }
        if (favRadios.isNotEmpty()) {
            item { Text(stringResource(R.string.fav_radios), fontWeight = FontWeight.Bold) }
            items(favRadios.size) { idx ->
                val rad = favRadios[idx]
                AnisCard(
                    onClick = { app.audioManager.playRadio(RadioStation(rad.radioId, rad.name, rad.streamUrl)) },
                    contentPadding = PaddingValues(14.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        AnisIconBadge(icon = Icons.Rounded.Radio, accentColor = tokens.gold, size = 40.dp)
                        Spacer(Modifier.width(12.dp))
                        Text(rad.name, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                    }
                }
            }
        }
    }
}
