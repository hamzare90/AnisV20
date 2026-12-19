package com.example.ui.screens

import android.content.Intent
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.AnisApplication
import com.example.R
import com.example.data.local.AzkarData
import com.example.data.model.ZikrCategory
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
import androidx.compose.ui.res.stringResource

@Composable
fun AzkarScreen(
    app: AnisApplication,
    mainVm: MainViewModel,
    initialCategoryKey: String = ""
) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val settings by mainVm.settings.collectAsStateWithLifecycle()
    val favoriteAzkar by mainVm.favoriteAzkar.collectAsStateWithLifecycle()
    val favIds = favoriteAzkar.map { it.zikrId }.toSet()

    val todayKey = remember { SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date()) }
    var selectedCategory by rememberSaveable {
        mutableStateOf(
            ZikrCategory.entries.firstOrNull { it.key == initialCategoryKey } ?: ZikrCategory.MORNING
        )
    }

    val categoryItems = remember(selectedCategory) {
        AzkarData.allItems.filter { it.category == selectedCategory }
    }

    val progressMap = if (settings.azkarProgressDate == todayKey) settings.azkarProgressMap else emptyMap()
    val completedCount = categoryItems.count { item ->
        (progressMap[item.id] ?: 0) >= item.repeatCount
    }
    val progressFraction = if (categoryItems.isEmpty()) 0f else completedCount.toFloat() / categoryItems.size.toFloat()

    Column(modifier = Modifier.fillMaxSize()) {
        AzkarV9Header(totalToday = AzkarData.allItems.size)

        AzkarV9WirdCard(
            done = completedCount,
            total = categoryItems.size,
            note = selectedCategory.subtitle,
            onStart = {
                val nextCat = ZikrCategory.entries.firstOrNull { cat ->
                    val items = AzkarData.allItems.filter { it.category == cat }
                    items.any { (progressMap[it.id] ?: 0) < it.repeatCount }
                }
                if (nextCat != null) selectedCategory = nextCat
            },
            modifier = Modifier.padding(horizontal = 20.dp)
        )

        Spacer(modifier = Modifier.height(12.dp))

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            ZikrCategory.entries.chunked(2).forEach { rowCats ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    rowCats.forEach { cat ->
                        val catItems = AzkarData.allItems.filter { it.category == cat }
                        val catDone = catItems.count { (progressMap[it.id] ?: 0) >= it.repeatCount }
                        val glyphIndex = when (cat) {
                            ZikrCategory.MORNING -> 0
                            ZikrCategory.EVENING -> 1
                            ZikrCategory.SLEEP -> 2
                            ZikrCategory.AFTER_PRAYER -> 3
                            ZikrCategory.QURANIC_DUAS -> 4
                            ZikrCategory.WAKEUP -> 6
                            ZikrCategory.ENTRY_EXIT -> 7
                            ZikrCategory.PROPHETIC_DUAS -> 8
                            ZikrCategory.RUQYAH -> 9
                        }
                        AzkarV9CategoryCard(
                            title = cat.title,
                            count = catItems.size,
                            done = catDone,
                            selected = selectedCategory == cat,
                            glyph = glyphIndex,
                            onSelect = { selectedCategory = cat },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    if (rowCats.size == 1) Spacer(Modifier.weight(1f))
                }
            }
        }

        val bottomPadding = com.example.ui.theme.LocalAnisBottomOverlayPadding.current
        LazyColumn(
            modifier = Modifier.testTag("azkar_list"),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 16.dp + bottomPadding),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(categoryItems, key = { it.id }) { zikr ->
                val countDone = progressMap[zikr.id] ?: 0
                val isCompleted = countDone >= zikr.repeatCount
                val isFav = favIds.contains(zikr.id)

                AnisCard(
                    modifier = Modifier.testTag("zikr_card_${zikr.id}"),
                    borderColor = if (isCompleted) MaterialTheme.colorScheme.secondary.copy(alpha = 0.72f) else Color.Unspecified
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = AnisThemeTokens.colors.gold.copy(alpha = 0.16f),
                            border = BorderStroke(0.8.dp, AnisThemeTokens.colors.gold.copy(alpha = 0.42f))
                        ) {
                            Text(
                                text = stringResource(R.string.azkar_repeat, countDone, zikr.repeatCount),
                                style = MaterialTheme.typography.labelLarge,
                                color = AnisThemeTokens.colors.gold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                        Row {
                            IconButton(
                                onClick = {
                                    scope.launch { app.preferencesRepo.updateAzkarProgress(todayKey, zikr.id, 0) }
                                },
                                modifier = Modifier.minimumInteractiveComponentSize()
                            ) {
                                Icon(Icons.Rounded.Refresh, contentDescription = stringResource(R.string.cd_reset))
                            }
                            IconButton(
                                onClick = {
                                    scope.launch {
                                        app.libraryRepo.toggleFavoriteZikr(zikr.id, zikr.category.key, zikr.text, zikr.reference, isFav)
                                    }
                                },
                                modifier = Modifier.minimumInteractiveComponentSize()
                            ) {
                                Icon(
                                    if (isFav) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                                    contentDescription = stringResource(R.string.cd_fav_zikr),
                                    tint = if (isFav) AnisThemeTokens.colors.gold else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            IconButton(
                                onClick = {
                                    val send = Intent(Intent.ACTION_SEND).apply {
                                        type = "text/plain"
                                        putExtra(Intent.EXTRA_TEXT, "${zikr.text}\n(${zikr.reference}) — تطبيق أنيس")
                                    }
                                    context.startActivity(Intent.createChooser(send, context.getString(R.string.share_zikr)))
                                },
                                modifier = Modifier.minimumInteractiveComponentSize()
                            ) {
                                Icon(Icons.Rounded.Share, contentDescription = stringResource(R.string.cd_share))
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = zikr.text,
                        fontFamily = AmiriFontFamily,
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = zikr.virtue,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = zikr.reference,
                        style = MaterialTheme.typography.labelSmall,
                        color = AnisThemeTokens.colors.gold
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Button(
                        onClick = {
                            if (!isCompleted) {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                val next = countDone + 1
                                scope.launch {
                                    app.preferencesRepo.updateAzkarProgress(todayKey, zikr.id, next)
                                    if (next >= zikr.repeatCount) {
                                        app.libraryRepo.logActivity(
                                            title = context.getString(R.string.azkar_complete_zikr, zikr.category.title),
                                            subtitle = zikr.reference,
                                            type = "AZKAR"
                                        )
                                    }
                                }
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isCompleted) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.primary
                        )
                    ) {
                        if (isCompleted) {
                            Icon(Icons.Rounded.CheckCircle, contentDescription = null)
                            Spacer(modifier = Modifier.padding(4.dp))
                            Text(stringResource(R.string.azkar_done_thanks))
                        } else {
                            Text(stringResource(R.string.azkar_tasbih_remaining, zikr.repeatCount - countDone))
                        }
                    }
                }
            }
            item { Spacer(modifier = Modifier.height(24.dp)) }
            item {
                val today = java.time.LocalDate.now()
                val pool = AzkarData.allItems
                val dhikr = pool[today.dayOfYear % pool.size]
                val dhikrDone = progressMap[dhikr.id] ?: 0
                AzkarV9DhikrOfDay(
                    text = dhikr.text,
                    done = dhikrDone,
                    total = dhikr.repeatCount,
                    onTap = {
                        if (dhikrDone < dhikr.repeatCount) {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            scope.launch {
                                app.preferencesRepo.updateAzkarProgress(todayKey, dhikr.id, dhikrDone + 1)
                            }
                        }
                    }
                )
            }
        }
    }
}
