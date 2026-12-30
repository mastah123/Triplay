package app.triplay.feature.music.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.triplay.feature.music.R
import app.triplay.feature.music.data.MusicPlaylists
import app.triplay.feature.music.model.Playlist
import app.triplay.feature.music.model.SavedTrack
import app.triplay.feature.music.model.Song
import app.triplay.feature.music.util.showMessage

@Composable
internal fun NamePlaylistDialog(onConfirm: (String) -> Unit, onDismiss: () -> Unit) {
    var name by rememberSaveable { mutableStateOf(value = "") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text = stringResource(R.string.music_new_playlist)) },
        text = {
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text(text = stringResource(R.string.music_playlist_name)) },
                singleLine = true,
            )
        },
        confirmButton = {
            TextButton(
                onClick = { onConfirm(name.trim()) },
                enabled = name.isNotBlank(),
            ) {
                Text(text = stringResource(R.string.music_create))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(text = stringResource(R.string.music_cancel))
            }
        },
    )
}

@Composable
internal fun DeletePlaylistDialog(
    playlist: Playlist,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text = stringResource(R.string.music_delete_playlist_title)) },
        text = {
            Text(
                text = stringResource(
                    R.string.music_delete_playlist_message,
                    playlist.name,
                ),
            )
        },
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text(text = stringResource(R.string.music_delete))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(text = stringResource(R.string.music_cancel))
            }
        },
    )
}

@Composable
internal fun AddToPlaylistDialog(song: Song, onDismiss: () -> Unit) {
    PlaylistPicker(
        contains = { song.id in it.songIds },
        onAdd = { playlistId ->
            MusicPlaylists.addSong(
                playlistId,
                song.id,
            )
        },
        onDismiss = onDismiss,
    )
}

/** Puts several songs in a playlist. */
@Composable
internal fun AddSongsDialog(songIds: List<Long>, onDismiss: () -> Unit) {
    PlaylistPicker(
        contains = { it.songIds.containsAll(songIds) },
        onAdd = { playlistId ->
            MusicPlaylists.addSongs(
                playlistId,
                songIds,
            )
        },
        onDismiss = onDismiss,
    )
}

/** Puts an online item in a playlist. */
@Composable
fun AddTrackDialog(track: SavedTrack, onDismiss: () -> Unit) {
    val context = LocalContext.current
    LaunchedEffect(key1 = Unit) { MusicPlaylists.load(context) }
    PlaylistPicker(
        contains = { playlist -> playlist.tracks.any { it.url == track.url } },
        onAdd = { playlistId ->
            MusicPlaylists.addTrack(
                playlistId,
                track,
            )
        },
        onDismiss = onDismiss,
    )
}

@Composable
private fun PlaylistPicker(
    contains: (Playlist) -> Boolean,
    onAdd: (playlistId: Long) -> Unit,
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val playlists by MusicPlaylists.state.collectAsStateWithLifecycle()
    var isCreating by remember { mutableStateOf(value = false) }

    if (isCreating) {
        NamePlaylistDialog(
            onConfirm = { name ->
                val playlistId = MusicPlaylists.create(name)
                onAdd(playlistId)
                context.showMessage(
                    R.string.music_added_to_playlist,
                    name,
                )
                onDismiss()
            },
            onDismiss = onDismiss,
        )
        return
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text = stringResource(R.string.music_add_to_playlist)) },
        text = {
            LazyColumn(modifier = Modifier.heightIn(max = 320.dp)) {
                item(key = "new_playlist") {
                    ListItem(
                        modifier = Modifier.clickable { isCreating = true },
                        headlineContent = {
                            Text(text = stringResource(R.string.music_new_playlist))
                        },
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
                        modifier = Modifier.clickable {
                            if (contains(playlist)) {
                                context.showMessage(
                                    R.string.music_already_in_playlist,
                                    playlist.name,
                                )
                            } else {
                                onAdd(playlist.id)
                                context.showMessage(
                                    R.string.music_added_to_playlist,
                                    playlist.name,
                                )
                            }
                            onDismiss()
                        },
                        headlineContent = { Text(text = playlist.name) },
                        colors = ListItemDefaults.colors(containerColor = Color.Transparent),
                    )
                }
            }
        },
        confirmButton = {},
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(text = stringResource(R.string.music_cancel))
            }
        },
    )
}
