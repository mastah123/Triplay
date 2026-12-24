package app.triplay.feature.music.playback

/** One video quality. [needsAudio] marks a picture-only stream that is merged with the audio. */
data class VideoVariant(
    val height: Int,
    val url: String,
    val isHls: Boolean,
    val needsAudio: Boolean,
)

/** Everything needed to play an online item as audio or video. */
data class RemoteStream(
    val audioUrl: String,
    val audioIsHls: Boolean,
    val variants: List<VideoVariant>,
    val title: String,
    val artist: String,
    val artworkUrl: String?,
    val pageUrl: String,
    val serviceName: String,
)

private const val PREFERRED_MAX_HEIGHT = 720

/** The tallest quality up to [preferred], or the smallest one when all are taller. */
fun defaultVideoHeight(heights: List<Int>, preferred: Int = PREFERRED_MAX_HEIGHT): Int? =
    heights.filter { it <= preferred }.maxOrNull() ?: heights.minOrNull()
