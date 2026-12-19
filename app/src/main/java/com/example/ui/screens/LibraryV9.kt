package com.example.ui.screens

import com.example.R

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.QuranMetadata
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.MihrabType
import com.example.ui.theme.mihrabPanel
import com.example.ui.theme.PlexFamily
import com.example.ui.theme.mihrabGold
import com.example.ui.theme.mihrabHairline
import com.example.ui.theme.mihrabTextPrimary
import com.example.ui.theme.mihrabTextSecondary
import com.example.ui.theme.mihrabTextTertiary

private val L9Cream = Color(0xFFF7F1E4)
private val L9Gold = Color(0xFFC8A85A)
private val L9Emerald = Color(0xFF2FA37F)

/** v9 library header: title and counts at the start edge, funnel and downloads at the end edge. */
@Composable
fun LibraryV9Header(
    subtitle: String,
    downloads: Int,
    onFilter: () -> Unit,
    onDownloads: () -> Unit,
    modifier: Modifier = Modifier
) {
    val gold = mihrabGold()
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column {
            Text(stringResource(R.string.library_title), fontFamily = AmiriFontFamily, fontWeight = FontWeight.Bold, fontSize = 28.sp, color = mihrabTextPrimary())
            Text(subtitle, style = MihrabType.caption, color = mihrabTextSecondary())
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .border(1.dp, gold.copy(alpha = 0.45f), CircleShape)
                    .clickable(onClick = onDownloads)
                    .testTag("library_downloads_button"),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "$downloads",
                    fontFamily = PlexFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    color = gold
                )
            }
            Spacer(Modifier.width(8.dp))
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .border(1.dp, gold.copy(alpha = 0.45f), CircleShape)
                    .clickable(onClick = onFilter)
                    .testTag("library_filter_button"),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Rounded.Tune, contentDescription = stringResource(R.string.cd_filter), tint = gold, modifier = Modifier.size(18.dp))
            }
        }
    }
}

/** v9 search field: one pill, gold hairline, placeholder centred with a search glyph. */
@Composable
fun LibraryV9Search(
    query: String,
    onQueryChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val gold = mihrabGold()
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .height(48.dp)
            .clip(RoundedCornerShape(24.dp))
            .background(mihrabPanel(0.85f))
            .border(1.dp, gold.copy(alpha = 0.35f), RoundedCornerShape(24.dp))
            .padding(horizontal = 16.dp)
            .testTag("library_search_field"),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(Icons.Rounded.Search, contentDescription = null, tint = mihrabTextSecondary(), modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(10.dp))
        Box(modifier = Modifier.weight(1f)) {
            if (query.isEmpty()) {
                Text(stringResource(R.string.library_search_hint), style = MihrabType.bodySm, color = mihrabTextTertiary())
            }
            BasicTextField(
                value = query,
                onValueChange = onQueryChange,
                singleLine = true,
                textStyle = TextStyle(
                    fontFamily = PlexFamily,
                    fontSize = 14.sp,
                    color = mihrabTextPrimary()
                ),
                cursorBrush = SolidColor(gold),
                modifier = Modifier.fillMaxWidth().testTag("library_search_input")
            )
        }
    }
}

/** v9 filter chips: one row, the selected chip carries the gold hairline. */
@Composable
fun LibraryV9Chips(
    tabs: List<String>,
    selected: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val gold = mihrabGold()
    LazyRow(
        modifier = modifier.fillMaxWidth().testTag("library_chips"),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 20.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        itemsIndexed(tabs) { index, label ->
            val isSelected = index == selected
            Box(
                modifier = Modifier
                    .height(38.dp)
                    .clip(RoundedCornerShape(19.dp))
                    .background(if (isSelected) gold.copy(alpha = 0.12f) else mihrabPanel(0.7f))
                    .border(
                        1.dp,
                        if (isSelected) gold.copy(alpha = 0.55f) else mihrabHairline(),
                        RoundedCornerShape(19.dp)
                    )
                    .clickable { onSelect(index) }
                    .padding(horizontal = 16.dp)
                    .testTag("library_chip_$index"),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = label,
                    fontFamily = PlexFamily,
                    fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                    fontSize = 13.sp,
                    color = if (isSelected) mihrabTextPrimary() else mihrabTextSecondary()
                )
            }
        }
    }
}

/** v9 library row: 60 dp cover at the start edge, name and reciter, chevron at the end edge. */
@Composable
fun LibraryV9SurahRow(
    surahNumber: Int,
    surahName: String,
    ayahCount: Int,
    reciter: String,
    durationLabel: String? = null,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(mihrabPanel(0.86f))
            .border(1.dp, mihrabHairline(), RoundedCornerShape(20.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 12.dp)
            .testTag("library_surah_row_$surahNumber"),
        verticalAlignment = Alignment.CenterVertically
    ) {
        val kind = when (surahNumber % 3) {
            0 -> CoverKind.ARCH
            1 -> CoverKind.CRESCENT
            else -> CoverKind.STAR
        }
        CoverGlyph(kind = kind, size = 60.dp)
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(surahName, fontFamily = AmiriFontFamily, fontWeight = FontWeight.Bold, fontSize = 19.sp, color = mihrabTextPrimary())
            Text(reciter, style = MihrabType.caption, color = mihrabTextSecondary(), maxLines = 1)
        }
        Text(
            text = durationLabel ?: stringResource(R.string.library_ayah_count, ayahCount),
            style = MihrabType.micro,
            color = mihrabTextTertiary()
        )
        Spacer(Modifier.width(6.dp))
        Canvas(Modifier.size(8.dp)) {
            drawLine(
                color = L9Gold.copy(alpha = 0.6f),
                start = Offset(size.width * 0.7f, size.height * 0.15f),
                end = Offset(size.width * 0.25f, size.height * 0.5f),
                strokeWidth = 1.6f
            )
            drawLine(
                color = L9Gold.copy(alpha = 0.6f),
                start = Offset(size.width * 0.25f, size.height * 0.5f),
                end = Offset(size.width * 0.7f, size.height * 0.85f),
                strokeWidth = 1.6f
            )
        }
    }
}

/** The surah browse list, filtered by the search query. */
@Composable
fun LibraryV9SurahList(
    query: String,
    reciter: String,
    onOpenSurah: (Int) -> Unit,
    modifier: Modifier = Modifier,
    durations: Map<Int, Long> = emptyMap()
) {
    val rows = remember(query) {
        val q = query.trim()
        QuranMetadata.surahs.filter { info ->
            q.isEmpty() || info.arabicName.contains(q) || info.englishName.contains(q, ignoreCase = true)
        }
    }
    Column(
        modifier = modifier.fillMaxWidth().testTag("library_surah_list"),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        rows.forEach { info ->
            LibraryV9SurahRow(
                surahNumber = info.number,
                surahName = info.arabicName,
                ayahCount = info.ayahCount,
                reciter = reciter,
                durationLabel = com.example.data.local.SurahDurationStore.format(durations[info.number]),
                onClick = { onOpenSurah(info.number) }
            )
        }
    }
}
