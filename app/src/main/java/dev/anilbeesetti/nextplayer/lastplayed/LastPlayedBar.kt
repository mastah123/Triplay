package dev.anilbeesetti.nextplayer.lastplayed

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.triplay.feature.music.lastplayed.LastPlayed
import app.triplay.feature.music.playback.MusicController
import app.triplay.feature.music.ui.MiniPlayer
import app.triplay.feature.music.ui.ResumeBar
import kotlinx.coroutines.launch

/**
 * One bar for whatever was played last. A song loaded in the music player shows the live player;
 * anything else (a video, or a song after a restart) shows a resume bar.
 */
@Composable
fun LastPlayedBar() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val entry by LastPlayed.state.collectAsStateWithLifecycle()
    val nowPlaying by MusicController.state.collectAsStateWithLifecycle()

    LaunchedEffect(key1 = Unit) {
        LastPlayed.initialize(context)
        MusicController.connect(context)
    }

    val playerRequested by MusicController.playerVisible.collectAsStateWithLifecycle()

    val last = entry
    val isLoadedInMusicPlayer = nowPlaying.hasMedia &&
        (playerRequested || nowPlaying.mediaId == last?.mediaId)
    if (isLoadedInMusicPlayer) {
        MiniPlayer()
    } else if (last != null) {
        ResumeBar(
            title = last.title,
            subtitle = last.subtitle,
            artworkUrl = last.artworkUrl,
            isVideo = last.isVideo,
            onResume = {
                val usesMusicPlayer = !last.isVideo || last.onlineUrl != null
                if (usesMusicPlayer) MusicController.setPlayerVisible(true)
                scope.launch {
                    resumeLastPlayed(
                        context,
                        last,
                    )
                }
            },
        )
    }
}
