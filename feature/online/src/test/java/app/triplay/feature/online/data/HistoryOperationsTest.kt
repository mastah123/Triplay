package app.triplay.feature.online.data

import app.triplay.feature.online.model.HistoryEntry
import org.junit.Assert.assertEquals
import org.junit.Test

class HistoryOperationsTest {

    private fun entry(url: String, watchedAt: Long = 0L) = HistoryEntry(
        url = url,
        title = "Title $url",
        uploader = "Uploader",
        thumbnailUrl = null,
        durationSeconds = 60L,
        isLive = false,
        serviceName = "YOUTUBE",
        watchedAt = watchedAt,
    )

    @Test
    fun newestEntryComesFirst() {
        val history = emptyList<HistoryEntry>()
            .withRecorded(entry(url = "a"))
            .withRecorded(entry(url = "b"))

        assertEquals(
            listOf(
                "b",
                "a",
            ),
            history.map { it.url },
        )
    }

    @Test
    fun playingAnItemAgainMovesItToTheTopWithoutDuplicates() {
        val history = listOf(
            entry(url = "a"),
            entry(url = "b"),
        ).withRecorded(
            entry(
                url = "b",
                watchedAt = 5L,
            ),
        )

        assertEquals(
            listOf(
                "b",
                "a",
            ),
            history.map { it.url },
        )
        assertEquals(
            5L,
            history.first().watchedAt,
        )
    }

    @Test
    fun historyIsLimited() {
        val history = listOf(
            entry(url = "a"),
            entry(url = "b"),
        ).withRecorded(
            entry = entry(url = "c"),
            limit = 2,
        )

        assertEquals(
            listOf(
                "c",
                "a",
            ),
            history.map { it.url },
        )
    }

    @Test
    fun removingAnEntryLeavesTheOthers() {
        val history = listOf(
            entry(url = "a"),
            entry(url = "b"),
        ).withoutUrl("a")

        assertEquals(
            listOf("b"),
            history.map { it.url },
        )
    }
}
