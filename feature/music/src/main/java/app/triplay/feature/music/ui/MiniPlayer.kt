package app.triplay.feature.music.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.triplay.feature.music.playback.MusicController

/** The now-playing bar and player sheet, shown only while something is loaded. */
@Composable
fun MiniPlayer() {
    val nowPlaying by MusicController.state.collectAsStateWithLifecycle()
    var showSheet by rememberSaveable { mutableStateOf(value = false) }

    if (nowPlaying.hasMedia) {
        NowPlayingBar(
            state = nowPlaying,
            onClick = { showSheet = true },
        )
    }
    if (showSheet && nowPlaying.hasMedia) {
        NowPlayingSheet(
            state = nowPlaying,
            onDismiss = { showSheet = false },
        )
    }
}
