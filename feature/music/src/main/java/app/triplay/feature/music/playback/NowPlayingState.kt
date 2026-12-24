package app.triplay.feature.music.playback

import androidx.media3.common.Player

data class NowPlayingState(
    val mediaId: String? = null,
    val title: String = "",
    val artist: String = "",
    val artworkUri: String? = null,
    val isPlaying: Boolean = false,
    val durationMs: Long = 0L,
    val currentIndex: Int = 0,
    val shuffleEnabled: Boolean = false,
    val repeatMode: Int = Player.REPEAT_MODE_OFF,
    val videoHeight: Int? = null,
    val videoHeights: List<Int> = emptyList(),
    val isOnline: Boolean = false,
    val pageUrl: String? = null,
    val serviceName: String? = null,
) {
    val hasMedia: Boolean
        get() = mediaId != null

    val isVideo: Boolean
        get() = videoHeight != null
}
