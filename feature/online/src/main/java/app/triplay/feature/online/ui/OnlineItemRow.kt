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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.triplay.feature.music.data.MusicPlaylists
import app.triplay.feature.music.model.FAVORITES_ID
import app.triplay.feature.music.model.SavedTrack
import app.triplay.feature.music.ui.AddTrackDialog
import app.triplay.feature.music.util.formatDuration
import app.triplay.feature.online.R
import app.triplay.feature.online.model.OnlineItem
import app.triplay.feature.online.model.OnlineService

@Composable
internal fun OnlineItemRow(
    item: OnlineItem,
    service: OnlineService,
    isResolving: Boolean,
    actions: ItemActions,
) {
    ListItem(
        modifier = Modifier.clickable(onClick = actions.onPlayAudio),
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
                    item = item,
                    service = service,
                    actions = actions,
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
private fun ItemMenu(item: OnlineItem, service: OnlineService, actions: ItemActions) {
    val hasVideo = service.hasVideo
    val track = SavedTrack(
        url = item.url,
        title = item.title,
        artist = item.uploader,
        artworkUrl = item.thumbnailUrl,
        service = service.name,
    )
    var isShowingChannel by remember { mutableStateOf(value = false) }
    if (isShowingChannel) {
        ChannelDialog(
            service = service,
            itemUrl = item.url,
            onDismiss = { isShowingChannel = false },
        )
    }
    var isExpanded by remember { mutableStateOf(value = false) }
    var isAdding by remember { mutableStateOf(value = false) }
    val context = LocalContext.current
    val playlists by MusicPlaylists.state.collectAsStateWithLifecycle()
    val isFavorite = playlists.any { list ->
        list.id == FAVORITES_ID && list.tracks.any { it.url == track.url }
    }
    LaunchedEffect(key1 = Unit) { MusicPlaylists.load(context) }
    if (isAdding) {
        AddTrackDialog(
            track = track,
            onDismiss = { isAdding = false },
        )
    }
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
            MenuEntry(
                labelRes = R.string.online_play_audio,
                onClick = {
                    isExpanded = false
                    actions.onPlayAudio()
                },
            )
            if (hasVideo) {
                MenuEntry(
                    labelRes = R.string.online_play_video,
                    onClick = {
                        isExpanded = false
                        actions.onPlayVideo()
                    },
                )
            }
            MenuEntry(
                labelRes = R.string.online_download_title,
                onClick = {
                    isExpanded = false
                    actions.onDownload()
                },
            )
            ItemExtraEntries(
                item = item,
                service = service,
                onClose = { isExpanded = false },
                onShowChannel = { isShowingChannel = true },
            )
            MenuEntry(
                labelRes = if (isFavorite) {
                    R.string.online_remove_favorite
                } else {
                    R.string.online_add_favorite
                },
                onClick = {
                    isExpanded = false
                    MusicPlaylists.toggleFavorite(track)
                },
            )
            MenuEntry(
                labelRes = R.string.online_add_playlist,
                onClick = {
                    isExpanded = false
                    isAdding = true
                },
            )
            actions.onRemove?.let { remove ->
                MenuEntry(
                    labelRes = R.string.online_remove_from_history,
                    onClick = {
                        isExpanded = false
                        remove()
                    },
                )
            }
        }
    }
}

@Composable
internal fun MenuEntry(labelRes: Int, onClick: () -> Unit) {
    DropdownMenuItem(
        text = { Text(text = stringResource(labelRes)) },
        onClick = onClick,
    )
}

private const val MILLIS_PER_SECOND = 1000L
