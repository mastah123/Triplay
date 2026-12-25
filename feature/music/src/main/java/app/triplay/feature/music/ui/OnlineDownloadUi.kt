package app.triplay.feature.music.ui

import androidx.compose.runtime.Composable

/** The download dialog of the player. The Online module provides it. */
object OnlineDownloadUi {
    var picker: (@Composable (pageUrl: String, service: String, onDismiss: () -> Unit) -> Unit)? =
        null
}
