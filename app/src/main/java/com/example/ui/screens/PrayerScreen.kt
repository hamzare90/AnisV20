package com.example.ui.screens

import com.example.ui.errorText
import com.example.ui.cityLabel

import com.example.ui.displayName

import android.Manifest
import android.app.AlarmManager
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.NotificationsOff
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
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
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.AnisApplication
import com.example.R
import com.example.data.local.AdhanToneHelper
import com.example.data.local.QuranMetadata
import com.example.data.model.CalculationMethodOption
import com.example.data.model.PrayerType
import com.example.data.model.UiState
import com.example.notifications.PrayerScheduleWorker
import com.example.ui.components.AnisCard
import com.example.ui.components.AnisIconBadge
import com.example.ui.components.AnisSectionHeader
import com.example.ui.components.AnisTopBar
import com.example.ui.components.AniseDigits
import com.example.ui.components.anisFilterChipBorder
import com.example.ui.components.anisFilterChipColors
import com.example.ui.theme.PlexFamily
import com.example.ui.theme.AnisSpacing
import com.example.ui.theme.AnisThemeTokens
import com.example.ui.viewmodel.MainViewModel
import kotlinx.coroutines.launch
import kotlin.math.roundToInt
import androidx.compose.foundation.border
import com.example.ui.theme.MihrabArch
import com.example.ui.theme.MihrabOctagon
import com.example.ui.theme.MihrabSpace
import com.example.ui.theme.MihrabRadius
import com.example.ui.theme.mihrabHairline
import com.example.ui.theme.MihrabType
import com.example.ui.theme.mihrabGold
import com.example.ui.theme.mihrabGoldHairline
import com.example.ui.theme.mihrabSurface
import com.example.ui.theme.mihrabTextPrimary
import com.example.ui.theme.mihrabTextSecondary
import com.example.ui.theme.mihrabTextTertiary
import androidx.compose.ui.text.style.TextOverflow

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PrayerScreen(
    app: AnisApplication,
    mainVm: MainViewModel,
    onOpenQibla: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val settings by mainVm.settings.collectAsStateWithLifecycle()
    val prayerState by mainVm.prayerState.collectAsStateWithLifecycle()
    val countdown by mainVm.countdown.collectAsStateWithLifecycle()

    var showCitySheet by remember { mutableStateOf(false) }
    var showAdhanSettingsSheet by remember { mutableStateOf(false) }
    var showGlobalAdhanPicker by remember { mutableStateOf(false) }
    var selectedPrayerForTone by remember { mutableStateOf<PrayerType?>(null) }
    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            mainVm.detectLocationAndRefresh(context)
        }
    }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { _ -> }

    val alarmManager = remember(context) { context.getSystemService(AlarmManager::class.java) }
    var exactAlarmsAllowed by remember { mutableStateOf(Build.VERSION.SDK_INT < 31 || alarmManager.canScheduleExactAlarms()) }
    val exactAlarmLauncher = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) {
        exactAlarmsAllowed = Build.VERSION.SDK_INT < 31 || alarmManager.canScheduleExactAlarms()
        if (exactAlarmsAllowed) PrayerScheduleWorker.requestRefresh(context)
    }

    var selectedDate by remember { mutableStateOf<java.time.LocalDate?>(null) }
    val otherPrayerDays by mainVm.otherPrayerDays.collectAsStateWithLifecycle()
    val loadingPrayerDays by mainVm.loadingPrayerDays.collectAsStateWithLifecycle()
    val today = remember { java.time.LocalDate.now() }
    LaunchedEffect(selectedDate) {
        val day = selectedDate ?: return@LaunchedEffect
        if (day != today) mainVm.loadPrayerDay(prayerDayKey(day))
    }
    val bottomPadding = com.example.ui.theme.LocalAnisBottomOverlayPadding.current
    Box(modifier = Modifier.fillMaxSize()) {
        // The night scene belongs to the dark theme; light mode uses the plain theme backdrop.
        val sceneTokens = com.example.ui.theme.AnisThemeTokens.colors
        if (sceneTokens.isDark) {
            Image(
                painter = painterResource(R.drawable.scene_mountains),
                contentDescription = null,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop,
                alpha = 1f
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                Color(0xFF04100C).copy(alpha = 0.18f),
                                Color(0xFF04100C).copy(alpha = 0.40f),
                                Color(0xFF04100C).copy(alpha = 0.72f)
                            )
                        )
                    )
            )
        } else {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            listOf(sceneTokens.backgroundGradientTop, sceneTokens.backgroundGradientBottom)
                        )
                    )
            )
        }
    LazyColumn(
        modifier = Modifier.fillMaxSize().testTag("prayer_main_list"),
        contentPadding = PaddingValues(start = AnisSpacing.screenHorizontal, end = AnisSpacing.screenHorizontal, top = AnisSpacing.screenHorizontal, bottom = AnisSpacing.screenHorizontal + bottomPadding),
        verticalArrangement = Arrangement.spacedBy(AnisSpacing.listGap)
    ) {
        item {
            val tokens = AnisThemeTokens.colors
            AnisTopBar(
                title = stringResource(R.string.prayer_title),
                subtitle = cityLabel(settings.cityName, settings.cityEn),
                actions = {
                    Row(
                        modifier = Modifier
                            .height(40.dp)
                            .clip(RoundedCornerShape(20.dp))
                            .border(1.dp, mihrabGold().copy(alpha = 0.38f), RoundedCornerShape(20.dp))
                            .clickable { showAdhanSettingsSheet = true }
                            .padding(horizontal = 14.dp)
                            .testTag("prayer_clock_pill"),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = remember {
                                java.time.LocalTime.now().format(java.time.format.DateTimeFormatter.ofPattern("HH:mm"))
                            },
                            fontFamily = PlexFamily,
                            fontSize = 13.sp,
                            color = mihrabTextPrimary()
                        )
                        Spacer(Modifier.width(7.dp))
                        val pillGold = mihrabGold()
                        Canvas(modifier = Modifier.size(14.dp)) {
                            val r = size.minDimension / 2f
                            val c = androidx.compose.ui.geometry.Offset(r, r)
                            drawCircle(pillGold, radius = r - 1f, center = c, style = androidx.compose.ui.graphics.drawscope.Stroke(width = 1.6f))
                            drawLine(pillGold, c, androidx.compose.ui.geometry.Offset(r, r * 0.35f), strokeWidth = 1.6f)
                            drawLine(pillGold, c, androidx.compose.ui.geometry.Offset(r * 1.55f, r * 1.2f), strokeWidth = 1.6f)
                        }
                    }
                }
            )
        }

        // v9 hero: the arch holds the countdown; the next prayer sits under it, gold marks it.
        item {
            val dayData = (prayerState as? UiState.Success)?.data
            PrayerV9Hero(
                remaining = countdown.remainingFormatted.substringBeforeLast(':'),
                nextName = countdown.nextPrayer.displayName(),
                nextTime = AniseDigits(countdown.nextPrayerTime),
                sunriseTime = dayData?.timeFor(PrayerType.SUNRISE) ?: "--:--",
                ishaTime = dayData?.timeFor(PrayerType.ISHA) ?: "--:--"
            )
        }
        item {
            val todayDay = (prayerState as? UiState.Success)?.data
            val sel = selectedDate
            val isToday = sel == null || sel == today
            val shownDay = if (isToday) todayDay else sel?.let { otherPrayerDays[prayerDayKey(it)] }
            when {
                shownDay != null -> Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    if (!isToday && sel != null) {
                        Text(
                            text = stringResource(
                                R.string.prayer_selected_day,
                                sel.format(java.time.format.DateTimeFormatter.ofPattern("EEEE d MMMM", java.util.Locale.getDefault()))
                            ),
                            style = androidx.compose.material3.MaterialTheme.typography.labelMedium,
                            color = mihrabGold()
                        )
                    }
                    PrayerV9Timeline(
                        times = { shownDay.timeFor(it) },
                        next = if (isToday) countdown.nextPrayer else null
                    )
                }
                sel != null -> Text(
                    text = stringResource(
                        R.string.prayer_day_loading,
                        sel.format(java.time.format.DateTimeFormatter.ofPattern("EEEE", java.util.Locale.getDefault()))
                    ),
                    style = androidx.compose.material3.MaterialTheme.typography.bodyMedium,
                    color = mihrabGold()
                )
            }
        }
        item {
            val toneTitle = AdhanToneHelper.getTone(context, settings.defaultAdhanToneId).title
            val anyEnabled = PrayerType.entries.filter { it.isAdhanPrayer }.any { settings.isAdhanEnabled(it) }
            val bearing = remember(settings.latitude, settings.longitude) {
                runCatching { app.prayerRepo.calculateQiblaBearing(settings.latitude, settings.longitude).toFloat().roundToInt() }.getOrDefault(0)
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                PrayerV9AdhanCard(
                    toneTitle = toneTitle,
                    enabled = anyEnabled,
                    onClick = { showGlobalAdhanPicker = true },
                    modifier = Modifier.weight(1f)
                )
                PrayerV9QiblaCard(
                    bearing = bearing,
                    onClick = onOpenQibla,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        item {
            PrayerV9WeekStrip(
                today = today,
                selected = selectedDate,
                onSelect = { picked -> selectedDate = if (picked == today) null else picked }
            )
        }




        // Prayer List
        when (val state = prayerState) {
            is UiState.Loading -> {
                item {
                    Box(modifier = Modifier.fillMaxWidth().padding(24.dp), contentAlignment = Alignment.Center) {
                        Text(stringResource(R.string.prayer_calculating))
                    }
                }
            }

            is UiState.Error -> {
                item {
                    AnisCard {
                        Text(errorText(state))
                        Spacer(modifier = Modifier.height(8.dp))
                        Button(onClick = { mainVm.refreshPrayerTimes() }) {
                            Icon(Icons.Rounded.Refresh, contentDescription = null)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(stringResource(R.string.action_refresh))
                        }
                    }
                }
            }

            is UiState.Success -> {
            }
        }


        item { Spacer(modifier = Modifier.height(24.dp)) }
    }
    }

    if (showCitySheet) {
        ModalBottomSheet(onDismissRequest = { showCitySheet = false }) {
            LazyColumn(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(20.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    Text(stringResource(R.string.prayer_pick_city), style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(8.dp))
                }
                items(QuranMetadata.cityPresets) { preset ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .clickable {
                                mainVm.selectCityPreset(preset)
                                showCitySheet = false
                            }
                            .padding(horizontal = 12.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(preset.nameAr, style = MaterialTheme.typography.titleMedium)
                        Text(preset.countryEn, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
    }

    if (showAdhanSettingsSheet) {
        ModalBottomSheet(onDismissRequest = { showAdhanSettingsSheet = false }) {
            LazyColumn(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Text(stringResource(R.string.prayer_settings_sheet), style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                }
                item {
                    Text(stringResource(R.string.prayer_calc_method), fontWeight = FontWeight.SemiBold)
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        CalculationMethodOption.entries.forEach { method ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(
                                        if (settings.calculationMethodId == method.id) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f)
                                        else Color.Transparent
                                    )
                                    .clickable {
                                        scope.launch { app.preferencesRepo.updatePrayerSettings(methodId = method.id) }
                                    }
                                    .padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(method.arabicName, modifier = Modifier.weight(1f))
                                if (settings.calculationMethodId == method.id) {
                                    Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = AnisThemeTokens.colors.gold)
                                }
                            }
                        }
                    }
                }
                item {
                    Text(stringResource(R.string.prayer_asr_school), fontWeight = FontWeight.SemiBold)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = settings.asrSchool == 0,
                            onClick = { scope.launch { app.preferencesRepo.updatePrayerSettings(asrSchool = 0) } },
                            label = { Text(stringResource(R.string.prayer_school_standard)) },
                            colors = anisFilterChipColors(),
                            border = anisFilterChipBorder(settings.asrSchool == 0)
                        )
                        FilterChip(
                            selected = settings.asrSchool == 1,
                            onClick = { scope.launch { app.preferencesRepo.updatePrayerSettings(asrSchool = 1) } },
                            label = { Text(stringResource(R.string.prayer_school_hanafi)) },
                            colors = anisFilterChipColors(),
                            border = anisFilterChipBorder(settings.asrSchool == 1)
                        )
                    }
                }
                item {
                    Text(stringResource(R.string.prayer_pre_alert, settings.prePrayerAlertMinutes))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(0, 5, 10, 15, 20).forEach { min ->
                            FilterChip(
                                selected = settings.prePrayerAlertMinutes == min,
                                onClick = { scope.launch { app.preferencesRepo.updatePrayerSettings(prePrayerMinutes = min) } },
                                label = { Text(if (min == 0) stringResource(R.string.action_off) else stringResource(R.string.prayer_alert_minutes, min)) },
                                colors = anisFilterChipColors(),
                                border = anisFilterChipBorder(settings.prePrayerAlertMinutes == min)
                            )
                        }
                    }
                }
                item {
                    Text(stringResource(R.string.prayer_adhan_volume, (settings.adhanVolume * 100).toInt()))
                    Slider(
                        value = settings.adhanVolume,
                        onValueChange = { scope.launch { app.preferencesRepo.updatePrayerSettings(adhanVolume = it) } },
                        valueRange = 0.1f..1f
                    )
                }
                item {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text(stringResource(R.string.prayer_vibrate_only))
                        Switch(
                            checked = settings.adhanVibrationOnly,
                            onCheckedChange = { scope.launch { app.preferencesRepo.updatePrayerSettings(vibrationOnly = it) } }
                        )
                    }
                }
                item {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text(stringResource(R.string.prayer_dnd))
                        Switch(
                            checked = settings.respectDnd,
                            onCheckedChange = { scope.launch { app.preferencesRepo.updatePrayerSettings(respectDnd = it) } }
                        )
                    }
                }
                item { Text(stringResource(R.string.prayer_tones_per_prayer), fontWeight = FontWeight.SemiBold) }
                items(PrayerType.entries.filter { it.isAdhanPrayer }) { prayer ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable {
                                showAdhanSettingsSheet = false
                                selectedPrayerForTone = prayer
                            }
                            .padding(10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(prayer.displayName(), modifier = Modifier.weight(1f))
                        Text(
                            text = AdhanToneHelper.getTone(context, settings.toneForPrayer(prayer)).title,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                item {
                    OutlinedButton(
                        onClick = { showAdhanSettingsSheet = false; showGlobalAdhanPicker = true },
                        modifier = Modifier.testTag("open_adhan_picker_from_settings")
                    ) { Text(stringResource(R.string.prayer_choose_default_adhan)) }
                }
                item { Spacer(modifier = Modifier.height(4.dp)) }
        // Location & Permissions row
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                FilledTonalButton(
                    onClick = { locationPermissionLauncher.launch(Manifest.permission.ACCESS_COARSE_LOCATION) },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(MihrabRadius.pill),
                    colors = androidx.compose.material3.ButtonDefaults.filledTonalButtonColors(
                        containerColor = mihrabSurface(),
                        contentColor = mihrabTextPrimary()
                    ),
                    border = BorderStroke(1.dp, mihrabHairline())
                ) {
                    Icon(Icons.Rounded.MyLocation, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(stringResource(R.string.prayer_set_location))
                }
                OutlinedButton(
                    onClick = { showCitySheet = true },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, AnisThemeTokens.colors.gold.copy(alpha = 0.45f))
                ) {
                    Icon(Icons.Rounded.LocationOn, contentDescription = null, modifier = Modifier.size(18.dp), tint = AnisThemeTokens.colors.gold)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(stringResource(R.string.prayer_change_city))
                }
            }
        }
                item { Spacer(modifier = Modifier.height(8.dp)) }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && !exactAlarmsAllowed) item {
            AnisCard(contentPadding = PaddingValues(14.dp), modifier = Modifier.testTag("prayer_exact_alarm_permission")) {
                Text(stringResource(R.string.prayer_exact_alarm_title), style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                Text(stringResource(R.string.prayer_exact_alarm_body),
                    style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                TextButton(onClick = {
                    runCatching { exactAlarmLauncher.launch(Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM,
                        Uri.parse("package:${context.packageName}"))) }
                }) { Text(stringResource(R.string.prayer_open_alert_settings), color = MaterialTheme.colorScheme.secondary) }
            }
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            item {
                AnisCard(
                    onClick = { notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS) },
                    contentPadding = PaddingValues(14.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        AnisIconBadge(
                            icon = Icons.Rounded.NotificationsActive,
                            accentColor = AnisThemeTokens.colors.gold,
                            size = 40.dp
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = stringResource(R.string.prayer_enable_notifications),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
            }
        }
    }

    if (showGlobalAdhanPicker || selectedPrayerForTone != null) {
        val prayer = selectedPrayerForTone
        AdhanPickerSheet(
            settings = settings,
            prayer = prayer,
            onDismiss = { showGlobalAdhanPicker = false; selectedPrayerForTone = null },
            onSelect = { id -> scope.launch {
                if (prayer != null) app.preferencesRepo.setAdhanToneForPrayer(prayer, id)
                else if (id != null) app.preferencesRepo.setDefaultAdhanTone(id)
            } },
            onOffset = { offset -> if (prayer != null) scope.launch { app.preferencesRepo.updatePrayerOffset(prayer, offset) } }
        )
    }
}

/** Cache key for a day of the week strip, matching PrayerRepository's dd-MM-yyyy keys. */
private fun prayerDayKey(day: java.time.LocalDate): String =
    String.format(java.util.Locale.US, "%02d-%02d-%04d", day.dayOfMonth, day.monthValue, day.year)
