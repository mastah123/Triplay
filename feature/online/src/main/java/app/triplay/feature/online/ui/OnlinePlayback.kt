package app.triplay.feature.online.ui

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.util.Log
import app.triplay.feature.music.playback.MusicController
import app.triplay.feature.music.playback.StreamHttp
import app.triplay.feature.music.util.showMessage
import app.triplay.feature.online.R
import app.triplay.feature.online.data.StreamOption
import app.triplay.feature.online.data.StreamResolver
import app.triplay.feature.online.model.OnlineItem
import app.triplay.feature.online.model.OnlineService
import kotlinx.coroutines.CancellationException

private const val TAG = "OnlinePlayback"
private const val PLAYER_ACTIVITY = "dev.anilbeesetti.nextplayer.feature.player.PlayerActivity"
private const val HLS_MIME_TYPE = "application/x-mpegURL"
private const val VIDEO_MIME_TYPE = "video/*"

/** Plays the item's sound in the background music player. */
internal suspend fun playOnlineAudio(context: Context, service: OnlineService, item: OnlineItem) {
    val stream = resolveStream(context) {
        StreamResolver.resolveAudio(
            service,
            item.url,
        )
    }
        ?: return
    MusicController.playRemote(
        url = stream.url,
        isHls = stream.isHls,
        title = item.title,
        artist = item.uploader,
        artworkUrl = item.thumbnailUrl,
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

    val intent = Intent(Intent.ACTION_VIEW).apply {
        setClassName(
            context.packageName,
            PLAYER_ACTIVITY,
        )
        setDataAndType(
            Uri.parse(stream.url),
            if (stream.isHls) HLS_MIME_TYPE else VIDEO_MIME_TYPE,
        )
        putExtra(
            "title",
            item.title,
        )
        putExtra(
            "headers",
            arrayOf(
                "User-Agent",
                StreamHttp.USER_AGENT,
            ),
        )
    }
    try {
        context.startActivity(intent)
    } catch (exception: ActivityNotFoundException) {
        Log.e(
            TAG,
            "Video player not found",
            exception,
        )
        context.showMessage(R.string.online_player_missing)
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
