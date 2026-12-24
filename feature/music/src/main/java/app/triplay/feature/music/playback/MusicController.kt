package app.triplay.feature.music.playback

import android.content.ComponentName
import android.content.Context
import android.net.Uri
import android.os.Bundle
import android.util.Log
import androidx.core.content.ContextCompat
import androidx.core.os.bundleOf
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.Player
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import app.triplay.feature.music.history.PlayedEntry
import app.triplay.feature.music.history.SongHistory
import app.triplay.feature.music.lastplayed.LastPlayed
import app.triplay.feature.music.lastplayed.LastPlayedEntry
import app.triplay.feature.music.model.Song
import com.google.common.util.concurrent.ListenableFuture
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/** App-wide handle on the music session. Call every method from the main thread. */
object MusicController {

    private const val TAG = "MusicController"
    private const val POSITION_SAVE_INTERVAL_MS = 5_000L

    private val stateInternal = MutableStateFlow(value = NowPlayingState())
    val state: StateFlow<NowPlayingState> = stateInternal.asStateFlow()

    private val queueInternal = MutableStateFlow<List<QueueItem>>(value = emptyList())
    val queue: StateFlow<List<QueueItem>> = queueInternal.asStateFlow()

    private val endedInternal = MutableSharedFlow<PlaybackEnded>(extraBufferCapacity = 1)
    val ended: SharedFlow<PlaybackEnded> = endedInternal.asSharedFlow()

    private val playerInternal = MutableStateFlow<Player?>(value = null)
    val player: StateFlow<Player?> = playerInternal.asStateFlow()

    private val playerVisibleInternal = MutableStateFlow(value = false)
    val playerVisible: StateFlow<Boolean> = playerVisibleInternal.asStateFlow()

    private val pictureInPictureInternal = MutableStateFlow(value = false)
    val inPictureInPicture: StateFlow<Boolean> = pictureInPictureInternal.asStateFlow()

    private val pendingActions = mutableListOf<(MediaController) -> Unit>()
    private var controller: MediaController? = null
    private var controllerFuture: ListenableFuture<MediaController>? = null
    private var applicationContext: Context? = null
    private var positionJob: Job? = null
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    private val playerListener = object : Player.Listener {
        override fun onEvents(player: Player, events: Player.Events) {
            publishState(player)
            if (events.contains(Player.EVENT_TIMELINE_CHANGED)) publishQueue(player)
            trackLastPlayed(
                player,
                events,
            )
            if (events.contains(Player.EVENT_PLAYBACK_STATE_CHANGED)) publishEnded(player)
        }
    }

    fun connect(context: Context) {
        if (controllerFuture != null) return
        val appContext = context.applicationContext
        applicationContext = appContext
        val sessionToken = try {
            SessionToken(
                appContext,
                ComponentName(
                    appContext,
                    MusicPlaybackService::class.java,
                ),
            )
        } catch (exception: IllegalArgumentException) {
            Log.e(
                TAG,
                "Music service is not declared correctly",
                exception,
            )
            return
        }
        val future = MediaController.Builder(
            appContext,
            sessionToken,
        ).buildAsync()
        controllerFuture = future
        future.addListener(
            { onControllerReady(future) },
            ContextCompat.getMainExecutor(appContext),
        )
    }

    fun playSongs(
        songs: List<Song>,
        startIndex: Int,
        shuffle: Boolean = false,
        startPositionMs: Long = 0L,
    ) {
        if (songs.isEmpty()) return
        val items = songs.map(::toMediaItem)
        runWhenConnected { player ->
            player.shuffleModeEnabled = shuffle
            player.setMediaItems(
                items,
                startIndex,
                startPositionMs,
            )
            player.prepare()
            player.play()
        }
    }

    /** Plays an online item, as video when [videoHeight] is given. */
    fun playRemote(stream: RemoteStream, videoHeight: Int?, startPositionMs: Long = 0L) {
        if (videoHeight != null) setPlayerVisible(true)
        startSingle(
            item = stream.toMediaItem(videoHeight),
            startPositionMs = startPositionMs,
        )
    }

    /** Switches the current online item between audio and a video quality, keeping the position. */
    fun setVideoHeight(height: Int?) = runWhenConnected { player ->
        val item = player.currentMediaItem ?: return@runWhenConnected
        player.setMediaItem(
            item.withVideoHeight(height),
            player.currentPosition,
        )
        player.prepare()
    }

