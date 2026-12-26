package app.triplay.feature.music.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import app.triplay.feature.music.model.Song
import app.triplay.feature.music.playback.MusicController

/** Songs with play/shuffle buttons on top. [onRemoveSong] adds a remove action (playlists). */
@Composable
internal fun SongList(
    songs: List<Song>,
    currentMediaId: String?,
    onRemoveSong: ((Song) -> Unit)? = null,
    showPlaybackButtons: Boolean = true,
    contentPadding: PaddingValues = PaddingValues(),
    footer: LazyListScope.() -> Unit = {},
) {
    LazyColumn(contentPadding = contentPadding) {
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
                onClick = {
                    MusicController.playSongs(
                        songs = songs,
                        startIndex = index,
                    )
                },
                onRemove = onRemoveSong?.let { remove -> { remove(song) } },
            )
        }
        footer()
    }
}

@Composable
private fun SongRow(song: Song, isCurrent: Boolean, onClick: () -> Unit, onRemove: (() -> Unit)?) {
    val titleColor = if (isCurrent) {
        MaterialTheme.colorScheme.primary
    } else {
        MaterialTheme.colorScheme.onSurface
    }
    ListItem(
        modifier = Modifier.clickable(onClick = onClick),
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
            SongMenu(
                song = song,
                onRemoveFromPlaylist = onRemove,
            )
        },
        colors = ListItemDefaults.colors(containerColor = Color.Transparent),
    )
}
