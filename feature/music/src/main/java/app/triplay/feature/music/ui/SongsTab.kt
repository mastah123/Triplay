package app.triplay.feature.music.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import app.triplay.feature.music.R
import app.triplay.feature.music.model.Song

/** All songs with a floating button that resumes the last played one. */
@Composable
internal fun SongsTab(songs: List<Song>, currentMediaId: String?, onPlayLast: () -> Unit) {
    if (songs.isEmpty()) {
        CenteredMessage(messageRes = R.string.music_no_results)
        return
    }
    var isSelecting by remember { mutableStateOf(value = false) }
    Box(modifier = Modifier.fillMaxSize()) {
        SongList(
            songs = songs,
            currentMediaId = currentMediaId,
            showPlaybackButtons = false,
            contentPadding = PaddingValues(bottom = 88.dp),
            onSelectingChange = { isSelecting = it },
        )
        if (!isSelecting) {
            FloatingActionButton(
                onClick = onPlayLast,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(16.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.PlayArrow,
                    contentDescription = stringResource(R.string.music_play_last),
                )
            }
        }
    }
}
