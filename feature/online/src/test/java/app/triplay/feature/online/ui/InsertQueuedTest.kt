package app.triplay.feature.online.ui

import app.triplay.feature.online.model.OnlineItem
import org.junit.Assert.assertEquals
import org.junit.Test

class InsertQueuedTest {

    private fun item(url: String) = OnlineItem(
        url = url,
        title = url,
        uploader = "",
        thumbnailUrl = null,
        durationSeconds = 0L,
        isLive = false,
    )

    private val list = listOf(
        item("mine"),
        item("suggested"),
    )

    @Test
    fun queuesAfterTheUsersItemsOrFirst() {
        val queued = insertQueued(
            list = list,
            item = item("new"),
            userUrls = setOf(
                "mine",
                "new",
            ),
            isNext = false,
        )
        val next = insertQueued(
            list = list,
            item = item("new"),
            userUrls = emptySet(),
            isNext = true,
        )
        assertEquals(
            listOf(
                "mine",
                "new",
                "suggested",
            ),
            queued.map { it.url },
        )
        assertEquals(
            "new",
            next.first().url,
        )
    }
}
