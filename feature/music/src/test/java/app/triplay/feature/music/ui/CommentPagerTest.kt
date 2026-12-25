package app.triplay.feature.music.ui

import app.triplay.feature.music.playback.CommentCursor
import app.triplay.feature.music.playback.CommentPage
import app.triplay.feature.music.playback.ItemComment
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test

class CommentPagerTest {

    private fun comment(text: String) = ItemComment(
        author = "",
        text = text,
        likes = 0,
        date = "",
    )

    @Test
    fun addsPagesUntilThereIsNoMore() = runBlocking {
        val pager = CommentPager(start = null) { cursor ->
            if (cursor == null) {
                CommentPage(
                    comments = listOf(comment("first")),
                    next = CommentCursor(page = 2),
                )
            } else {
                CommentPage(
                    comments = listOf(comment("second")),
                    next = null,
                )
            }
        }
        pager.loadNext()
        pager.loadNext()
        assertEquals(
            listOf(
                "first",
                "second",
            ),
            pager.comments.map { it.text },
        )
        assertFalse(pager.canLoadMore)
    }
}
