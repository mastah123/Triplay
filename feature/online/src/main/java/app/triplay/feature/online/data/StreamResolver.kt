package app.triplay.feature.online.data

import app.triplay.feature.online.model.OnlineService
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.schabi.newpipe.extractor.stream.DeliveryMethod
import org.schabi.newpipe.extractor.stream.Stream
import org.schabi.newpipe.extractor.stream.StreamInfo

/** Turns an item's page URL into a stream URL the players can open. */
internal object StreamResolver {

    suspend fun resolveAudio(service: OnlineService, url: String): StreamOption? =
        withContext(Dispatchers.IO) {
            val info = loadInfo(
                service,
                url,
            )
            val options = info.audioStreams.mapNotNull {
                it.toOption(
                    bitrate = it.averageBitrate,
                    height = 0,
                )
            } + listOfNotNull(hlsOption(info))
            pickBestAudio(options)
        }

    suspend fun resolveVideo(service: OnlineService, url: String): StreamOption? =
        withContext(Dispatchers.IO) {
            val info = loadInfo(
                service,
                url,
            )
            val options = info.videoStreams
                .filterNot { it.isVideoOnly }
                .mapNotNull {
                    it.toOption(
                        bitrate = 0,
                        height = it.height,
                    )
                } + listOfNotNull(hlsOption(info))
            pickBestVideo(options)
        }

    /** The audio stream and every video quality, from a single page load. */
    suspend fun resolvePlayback(service: OnlineService, url: String): PlaybackStreams? =
        withContext(Dispatchers.IO) {
            val info = loadInfo(
                service,
                url,
            )
            val hls = hlsOption(info)
            val audio = info.audioStreams.mapNotNull {
                it.toOption(
                    bitrate = it.averageBitrate,
                    height = 0,
                )
            }
            val videos = (info.videoStreams + info.videoOnlyStreams).mapNotNull {
                it.toOption(
                    bitrate = 0,
                    height = it.height,
                )?.copy(videoOnly = it.isVideoOnly)
            }
            val bestAudio = pickBestAudio(audio + listOfNotNull(hls))
                ?: videos.filterNot { it.videoOnly }.minByOrNull { it.height }
                ?: return@withContext null
            val playable = videos.filter { !it.videoOnly || audio.isNotEmpty() }
            PlaybackStreams(
                audio = bestAudio,
                videos = pickVideoOptions(playable + listOfNotNull(hls)),
                related = with(OnlineSearch) { info.relatedItems.toOnlineItems() },
            )
        }

    /** A direct (non-HLS) stream that can be saved to a file, or null if there is none. */
    suspend fun resolveDownload(
        service: OnlineService,
        url: String,
        isVideo: Boolean,
    ): StreamOption? {
        val option = if (isVideo) {
            resolveVideo(
                service,
                url,
            )
        } else {
            resolveAudio(
                service,
                url,
            )
        }
        return option?.takeUnless { it.isHls }
    }

    private fun loadInfo(service: OnlineService, url: String): StreamInfo {
        OnlineEngine.ensureInitialized()
        return StreamInfo.getInfo(
            service.streamingService,
            url,
        )
    }

    private fun hlsOption(info: StreamInfo): StreamOption? {
        val hlsUrl = info.hlsUrl.orEmpty()
        if (hlsUrl.isEmpty()) return null
        return StreamOption(
            url = hlsUrl,
            isHls = true,
            bitrate = 0,
            height = 0,
        )
    }

    private fun Stream.toOption(bitrate: Int, height: Int): StreamOption? {
        if (!isUrl) return null
        val isHls = when (deliveryMethod) {
            DeliveryMethod.PROGRESSIVE_HTTP -> false
            DeliveryMethod.HLS -> true
            else -> return null
        }
        return StreamOption(
            url = content,
            isHls = isHls,
            bitrate = bitrate,
            height = height,
            extension = format?.suffix.orEmpty(),
        )
    }
}
