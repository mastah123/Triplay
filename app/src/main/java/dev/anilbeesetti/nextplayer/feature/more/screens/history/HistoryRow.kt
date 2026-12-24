package dev.anilbeesetti.nextplayer.feature.more.screens.history

import app.triplay.feature.music.history.PlayedEntry
import dev.anilbeesetti.nextplayer.core.model.Video

/** One line of the mixed watch history. */
internal sealed interface HistoryRow {
    val key: String
    val playedAt: Long

    data class LocalVideo(val video: Video) : HistoryRow {
        override val key = video.uriString
        override val playedAt = video.lastPlayedAt?.time ?: 0L
    }

    data class Song(val entry: PlayedEntry) : HistoryRow {
        override val key = "song:${entry.key}"
        override val playedAt = entry.playedAt
    }

    data class Online(val entry: PlayedEntry) : HistoryRow {
        override val key = "online:${entry.key}"
        override val playedAt = entry.playedAt
    }
}

/** Local videos, songs and online items together, newest first. */
internal fun mixHistory(
    videos: List<Video>,
    songs: List<PlayedEntry>,
    online: List<PlayedEntry>,
): List<HistoryRow> {
    val rows = videos.map { HistoryRow.LocalVideo(it) } +
        songs.map { HistoryRow.Song(it) } +
        online.map { HistoryRow.Online(it) }
    return rows.sortedByDescending { it.playedAt }
}
