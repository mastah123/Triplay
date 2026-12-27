package app.triplay.feature.music.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.PlaylistAdd
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.triplay.feature.music.R
import app.triplay.feature.music.data.MusicPlaylists
import app.triplay.feature.music.model.FAVORITES_ID
import app.triplay.feature.music.model.SavedTrack
import app.triplay.feature.music.model.Song
import app.triplay.feature.music.playback.NowPlayingState

/** Favorite, add to playlist, sleep timer, equalizer and, for online items, download. */
@Composable
internal fun PlayerActions(state: NowPlayingState, onDownload: () -> Unit) {
    val context = LocalContext.current
    val playlists by MusicPlaylists.state.collectAsStateWithLifecycle()
    var isAdding by remember { mutableStateOf(value = false) }
    var isEqualizing by remember { mutableStateOf(value = false) }
    LaunchedEffect(key1 = Unit) { MusicPlaylists.load(context) }

    val track = state.pageUrl?.let {
        SavedTrack(
            url = it,
            title = state.title,
            artist = state.artist,
            artworkUrl = state.artworkUri,
            service = state.serviceName.orEmpty(),
        )
    }
    val songId = if (track == null) state.mediaId?.toLongOrNull() else null
    val favorites = playlists.firstOrNull { it.id == FAVORITES_ID }
    val isFavorite = if (track != null) {
        favorites?.tracks?.any { it.url == track.url } == true
    } else {
        songId != null && favorites?.songIds?.contains(songId) == true
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceEvenly,
    ) {
        if (track != null || songId != null) {
            IconButton(
                onClick = {
                    if (track != null) {
                        MusicPlaylists.toggleFavorite(track)
                    } else if (songId != null) {
                        MusicPlaylists.toggleFavorite(songId)
                    }
                },
            ) {
                Icon(
                    imageVector = if (isFavorite) {
                        Icons.Rounded.Favorite
                    } else {
                        Icons.Rounded.FavoriteBorder
                    },
                    contentDescription = stringResource(R.string.music_favorite),
                    tint = MaterialTheme.colorScheme.primary,
                )
            }
            IconButton(onClick = { isAdding = true }) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.PlaylistAdd,
                    contentDescription = stringResource(R.string.music_add_to_playlist),
                )
            }
        }
        SleepTimerButton()
        IconButton(onClick = { isEqualizing = true }) {
            Icon(
                imageVector = Icons.Rounded.GraphicEq,
                contentDescription = stringResource(R.string.music_equalizer),
            )
        }
        if (track != null) {
            IconButton(onClick = onDownload) {
                Icon(
                    imageVector = Icons.Rounded.Download,
                    contentDescription = stringResource(R.string.music_download),
                )
            }
        }
    }

    if (isEqualizing) EqualizerDialog(onDismiss = { isEqualizing = false })

    if (isAdding && track != null) {
        AddTrackDialog(
            track = track,
            onDismiss = { isAdding = false },
        )
    } else if (isAdding && songId != null) {
        AddToPlaylistDialog(
            song = Song(
                id = songId,
                title = state.title,
                artist = state.artist,
                album = "",
                albumId = 0L,
                durationMs = state.durationMs,
                trackNumber = 0,
            ),
            onDismiss = { isAdding = false },
        )
    }
}
