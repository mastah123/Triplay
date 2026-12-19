package app.triplay.feature.music.util

import org.junit.Assert.assertEquals
import org.junit.Test

class TimeFormatTest {

    @Test
    fun formatsMinutesAndSeconds() {
        assertEquals(
            "1:05",
            formatDuration(65_000L),
        )
    }

    @Test
    fun formatsZeroAndNegativeAsZero() {
        assertEquals(
            "0:00",
            formatDuration(0L),
        )
        assertEquals(
            "0:00",
            formatDuration(-5_000L),
        )
    }

    @Test
    fun keepsCountingMinutesPastAnHour() {
        assertEquals(
            "75:03",
            formatDuration(4_503_000L),
        )
    }
}
