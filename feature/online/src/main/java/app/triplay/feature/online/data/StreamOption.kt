package app.triplay.feature.online.data

/** One playable stream, reduced to what choosing between streams needs. */
internal data class StreamOption(
    val url: String,
    val isHls: Boolean,
    val bitrate: Int,
    val height: Int,
    val extension: String = "",
)

/** Best audio: the highest-bitrate direct stream, otherwise the first HLS stream. */
internal fun pickBestAudio(options: List<StreamOption>): StreamOption? = options.filterNot {
    it.isHls
}.maxByOrNull { it.bitrate } ?: options.firstOrNull()

/** Best video: the tallest direct stream, otherwise the first HLS stream. */
internal fun pickBestVideo(options: List<StreamOption>): StreamOption? =
    options.filterNot { it.isHls }.maxByOrNull { it.height } ?: options.firstOrNull()
