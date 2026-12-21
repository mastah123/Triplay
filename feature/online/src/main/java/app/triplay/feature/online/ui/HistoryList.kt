package app.triplay.feature.online.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import app.triplay.feature.online.R
import app.triplay.feature.online.data.OnlineHistory
import app.triplay.feature.online.model.HistoryEntry

@Composable
internal fun HistoryList(entries: List<HistoryEntry>, handler: OnlineActionHandler) {
    var showClearDialog by remember { mutableStateOf(value = false) }
    val siblings = remember(entries) { entries.map { it.toOnlineItem() } }

    if (entries.isEmpty()) {
        StatusMessage(messageRes = R.string.online_history_empty)
        return
    }

    LazyColumn {
        item(key = "clear_history") {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp),
                contentAlignment = Alignment.CenterEnd,
            ) {
                TextButton(onClick = { showClearDialog = true }) {
                    Text(text = stringResource(R.string.online_history_clear))
                }
            }
        }
        items(
            items = entries,
            key = { it.url },
        ) { entry ->
            OnlineItemRow(
                item = entry.toOnlineItem(),
                service = entry.service,
                isResolving = handler.resolvingUrl == entry.url,
                actions = handler.actionsFor(
                    item = entry.toOnlineItem(),
                    service = entry.service,
                    siblings = siblings,
                    onRemove = { OnlineHistory.remove(entry.url) },
                ),
            )
        }
    }

    if (showClearDialog) {
        ConfirmDialog(
            title = stringResource(R.string.online_history_clear),
            message = stringResource(R.string.online_history_clear_message),
            confirmLabelRes = R.string.online_clear,
            onConfirm = {
                OnlineHistory.clear()
                showClearDialog = false
            },
            onDismiss = { showClearDialog = false },
        )
    }
}
