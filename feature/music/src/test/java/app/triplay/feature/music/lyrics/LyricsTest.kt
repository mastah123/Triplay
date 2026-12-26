package app.triplay.feature.music.lyrics

import org.junit.Assert.assertEquals
import org.junit.Test

class LyricsTest {

    @Test
    fun readsTimedLinesInOrder() {
        val lines = parseLyrics("[ar:Someone]\n[00:12.50]Second\n[00:01.00]First")
        assertEquals(
            listOf(
                "First",
                "Second",
            ),
            lines.map { it.text },
        )
        assertEquals(
            12_500L,
            lines[1].timeMs,
        )
    }

    @Test
    fun cleansVideoTitlesForSearching() {
        val terms = searchTerms(
            title = "Ace - Himala (Lyrics) [HD]",
            artist = "Some Channel",
        )
        assertEquals(
            "Ace Himala",
            terms,
        )
    }
}
