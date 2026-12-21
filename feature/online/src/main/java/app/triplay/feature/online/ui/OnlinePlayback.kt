package app.triplay.feature.online.ui

import android.app.DownloadManager
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.util.Log
import app.triplay.feature.music.lastplayed.LastPlayed
import app.triplay.feature.music.playback.MusicController
import app.triplay.feature.music.playback.StreamHttp
import app.triplay.feature.music.util.showMessage
import app.triplay.feature.online.R
import app.triplay.feature.online.data.OnlineDownloads
import app.triplay.feature.online.data.OnlineHistory
import app.triplay.feature.online.data.StreamOption
import app.triplay.feature.online.data.StreamResolver
import app.triplay.feature.online.model.DownloadRecord
import app.triplay.feature.online.model.OnlineItem
import app.triplay.feature.online.model.OnlineService
import kotlinx.coroutines.CancellationException

private const val TAG = "OnlinePlayback"
private const val PLAYER_ACTIVITY = "dev.anilbeesetti.nextplayer.feature.player.PlayerActivity"
private const val HLS_MIME_TYPE = "application/x-mpegURL"
private const val VIDEO_MIME_TYPE = "video/*"

/** Plays the item's sound in the background music player. */
internal suspend fun playOnlineAudio(
    context: Context,
    service: OnlineService,
    item: OnlineItem,
    startPositionMs: Long = 0L,
    siblings: List<OnlineItem> = emptyList(),
) {
    val stream = resolveStream(context) {
        StreamResolver.resolveAudio(
            service,
            item.url,
        )
    }
        ?: return
    startAudioStream(
        item = item,
        service = service,
        stream = stream,
        startPositionMs = startPositionMs,
    )
    OnlineAutoNext.remember(
        context = context,
        service = service,
        siblings = siblings,
        item = item,
    )
}

/** Hands a resolved audio stream to the music player and notes it in the history. */
internal fun startAudioStream(
    item: OnlineItem,
    service: OnlineService,
    stream: StreamOption,
    startPositionMs: Long,
) {
    MusicController.playRemote(
        url = stream.url,
        isHls = stream.isHls,
        title = item.title,
        artist = item.uploader,
        artworkUrl = item.thumbnailUrl,
        pageUrl = item.url,
        serviceName = service.name,
        startPositionMs = startPositionMs,
    )
    OnlineHistory.record(
        item,
        service,
    )
}

/** Opens the item in the video player. */
internal suspend fun playOnlineVideo(context: Context, service: OnlineService, item: OnlineItem) {
    val stream = resolveStream(
        context = context,
        missingMessage = R.string.online_no_video,
    ) {
        StreamResolver.resolveVideo(
            service,
            item.url,
        )
    } ?: return

    val started = openVideoPlayer(
        context = context,
        uri = Uri.parse(stream.url),
        mimeType = if (stream.isHls) HLS_MIME_TYPE else VIDEO_MIME_TYPE,
        title = item.title,
        sendHeaders = true,
    )
    if (started) {
        OnlineHistory.record(
            item,
            service,
        )
        LastPlayed.recordVideo(
            context = context,
            uri = null,
            title = item.title,
            subtitle = item.uploader,
            artworkUrl = item.thumbnailUrl,
            onlineUrl = item.url,
            onlineService = service.name,
        )
    }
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
            sendHeaders = false,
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

private fun openVideoPlayer(
    context: Context,
    uri: Uri,
    mimeType: String,
    title: String,
    sendHeaders: Boolean,
): Boolean {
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
        if (sendHeaders) {
            putExtra(
                "headers",
                arrayOf(
                    "User-Agent",
                    StreamHttp.USER_AGENT,
                ),
            )
        }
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

private suspend fun resolveStream(
    context: Context,
    missingMessage: Int = R.string.online_stream_failed,
    resolve: suspend () -> StreamOption?,
): StreamOption? {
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
