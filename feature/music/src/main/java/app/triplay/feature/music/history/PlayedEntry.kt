package app.triplay.feature.music.history

import kotlinx.serialization.Serializable

/** One song or online item in the watch history. [key] is the song's address or the page address. */
@Serializable
data class PlayedEntry(
    val key: String,
    val title: String,
    val subtitle: String,
    val artworkUrl: String?,
    val playedAt: Long,
)

private const val HISTORY_LIMIT = 100

/** The list with [entry] moved to the front, without older copies of it. */
internal fun List<PlayedEntry>.withPlayed(entry: PlayedEntry): List<PlayedEntry> =
    (listOf(entry) + filterNot { it.key == entry.key }).take(HISTORY_LIMIT)
