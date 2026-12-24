package app.triplay.feature.music.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import app.triplay.feature.music.R
import app.triplay.feature.music.model.Song
import app.triplay.feature.music.playback.MusicController

/** All songs with a floating shuffle button. */
@Composable
internal fun SongsTab(songs: List<Song>, currentMediaId: String?) {
    if (songs.isEmpty()) {
        CenteredMessage(messageRes = R.string.music_no_results)
        return
    }
    Box(modifier = Modifier.fillMaxSize()) {
        SongList(
            songs = songs,
            currentMediaId = currentMediaId,
            showPlaybackButtons = false,
            contentPadding = PaddingValues(bottom = 88.dp),
        )
        FloatingActionButton(
            onClick = {
                MusicController.playSongs(
                    songs = songs,
                    startIndex = songs.indices.random(),
                    shuffle = true,
                )
            },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp),
        ) {
            Icon(
                imageVector = Icons.Rounded.Shuffle,
                contentDescription = stringResource(R.string.music_shuffle_all),
            )
        }
    }
}
