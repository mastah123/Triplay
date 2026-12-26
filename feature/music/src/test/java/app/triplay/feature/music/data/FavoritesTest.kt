package app.triplay.feature.music.data

import app.triplay.feature.music.model.FAVORITES_ID
import app.triplay.feature.music.model.Playlist
import app.triplay.feature.music.model.SavedTrack
import org.junit.Assert.assertEquals
import org.junit.Test

class FavoritesTest {

    private val track = SavedTrack(
        url = "a",
        title = "A",
        artist = "",
        artworkUrl = null,
        service = "YOUTUBE",
    )

    @Test
    fun addsATrackToFavoritesOnce() {
        val lists = emptyList<Playlist>()
            .withFavorites()
            .withTrack(
                FAVORITES_ID,
                track,
            )
            .withTrack(
                FAVORITES_ID,
                track,
            )
        assertEquals(
            1,
            lists.single().size,
        )
    }

    @Test
    fun numbersNewPlaylistsFromOne() {
        val lists = emptyList<Playlist>().withFavorites().withNewPlaylist("Mine")
        assertEquals(
            1L,
            lists.last().id,
        )
    }
}
