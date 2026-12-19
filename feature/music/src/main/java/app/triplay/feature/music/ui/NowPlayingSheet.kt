package app.triplay.feature.music.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import app.triplay.feature.music.playback.NowPlayingState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun NowPlayingSheet(state: NowPlayingState, onDismiss: () -> Unit) {
    ModalBottomSheet(onDismissRequest = onDismiss) {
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
            ArtworkImage(
                model = state.artworkUri,
                modifier = Modifier
                    .fillMaxWidth(fraction = 0.7f)
                    .aspectRatio(ratio = 1f),
            )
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
            PlaybackProgress(state = state)
            PlaybackControls(state = state)
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}
