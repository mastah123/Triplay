package app.triplay.feature.music.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import app.triplay.feature.music.playback.CommentCursor
import app.triplay.feature.music.playback.CommentPage
import app.triplay.feature.music.playback.ItemComment
import kotlin.coroutines.cancellation.CancellationException

/** One growing list of comments or replies, loaded a page at a time. */
internal class CommentPager(
    start: CommentCursor?,
    private val load: suspend (CommentCursor?) -> CommentPage,
) {

    val comments = mutableStateListOf<ItemComment>()
    var isLoading by mutableStateOf(value = false)
        private set
    var hasFailed by mutableStateOf(value = false)
        private set
    var next by mutableStateOf(value = start)
        private set
    private var hasLoaded = false

    val canLoadMore: Boolean
        get() = !hasLoaded || next != null

    suspend fun loadNext() {
        if (isLoading || !canLoadMore) return
        isLoading = true
        hasFailed = false
        try {
            val page = load(next)
            comments.addAll(page.comments)
            next = page.next
            hasLoaded = true
        } catch (exception: CancellationException) {
            throw exception
        } catch (exception: Exception) {
            hasFailed = true
        } finally {
            isLoading = false
        }
    }
}
