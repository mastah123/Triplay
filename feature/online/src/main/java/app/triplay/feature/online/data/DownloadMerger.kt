package app.triplay.feature.online.data

import android.app.DownloadManager
import android.content.ContentValues
import android.content.Context
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.util.Log
import androidx.annotation.RequiresApi
import app.triplay.feature.online.model.DownloadRecord
import app.triplay.feature.online.model.NO_PART
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

/** Joins the picture and sound of high quality downloads once both have arrived. */
internal object DownloadMerger {

    private const val TAG = "DownloadMerger"

    private val mutex = Mutex()

    suspend fun mergeFinished(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) return
        mutex.withLock {
            val waiting = OnlineDownloads.state.value.filter {
                it.audioDownloadId != NO_PART && it.mergedUri == null && !it.mergeFailed
            }
            waiting.forEach { record ->
                val statuses = DownloadProgress.query(
                    context,
                    listOf(
                        record.downloadId,
                        record.audioDownloadId,
                    ),
                )
                if (statuses.values.all { it.state == DownloadState.DONE }) {
                    withContext(Dispatchers.IO) {
                        merge(
                            context,
                            record,
                        )
                    }
                }
            }
        }
    }

    @RequiresApi(Build.VERSION_CODES.Q)
    private fun merge(context: Context, record: DownloadRecord) {
        var target: Uri? = null
        try {
            val created = createTarget(
                context,
                record,
            )
            target = created
            val manager = context.getSystemService(DownloadManager::class.java)
            manager.openDownloadedFile(record.downloadId).use { video ->
                manager.openDownloadedFile(record.audioDownloadId).use { audio ->
                    val output = checkNotNull(
                        context.contentResolver.openFileDescriptor(
                            created,
                            "rw",
                        ),
                    )
                    output.use {
                        joinMp4(
                            video = video.fileDescriptor,
                            audio = audio.fileDescriptor,
                            output = it.fileDescriptor,
                        )
                    }
                }
            }
            publish(
                context,
                created,
            )
            OnlineDownloads.update(record.copy(mergedUri = created.toString()))
            manager.remove(
                record.downloadId,
                record.audioDownloadId,
            )
        } catch (exception: CancellationException) {
            throw exception
        } catch (exception: Exception) {
            Log.e(
                TAG,
                "Could not join a download",
                exception,
            )
            target?.let {
                context.contentResolver.delete(
                    it,
                    null,
                    null,
                )
            }
            OnlineDownloads.update(record.copy(mergeFailed = true))
        }
    }

    @RequiresApi(Build.VERSION_CODES.Q)
    private fun createTarget(context: Context, record: DownloadRecord): Uri {
        val values = ContentValues().apply {
            put(
                MediaStore.Downloads.DISPLAY_NAME,
                buildDownloadFileName(
                    record.title,
                    record.url,
                    "mp4",
                ),
            )
            put(
                MediaStore.Downloads.MIME_TYPE,
                "video/mp4",
            )
            put(
                MediaStore.Downloads.RELATIVE_PATH,
                "${Environment.DIRECTORY_DOWNLOADS}/Triplay",
            )
            put(
                MediaStore.Downloads.IS_PENDING,
                1,
            )
        }
        return checkNotNull(
            context.contentResolver.insert(
                MediaStore.Downloads.EXTERNAL_CONTENT_URI,
                values,
            ),
        )
    }

    @RequiresApi(Build.VERSION_CODES.Q)
    private fun publish(context: Context, target: Uri) {
        val values = ContentValues().apply {
            put(
                MediaStore.Downloads.IS_PENDING,
                0,
            )
        }
        context.contentResolver.update(
            target,
            values,
            null,
            null,
        )
    }
}
