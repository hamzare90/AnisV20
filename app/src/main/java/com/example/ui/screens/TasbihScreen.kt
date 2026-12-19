package com.example.ui.screens

import androidx.compose.ui.res.stringResource

import android.media.AudioManager
import android.media.ToneGenerator
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.AnisApplication
import com.example.R
import com.example.data.local.AzkarData
import com.example.ui.components.AnisCard
import com.example.ui.components.AnisIconBadge
import com.example.ui.components.AnisTopBar
import com.example.ui.components.anisFilterChipBorder
import com.example.ui.components.anisFilterChipColors
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.AnisThemeTokens
import com.example.ui.viewmodel.MainViewModel
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TasbihScreen(
    app: AnisApplication,
    mainVm: MainViewModel,
    onBack: () -> Unit
) {
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val settings by mainVm.settings.collectAsStateWithLifecycle()
    val tasbihCompleteLabel = stringResource(R.string.tasbih_complete, settings.tasbihTarget)
    val logs by mainVm.tasbihLogs.collectAsStateWithLifecycle()

    val toneGen = remember {
        runCatching { ToneGenerator(AudioManager.STREAM_MUSIC, 40) }.getOrNull()
    }
    DisposableEffect(Unit) {
        onDispose { runCatching { toneGen?.release() } }
    }

    val tokens = AnisThemeTokens.colors
    val targets = listOf(33, 99, 100, 1000)
    val progress = (settings.tasbihCount.toFloat() / settings.tasbihTarget.coerceAtLeast(1).toFloat()).coerceIn(0f, 1f)
    val primaryColor = MaterialTheme.colorScheme.primary
    val goldColor = tokens.gold
    val trackColor = tokens.glassBorderBottom

    val bottomPadding = com.example.ui.theme.LocalAnisBottomOverlayPadding.current
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 16.dp + bottomPadding),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            AnisTopBar(
                title = stringResource(R.string.tasbih_title),
                subtitle = stringResource(R.string.tasbih_subtitle),
                onBack = onBack,
                actions = {
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = tokens.glassFillTop,
                        border = BorderStroke(1.dp, Brush.linearGradient(listOf(tokens.glassBorderTop, tokens.glassBorderBottom)))
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(
                                onClick = {
                                    scope.launch {
                                        app.preferencesRepo.updateTasbih(vibrate = !settings.tasbihVibrate)
                                    }
                                },
                                modifier = Modifier.minimumInteractiveComponentSize()
                            ) {
                                Icon(
                                    Icons.Rounded.Vibration,
                                    contentDescription = stringResource(R.string.cd_vibration),
                                    tint = if (settings.tasbihVibrate) goldColor else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            IconButton(
                                onClick = {
                                    scope.launch {
                                        app.preferencesRepo.updateTasbih(sound = !settings.tasbihSound)
                                    }
                                },
                                modifier = Modifier.minimumInteractiveComponentSize()
                            ) {
                                Icon(
                                    Icons.Rounded.VolumeUp,
                                    contentDescription = stringResource(R.string.cd_sound),
                                    tint = if (settings.tasbihSound) goldColor else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            )
        }

        // Suggested Zikr presets
        item {
            // Wrapping row: each preset chip is as wide as its own text, nothing is cut off.
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                AzkarData.tasbihPresets.forEach { preset ->
                    val selected = settings.tasbihZikr == preset
                    FilterChip(
                        selected = selected,
                        onClick = { scope.launch { app.preferencesRepo.updateTasbih(zikr = preset) } },
                        label = { Text(preset, maxLines = 1) },
                        colors = anisFilterChipColors(),
                        border = anisFilterChipBorder(selected)
                    )
                }
            }
        }

        // Main Tactile Ring Counter
        item {
            AnisCard(borderColor = goldColor.copy(alpha = 0.42f)) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Text(
                        text = settings.tasbihZikr,
                        fontFamily = AmiriFontFamily,
                        style = MaterialTheme.typography.headlineMedium,
                        color = goldColor,
                        textAlign = TextAlign.Center
                    )

                    Box(
                        modifier = Modifier
                            .size(230.dp)
                            .clip(CircleShape)
                            .clickable {
                                if (settings.tasbihVibrate) {
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                }
                                if (settings.tasbihSound) {
                                    runCatching { toneGen?.startTone(ToneGenerator.TONE_PROP_BEEP, 35) }
                                }
                                val next = settings.tasbihCount + 1
                                scope.launch {
                                    app.preferencesRepo.updateTasbih(count = next)
                                    if (next == settings.tasbihTarget) {
                                        app.libraryRepo.addTasbihLog(settings.tasbihZikr, next, settings.tasbihTarget)
                                        app.libraryRepo.logActivity(
                                            title = tasbihCompleteLabel,
                                            subtitle = settings.tasbihZikr,
                                            type = "TASBIH"
                                        )
                                    }
                                }
                            }
                            .testTag("tasbih_tap_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize().padding(12.dp)) {
                            val stroke = Stroke(width = 14.dp.toPx(), cap = StrokeCap.Round)
                            drawArc(
                                color = trackColor,
                                startAngle = -90f,
                                sweepAngle = 360f,
                                useCenter = false,
                                style = stroke
                            )
                            drawArc(
                                color = goldColor,
                                startAngle = -90f,
                                sweepAngle = 360f * progress,
                                useCenter = false,
                                style = stroke
                            )
                        }
                        Surface(
                            shape = CircleShape,
                            color = Color.Transparent,
                            border = BorderStroke(1.2.dp, goldColor.copy(alpha = 0.50f)),
                            modifier = Modifier.size(168.dp)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        Brush.linearGradient(
                                            if (tokens.isDark) {
                                                listOf(Color(0xFF194238).copy(alpha = 0.72f), Color(0xFF0C241F).copy(alpha = 0.85f))
                                            } else {
                                                listOf(Color(0xFFFCF6E6), Color(0xFFF1E3C3))
                                            }
                                        )
                                    ),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Text(
                                    text = "${settings.tasbihCount}",
                                    style = MaterialTheme.typography.displayLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = stringResource(R.string.tasbih_target, settings.tasbihTarget),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = goldColor,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        IconButton(
                            onClick = {
                                scope.launch {
                                    if (settings.tasbihCount > 0) {
                                        app.libraryRepo.addTasbihLog(settings.tasbihZikr, settings.tasbihCount, settings.tasbihTarget)
                                    }
                                    app.preferencesRepo.updateTasbih(count = 0)
                                }
                            },
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("tasbih_reset_button")
                        ) {
                            Icon(Icons.Rounded.Refresh, contentDescription = stringResource(R.string.cd_save_reset))
                        }
                        IconButton(
                            onClick = {
                                scope.launch {
                                    app.libraryRepo.addTasbihLog(settings.tasbihZikr, settings.tasbihCount, settings.tasbihTarget)
                                }
                            },
                            modifier = Modifier.minimumInteractiveComponentSize()
                        ) {
                            Icon(Icons.Rounded.Save, contentDescription = stringResource(R.string.cd_save_log), tint = goldColor)
                        }
                    }
                }
            }
        }

        // Target selector
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(stringResource(R.string.tasbih_target_label), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    targets.forEach { t ->
                        val selected = settings.tasbihTarget == t
                        FilterChip(
                            selected = selected,
                            onClick = { scope.launch { app.preferencesRepo.updateTasbih(target = t) } },
                            label = { Text("$t") },
                            colors = anisFilterChipColors(),
                            border = anisFilterChipBorder(selected)
                        )
                    }
                }
            }
        }

        // History log
        if (logs.isNotEmpty()) {
            item {
                Text(stringResource(R.string.tasbih_log), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            }
            items(logs.take(15), key = { it.id }) { log ->
                val dateStr = remember(log.timestamp) {
                    SimpleDateFormat("dd MMM • HH:mm", Locale.forLanguageTag("ar")).format(Date(log.timestamp))
                }
                AnisCard(contentPadding = PaddingValues(12.dp)) {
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
                                iconRes = R.drawable.ic_home_tasbih,
                                accentColor = goldColor,
                                size = 38.dp
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(log.zikrText, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                                Text(dateStr, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                        Text(stringResource(R.string.tasbih_count, log.count), style = MaterialTheme.typography.titleMedium, color = goldColor, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
