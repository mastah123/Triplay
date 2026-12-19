package app.triplay.feature.music.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import app.triplay.feature.music.R
import app.triplay.feature.music.model.Album

@Composable
internal fun AlbumList(albums: List<Album>, onAlbumClick: (Album) -> Unit) {
    LazyColumn {
        items(
            items = albums,
            key = { it.id },
        ) { album ->
            val songCount = pluralStringResource(
                R.plurals.music_song_count,
                album.songs.size,
                album.songs.size,
            )
            ListItem(
                modifier = Modifier.clickable { onAlbumClick(album) },
                headlineContent = {
                    Text(
                        text = album.title,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                },
                supportingContent = {
                    Text(
                        text = "${album.artist} • $songCount",
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                },
                leadingContent = {
                    ArtworkImage(
                        model = album.artworkUri,
                        modifier = Modifier.size(56.dp),
                    )
                },
                colors = ListItemDefaults.colors(containerColor = Color.Transparent),
            )
        }
    }
}
