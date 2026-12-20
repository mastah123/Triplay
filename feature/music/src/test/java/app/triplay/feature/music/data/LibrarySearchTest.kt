package app.triplay.feature.music.data

import app.triplay.feature.music.model.Song
import org.junit.Assert.assertEquals
import org.junit.Test

class LibrarySearchTest {

    private val songs = listOf(
        song(
            id = 1,
            title = "Blue Monday",
            artist = "New Order",
        ),
        song(
            id = 2,
            title = "Hello",
            artist = "Adele",
        ),
        song(
            id = 3,
            title = "Someone Like You",
            artist = "Adele",
        ),
    )

    @Test
    fun blankQueryReturnsEverything() {
        assertEquals(
            songs,
            searchSongs(
                songs,
                "   ",
            ),
        )
    }

    @Test
    fun matchesTitleOrArtistIgnoringCase() {
        assertEquals(
            listOf(
                2L,
                3L,
            ),
            searchSongs(
                songs,
                "ADELE",
            ).map { it.id },
        )
        assertEquals(
            listOf(1L),
            searchSongs(
                songs,
                "monday",
            ).map { it.id },
        )
    }

    @Test
    fun returnsNothingWhenNoSongMatches() {
        assertEquals(
            emptyList<Song>(),
            searchSongs(
                songs,
                "zzz",
            ),
        )
    }

    private fun song(id: Long, title: String, artist: String): Song {
        return Song(
            id = id,
            title = title,
            artist = artist,
            album = "Album",
            albumId = 1L,
            durationMs = 1000L,
            trackNumber = 1,
        )
    }
}
