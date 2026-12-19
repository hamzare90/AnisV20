package com.example.ui.screens

import com.example.ui.errorText

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.ViewStream
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withLink
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.AnisApplication
import com.example.data.model.AyahItem
import com.example.data.model.MoshafEdition
import com.example.data.model.ReciterItem
import com.example.data.model.UiState
import com.example.ui.components.AnisTopBar
import com.example.ui.components.anisFilterChipBorder
import com.example.ui.components.anisFilterChipColors
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.AnisThemeTokens
import com.example.ui.theme.ArabicFontChoice
import com.example.ui.theme.toFontFamily
import com.example.ui.viewmodel.MainViewModel
import com.example.ui.viewmodel.QuranViewModel
import kotlinx.coroutines.launch
import androidx.compose.ui.res.stringResource
import com.example.R

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun QuranReaderScreen(
    app: AnisApplication,
    mainVm: MainViewModel,
    quranVm: QuranViewModel,
    surahNumber: Int,
    targetAyah: Int,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val settings by mainVm.settings.collectAsStateWithLifecycle()
    val activeSurah by quranVm.activeSurah.collectAsStateWithLifecycle()
    val ayahsState by quranVm.ayahsState.collectAsStateWithLifecycle()
    val savedAyahs by mainVm.savedAyahs.collectAsStateWithLifecycle()
    val audioState by mainVm.audioState.collectAsStateWithLifecycle()
    val recitersPreview by mainVm.recitersPreview.collectAsStateWithLifecycle()

    val listState = rememberLazyListState()
    var showReaderSettings by remember { mutableStateOf(false) }
    var selectedAyahForMenu by remember { mutableStateOf<AyahItem?>(null) }

    LaunchedEffect(surahNumber) {
        quranVm.loadSurah(surahNumber)
    }

    // Jump to target ayah on load
    LaunchedEffect(ayahsState, targetAyah) {
        if (ayahsState is UiState.Success && targetAyah > 1) {
            val idx = (ayahsState as UiState.Success<List<AyahItem>>).data.indexOfFirst { it.numberInSurah == targetAyah }
            if (idx >= 0) listState.animateScrollToItem(idx)
        }
    }

    // Auto-highlight & scroll synced ayah during recitation
    val activeSyncedAyah = if (audioState.currentTrack?.surahNumber == surahNumber) audioState.activeAyahNumber else null
    LaunchedEffect(activeSyncedAyah) {
        if (activeSyncedAyah != null && ayahsState is UiState.Success) {
            val idx = (ayahsState as UiState.Success<List<AyahItem>>).data.indexOfFirst { it.numberInSurah == activeSyncedAyah }
            if (idx >= 0) listState.animateScrollToItem(idx)
        }
    }

    // The page follows the app theme: warm paper in light mode, ink at night. The gold accents come
    // from the theme tokens, so they darken to bronze on paper and stay gold on the night page.
    val readerDark = AnisThemeTokens.colors.isDark
    val mushafBg = if (readerDark) Color(0xFF0A1410) else Color(0xFFFBF8EF)
    val mushafText = if (readerDark) Color(0xFFF5F3EA) else Color(0xFF1A241E)
    val mushafSubText = if (readerDark) Color(0xFFA7B5AA) else Color(0xFF6B756E)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(mushafBg)
    ) {
        AnisTopBar(
            title = activeSurah.arabicName,
            subtitle = stringResource(R.string.quran_surah_meta, if (activeSurah.isMakki) stringResource(R.string.quran_makki) else stringResource(R.string.quran_madani), activeSurah.ayahCount, activeSurah.startPage),
            onBack = onBack,
            actions = {
                IconButton(
                    onClick = {
                        val reciter = recitersPreview.firstOrNull { it.id == settings.lastReciterId }
                            ?: recitersPreview.firstOrNull()
                            ?: ReciterItem(
                                id = settings.lastReciterId,
                                name = settings.lastReciterName,
                                letter = "م",
                                moshafList = listOf(
                                    MoshafEdition(settings.lastMoshafId, settings.lastMoshafName, settings.lastServerUrl, 114, (1..114).toList())
                                )
                            )
                        val moshaf = reciter.moshafList.firstOrNull { it.availableSurahs.contains(surahNumber) }
                            ?: reciter.moshafList.first()
                        app.audioManager.playSurah(reciter, moshaf, surahNumber)
                    },
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("reader_play_surah")
                ) {
                    Icon(Icons.Rounded.PlayArrow, contentDescription = stringResource(R.string.cd_listen_surah), tint = AnisThemeTokens.colors.gold)
                }
                IconButton(
                    onClick = {
                        scope.launch {
                            app.preferencesRepo.updateQuranAppearance(horizontalMode = !settings.mushafHorizontalMode)
                        }
                    },
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("reader_mode_toggle")
                ) {
                    Icon(
                        imageVector = if (settings.mushafHorizontalMode) Icons.Rounded.ViewStream else Icons.Rounded.AutoStories,
                        contentDescription = if (settings.mushafHorizontalMode) stringResource(R.string.cd_vertical_view) else stringResource(R.string.cd_mushaf_pages),
                        tint = AnisThemeTokens.colors.gold
                    )
                }
                // The page follows the app theme now, so this switch only has a job on the night page.
                if (readerDark) {
                    IconButton(
                        onClick = {
                            scope.launch {
                                app.preferencesRepo.updateQuranAppearance(nightMode = !settings.quranNightMode)
                            }
                        },
                        modifier = Modifier.minimumInteractiveComponentSize()
                    ) {
                        Icon(Icons.Rounded.DarkMode, contentDescription = stringResource(R.string.cd_night_mode), tint = mushafText)
                    }
                }
                IconButton(
                    onClick = { showReaderSettings = true },
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("reader_settings_button")
                ) {
                    Icon(Icons.Rounded.Settings, contentDescription = stringResource(R.string.cd_reading_settings), tint = mushafText)
                }
            }
        )

        when (val state = ayahsState) {
            is UiState.Loading -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = AnisThemeTokens.colors.gold)
                }
            }

            is UiState.Error -> {
                Box(modifier = Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text(errorText(state), color = mushafText, textAlign = TextAlign.Center)
                        Button(onClick = { quranVm.loadSurah(surahNumber) }) {
                            Icon(Icons.Rounded.Refresh, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(stringResource(R.string.action_retry))
                        }
                    }
                }
            }

            is UiState.Success -> {
                val bottomPadding = com.example.ui.theme.LocalAnisBottomOverlayPadding.current
                if (settings.mushafHorizontalMode) {
                    val pages = remember(state.data) {
                        state.data.groupBy { it.page }.entries.sortedBy { it.key }.map { it.key to it.value }
                    }
                    val initialPageIdx = remember(pages, targetAyah) {
                        if (targetAyah > 1) {
                            pages.indexOfFirst { (_, ayahs) -> ayahs.any { it.numberInSurah == targetAyah } }.coerceAtLeast(0)
                        } else 0
                    }
                    val pagerState = rememberPagerState(initialPage = initialPageIdx, pageCount = { pages.size })

                    LaunchedEffect(activeSyncedAyah) {
                        if (activeSyncedAyah != null) {
                            val pageIdx = pages.indexOfFirst { (_, ayahs) -> ayahs.any { it.numberInSurah == activeSyncedAyah } }
                            if (pageIdx >= 0 && pageIdx != pagerState.currentPage) {
                                pagerState.animateScrollToPage(pageIdx)
                            }
                        }
                    }

                    HorizontalPager(
                        state = pagerState,
                        modifier = Modifier
                            .fillMaxSize()
                            .testTag("mushaf_horizontal_pager"),
                        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 16.dp + bottomPadding),
                        pageSpacing = 14.dp
                    ) { pageIdx ->
                        val (pageNum, pageAyahs) = pages[pageIdx]
                        val juzNum = pageAyahs.firstOrNull()?.juz ?: activeSurah.juz
                        val pageBg = if (readerDark) Color(0xFF0F1D18) else Color(0xFFFDF9EE)
                        val isKhatmahReached = settings.khatmahCurrentPage >= pageNum

                        Surface(
                            modifier = Modifier.fillMaxSize(),
                            shape = RoundedCornerShape(26.dp),
                            color = pageBg,
                            border = BorderStroke(1.5.dp, AnisThemeTokens.colors.gold.copy(alpha = 0.45f))
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .verticalScroll(rememberScrollState())
                                    .padding(18.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = stringResource(R.string.reader_juz, juzNum),
                                        style = MaterialTheme.typography.labelLarge,
                                        color = AnisThemeTokens.colors.gold
                                    )
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = AnisThemeTokens.colors.gold.copy(alpha = 0.16f)
                                    ) {
                                        Text(
                                            text = stringResource(R.string.reader_page, pageNum),
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = FontWeight.Bold,
                                            color = AnisThemeTokens.colors.gold,
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                                        )
                                    }
                                    if (settings.khatmahEnabled) {
                                        TextButton(
                                            onClick = {
                                                quranVm.advanceKhatmahToPage(pageNum)
                                                Toast.makeText(context, context.getString(R.string.reader_khatmah_updated, pageNum), Toast.LENGTH_SHORT).show()
                                            }
                                        ) {
                                            Icon(
                                                Icons.Rounded.CheckCircle,
                                                contentDescription = null,
                                                tint = if (isKhatmahReached) MaterialTheme.colorScheme.secondary else AnisThemeTokens.colors.gold
                                            )
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text(if (isKhatmahReached) stringResource(R.string.action_done) else stringResource(R.string.action_update_khatmah))
                                        }
                                    }
                                }

                                HorizontalDivider(color = AnisThemeTokens.colors.gold.copy(alpha = 0.3f))

                                if (pageIdx == 0 && surahNumber != 1 && surahNumber != 9) {
                                    Text(
                                        text = "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ",
                                        fontFamily = AmiriFontFamily,
                                        fontSize = (settings.quranFontSizeSp + 2f).sp,
                                        color = AnisThemeTokens.colors.gold,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }

                                val annotatedPage = buildAnnotatedString {
                                    pageAyahs.forEach { ayah ->
                                        val displayText = if (settings.showWaqfMarks) ayah.uthmaniText
                                        else ayah.uthmaniText.replace(Regex("[ۖۗۘۙۚۛۜ]"), "")
                                        val isHighlighted = activeSyncedAyah == ayah.numberInSurah
                                        withLink(
                                            LinkAnnotation.Clickable(
                                                tag = "ayah_${ayah.numberInSurah}",
                                                styles = TextLinkStyles(
                                                    style = SpanStyle(
                                                        background = if (isHighlighted) {
                                                            MaterialTheme.colorScheme.primary.copy(alpha = 0.32f)
                                                        } else Color.Transparent,
                                                        color = mushafText
                                                    )
                                                )
                                            ) {
                                                quranVm.saveReadingAyah(ayah)
                                                selectedAyahForMenu = ayah
                                            }
                                        ) {
                                            append("$displayText ")
                                        }
                                        pushStyle(SpanStyle(color = AnisThemeTokens.colors.gold, fontWeight = FontWeight.Bold))
                                        append("﴿${ayah.numberInSurah}﴾ ")
                                        pop()
                                    }
                                }

                                Text(
                                    text = annotatedPage,
                                    fontFamily = settings.quranFontChoice.toFontFamily(),
                                    fontSize = settings.quranFontSizeSp.sp,
                                    lineHeight = (settings.quranFontSizeSp * 1.85f).sp,
                                    color = mushafText,
                                    textAlign = TextAlign.Justify,
                                    modifier = Modifier.fillMaxWidth()
                                )

                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = stringResource(R.string.reader_hint, pageIdx + 1, pages.size),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = mushafSubText,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                    }
                } else {
                    LazyColumn(
                        state = listState,
                        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 12.dp + bottomPadding),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                    if (surahNumber != 1 && surahNumber != 9) {
                        item {
                            Text(
                                text = "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ",
                                fontFamily = AmiriFontFamily,
                                fontSize = (settings.quranFontSizeSp + 2f).sp,
                                color = AnisThemeTokens.colors.gold,
                                textAlign = TextAlign.Center,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 8.dp)
                            )
                        }
                    }

                    items(state.data, key = { it.globalNumber }) { ayah ->
                        val saved = savedAyahs.firstOrNull { it.key == "${ayah.surahNumber}_${ayah.numberInSurah}" }
                        val isHighlighted = activeSyncedAyah == ayah.numberInSurah
                        val displayText = if (settings.showWaqfMarks) ayah.uthmaniText
                        else ayah.uthmaniText.replace(Regex("[ۖۗۘۙۚۛۜ]"), "")

                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(22.dp))
                                .clickable {
                                    quranVm.saveReadingAyah(ayah)
                                    selectedAyahForMenu = ayah
                                },
                            shape = RoundedCornerShape(22.dp),
                            border = BorderStroke(
                                width = if (isHighlighted) 1.4.dp else 0.9.dp,
                                color = if (isHighlighted) AnisThemeTokens.colors.gold else AnisThemeTokens.colors.glassBorderBottom
                            ),
                            color = when {
                                isHighlighted -> MaterialTheme.colorScheme.primary.copy(alpha = 0.24f)
                                readerDark -> Color(0xFF12201A)
                                else -> Color(0xFFFCF8EE)
                            }
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = AnisThemeTokens.colors.gold.copy(alpha = 0.16f)
                                    ) {
                                        Text(
                                            text = stringResource(R.string.reader_ayah_meta, ayah.numberInSurah, ayah.page, ayah.juz),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = AnisThemeTokens.colors.gold,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                        )
                                    }
                                    Row {
                                        if (saved?.isBookmark == true) {
                                            Icon(
                                                Icons.Rounded.Bookmark,
                                                contentDescription = stringResource(R.string.cd_bookmark),
                                                tint = AnisThemeTokens.colors.gold
                                            )
                                        }
                                        if (saved?.isFavorite == true) {
                                            Icon(
                                                Icons.Rounded.Favorite,
                                                contentDescription = stringResource(R.string.cd_favourite),
                                                tint = AnisThemeTokens.colors.gold
                                            )
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(10.dp))

                                Text(
                                    text = "$displayText ﴿${ayah.numberInSurah}﴾",
                                    fontFamily = settings.quranFontChoice.toFontFamily(),
                                    fontSize = settings.quranFontSizeSp.sp,
                                    lineHeight = (settings.quranFontSizeSp * 1.75f).sp,
                                    color = mushafText,
                                    modifier = Modifier.fillMaxWidth()
                                )

                                if (settings.showTafsir && ayah.tafsirText.isNotBlank()) {
                                    Spacer(modifier = Modifier.height(10.dp))
                                    HorizontalDivider(color = mushafSubText.copy(alpha = 0.2f))
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(
                                        text = stringResource(R.string.reader_tafsir, ayah.tafsirText),
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = mushafSubText
                                    )
                                }

                                if (settings.showTranslation && ayah.translationText.isNotBlank()) {
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = ayah.translationText,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = mushafSubText
                                    )
                                }
                            }
                        }
                    }
                    item { Spacer(modifier = Modifier.height(32.dp)) }
                }
                }
            }
        }
    }

    if (showReaderSettings) {
        ModalBottomSheet(onDismissRequest = { showReaderSettings = false }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(stringResource(R.string.reader_settings_title), style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                Text(stringResource(R.string.reader_font_size, settings.quranFontSizeSp.toInt()))
                Slider(
                    value = settings.quranFontSizeSp,
                    onValueChange = { v ->
                        scope.launch { app.preferencesRepo.updateQuranAppearance(fontSizeSp = v) }
                    },
                    valueRange = 18f..38f,
                    colors = SliderDefaults.colors(
                        thumbColor = AnisThemeTokens.colors.gold,
                        activeTrackColor = AnisThemeTokens.colors.gold,
                        inactiveTrackColor = AnisThemeTokens.colors.glassBorderBottom
                    )
                )

                Text(stringResource(R.string.reader_font_type), fontWeight = FontWeight.SemiBold)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    ArabicFontChoice.entries.forEach { font ->
                        val selected = settings.quranFontChoice == font
                        FilterChip(
                            selected = selected,
                            onClick = { scope.launch { app.preferencesRepo.updateQuranFont(font) } },
                            label = { Text(font.displayName.substringBefore(" (")) },
                            colors = anisFilterChipColors(),
                            border = anisFilterChipBorder(selected)
                        )
                    }
                }

                ReaderToggle(stringResource(R.string.reader_toggle_pages), settings.mushafHorizontalMode) {
                    scope.launch { app.preferencesRepo.updateQuranAppearance(horizontalMode = it) }
                }
                ReaderToggle(stringResource(R.string.reader_toggle_tafsir), settings.showTafsir) {
                    scope.launch { app.preferencesRepo.updateQuranAppearance(showTafsir = it) }
                }
                ReaderToggle(stringResource(R.string.reader_toggle_translation), settings.showTranslation) {
                    scope.launch { app.preferencesRepo.updateQuranAppearance(showTranslation = it) }
                }
                ReaderToggle(stringResource(R.string.reader_toggle_waqf), settings.showWaqfMarks) {
                    scope.launch { app.preferencesRepo.updateQuranAppearance(showWaqf = it) }
                }
                if (readerDark) {
                    ReaderToggle(stringResource(R.string.reader_toggle_night), settings.quranNightMode) {
                        scope.launch { app.preferencesRepo.updateQuranAppearance(nightMode = it) }
                    }
                }
                Spacer(modifier = Modifier.height(20.dp))
            }
        }
    }

    selectedAyahForMenu?.let { ayah ->
        val saved = savedAyahs.firstOrNull { it.key == "${ayah.surahNumber}_${ayah.numberInSurah}" }
        val isFav = saved?.isFavorite == true
        val isBm = saved?.isBookmark == true

        ModalBottomSheet(onDismissRequest = { selectedAyahForMenu = null }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = stringResource(R.string.reader_surah_ayah, activeSurah.arabicName, ayah.numberInSurah),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = AnisThemeTokens.colors.gold
                )
                Text(
                    text = ayah.uthmaniText,
                    fontFamily = AmiriFontFamily,
                    style = MaterialTheme.typography.titleMedium
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        IconButton(
                            onClick = {
                                quranVm.toggleSavedAyah(ayah, isFavorite = !isFav, isBookmark = isBm)
                                selectedAyahForMenu = null
                            },
                            modifier = Modifier.minimumInteractiveComponentSize()
                        ) {
                            Icon(
                                if (isFav) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                                contentDescription = stringResource(R.string.cd_favourite),
                                tint = AnisThemeTokens.colors.gold
                            )
                        }
                        Text(stringResource(R.string.action_favourite), style = MaterialTheme.typography.labelSmall)
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        IconButton(
                            onClick = {
                                quranVm.toggleSavedAyah(ayah, isFavorite = isFav, isBookmark = !isBm)
                                selectedAyahForMenu = null
                            },
                            modifier = Modifier.minimumInteractiveComponentSize()
                        ) {
                            Icon(
                                if (isBm) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                                contentDescription = stringResource(R.string.cd_bookmark),
                                tint = AnisThemeTokens.colors.gold
                            )
                        }
                        Text(stringResource(R.string.action_bookmark), style = MaterialTheme.typography.labelSmall)
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        IconButton(
                            onClick = {
                                val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                cm.setPrimaryClip(ClipData.newPlainText("ayah", "${ayah.uthmaniText}\n[سورة ${activeSurah.arabicName}: ${ayah.numberInSurah}]"))
                                Toast.makeText(context, context.getString(R.string.toast_ayah_copied), Toast.LENGTH_SHORT).show()
                                selectedAyahForMenu = null
                            },
                            modifier = Modifier.minimumInteractiveComponentSize()
                        ) {
                            Icon(Icons.Rounded.ContentCopy, contentDescription = stringResource(R.string.cd_copy))
                        }
                        Text(stringResource(R.string.action_copy), style = MaterialTheme.typography.labelSmall)
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        IconButton(
                            onClick = {
                                val share = Intent(Intent.ACTION_SEND).apply {
                                    type = "text/plain"
                                    putExtra(Intent.EXTRA_TEXT, "﴿${ayah.uthmaniText}﴾\n[سورة ${activeSurah.arabicName}: ${ayah.numberInSurah}] — تطبيق أنيس")
                                }
                                context.startActivity(Intent.createChooser(share, context.getString(R.string.share_ayah)))
                                selectedAyahForMenu = null
                            },
                            modifier = Modifier.minimumInteractiveComponentSize()
                        ) {
                            Icon(Icons.Rounded.Share, contentDescription = "مشاركة")
                        }
                        Text(stringResource(R.string.action_text), style = MaterialTheme.typography.labelSmall)
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        IconButton(
                            onClick = {
                                com.example.ui.components.shareAyahAsImage(
                                    context = context,
                                    ayahText = ayah.uthmaniText,
                                    surahName = activeSurah.arabicName,
                                    ayahNumber = ayah.numberInSurah
                                )
                                selectedAyahForMenu = null
                            },
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("ayah_share_image")
                        ) {
                            Icon(Icons.Rounded.Share, contentDescription = stringResource(R.string.cd_share_as_image))
                        }
                        Text(stringResource(R.string.action_share), style = MaterialTheme.typography.labelSmall)
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

@Composable
private fun ReaderToggle(label: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.bodyLarge)
        Switch(checked = checked, onCheckedChange = onChange)
    }
}
