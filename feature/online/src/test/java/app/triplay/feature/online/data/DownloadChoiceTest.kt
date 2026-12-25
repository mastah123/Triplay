package app.triplay.feature.online.data

import org.junit.Assert.assertEquals
import org.junit.Test

class DownloadChoiceTest {

    private fun video(height: Int, videoOnly: Boolean) = StreamOption(
        url = "$height",
        isHls = false,
        bitrate = 0,
        height = height,
        extension = "mp4",
        videoOnly = videoOnly,
        codec = "avc1",
    )

    private val sound = StreamOption(
        url = "sound",
        isHls = false,
        bitrate = 128,
        height = 0,
        extension = "m4a",
    )

    @Test
    fun offersJoinedQualitiesOnlyWhenTheyCanBeJoined() {
        val videos = listOf(
            video(
                height = 360,
                videoOnly = false,
            ),
            video(
                height = 1080,
                videoOnly = true,
            ),
        )
        val joined = downloadChoices(
            videos = videos,
            audios = listOf(sound),
            canJoin = true,
        )
        val plain = downloadChoices(
            videos = videos,
            audios = listOf(sound),
            canJoin = false,
        )
        assertEquals(
            listOf(
                1080,
                360,
                0,
            ),
            joined.map { it.stream.height },
        )
        assertEquals(
            listOf(
                360,
                0,
            ),
            plain.map { it.stream.height },
        )
    }
}
