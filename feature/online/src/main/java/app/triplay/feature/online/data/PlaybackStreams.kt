package app.triplay.feature.online.data

/** What the shared player needs to play one item. */
internal data class PlaybackStreams(
    val audio: StreamOption,
    val videos: List<StreamOption>,
)