    fun setPlayerVisible(visible: Boolean) {
        playerVisibleInternal.value = visible
    }

    fun setInPictureInPicture(active: Boolean) {
        pictureInPictureInternal.value = active
    }

    /** Plays one file or library song, for example to resume it where it stopped. */
    fun playUri(
        uri: String,
        mediaId: String,
        title: String,
        artist: String,
        artworkUrl: String?,
        startPositionMs: Long,
    ) {
        startSingle(
            item = buildItem(
                mediaId = mediaId,
                uri = uri,
                title = title,
                artist = artist,
                album = null,
                artworkUrl = artworkUrl,
                extras = bundleOf(MusicItemExtras.URI to uri),
            ),
            startPositionMs = startPositionMs,
        )
    }

    fun playNext(song: Song) = enqueue(
        song = song,
        atEnd = false,
    )

    fun addToQueue(song: Song) = enqueue(
        song = song,
        atEnd = true,
    )

    fun skipToQueueItem(index: Int) = runWhenConnected { player ->
        player.seekToDefaultPosition(index)
        player.play()
    }

    fun togglePlayPause() = runWhenConnected { player ->
        val isEnded = player.playbackState == Player.STATE_ENDED
        if (player.playWhenReady && !isEnded) {
            player.pause()
        } else {
            if (isEnded) player.seekToDefaultPosition(0)
            player.play()
        }
    }

    fun moveQueueItem(from: Int, to: Int) = runWhenConnected { player ->
        player.moveMediaItem(
            from,
            to,
        )
    }

    fun skipToNext() = runWhenConnected { it.seekToNext() }

    fun skipToPrevious() = runWhenConnected { it.seekToPrevious() }

    fun seekTo(positionMs: Long) = runWhenConnected { it.seekTo(positionMs) }

    fun toggleShuffle() = runWhenConnected { it.shuffleModeEnabled = !it.shuffleModeEnabled }

    fun cycleRepeatMode() = runWhenConnected { player ->
        player.repeatMode = when (player.repeatMode) {
            Player.REPEAT_MODE_OFF -> Player.REPEAT_MODE_ALL
            Player.REPEAT_MODE_ALL -> Player.REPEAT_MODE_ONE
            else -> Player.REPEAT_MODE_OFF
        }
    }

    fun currentPositionMs(): Long = controller?.currentPosition ?: 0L

    private fun enqueue(song: Song, atEnd: Boolean) {
        val item = toMediaItem(song)
        runWhenConnected { player ->
            if (player.mediaItemCount == 0) {
                player.setMediaItem(item)
                player.prepare()
                player.play()
            } else if (atEnd) {
                player.addMediaItem(item)
            } else {
                player.addMediaItem(
                    player.currentMediaItemIndex + 1,
                    item,
                )
            }
        }
    }

    private fun runWhenConnected(action: (MediaController) -> Unit) {
        val readyController = controller
        if (readyController != null) {
            action(readyController)
        } else {
            pendingActions += action
        }
    }

    private fun onControllerReady(future: ListenableFuture<MediaController>) {
        val readyController = try {
            future.get()
        } catch (exception: Exception) {
            Log.e(
                TAG,
                "Could not connect to the music service",
                exception,
            )
            controllerFuture = null
            pendingActions.clear()
            return
        }
        controller = readyController
        playerInternal.value = readyController
        readyController.addListener(playerListener)
        publishState(readyController)
        publishQueue(readyController)
        pendingActions.forEach { action -> action(readyController) }
        pendingActions.clear()
    }

    private fun publishState(player: Player) {
        val item = player.currentMediaItem
        stateInternal.value = NowPlayingState(
            mediaId = item?.mediaId?.takeIf { it.isNotEmpty() },
            title = item?.mediaMetadata?.title?.toString().orEmpty(),
            artist = item?.mediaMetadata?.artist?.toString().orEmpty(),
            artworkUri = item?.mediaMetadata?.artworkUri?.toString(),
            isPlaying = player.isPlaying,
            durationMs = player.duration.takeIf { it != C.TIME_UNSET } ?: 0L,
            currentIndex = player.currentMediaItemIndex,
            shuffleEnabled = player.shuffleModeEnabled,
            repeatMode = player.repeatMode,
            videoHeight = item?.videoHeight(),
            videoHeights = item?.videoHeights().orEmpty(),
            isOnline = item?.isOnline() == true,
            pageUrl = item?.mediaMetadata?.extras?.getString(MusicItemExtras.ONLINE_URL),
            serviceName = item?.mediaMetadata?.extras?.getString(MusicItemExtras.ONLINE_SERVICE),
        )
    }

