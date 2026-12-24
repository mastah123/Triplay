package app.triplay.feature.music.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.LibraryMusic
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.pluralStringResource
import app.triplay.feature.music.R
import app.triplay.feature.music.model.Genre

@Composable
internal fun GenreList(genres: List<Genre>, onGenreClick: (Genre) -> Unit) {
    LazyColumn {
        items(
            items = genres,
            key = { it.name },
        ) { genre ->
            val songCount = pluralStringResource(
                R.plurals.music_song_count,
                genre.songs.size,
                genre.songs.size,
            )
            ListItem(
                modifier = Modifier.clickable { onGenreClick(genre) },
                headlineContent = { Text(text = genre.name) },
                supportingContent = { Text(text = songCount) },
                leadingContent = {
                    Icon(
                        imageVector = Icons.Rounded.LibraryMusic,
                        contentDescription = null,
                    )
                },
                colors = ListItemDefaults.colors(containerColor = Color.Transparent),
            )
        }
    }
}
