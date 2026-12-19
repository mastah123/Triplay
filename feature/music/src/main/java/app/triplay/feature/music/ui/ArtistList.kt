package app.triplay.feature.music.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.text.style.TextOverflow
import app.triplay.feature.music.R
import app.triplay.feature.music.model.Artist

@Composable
internal fun ArtistList(artists: List<Artist>, onArtistClick: (Artist) -> Unit) {
    LazyColumn {
        items(
            items = artists,
            key = { it.name },
        ) { artist ->
            val songCount = pluralStringResource(
                R.plurals.music_song_count,
                artist.songs.size,
                artist.songs.size,
            )
            val albumCount = pluralStringResource(
                R.plurals.music_album_count,
                artist.albumCount,
                artist.albumCount,
            )
            ListItem(
                modifier = Modifier.clickable { onArtistClick(artist) },
                headlineContent = {
                    Text(
                        text = artist.name,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                },
                supportingContent = { Text(text = "$songCount • $albumCount") },
                leadingContent = {
                    Icon(
                        imageVector = Icons.Rounded.Person,
                        contentDescription = null,
                    )
                },
                colors = ListItemDefaults.colors(containerColor = Color.Transparent),
            )
        }
    }
}
