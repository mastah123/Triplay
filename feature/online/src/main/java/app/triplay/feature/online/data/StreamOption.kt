package app.triplay.feature.online.data

/** One playable stream, reduced to what choosing between streams needs. */
internal data class StreamOption(
    val url: String,
    val isHls: Boolean,
    val bitrate: Int,
    val height: Int,
    val extension: String = "",
    val videoOnly: Boolean = false,
    val codec: String = "",
)

/** Best audio: the highest-bitrate direct stream, otherwise the first HLS stream. */
internal fun pickBestAudio(options: List<StreamOption>): StreamOption? = options.filterNot {
    it.isHls
}.maxByOrNull { it.bitrate } ?: options.firstOrNull()

/** Best video: the tallest direct stream, otherwise the first HLS stream. */
internal fun pickBestVideo(options: List<StreamOption>): StreamOption? =
    options.filterNot { it.isHls }.maxByOrNull { it.height } ?: options.firstOrNull()

/** One stream per height, highest first. Streams that already carry sound are preferred. */
internal fun pickVideoOptions(options: List<StreamOption>): List<StreamOption> {
    val direct = options.filterNot { it.isHls }
    if (direct.isEmpty()) return options.take(1)
    return direct
        .sortedWith(compareBy<StreamOption> { it.videoOnly }.thenBy { it.extension != "mp4" })
        .distinctBy { it.height }
        .sortedByDescending { it.height }
}
