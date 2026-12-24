package app.triplay.feature.online.model

import org.schabi.newpipe.extractor.ServiceList
import org.schabi.newpipe.extractor.StreamingService

internal enum class OnlineService(val label: String, val hasVideo: Boolean) {
    YOUTUBE(
        label = "YouTube",
        hasVideo = true,
    ),
    SOUNDCLOUD(
        label = "SoundCloud",
        hasVideo = false,
    ),
    BANDCAMP(
        label = "Bandcamp",
        hasVideo = false,
    ),
    ;

    val streamingService: StreamingService
        get() = when (this) {
            YOUTUBE -> ServiceList.YouTube
            SOUNDCLOUD -> ServiceList.SoundCloud
            BANDCAMP -> ServiceList.Bandcamp
        }
}

/** Which service a page address belongs to, YouTube when it is none of the others. */
internal fun serviceForUrl(url: String): OnlineService {
    val host = url.substringAfter("://").substringBefore('/')
    return when {
        host.endsWith("soundcloud.com") -> OnlineService.SOUNDCLOUD
        host.endsWith("bandcamp.com") -> OnlineService.BANDCAMP
        else -> OnlineService.YOUTUBE
    }
}
