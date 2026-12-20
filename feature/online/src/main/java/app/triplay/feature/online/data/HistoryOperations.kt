package app.triplay.feature.online.data

import app.triplay.feature.online.model.HistoryEntry

internal const val HISTORY_LIMIT = 200

/** Puts [entry] first, dropping any older entry for the same item and keeping [limit] entries. */
internal fun List<HistoryEntry>.withRecorded(
    entry: HistoryEntry,
    limit: Int = HISTORY_LIMIT,
): List<HistoryEntry> = (listOf(entry) + filterNot { it.url == entry.url }).take(limit)

internal fun List<HistoryEntry>.withoutUrl(url: String): List<HistoryEntry> = filterNot {
    it.url == url
}
