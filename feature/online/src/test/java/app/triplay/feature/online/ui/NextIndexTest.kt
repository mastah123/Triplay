package app.triplay.feature.online.ui

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class NextIndexTest {

    private val urls = listOf(
        "a",
        "b",
        "c",
    )

    @Test
    fun theNextItemFollowsTheCurrentOne() {
        assertEquals(
            1,
            nextIndexAfter(
                urls,
                "a",
            ),
        )
        assertEquals(
            2,
            nextIndexAfter(
                urls,
                "b",
            ),
        )
    }

    @Test
    fun theLastItemHasNoNext() {
        assertNull(
            nextIndexAfter(
                urls,
                "c",
            ),
        )
    }

    @Test
    fun anUnknownItemHasNoNext() {
        assertNull(
            nextIndexAfter(
                urls,
                "x",
            ),
        )
        assertNull(
            nextIndexAfter(
                emptyList(),
                "a",
            ),
        )
    }
}
