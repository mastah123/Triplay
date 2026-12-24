package app.triplay.feature.online.ui

import android.app.DownloadManager
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.util.Log
import app.triplay.feature.music.lastplayed.LastPlayed
import app.triplay.feature.music.playback.MusicController
import app.triplay.feature.music.playback.RemoteStream
import app.triplay.feature.music.playback.VideoVariant
import app.triplay.feature.music.playback.defaultVideoHeight
import app.triplay.feature.music.settings.MusicSettings
import app.triplay.feature.music.util.showMessage
import app.triplay.feature.online.R
import app.triplay.feature.online.data.OnlineDownloads
import app.triplay.feature.online.data.OnlineHistory
import app.triplay.feature.online.data.PlaybackStreams
import app.triplay.feature.online.data.StreamResolver
import app.triplay.feature.online.model.DownloadRecord
import app.triplay.feature.online.model.OnlineItem
import app.triplay.feature.online.model.OnlineService
import kotlinx.coroutines.CancellationException

private const val TAG = "OnlinePlayback"
private const val PLAYER_ACTIVITY = "dev.anilbeesetti.nextplayer.feature.player.PlayerActivity"
private const val VIDEO_MIME_TYPE = "video/*"

/** Plays the item's sound in the shared player. */
internal suspend fun playOnlineAudio(
    context: Context,
    service: OnlineService,
    item: OnlineItem,
    startPositionMs: Long = 0L,
    siblings: List<OnlineItem> = emptyList(),
) = playOnline(
    context = context,
    service = service,
    item = item,
    asVideo = false,
    startPositionMs = startPositionMs,
    siblings = siblings,
)

/** Plays the item's video in the shared player. */
internal suspend fun playOnlineVideo(
    context: Context,
    service: OnlineService,
    item: OnlineItem,
    siblings: List<OnlineItem> = emptyList(),
) = playOnline(
    context = context,
    service = service,
    item = item,
    asVideo = true,
    startPositionMs = 0L,
    siblings = siblings,
)

private suspend fun playOnline(
    context: Context,
    service: OnlineService,
    item: OnlineItem,
    asVideo: Boolean,
    startPositionMs: Long,
    siblings: List<OnlineItem>,
) {
    MusicSettings.initialize(context)
    val playable = item.copy(service = service)
    val streams = resolveStream(context) {
        StreamResolver.resolvePlayback(
            service,
            item.url,
        )
    } ?: return
    if (asVideo && streams.videos.isEmpty()) context.showMessage(R.string.online_no_video)
    startOnlineStream(
        item = playable,
        service = service,
        streams = streams,
        asVideo = asVideo,
        startPositionMs = startPositionMs,
    )
    OnlineAutoNext.remember(
        context = context,
        siblings = siblings,
        item = playable,
        related = streams.related,
        asVideo = asVideo,
    )
}

/** Hands resolved streams to the shared player and notes the item in the history. */
internal fun startOnlineStream(
    item: OnlineItem,
    service: OnlineService,
    streams: PlaybackStreams,
    asVideo: Boolean,
    startPositionMs: Long,
) {
    val stream = RemoteStream(
        audioUrl = streams.audio.url,
        audioIsHls = streams.audio.isHls,
        variants = streams.videos.map {
            VideoVariant(
                height = it.height,
                url = it.url,
                isHls = it.isHls,
                needsAudio = it.videoOnly,
            )
        },
        title = item.title,
        artist = item.uploader,
        artworkUrl = item.thumbnailUrl,
        pageUrl = item.url,
        serviceName = service.name,
    )
    MusicController.playRemote(
        stream = stream,
        videoHeight = if (asVideo) {
            defaultVideoHeight(
                heights = streams.videos.map { it.height },
                preferred = MusicSettings.state.value.preferredVideoHeight,
            )
        } else {
            null
        },
        startPositionMs = startPositionMs,
    )
    OnlineHistory.record(
        item,
        service,
    )
}

/** Saves the item's audio or video to the device through the system download manager. */
internal suspend fun downloadOnline(
    context: Context,
    service: OnlineService,
    item: OnlineItem,
    asVideo: Boolean,
) {
    val isTracked = OnlineDownloads.isTracked(
        item.url,
        asVideo,
    )
    if (isTracked) {
        context.showMessage(R.string.online_download_exists)
        return
    }
    val option = resolveStream(
        context = context,
        missingMessage = R.string.online_download_unavailable,
    ) {
        StreamResolver.resolveDownload(
            service,
            item.url,
            asVideo,
        )
    } ?: return

    val started = OnlineDownloads.enqueue(
        context,
        item,
        option,
        asVideo,
    )
    context.showMessage(
        if (started) R.string.online_download_started else R.string.online_download_unavailable,
    )
}

/** Plays a finished download in the matching player. */
internal fun playDownload(context: Context, record: DownloadRecord) {
    val manager = context.getSystemService(DownloadManager::class.java)
    val uri = manager.getUriForDownloadedFile(record.downloadId)
    if (uri == null) {
        context.showMessage(R.string.online_download_missing)
        return
    }
    if (record.isVideo) {
        val started = openVideoPlayer(
            context = context,
            uri = uri,
            mimeType = VIDEO_MIME_TYPE,
            title = record.title,
        )
        if (started) {
            LastPlayed.recordVideo(
                context = context,
                uri = uri.toString(),
                title = record.title,
                subtitle = record.uploader,
                artworkUrl = record.thumbnailUrl,
            )
        }
    } else {
        MusicController.playUri(
            uri = uri.toString(),
            mediaId = uri.toString(),
            title = record.title,
            artist = record.uploader,
            artworkUrl = record.thumbnailUrl,
            startPositionMs = 0L,
        )
    }
}

private fun openVideoPlayer(context: Context, uri: Uri, mimeType: String, title: String): Boolean {
    val intent = Intent(Intent.ACTION_VIEW).apply {
        setClassName(
            context.packageName,
            PLAYER_ACTIVITY,
        )
        setDataAndType(
            uri,
            mimeType,
        )
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        putExtra(
            "title",
            title,
        )
    }
    return try {
        context.startActivity(intent)
        true
    } catch (exception: ActivityNotFoundException) {
        Log.e(
            TAG,
            "Video player not found",
            exception,
        )
        context.showMessage(R.string.online_player_missing)
        false
    }
}

private suspend fun <T : Any> resolveStream(
    context: Context,
    missingMessage: Int = R.string.online_stream_failed,
    resolve: suspend () -> T?,
): T? {
    val stream = try {
        resolve()
    } catch (exception: CancellationException) {
        throw exception
    } catch (exception: Exception) {
        Log.e(
            TAG,
            "Could not resolve a stream",
            exception,
        )
        context.showMessage(R.string.online_stream_failed)
        return null
    }
    if (stream == null) context.showMessage(missingMessage)
    return stream
}
