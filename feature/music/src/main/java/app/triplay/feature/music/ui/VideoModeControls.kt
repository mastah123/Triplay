package app.triplay.feature.music.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import app.triplay.feature.music.R
import app.triplay.feature.music.playback.MusicController
import app.triplay.feature.music.playback.NowPlayingState
import app.triplay.feature.music.playback.defaultVideoHeight
import app.triplay.feature.music.settings.MusicSettings

/** Audio or video switch and the quality menu for an online item. */
@Composable
internal fun VideoModeControls(state: NowPlayingState) {
    val context = LocalContext.current
    var showQualities by remember { mutableStateOf(value = false) }
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(
            space = 8.dp,
            alignment = Alignment.CenterHorizontally,
        ),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        FilterChip(
            selected = !state.isVideo,
            onClick = { if (state.isVideo) MusicController.setVideoHeight(null) },
            label = { Text(text = stringResource(R.string.music_mode_audio)) },
        )
        FilterChip(
            selected = state.isVideo,
            onClick = {
                if (!state.isVideo) {
                    val height = defaultVideoHeight(
                        heights = state.videoHeights,
                        preferred = MusicSettings.state.value.preferredVideoHeight,
                    )
                    MusicController.setVideoHeight(height)
                }
            },
            label = { Text(text = stringResource(R.string.music_mode_video)) },
        )
        if (state.isVideo) {
            Box {
                TextButton(onClick = { showQualities = true }) {
                    Text(text = qualityLabel(state.videoHeight ?: 0))
                }
                DropdownMenu(
                    expanded = showQualities,
                    onDismissRequest = { showQualities = false },
                ) {
                    state.videoHeights.forEach { height ->
                        DropdownMenuItem(
                            text = { Text(text = qualityLabel(height)) },
                            onClick = {
                                showQualities = false
                                if (height > 0) {
                                    MusicSettings.setPreferredVideoHeight(
                                        context = context,
                                        height = height,
                                    )
                                }
                                MusicController.setVideoHeight(height)
                            },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun qualityLabel(height: Int): String = if (height > 0) {
    stringResource(
        R.string.music_quality_height,
        height,
    )
} else {
    stringResource(R.string.music_quality_auto)
}
