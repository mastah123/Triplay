package app.triplay.feature.music.data

import app.triplay.feature.music.model.Playlist
import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Test

class PlaylistStoreTest {

    @Test
    fun playlistsSurviveASaveAndLoad() {
        val file = File.createTempFile(
            "playlists",
            ".json",
        )
        val playlists = listOf(
            Playlist(
                id = 1L,
                name = "Mix",
                songIds = listOf(
                    5L,
                    9L,
                ),
            ),
        )

        PlaylistStore.write(
            file,
            playlists,
        )

        assertEquals(
            playlists,
            PlaylistStore.read(file),
        )
        file.delete()
    }

    @Test
    fun missingFileReadsAsEmpty() {
        val file = File(
            System.getProperty("java.io.tmpdir"),
            "triplay-missing-playlists.json",
        )
        file.delete()

        assertEquals(
            emptyList<Playlist>(),
            PlaylistStore.read(file),
        )
    }
}
