package app.triplay.feature.online.data

import android.app.DownloadManager
import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

internal enum class DownloadState { WAITING, RUNNING, PAUSED, DONE, FAILED, MISSING, JOINING }

internal data class DownloadStatus(
    val state: DownloadState,
    val bytes: Long,
    val totalBytes: Long,
) {
    /** Progress from 0 to 100, or null while the size is unknown. */
    val percent: Int?
        get() = if (totalBytes > 0) {
            (bytes * PERCENT / totalBytes).toInt().coerceIn(
                0,
                PERCENT,
            )
        } else {
            null
        }

    private companion object {
        const val PERCENT = 100
    }
}

internal object DownloadProgress {

    /** Status for each id; ids the system no longer knows are [DownloadState.MISSING]. */
    suspend fun query(context: Context, ids: List<Long>): Map<Long, DownloadStatus> {
        if (ids.isEmpty()) return emptyMap()
        return withContext(Dispatchers.IO) {
            val manager = context.getSystemService(DownloadManager::class.java)
            val found = mutableMapOf<Long, DownloadStatus>()
            manager.query(
                DownloadManager.Query().setFilterById(*ids.toLongArray()),
            )?.use { cursor ->
                val idColumn = cursor.getColumnIndexOrThrow(DownloadManager.COLUMN_ID)
                val statusColumn = cursor.getColumnIndexOrThrow(DownloadManager.COLUMN_STATUS)
                val bytesColumn = cursor.getColumnIndexOrThrow(
                    DownloadManager.COLUMN_BYTES_DOWNLOADED_SO_FAR,
                )
                val totalColumn = cursor.getColumnIndexOrThrow(
                    DownloadManager.COLUMN_TOTAL_SIZE_BYTES,
                )
                while (cursor.moveToNext()) {
                    found[cursor.getLong(idColumn)] = DownloadStatus(
                        state = toState(cursor.getInt(statusColumn)),
                        bytes = cursor.getLong(bytesColumn),
                        totalBytes = cursor.getLong(totalColumn),
                    )
                }
            }
            ids.associateWith { id ->
                found[id] ?: DownloadStatus(
                    state = DownloadState.MISSING,
                    bytes = 0L,
                    totalBytes = 0L,
                )
            }
        }
    }

    private fun toState(status: Int): DownloadState = when (status) {
        DownloadManager.STATUS_RUNNING -> DownloadState.RUNNING
        DownloadManager.STATUS_PAUSED -> DownloadState.PAUSED
        DownloadManager.STATUS_SUCCESSFUL -> DownloadState.DONE
        DownloadManager.STATUS_FAILED -> DownloadState.FAILED
        else -> DownloadState.WAITING
    }
}