    private fun publishQueue(player: Player) {
        queueInternal.value = List(player.mediaItemCount) { index ->
            val item = player.getMediaItemAt(index)
            QueueItem(
                mediaId = item.mediaId,
                title = item.mediaMetadata.title?.toString().orEmpty(),
                artist = item.mediaMetadata.artist?.toString().orEmpty(),
            )
        }
    }

    private fun startSingle(item: MediaItem, startPositionMs: Long) {
        runWhenConnected { player ->
            player.shuffleModeEnabled = false
            player.setMediaItem(
                item,
                startPositionMs,
            )
            player.prepare()
            player.play()
        }
    }

    private fun publishEnded(player: Player) {
        if (player.playbackState != Player.STATE_ENDED) return
        val item = player.currentMediaItem ?: return
        endedInternal.tryEmit(
            PlaybackEnded(
                mediaId = item.mediaId,
                onlineUrl = item.mediaMetadata.extras?.getString(MusicItemExtras.ONLINE_URL),
            ),
        )
    }

    private fun trackLastPlayed(player: Player, events: Player.Events) {
        val context = applicationContext ?: return
        val isRelevant = events.containsAny(
            Player.EVENT_IS_PLAYING_CHANGED,
            Player.EVENT_MEDIA_ITEM_TRANSITION,
        )
        if (!isRelevant) return
        val item = player.currentMediaItem ?: return
        positionJob?.cancel()
        if (!player.isPlaying) {
            LastPlayed.updatePosition(
                context,
                item.mediaId,
                player.currentPosition,
            )
            return
        }
        val extras = item.mediaMetadata.extras
        if (!item.isOnline()) {
            rememberSong(
                context = context,
                item = item,
            )
        }
        LastPlayed.recordAudio(
            context,
            LastPlayedEntry(
                isVideo = item.videoHeight() != null,
                mediaId = item.mediaId,
                uri = extras?.getString(MusicItemExtras.URI),
                title = item.mediaMetadata.title?.toString().orEmpty(),
                subtitle = item.mediaMetadata.artist?.toString().orEmpty(),
                artworkUrl = item.mediaMetadata.artworkUri?.toString(),
                positionMs = player.currentPosition,
                onlineUrl = extras?.getString(MusicItemExtras.ONLINE_URL),
                onlineService = extras?.getString(MusicItemExtras.ONLINE_SERVICE),
                playedAt = System.currentTimeMillis(),
            ),
        )
        positionJob = scope.launch {
            while (true) {
                delay(POSITION_SAVE_INTERVAL_MS)
                LastPlayed.updatePosition(
                    context,
                    item.mediaId,
                    player.currentPosition,
                )
            }
        }
    }

    private fun rememberSong(context: Context, item: MediaItem) {
        val uri = item.mediaMetadata.extras?.getString(MusicItemExtras.URI) ?: return
        SongHistory.record(
            context = context,
            entry = PlayedEntry(
                key = uri,
                title = item.mediaMetadata.title?.toString().orEmpty(),
                subtitle = item.mediaMetadata.artist?.toString().orEmpty(),
                artworkUrl = item.mediaMetadata.artworkUri?.toString(),
                playedAt = System.currentTimeMillis(),
            ),
        )
    }

    private fun toMediaItem(song: Song): MediaItem = buildItem(
        mediaId = song.id.toString(),
        uri = song.uri.toString(),
        title = song.title,
        artist = song.artist,
        album = song.album,
        artworkUrl = song.artworkUri.toString(),
        extras = bundleOf(MusicItemExtras.URI to song.uri.toString()),
    )

    private fun buildItem(
        mediaId: String,
        uri: String,
        title: String,
        artist: String,
        album: String?,
        artworkUrl: String?,
        extras: Bundle,
    ): MediaItem {
        val builder = MediaItem.Builder()
            .setMediaId(mediaId)
            .setUri(uri)
            .setMediaMetadata(
                MediaMetadata.Builder()
                    .setTitle(title)
                    .setArtist(artist)
                    .setAlbumTitle(album)
                    .setArtworkUri(artworkUrl?.let(Uri::parse))
                    .setExtras(extras)
                    .build(),
            )
        return builder.build()
    }
}
