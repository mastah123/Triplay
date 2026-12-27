package app.triplay.feature.music.playback

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RetryLimitTest {

    @Test
    fun allowsThreeRetriesForOneItem() {
        val limit = RetryLimit()
        repeat(3) {
            assertTrue(
                limit.allowRetry(
                    "a",
                    0L,
                ),
            )
        }
        assertFalse(
            limit.allowRetry(
                "a",
                0L,
            ),
        )
        assertTrue(
            limit.allowRetry(
                "b",
                0L,
            ),
        )
    }
}
