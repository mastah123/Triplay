package app.triplay.feature.music.ui

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.triplay.feature.music.R
import app.triplay.feature.music.equalizer.EqualizerBands
import app.triplay.feature.music.equalizer.EqualizerPreset
import app.triplay.feature.music.equalizer.EqualizerSettings
import app.triplay.feature.music.equalizer.EqualizerState

/** On and off switch, presets and one slider for each of the device's bands. */
@Composable
internal fun EqualizerDialog(onDismiss: () -> Unit) {
    val context = LocalContext.current
    val state by EqualizerSettings.state.collectAsStateWithLifecycle()
    val bands by EqualizerSettings.bands.collectAsStateWithLifecycle()
    LaunchedEffect(key1 = Unit) { EqualizerSettings.initialize(context) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text = stringResource(R.string.music_equalizer)) },
        text = {
            val available = bands
            if (available == null) {
                Text(text = stringResource(R.string.music_equalizer_unavailable))
            } else {
                EqualizerControls(
                    state = state,
                    bands = available,
                )
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(text = stringResource(android.R.string.ok))
            }
        },
    )
}

@Composable
private fun EqualizerControls(state: EqualizerState, bands: EqualizerBands) {
    val levels = List(bands.frequenciesHz.size) { state.levels.getOrElse(it) { 0 } }
    Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = stringResource(R.string.music_equalizer_on),
                modifier = Modifier.weight(weight = 1f),
            )
            Switch(
                checked = state.enabled,
                onCheckedChange = { EqualizerSettings.update(state.copy(enabled = it)) },
            )
        }
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            EqualizerPreset.entries.forEach { preset ->
                AssistChip(
                    onClick = {
                        val curve = preset.levels(
                            frequenciesHz = bands.frequenciesHz,
                            range = bands.range,
                        )
                        EqualizerSettings.update(
                            EqualizerState(
                                enabled = true,
                                levels = curve,
                            ),
                        )
                    },
                    label = { Text(text = stringResource(presetLabel(preset))) },
                )
            }
        }
        bands.frequenciesHz.forEachIndexed { index, hz ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = if (hz >= 1000) "${hz / 1000} kHz" else "$hz Hz",
                    modifier = Modifier.width(64.dp),
                )
                Slider(
                    value = levels[index].toFloat(),
                    onValueChange = { value ->
                        val changed = levels.toMutableList()
                        changed[index] = value.toInt()
                        EqualizerSettings.update(state.copy(levels = changed))
                    },
                    valueRange = bands.range.first.toFloat()..bands.range.last.toFloat(),
                    enabled = state.enabled,
                )
            }
        }
    }
}

private fun presetLabel(preset: EqualizerPreset): Int = when (preset) {
    EqualizerPreset.FLAT -> R.string.music_preset_flat
    EqualizerPreset.BASS -> R.string.music_preset_bass
    EqualizerPreset.VOCAL -> R.string.music_preset_vocal
    EqualizerPreset.TREBLE -> R.string.music_preset_treble
}
