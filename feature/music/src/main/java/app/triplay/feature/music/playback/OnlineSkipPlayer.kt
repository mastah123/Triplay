package app.triplay.feature.music.playback

import androidx.annotation.OptIn
import androidx.media3.common.ForwardingSimpleBasePlayer
import androidx.media3.common.Player
import androidx.media3.common.SimpleBasePlayer
import androidx.media3.common.util.UnstableApi
import com.google.common.util.concurrent.Futures
import com.google.common.util.concurrent.ListenableFuture

/**
 * Gives a single online item working previous and next buttons, in the app and in the
 * notification, by following Up Next.
 */
@OptIn(UnstableApi::class)
internal class OnlineSkipPlayer(private val source: Player) : ForwardingSimpleBasePlayer(source) {

    override fun getState(): SimpleBasePlayer.State {
        val state = super.getState()
        if (!isSingleOnlineItem()) return state
        val commands = state.availableCommands.buildUpon()
            .addAll(
                Player.COMMAND_SEEK_TO_NEXT,
                Player.COMMAND_SEEK_TO_NEXT_MEDIA_ITEM,
                Player.COMMAND_SEEK_TO_PREVIOUS,
                Player.COMMAND_SEEK_TO_PREVIOUS_MEDIA_ITEM,
            )
            .build()
        return state.buildUpon().setAvailableCommands(commands).build()
    }

    override fun handleSeek(
        mediaItemIndex: Int,
        positionMs: Long,
        seekCommand: Int,
    ): ListenableFuture<*> {
        if (isSingleOnlineItem()) {
            when (seekCommand) {
                Player.COMMAND_SEEK_TO_NEXT, Player.COMMAND_SEEK_TO_NEXT_MEDIA_ITEM -> {
                    UpNext.pickFirst()
                    return Futures.immediateVoidFuture()
                }

                Player.COMMAND_SEEK_TO_PREVIOUS, Player.COMMAND_SEEK_TO_PREVIOUS_MEDIA_ITEM -> {
                    if (!UpNext.back()) source.seekTo(0L)
                    return Futures.immediateVoidFuture()
                }
            }
        }
        return super.handleSeek(
            mediaItemIndex,
            positionMs,
            seekCommand,
        )
    }

    private fun isSingleOnlineItem(): Boolean =
        source.mediaItemCount == 1 && source.currentMediaItem?.isOnline() == true
}
