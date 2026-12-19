package com.example.ui.screens

import com.example.ui.displayName

import android.media.MediaPlayer
import android.provider.OpenableColumns
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.local.AdhanToneHelper
import com.example.data.local.AdhanCommonsCatalogue
import com.example.data.model.AdhanToneOption
import com.example.data.local.CustomAdhanStore
import com.example.data.model.PrayerType
import com.example.data.preferences.UserSettings
import com.example.ui.components.AnisCard
import com.example.ui.theme.AnisSpacing
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.launch
import androidx.compose.ui.res.stringResource
import com.example.R

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdhanPickerSheet(
    settings: UserSettings,
    prayer: PrayerType?,
    onDismiss: () -> Unit,
    onSelect: (String?) -> Unit,
    onOffset: (Int) -> Unit
) {
    val context = LocalContext.current
    // Strings inside the suspend helpers and click lambdas cannot call stringResource.
    fun s(id: Int, vararg args: Any): String = context.getString(id, *args)
    val scope = rememberCoroutineScope()
    var preview by remember { mutableStateOf<MediaPlayer?>(null) }
    var playing by remember { mutableStateOf<String?>(null) }
    var busy by remember { mutableStateOf<String?>(null) }
    var failure by remember { mutableStateOf<String?>(null) }
    var changed by remember { mutableStateOf(0) }
    var showCredits by remember { mutableStateOf(false) }
    var customRevision by remember { mutableStateOf(0) }
    var importStatus by remember { mutableStateOf<String?>(null) }
    val customEntries = remember(customRevision) { CustomAdhanStore.list(context) }
    val importLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { picked ->
        if (picked != null) {
            scope.launch {
                importStatus = s(R.string.adhan_importing)
                val name = withContext(Dispatchers.IO) {
                    runCatching {
                        context.contentResolver.query(picked, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)
                            ?.use { cursor -> if (cursor.moveToFirst()) cursor.getString(0) else null }
                    }.getOrNull()
                }
                try {
                    val entry = withContext(Dispatchers.IO) {
                        CustomAdhanStore.import(context, name) { context.contentResolver.openInputStream(picked) }
                    }
                    customRevision++
                    importStatus = s(R.string.adhan_import_added, entry.displayName)
                } catch (e: CancellationException) {
                    throw e
                } catch (_: Exception) {
                    importStatus = s(R.string.adhan_import_failed)
                }
            }
        }
    }
    var catalogueChecking by remember { mutableStateOf(false) }
    var catalogueOnline by remember { mutableStateOf<Set<AdhanCommonsCatalogue.Entry>?>(null) }
    var catalogueFailure by remember { mutableStateOf(false) }
    val currentId = prayer?.let { settings.toneForPrayer(it) } ?: settings.defaultAdhanToneId

    suspend fun checkCatalogue(force: Boolean) {
        catalogueChecking = true
        catalogueFailure = false
        try { catalogueOnline = AdhanCommonsCatalogue.refresh(force).keys }
        catch (e: CancellationException) { throw e }
        catch (_: Exception) { catalogueFailure = true }
        finally { catalogueChecking = false }
    }
    LaunchedEffect(Unit) { checkCatalogue(false) }

    fun stopPreview() {
        runCatching { preview?.release() }
        preview = null
        playing = null
    }
    DisposableEffect(Unit) { onDispose { stopPreview() } }

    fun prepare(toneId: String, play: Boolean) {
        if (playing == toneId && play) { stopPreview(); return }
        stopPreview()
        failure = null
        busy = toneId
        scope.launch {
            try {
                AdhanToneHelper.downloadRecording(context, toneId)
                changed++
                if (play) {
                    val mp = AdhanToneHelper.previewTone(context, toneId, settings.adhanVolume)
                        ?: error("preview")
                    preview = mp
                    playing = toneId
                    mp.setOnCompletionListener { if (preview == it) stopPreview() }
                    mp.setOnErrorListener { player, _, _ ->
                        if (preview == player) { stopPreview(); failure = s(R.string.adhan_preview_failed) }
                        true
                    }
                }
            } catch (e: CancellationException) { throw e }
            catch (_: Exception) { failure = s(R.string.adhan_play_failed) }
            finally { busy = null }
        }
    }

    val bundledTones = AdhanToneHelper.tones
    val commonsTones = bundledTones.filter { AdhanToneHelper.recordings[it.id]?.commons != null }
    val customTones = remember(customRevision) { AdhanToneHelper.customTones(context) }
    val suppliedTones = AdhanToneHelper.suppliedToneIds.mapNotNull { id -> bundledTones.firstOrNull { it.id == id } }
    val otherTones = bundledTones.drop(2).filter { tone ->
        commonsTones.none { it.id == tone.id } && suppliedTones.none { it.id == tone.id }
    }
    val rows = buildList {
        if (customTones.isNotEmpty()) {
            add(PickerRow.Heading(s(R.string.adhan_heading_custom), "adhan_heading_custom", s(R.string.adhan_heading_custom_sub)))
            customTones.forEach { add(PickerRow.Tone(it)) }
        }
        bundledTones.take(2).forEach { add(PickerRow.Tone(it)) }
        if (suppliedTones.isNotEmpty()) {
            add(PickerRow.Heading(s(R.string.adhan_heading_supplied), "adhan_heading_supplied", s(R.string.adhan_heading_supplied_sub)))
            suppliedTones.forEach { add(PickerRow.Tone(it)) }
        }
        add(PickerRow.Heading(s(R.string.adhan_heading_catalogue), "adhan_online_catalogue", when {
            catalogueChecking -> s(R.string.adhan_catalogue_checking)
            catalogueFailure -> s(R.string.adhan_catalogue_failed)
            else -> s(R.string.adhan_catalogue_hint)
        }, refreshable = true))
        commonsTones.forEach { add(PickerRow.Tone(it)) }
        add(PickerRow.Heading(s(R.string.adhan_heading_other), "adhan_heading_other"))
        otherTones.forEach { add(PickerRow.Tone(it)) }
    }
    val catalogueListIndex = (if (prayer == null) 1 else 2) +
        rows.indexOfFirst { it is PickerRow.Heading && it.tag == "adhan_online_catalogue" }.coerceAtLeast(0)
    val listState = rememberLazyListState()
    val sheet = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheet, containerColor = MaterialTheme.colorScheme.surface) {
        LazyColumn(
            Modifier.fillMaxWidth().testTag("adhan_picker_list"),
            state = listState,
            contentPadding = PaddingValues(start = AnisSpacing.screenHorizontal, end = AnisSpacing.screenHorizontal, bottom = 26.dp),
            verticalArrangement = Arrangement.spacedBy(AnisSpacing.listGap)
        ) {
            item {
                Text(if (prayer == null) s(R.string.adhan_pick_title) else stringResource(R.string.adhan_for_prayer, prayer.displayName()), style = MaterialTheme.typography.headlineSmall)
                Text(stringResource(R.string.adhan_current, AdhanToneHelper.getTone(context, currentId).title), style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurface)
                if (prayer == null) Text(s(R.string.adhan_save_hint),
                    style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Row(horizontalArrangement = Arrangement.spacedBy(2.dp), verticalAlignment = Alignment.CenterVertically) {
                    TextButton(onClick = { showCredits = true }, modifier = Modifier.testTag("open_adhan_credits")) {
                        Text(s(R.string.adhan_credits_link), color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    TextButton(onClick = { importLauncher.launch(arrayOf("audio/*")) },
                        modifier = Modifier.testTag("import_adhan_from_phone")) {
                        Text(s(R.string.adhan_import_from_phone), color = MaterialTheme.colorScheme.secondary)
                    }
                }
                TextButton(onClick = { scope.launch { listState.animateScrollToItem(catalogueListIndex) } },
                    modifier = Modifier.testTag("jump_to_adhan_catalogue")) {
                    Text(s(R.string.adhan_from_catalogue), color = MaterialTheme.colorScheme.secondary)
                }
                importStatus?.let {
                    Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                failure?.let { Text(it, color = MaterialTheme.colorScheme.error, modifier = Modifier.padding(top = 5.dp)) }
            }
            if (prayer != null) item {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(stringResource(R.string.adhan_offset, settings.offsetForPrayer(prayer)))
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        OutlinedButton(onClick = { onOffset(settings.offsetForPrayer(prayer) - 1) }) { Text(s(R.string.adhan_offset_minus)) }
                        OutlinedButton(onClick = { onOffset(0) }) { Text(s(R.string.adhan_offset_zero)) }
                        OutlinedButton(onClick = { onOffset(settings.offsetForPrayer(prayer) + 1) }) { Text(s(R.string.adhan_offset_plus)) }
                    }
                    TextButton(onClick = { onSelect(null) }, enabled = settings.adhanTonePerPrayer.containsKey(prayer.key)) {
                        Text(s(R.string.adhan_use_default))
                    }
                }
            }
            items(rows) { row ->
                when (row) {
                    is PickerRow.Heading -> Column(Modifier.fillMaxWidth().testTag(row.tag)) {
                        Text(row.title, style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onSurface)
                        row.subtitle?.let {
                            Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        if (row.refreshable) TextButton(onClick = { scope.launch { checkCatalogue(true) } }, enabled = !catalogueChecking) {
                            Text(s(R.string.adhan_refresh_catalogue), color = MaterialTheme.colorScheme.secondary)
                        }
                    }
                    is PickerRow.Tone -> {
                        val tone = row.tone
                        val recording = AdhanToneHelper.recordings[tone.id]
                        val customEntry = customEntries.firstOrNull { it.id == tone.id }
                        val offline = remember(changed, customRevision, tone.id) { AdhanToneHelper.canPlayOffline(context, tone.id) }
                        val selected = tone.id == currentId
                        val remoteBlocked = !offline && recording?.commons != null && catalogueOnline?.contains(recording.commons) == false
                        AnisCard(contentPadding = PaddingValues(AnisSpacing.cardPadding), modifier = Modifier.testTag("adhan_recording_${tone.id}")) {
                            Text(tone.title, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                            Text(tone.description, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            when {
                                customEntry != null -> Text(s(R.string.adhan_saved_in_app), style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant)
                                recording?.downloadBytes != null -> Text(when {
                                    offline -> s(R.string.adhan_saved_offline)
                                    remoteBlocked -> s(R.string.adhan_blocked)
                                    else -> s(R.string.adhan_download_once, String.format(java.util.Locale.US, "%.1f", recording.downloadBytes!! / 1_000_000.0))
                                }, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                OutlinedButton(onClick = { prepare(tone.id, true) }, enabled = busy == null && !remoteBlocked) {
                                    Text(when {
                                        busy == tone.id -> s(R.string.adhan_loading)
                                        playing == tone.id -> s(R.string.adhan_stop_preview)
                                        !offline -> s(R.string.adhan_download_preview)
                                        else -> s(R.string.adhan_preview)
                                    }, color = if (busy == null) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                Button(onClick = { onSelect(tone.id) }, enabled = offline && !selected && busy == null,
                                    modifier = Modifier.testTag("adhan_select_${tone.id}")) {
                                    Text(if (selected) s(R.string.adhan_selected) else s(R.string.adhan_select))
                                }
                            }
                            if (customEntry != null && !selected) {
                                TextButton(onClick = {
                                    CustomAdhanStore.delete(context, tone.id)
                                    customRevision++
                                    importStatus = s(R.string.adhan_deleted, tone.title)
                                }, modifier = Modifier.testTag("adhan_delete_${tone.id}")) {
                                    Text(s(R.string.adhan_delete_from_app), color = MaterialTheme.colorScheme.error)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
    AdhanCreditsPage(visible = showCredits, onDismiss = { showCredits = false })
}

private sealed interface PickerRow {
    data class Heading(val title: String, val tag: String, val subtitle: String? = null, val refreshable: Boolean = false) : PickerRow
    data class Tone(val tone: AdhanToneOption) : PickerRow
}
