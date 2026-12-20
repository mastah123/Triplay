package app.triplay.feature.online.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import app.triplay.feature.music.util.formatDuration
import app.triplay.feature.online.R
import app.triplay.feature.online.model.OnlineItem
import app.triplay.feature.online.model.OnlineService

@Composable
internal fun OnlineItemRow(
    item: OnlineItem,
    service: OnlineService,
    isResolving: Boolean,
    onPlayAudio: () -> Unit,
    onPlayVideo: () -> Unit,
) {
    ListItem(
        modifier = Modifier.clickable(onClick = if (service.hasVideo) onPlayVideo else onPlayAudio),
        headlineContent = {
            Text(
                text = item.title,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        },
        supportingContent = {
            Text(
                text = subtitle(item),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        },
        leadingContent = {
            Thumbnail(
                url = item.thumbnailUrl,
                modifier = Modifier.size(
                    width = 96.dp,
                    height = 54.dp,
                ),
            )
        },
        trailingContent = {
            if (isResolving) {
                CircularProgressIndicator(
                    modifier = Modifier.size(24.dp),
                    strokeWidth = 2.dp,
                )
            } else {
                ItemMenu(
                    hasVideo = service.hasVideo,
                    onPlayAudio = onPlayAudio,
                    onPlayVideo = onPlayVideo,
                )
            }
        },
        colors = ListItemDefaults.colors(containerColor = Color.Transparent),
    )
}

@Composable
private fun subtitle(item: OnlineItem): String {
    val length = if (item.isLive) {
        stringResource(R.string.online_live)
    } else if (item.durationSeconds > 0) {
        formatDuration(item.durationSeconds * MILLIS_PER_SECOND)
    } else {
        ""
    }
    return listOf(
        item.uploader,
        length,
    ).filter { it.isNotEmpty() }.joinToString(" • ")
}

@Composable
private fun ItemMenu(hasVideo: Boolean, onPlayAudio: () -> Unit, onPlayVideo: () -> Unit) {
    var isExpanded by remember { mutableStateOf(value = false) }
    Box {
        IconButton(onClick = { isExpanded = true }) {
            Icon(
                imageVector = Icons.Rounded.MoreVert,
                contentDescription = stringResource(R.string.online_more),
            )
        }
        DropdownMenu(
            expanded = isExpanded,
            onDismissRequest = { isExpanded = false },
        ) {
            DropdownMenuItem(
                text = { Text(text = stringResource(R.string.online_play_audio)) },
                onClick = {
                    isExpanded = false
                    onPlayAudio()
                },
            )
            if (hasVideo) {
                DropdownMenuItem(
                    text = { Text(text = stringResource(R.string.online_play_video)) },
                    onClick = {
                        isExpanded = false
                        onPlayVideo()
                    },
                )
            }
        }
    }
}

private const val MILLIS_PER_SECOND = 1000L
