package app.triplay.feature.online.data

import app.triplay.feature.online.model.OnlineItem

private const val FEED_LIMIT = 30
private val SONG_SECONDS = 60L..600L

/**
 * Alternates [fromHistory] with [trending], keeping single songs that were not played recently.
 * Long mixes are only shown when nothing else is left.
 */
internal fun mixFeed(
    fromHistory: List<OnlineItem>,
    trending: List<OnlineItem>,
    recentUrls: Set<String>,
): List<OnlineItem> {
    val longest = maxOf(
        fromHistory.size,
        trending.size,
    )
    val playable = (0 until longest)
        .flatMap {
            listOfNotNull(
                fromHistory.getOrNull(it),
                trending.getOrNull(it),
            )
        }
        .filter { !it.isLive && it.url !in recentUrls }
        .distinctBy { it.url }
    val songs = playable.filter { it.durationSeconds in SONG_SECONDS }
    return songs.ifEmpty { playable }.take(FEED_LIMIT)
}
