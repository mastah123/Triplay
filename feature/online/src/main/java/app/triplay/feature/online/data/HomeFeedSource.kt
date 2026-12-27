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

/** Collects home feed items from every service. The personal mix is worked out on the device. */
internal object HomeFeedSource {

    private const val TAG = "HomeFeed"
    private const val TRENDING_KIOSK = "trending_music"
    private const val TRENDING_QUERY = "trending music"
    private const val NEW_MUSIC_QUERY = "new music"
    private const val SEED_COUNT = 3
    private const val RECENT_LIMIT = 30

    suspend fun load(chip: HomeChip): List<OnlineItem> = withContext(Dispatchers.IO) {
        OnlineEngine.ensureInitialized()
        val history = OnlineHistory.state.value
        val recentUrls = history.take(RECENT_LIMIT).map { it.url }.toSet()
        val query = chip.query
        val sources = if (query != null) {
            searchAll(
                services = OnlineService.entries,
                query = query,
            )
        } else {
            val seeds = history
                .take(RECENT_LIMIT)
                .shuffled()
                .take(SEED_COUNT)
                .map { it.toOnlineItem() }
            val others = searchAll(
                services = OnlineService.entries - OnlineService.YOUTUBE,
                query = NEW_MUSIC_QUERY,
            )
            val surprise = searchAll(
                services = listOf(OnlineService.YOUTUBE),
                query = HomeChip.entries.mapNotNull { it.query }.random(),
            )
            listOf(
                relatedTo(seeds),
                trending(),
            ) + surprise + others
        }
        val mix = mixFeed(
            sources = sources.map { it.shuffled() },
            recentUrls = recentUrls,
        ).shuffled()
        // A direct search reports the real problem, such as no connection, when nothing loaded.
        mix.ifEmpty {
            search(
                service = OnlineService.YOUTUBE,
                query = query ?: TRENDING_QUERY,
            )
        }
    }

    private suspend fun searchAll(
        services: List<OnlineService>,
        query: String,
    ): List<List<OnlineItem>> = coroutineScope {
        services.map { service ->
            async {
                attempt {
                    search(
                        service = service,
                        query = query,
                    )
                }
            }
        }.awaitAll()
    }

    private suspend fun search(service: OnlineService, query: String): List<OnlineItem> =
        OnlineSearch.search(
            service,
            query,
        ).items.map { it.copy(service = service) }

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
        return chart.ifEmpty {
            attempt {
                search(
                    service = OnlineService.YOUTUBE,
                    query = TRENDING_QUERY,
                )
            }
        }
    }

    private suspend fun relatedTo(seeds: List<OnlineItem>): List<OnlineItem> = coroutineScope {
        seeds.map { seed ->
            async {
                attempt {
                    val info = StreamInfo.getInfo(
                        seed.service.streamingService,
                        seed.url,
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
