package app.triplay.feature.online.data

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PlaylistLinkTest {

    @Test
    fun acceptsOnlyYouTubePlaylistLinks() {
        assertTrue(isYouTubePlaylistLink("https://music.youtube.com/playlist?list=abc"))
        assertFalse(isYouTubePlaylistLink("https://youtube.com/watch?v=abc"))
        assertFalse(isYouTubePlaylistLink("https://example.com/playlist?list=abc"))
    }
}
