package app.triplay.feature.online.data

import android.text.Html
import app.triplay.feature.music.playback.ItemComment
import app.triplay.feature.music.playback.ItemDetails
import app.triplay.feature.music.playback.OnlineInfoSource
import app.triplay.feature.online.model.OnlineService
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.schabi.newpipe.extractor.StreamingService
import org.schabi.newpipe.extractor.comments.CommentsInfo
import org.schabi.newpipe.extractor.stream.Description
import org.schabi.newpipe.extractor.stream.StreamInfo

/** Reads the details and the first page of comments of an online item. */
internal object OnlineInfoLoader : OnlineInfoSource {

    /** A tag or an entity, which plain descriptions and comments do not have. */
    private val HTML_MARKUP = Regex("</?[a-zA-Z][^>]*>|&#?[a-zA-Z0-9]+;")

    override suspend fun details(pageUrl: String, serviceName: String): ItemDetails =
        withContext(Dispatchers.IO) {
            val info = StreamInfo.getInfo(
                streamingService(serviceName),
                pageUrl,
            )
            ItemDetails(
                uploaded = info.textualUploadDate.orEmpty(),
                views = info.viewCount,
                likes = info.likeCount,
                description = plainText(info.description),
            )
        }

    override suspend fun comments(pageUrl: String, serviceName: String): List<ItemComment> =
        withContext(Dispatchers.IO) {
            val info: CommentsInfo? = CommentsInfo.getInfo(
                streamingService(serviceName),
                pageUrl,
            )
            info?.relatedItems.orEmpty().map {
                ItemComment(
                    author = it.uploaderName.orEmpty(),
                    text = plainText(it.commentText),
                    likes = it.likeCount,
                    date = it.textualUploadDate.orEmpty(),
                )
            }
        }

    private fun streamingService(name: String): StreamingService {
        OnlineEngine.ensureInitialized()
        val service = OnlineService.entries.firstOrNull { it.name == name }
        return (service ?: OnlineService.YOUTUBE).streamingService
    }

    private fun plainText(description: Description?): String {
        val content = description?.content.orEmpty()
        if (!HTML_MARKUP.containsMatchIn(content)) return content
        return Html.fromHtml(
            content,
            Html.FROM_HTML_MODE_COMPACT,
        ).toString().trim()
    }
}
