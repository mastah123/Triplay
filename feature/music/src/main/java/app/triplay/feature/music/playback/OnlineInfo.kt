package app.triplay.feature.music.playback

data class ItemDetails(
    val uploaded: String,
    val views: Long,
    val likes: Long,
    val description: String,
)

data class ItemComment(val author: String, val text: String, val likes: Int, val date: String)

/** Loads what the player shows about an online item. The Online module provides it. */
interface OnlineInfoSource {
    suspend fun details(pageUrl: String, serviceName: String): ItemDetails

    suspend fun comments(pageUrl: String, serviceName: String): List<ItemComment>
}

object OnlineInfo {
    var source: OnlineInfoSource? = null
}
