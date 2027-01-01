package app.triplay.feature.online.ui

import app.triplay.feature.online.model.OnlineItem
import app.triplay.feature.online.model.OnlineService

/** What the menu of one row can do. [onRemove] is set only where removal makes sense. */
internal data class ItemActions(
    val onPlayAudio: () -> Unit,
    val onPlayVideo: () -> Unit,
    val onDownload: () -> Unit,
    val onRemove: (() -> Unit)? = null,
)

/** Shared play and download handlers for every list in the Online tab. */
internal class OnlineActionHandler(
    val resolvingUrl: String?,
    private val onPlay: (OnlineItem, OnlineService, Boolean, List<OnlineItem>) -> Unit,
    private val onDownload: (OnlineItem, OnlineService, Boolean) -> Unit,
) {
    fun actionsFor(
        item: OnlineItem,
        service: OnlineService,
        siblings: List<OnlineItem>,
        onRemove: (() -> Unit)? = null,
    ) = ItemActions(
        onPlayAudio = {
            onPlay(
                item,
                service,
                false,
                siblings,
            )
        },
        onPlayVideo = {
            onPlay(
                item,
                service,
                true,
                siblings,
            )
        },
        onDownload = {
            onDownload(
                item,
                service,
                false,
            )
        },
        onRemove = onRemove,
    )
}
