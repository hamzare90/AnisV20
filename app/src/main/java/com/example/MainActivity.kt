package com.example

import android.content.Intent
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.annotation.DrawableRes
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import androidx.compose.ui.res.stringResource
import com.example.ui.components.AnisGlassBackdrop
import com.example.ui.components.FullAudioPlayerSheet
import com.example.ui.components.AnisFloatingNavBar
import com.example.ui.components.FloatingNavItem
import com.example.ui.components.MiniAudioPlayerBar
import com.example.ui.navigation.AnisRoute
import com.example.ui.screens.AmbientPlayerScreen
import com.example.ui.screens.AzkarScreen
import com.example.ui.screens.DownloadsScreen
import com.example.ui.screens.FavouritesScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.MihrabBottomBar
import com.example.ui.screens.MihrabTab
import com.example.ui.screens.LibraryScreen
import com.example.ui.screens.ListeningV6Screen
import com.example.ui.screens.PrayerScreen
import com.example.ui.screens.QiblaScreen
import com.example.ui.screens.QuranReaderScreen
import com.example.ui.screens.QuranScreen
import com.example.ui.screens.RadioScreen
import com.example.ui.screens.ReciterDetailScreen
import com.example.ui.screens.RecitersScreen
import com.example.ui.screens.SearchScreen
import com.example.ui.screens.SettingsScreen
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch
import com.example.ui.screens.WelcomeScreen
import com.example.ui.screens.TasbihScreen
import com.example.ui.theme.AnisTheme
import com.example.ui.theme.AnisThemeTokens
import com.example.ui.theme.mihrabBg
import com.example.ui.theme.mihrabHairline
import com.example.ui.theme.LocalAnisBottomOverlayPadding
import com.example.ui.viewmodel.MainViewModel
import com.example.ui.viewmodel.QuranViewModel
import com.example.ui.viewmodel.RecitersViewModel
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection

class MainActivity : ComponentActivity() {
    private val pendingNavTarget = mutableStateOf<String?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        // Only honour a nav target on a fresh launch; re-creation must not re-navigate.
        pendingNavTarget.value = if (savedInstanceState == null) intent?.getStringExtra("anis_nav_target") else null
        val app = application as AnisApplication

        setContent {
            val mainVm: MainViewModel = viewModel(factory = MainViewModel.Factory(app))
            val quranVm: QuranViewModel = viewModel(factory = QuranViewModel.Factory(app))
            val recitersVm: RecitersViewModel = viewModel(factory = RecitersViewModel.Factory(app))
            val settings by mainVm.settings.collectAsStateWithLifecycle()

            // App locale follows the stored language setting. On Android 13+ the platform locale is
            // set as well, so the system strings (permissions, notifications) follow the choice. On
            // every release the Compose tree gets a context, configuration and layout direction for
            // the chosen language, so the switch works below 33 too.
            LaunchedEffect(settings.appLanguage) {
                if (Build.VERSION.SDK_INT >= 33) {
                    val lm = getSystemService(android.app.LocaleManager::class.java)
                    if (lm != null && lm.applicationLocales.toLanguageTags() != settings.appLanguage) {
                        lm.applicationLocales = android.os.LocaleList.forLanguageTags(settings.appLanguage)
                    }
                }
                val applied = resources.configuration.locales.get(0)?.language
                if (applied != null && applied != settings.appLanguage) {
                    recreate()
                }
            }
            AnisTheme(
                themeMode = settings.themeMode,
                accentTheme = settings.accentTheme,
                arabicFontChoice = settings.uiFontChoice,
                fontScale = settings.fontScale,
                glassIntensity = settings.glassIntensity
            ) {
                if (!settings.welcomeSeen) {
                    WelcomeScreen(
                        onDone = {
                            lifecycleScope.launch { app.preferencesRepo.updateWelcomeSeen(true) }
                        }
                    )
                    return@AnisTheme
                }
                AnisAppShell(
                    app = app,
                    mainVm = mainVm,
                    quranVm = quranVm,
                    recitersVm = recitersVm,
                    pendingNavTarget = pendingNavTarget.value,
                    onConsumeNavTarget = { pendingNavTarget.value = null }
                )
            }
        }
    }

    /**
     * The stored language decides the resources every activity context loads, on every release.
     * The language value is mirrored into SharedPreferences by the preferences repository because
     * this runs before the DataStore flow can be read.
     */
    override fun attachBaseContext(newBase: android.content.Context) {
        val lang = newBase.getSharedPreferences("anis_locale", android.content.Context.MODE_PRIVATE)
            .getString("lang", "ar") ?: "ar"
        val locale = java.util.Locale.forLanguageTag(lang)
        val config = android.content.res.Configuration(newBase.resources.configuration)
        config.setLocale(locale)
        config.setLayoutDirection(locale)
        super.attachBaseContext(newBase.createConfigurationContext(config))
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        pendingNavTarget.value = intent.getStringExtra("anis_nav_target")
    }
}

