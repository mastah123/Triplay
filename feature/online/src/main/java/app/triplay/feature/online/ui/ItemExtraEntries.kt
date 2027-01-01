package app.triplay.feature.online.ui

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.platform.LocalContext
import app.triplay.feature.music.util.showMessage
import app.triplay.feature.online.R
import app.triplay.feature.online.data.OnlineHistory
import app.triplay.feature.online.model.OnlineItem
import app.triplay.feature.online.model.OnlineService
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

/** Queue, share, browser, channel and watched entries of an online item's menu. */
@Composable
internal fun ItemExtraEntries(
    item: OnlineItem,
    service: OnlineService,
    onClose: () -> Unit,
    onShowChannel: () -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    MenuEntry(
        labelRes = R.string.online_play_next,
        onClick = {
            onClose()
            queue(
                context = context,
                scope = scope,
                service = service,
                item = item,
                isNext = true,
            )
        },
    )
    MenuEntry(
        labelRes = R.string.online_add_queue,
        onClick = {
            onClose()
            queue(
                context = context,
                scope = scope,
                service = service,
                item = item,
                isNext = false,
            )
        },
    )
    MenuEntry(
        labelRes = R.string.online_share,
        onClick = {
            onClose()
            shareLink(
                context,
                item.url,
            )
        },
    )
    MenuEntry(
        labelRes = R.string.online_open_browser,
        onClick = {
            onClose()
            openInBrowser(
                context,
                item.url,
            )
        },
    )
    MenuEntry(
        labelRes = R.string.online_show_channel,
        onClick = {
            onClose()
            onShowChannel()
        },
    )
    MenuEntry(
        labelRes = R.string.online_mark_watched,
        onClick = {
            onClose()
            scope.launch {
                OnlineHistory.load(context)
                OnlineHistory.record(
                    item,
                    service,
                )
                context.showMessage(R.string.online_marked_watched)
            }
        },
    )
}

/** Queues behind the playing online item, or plays right away when there is none. */
private fun queue(
    context: Context,
    scope: CoroutineScope,
    service: OnlineService,
    item: OnlineItem,
    isNext: Boolean,
) {
    val queued = OnlineAutoNext.enqueue(
        item = item.copy(service = service),
        isNext = isNext,
    )
    if (queued) {
        context.showMessage(R.string.online_queued)
    } else {
        scope.launch {
            playOnlineAudio(
                context = context,
                service = service,
                item = item,
            )
        }
    }
}
