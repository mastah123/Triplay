package app.triplay.feature.online.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class StreamOptionTest {

    private fun direct(url: String, bitrate: Int = 0, height: Int = 0) = StreamOption(
        url = url,
        isHls = false,
        bitrate = bitrate,
        height = height,
    )

    private fun hls(url: String) = StreamOption(
        url = url,
        isHls = true,
        bitrate = 999,
        height = 999,
    )

    @Test
    fun audioPrefersTheHighestBitrateDirectStream() {
        val best = pickBestAudio(
            listOf(
                direct(
                    url = "low",
                    bitrate = 64,
                ),
                hls(url = "hls"),
                direct(
                    url = "high",
                    bitrate = 160,
                ),
            ),
        )

        assertEquals(
            "high",
            best?.url,
        )
    }

    @Test
    fun audioFallsBackToHlsWhenThereIsNoDirectStream() {
        val best = pickBestAudio(listOf(hls(url = "hls")))

        assertEquals(
            "hls",
            best?.url,
        )
    }

    @Test
    fun videoPrefersTheTallestDirectStream() {
        val best = pickBestVideo(
            listOf(
                direct(
                    url = "360",
                    height = 360,
                ),
                direct(
                    url = "720",
                    height = 720,
                ),
                hls(url = "hls"),
            ),
        )

        assertEquals(
            "720",
            best?.url,
        )
    }

    @Test
    fun noOptionsMeansNoStream() {
        assertNull(pickBestAudio(emptyList()))
        assertNull(pickBestVideo(emptyList()))
    }
}