private data class BottomNavTab(
    val label: String,
    @DrawableRes val selectedIconRes: Int,
    @DrawableRes val unselectedIconRes: Int,
    val route: AnisRoute,
    val testTag: String
)

@Composable
fun AnisAppShell(
    app: AnisApplication,
    mainVm: MainViewModel,
    quranVm: QuranViewModel,
    recitersVm: RecitersViewModel,
    pendingNavTarget: String? = null,
    onConsumeNavTarget: () -> Unit = {}
) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentDest = backStackEntry?.destination
    val audioState by mainVm.audioState.collectAsStateWithLifecycle()
    val ambientState by mainVm.ambientState.collectAsStateWithLifecycle()
    var showFullPlayer by remember { mutableStateOf(false) }

    val bottomTabs = listOf(
        // Home sits in the raised centre slot; the list reads right to left in Arabic.
        BottomNavTab(stringResource(R.string.nav_listen), R.drawable.ic3_nav_listen, R.drawable.ic3_nav_listen_off, AnisRoute.Listen, "nav_listen"),
        BottomNavTab(stringResource(R.string.nav_library_bar), R.drawable.ic3_nav_library, R.drawable.ic3_nav_library_off, AnisRoute.Library, "nav_library"),
        BottomNavTab(stringResource(R.string.nav_home), R.drawable.ic3_nav_home, R.drawable.ic3_nav_home_off, AnisRoute.Home, "nav_home"),
        BottomNavTab(stringResource(R.string.nav_prayer), R.drawable.ic3_nav_prayer, R.drawable.ic3_nav_prayer_off, AnisRoute.Prayer, "nav_prayer"),
        BottomNavTab(stringResource(R.string.nav_favourites), R.drawable.ic3_nav_fav, R.drawable.ic3_nav_fav_off, AnisRoute.Favourites, "nav_favourites")
    )

    val showTopLevelNav = currentDest == null ||
        currentDest.hasRoute<AnisRoute.Home>() ||
        currentDest.hasRoute<AnisRoute.Quran>() ||
        currentDest.hasRoute<AnisRoute.Prayer>() ||
        currentDest.hasRoute<AnisRoute.Azkar>() ||
        currentDest.hasRoute<AnisRoute.Library>() ||
        currentDest.hasRoute<AnisRoute.Listen>() ||
        currentDest.hasRoute<AnisRoute.Favourites>()

    fun isTabSelected(tab: BottomNavTab): Boolean = when (tab.route) {
        is AnisRoute.Home -> currentDest?.hasRoute<AnisRoute.Home>() == true
        is AnisRoute.Quran -> currentDest?.hasRoute<AnisRoute.Quran>() == true
        is AnisRoute.Prayer -> currentDest?.hasRoute<AnisRoute.Prayer>() == true
        is AnisRoute.Azkar -> currentDest?.hasRoute<AnisRoute.Azkar>() == true
        is AnisRoute.Library -> currentDest?.hasRoute<AnisRoute.Library>() == true
        is AnisRoute.Listen -> currentDest?.hasRoute<AnisRoute.Listen>() == true
        is AnisRoute.Favourites -> currentDest?.hasRoute<AnisRoute.Favourites>() == true
        else -> false
    }

    fun navigateTopTab(route: AnisRoute) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    val isListenScreen = currentDest?.hasRoute<AnisRoute.Listen>() == true
    val showMiniPlayer = (audioState.isVisible || ambientState.anyAmbientPlaying) && !isListenScreen

    LaunchedEffect(pendingNavTarget) {
        val target = pendingNavTarget ?: return@LaunchedEffect
        when {
            target == "listen" -> navController.navigate(AnisRoute.Listen) { launchSingleTop = true }
            target == "prayer" -> navigateTopTab(AnisRoute.Prayer)
            target == "quran" -> navigateTopTab(AnisRoute.Quran)
            target == "qibla" -> navController.navigate(AnisRoute.Qibla) { launchSingleTop = true }
            target.startsWith("azkar:") -> {
                val cat = target.substringAfter("azkar:")
                navController.navigate(AnisRoute.Azkar(cat)) { launchSingleTop = true }
            }
            target.startsWith("quran_reader:") -> {
                val parts = target.split(":")
                val surah = parts.getOrNull(1)?.toIntOrNull() ?: 1
                val ayah = parts.getOrNull(2)?.toIntOrNull() ?: 1
                navController.navigate(AnisRoute.QuranReader(surah, ayah)) { launchSingleTop = true }
            }
        }
        onConsumeNavTarget()
    }

    AnisGlassBackdrop {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val isCompact = maxWidth < 600.dp
            val bottomOverlayPadding = when {
                isCompact && showTopLevelNav && showMiniPlayer -> 218.dp
                isCompact && showTopLevelNav -> 140.dp
                isCompact && showMiniPlayer -> 94.dp
                else -> 16.dp
            }

            CompositionLocalProvider(LocalAnisBottomOverlayPadding provides bottomOverlayPadding) {
                Box(modifier = Modifier.fillMaxSize()) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .statusBarsPadding()
                    ) {
                        if (!isCompact && showTopLevelNav) {
                            val tokens = AnisThemeTokens.colors
                            NavigationRail(
                                containerColor = tokens.navBarGlassFill,
                                modifier = Modifier
                                    .fillMaxHeight()
                                    .navigationBarsPadding()
                                    .border(
                                        width = 1.dp,
                                        color = tokens.glassBorderBottom
                                    )
                            ) {
                                Spacer(modifier = Modifier.height(12.dp))
                                bottomTabs.forEach { tab ->
                                    val selected = isTabSelected(tab)
                                    NavigationRailItem(
                                        selected = selected,
                                        onClick = { navigateTopTab(tab.route) },
                                        icon = {
                                            Image(
                                                painter = painterResource(
                                                    id = if (selected) tab.selectedIconRes else tab.unselectedIconRes
                                                ),
                                                contentDescription = tab.label,
                                                modifier = Modifier.size(28.dp)
                                            )
                                        },
                                        label = { Text(tab.label) },
                                        modifier = Modifier.testTag(tab.testTag),
                                        colors = NavigationRailItemDefaults.colors(
                                            selectedIconColor = tokens.gold,
                                            selectedTextColor = tokens.gold,
                                            indicatorColor = tokens.navBarActivePill,
                                            unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                            unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    )
                                }
                            }
                        }

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight(),
                            contentAlignment = Alignment.TopCenter
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxHeight()
                                    .widthIn(max = 760.dp)
                                    .fillMaxWidth()
                            ) {
                                Box(modifier = Modifier.weight(1f)) {
                                    NavHost(
                                        navController = navController,
                                        startDestination = AnisRoute.Home,
                                        enterTransition = {
                                            fadeIn(animationSpec = tween(220)) +
                                                scaleIn(initialScale = 0.96f, animationSpec = tween(220))
                                        },
                                        exitTransition = {
                                            fadeOut(animationSpec = tween(170))
                                        },
                                        popEnterTransition = {
                                            fadeIn(animationSpec = tween(220)) +
                                                scaleIn(initialScale = 0.97f, animationSpec = tween(220))
                                        },
                                        popExitTransition = {
                                            fadeOut(animationSpec = tween(180)) +
                                                scaleOut(targetScale = 0.96f, animationSpec = tween(180))
                                        }
                                    ) {
                                composable<AnisRoute.Home> {
                                    HomeScreen(
                                        mainVm = mainVm,
                                        onOpenQuran = { navigateTopTab(AnisRoute.Quran) },
                                        onOpenSurah = { surah, ayah ->
                                            navController.navigate(AnisRoute.QuranReader(surah, ayah))
                                        },
                                        onOpenAzkar = { cat ->
                                            navController.navigate(AnisRoute.Azkar(cat))
                                        },
                                        onOpenQibla = { navController.navigate(AnisRoute.Qibla) },
                                        onOpenTasbih = { navController.navigate(AnisRoute.Tasbih) },
                                        onOpenReciters = { navController.navigate(AnisRoute.Reciters) },
                                        onOpenReciterDetail = { id -> navController.navigate(AnisRoute.ReciterDetail(id)) },
                                        onOpenRadio = { navController.navigate(AnisRoute.Radio) },
                                        onOpenDownloads = { navController.navigate(AnisRoute.Downloads) },
                                        onOpenPrayer = { navigateTopTab(AnisRoute.Prayer) },
                                        onOpenSearch = { navController.navigate(AnisRoute.Search) },
                                        onOpenSettings = { navController.navigate(AnisRoute.Settings) },
                                        onOpenListen = { navController.navigate(AnisRoute.Listen) { launchSingleTop = true } }
                                    )
                                }

                                composable<AnisRoute.Quran> {
                                    if (!isCompact) {
                                        // Wide screens: surah list beside the reader (master/detail).
                                        var wideSelection by remember { mutableStateOf<Pair<Int, Int>?>(null) }
                                        Row(modifier = Modifier.fillMaxSize()) {
                                            Box(
                                                modifier = Modifier
                                                    .weight(0.42f)
                                                    .fillMaxHeight()
                                                    .border(1.dp, mihrabHairline())
                                            ) {
                                                QuranScreen(
                                                    app = app,
                                                    mainVm = mainVm,
                                                    quranVm = quranVm,
                                                    onOpenSurah = { surah, ayah -> wideSelection = surah to ayah },
                                                    onOpenReciters = { navController.navigate(AnisRoute.Reciters) }
                                                )
                                            }
                                            Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                                                val selection = wideSelection
                                                if (selection == null) {
                                                    com.example.ui.components.MihrabErrorState(
                                                        title = "اختر سورة",
                                                        message = "ستظهر قراءة السورة هنا بجانب القائمة.",
                                                        modifier = Modifier.align(Alignment.Center)
                                                    )
                                                } else {
                                                    QuranReaderScreen(
                                                        app = app,
                                                        mainVm = mainVm,
                                                        quranVm = quranVm,
                                                        surahNumber = selection.first,
                                                        targetAyah = selection.second,
                                                        onBack = { wideSelection = null }
                                                    )
                                                }
                                            }
                                        }
                                    } else {
                                        QuranScreen(
                                            app = app,
                                            mainVm = mainVm,
                                            quranVm = quranVm,
                                            onOpenSurah = { surah, ayah ->
                                                navController.navigate(AnisRoute.QuranReader(surah, ayah))
                                            },
                                            onOpenReciters = { navController.navigate(AnisRoute.Reciters) }
                                        )
                                    }
                                }

                                composable<AnisRoute.QuranReader> { entry ->
                                    val args = entry.toRoute<AnisRoute.QuranReader>()
                                    QuranReaderScreen(
                                        app = app,
                                        mainVm = mainVm,
                                        quranVm = quranVm,
                                        surahNumber = args.surahNumber,
                                        targetAyah = args.targetAyah,
                                        onBack = { navController.popBackStack() }
                                    )
                                }

                                composable<AnisRoute.Prayer> {
                                    PrayerScreen(
                                        app = app,
                                        mainVm = mainVm,
                                        onOpenQibla = { navController.navigate(AnisRoute.Qibla) }
                                    )
                                }

                                composable<AnisRoute.Azkar> { entry ->
                                    val args = entry.toRoute<AnisRoute.Azkar>()
                                    AzkarScreen(
                                        app = app,
                                        mainVm = mainVm,
                                        initialCategoryKey = args.initialCategory
                                    )
                                }

                                composable<AnisRoute.Favourites> {
                                    FavouritesScreen(
                                        app = app,
                                        mainVm = mainVm,
                                        onOpenSurah = { surah, ayah ->
                                            navController.navigate(AnisRoute.QuranReader(surah, ayah))
                                        },
                                        onOpenAzkar = { cat ->
                                            navController.navigate(AnisRoute.Azkar(cat)) { launchSingleTop = true }
                                        }
                                    )
                                }
                                composable<AnisRoute.Library> {
                                    LibraryScreen(
                                        app = app,
                                        mainVm = mainVm,
                                        onOpenSurah = { surah, ayah ->
                                            navController.navigate(AnisRoute.QuranReader(surah, ayah))
                                        },
                                        onOpenReciter = { id ->
                                            navController.navigate(AnisRoute.ReciterDetail(id))
                                        },
                                        onOpenAzkar = { cat ->
                                            navController.navigate(AnisRoute.Azkar(cat))
                                        },
                                        onOpenDownloads = { navController.navigate(AnisRoute.Downloads) }
                                    )
                                }

                                composable<AnisRoute.Reciters> {
                                    RecitersScreen(
                                        app = app,
                                        mainVm = mainVm,
                                        recitersVm = recitersVm,
                                        onBack = { navController.popBackStack() },
                                        onOpenReciter = { id -> navController.navigate(AnisRoute.ReciterDetail(id)) }
                                    )
                                }

                                composable<AnisRoute.ReciterDetail> { entry ->
                                    val args = entry.toRoute<AnisRoute.ReciterDetail>()
                                    ReciterDetailScreen(
                                        app = app,
                                        mainVm = mainVm,
                                        recitersVm = recitersVm,
                                        reciterId = args.reciterId,
                                        onBack = { navController.popBackStack() }
                                    )
                                }

                                composable<AnisRoute.Downloads> {
                                    DownloadsScreen(
                                        app = app,
                                        mainVm = mainVm,
                                        onBack = { navController.popBackStack() }
                                    )
                                }

                                composable<AnisRoute.Tasbih> {
                                    TasbihScreen(
                                        app = app,
                                        mainVm = mainVm,
                                        onBack = { navController.popBackStack() }
                                    )
                                }

                                composable<AnisRoute.Qibla> {
                                    QiblaScreen(
                                        app = app,
                                        mainVm = mainVm,
                                        onBack = { navController.popBackStack() }
                                    )
                                }

                                composable<AnisRoute.Radio> {
                                    RadioScreen(
                                        app = app,
                                        mainVm = mainVm,
                                        recitersVm = recitersVm,
                                        onBack = { navController.popBackStack() }
                                    )
                                }

                                composable<AnisRoute.Search> {
                                    SearchScreen(
                                        mainVm = mainVm,
                                        onBack = { navController.popBackStack() },
                                        onNavigateResult = { res ->
                                            val parts = res.routeAction.split(":")
                                            when (parts.firstOrNull()) {
                                                "quran_reader" -> {
                                                    val s = parts.getOrNull(1)?.toIntOrNull() ?: 1
                                                    val a = parts.getOrNull(2)?.toIntOrNull() ?: 1
                                                    navController.navigate(AnisRoute.QuranReader(s, a))
                                                }
                                                "reciter_detail" -> {
                                                    val id = parts.getOrNull(1)?.toIntOrNull() ?: 0
                                                    navController.navigate(AnisRoute.ReciterDetail(id))
                                                }
                                                "azkar" -> {
                                                    navController.navigate(AnisRoute.Azkar(parts.getOrNull(1).orEmpty()))
                                                }
                                                "radio" -> navController.navigate(AnisRoute.Radio)
                                                "downloads" -> navController.navigate(AnisRoute.Downloads)
                                                "qibla" -> navController.navigate(AnisRoute.Qibla)
                                                "tasbih" -> navController.navigate(AnisRoute.Tasbih)
                                                "settings" -> navController.navigate(AnisRoute.Settings)
                                            }
                                        }
                                    )
                                }

                                composable<AnisRoute.Settings> {
                                    SettingsScreen(
                                        app = app,
                                        mainVm = mainVm,
                                        onBack = { navController.popBackStack() },
                                        onOpenDownloads = { navController.navigate(AnisRoute.Downloads) },
                                        onOpenPrayer = { navigateTopTab(AnisRoute.Prayer) }
                                    )
                                }

                                composable<AnisRoute.Listen> {
                                    ListeningV6Screen(
                                        app = app,
                                        mainVm = mainVm,
                                        onOpenReader = { surah, ayah ->
                                            navController.navigate(AnisRoute.QuranReader(surah, ayah))
                                        },
                                        onOpenReciters = { navController.navigate(AnisRoute.Reciters) },
                                        onOpenSettings = { navController.navigate(AnisRoute.Settings) },
                                        onOpenFullPlayer = { showFullPlayer = true },
                                        onOpenAmbient = { navController.navigate(AnisRoute.Ambient) },
                                        onShareSurah = { _, name ->
                                            val share = android.content.Intent(android.content.Intent.ACTION_SEND).apply {
                                                type = "text/plain"
                                                putExtra(android.content.Intent.EXTRA_TEXT, "$name — تطبيق أنيس")
                                            }
                                            val chooser = android.content.Intent.createChooser(share, "مشاركة")
                                                .addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK)
                                            app.startActivity(chooser)
                                        }
                                    )
                                }
                                composable<AnisRoute.Ambient> {
                                    AmbientPlayerScreen(
                                        app = app,
                                        mainVm = mainVm,
                                        onBack = { navController.popBackStack() },
                                        onOpenSettings = { navController.navigate(AnisRoute.Settings) },
                                        onOpenSyncedSurah = { surahNum ->
                                            if (surahNum in 1..114) {
                                                navController.navigate(AnisRoute.QuranReader(surahNum, 1))
                                            }
                                        }
                                    )
                                }
                            }
                        }

                            if (!isCompact && showMiniPlayer) {
                                MiniAudioPlayerBar(
                                    audioState = audioState,
                                    onTogglePlayPause = { app.audioManager.togglePlayPause() },
                                    onExpand = { navController.navigate(AnisRoute.Listen) { launchSingleTop = true } },
                                    onNext = { app.audioManager.skipToNext() },
                                    ambientActiveCount = ambientState.activeCount
                                )
                            }
                        }
                    }
                    }

                    if (isCompact && (showMiniPlayer || showTopLevelNav)) {
                        Column(
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .fillMaxWidth()
                        ) {
                            if (showMiniPlayer) {
                                MiniAudioPlayerBar(
                                    audioState = audioState,
                                    onTogglePlayPause = { app.audioManager.togglePlayPause() },
                                    onExpand = { navController.navigate(AnisRoute.Listen) { launchSingleTop = true } },
                                    onNext = { app.audioManager.skipToNext() },
                                    ambientActiveCount = ambientState.activeCount
                                )
                            }
                            if (showTopLevelNav) {
                                AnisFloatingNavBar(
                                    items = bottomTabs.map {
                                        FloatingNavItem(
                                            label = it.label,
                                            selectedIconRes = it.selectedIconRes,
                                            unselectedIconRes = it.unselectedIconRes,
                                            testTag = it.testTag
                                        )
                                    },
                                    selectedIndex = bottomTabs.indexOfFirst { isTabSelected(it) },
                                    onSelect = { index ->
                                        bottomTabs.getOrNull(index)?.let { navigateTopTab(it.route) }
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showFullPlayer) {
        FullAudioPlayerSheet(
            audioState = audioState,
            audioManager = app.audioManager,
            onDismiss = { showFullPlayer = false },
            onOpenSyncedSurah = { surahNum ->
                if (surahNum in 1..114) {
                    navController.navigate(AnisRoute.QuranReader(surahNum, 1))
                }
            }
        )
    }
}

@Composable
private fun AnisGlassBottomBar(
    tabs: List<BottomNavTab>,
    isSelected: (BottomNavTab) -> Boolean,
    onSelect: (BottomNavTab) -> Unit
) {
    MihrabBottomBar(
        tabs = tabs.map { tab ->
            MihrabTab(
                label = tab.label,
                icon = if (isSelected(tab)) tab.selectedIconRes else tab.unselectedIconRes,
                tag = tab.testTag
            )
        },
        selectedIndex = tabs.indexOfFirst { isSelected(it) },
        onSelect = { index -> tabs.getOrNull(index)?.let(onSelect) }
    )
}


