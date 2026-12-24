package app.triplay.feature.music.data

import app.triplay.feature.music.model.Song
import org.junit.Assert.assertEquals
import org.junit.Test

class SongSortTest {

    private fun song(title: String, added: Long) = Song(
        id = added,
        title = title,
        artist = "",
        album = "",
        albumId = 0L,
        durationMs = 0L,
        trackNumber = 0,
        dateAddedSeconds = added,
    )

    private val songs = listOf(
        song(
            title = "b",
            added = 2L,
        ),
        song(
            title = "A",
            added = 1L,
        ),
    )

    @Test
    fun sortsByTitleIgnoringCase() {
        val sorted = sortSongs(
            songs,
            SongSort.TITLE,
        )
        assertEquals(
            listOf(
                "A",
                "b",
            ),
            sorted.map { it.title },
        )
    }

    @Test
    fun sortsNewestFirst() {
        val sorted = sortSongs(
            songs,
            SongSort.NEWEST,
        )
        assertEquals(
            listOf(
                "b",
                "A",
            ),
            sorted.map { it.title },
        )
    }
}
