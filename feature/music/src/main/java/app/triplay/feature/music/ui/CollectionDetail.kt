package app.triplay.feature.music.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import app.triplay.feature.music.R
import app.triplay.feature.music.model.SavedTrack
import app.triplay.feature.music.model.Song

/** Songs of one album, artist or playlist, with a back button to the library lists. */
@Composable
internal fun CollectionDetail(
    title: String,
    subtitle: String,
    songs: List<Song>,
    currentMediaId: String?,
    onBack: () -> Unit,
    onRemoveSong: ((Song) -> Unit)? = null,
    tracks: List<SavedTrack> = emptyList(),
    onPlayTrack: (SavedTrack) -> Unit = {},
    onRemoveTrack: (SavedTrack) -> Unit = {},
) {
    Column {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = stringResource(R.string.music_back),
                )
            }
            Column(modifier = Modifier.padding(end = 16.dp)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        if (songs.isEmpty() && tracks.isEmpty()) {
            CenteredMessage(messageRes = R.string.music_playlist_empty)
        } else {
            SongList(
                songs = songs,
                currentMediaId = currentMediaId,
                onRemoveSong = onRemoveSong,
                showPlaybackButtons = songs.isNotEmpty(),
                footer = {
                    items(items = tracks) { track ->
                        TrackRow(
                            track = track,
                            onClick = { onPlayTrack(track) },
                            onRemove = { onRemoveTrack(track) },
                        )
                    }
                },
            )
        }
    }
}

@Composable
private fun TrackRow(track: SavedTrack, onClick: () -> Unit, onRemove: () -> Unit) {
    ListItem(
        modifier = Modifier.clickable(onClick = onClick),
        leadingContent = {
            ArtworkImage(
                model = track.artworkUrl,
                modifier = Modifier.size(56.dp),
            )
        },
        headlineContent = {
            Text(
                text = track.title,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        },
        supportingContent = {
            Text(
                text = track.artist,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        },
        trailingContent = {
            IconButton(onClick = onRemove) {
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = stringResource(R.string.music_remove_from_playlist),
                )
            }
        },
        colors = ListItemDefaults.colors(containerColor = Color.Transparent),
    )
}
