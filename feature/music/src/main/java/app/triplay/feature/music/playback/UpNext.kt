package app.triplay.feature.music.playback

import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class UpNextEntry(
    val id: String,
    val title: String,
    val artist: String,
    val artworkUrl: String?,
)

/** The online items waiting to play. The player edits the list and whoever fills it plays it. */
object UpNext {

    private val entriesInternal = MutableStateFlow<List<UpNextEntry>>(value = emptyList())
    val entries: StateFlow<List<UpNextEntry>> = entriesInternal.asStateFlow()

    private val picksInternal = MutableSharedFlow<String>(extraBufferCapacity = 1)
    val picks: SharedFlow<String> = picksInternal.asSharedFlow()

    private val backInternal = MutableSharedFlow<Unit>(extraBufferCapacity = 1)
    val backRequests: SharedFlow<Unit> = backInternal.asSharedFlow()

    /** Set by whoever fills the list: true while there is an earlier item to return to. */
    var hasPrevious = false

    /** Asks for the earlier item. False when there is none. */
    fun back(): Boolean {
        if (hasPrevious) backInternal.tryEmit(Unit)
        return hasPrevious
    }

    fun replace(entries: List<UpNextEntry>) {
        entriesInternal.value = entries
    }

    fun move(from: Int, to: Int) = entriesInternal.update {
        it.moved(
            from = from,
            to = to,
        )
    }

    fun remove(id: String) = entriesInternal.update { list -> list.filterNot { it.id == id } }

    fun pick(id: String) {
        picksInternal.tryEmit(id)
    }

    fun pickFirst() {
        entriesInternal.value.firstOrNull()?.let { pick(it.id) }
    }
}

/** A copy with one element moved, or the same list when either position does not exist. */
internal fun <T> List<T>.moved(from: Int, to: Int): List<T> {
    if (from !in indices || to !in indices) return this
    return toMutableList().apply {
        add(
            to,
            removeAt(from),
        )
    }
}
