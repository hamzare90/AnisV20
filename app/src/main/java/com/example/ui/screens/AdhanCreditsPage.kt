package com.example.ui.screens

import com.example.R

import androidx.compose.ui.res.stringResource

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.local.AdhanToneHelper
import com.example.ui.components.AnisCard

@Composable
fun AdhanCreditsPage(visible: Boolean, onDismiss: () -> Unit) {
    if (!visible) return
    val context = LocalContext.current
    val uri = LocalUriHandler.current
    val rows = remember { AdhanToneHelper.creditRows(context) }
    val sceneRows = remember { sceneCredits(context) }
    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Surface(Modifier.fillMaxSize().testTag("adhan_credits_page"), color = MaterialTheme.colorScheme.background) {
            Column(Modifier.fillMaxSize().padding(start = 18.dp, end = 18.dp, top = 14.dp)) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically) {
                    Text(stringResource(R.string.adhan_credits_link), style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onBackground)
                    TextButton(onClick = onDismiss, modifier = Modifier.testTag("adhan_credits_close")) { Text(stringResource(R.string.action_close)) }
                }
                Text(stringResource(R.string.credits_intro),
                    style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                LazyColumn(Modifier.fillMaxWidth().weight(1f), contentPadding = PaddingValues(vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    item {
                        Text(
                            stringResource(R.string.credits_scene_header),
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onBackground,
                            modifier = Modifier.testTag("scene_credits_header")
                        )
                    }
                    items(sceneRows, key = { it.key }) { row ->
                        AnisCard(modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(12.dp)) {
                            Text(row.title, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                            Text(row.creator, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            row.note?.let {
                                Text(it, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                                if (row.licenseUrl != null) {
                                    TextButton(onClick = { runCatching { uri.openUri(row.licenseUrl) } }) {
                                        Text(row.licenseLabel, color = MaterialTheme.colorScheme.secondary)
                                    }
                                } else {
                                    Text(row.licenseLabel, style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                if (row.sourceUrl != null) {
                                    TextButton(onClick = { runCatching { uri.openUri(row.sourceUrl) } }) {
                                        Text(stringResource(R.string.credits_source), color = MaterialTheme.colorScheme.secondary)
                                    }
                                }
                            }
                        }
                    }
                    item {
                        Text(
                            stringResource(R.string.credits_recordings_header),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    items(rows, key = { it.key }) { row ->
                        AnisCard(contentPadding = PaddingValues(12.dp)) {
                            Text(row.title, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                            Text(row.creator, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            row.note?.let {
                                Text(it, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                                if (row.licenseUrl != null) {
                                    TextButton(onClick = { runCatching { uri.openUri(row.licenseUrl) } }) {
                                        Text(row.licenseLabel, color = MaterialTheme.colorScheme.secondary)
                                    }
                                } else {
                                    Text(row.licenseLabel, style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                if (row.sourceUrl != null) {
                                    TextButton(onClick = { runCatching { uri.openUri(row.sourceUrl) } }) {
                                        Text(stringResource(R.string.credits_source), color = MaterialTheme.colorScheme.secondary)
                                    }
                                }
                            }
                        }
                    }
                    item {
                        Text(stringResource(R.string.credits_wikimedia_note),
                            style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
    }
}


/**
 * Credits for the six listening backgrounds, as supplied by the design report:
 * photographer, licence and the Wikimedia Commons file for each.
 */
private fun sceneCredits(context: android.content.Context): List<AdhanToneHelper.CreditRow> = listOf(
    AdhanToneHelper.CreditRow(
        key = "scene_rain",
        title = context.getString(R.string.scene_rain),
        creator = "NPS / Diane Renkin — Wikimedia Commons",
        licenseLabel = context.getString(R.string.credits_public_domain),
        licenseUrl = null,
        sourceUrl = "https://commons.wikimedia.org/wiki/File:Rain_coming_down_on_north_end_of_Yellowstone_Lake_(24801b31-44ef-4142-92cc-b6068cd7e010).jpg",
        note = null
    ),
    AdhanToneHelper.CreditRow(
        key = "scene_sea",
        title = context.getString(R.string.scene_sea),
        creator = "Artem Nikiforov — Wikimedia Commons",
        licenseLabel = "CC0",
        licenseUrl = "https://creativecommons.org/publicdomain/zero/1.0/",
        sourceUrl = "https://commons.wikimedia.org/wiki/File:Black_Sea_(Unsplash).jpg",
        note = null
    ),
    AdhanToneHelper.CreditRow(
        key = "scene_mountains",
        title = context.getString(R.string.scene_mountains),
        creator = "GlacierNPS — Wikimedia Commons",
        licenseLabel = context.getString(R.string.credits_public_domain),
        licenseUrl = null,
        sourceUrl = "https://commons.wikimedia.org/wiki/File:Mountain_Landscape_at_Sunset_(50299037338).jpg",
        note = "Mountain Landscape at Sunset (50299037338)"
    ),
    AdhanToneHelper.CreditRow(
        key = "scene_clouds",
        title = context.getString(R.string.scene_clouds),
        creator = "Nathan Walker — Wikimedia Commons",
        licenseLabel = "CC0",
        licenseUrl = "https://creativecommons.org/publicdomain/zero/1.0/",
        sourceUrl = "https://commons.wikimedia.org/wiki/File:Clouds_devouring_a_mountain_(Unsplash).jpg",
        note = null
    ),
    AdhanToneHelper.CreditRow(
        key = "scene_desert",
        title = context.getString(R.string.scene_desert),
        creator = "Great Sand Dunes National Park — Wikimedia Commons",
        licenseLabel = context.getString(R.string.credits_public_domain),
        licenseUrl = null,
        sourceUrl = "https://commons.wikimedia.org/wiki/File:Hiker_on_Dune_Ridges_at_Sunset_(35474169820).jpg",
        note = null
    ),
    AdhanToneHelper.CreditRow(
        key = "scene_night",
        title = context.getString(R.string.scene_night),
        creator = "Nathan Anderson — Wikimedia Commons",
        licenseLabel = "CC0",
        licenseUrl = "https://creativecommons.org/publicdomain/zero/1.0/",
        sourceUrl = "https://commons.wikimedia.org/wiki/File:Night_Sky_Stars_Silverthorne_(Unsplash).jpg",
        note = null
    )
)
