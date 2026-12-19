package com.example.ui.screens

import com.example.ui.cityLabel

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Alarm
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CleaningServices
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.CloudDownload
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.TextFields
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.AnisApplication
import com.example.ui.components.AnisCard
import com.example.ui.components.AnisIconBadge
import com.example.ui.components.AnisTopBar
import com.example.ui.components.anisFilterChipBorder
import com.example.ui.components.anisFilterChipColors
import com.example.ui.displayLabel
import com.example.ui.theme.AccentTheme
import com.example.ui.theme.AnisThemeTokens
import com.example.ui.theme.ArabicFontChoice
import com.example.ui.theme.LocalAnisBottomOverlayPadding
import com.example.ui.theme.ThemeMode
import com.example.ui.viewmodel.MainViewModel
import kotlinx.coroutines.launch
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material.icons.rounded.Save
import androidx.compose.ui.res.stringResource
import com.example.R

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(
    app: AnisApplication,
    mainVm: MainViewModel,
    onBack: () -> Unit,
    onOpenDownloads: () -> Unit,
    onOpenPrayer: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val settings by mainVm.settings.collectAsStateWithLifecycle()
    val bottomPadding = LocalAnisBottomOverlayPadding.current
    val tokens = AnisThemeTokens.colors

    // Settings export / import through the system file picker.
    val exportLauncher = androidx.activity.compose.rememberLauncherForActivityResult(
        androidx.activity.result.contract.ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        scope.launch {
            val ok = runCatching {
                context.contentResolver.openOutputStream(uri)?.use { out ->
                    out.write(com.example.data.preferences.SettingsBackup.toJson(settings).toByteArray())
                } != null
            }.getOrDefault(false)
            Toast.makeText(context, if (ok) context.getString(R.string.toast_export_ok) else context.getString(R.string.toast_export_fail), Toast.LENGTH_SHORT).show()
        }
    }
    val importLauncher = androidx.activity.compose.rememberLauncherForActivityResult(
        androidx.activity.result.contract.ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        scope.launch {
            val text = runCatching {
                context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
            }.getOrNull()
            val ok = text != null && com.example.data.preferences.SettingsBackup.apply(app.preferencesRepo, text)
            Toast.makeText(context, if (ok) context.getString(R.string.toast_import_ok) else context.getString(R.string.toast_import_invalid), Toast.LENGTH_SHORT).show()
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize().testTag("settings_list"),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 16.dp + bottomPadding),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            AnisTopBar(title = stringResource(R.string.settings_title), subtitle = stringResource(R.string.settings_subtitle), onBack = onBack)
        }

        // Theme Mode
        item {
            AnisCard {
                SettingsSectionHeader(icon = Icons.Rounded.DarkMode, title = stringResource(R.string.settings_appearance))
                Spacer(modifier = Modifier.height(10.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    ThemeMode.entries.forEach { mode ->
                        val selected = settings.themeMode == mode
                        FilterChip(
                            selected = selected,
                            onClick = { scope.launch { app.preferencesRepo.updateThemeMode(mode) } },
                            label = { Text(mode.displayLabel()) },
                            colors = anisFilterChipColors(),
                            border = anisFilterChipBorder(selected),
                            modifier = Modifier.testTag("theme_mode_${mode.key}")
                        )
                    }
                }
            }
        }

        // Accent Palette & Glassmorphism Intensity
        item {
            AnisCard {
                SettingsSectionHeader(icon = Icons.Rounded.Palette, title = stringResource(R.string.settings_palette))
                Spacer(modifier = Modifier.height(10.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    AccentTheme.entries.forEach { accent ->
                        val selected = settings.accentTheme == accent
                        FilterChip(
                            selected = selected,
                            onClick = { scope.launch { app.preferencesRepo.updateAccentTheme(accent) } },
                            label = { Text(accent.displayLabel()) },
                            colors = anisFilterChipColors(),
                            border = anisFilterChipBorder(selected)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(R.string.settings_glass_intensity),
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.Medium
                    )
                    Text(
                        text = "${(settings.glassIntensity * 100).toInt()}%",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = tokens.gold
                    )
                }
                Slider(
                    value = settings.glassIntensity,
                    onValueChange = { scope.launch { app.preferencesRepo.updateGlassIntensity(it) } },
                    valueRange = 0.35f..1.0f,
                    colors = SliderDefaults.colors(
                        thumbColor = tokens.gold,
                        activeTrackColor = tokens.gold,
                        inactiveTrackColor = tokens.glassBorderBottom
                    ),
                    modifier = Modifier.testTag("glass_intensity_slider")
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = stringResource(R.string.settings_glass_high),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = stringResource(R.string.settings_glass_transparent),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // Typography & Scale
        item {
            AnisCard {
                SettingsSectionHeader(icon = Icons.Rounded.TextFields, title = stringResource(R.string.settings_fonts))
                Spacer(modifier = Modifier.height(10.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    ArabicFontChoice.entries.forEach { font ->
                        val selected = settings.uiFontChoice == font
                        FilterChip(
                            selected = selected,
                            onClick = { scope.launch { app.preferencesRepo.updateUiFont(font) } },
                            label = { Text(font.displayLabel()) },
                            colors = anisFilterChipColors(),
                            border = anisFilterChipBorder(selected)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(stringResource(R.string.settings_ui_font_size), fontWeight = FontWeight.Medium)
                    Text(
                        text = "${(settings.fontScale * 100).toInt()}%",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = tokens.gold
                    )
                }
                Slider(
                    value = settings.fontScale,
                    onValueChange = { scope.launch { app.preferencesRepo.updateFontScale(it) } },
                    valueRange = 0.85f..1.25f,
                    colors = SliderDefaults.colors(
                        thumbColor = tokens.gold,
                        activeTrackColor = tokens.gold,
                        inactiveTrackColor = tokens.glassBorderBottom
                    )
                )
            }
        }

        // Language preference
        item {
            AnisCard {
                SettingsSectionHeader(icon = Icons.Rounded.Language, title = stringResource(R.string.settings_language))
                Spacer(modifier = Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    val arabicSelected = settings.appLanguage != "en"
                    FilterChip(
                        selected = arabicSelected,
                        onClick = { scope.launch { app.preferencesRepo.updateLanguage("ar") } },
                        label = { Text(stringResource(R.string.settings_language_arabic)) },
                        modifier = Modifier.testTag("settings_language_ar"),
                        colors = anisFilterChipColors(),
                        border = anisFilterChipBorder(arabicSelected)
                    )
                    val englishSelected = settings.appLanguage == "en"
                    FilterChip(
                        selected = englishSelected,
                        onClick = { scope.launch { app.preferencesRepo.updateLanguage("en") } },
                        label = { Text(stringResource(R.string.settings_language_english)) },
                        modifier = Modifier.testTag("settings_language_en"),
                        colors = anisFilterChipColors(),
                        border = anisFilterChipBorder(englishSelected)
                    )
                }
            }
        }

        // Automatic Worship Reminders (Morning/Evening Azkar + Friday Al-Kahf)
        item {
            AnisCard(
                modifier = Modifier.testTag("settings_worship_reminders_card"),
                borderColor = tokens.gold.copy(alpha = 0.36f)
            ) {
                SettingsSectionHeader(icon = Icons.Rounded.Alarm, title = stringResource(R.string.settings_azkar_reminders))
                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(stringResource(R.string.settings_morning_reminder), fontWeight = FontWeight.SemiBold)
                        Text(
                            text = stringResource(R.string.settings_at_morning, String.format(java.util.Locale.US, "%02d:%02d", settings.morningAzkarHour, settings.morningAzkarMinute)),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = settings.azkarDailyReminderEnabled && settings.morningAzkarEnabled,
                        onCheckedChange = {
                            scope.launch { app.preferencesRepo.updateWorshipReminders(morningEnabled = it) }
                        }
                    )
                }
                if (settings.azkarDailyReminderEnabled && settings.morningAzkarEnabled) {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        listOf(6 to 0, 6 to 30, 7 to 30).forEach { (h, m) ->
                            val selected = settings.morningAzkarHour == h && settings.morningAzkarMinute == m
                            FilterChip(
                                selected = selected,
                                onClick = { scope.launch { app.preferencesRepo.updateWorshipReminders(morningHour = h, morningMinute = m) } },
                                label = { Text(stringResource(R.string.settings_minutes_short, String.format(java.util.Locale.US, "%02d:%02d", h, m))) },
                                colors = anisFilterChipColors(),
                                border = anisFilterChipBorder(selected)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(stringResource(R.string.settings_evening_reminder), fontWeight = FontWeight.SemiBold)
                        Text(
                            text = stringResource(R.string.settings_at_evening, String.format(java.util.Locale.US, "%02d:%02d", settings.eveningAzkarHour, settings.eveningAzkarMinute)),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = settings.azkarDailyReminderEnabled && settings.eveningAzkarEnabled,
                        onCheckedChange = {
                            scope.launch { app.preferencesRepo.updateWorshipReminders(eveningEnabled = it) }
                        }
                    )
                }
                if (settings.azkarDailyReminderEnabled && settings.eveningAzkarEnabled) {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        listOf(17 to 0, 17 to 30, 18 to 30).forEach { (h, m) ->
                            val selected = settings.eveningAzkarHour == h && settings.eveningAzkarMinute == m
                            FilterChip(
                                selected = selected,
                                onClick = { scope.launch { app.preferencesRepo.updateWorshipReminders(eveningHour = h, eveningMinute = m) } },
                                label = { Text("${String.format(java.util.Locale.US, "%02d:%02d", h, m)}") },
                                colors = anisFilterChipColors(),
                                border = anisFilterChipBorder(selected)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(stringResource(R.string.settings_friday_kahf), fontWeight = FontWeight.SemiBold)
                        Text(
                            text = stringResource(R.string.settings_friday_at, String.format(java.util.Locale.US, "%02d:%02d", settings.fridayKahfHour, settings.fridayKahfMinute)),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = settings.fridayKahfEnabled,
                        onCheckedChange = {
                            scope.launch { app.preferencesRepo.updateWorshipReminders(fridayKahfEnabled = it) }
                        }
                    )
                }
            }
        }

        // Quick Links: Prayer & Adhan, Downloads & Storage, Cache
        item {
            AnisCard(onClick = onOpenPrayer) {
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    AnisIconBadge(icon = Icons.Rounded.NotificationsActive, accentColor = tokens.gold, size = 42.dp)
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(stringResource(R.string.settings_prayer_section), fontWeight = FontWeight.Bold)
                        Text(stringResource(R.string.settings_current_city, cityLabel(settings.cityName, settings.cityEn)), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }

        item {
            AnisCard(onClick = onOpenDownloads) {
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    AnisIconBadge(icon = Icons.Rounded.Download, accentColor = tokens.gold, size = 42.dp)
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(stringResource(R.string.settings_downloads_section), fontWeight = FontWeight.Bold)
                        Text(stringResource(R.string.settings_storage_used, formatBytes(app.downloadManager.getUsedStorageBytes())), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }

        item {
            AnisCard {
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    AnisIconBadge(icon = Icons.Rounded.CloudDownload, accentColor = tokens.gold, size = 42.dp)
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(stringResource(R.string.settings_wifi_only_title), fontWeight = FontWeight.Bold)
                        Text(
                            stringResource(R.string.settings_wifi_only_body),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = settings.wifiOnlyDownloads,
                        onCheckedChange = { scope.launch { app.preferencesRepo.updateWifiOnlyDownloads(it) } },
                        modifier = Modifier.testTag("wifi_only_downloads_switch")
                    )
                }
            }
        }

        item {
            AnisCard {
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    AnisIconBadge(icon = Icons.Rounded.Save, accentColor = tokens.gold, size = 42.dp)
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(stringResource(R.string.settings_backup), fontWeight = FontWeight.Bold)
                        Text(
                            stringResource(R.string.settings_backup_body),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    FilledTonalButton(
                        onClick = { exportLauncher.launch("anis-settings.json") },
                        modifier = Modifier.weight(1f).testTag("settings_export_backup")
                    ) { Text(stringResource(R.string.action_export)) }
                    OutlinedButton(
                        onClick = { importLauncher.launch(arrayOf("application/json", "text/plain", "*/*")) },
                        modifier = Modifier.weight(1f).testTag("settings_import_backup")
                    ) { Text(stringResource(R.string.action_import)) }
                }
            }
        }

        item {
            AnisCard(onClick = {
                scope.launch {
                    app.libraryRepo.clearCaches()
                    Toast.makeText(context, context.getString(R.string.toast_cache_cleared), Toast.LENGTH_SHORT).show()
                }
            }) {
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    AnisIconBadge(icon = Icons.Rounded.CleaningServices, accentColor = MaterialTheme.colorScheme.secondary, size = 42.dp)
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(stringResource(R.string.settings_privacy), fontWeight = FontWeight.Bold)
                        Text(stringResource(R.string.settings_privacy_body), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }

        // About App
        item {
            AnisCard(borderColor = tokens.gold.copy(alpha = 0.34f)) {
                SettingsSectionHeader(icon = Icons.Rounded.Info, title = stringResource(R.string.settings_about_title))
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = stringResource(R.string.settings_about_body),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = tokens.gold)
                    Text(stringResource(R.string.settings_version), style = MaterialTheme.typography.labelSmall, color = tokens.gold)
                }
            }
        }

        item { Spacer(modifier = Modifier.height(24.dp)) }
    }
}

@Composable
private fun SettingsSectionHeader(icon: ImageVector, title: String) {
    val tokens = AnisThemeTokens.colors
    Row(verticalAlignment = Alignment.CenterVertically) {
        AnisIconBadge(icon = icon, accentColor = tokens.gold, size = 38.dp)
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )
    }
}
