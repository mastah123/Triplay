package app.triplay.feature.online.data

import android.app.DownloadManager
import android.content.Context
import android.net.Uri
import android.os.Build
import android.os.Environment
import app.triplay.feature.music.playback.StreamHttp
import app.triplay.feature.online.model.DownloadRecord
import app.triplay.feature.online.model.NO_PART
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
    private const val PARTS_FOLDER = "parts"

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

    /** Starts the download of [choice] and remembers it. Returns false if it could not start. */
    fun enqueue(context: Context, item: OnlineItem, choice: DownloadChoice): Boolean {
        val audio = choice.audio
        val fileName = buildDownloadFileName(
            item.title,
            item.url,
            choice.stream.extension,
        )
        val videoId = start(
            context = context,
            url = choice.stream.url,
            fileName = fileName,
            isVideo = choice.isVideo,
            isPart = audio != null,
        ) ?: return false
        var audioId = NO_PART
        if (audio != null) {
            audioId = start(
                context = context,
                url = audio.url,
                fileName = "$fileName.${audio.extension}",
                isVideo = false,
                isPart = true,
            ) ?: run {
                context.getSystemService(DownloadManager::class.java).remove(videoId)
                return false
            }
        }
        val record = DownloadRecord(
            downloadId = videoId,
            url = item.url,
            title = item.title,
            uploader = item.uploader,
            thumbnailUrl = item.thumbnailUrl,
            isVideo = choice.isVideo,
            startedAt = System.currentTimeMillis(),
            audioDownloadId = audioId,
        )
        change { listOf(record) + it }
        return true
    }

    /** Saves a subtitle file. It is not listed under Downloads. */
    fun saveCaption(context: Context, fileName: String, url: String): Boolean = start(
        context = context,
        url = url,
        fileName = fileName,
        isVideo = false,
        isPart = false,
    ) != null

    /** Hands one file to the system. A part stays private to the app until it is joined. */
    private fun start(
        context: Context,
        url: String,
        fileName: String,
        isVideo: Boolean,
        isPart: Boolean,
    ): Long? {
        val request = DownloadManager.Request(Uri.parse(url))
            .setTitle(fileName)
            .addRequestHeader(
                "User-Agent",
                StreamHttp.USER_AGENT,
            )
        if (isPart) {
            request.setDestinationInExternalFilesDir(
                context,
                PARTS_FOLDER,
                fileName,
            )
        } else {
            request.setNotificationVisibility(
                DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED,
            )
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                request.setDestinationInExternalPublicDir(
                    Environment.DIRECTORY_DOWNLOADS,
                    "$FOLDER/$fileName",
                )
            } else {
                request.setDestinationInExternalFilesDir(
                    context,
                    if (isVideo) Environment.DIRECTORY_MOVIES else Environment.DIRECTORY_MUSIC,
                    fileName,
                )
            }
        }
        return try {
            context.getSystemService(DownloadManager::class.java).enqueue(request)
        } catch (exception: IllegalArgumentException) {
            null
        } catch (exception: IllegalStateException) {
            null
        }
    }

    /** Saves the outcome of joining a record's parts. */
    fun update(record: DownloadRecord) {
        change { list -> list.map { if (it.downloadId == record.downloadId) record else it } }
    }

    /** Stops the download if needed, deletes its file and forgets it. */
    fun remove(context: Context, record: DownloadRecord) {
        val manager = context.getSystemService(DownloadManager::class.java)
        manager.remove(record.downloadId)
        if (record.audioDownloadId != NO_PART) manager.remove(record.audioDownloadId)
        record.mergedUri?.let {
            context.contentResolver.delete(
                Uri.parse(it),
                null,
                null,
            )
        }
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
