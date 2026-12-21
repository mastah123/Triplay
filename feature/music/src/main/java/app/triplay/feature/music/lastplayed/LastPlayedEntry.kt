package app.triplay.feature.music.lastplayed

import kotlinx.serialization.Serializable

/** The last thing the user played, with what is needed to start it again. */
@Serializable
data class LastPlayedEntry(
    val isVideo: Boolean,
    val mediaId: String,
    val uri: String?,
    val title: String,
    val subtitle: String,
    val artworkUrl: String?,
    val positionMs: Long,
    val onlineUrl: String?,
    val onlineService: String?,
    val playedAt: Long,
)
