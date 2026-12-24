package app.triplay.feature.online.data

import android.util.Log
import app.triplay.feature.online.model.OnlineItem
import app.triplay.feature.online.model.OnlineService
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withContext
import org.schabi.newpipe.extractor.InfoItem
import org.schabi.newpipe.extractor.stream.StreamInfo

/** Collects home feed items from YouTube. The personal mix is worked out on the device. */
internal object HomeFeedSource {

    private const val TAG = "HomeFeed"
    private const val TRENDING_KIOSK = "trending_music"
    private const val TRENDING_QUERY = "trending music"
    private const val SEED_COUNT = 3
    private const val RECENT_LIMIT = 30

    suspend fun load(chip: HomeChip): List<OnlineItem> = withContext(Dispatchers.IO) {
        OnlineEngine.ensureInitialized()
        val history = OnlineHistory.state.value
        val recentUrls = history.take(RECENT_LIMIT).map { it.url }.toSet()
        val query = chip.query
        if (query != null) {
            mixFeed(
                fromHistory = emptyList(),
                trending = search(query).shuffled(),
                recentUrls = recentUrls,
            )
        } else {
            val seeds = history
                .filter { it.serviceName == OnlineService.YOUTUBE.name }
                .take(RECENT_LIMIT)
                .shuffled()
                .take(SEED_COUNT)
                .map { it.url }
            mixFeed(
                fromHistory = relatedTo(seeds).shuffled(),
                trending = trending().shuffled(),
                recentUrls = recentUrls,
            )
        }
    }

    private suspend fun search(query: String): List<OnlineItem> = OnlineSearch.search(
        OnlineService.YOUTUBE,
        query,
    ).items

    /** The music chart, or a search when the service does not offer one. */
    private suspend fun trending(): List<OnlineItem> {
        val chart = attempt {
            val kiosks = OnlineService.YOUTUBE.streamingService.kioskList
            val extractor = kiosks.getExtractorById(
                TRENDING_KIOSK,
                null,
            )
            extractor.fetchPage()
            val found = extractor.initialPage.items.filterIsInstance<InfoItem>()
            with(OnlineSearch) { found.toOnlineItems() }
        }
        return chart.ifEmpty { search(TRENDING_QUERY) }
    }

    private suspend fun relatedTo(urls: List<String>): List<OnlineItem> = coroutineScope {
        urls.map { url ->
            async {
                attempt {
                    val info = StreamInfo.getInfo(
                        OnlineService.YOUTUBE.streamingService,
                        url,
                    )
                    with(OnlineSearch) { info.relatedItems.toOnlineItems() }
                }
            }
        }.awaitAll().flatten()
    }

    /** One optional part of the feed: a failure leaves it out instead of failing the whole feed. */
    private inline fun attempt(block: () -> List<OnlineItem>): List<OnlineItem> = try {
        block()
    } catch (exception: CancellationException) {
        throw exception
    } catch (exception: Exception) {
        Log.w(
            TAG,
            "Part of the home feed could not be loaded",
            exception,
        )
        emptyList()
    }
}
