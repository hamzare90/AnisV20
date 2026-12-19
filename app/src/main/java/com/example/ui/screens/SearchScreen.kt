package com.example.ui.screens

import com.example.R

import androidx.compose.ui.res.stringResource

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
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Radio
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.GlobalSearchCategory
import com.example.data.model.GlobalSearchResult
import com.example.ui.components.AnisCard
import com.example.ui.components.AnisEmptyState
import com.example.ui.components.AnisIconBadge
import com.example.ui.components.AnisTopBar
import com.example.ui.components.anisFilterChipBorder
import com.example.ui.components.anisFilterChipColors
import com.example.ui.components.anisOutlinedFieldColors
import com.example.ui.theme.AnisThemeTokens
import com.example.ui.viewmodel.MainViewModel

@Composable
fun SearchScreen(
    mainVm: MainViewModel,
    onBack: () -> Unit,
    onNavigateResult: (GlobalSearchResult) -> Unit
) {
    val query by mainVm.globalSearchQuery.collectAsStateWithLifecycle()
    val category by mainVm.globalSearchCategory.collectAsStateWithLifecycle()
    val results by mainVm.globalSearchResults.collectAsStateWithLifecycle()
    val isSearching by mainVm.isSearching.collectAsStateWithLifecycle()
    val tokens = AnisThemeTokens.colors

    val quickSuggestions = listOf("الكهف", "العفاسي", "الصباح", "آية الكرسي", "الرحمن", "السديس", "القبلة")

    Column(modifier = Modifier.fillMaxSize()) {
        AnisTopBar(title = stringResource(R.string.search_title), subtitle = stringResource(R.string.search_subtitle), onBack = onBack)

        OutlinedTextField(
            value = query,
            onValueChange = { mainVm.updateGlobalSearch(it, category) },
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .testTag("global_search_input"),
            placeholder = { Text(stringResource(R.string.search_hint)) },
            leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = tokens.gold) },
            trailingIcon = {
                if (query.isNotEmpty()) {
                    IconButton(
                        onClick = { mainVm.updateGlobalSearch("", category) },
                        modifier = Modifier.minimumInteractiveComponentSize()
                    ) {
                        Icon(Icons.Rounded.Clear, contentDescription = stringResource(R.string.cd_clear))
                    }
                }
            },
            singleLine = true,
            shape = RoundedCornerShape(20.dp),
            colors = anisOutlinedFieldColors()
        )

        Spacer(modifier = Modifier.height(10.dp))

        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(GlobalSearchCategory.entries) { cat ->
                val selected = category == cat
                FilterChip(
                    selected = selected,
                    onClick = { mainVm.updateGlobalSearch(query, cat) },
                    label = { Text(cat.title) },
                    colors = anisFilterChipColors(),
                    border = anisFilterChipBorder(selected)
                )
            }
        }

        if (isSearching) {
            LinearProgressIndicator(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                color = tokens.gold,
                trackColor = tokens.glassBorderBottom
            )
        }

        if (query.isBlank()) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = stringResource(R.string.search_quick),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(quickSuggestions) { sug ->
                        FilterChip(
                            selected = false,
                            onClick = { mainVm.updateGlobalSearch(sug, category) },
                            label = { Text(sug) },
                            colors = anisFilterChipColors(),
                            border = anisFilterChipBorder(false)
                        )
                    }
                }
                AnisEmptyState(
                    icon = Icons.Rounded.Search,
                    title = stringResource(R.string.search_empty_title),
                    subtitle = stringResource(R.string.search_empty_body)
                )
            }
        } else if (results.isEmpty() && !isSearching) {
            AnisEmptyState(
                icon = Icons.Rounded.Search,
                title = stringResource(R.string.search_no_results),
                subtitle = stringResource(R.string.search_no_results_body)
            )
        } else {
            val bottomPadding = com.example.ui.theme.LocalAnisBottomOverlayPadding.current
            LazyColumn(
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 16.dp + bottomPadding),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(results, key = { it.id }) { item ->
                    AnisCard(
                        onClick = { onNavigateResult(item) },
                        contentPadding = PaddingValues(14.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            AnisIconBadge(
                                icon = when (item.category) {
                                    GlobalSearchCategory.SURAHS, GlobalSearchCategory.AYAHS -> Icons.AutoMirrored.Rounded.MenuBook
                                    GlobalSearchCategory.RECITERS -> Icons.Rounded.Mic
                                    GlobalSearchCategory.AZKAR -> Icons.Rounded.AutoAwesome
                                    GlobalSearchCategory.RADIOS -> Icons.Rounded.Radio
                                    else -> Icons.Rounded.Settings
                                },
                                accentColor = tokens.gold,
                                size = 42.dp,
                                contentDescription = item.category.title
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = item.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    text = item.subtitle,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Text(
                                text = item.category.title,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.secondary,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }
        }
    }
}
