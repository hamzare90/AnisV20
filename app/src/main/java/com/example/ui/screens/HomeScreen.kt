package com.example.ui.screens

import com.example.ui.cityLabel

import com.example.ui.hijriLine

import com.example.ui.displayName

import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DashboardCustomize
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.WifiOff
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import kotlinx.coroutines.launch
import com.example.AnisApplication
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.unit.sp
import com.example.ui.theme.PlexFamily
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.model.PrayerType
import com.example.data.model.ReciterItem
import com.example.data.model.UiState
import com.example.ui.components.AnisBrandLogo
import com.example.ui.components.AnisCard
import com.example.ui.components.AnisIconBadge
import com.example.ui.components.Anis3ContinueCard
import com.example.ui.components.Anis3HomeHero
import com.example.ui.components.Anis3PrayerStrip
import com.example.ui.components.Anis3ServiceTile
import com.example.ui.components.AnisSectionHeader
import com.example.ui.components.AnisShortcutTile
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.AnisThemeTokens
import com.example.ui.isArabicUi
import com.example.ui.theme.MihrabSpace
import com.example.ui.theme.ThemeMode
import com.example.ui.viewmodel.MainViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import androidx.compose.ui.res.stringResource

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    mainVm: MainViewModel,
    onOpenQuran: () -> Unit,
    onOpenSurah: (Int, Int) -> Unit,
    onOpenAzkar: (String) -> Unit,
    onOpenQibla: () -> Unit,
    onOpenTasbih: () -> Unit,
    onOpenReciters: () -> Unit,
    onOpenReciterDetail: (Int) -> Unit,
    onOpenRadio: () -> Unit,
    onOpenDownloads: () -> Unit,
    onOpenPrayer: () -> Unit,
    onOpenSearch: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenListen: () -> Unit = {}
) {
    val context = LocalContext.current
    val app = remember { context.applicationContext as AnisApplication }
    val scope = rememberCoroutineScope()
    val settings by mainVm.settings.collectAsStateWithLifecycle()
    val ambientState by mainVm.ambientState.collectAsStateWithLifecycle()
    val isOnline by mainVm.isOnline.collectAsStateWithLifecycle()
    val prayerState by mainVm.prayerState.collectAsStateWithLifecycle()
    val countdown by mainVm.countdown.collectAsStateWithLifecycle()
    val favoriteReciters by mainVm.favoriteReciters.collectAsStateWithLifecycle()
    val recitersPreview by mainVm.recitersPreview.collectAsStateWithLifecycle()
    val activities by mainVm.recentActivities.collectAsStateWithLifecycle()

    var showCustomizeSheet by remember { mutableStateOf(false) }
    var showDailyAyah by rememberSaveable { mutableStateOf(true) }
    var showDailyZikr by rememberSaveable { mutableStateOf(true) }
    var showKhatmahSection by rememberSaveable { mutableStateOf(true) }
    var showFavRecitersSection by rememberSaveable { mutableStateOf(true) }
    var showRecentSection by rememberSaveable { mutableStateOf(true) }

    val dailyAyah = remember { mainVm.getDailyAyah() }
    val dailyZikr = remember { mainVm.getDailyZikr() }
    val arabicUi = isArabicUi()
    val fallbackGregorian = remember(arabicUi) {
        val pattern = if (arabicUi) "EEEE، d MMMM yyyy" else "EEEE, d MMMM yyyy"
        val locale = if (arabicUi) Locale("ar") else Locale.ENGLISH
        SimpleDateFormat(pattern, locale).format(Date())
    }

    val bottomPadding = com.example.ui.theme.LocalAnisBottomOverlayPadding.current
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(
                        AnisThemeTokens.colors.backgroundGradientTop,
                        AnisThemeTokens.colors.backgroundGradientBottom
                    )
                )
            )
    ) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("home_lazy_column"),
        contentPadding = PaddingValues(start = 0.dp, end = 0.dp, top = 0.dp, bottom = 96.dp + bottomPadding),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Anis 3.0 hero: the night-mosque artwork, the wordmark, the continue card,
        // the 2x3 service grid and the prayer strip.
        item {
            val dayData = (prayerState as? UiState.Success)?.data
            Anis3HomeHero(
                name = settings.displayName.ifBlank { stringResource(R.string.default_display_name) },
                hijri = dayData?.hijriLine()?.ifBlank { fallbackGregorian } ?: fallbackGregorian,
                onSettings = onOpenSettings,
                onCalendar = onOpenPrayer
            )
        }

        item {
            Anis3ContinueCard(
                ayahText = dailyAyah.first,
                ayahReference = dailyAyah.second,
                progress = if (settings.lastReadPage > 0) settings.lastReadPage / 604f else 0.35f,
                onPlay = {
                    mainVm.resumeLastAudio()
                    onOpenListen()
                },
                onOpen = { onOpenSurah(settings.lastReadSurah, settings.lastReadAyah) },
                modifier = Modifier.padding(horizontal = 16.dp)
            )
        }

        item {
            Column(
                modifier = Modifier.padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Anis3ServiceTile(
                        title = stringResource(R.string.home_service_ambient),
                        subtitle = stringResource(R.string.home_v3_tile_audio_sub),
                        iconRes = R.drawable.ic3_ambience,
                        onClick = onOpenListen,
                        modifier = Modifier.weight(1f),
                        testTag = "v3_tile_audio"
                    )
                    Anis3ServiceTile(
                        title = stringResource(R.string.home_service_quran),
                        subtitle = stringResource(R.string.home_v3_tile_quran_sub),
                        iconRes = R.drawable.ic3_quran,
                        onClick = onOpenQuran,
                        modifier = Modifier.weight(1f),
                        testTag = "v3_tile_quran",
                        highlighted = true
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Anis3ServiceTile(
                        title = stringResource(R.string.home_v3_tile_adhan),
                        subtitle = stringResource(R.string.home_v3_tile_adhan_sub),
                        iconRes = R.drawable.ic3_adhan,
                        onClick = onOpenPrayer,
                        modifier = Modifier.weight(1f),
                        testTag = "v3_tile_adhan"
                    )
                    Anis3ServiceTile(
                        title = stringResource(R.string.home_service_azkar),
                        subtitle = stringResource(R.string.home_v3_tile_azkar_sub),
                        iconRes = R.drawable.ic3_azkar,
                        onClick = { onOpenAzkar("") },
                        modifier = Modifier.weight(1f),
                        testTag = "v3_tile_azkar"
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Anis3ServiceTile(
                        title = stringResource(R.string.home_service_qibla),
                        subtitle = stringResource(R.string.home_v3_tile_qibla_sub),
                        iconRes = R.drawable.ic3_qibla,
                        onClick = onOpenQibla,
                        modifier = Modifier.weight(1f),
                        testTag = "v3_tile_qibla"
                    )
                    Anis3ServiceTile(
                        title = stringResource(R.string.home_v3_tile_night),
                        subtitle = stringResource(R.string.home_v3_tile_night_sub),
                        iconRes = R.drawable.ic3_night,
                        onClick = {
                            scope.launch {
                                app.preferencesRepo.updateThemeMode(
                                    if (settings.themeMode == ThemeMode.DARK) ThemeMode.LIGHT else ThemeMode.DARK
                                )
                            }
                        },
                        modifier = Modifier.weight(1f),
                        testTag = "v3_tile_night"
                    )
                }
            }
        }

        item {
            Anis3PrayerStrip(
                city = buildString {
                    val d = (prayerState as? UiState.Success)?.data
                    if (d != null) append("${d.maghrib} · ${cityLabel(d.city, settings.cityEn)}") else append(cityLabel(settings.cityName, settings.cityEn))
                },
                nextPrayerName = countdown.nextPrayer.displayName(),
                nextPrayerTime = countdown.nextPrayerTime,
                onOpen = onOpenPrayer,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
        }

        // v9 picks: three cover glyphs
        item { MihrabSectionRow(title = stringResource(R.string.home_picks_title), actionLabel = stringResource(R.string.action_all), onAction = onOpenQuran) }
        item {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(MihrabSpace.cardGap)) {
                val picks = listOf(
                    Triple("سورة الملك", "ماهر المعيقلي", CoverKind.STAR),
                    Triple("سورة يس", "ياسر الدوسري", CoverKind.ARCH),
                    Triple("سورة الرحمن", "عبد الباسط عبد الصمد", CoverKind.CRESCENT)
                )
                val surahs = listOf(67, 36, 55)
                picks.forEachIndexed { index, pick ->
                    Column(
                        modifier = Modifier.weight(1f).clickable { onOpenSurah(surahs[index], 1) },
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        CoverGlyph(kind = pick.third, size = 112.dp, modifier = Modifier.fillMaxWidth())
                        Spacer(Modifier.height(8.dp))
                        Text(pick.first, fontFamily = PlexFamily, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color(0xFFF7F1E4))
                        Text(pick.second, fontFamily = PlexFamily, fontSize = 11.sp, color = Color(0xFFF7F1E4).copy(alpha = 0.55f), maxLines = 1)
                    }
                }
            }
        }

        // v9 wird card
        item {
            WirdCard(
                title = stringResource(R.string.home_wird_title),
                subtitle = stringResource(R.string.home_wird_page, settings.khatmahCurrentPage),
                fraction = settings.khatmahProgressFraction,
                onStart = { onOpenQuran() }
            )
        }


        // 6. The tools that the 3.0 tile grid does not already carry. Quran, azkar, qibla and
        // ambience live in the grid above, so they are not repeated here.
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                AnisSectionHeader(title = stringResource(R.string.home_tools_title))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    AnisShortcutTile(
                        title = stringResource(R.string.home_service_tasbih),
                        iconRes = R.drawable.ic_home_tasbih,
                        accentColor = AnisThemeTokens.colors.gold,
                        onClick = onOpenTasbih,
                        modifier = Modifier.weight(1f),
                        testTag = "shortcut_tasbih"
                    )
                    AnisShortcutTile(
                        title = stringResource(R.string.home_service_reciters),
                        iconRes = R.drawable.ic_home_reciters,
                        accentColor = AnisThemeTokens.colors.gold,
                        onClick = onOpenReciters,
                        modifier = Modifier.weight(1f),
                        testTag = "shortcut_reciters"
                    )
                    AnisShortcutTile(
                        title = stringResource(R.string.home_service_radio),
                        iconRes = R.drawable.ic_home_radio,
                        accentColor = MaterialTheme.colorScheme.secondary,
                        onClick = onOpenRadio,
                        modifier = Modifier.weight(1f),
                        testTag = "shortcut_radio"
                    )
                    AnisShortcutTile(
                        title = stringResource(R.string.home_service_downloads),
                        iconRes = R.drawable.ic_home_downloads,
                        accentColor = AnisThemeTokens.colors.gold,
                        onClick = onOpenDownloads,
                        modifier = Modifier.weight(1f),
                        testTag = "shortcut_downloads"
                    )
                }
            }
        }

        // 7. Khatmah & Daily Wird Tracker Card with Circular Progress Indicator
        if (showKhatmahSection && settings.khatmahEnabled) {
            item {
                val tokens = AnisThemeTokens.colors
                val targetSurah = remember(settings.khatmahCurrentPage) {
                    com.example.data.local.QuranMetadata.getSurahByPage(settings.khatmahCurrentPage)
                }
                val pct = (settings.khatmahProgressFraction * 100).toInt().coerceIn(0, 100)
                val goldColor = tokens.gold
                val emeraldColor = MaterialTheme.colorScheme.primary
                val trackColor = tokens.glassBorderBottom

                AnisCard(
                    modifier = Modifier.testTag("home_khatmah_card"),
                    onClick = { onOpenSurah(targetSurah.number, 1) },
                    borderColor = goldColor.copy(alpha = 0.48f)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        // Circular Progress Indicator
                        Box(
                            modifier = Modifier.size(68.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Canvas(modifier = Modifier.fillMaxSize().padding(4.dp)) {
                                val stroke = Stroke(width = 6.dp.toPx(), cap = StrokeCap.Round)
                                drawArc(
                                    color = trackColor,
                                    startAngle = -90f,
                                    sweepAngle = 360f,
                                    useCenter = false,
                                    style = stroke
                                )
                                drawArc(
                                    brush = Brush.sweepGradient(listOf(goldColor, emeraldColor, goldColor)),
                                    startAngle = -90f,
                                    sweepAngle = 360f * settings.khatmahProgressFraction.coerceIn(0.03f, 1f),
                                    useCenter = false,
                                    style = stroke
                                )
                            }
                            Text(
                                text = "$pct%",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = goldColor
                            )
                        }

                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = stringResource(R.string.home_khatmah_continue, settings.khatmahTargetDays),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = goldColor
                            )
                            Text(
                                text = stringResource(R.string.home_khatmah_progress, settings.khatmahCurrentPage, settings.khatmahDailyGoalPages),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = stringResource(R.string.home_khatmah_surah, targetSurah.arabicName, settings.khatmahRemainingPages),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.secondary
                            )
                        }

                        FilledTonalButton(
                            onClick = { onOpenSurah(targetSurah.number, 1) },
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Text(stringResource(R.string.home_read_wird))
                        }
                    }
                }
            }
        }

        // 9. Ayah of the Day
        if (showDailyAyah) {
            item {
                AnisCard(
                    onClick = { onOpenSurah(dailyAyah.third, 1) },
                    borderColor = AnisThemeTokens.colors.gold.copy(alpha = 0.45f)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = stringResource(R.string.home_daily_ayah),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = AnisThemeTokens.colors.gold
                        )
                        IconButton(
                            onClick = {
                                val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                    type = "text/plain"
                                    putExtra(Intent.EXTRA_TEXT, "${dailyAyah.first}\n(${dailyAyah.second}) — تطبيق أنيس")
                                }
                                context.startActivity(Intent.createChooser(sendIntent, context.getString(R.string.share_ayah)))
                            },
                            modifier = Modifier.minimumInteractiveComponentSize()
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Share,
                                contentDescription = stringResource(R.string.cd_share_daily_ayah),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Text(
                        text = dailyAyah.first,
                        fontFamily = AmiriFontFamily,
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = dailyAyah.second,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // 10. Zikr of the Day
        if (showDailyZikr) {
            item {
                AnisCard(onClick = { onOpenAzkar(dailyZikr.category.key) }) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = stringResource(R.string.home_daily_zikr, dailyZikr.category.title),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.secondary
                        )
                        FilledTonalButton(onClick = { onOpenAzkar(dailyZikr.category.key) }) {
                            Text(stringResource(R.string.home_read_azkar))
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = dailyZikr.text,
                        fontFamily = AmiriFontFamily,
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 4,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = dailyZikr.reference,
                        style = MaterialTheme.typography.labelSmall,
                        color = AnisThemeTokens.colors.gold
                    )
                }
            }
        }

        // 12. Favorite / Featured Reciters
        if (showFavRecitersSection) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    AnisSectionHeader(
                        title = if (favoriteReciters.isNotEmpty()) stringResource(R.string.home_fav_reciters) else stringResource(R.string.home_top_reciters),
                        actionLabel = stringResource(R.string.action_view_all),
                        onAction = onOpenReciters
                    )
                    val displayList: List<Pair<Int, String>> = if (favoriteReciters.isNotEmpty()) {
                        favoriteReciters.map { it.reciterId to it.name }
                    } else {
                        recitersPreview.take(8).map { it.id to it.name }
                    }

                    if (displayList.isEmpty()) {
                        AnisCard(onClick = onOpenReciters) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.Headphones, contentDescription = null, tint = AnisThemeTokens.colors.gold)
                                Spacer(modifier = Modifier.width(12.dp))
                                Text(
                                    text = stringResource(R.string.home_reciters_empty),
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            }
                        }
                    } else {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            items(displayList, key = { it.first }) { (id, name) ->
                                AnisCard(
                                    modifier = Modifier.width(155.dp),
                                    onClick = { onOpenReciterDetail(id) },
                                    contentPadding = PaddingValues(14.dp)
                                ) {
                                    val tokens = AnisThemeTokens.colors
                                    Surface(
                                        shape = CircleShape,
                                        color = Color.Transparent,
                                        border = BorderStroke(1.dp, tokens.gold.copy(alpha = 0.50f)),
                                        modifier = Modifier.size(44.dp)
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
                                                text = name.take(1),
                                                style = MaterialTheme.typography.titleLarge,
                                                fontWeight = FontWeight.Bold,
                                                color = tokens.gold
                                            )
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(10.dp))
                                    Text(
                                        text = name,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // 13. Recent Activities
        if (showRecentSection && activities.isNotEmpty()) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    AnisSectionHeader(title = stringResource(R.string.home_recent_title))
                    activities.take(4).forEach { act ->
                        AnisCard(contentPadding = PaddingValues(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                AnisIconBadge(
                                    icon = when (act.type) {
                                        "AUDIO", "RADIO" -> Icons.Rounded.GraphicEq
                                        "QURAN" -> Icons.AutoMirrored.Rounded.MenuBook
                                        else -> Icons.Rounded.CheckCircle
                                    },
                                    accentColor = AnisThemeTokens.colors.gold,
                                    size = 40.dp
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = act.title,
                                        style = MaterialTheme.typography.titleMedium,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = act.subtitle,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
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

        item { Spacer(modifier = Modifier.height(24.dp)) }
    }
    }

    if (showCustomizeSheet) {
        ModalBottomSheet(onDismissRequest = { showCustomizeSheet = false }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = stringResource(R.string.home_customize_title),
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold
                )
                CustomizeToggleRow(stringResource(R.string.home_toggle_khatmah), showKhatmahSection) { showKhatmahSection = it }
                CustomizeToggleRow(stringResource(R.string.home_toggle_daily_ayah), showDailyAyah) { showDailyAyah = it }
                CustomizeToggleRow(stringResource(R.string.home_toggle_daily_zikr), showDailyZikr) { showDailyZikr = it }
                CustomizeToggleRow(stringResource(R.string.home_toggle_fav_reciters), showFavRecitersSection) { showFavRecitersSection = it }
                CustomizeToggleRow(stringResource(R.string.home_toggle_recent), showRecentSection) { showRecentSection = it }
                Spacer(modifier = Modifier.height(20.dp))
            }
        }
    }
}

@Composable
private fun CustomizeToggleRow(label: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = label, style = MaterialTheme.typography.bodyLarge)
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}
