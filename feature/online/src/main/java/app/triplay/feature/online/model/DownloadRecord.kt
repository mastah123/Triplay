package app.triplay.feature.online.model

import kotlinx.serialization.Serializable

@Serializable
internal data class DownloadRecord(
    val downloadId: Long,
    val url: String,
    val title: String,
    val uploader: String,
    val thumbnailUrl: String?,
    val isVideo: Boolean,
    val startedAt: Long,
)
