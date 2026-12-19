package app.triplay.feature.music.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import app.triplay.feature.music.playback.MusicController
import app.triplay.feature.music.playback.NowPlayingState
import app.triplay.feature.music.util.formatDuration
import kotlinx.coroutines.delay

private const val POSITION_POLL_INTERVAL_MS = 500L

@Composable
internal fun PlaybackProgress(state: NowPlayingState) {
    var positionMs by remember { mutableLongStateOf(value = 0L) }
    var draggedPosition by remember { mutableStateOf<Float?>(value = null) }

    LaunchedEffect(
        state.mediaId,
        state.isPlaying,
    ) {
        positionMs = MusicController.currentPositionMs()
        while (state.isPlaying) {
            delay(POSITION_POLL_INTERVAL_MS)
            positionMs = MusicController.currentPositionMs()
        }
    }

    val durationMs = state.durationMs.coerceAtLeast(1L)
    val shownPosition = draggedPosition ?: positionMs
        .coerceIn(
            0L,
            durationMs,
        )
        .toFloat()

    Slider(
        value = shownPosition,
        onValueChange = { draggedPosition = it },
        onValueChangeFinished = {
            draggedPosition?.let { target ->
                MusicController.seekTo(target.toLong())
                positionMs = target.toLong()
            }
            draggedPosition = null
        },
        valueRange = 0f..durationMs.toFloat(),
    )
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            text = formatDuration(shownPosition.toLong()),
            style = MaterialTheme.typography.labelMedium,
        )
        Text(
            text = formatDuration(state.durationMs),
            style = MaterialTheme.typography.labelMedium,
        )
    }
}
