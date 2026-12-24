package app.triplay.feature.online.ui

import android.content.Context
import android.util.Log
import app.triplay.feature.music.playback.MusicController
import app.triplay.feature.music.playback.PlaybackEnded
import app.triplay.feature.music.playback.UpNext
import app.triplay.feature.music.playback.UpNextEntry
import app.triplay.feature.music.settings.MusicSettings
import app.triplay.feature.online.data.OnlineHistory
import app.triplay.feature.online.data.StreamResolver
import app.triplay.feature.online.data.searchOtherServices
import app.triplay.feature.online.model.OnlineItem
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlin.coroutines.cancellation.CancellationException

/**
 * Fills Up Next with recommendations for the playing item and plays from it, when an item ends
 * or when the user picks one.
 */
internal object OnlineAutoNext {

    private const val TAG = "OnlineAutoNext"
    private const val RECENT_LIMIT = 30

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var isListening = false
    private var advancing: Job? = null
    private var mixing: Job? = null
    private var wantsVideo = false
    private var currentUrl: String? = null
    private val items = mutableMapOf<String, OnlineItem>()
    private val played = mutableSetOf<String>()

    /** Starts a fresh list for an item the user chose outside Up Next. */
    suspend fun remember(
        context: Context,
        siblings: List<OnlineItem>,
        item: OnlineItem,
        related: List<OnlineItem>,
        asVideo: Boolean,
    ) {
        advancing?.cancel()
        listen(context.applicationContext)
        OnlineHistory.load(context)
        wantsVideo = asVideo
        show(
            item = item,
            queued = emptyList(),
            related = related,
            siblings = siblings,
        )
        mixInOtherServices(item)
    }

    private fun mixInOtherServices(item: OnlineItem) {
        mixing?.cancel()
        mixing = scope.launch {
            val others = searchOtherServices(item)
            if (currentUrl != item.url) return@launch
            publish(
                blendUpNext(
                    queue = UpNext.entries.value.mapNotNull { items[it.id] },
                    others = others,
                    playedUrls = played,
                ),
            )
        }
    }

    private fun listen(context: Context) {
        if (isListening) return
        isListening = true
        MusicSettings.initialize(context)
        scope.launch {
            MusicController.ended.collect { ended -> onEnded(ended) }
        }
        scope.launch {
            UpNext.picks.collect { url -> advance(url) }
        }
    }

    private fun onEnded(ended: PlaybackEnded) {
        if (ended.onlineUrl == null || ended.onlineUrl != currentUrl) return
        if (!MusicSettings.state.value.autoNextOnline) return
        UpNext.entries.value.firstOrNull()?.let { advance(it.id) }
    }

    /** Plays [url] from the list, moving on to the following entry if it cannot be played. */
    private fun advance(url: String) {
        advancing?.cancel()
        advancing = scope.launch {
            var next: String? = url
            while (next != null) {
                val candidate = items[next]
                UpNext.remove(next)
                if (candidate != null && start(candidate)) return@launch
                next = UpNext.entries.value.firstOrNull()?.id
            }
        }
    }

    private suspend fun start(item: OnlineItem): Boolean {
        val streams = try {
            StreamResolver.resolvePlayback(
                item.service,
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
        val playing = MusicController.state.value
        if (playing.videoHeights.isNotEmpty()) wantsVideo = playing.isVideo
        startOnlineStream(
            item = item,
            service = item.service,
            streams = streams,
            asVideo = wantsVideo,
            startPositionMs = 0L,
        )
        show(
            item = item,
            queued = UpNext.entries.value.mapNotNull { items[it.id] },
            related = streams.related,
            siblings = emptyList(),
        )
        return true
    }

    private fun show(
        item: OnlineItem,
        queued: List<OnlineItem>,
        related: List<OnlineItem>,
        siblings: List<OnlineItem>,
    ) {
        currentUrl = item.url
        played += item.url
        val recent = OnlineHistory.state.value.take(RECENT_LIMIT).map { it.url }
        val planned = planUpNext(
            queued = queued,
            related = related,
            siblings = siblings,
            currentUrl = item.url,
            playedUrls = played + recent,
        )
        publish(planned)
    }

    private fun publish(planned: List<OnlineItem>) {
        planned.forEach { items[it.url] = it }
        UpNext.replace(
            planned.map {
                UpNextEntry(
                    id = it.url,
                    title = it.title,
                    artist = it.uploader,
                    artworkUrl = it.thumbnailUrl,
                )
            },
        )
    }
}
