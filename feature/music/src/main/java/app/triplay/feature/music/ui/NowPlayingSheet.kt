package app.triplay.feature.music.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.triplay.feature.music.R
import app.triplay.feature.music.playback.MusicController
import app.triplay.feature.music.playback.NowPlayingState
import app.triplay.feature.music.playback.QueueItem

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun NowPlayingSheet(state: NowPlayingState, onDismiss: () -> Unit) {
    val queue by MusicController.queue.collectAsStateWithLifecycle()
    var isDownloading by rememberSaveable { mutableStateOf(value = false) }
    var panel by rememberSaveable { mutableStateOf(value = PlayerPanel.MEDIA) }
    val needsOnline = panel == PlayerPanel.COMMENTS || panel == PlayerPanel.DETAILS
    val shownPanel = if (needsOnline && !state.isOnline) PlayerPanel.MEDIA else panel

    val pageUrl = state.pageUrl
    if (isDownloading && pageUrl != null) {
        OnlineDownloadUi.picker?.invoke(
            pageUrl,
            state.serviceName.orEmpty(),
        ) { isDownloading = false }
    }
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding(),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(weight = 1f)
                    .padding(horizontal = 16.dp),
                contentAlignment = Alignment.Center,
            ) {
                if (shownPanel == PlayerPanel.MEDIA) {
                    PlayerContent(
                        state = state,
                        onDownload = { isDownloading = true },
                    )
                } else {
                    PanelContent(
                        panel = shownPanel,
                        state = state,
                        queue = queue,
                    )
                }
            }
            PlayerPanelButtons(
                selected = shownPanel,
                isOnline = state.isOnline,
                onSelect = { panel = it },
            )
        }
    }
}

/** The artwork or video with the title and playback controls. */
@Composable
private fun PlayerContent(state: NowPlayingState, onDownload: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(weight = 1f),
            contentAlignment = Alignment.Center,
        ) {
            if (state.isVideo) {
                VideoSurface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(ratio = 16f / 9f),
                )
            } else {
                ArtworkImage(
                    model = state.artworkUri,
                    modifier = Modifier
                        .fillMaxWidth(fraction = 0.8f)
                        .aspectRatio(ratio = 1f),
                )
            }
        }
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = state.title,
            style = MaterialTheme.typography.titleLarge,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Text(
            text = state.artist,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Spacer(modifier = Modifier.height(8.dp))
        if (state.videoHeights.isNotEmpty()) VideoModeControls(state = state)
        PlaybackProgress(state = state)
        PlaybackControls(state = state)
        if (state.isOnline) {
            TextButton(onClick = onDownload) {
                Text(text = stringResource(R.string.music_download))
            }
        }
    }
}

@Composable
private fun PanelContent(panel: PlayerPanel, state: NowPlayingState, queue: List<QueueItem>) {
    val pageUrl = state.pageUrl.orEmpty()
    val serviceName = state.serviceName.orEmpty()
    when (panel) {
        PlayerPanel.QUEUE -> if (state.isOnline) {
            UpNextList()
        } else {
            QueueList(
                queue = queue,
                currentIndex = state.currentIndex,
            )
        }

        PlayerPanel.COMMENTS -> CommentsPanel(
            pageUrl = pageUrl,
            serviceName = serviceName,
        )

        PlayerPanel.DETAILS -> DetailsPanel(
            pageUrl = pageUrl,
            serviceName = serviceName,
        )

        PlayerPanel.LYRICS -> LyricsPanel(state = state)

        PlayerPanel.MEDIA -> Unit
    }
}
