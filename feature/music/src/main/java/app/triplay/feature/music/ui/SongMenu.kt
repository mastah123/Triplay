package app.triplay.feature.music.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import app.triplay.feature.music.R
import app.triplay.feature.music.model.Song
import app.triplay.feature.music.playback.MusicController
import app.triplay.feature.music.util.showMessage

/** Per-song actions. [onRemoveFromPlaylist] is set only on playlist screens. */
@Composable
internal fun SongMenu(song: Song, onRemoveFromPlaylist: (() -> Unit)?) {
    val context = LocalContext.current
    var isExpanded by remember { mutableStateOf(value = false) }
    var showAddDialog by remember { mutableStateOf(value = false) }

    Box {
        IconButton(onClick = { isExpanded = true }) {
            Icon(
                imageVector = Icons.Rounded.MoreVert,
                contentDescription = stringResource(R.string.music_more),
            )
        }
        DropdownMenu(
            expanded = isExpanded,
            onDismissRequest = { isExpanded = false },
        ) {
            DropdownMenuItem(
                text = { Text(text = stringResource(R.string.music_play_next)) },
                onClick = {
                    isExpanded = false
                    MusicController.playNext(song)
                    context.showMessage(R.string.music_will_play_next)
                },
            )
            DropdownMenuItem(
                text = { Text(text = stringResource(R.string.music_add_to_queue)) },
                onClick = {
                    isExpanded = false
                    MusicController.addToQueue(song)
                    context.showMessage(R.string.music_added_to_queue)
                },
            )
            DropdownMenuItem(
                text = { Text(text = stringResource(R.string.music_add_to_playlist)) },
                onClick = {
                    isExpanded = false
                    showAddDialog = true
                },
            )
            if (onRemoveFromPlaylist != null) {
                DropdownMenuItem(
                    text = { Text(text = stringResource(R.string.music_remove_from_playlist)) },
                    onClick = {
                        isExpanded = false
                        onRemoveFromPlaylist()
                    },
                )
            }
        }
    }

    if (showAddDialog) {
        AddToPlaylistDialog(
            song = song,
            onDismiss = { showAddDialog = false },
        )
    }
}
