package app.triplay.feature.music.model

import kotlinx.serialization.Serializable

/** The playlist behind the heart button. It exists once something is added to it. */
const val FAVORITES_ID = -1L

/** An online item kept in a playlist, with what is needed to show and play it. */
@Serializable
data class SavedTrack(
    val url: String,
    val title: String,
    val artist: String,
    val artworkUrl: String?,
    val service: String,
)

@Serializable
data class Playlist(
    val id: Long,
    val name: String,
    val songIds: List<Long> = emptyList(),
    val tracks: List<SavedTrack> = emptyList(),
) {
    val size: Int
        get() = songIds.size + tracks.size
}
