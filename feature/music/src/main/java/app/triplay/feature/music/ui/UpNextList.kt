package app.triplay.feature.music.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.triplay.feature.music.R
import app.triplay.feature.music.playback.UpNext
import app.triplay.feature.music.playback.UpNextEntry

/** Recommended items waiting to play, with controls to reorder and remove them. */
@Composable
internal fun UpNextList() {
    val entries by UpNext.entries.collectAsStateWithLifecycle()
    if (entries.isEmpty()) {
        Text(
            text = stringResource(R.string.music_up_next_empty),
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.padding(24.dp),
        )
        return
    }
    ReorderableList(
        items = entries,
        keyOf = { it.id },
        onMove = UpNext::move,
    ) { _, entry -> UpNextRow(entry) }
}

@Composable
private fun UpNextRow(entry: UpNextEntry) {
    ListItem(
        modifier = Modifier.clickable { UpNext.pick(entry.id) },
        leadingContent = {
            ArtworkImage(
                model = entry.artworkUrl,
                modifier = Modifier.size(40.dp),
            )
        },
        headlineContent = {
            Text(
                text = entry.title,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        },
        supportingContent = {
            Text(
                text = entry.artist,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        },
        trailingContent = {
            IconButton(onClick = { UpNext.remove(entry.id) }) {
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = stringResource(R.string.music_up_next_remove),
                )
            }
        },
        colors = ListItemDefaults.colors(containerColor = Color.Transparent),
    )
}
