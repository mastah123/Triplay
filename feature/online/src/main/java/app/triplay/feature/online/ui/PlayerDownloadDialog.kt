package app.triplay.feature.online.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.triplay.feature.music.playback.MusicController
import app.triplay.feature.online.data.OnlineDownloads
import app.triplay.feature.online.model.OnlineItem
import app.triplay.feature.online.model.OnlineService

/** The quality list for the item that is playing. */
@Composable
internal fun PlayerDownloadDialog(pageUrl: String, serviceName: String, onDismiss: () -> Unit) {
    val context = LocalContext.current
    val playing by MusicController.state.collectAsStateWithLifecycle()
    LaunchedEffect(key1 = Unit) { OnlineDownloads.load(context) }
    DownloadDialog(
        item = OnlineItem(
            url = pageUrl,
            title = playing.title,
            uploader = playing.artist,
            thumbnailUrl = playing.artworkUri,
            durationSeconds = 0L,
            isLive = false,
        ),
        service = OnlineService.entries.firstOrNull { it.name == serviceName }
            ?: OnlineService.YOUTUBE,
        startWithVideo = false,
        onDismiss = onDismiss,
    )
}
