package app.triplay.feature.online.data

/** A subtitle track that can be saved as a file. */
internal data class CaptionChoice(val language: String, val url: String, val extension: String)

/** Everything the download window offers for one item. */
internal data class DownloadOptions(
    val choices: List<DownloadChoice> = emptyList(),
    val captions: List<CaptionChoice> = emptyList(),
)
