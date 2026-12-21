package app.triplay.feature.online

import android.content.Context
import app.triplay.feature.online.model.OnlineItem
import app.triplay.feature.online.model.OnlineService
import app.triplay.feature.online.ui.playOnlineAudio
import app.triplay.feature.online.ui.playOnlineVideo

/** Starts an online item again from its page address, because stream links expire. */
object OnlineResume {

    suspend fun audio(
        context: Context,
        serviceName: String,
        pageUrl: String,
        title: String,
        uploader: String,
        thumbnailUrl: String?,
        positionMs: Long,
    ) {
        playOnlineAudio(
            context = context,
            service = serviceFor(serviceName),
            item = itemFor(
                pageUrl,
                title,
                uploader,
                thumbnailUrl,
            ),
            startPositionMs = positionMs,
        )
    }

    suspend fun video(
        context: Context,
        serviceName: String,
        pageUrl: String,
        title: String,
        uploader: String,
        thumbnailUrl: String?,
    ) {
        playOnlineVideo(
            context = context,
            service = serviceFor(serviceName),
            item = itemFor(
                pageUrl,
                title,
                uploader,
                thumbnailUrl,
            ),
        )
    }

    private fun serviceFor(name: String): OnlineService = OnlineService.entries.firstOrNull {
        it.name == name
    } ?: OnlineService.YOUTUBE

    private fun itemFor(pageUrl: String, title: String, uploader: String, thumbnailUrl: String?) =
        OnlineItem(
            url = pageUrl,
            title = title,
            uploader = uploader,
            thumbnailUrl = thumbnailUrl,
            durationSeconds = 0L,
            isLive = false,
        )
}
