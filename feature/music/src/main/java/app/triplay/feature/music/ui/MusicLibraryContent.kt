package app.triplay.feature.music.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.triplay.feature.music.R
import app.triplay.feature.music.data.LibraryState
import app.triplay.feature.music.data.MusicLibrary
import app.triplay.feature.music.data.MusicPlaylists
import app.triplay.feature.music.lastplayed.LastPlayedEntry
import app.triplay.feature.music.playback.MusicController
import dev.anilbeesetti.nextplayer.core.ui.components.LocalNavigationBottomPadding

@Composable
internal fun MusicLibraryContent(onResumeOnline: (LastPlayedEntry) -> Unit) {
    val context = LocalContext.current
    val libraryState by MusicLibrary.state.collectAsStateWithLifecycle()
    val nowPlaying by MusicController.state.collectAsStateWithLifecycle()

    LaunchedEffect(key1 = Unit) {
        MusicController.connect(context)
        MusicPlaylists.load(context)
        MusicLibrary.refresh(context)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .padding(bottom = LocalNavigationBottomPadding.current),
    ) {
        Column(modifier = Modifier.weight(weight = 1f)) {
            when (val state = libraryState) {
                LibraryState.Loading -> LoadingIndicator()

                LibraryState.Failed -> CenteredMessage(messageRes = R.string.music_failed)

                is LibraryState.Ready -> if (state.songs.isEmpty()) {
                    CenteredMessage(messageRes = R.string.music_empty)
                } else {
                    LibraryBrowser(
                        library = state,
                        currentMediaId = nowPlaying.mediaId,
                        onResumeOnline = onResumeOnline,
                    )
                }
            }
        }
    }
}
