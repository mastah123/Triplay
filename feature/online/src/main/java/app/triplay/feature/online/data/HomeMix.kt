package app.triplay.feature.online.data

import app.triplay.feature.online.model.OnlineItem

private const val FEED_LIMIT = 30
private val SONG_SECONDS = 60L..600L

/**
 * Takes one item from each of [sources] in turn, keeping single songs that were not played
 * recently. Long mixes are only shown when nothing else is left.
 */
internal fun mixFeed(sources: List<List<OnlineItem>>, recentUrls: Set<String>): List<OnlineItem> {
    val longest = sources.maxOfOrNull { it.size } ?: 0
    val playable = (0 until longest)
        .flatMap { index -> sources.mapNotNull { it.getOrNull(index) } }
        .filter { !it.isLive && it.url !in recentUrls }
        .distinctBy { it.url }
    val songs = playable.filter { it.durationSeconds <= 0 || it.durationSeconds in SONG_SECONDS }
    return songs.ifEmpty { playable }.take(FEED_LIMIT)
}
