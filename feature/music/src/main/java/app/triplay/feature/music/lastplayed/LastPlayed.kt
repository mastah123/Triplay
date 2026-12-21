package app.triplay.feature.music.lastplayed

import android.content.Context
import android.util.Log
import java.io.File
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.serialization.json.Json

/** Remembers the last played video or song, so a bar on every tab can resume it. */
object LastPlayed {

    private const val TAG = "LastPlayed"
    private const val FILE_NAME = "last_played.json"

    private val json = Json { ignoreUnknownKeys = true }
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val writeMutex = Mutex()
    private var file: File? = null

    private val stateInternal = MutableStateFlow<LastPlayedEntry?>(value = null)
    val state: StateFlow<LastPlayedEntry?> = stateInternal.asStateFlow()

    /** Loads the saved entry once. The file is tiny, so this reads it right away. */
    @Synchronized
    fun initialize(context: Context) {
        if (file != null) return
        val target = File(
            context.applicationContext.filesDir,
            FILE_NAME,
        )
        file = target
        stateInternal.value = read(target)
    }

    fun recordAudio(context: Context, entry: LastPlayedEntry) {
        set(
            context,
            entry,
        )
    }

    fun recordVideo(
        context: Context,
        uri: String?,
        title: String,
        subtitle: String = "",
        artworkUrl: String? = null,
        onlineUrl: String? = null,
        onlineService: String? = null,
    ) {
        set(
            context,
            LastPlayedEntry(
                isVideo = true,
                mediaId = onlineUrl ?: uri.orEmpty(),
                uri = uri,
                title = title,
                subtitle = subtitle,
                artworkUrl = artworkUrl,
                positionMs = 0L,
                onlineUrl = onlineUrl,
                onlineService = onlineService,
                playedAt = System.currentTimeMillis(),
            ),
        )
    }

    /** Updates where a song stopped; ignored if something else was played since. */
    fun updatePosition(context: Context, mediaId: String, positionMs: Long) {
        initialize(context)
        val current = stateInternal.value ?: return
        if (current.isVideo || current.mediaId != mediaId) return
        set(
            context,
            current.copy(positionMs = positionMs),
        )
    }

    private fun set(context: Context, entry: LastPlayedEntry?) {
        initialize(context)
        stateInternal.value = entry
        val target = file ?: return
        scope.launch {
            writeMutex.withLock {
                write(
                    target,
                    stateInternal.value,
                )
            }
        }
    }

    private fun read(target: File): LastPlayedEntry? {
        if (!target.exists()) return null
        return try {
            json.decodeFromString(
                LastPlayedEntry.serializer(),
                target.readText(),
            )
        } catch (exception: Exception) {
            Log.e(
                TAG,
                "Could not read the last played item",
                exception,
            )
            null
        }
    }

    private fun write(target: File, entry: LastPlayedEntry?) {
        try {
            if (entry == null) {
                target.delete()
                return
            }
            val temporary = File(
                target.parentFile,
                "${target.name}.tmp",
            )
            temporary.writeText(
                json.encodeToString(
                    LastPlayedEntry.serializer(),
                    entry,
                ),
            )
            if (!temporary.renameTo(target)) {
                target.writeText(temporary.readText())
                temporary.delete()
            }
        } catch (exception: Exception) {
            Log.e(
                TAG,
                "Could not save the last played item",
                exception,
            )
        }
    }
}
