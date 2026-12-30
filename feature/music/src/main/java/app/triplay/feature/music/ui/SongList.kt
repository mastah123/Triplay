package app.triplay.feature.music.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.SelectAll
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import app.triplay.feature.music.R
import app.triplay.feature.music.model.Song
import app.triplay.feature.music.playback.MusicController
import dev.anilbeesetti.nextplayer.core.ui.components.BindTopLevelBottomBarVisible

/** Songs with play/shuffle buttons on top. [onRemoveSong] adds a remove action (playlists). */
@Composable
internal fun SongList(
    songs: List<Song>,
    currentMediaId: String?,
    onRemoveSong: ((Song) -> Unit)? = null,
    showPlaybackButtons: Boolean = true,
    contentPadding: PaddingValues = PaddingValues(),
    footer: LazyListScope.() -> Unit = {},
    onSelectingChange: (Boolean) -> Unit = {},
) {
    var selectedIds by remember { mutableStateOf<Set<Long>>(value = emptySet()) }
    val selected = songs.filter { it.id in selectedIds }
    val isSelecting = selected.isNotEmpty()

    fun toggle(song: Song) {
        selectedIds = if (song.id in selectedIds) selectedIds - song.id else selectedIds + song.id
    }

    BindTopLevelBottomBarVisible(visible = !isSelecting)
    BackHandler(enabled = isSelecting) { selectedIds = emptySet() }
    LaunchedEffect(key1 = isSelecting) { onSelectingChange(isSelecting) }

    Column {
        if (isSelecting) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = { selectedIds = emptySet() }) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = stringResource(R.string.music_selection_close),
                    )
                }
                Text(
                    text = stringResource(
                        R.string.music_selected_count,
                        selected.size,
                        songs.size,
                    ),
                    modifier = Modifier.weight(weight = 1f),
                )
                IconButton(onClick = { selectedIds = songs.map { it.id }.toSet() }) {
                    Icon(
                        imageVector = Icons.Rounded.SelectAll,
                        contentDescription = stringResource(R.string.music_select_all),
                    )
                }
            }
        }
        LazyColumn(
            modifier = Modifier.weight(
                weight = 1f,
                fill = false,
            ),
            contentPadding = if (isSelecting) PaddingValues() else contentPadding,
        ) {
            if (showPlaybackButtons) {
                item(key = "playback_buttons") {
                    PlaybackButtons(songs = songs)
                }
            }
            itemsIndexed(
                items = songs,
                key = { _, song -> song.id },
            ) { index, song ->
                SongRow(
                    song = song,
                    isCurrent = song.id.toString() == currentMediaId,
                    isSelecting = isSelecting,
                    isSelected = song.id in selectedIds,
                    onClick = {
                        if (isSelecting) {
                            toggle(song)
                        } else {
                            MusicController.playSongs(
                                songs = songs,
                                startIndex = index,
                            )
                        }
                    },
                    onLongClick = { toggle(song) },
                    onRemove = onRemoveSong?.let { remove -> { remove(song) } },
                )
            }
            footer()
        }
        if (isSelecting) {
            SongSelectionActions(
                selected = selected,
                onDone = { selectedIds = emptySet() },
            )
        }
    }
}

@Composable
private fun SongRow(
    song: Song,
    isCurrent: Boolean,
    isSelecting: Boolean,
    isSelected: Boolean,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    onRemove: (() -> Unit)?,
) {
    val titleColor = if (isCurrent) {
        MaterialTheme.colorScheme.primary
    } else {
        MaterialTheme.colorScheme.onSurface
    }
    ListItem(
        modifier = Modifier.combinedClickable(
            onClick = onClick,
            onLongClick = onLongClick,
        ),
        headlineContent = {
            Text(
                text = song.title,
                color = titleColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        },
        supportingContent = {
            Text(
                text = song.artist,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        },
        leadingContent = {
            ArtworkImage(
                model = song.artworkUri.toString(),
                modifier = Modifier.size(56.dp),
            )
        },
        trailingContent = {
            if (isSelecting) {
                Checkbox(
                    checked = isSelected,
                    onCheckedChange = { onClick() },
                )
            } else {
                SongMenu(
                    song = song,
                    onRemoveFromPlaylist = onRemove,
                )
            }
        },
        colors = ListItemDefaults.colors(containerColor = Color.Transparent),
    )
}
