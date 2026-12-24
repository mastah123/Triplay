package app.triplay.feature.music.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.QueueMusic
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun NowPlayingSheet(state: NowPlayingState, onDismiss: () -> Unit) {
    val queue by MusicController.queue.collectAsStateWithLifecycle()
    var showQueue by rememberSaveable { mutableStateOf(value = false) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(
                    horizontal = 24.dp,
                    vertical = 8.dp,
                ),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            if (showQueue && state.isOnline) {
                UpNextList()
            } else if (showQueue) {
                QueueList(
                    queue = queue,
                    currentIndex = state.currentIndex,
                )
            } else if (state.isVideo) {
                VideoSurface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(ratio = 16f / 9f),
                )
            } else {
                ArtworkImage(
                    model = state.artworkUri,
                    modifier = Modifier
                        .fillMaxWidth(fraction = 0.7f)
                        .aspectRatio(ratio = 1f),
                )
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
            Row(modifier = Modifier.fillMaxWidth()) {
                IconButton(onClick = { showQueue = !showQueue }) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.QueueMusic,
                        contentDescription = stringResource(R.string.music_queue),
                        tint = toggleColor(isActive = showQueue),
                    )
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}
