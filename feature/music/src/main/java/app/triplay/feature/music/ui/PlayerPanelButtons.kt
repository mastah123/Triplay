package app.triplay.feature.music.ui

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Comment
import androidx.compose.material.icons.automirrored.rounded.QueueMusic
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import app.triplay.feature.music.R

/** The playlist, comments and details switches. The last two only apply to online items. */
@Composable
internal fun PlayerPanelButtons(
    selected: PlayerPanel,
    isOnline: Boolean,
    onSelect: (PlayerPanel) -> Unit,
    onDownload: () -> Unit,
) {
    Row(modifier = Modifier.fillMaxWidth()) {
        PanelButton(
            panel = PlayerPanel.QUEUE,
            icon = Icons.AutoMirrored.Rounded.QueueMusic,
            label = stringResource(R.string.music_queue),
            selected = selected,
            onSelect = onSelect,
        )
        if (isOnline) {
            PanelButton(
                panel = PlayerPanel.COMMENTS,
                icon = Icons.AutoMirrored.Rounded.Comment,
                label = stringResource(R.string.music_comments),
                selected = selected,
                onSelect = onSelect,
            )
            PanelButton(
                panel = PlayerPanel.DETAILS,
                icon = Icons.Rounded.Info,
                label = stringResource(R.string.music_details),
                selected = selected,
                onSelect = onSelect,
            )
            IconButton(onClick = onDownload) {
                Icon(
                    imageVector = Icons.Rounded.Download,
                    contentDescription = stringResource(R.string.music_download),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

/** Selecting the panel that is already open goes back to the artwork or video. */
@Composable
private fun PanelButton(
    panel: PlayerPanel,
    icon: ImageVector,
    label: String,
    selected: PlayerPanel,
    onSelect: (PlayerPanel) -> Unit,
) {
    val isSelected = panel == selected
    IconButton(onClick = { onSelect(if (isSelected) PlayerPanel.MEDIA else panel) }) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = if (isSelected) {
                MaterialTheme.colorScheme.primary
            } else {
                MaterialTheme.colorScheme.onSurfaceVariant
            },
        )
    }
}
