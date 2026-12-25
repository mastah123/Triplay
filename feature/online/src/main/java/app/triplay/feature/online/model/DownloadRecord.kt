package app.triplay.feature.online.model

import kotlinx.serialization.Serializable

internal const val NO_PART = -1L

@Serializable
internal data class DownloadRecord(
    val downloadId: Long,
    val url: String,
    val title: String,
    val uploader: String,
    val thumbnailUrl: String?,
    val isVideo: Boolean,
    val startedAt: Long,
    /** The separate sound download of a high quality video, until both parts are joined. */
    val audioDownloadId: Long = NO_PART,
    val mergedUri: String? = null,
    val mergeFailed: Boolean = false,
)
