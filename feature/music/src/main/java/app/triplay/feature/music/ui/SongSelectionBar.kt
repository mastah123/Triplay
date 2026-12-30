package app.triplay.feature.music.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.DriveFileMove
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import app.triplay.feature.music.R

/** What can be done with the selected songs. */
internal enum class SongAction { PLAY, MOVE, COPY, DELETE, PLAYLIST, FAVORITE, QUEUE, SHARE }

private val moreActions = listOf(
    SongAction.PLAYLIST,
    SongAction.FAVORITE,
    SongAction.QUEUE,
    SongAction.SHARE,
)

@Composable
internal fun SongSelectionBar(onAction: (SongAction) -> Unit) {
    var showMore by remember { mutableStateOf(value = false) }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
    ) {
        BarButton(
            icon = Icons.Rounded.PlayArrow,
            labelRes = R.string.music_action_play,
            onClick = { onAction(SongAction.PLAY) },
        )
        BarButton(
            icon = Icons.AutoMirrored.Rounded.DriveFileMove,
            labelRes = R.string.music_action_move,
            onClick = { onAction(SongAction.MOVE) },
        )
        BarButton(
            icon = Icons.Rounded.ContentCopy,
            labelRes = R.string.music_action_copy,
            onClick = { onAction(SongAction.COPY) },
        )
        BarButton(
            icon = Icons.Rounded.Delete,
            labelRes = R.string.music_action_delete,
            onClick = { onAction(SongAction.DELETE) },
        )
        Box {
            BarButton(
                icon = Icons.Rounded.MoreVert,
                labelRes = R.string.music_action_more,
                onClick = { showMore = true },
            )
            DropdownMenu(
                expanded = showMore,
                onDismissRequest = { showMore = false },
            ) {
                moreActions.forEach { action ->
                    DropdownMenuItem(
                        text = { Text(text = stringResource(moreLabel(action))) },
                        onClick = {
                            showMore = false
                            onAction(action)
                        },
                    )
                }
            }
        }
    }
}

@Composable
private fun BarButton(icon: ImageVector, labelRes: Int, onClick: () -> Unit) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        IconButton(onClick = onClick) {
            Icon(
                imageVector = icon,
                contentDescription = stringResource(labelRes),
            )
        }
        Text(
            text = stringResource(labelRes),
            style = MaterialTheme.typography.labelSmall,
        )
    }
}

private fun moreLabel(action: SongAction): Int = when (action) {
    SongAction.FAVORITE -> R.string.music_favorite
    SongAction.QUEUE -> R.string.music_action_queue
    SongAction.SHARE -> R.string.music_action_share
    else -> R.string.music_add_to_playlist
}
