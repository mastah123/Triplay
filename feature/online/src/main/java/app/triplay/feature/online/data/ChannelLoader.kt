package app.triplay.feature.online.data

import app.triplay.feature.online.model.OnlineItem
import app.triplay.feature.online.model.OnlineService
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.schabi.newpipe.extractor.channel.ChannelInfo
import org.schabi.newpipe.extractor.channel.tabs.ChannelTabInfo
import org.schabi.newpipe.extractor.stream.StreamInfo

internal data class Channel(val name: String, val uploads: List<OnlineItem>)

/** The channel that uploaded an item, with the first page of its uploads. */
internal object ChannelLoader {

    suspend fun load(service: OnlineService, url: String): Channel = withContext(Dispatchers.IO) {
        OnlineEngine.ensureInitialized()
        val source = service.streamingService
        val stream = StreamInfo.getInfo(
            source,
            url,
        )
        val channel = ChannelInfo.getInfo(
            source,
            stream.uploaderUrl,
        )
        val uploads = channel.tabs.firstOrNull()?.let { tab ->
            val items = ChannelTabInfo.getInfo(
                source,
                tab,
            ).relatedItems
            with(OnlineSearch) { items.toOnlineItems() }
        }.orEmpty()
        Channel(
            name = channel.name,
            uploads = uploads.map { it.copy(service = service) },
        )
    }
}
