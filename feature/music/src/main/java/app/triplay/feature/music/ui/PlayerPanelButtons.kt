package app.triplay.feature.music.ui

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Comment
import androidx.compose.material.icons.automirrored.rounded.QueueMusic
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Lyrics
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import app.triplay.feature.music.R

/** The player's bottom tabs. Comments and details only apply to online items. */
@Composable
internal fun PlayerPanelButtons(
    selected: PlayerPanel,
    isOnline: Boolean,
    onSelect: (PlayerPanel) -> Unit,
) {
    val panels = PlayerPanel.entries.filter {
        isOnline || (it != PlayerPanel.COMMENTS && it != PlayerPanel.DETAILS)
    }
    NavigationBar(
        containerColor = Color.Transparent,
        windowInsets = WindowInsets(0),
    ) {
        panels.forEach { panel ->
            val label = stringResource(panelLabel(panel))
            NavigationBarItem(
                selected = panel == selected,
                onClick = { onSelect(panel) },
                icon = {
                    Icon(
                        imageVector = panelIcon(panel),
                        contentDescription = null,
                    )
                },
                label = {
                    Text(
                        text = label,
                        maxLines = 1,
                    )
                },
            )
        }
    }
}

private fun panelLabel(panel: PlayerPanel): Int = when (panel) {
    PlayerPanel.MEDIA -> R.string.music_tab_player
    PlayerPanel.QUEUE -> R.string.music_tab_playlist
    PlayerPanel.LYRICS -> R.string.music_tab_lyrics
    PlayerPanel.COMMENTS -> R.string.music_comments
    PlayerPanel.DETAILS -> R.string.music_details
}

private fun panelIcon(panel: PlayerPanel): ImageVector = when (panel) {
    PlayerPanel.MEDIA -> Icons.Rounded.MusicNote
    PlayerPanel.QUEUE -> Icons.AutoMirrored.Rounded.QueueMusic
    PlayerPanel.LYRICS -> Icons.Rounded.Lyrics
    PlayerPanel.COMMENTS -> Icons.AutoMirrored.Rounded.Comment
    PlayerPanel.DETAILS -> Icons.Rounded.Info
}
