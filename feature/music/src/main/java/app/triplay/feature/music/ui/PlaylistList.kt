package app.triplay.feature.music.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.PlaylistPlay
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import app.triplay.feature.music.R
import app.triplay.feature.music.data.MusicPlaylists
import app.triplay.feature.music.model.FAVORITES_ID
import app.triplay.feature.music.model.Playlist

@Composable
internal fun PlaylistList(playlists: List<Playlist>, onPlaylistClick: (Playlist) -> Unit) {
    var showCreateDialog by remember { mutableStateOf(value = false) }
    var playlistToDelete by remember { mutableStateOf<Playlist?>(value = null) }

    LazyColumn {
        item(key = "create_playlist") {
            ListItem(
                modifier = Modifier.clickable { showCreateDialog = true },
                headlineContent = { Text(text = stringResource(R.string.music_new_playlist)) },
                leadingContent = {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = null,
                    )
                },
                colors = ListItemDefaults.colors(containerColor = Color.Transparent),
            )
        }
        items(
            items = playlists,
            key = { it.id },
        ) { playlist ->
            ListItem(
                modifier = Modifier.clickable { onPlaylistClick(playlist) },
                headlineContent = {
                    Text(
                        text = playlist.name,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                },
                supportingContent = {
                    Text(
                        text = pluralStringResource(
                            R.plurals.music_song_count,
                            playlist.size,
                            playlist.size,
                        ),
                    )
                },
                leadingContent = {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.PlaylistPlay,
                        contentDescription = null,
                    )
                },
                trailingContent = {
                    if (playlist.id != FAVORITES_ID) {
                        IconButton(onClick = { playlistToDelete = playlist }) {
                            Icon(
                                imageVector = Icons.Rounded.Delete,
                                contentDescription = stringResource(R.string.music_delete),
                            )
                        }
                    }
                },
                colors = ListItemDefaults.colors(containerColor = Color.Transparent),
            )
        }
    }

    if (showCreateDialog) {
        NamePlaylistDialog(
            onConfirm = { name ->
                MusicPlaylists.create(name)
                showCreateDialog = false
            },
            onDismiss = { showCreateDialog = false },
        )
    }

    playlistToDelete?.let { playlist ->
        DeletePlaylistDialog(
            playlist = playlist,
            onConfirm = {
                MusicPlaylists.delete(playlist.id)
                playlistToDelete = null
            },
            onDismiss = { playlistToDelete = null },
        )
    }
}
