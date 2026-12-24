package app.triplay.feature.music.ui

import androidx.annotation.OptIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.media3.common.util.UnstableApi
import androidx.media3.ui.PlayerView
import app.triplay.feature.music.playback.MusicController

/** The picture of the video playing in the shared player. */
@OptIn(UnstableApi::class)
@Composable
internal fun VideoSurface(modifier: Modifier = Modifier) {
    val player by MusicController.player.collectAsStateWithLifecycle()
    AndroidView(
        factory = { context ->
            PlayerView(context).apply {
                useController = false
                keepScreenOn = true
            }
        },
        modifier = modifier,
        update = { it.player = player },
        onRelease = { it.player = null },
    )
}
