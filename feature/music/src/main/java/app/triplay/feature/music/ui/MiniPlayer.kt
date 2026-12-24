package app.triplay.feature.music.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.triplay.feature.music.playback.MusicController

/** The now-playing bar and player sheet, shown only while something is loaded. */
@Composable
fun MiniPlayer() {
    val nowPlaying by MusicController.state.collectAsStateWithLifecycle()
    val showSheet by MusicController.playerVisible.collectAsStateWithLifecycle()
    val inPictureInPicture by MusicController.inPictureInPicture.collectAsStateWithLifecycle()

    if (nowPlaying.hasMedia) {
        NowPlayingBar(
            state = nowPlaying,
            onClick = { MusicController.setPlayerVisible(true) },
        )
    }
    if (showSheet && nowPlaying.hasMedia && !inPictureInPicture) {
        NowPlayingSheet(
            state = nowPlaying,
            onDismiss = { MusicController.setPlayerVisible(false) },
        )
    }
}
