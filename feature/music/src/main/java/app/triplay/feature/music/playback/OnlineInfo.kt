package app.triplay.feature.music.playback

data class ItemDetails(
    val uploaded: String,
    val views: Long,
    val likes: Long,
    val description: String,
)

data class ItemComment(
    val author: String,
    val text: String,
    val likes: Int,
    val date: String,
    val replyCount: Int = 0,
    val replies: CommentCursor? = null,
)

/** Where more comments can be loaded from. Only the provider knows what [page] is. */
data class CommentCursor(val page: Any)

data class CommentPage(val comments: List<ItemComment>, val next: CommentCursor?)

/** Loads what the player shows about an online item. The Online module provides it. */
interface OnlineInfoSource {
    suspend fun details(pageUrl: String, serviceName: String): ItemDetails

    /** The first comments, or the ones at [cursor]. */
    suspend fun comments(pageUrl: String, serviceName: String, cursor: CommentCursor?): CommentPage
}

object OnlineInfo {
    var source: OnlineInfoSource? = null
}
