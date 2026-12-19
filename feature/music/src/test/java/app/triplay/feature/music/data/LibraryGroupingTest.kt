package app.triplay.feature.music.data

import app.triplay.feature.music.model.Song
import org.junit.Assert.assertEquals
import org.junit.Test

class LibraryGroupingTest {

    @Test
    fun albumsAreGroupedByAlbumIdAndOrderedByTrack() {
        val songs = listOf(
            song(
                id = 1,
                albumId = 10,
                track = 2,
            ),
            song(
                id = 2,
                albumId = 10,
                track = 1,
            ),
            song(
                id = 3,
                albumId = 20,
                track = 1,
            ),
        )

        val albums = groupAlbums(songs)

        assertEquals(
            2,
            albums.size,
        )
        assertEquals(
            listOf(
                2L,
                1L,
            ),
            albums.first { it.id == 10L }.songs.map { it.id },
        )
    }

    @Test
    fun artistsAreGroupedByNameAndSortedIgnoringCase() {
        val songs = listOf(
            song(
                id = 1,
                artist = "bravo",
            ),
            song(
                id = 2,
                artist = "Alpha",
            ),
            song(
                id = 3,
                artist = "bravo",
            ),
        )

        val artists = groupArtists(songs)

        assertEquals(
            listOf(
                "Alpha",
                "bravo",
            ),
            artists.map { it.name },
        )
        assertEquals(
            2,
            artists.last().songs.size,
        )
    }

    @Test
    fun artistAlbumCountIgnoresDuplicateAlbums() {
        val songs = listOf(
            song(
                id = 1,
                albumId = 10,
            ),
            song(
                id = 2,
                albumId = 10,
            ),
            song(
                id = 3,
                albumId = 11,
            ),
        )

        val artist = groupArtists(songs).single()

        assertEquals(
            2,
            artist.albumCount,
        )
    }

    private fun song(
        id: Long,
        albumId: Long = 1L,
        track: Int = 1,
        artist: String = "Artist",
    ): Song {
        return Song(
            id = id,
            title = "Song $id",
            artist = artist,
            album = "Album $albumId",
            albumId = albumId,
            durationMs = 1000L,
            trackNumber = track,
        )
    }
}
