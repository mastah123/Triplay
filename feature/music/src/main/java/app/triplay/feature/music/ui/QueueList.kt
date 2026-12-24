package app.triplay.feature.music.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import app.triplay.feature.music.playback.MusicController
import app.triplay.feature.music.playback.QueueItem

@Composable
internal fun QueueList(queue: List<QueueItem>, currentIndex: Int) {
    val listState = rememberLazyListState(initialFirstVisibleItemIndex = currentIndex)
    val keyed = remember(queue) {
        val seen = mutableMapOf<String, Int>()
        queue.map { item ->
            val count = seen.merge(
                item.mediaId,
                1,
                Int::plus,
            )
            "${item.mediaId}#$count" to item
        }
    }
    ReorderableList(
        items = keyed,
        keyOf = { it.first },
        onMove = MusicController::moveQueueItem,
        listState = listState,
    ) { index, (_, item) ->
        val titleColor = if (index == currentIndex) {
            MaterialTheme.colorScheme.primary
        } else {
            MaterialTheme.colorScheme.onSurface
        }
        ListItem(
            modifier = Modifier.clickable { MusicController.skipToQueueItem(index) },
            headlineContent = {
                Text(
                    text = item.title,
                    color = titleColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            },
            supportingContent = {
                Text(
                    text = item.artist,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            },
            colors = ListItemDefaults.colors(containerColor = Color.Transparent),
        )
    }
}
