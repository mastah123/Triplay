package app.triplay.feature.online.data

import app.triplay.feature.online.model.OnlineItem
import app.triplay.feature.online.model.OnlineService
import kotlin.math.abs
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.schabi.newpipe.extractor.Image
import org.schabi.newpipe.extractor.InfoItem
import org.schabi.newpipe.extractor.Page
import org.schabi.newpipe.extractor.search.SearchInfo
import org.schabi.newpipe.extractor.stream.StreamInfoItem
import org.schabi.newpipe.extractor.stream.StreamType

internal data class SearchPage(val items: List<OnlineItem>, val nextPage: Page?)

internal object OnlineSearch {

    private const val TARGET_THUMBNAIL_HEIGHT = 200

    suspend fun search(service: OnlineService, query: String): SearchPage =
        withContext(Dispatchers.IO) {
            OnlineEngine.ensureInitialized()
            val streamingService = service.streamingService
            val info = SearchInfo.getInfo(
                streamingService,
                streamingService.searchQHFactory.fromQuery(query),
            )
            SearchPage(
                items = info.relatedItems.toOnlineItems(),
                nextPage = info.nextPage.takeIf { info.hasNextPage() },
            )
        }

    suspend fun loadMore(service: OnlineService, query: String, page: Page): SearchPage =
        withContext(Dispatchers.IO) {
            OnlineEngine.ensureInitialized()
            val streamingService = service.streamingService
            val result = SearchInfo.getMoreItems(
                streamingService,
                streamingService.searchQHFactory.fromQuery(query),
                page,
            )
            SearchPage(
                items = result.items.toOnlineItems(),
                nextPage = result.nextPage.takeIf { result.hasNextPage() },
            )
        }

    private fun List<InfoItem>.toOnlineItems(): List<OnlineItem> =
        filterIsInstance<StreamInfoItem>().map { item ->
            OnlineItem(
                url = item.url,
                title = item.name,
                uploader = item.uploaderName.orEmpty(),
                thumbnailUrl = pickThumbnail(item.thumbnails),
                durationSeconds = item.duration,
                isLive = item.streamType == StreamType.LIVE_STREAM ||
                    item.streamType == StreamType.AUDIO_LIVE_STREAM,
            )
        }

    private fun pickThumbnail(images: List<Image>): String? {
        val sized = images.filter { it.height > 0 }
        val best = sized.minByOrNull { abs(it.height - TARGET_THUMBNAIL_HEIGHT) }
            ?: images.firstOrNull()
        return best?.url
    }
}
