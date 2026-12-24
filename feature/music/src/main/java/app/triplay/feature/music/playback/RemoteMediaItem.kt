package app.triplay.feature.music.playback

import android.net.Uri
import android.os.Bundle
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata

internal const val HLS_MIME_TYPE = "application/x-mpegURL"
private const val AUDIO_ONLY = -1

internal fun RemoteStream.toMediaItem(videoHeight: Int?): MediaItem {
    val extras = Bundle().apply {
        putString(
            MusicItemExtras.AUDIO_URL,
            audioUrl,
        )
        putBoolean(
            MusicItemExtras.AUDIO_IS_HLS,
            audioIsHls,
        )
        putIntArray(
            MusicItemExtras.VIDEO_HEIGHTS,
            variants.map { it.height }.toIntArray(),
        )
        putStringArray(
            MusicItemExtras.VIDEO_URLS,
            variants.map { it.url }.toTypedArray(),
        )
        putBooleanArray(
            MusicItemExtras.VIDEO_IS_HLS,
            variants.map { it.isHls }.toBooleanArray(),
        )
        putBooleanArray(
            MusicItemExtras.VIDEO_NEEDS_AUDIO,
            variants.map { it.needsAudio }.toBooleanArray(),
        )
        putString(
            MusicItemExtras.ONLINE_URL,
            pageUrl,
        )
        putString(
            MusicItemExtras.ONLINE_SERVICE,
            serviceName,
        )
    }
    val metadata = MediaMetadata.Builder()
        .setTitle(title)
        .setArtist(artist)
        .setArtworkUri(artworkUrl?.let(Uri::parse))
        .setExtras(extras)
        .build()
    return MediaItem.Builder()
        .setMediaId(audioUrl)
        .setMediaMetadata(metadata)
        .build()
        .withVideoHeight(videoHeight)
}

/** The same online item set to one video quality, or to audio only when [height] is null. */
internal fun MediaItem.withVideoHeight(height: Int?): MediaItem {
    val extras = Bundle(mediaMetadata.extras ?: return this)
    val audioUrl = extras.getString(MusicItemExtras.AUDIO_URL) ?: return this
    val index = videoHeights().indexOf(height ?: AUDIO_ONLY)
    val url: String
    val isHls: Boolean
    var mergedAudio: String? = null
    if (index < 0) {
        url = audioUrl
        isHls = extras.getBoolean(MusicItemExtras.AUDIO_IS_HLS)
    } else {
        url = extras.getStringArray(MusicItemExtras.VIDEO_URLS)?.getOrNull(index) ?: return this
        isHls = extras.getBooleanArray(MusicItemExtras.VIDEO_IS_HLS)?.getOrNull(index) == true
        val needsAudio = extras.getBooleanArray(MusicItemExtras.VIDEO_NEEDS_AUDIO)?.getOrNull(index)
        if (needsAudio == true) mergedAudio = audioUrl
    }
    extras.putString(
        MusicItemExtras.URI,
        url,
    )
    extras.putString(
        MusicItemExtras.MERGE_AUDIO_URL,
        mergedAudio,
    )
    extras.putInt(
        MusicItemExtras.VIDEO_HEIGHT,
        if (index < 0) AUDIO_ONLY else height ?: AUDIO_ONLY,
    )
    return buildUpon()
        .setUri(url)
        .setMimeType(if (isHls) HLS_MIME_TYPE else null)
        .setMediaMetadata(mediaMetadata.buildUpon().setExtras(extras).build())
        .build()
}

internal fun MediaItem.videoHeights(): List<Int> =
    mediaMetadata.extras?.getIntArray(MusicItemExtras.VIDEO_HEIGHTS)?.toList().orEmpty()

internal fun MediaItem.videoHeight(): Int? = mediaMetadata.extras
    ?.getInt(
        MusicItemExtras.VIDEO_HEIGHT,
        AUDIO_ONLY,
    )
    ?.takeIf { it != AUDIO_ONLY }

internal fun MediaItem.isOnline(): Boolean =
    mediaMetadata.extras?.getString(MusicItemExtras.ONLINE_URL) != null
