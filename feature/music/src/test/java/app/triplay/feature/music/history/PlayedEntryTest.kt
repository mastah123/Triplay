package app.triplay.feature.music.history

import org.junit.Assert.assertEquals
import org.junit.Test

class PlayedEntryTest {

    private fun entry(key: String) = PlayedEntry(
        key = key,
        title = key,
        subtitle = "",
        artworkUrl = null,
        playedAt = 0L,
    )

    @Test
    fun movesAReplayedEntryToTheFront() {
        val history = listOf(
            entry("a"),
            entry("b"),
        )
        assertEquals(
            listOf(
                "b",
                "a",
            ),
            history.withPlayed(entry("b")).map { it.key },
        )
    }
}
