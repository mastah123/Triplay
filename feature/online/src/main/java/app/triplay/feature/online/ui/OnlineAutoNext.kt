package app.triplay.feature.online.ui

import android.content.Context
import android.util.Log
import app.triplay.feature.music.playback.MusicController
import app.triplay.feature.music.playback.OnlineInfo
import app.triplay.feature.music.playback.PlaybackEnded
import app.triplay.feature.music.playback.PlaylistContinuation
import app.triplay.feature.music.playback.UpNext
import app.triplay.feature.music.playback.UpNextEntry
import app.triplay.feature.music.settings.MusicSettings
import app.triplay.feature.music.ui.OnlineDownloadUi
import app.triplay.feature.online.data.OnlineHistory
import app.triplay.feature.online.data.OnlineInfoLoader
import app.triplay.feature.online.data.StreamResolver
import app.triplay.feature.online.data.searchOtherServices
import app.triplay.feature.online.data.withRetries
import app.triplay.feature.online.model.OnlineItem
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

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
    private var current: OnlineItem? = null
    private val trail = ArrayDeque<OnlineItem>()
    private val items = mutableMapOf<String, OnlineItem>()
    private val played = mutableSetOf<String>()

    /** Items the user queued or that belong to the saved playlist being played. */
    private val queuedByUser = mutableSetOf<String>()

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
        val playlist = PlaylistContinuation.take(item.url).map {
            OnlineItem(
                url = it.url,
                title = it.title,
                uploader = it.artist,
                thumbnailUrl = it.artworkUrl,
                durationSeconds = 0L,
                isLive = false,
            )
        }
        val kept = playlist.ifEmpty {
            UpNext.entries.value.filter { it.id in queuedByUser }.mapNotNull { items[it.id] }
        }
        queuedByUser.clear()
        queuedByUser.addAll(kept.map { it.url })
        show(
            item = item,
            queued = kept,
            related = related,
            siblings = siblings,
        )
        mixInOtherServices(item)
    }

    /** Adds an item to Up Next. False when nothing online is playing to queue it behind. */
    fun enqueue(item: OnlineItem, isNext: Boolean): Boolean {
        if (current == null || !MusicController.state.value.isOnline) return false
        items[item.url] = item
        queuedByUser += item.url
        publish(
            insertQueued(
                list = UpNext.entries.value.mapNotNull { items[it.id] },
                item = item,
                userUrls = queuedByUser,
                isNext = isNext,
            ),
        )
        return true
    }

    private fun mixInOtherServices(item: OnlineItem) {
        mixing?.cancel()
        mixing = scope.launch {
            val others = searchOtherServices(item)
            if (current?.url != item.url) return@launch
            val (mine, suggested) = UpNext.entries.value
                .mapNotNull { items[it.id] }
                .partition { it.url in queuedByUser }
            val blended = blendUpNext(
                queue = suggested,
                others = others,
                playedUrls = played,
            )
            publish((mine + blended).distinctBy { it.url })
        }
    }

    private fun listen(context: Context) {
        if (isListening) return
        isListening = true
        MusicSettings.initialize(context)
        OnlineInfo.source = OnlineInfoLoader
        OnlineDownloadUi.picker = { pageUrl, serviceName, onDismiss ->
            PlayerDownloadDialog(
                pageUrl = pageUrl,
                serviceName = serviceName,
                onDismiss = onDismiss,
            )
        }
        scope.launch {
            UpNext.backRequests.collect { goBack() }
        }
        scope.launch {
            MusicController.ended.collect { ended -> onEnded(ended) }
        }
        scope.launch {
            UpNext.picks.collect { url -> advance(url) }
        }
    }

    private fun onEnded(ended: PlaybackEnded) {
        if (ended.onlineUrl == null || ended.onlineUrl != current?.url) return
        val next = UpNext.entries.value.firstOrNull() ?: return
        // The user's own queue and playlists continue even with auto next switched off.
        if (!MusicSettings.state.value.autoNextOnline && next.id !in queuedByUser) return
        advance(next.id)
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

    /** Returns to the item played before, keeping the one left behind first in Up Next. */
    private fun goBack() {
        val previous = trail.removeLastOrNull() ?: return
        val left = current
        advancing?.cancel()
        advancing = scope.launch {
            val started = start(
                item = previous,
                isGoingBack = true,
            )
            if (started && left != null) {
                val queued = UpNext.entries.value.mapNotNull { items[it.id] }
                publish((listOf(left) + queued).distinctBy { it.url })
            }
        }
    }

    private suspend fun start(item: OnlineItem, isGoingBack: Boolean = false): Boolean {
        val streams = try {
            withRetries {
                StreamResolver.resolvePlayback(
                    item.service,
                    item.url,
                )
            }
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
            isGoingBack = isGoingBack,
        )
        return true
    }

    private fun show(
        item: OnlineItem,
        queued: List<OnlineItem>,
        related: List<OnlineItem>,
        siblings: List<OnlineItem>,
        isGoingBack: Boolean = false,
    ) {
        current?.let { if (!isGoingBack && it.url != item.url) trail.addLast(it) }
        current = item
        queuedByUser -= item.url
        UpNext.hasPrevious = trail.isNotEmpty()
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
