package app.triplay.feature.music.playback

import androidx.annotation.OptIn
import androidx.media3.common.MediaItem
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.source.MediaSource
import androidx.media3.exoplayer.source.MergingMediaSource

/** Joins a picture-only video stream with its separate audio stream. */
@OptIn(UnstableApi::class)
internal class MergedAudioSourceFactory(
    private val delegate: MediaSource.Factory,
) : MediaSource.Factory by delegate {

    override fun createMediaSource(mediaItem: MediaItem): MediaSource {
        val source = delegate.createMediaSource(mediaItem)
        val audioUrl = mediaItem.mediaMetadata.extras?.getString(MusicItemExtras.MERGE_AUDIO_URL)
            ?: return source
        return MergingMediaSource(
            source,
            delegate.createMediaSource(MediaItem.fromUri(audioUrl)),
        )
    }
}
