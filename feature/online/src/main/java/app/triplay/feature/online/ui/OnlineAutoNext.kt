package app.triplay.feature.online.ui

import android.content.Context
import android.util.Log
import app.triplay.feature.music.playback.MusicController
import app.triplay.feature.music.playback.PlaybackEnded
import app.triplay.feature.music.settings.MusicSettings
import app.triplay.feature.online.data.StreamResolver
import app.triplay.feature.online.model.OnlineItem
import app.triplay.feature.online.model.OnlineService
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

/** Index of the item after [currentUrl] in [urls], or null if it is missing or last. */
internal fun nextIndexAfter(urls: List<String>, currentUrl: String): Int? {
    val index = urls.indexOf(currentUrl)
    if (index < 0) return null
    return (index + 1).takeIf { it < urls.size }
}

/**
 * Plays the next item of the list an online song was started from when that song ends.
 * Items that cannot be played are skipped; it stops at the end of the list.
 */
internal object OnlineAutoNext {

    private const val TAG = "OnlineAutoNext"

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var collector: Job? = null
    private var service = OnlineService.YOUTUBE
    private var queue: List<OnlineItem> = emptyList()
    private var currentUrl: String? = null

    fun remember(
        context: Context,
        service: OnlineService,
        siblings: List<OnlineItem>,
        item: OnlineItem,
    ) {
        this.service = service
        queue = siblings
        currentUrl = item.url
        if (collector != null) return
        val appContext = context.applicationContext
        MusicSettings.initialize(appContext)
        collector = scope.launch {
            MusicController.ended.collect { ended -> onEnded(ended) }
        }
    }

    private suspend fun onEnded(ended: PlaybackEnded) {
        val url = ended.onlineUrl ?: return
        if (url != currentUrl) return
        if (!MusicSettings.state.value.autoNextOnline) return
        val urls = queue.map { it.url }
        var next = nextIndexAfter(
            urls,
            url,
        )
        while (next != null) {
            val candidate = queue[next]
            if (!candidate.isLive && start(candidate)) {
                currentUrl = candidate.url
                return
            }
            next = nextIndexAfter(
                urls,
                candidate.url,
            )
        }
    }

    private suspend fun start(item: OnlineItem): Boolean {
        val streams = try {
            StreamResolver.resolvePlayback(
                service,
                item.url,
            )
        } catch (exception: CancellationException) {
            throw exception
        } catch (exception: Exception) {
            Log.e(
                TAG,
                "Skipping an item that could not be played",
                exception,
            )
            null
        } ?: return false
        startOnlineStream(
            item = item,
            service = service,
            streams = streams,
            asVideo = MusicController.state.value.isVideo,
            startPositionMs = 0L,
        )
        return true
    }
}
