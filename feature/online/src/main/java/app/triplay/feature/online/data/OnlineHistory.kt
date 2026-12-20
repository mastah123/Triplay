package app.triplay.feature.online.data

import android.content.Context
import app.triplay.feature.online.model.HistoryEntry
import app.triplay.feature.online.model.OnlineItem
import app.triplay.feature.online.model.OnlineService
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

/** What the user played from the Online tab, newest first. Stored only on this device. */
internal object OnlineHistory {

    private const val FILE_NAME = "online_history.json"

    private val store = JsonListFile(
        HistoryEntry.serializer(),
        "OnlineHistory",
    )
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val writeMutex = Mutex()
    private var file: File? = null

    private val stateInternal = MutableStateFlow<List<HistoryEntry>>(value = emptyList())
    val state: StateFlow<List<HistoryEntry>> = stateInternal.asStateFlow()

    suspend fun load(context: Context) {
        if (file != null) return
        val target = File(
            context.applicationContext.filesDir,
            FILE_NAME,
        )
        file = target
        stateInternal.value = withContext(Dispatchers.IO) { store.read(target) }
    }

    fun record(item: OnlineItem, service: OnlineService) {
        val entry = HistoryEntry(
            url = item.url,
            title = item.title,
            uploader = item.uploader,
            thumbnailUrl = item.thumbnailUrl,
            durationSeconds = item.durationSeconds,
            isLive = item.isLive,
            serviceName = service.name,
            watchedAt = System.currentTimeMillis(),
        )
        change { it.withRecorded(entry) }
    }

    fun remove(url: String) = change { it.withoutUrl(url) }

    fun clear() = change { emptyList() }

    private fun change(transform: (List<HistoryEntry>) -> List<HistoryEntry>) {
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
