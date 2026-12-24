package app.triplay.feature.online.data

import app.triplay.feature.online.model.OnlineItem
import org.junit.Assert.assertEquals
import org.junit.Test

class HomeMixTest {

    private fun item(url: String, durationSeconds: Long = 200L) = OnlineItem(
        url = url,
        title = url,
        uploader = "",
        thumbnailUrl = null,
        durationSeconds = durationSeconds,
        isLive = false,
    )

    @Test
    fun alternatesSourcesAndDropsRecentAndLongItems() {
        val mix = mixFeed(
            sources = listOf(
                listOf(
                    item("a"),
                    item("played"),
                ),
                listOf(
                    item("b"),
                    item(
                        url = "long",
                        durationSeconds = 3600L,
                    ),
                    item("a"),
                ),
            ),
            recentUrls = setOf("played"),
        )
        assertEquals(
            listOf(
                "a",
                "b",
            ),
            mix.map { it.url },
        )
    }
}
