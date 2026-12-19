package com.example.ui.screens

import android.net.Uri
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.AnisApplication
import com.example.R
import com.example.audio.AudioTrackInfo
import com.example.ui.components.AnisCard
import com.example.ui.components.AnisEmptyState
import com.example.ui.components.AnisIconBadge
import com.example.ui.components.AnisTopBar
import com.example.ui.theme.AnisThemeTokens
import com.example.ui.viewmodel.MainViewModel
import java.io.File
import androidx.compose.ui.res.stringResource

@Composable
fun DownloadsScreen(
    app: AnisApplication,
    mainVm: MainViewModel,
    onBack: () -> Unit
) {
    val downloads by mainVm.downloads.collectAsStateWithLifecycle()
    val totalUsedBytes = downloads.filter { it.status == "COMPLETED" }.sumOf { it.totalBytes }
        .coerceAtLeast(app.downloadManager.getUsedStorageBytes())
    val tokens = AnisThemeTokens.colors

    Column(modifier = Modifier.fillMaxSize()) {
        AnisTopBar(
            title = stringResource(R.string.downloads_title),
            subtitle = stringResource(R.string.downloads_subtitle),
            onBack = onBack,
            actions = {
                if (downloads.isNotEmpty()) {
                    IconButton(
                        onClick = { app.downloadManager.clearAllDownloads() },
                        modifier = Modifier.minimumInteractiveComponentSize()
                    ) {
                        Icon(Icons.Rounded.DeleteSweep, contentDescription = stringResource(R.string.cd_delete_all_downloads), tint = tokens.gold)
                    }
                }
            }
        )

        AnisCard(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            borderColor = tokens.gold.copy(alpha = 0.40f),
            contentPadding = PaddingValues(14.dp)
        ) {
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
                        icon = Icons.Rounded.Storage,
                        accentColor = tokens.gold,
                        size = 44.dp
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(stringResource(R.string.downloads_used), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text(
                            text = stringResource(R.string.downloads_files, downloads.count { it.status == "COMPLETED" }, formatBytes(totalUsedBytes)),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                if (downloads.isNotEmpty()) {
                    OutlinedButton(
                        onClick = { app.downloadManager.clearAllDownloads() },
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, tokens.gold.copy(alpha = 0.50f)),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = tokens.glassFillTop,
                            contentColor = MaterialTheme.colorScheme.onSurface
                        )
                    ) {
                        Text(stringResource(R.string.downloads_clear_all), fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }

        if (downloads.isEmpty()) {
            AnisEmptyState(
                icon = Icons.Rounded.Download,
                title = stringResource(R.string.downloads_empty_title),
                subtitle = stringResource(R.string.downloads_empty_body)
            )
        } else {
            val bottomPadding = com.example.ui.theme.LocalAnisBottomOverlayPadding.current
            LazyColumn(
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 16.dp + bottomPadding),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(downloads, key = { it.id }) { dl ->
                    val progress = if (dl.totalBytes > 0L) (dl.downloadedBytes.toFloat() / dl.totalBytes.toFloat()).coerceIn(0f, 1f) else 0f
                    AnisCard(contentPadding = PaddingValues(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            AnisIconBadge(
                                iconRes = R.drawable.ic_home_downloads,
                                accentColor = tokens.gold,
                                size = 42.dp
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = stringResource(R.string.download_surah, dl.surahName),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "${dl.reciterName} • ${dl.moshafName}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = when (dl.status) {
                                        "COMPLETED" -> stringResource(R.string.download_complete, formatBytes(dl.totalBytes))
                                        "DOWNLOADING" -> stringResource(R.string.download_in_progress, (progress * 100).toInt(), formatBytes(dl.downloadedBytes))
                                        "PAUSED" -> stringResource(R.string.download_paused, (progress * 100).toInt())
                                        "FAILED" -> stringResource(R.string.downloads_failed)
                                        else -> stringResource(R.string.downloads_queued)
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = tokens.gold
                                )
                            }

                            when (dl.status) {
                                "COMPLETED" -> {
                                    IconButton(
                                        onClick = {
                                            val file = File(dl.localFilePath)
                                            val uri = if (file.exists()) Uri.fromFile(file).toString() else dl.url
                                            app.audioManager.playTracksQueue(
                                                listOf(
                                                    AudioTrackInfo(
                                                        title = app.getString(R.string.download_surah, dl.surahName),
                                                        subtitle = "${dl.reciterName} • ${dl.moshafName}",
                                                        reciterId = dl.reciterId,
                                                        moshafId = dl.moshafId,
                                                        surahNumber = dl.surahNumber,
                                                        uri = uri,
                                                        isOfflineFile = file.exists()
                                                    )
                                                )
                                            )
                                        },
                                        modifier = Modifier.minimumInteractiveComponentSize()
                                    ) {
                                        Icon(Icons.Rounded.PlayArrow, contentDescription = stringResource(R.string.cd_play), tint = MaterialTheme.colorScheme.secondary)
                                    }
                                }
                                "DOWNLOADING" -> {
                                    IconButton(
                                        onClick = { app.downloadManager.pauseDownload(dl.id) },
                                        modifier = Modifier.minimumInteractiveComponentSize()
                                    ) {
                                        Icon(Icons.Rounded.Pause, contentDescription = stringResource(R.string.cd_pause), tint = tokens.gold)
                                    }
                                }
                                else -> {
                                    IconButton(
                                        onClick = { app.downloadManager.resumeDownload(dl.id) },
                                        modifier = Modifier.minimumInteractiveComponentSize()
                                    ) {
                                        Icon(Icons.Rounded.Download, contentDescription = stringResource(R.string.cd_resume), tint = tokens.gold)
                                    }
                                }
                            }

                            IconButton(
                                onClick = { app.downloadManager.deleteDownload(dl.id) },
                                modifier = Modifier.minimumInteractiveComponentSize()
                            ) {
                                Icon(Icons.Rounded.Delete, contentDescription = stringResource(R.string.cd_delete))
                            }
                        }

                        if (dl.status == "DOWNLOADING" || dl.status == "PAUSED") {
                            Spacer(modifier = Modifier.height(8.dp))
                            LinearProgressIndicator(
                                progress = { progress },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(5.dp)
                                    .clip(RoundedCornerShape(3.dp)),
                                color = tokens.gold,
                                trackColor = tokens.glassBorderBottom
                            )
                        }
                    }
                }
            }
        }
    }
}
