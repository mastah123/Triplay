package app.triplay.feature.music.playback

import org.junit.Assert.assertEquals
import org.junit.Test

class MovedTest {

    private val list = listOf(
        "a",
        "b",
        "c",
    )

    @Test
    fun movesAnElement() {
        val expected = listOf(
            "b",
            "a",
            "c",
        )
        val result = list.moved(
            from = 1,
            to = 0,
        )
        assertEquals(
            expected,
            result,
        )
    }

    @Test
    fun ignoresPositionsOutsideTheList() {
        val result = list.moved(
            from = 0,
            to = -1,
        )
        assertEquals(
            list,
            result,
        )
    }
}
