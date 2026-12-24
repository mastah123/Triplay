package app.triplay.feature.online.model

import kotlinx.serialization.Serializable

@Serializable
internal data class HistoryEntry(
    val url: String,
    val title: String,
    val uploader: String,
    val thumbnailUrl: String?,
    val durationSeconds: Long,
    val isLive: Boolean,
    val serviceName: String,
    val watchedAt: Long,
) {
    val service: OnlineService
        get() = OnlineService.entries.firstOrNull { it.name == serviceName }
            ?: OnlineService.YOUTUBE

    fun toOnlineItem() = OnlineItem(
        url = url,
        title = title,
        uploader = uploader,
        thumbnailUrl = thumbnailUrl,
        durationSeconds = durationSeconds,
        isLive = isLive,
        service = service,
    )
}
