package app.triplay.feature.online.data

import android.app.DownloadManager
import android.content.Context
import android.net.Uri
import android.os.Build
import android.os.Environment
import app.triplay.feature.music.playback.StreamHttp
import app.triplay.feature.online.model.DownloadRecord
import app.triplay.feature.online.model.OnlineItem
import java.io.File
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

/**
 * Downloads started from the Online tab. The system DownloadManager does the transfer, shows the
 * notification and keeps the file; this object only remembers which downloads are Triplay's.
 */
internal object OnlineDownloads {

    private const val FILE_NAME = "online_downloads.json"
    private const val FOLDER = "Triplay"

    private val store = JsonListFile(
        DownloadRecord.serializer(),
        "OnlineDownloads",
    )
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val writeMutex = Mutex()
    private var file: File? = null

    private val stateInternal = MutableStateFlow<List<DownloadRecord>>(value = emptyList())
    val state: StateFlow<List<DownloadRecord>> = stateInternal.asStateFlow()

    suspend fun load(context: Context) {
        if (file != null) return
        val target = File(
            context.applicationContext.filesDir,
            FILE_NAME,
        )
        file = target
        stateInternal.value = withContext(Dispatchers.IO) { store.read(target) }
    }

    fun isTracked(url: String, isVideo: Boolean): Boolean = stateInternal.value.any {
        it.url == url && it.isVideo == isVideo
    }

    /** Starts the download of [option] and remembers it. Returns false if it could not start. */
    fun enqueue(
        context: Context,
        item: OnlineItem,
        option: StreamOption,
        isVideo: Boolean,
    ): Boolean {
        val manager = context.getSystemService(DownloadManager::class.java)
        val fileName = buildDownloadFileName(
            item.title,
            item.url,
            option.extension,
        )
        val request = DownloadManager.Request(Uri.parse(option.url))
            .setTitle(fileName)
            .setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
            .addRequestHeader(
                "User-Agent",
                StreamHttp.USER_AGENT,
            )
        val directory = if (isVideo) Environment.DIRECTORY_MOVIES else Environment.DIRECTORY_MUSIC
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            request.setDestinationInExternalPublicDir(
                Environment.DIRECTORY_DOWNLOADS,
                "$FOLDER/$fileName",
            )
        } else {
            request.setDestinationInExternalFilesDir(
                context,
                directory,
                fileName,
            )
        }
        val downloadId = try {
            manager.enqueue(request)
        } catch (exception: IllegalArgumentException) {
            return false
        } catch (exception: IllegalStateException) {
            return false
        }
        val record = DownloadRecord(
            downloadId = downloadId,
            url = item.url,
            title = item.title,
            uploader = item.uploader,
            thumbnailUrl = item.thumbnailUrl,
            isVideo = isVideo,
            startedAt = System.currentTimeMillis(),
        )
        change { listOf(record) + it }
        return true
    }

    /** Stops the download if needed, deletes its file and forgets it. */
    fun remove(context: Context, record: DownloadRecord) {
        context.getSystemService(DownloadManager::class.java).remove(record.downloadId)
        change { list -> list.filterNot { it.downloadId == record.downloadId } }
    }

    private fun change(transform: (List<DownloadRecord>) -> List<DownloadRecord>) {
        stateInternal.update(transform)
        val target = file ?: return
        scope.launch {
            writeMutex.withLock {
                store.write(
                    target,
                    stateInternal.value,
                )
            }
        }
    }
}
