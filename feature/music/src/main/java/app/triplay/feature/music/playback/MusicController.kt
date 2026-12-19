package app.triplay.feature.music.playback

import android.content.ComponentName
import android.content.Context
import android.util.Log
import androidx.core.content.ContextCompat
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.Player
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import app.triplay.feature.music.model.Song
import com.google.common.util.concurrent.ListenableFuture
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/** App-wide handle on the music session. Call every method from the main thread. */
object MusicController {

    private const val TAG = "MusicController"

    private val stateInternal = MutableStateFlow(value = NowPlayingState())
    val state: StateFlow<NowPlayingState> = stateInternal.asStateFlow()

    private val pendingActions = mutableListOf<(MediaController) -> Unit>()
    private var controller: MediaController? = null
    private var controllerFuture: ListenableFuture<MediaController>? = null

    private val playerListener = object : Player.Listener {
        override fun onEvents(player: Player, events: Player.Events) {
            publishState(player)
        }
    }

    fun connect(context: Context) {
        if (controllerFuture != null) return
        val appContext = context.applicationContext
        val sessionToken = SessionToken(
            appContext,
            ComponentName(
                appContext,
                MusicPlaybackService::class.java,
            ),
        )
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

    fun playSongs(songs: List<Song>, startIndex: Int, shuffle: Boolean = false) {
        if (songs.isEmpty()) return
        val items = songs.map(::toMediaItem)
        runWhenConnected { player ->
            player.shuffleModeEnabled = shuffle
            player.setMediaItems(
                items,
                startIndex,
                0L,
            )
            player.prepare()
            player.play()
        }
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

    fun skipToNext() = runWhenConnected { it.seekToNextMediaItem() }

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
        readyController.addListener(playerListener)
        publishState(readyController)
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
            shuffleEnabled = player.shuffleModeEnabled,
            repeatMode = player.repeatMode,
        )
    }

    private fun toMediaItem(song: Song): MediaItem = MediaItem.Builder()
        .setMediaId(song.id.toString())
        .setUri(song.uri)
        .setMediaMetadata(
            MediaMetadata.Builder()
                .setTitle(song.title)
                .setArtist(song.artist)
                .setAlbumTitle(song.album)
                .setArtworkUri(song.artworkUri)
                .build(),
        )
        .build()
}
