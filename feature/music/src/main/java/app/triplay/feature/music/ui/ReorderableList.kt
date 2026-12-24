package app.triplay.feature.music.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import app.triplay.feature.music.R

/** A list whose rows are reordered by long-pressing and dragging them. */
@Composable
internal fun <T> ReorderableList(
    items: List<T>,
    keyOf: (T) -> String,
    onMove: (from: Int, to: Int) -> Unit,
    listState: LazyListState = rememberLazyListState(),
    row: @Composable (index: Int, item: T) -> Unit,
) {
    val scope = rememberCoroutineScope()
    val drag = remember(listState) {
        DragReorderState(
            listState = listState,
            scope = scope,
        )
    }
    val keys by rememberUpdatedState(items.map(keyOf))
    val move by rememberUpdatedState(onMove)
    val byKey = items.associateBy(keyOf)
    val shownKeys = if (drag.draggedKey == null) keys else drag.order.filter { it in byKey }
    val moveUp = stringResource(R.string.music_up_next_move_up)
    val moveDown = stringResource(R.string.music_up_next_move_down)

    fun drop() {
        val (key, to) = drag.finish() ?: return
        val from = keys.indexOf(key)
        if (from >= 0 && to >= 0 && from != to) {
            move(
                from,
                to,
            )
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxWidth()
            .height(320.dp),
        state = listState,
    ) {
        itemsIndexed(
            items = shownKeys,
            key = { _, key -> key },
        ) { index, key ->
            val item = byKey[key] ?: return@itemsIndexed
            val isDragged = key == drag.draggedKey
            val placement = if (isDragged) {
                Modifier
                    .zIndex(1f)
                    .graphicsLayer { translationY = drag.offset }
                    .background(MaterialTheme.colorScheme.surfaceContainerHighest)
            } else {
                Modifier.animateItem()
            }
            Box(
                modifier = placement
                    .pointerInput(key) {
                        detectDragGesturesAfterLongPress(
                            onDragStart = {
                                drag.start(
                                    key = key,
                                    keys = keys,
                                )
                            },
                            onDrag = { change, amount ->
                                change.consume()
                                drag.drag(amount.y)
                            },
                            onDragEnd = { drop() },
                            onDragCancel = { drop() },
                        )
                    }
                    .semantics {
                        customActions = listOf(
                            CustomAccessibilityAction(moveUp) {
                                if (index > 0) {
                                    move(
                                        index,
                                        index - 1,
                                    )
                                }
                                true
                            },
                            CustomAccessibilityAction(moveDown) {
                                if (index < shownKeys.lastIndex) {
                                    move(
                                        index,
                                        index + 1,
                                    )
                                }
                                true
                            },
                        )
                    },
            ) {
                row(
                    index,
                    item,
                )
            }
        }
    }
}
