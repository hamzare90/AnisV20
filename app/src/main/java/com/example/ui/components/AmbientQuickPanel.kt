package com.example.ui.components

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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.displayTitle
import com.example.audio.AmbientMixerState
import com.example.audio.AmbientSoundId
import com.example.ui.theme.AnisThemeTokens

/**
 * The compact ambience panel on the listening screen: the five ambience sounds in a row,
 * the selected one lit, and the two volumes that matter, recitation and ambience.
 * Everything it drives already lives in AmbientSoundManager, so nothing here starts a player.
 */
@Composable
fun AmbientQuickPanel(
    state: AmbientMixerState,
    onToggleSound: (AmbientSoundId) -> Unit,
    onRecitationVolume: (Float) -> Unit,
    onAmbienceVolume: (Float) -> Unit,
    modifier: Modifier = Modifier
) {
    val tokens = AnisThemeTokens.colors
    val gold = tokens.gold
    val playing = state.channels.values.filter { it.isPlaying && !it.isMuted }
    val ambienceLevel = playing.map { it.volume }.maxOrNull() ?: 0.35f
    val shape = RoundedCornerShape(24.dp)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(
                Brush.verticalGradient(
                    listOf(Color.White.copy(alpha = 0.10f), Color.White.copy(alpha = 0.04f))
                )
            )
            .border(1.dp, gold.copy(alpha = 0.28f), shape)
            .padding(horizontal = 14.dp, vertical = 12.dp)
            .testTag("ambience_quick_panel")
    ) {
        Column {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.ambience_panel_title),
                    color = gold,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = stringResource(R.string.ambience_volume) + " " + (ambienceLevel * 100).toInt() + "%",
                    color = Color.White.copy(alpha = 0.7f),
                    fontSize = 11.sp
                )
            }
            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                AmbientSoundId.entries.forEach { id ->
                    val channel = state.channels.getValue(id)
                    val lit = channel.isPlaying && !channel.isMuted
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(if (lit) gold.copy(alpha = 0.20f) else Color.White.copy(alpha = 0.05f))
                            .border(1.dp, if (lit) gold.copy(alpha = 0.75f) else Color.White.copy(alpha = 0.10f), CircleShape)
                            .clickable { onToggleSound(id) }
                            .testTag("ambience_chip_${id.key}"),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = ambientIconFor(id),
                            contentDescription = id.displayTitle(),
                            tint = if (lit) gold else Color.White.copy(alpha = 0.55f),
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
            }
            Spacer(Modifier.height(10.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = stringResource(R.string.ambience_recitation_volume),
                    color = Color.White.copy(alpha = 0.75f),
                    fontSize = 11.sp,
                    modifier = Modifier.width(64.dp)
                )
                Slider(
                    value = state.quranVolume.coerceIn(0f, 1f),
                    onValueChange = onRecitationVolume,
                    colors = SliderDefaults.colors(thumbColor = gold, activeTrackColor = gold.copy(alpha = 0.85f)),
                    modifier = Modifier.weight(1f).testTag("ambience_slider_recitation")
                )
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = stringResource(R.string.ambience_volume),
                    color = Color.White.copy(alpha = 0.75f),
                    fontSize = 11.sp,
                    modifier = Modifier.width(64.dp)
                )
                Slider(
                    value = ambienceLevel.coerceIn(0f, 1f),
                    onValueChange = { value -> onAmbienceVolume(value) },
                    colors = SliderDefaults.colors(thumbColor = gold, activeTrackColor = gold.copy(alpha = 0.85f)),
                    modifier = Modifier.weight(1f).testTag("ambience_slider_level")
                )
            }
        }
    }
}
