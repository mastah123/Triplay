package app.triplay.feature.music.ui

import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import app.triplay.feature.music.playback.moved
import kotlin.math.abs
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

/** Tracks one row being dragged in a list and the order the rows have while it moves. */
internal class DragReorderState(val listState: LazyListState, private val scope: CoroutineScope) {

    var draggedKey by mutableStateOf<String?>(value = null)
        private set
    var offset by mutableFloatStateOf(value = 0f)
        private set
    var order by mutableStateOf<List<String>>(value = emptyList())
        private set

    fun start(key: String, keys: List<String>) {
        draggedKey = key
        order = keys
        offset = 0f
    }

    fun drag(delta: Float) {
        val key = draggedKey ?: return
        offset += delta
        swapWithNeighbour(key)
        scrollAtEdges(key)
    }

    /** Ends the drag and returns the dragged row with its new position. */
    fun finish(): Pair<String, Int>? {
        val key = draggedKey ?: return null
        draggedKey = null
        offset = 0f
        return key to order.indexOf(key)
    }

    private fun swapWithNeighbour(key: String) {
        val index = order.indexOf(key)
        val target = if (offset > 0) index + 1 else index - 1
        val targetKey = order.getOrNull(target) ?: return
        val neighbour = listState.layoutInfo.visibleItemsInfo.firstOrNull { it.key == targetKey }
            ?: return
        if (abs(offset) <= neighbour.size / 2) return
        offset -= if (offset > 0) neighbour.size else -neighbour.size
        order = order.moved(
            from = index,
            to = target,
        )
        listState.requestScrollToItem(
            index = listState.firstVisibleItemIndex,
            scrollOffset = listState.firstVisibleItemScrollOffset,
        )
    }

    private fun scrollAtEdges(key: String) {
        val layout = listState.layoutInfo
        val row = layout.visibleItemsInfo.firstOrNull { it.key == key } ?: return
        val top = row.offset + offset
        val bottom = top + row.size
        val overshoot = when {
            bottom > layout.viewportEndOffset -> bottom - layout.viewportEndOffset
            top < layout.viewportStartOffset -> top - layout.viewportStartOffset
            else -> return
        }
        scope.launch { offset += listState.scrollBy(overshoot / 4) }
    }
}
