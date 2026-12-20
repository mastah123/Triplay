package app.triplay.feature.music.data

import app.triplay.feature.music.model.Playlist
import org.junit.Assert.assertEquals
import org.junit.Test

class PlaylistOperationsTest {

    @Test
    fun newPlaylistsGetIncreasingIdsAndTrimmedNames() {
        val playlists = emptyList<Playlist>()
            .withNewPlaylist("  Road trip ")
            .withNewPlaylist("Focus")

        assertEquals(
            listOf(
                1L,
                2L,
            ),
            playlists.map { it.id },
        )
        assertEquals(
            "Road trip",
            playlists.first().name,
        )
    }

    @Test
    fun songsAreAddedOnceAndRemoved() {
        val base = emptyList<Playlist>().withNewPlaylist("Mix")

        val added = base
            .withSong(
                1L,
                42L,
            )
            .withSong(
                1L,
                42L,
            )
        assertEquals(
            listOf(42L),
            added.single().songIds,
        )

        val removed = added.withoutSong(
            1L,
            42L,
        )
        assertEquals(
            emptyList<Long>(),
            removed.single().songIds,
        )
    }

    @Test
    fun deletingAPlaylistLeavesTheOthers() {
        val playlists = emptyList<Playlist>()
            .withNewPlaylist("A")
            .withNewPlaylist("B")
            .withoutPlaylist(1L)

        assertEquals(
            listOf("B"),
            playlists.map { it.name },
        )
    }
}
