package app.triplay.feature.online.data

/** One entry of the quality list. [audio] is set when the video has to be joined with sound. */
internal data class DownloadChoice(
    val isVideo: Boolean,
    val stream: StreamOption,
    val audio: StreamOption? = null,
)

/**
 * The qualities that can be saved: every video height, then every audio format. Picture-only
 * video is offered when [canJoin] and it can be joined with M4A sound.
 */
internal fun downloadChoices(
    videos: List<StreamOption>,
    audios: List<StreamOption>,
    canJoin: Boolean,
): List<DownloadChoice> {
    val directAudio = audios.filterNot { it.isHls }
    val joinAudio = directAudio.filter { it.extension == "m4a" }.maxByOrNull { it.bitrate }
    val videoChoices = videos
        .filterNot { it.isHls }
        .mapNotNull {
            when {
                !it.videoOnly -> DownloadChoice(
                    isVideo = true,
                    stream = it,
                )

                canJoin && joinAudio != null && it.extension == "mp4" &&
                    it.codec.startsWith("avc") -> DownloadChoice(
                    isVideo = true,
                    stream = it,
                    audio = joinAudio,
                )

                else -> null
            }
        }
        .sortedBy { it.audio != null }
        .distinctBy { it.stream.height }
        .sortedByDescending { it.stream.height }
    val audioChoices = directAudio
        .sortedByDescending { it.bitrate }
        .distinctBy { it.extension to it.bitrate }
        .map {
            DownloadChoice(
                isVideo = false,
                stream = it,
            )
        }
    return videoChoices + audioChoices
}
