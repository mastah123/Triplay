package app.triplay.feature.online.ui

import app.triplay.feature.online.model.OnlineItem

private const val UP_NEXT_LIMIT = 20

/**
 * [queued] followed by new recommendations from [related]. Live streams, repeats and anything
 * in [playedUrls] are left out. Services without recommendations use the rest of [siblings].
 */
internal fun planUpNext(
    queued: List<OnlineItem>,
    related: List<OnlineItem>,
    siblings: List<OnlineItem>,
    currentUrl: String,
    playedUrls: Set<String>,
): List<OnlineItem> {
    val fallback = siblings.dropWhile { it.url != currentUrl }.drop(1)
    val additions = related.ifEmpty { fallback }.filter { !it.isLive && it.url !in playedUrls }
    return (queued + additions)
        .filter { it.url != currentUrl }
        .distinctBy { it.url }
        .take(UP_NEXT_LIMIT)
}
