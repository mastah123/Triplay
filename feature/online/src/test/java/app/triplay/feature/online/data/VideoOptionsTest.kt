package app.triplay.feature.online.data

import org.junit.Assert.assertEquals
import org.junit.Test

class VideoOptionsTest {

    private fun option(height: Int, videoOnly: Boolean) = StreamOption(
        url = "$height-$videoOnly",
        isHls = false,
        bitrate = 0,
        height = height,
        extension = "mp4",
        videoOnly = videoOnly,
    )

    @Test
    fun keepsOnePerHeightAndPrefersStreamsWithSound() {
        val options = listOf(
            option(
                height = 360,
                videoOnly = true,
            ),
            option(
                height = 720,
                videoOnly = true,
            ),
            option(
                height = 360,
                videoOnly = false,
            ),
        )
        assertEquals(
            listOf(
                "720-true",
                "360-false",
            ),
            pickVideoOptions(options).map { it.url },
        )
    }
}
