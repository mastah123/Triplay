package app.triplay.feature.online.ui

import app.triplay.feature.online.model.OnlineItem
import org.junit.Assert.assertEquals
import org.junit.Test

class UpNextPlanTest {

    private fun item(url: String, isLive: Boolean = false) = OnlineItem(
        url = url,
        title = url,
        uploader = "",
        thumbnailUrl = null,
        durationSeconds = 60L,
        isLive = isLive,
    )

    @Test
    fun keepsQueuedOrderAndSkipsRepeatsAndLiveStreams() {
        val planned = planUpNext(
            queued = listOf(item("b")),
            related = listOf(
                item("a"),
                item("b"),
                item("old"),
                item(
                    url = "live",
                    isLive = true,
                ),
                item("c"),
            ),
            siblings = emptyList(),
            currentUrl = "a",
            playedUrls = setOf("old"),
        )
        assertEquals(
            listOf(
                "b",
                "c",
            ),
            planned.map { it.url },
        )
    }

    @Test
    fun usesTheRestOfTheListWithoutRecommendations() {
        val planned = planUpNext(
            queued = emptyList(),
            related = emptyList(),
            siblings = listOf(
                item("a"),
                item("b"),
                item("c"),
            ),
            currentUrl = "b",
            playedUrls = emptySet(),
        )
        assertEquals(
            listOf("c"),
            planned.map { it.url },
        )
    }
}
