package app.triplay.feature.music.playback

import android.os.Handler
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player

private const val RETRY_DELAY_MS = 1_000L
private const val STALL_MS = 20_000L
private const val MAX_SKIPS = 3

/**
 * Retries an item that fails or keeps loading, then moves on to the next one. Gives up after
 * several skipped items in a row, so a lost connection does not run through the whole list.
 */
internal class PlaybackRecovery(private val player: Player) : Player.Listener {

    private val handler = Handler(player.applicationLooper)
    private val limit = RetryLimit()
    private var skipped = 0
    private val retry = Runnable { player.prepare() }
    private val stalled = Runnable { recover() }

    override fun onPlaybackStateChanged(playbackState: Int) {
        handler.removeCallbacks(stalled)
        if (playbackState == Player.STATE_BUFFERING && player.playWhenReady) {
            handler.postDelayed(
                stalled,
                STALL_MS,
            )
        }
    }

    override fun onIsPlayingChanged(isPlaying: Boolean) {
        if (isPlaying) skipped = 0
    }

    override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int) {
        handler.removeCallbacks(retry)
        limit.reset()
    }

    override fun onPlayerError(error: PlaybackException) = recover()

    private fun recover() {
        handler.removeCallbacks(retry)
        handler.removeCallbacks(stalled)
        val mediaId = player.currentMediaItem?.mediaId ?: return
        val canRetry = limit.allowRetry(
            mediaId,
            player.currentPosition,
        )
        player.stop()
        if (canRetry) {
            handler.postDelayed(
                retry,
                RETRY_DELAY_MS,
            )
        } else {
            skip()
        }
    }

    private fun skip() {
        if (skipped >= MAX_SKIPS) return
        skipped++
        limit.reset()
        if (player.currentMediaItem?.isOnline() == true && player.mediaItemCount == 1) {
            UpNext.pickFirst()
        } else if (player.hasNextMediaItem()) {
            player.seekToNextMediaItem()
            player.prepare()
            player.play()
        }
    }
}
