package com.example.ui.screens

import androidx.compose.ui.res.stringResource

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.AnisApplication
import com.example.R
import com.example.data.local.QuranMetadata
import com.example.ui.components.AnisCard
import com.example.ui.components.AnisIconBadge
import com.example.ui.components.AnisTopBar
import com.example.ui.components.anisFilterChipBorder
import com.example.ui.components.anisFilterChipColors
import com.example.ui.components.anisOutlinedFieldColors
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.AnisThemeTokens
import com.example.ui.viewmodel.MainViewModel
import com.example.ui.viewmodel.QuranViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun QuranScreen(
    app: AnisApplication,
    mainVm: MainViewModel,
    quranVm: QuranViewModel,
    onOpenSurah: (Int, Int) -> Unit,
    onOpenReciters: () -> Unit
) {
    val settings by mainVm.settings.collectAsStateWithLifecycle()
    val surahFilter by quranVm.surahFilter.collectAsStateWithLifecycle()
    val filteredSurahs by quranVm.filteredSurahs.collectAsStateWithLifecycle()
    val verseResults by quranVm.verseSearchResults.collectAsStateWithLifecycle()
    val favoriteSurahs by mainVm.favoriteSurahs.collectAsStateWithLifecycle()
    val favIds = favoriteSurahs.map { it.surahNumber }.toSet()
    val scope = rememberCoroutineScope()
    val bottomPadding = com.example.ui.theme.LocalAnisBottomOverlayPadding.current

    var selectedTab by rememberSaveable { mutableIntStateOf(0) } // 0: Surahs, 1: Juz/Hizb, 2: Page Jump, 3: Ayah Search
    var pageInput by rememberSaveable { mutableStateOf("") }
    var ayahSearchInput by rememberSaveable { mutableStateOf("") }
    var showKhatmahSheet by rememberSaveable { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxSize()) {
        val tokens = AnisThemeTokens.colors
        AnisTopBar(
            title = stringResource(R.string.listen_quran),
            subtitle = stringResource(R.string.quran_subtitle),
            actions = {
                OutlinedButton(
                    onClick = onOpenReciters,
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.dp, tokens.gold.copy(alpha = 0.55f)),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = tokens.glassFillTop,
                        contentColor = MaterialTheme.colorScheme.onSurface
                    ),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Mic,
                        contentDescription = null,
                        tint = tokens.gold,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(stringResource(R.string.home_service_reciters), fontWeight = FontWeight.Bold)
                }
            }
        )

        // Resume Last Reading Banner
        AnisCard(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .testTag("quran_resume_banner"),
            onClick = { onOpenSurah(settings.lastReadSurah, settings.lastReadAyah) },
            borderColor = tokens.gold.copy(alpha = 0.45f),
            contentPadding = PaddingValues(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    AnisIconBadge(
                        iconRes = R.drawable.ic_nav_quran_filled,
                        accentColor = tokens.gold,
                        size = 44.dp
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = stringResource(R.string.quran_resume),
                            style = MaterialTheme.typography.labelSmall,
                            color = tokens.gold,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = stringResource(R.string.quran_resume_detail, settings.lastReadSurahName, settings.lastReadAyah, settings.lastReadPage),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                Icon(Icons.AutoMirrored.Rounded.MenuBook, contentDescription = null, tint = tokens.gold)
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Khatmah & Daily Wird compact card
        val khatmahSurah = remember(settings.khatmahCurrentPage) {
            QuranMetadata.getSurahByPage(settings.khatmahCurrentPage)
        }
        AnisCard(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .testTag("quran_khatmah_banner"),
            onClick = { onOpenSurah(khatmahSurah.number, 1) },
            borderColor = tokens.gold.copy(alpha = 0.42f),
            contentPadding = PaddingValues(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    AnisIconBadge(
                        icon = Icons.Rounded.AutoStories,
                        accentColor = tokens.gold,
                        size = 42.dp
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (settings.khatmahEnabled) stringResource(R.string.quran_khatmah_progress, settings.khatmahCurrentPage)
                            else stringResource(R.string.quran_khatmah_paused),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = tokens.gold
                        )
                        Text(
                            text = stringResource(R.string.quran_wird_line, settings.khatmahDailyGoalPages, settings.khatmahTargetDays),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                IconButton(
                    onClick = { showKhatmahSheet = true },
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("quran_khatmah_edit_btn")
                ) {
                    Icon(Icons.Rounded.Tune, contentDescription = stringResource(R.string.cd_khatmah_settings), tint = tokens.gold)
                }
            }
            if (settings.khatmahEnabled) {
                Spacer(modifier = Modifier.height(8.dp))
                LinearProgressIndicator(
                    progress = { settings.khatmahProgressFraction.coerceIn(0.02f, 1f) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(3.dp)),
                    color = tokens.gold,
                    trackColor = tokens.glassBorderBottom
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf(stringResource(R.string.library_tab_surahs) to 0, stringResource(R.string.quran_tab_juz) to 1, stringResource(R.string.quran_tab_page) to 2, stringResource(R.string.quran_tab_search) to 3).forEach { (label, idx) ->
                val selected = selectedTab == idx
                FilterChip(
                    selected = selected,
                    onClick = { selectedTab = idx },
                    label = { Text(label) },
                    colors = anisFilterChipColors(),
                    border = anisFilterChipBorder(selected)
                )
            }
        }

        when (selectedTab) {
            0 -> {
                OutlinedTextField(
                    value = surahFilter,
                    onValueChange = { quranVm.updateSurahFilter(it) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                        .testTag("quran_surah_search"),
                    placeholder = { Text(stringResource(R.string.quran_search_hint)) },
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = tokens.gold) },
                    trailingIcon = {
                        if (surahFilter.isNotEmpty()) {
                            IconButton(
                                onClick = { quranVm.updateSurahFilter("") },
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

                LazyColumn(
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 8.dp + bottomPadding),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(filteredSurahs, key = { it.number }) { surah ->
                        val isFav = favIds.contains(surah.number)
                        AnisCard(
                            modifier = Modifier.testTag("surah_item_${surah.number}"),
                            onClick = { onOpenSurah(surah.number, 1) },
                            contentPadding = PaddingValues(14.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    shape = CircleShape,
                                    color = Color.Transparent,
                                    border = BorderStroke(1.dp, tokens.gold.copy(alpha = 0.48f)),
                                    modifier = Modifier.size(44.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .background(
                                                Brush.linearGradient(
                                                    listOf(
                                                        tokens.gold.copy(alpha = if (tokens.isDark) 0.22f else 0.16f),
                                                        MaterialTheme.colorScheme.primary.copy(alpha = 0.16f)
                                                    )
                                                )
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = "${surah.number}",
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = tokens.gold
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = stringResource(R.string.home_surah_prefix, surah.arabicName),
                                        fontFamily = AmiriFontFamily,
                                        style = MaterialTheme.typography.titleLarge,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = stringResource(R.string.quran_surah_meta, if (surah.isMakki) stringResource(R.string.quran_makki) else stringResource(R.string.quran_madani), surah.ayahCount, surah.startPage),
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                IconButton(
                                    onClick = {
                                        scope.launch { app.libraryRepo.toggleFavoriteSurah(surah.number, isFav) }
                                    },
                                    modifier = Modifier.minimumInteractiveComponentSize()
                                ) {
                                    Icon(
                                        imageVector = if (isFav) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                                        contentDescription = stringResource(R.string.cd_fav_surah),
                                        tint = if (isFav) tokens.gold else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }

            1 -> {
                LazyColumn(
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 16.dp + bottomPadding),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(QuranMetadata.juzStartSurahs, key = { it.first }) { (juzNum, startSurahNum) ->
                        val startSurah = QuranMetadata.getSurah(startSurahNum)
                        AnisCard(
                            onClick = { onOpenSurah(startSurahNum, 1) },
                            contentPadding = PaddingValues(16.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        text = stringResource(R.string.quran_juz_label, juzNum),
                                        style = MaterialTheme.typography.titleLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = AnisThemeTokens.colors.gold
                                    )
                                    Text(
                                        text = stringResource(R.string.quran_hizb_label, (juzNum * 2) - 1, juzNum * 2, startSurah.arabicName),
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Text(stringResource(R.string.action_open), color = MaterialTheme.colorScheme.secondary, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            2 -> {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Text(
                        text = stringResource(R.string.quran_page_jump),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    OutlinedTextField(
                        value = pageInput,
                        onValueChange = { pageInput = it.filter { ch -> ch.isDigit() }.take(3) },
                        label = { Text(stringResource(R.string.quran_page_number)) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        colors = anisOutlinedFieldColors()
                    )
                    Button(
                        onClick = {
                            val page = pageInput.toIntOrNull()?.coerceIn(1, 604) ?: 1
                            val targetSurah = QuranMetadata.getSurahByPage(page)
                            onOpenSurah(targetSurah.number, 1)
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Text(stringResource(R.string.quran_go_to_page))
                    }
                }
            }

            3 -> {
                Column(modifier = Modifier.fillMaxSize()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = ayahSearchInput,
                            onValueChange = { ayahSearchInput = it },
                            modifier = Modifier.weight(1f),
                            placeholder = { Text(stringResource(R.string.quran_ayah_search_hint)) },
                            singleLine = true,
                            shape = RoundedCornerShape(16.dp),
                            colors = anisOutlinedFieldColors()
                        )
                        Button(
                            onClick = { quranVm.searchInQuran(ayahSearchInput) },
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Text(stringResource(R.string.action_search))
                        }
                    }

                    LazyColumn(
                        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 16.dp + bottomPadding),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(verseResults, key = { it.globalNumber }) { ayah ->
                            val sName = QuranMetadata.getSurah(ayah.surahNumber).arabicName
                            AnisCard(onClick = { onOpenSurah(ayah.surahNumber, ayah.numberInSurah) }) {
                                Text(
                                    text = stringResource(R.string.quran_ayah_result, sName, ayah.numberInSurah),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = tokens.gold
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = ayah.uthmaniText,
                                    fontFamily = AmiriFontFamily,
                                    style = MaterialTheme.typography.titleLarge
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showKhatmahSheet) {
        ModalBottomSheet(onDismissRequest = { showKhatmahSheet = false }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(stringResource(R.string.quran_khatmah_plan), style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                    Switch(
                        checked = settings.khatmahEnabled,
                        onCheckedChange = { scope.launch { app.preferencesRepo.updateKhatmah(enabled = it) } }
                    )
                }
                Text(stringResource(R.string.quran_khatmah_days), fontWeight = FontWeight.SemiBold)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf(7 to stringResource(R.string.quran_days_7), 15 to stringResource(R.string.quran_days_15), 30 to stringResource(R.string.quran_days_30), 60 to stringResource(R.string.quran_days_60), 90 to stringResource(R.string.quran_days_90)).forEach { (days, label) ->
                        val selected = settings.khatmahTargetDays == days
                        FilterChip(
                            selected = selected,
                            onClick = { scope.launch { app.preferencesRepo.updateKhatmah(targetDays = days) } },
                            label = { Text(label) },
                            colors = anisFilterChipColors(),
                            border = anisFilterChipBorder(selected)
                        )
                    }
                }
                Text(
                    text = stringResource(R.string.quran_khatmah_current, settings.khatmahCurrentPage, settings.khatmahDailyGoalPages),
                    style = MaterialTheme.typography.bodyLarge
                )
                Slider(
                    value = settings.khatmahCurrentPage.toFloat(),
                    onValueChange = { p ->
                        scope.launch { app.preferencesRepo.updateKhatmah(currentPage = p.toInt()) }
                    },
                    valueRange = 1f..604f,
                    colors = SliderDefaults.colors(
                        thumbColor = AnisThemeTokens.colors.gold,
                        activeTrackColor = AnisThemeTokens.colors.gold,
                        inactiveTrackColor = AnisThemeTokens.colors.glassBorderBottom
                    )
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            scope.launch { app.preferencesRepo.updateKhatmah(currentPage = 1) }
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(stringResource(R.string.quran_start_page_1))
                    }
                    Button(
                        onClick = {
                            showKhatmahSheet = false
                            val s = QuranMetadata.getSurahByPage(settings.khatmahCurrentPage)
                            onOpenSurah(s.number, 1)
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Rounded.AutoStories, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(stringResource(R.string.quran_read_wird))
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}
