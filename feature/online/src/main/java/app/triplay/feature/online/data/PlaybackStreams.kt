package app.triplay.feature.online.data

import app.triplay.feature.online.model.OnlineItem

/** What the shared player needs to play one item, plus what the service recommends after it. */
internal data class PlaybackStreams(
    val audio: StreamOption,
    val videos: List<StreamOption>,
    val related: List<OnlineItem>,
)
