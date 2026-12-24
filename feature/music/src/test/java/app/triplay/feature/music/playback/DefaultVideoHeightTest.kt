package app.triplay.feature.music.playback

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class DefaultVideoHeightTest {

    @Test
    fun picksTheTallestUpTo720() {
        val heights = listOf(
            1080,
            720,
            360,
        )
        assertEquals(
            720,
            defaultVideoHeight(heights),
        )
    }

    @Test
    fun picksTheSmallestWhenAllAreTaller() {
        val heights = listOf(
            2160,
            1080,
        )
        assertEquals(
            1080,
            defaultVideoHeight(heights),
        )
    }

    @Test
    fun hasNoDefaultWithoutVideo() {
        assertNull(defaultVideoHeight(emptyList()))
    }
}
