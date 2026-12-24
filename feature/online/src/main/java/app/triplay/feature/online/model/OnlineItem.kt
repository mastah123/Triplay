package app.triplay.feature.online.model

internal data class OnlineItem(
    val url: String,
    val title: String,
    val uploader: String,
    val thumbnailUrl: String?,
    val durationSeconds: Long,
    val isLive: Boolean,
    val service: OnlineService = serviceForUrl(url),
)
