package app.triplay.feature.online.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import app.triplay.feature.online.R
import app.triplay.feature.online.data.DownloadMerger
import app.triplay.feature.online.data.DownloadProgress
import app.triplay.feature.online.data.DownloadState
import app.triplay.feature.online.data.DownloadStatus
import app.triplay.feature.online.data.OnlineDownloads
import app.triplay.feature.online.model.DownloadRecord
import app.triplay.feature.online.model.NO_PART
import kotlinx.coroutines.delay

private const val POLL_INTERVAL_MS = 1000L

@Composable
internal fun DownloadsList(records: List<DownloadRecord>) {
    val context = LocalContext.current
    var recordToRemove by remember { mutableStateOf<DownloadRecord?>(value = null) }
    val statuses by produceState(
        initialValue = emptyMap<Long, DownloadStatus?>(),
        key1 = records,
    ) {
        while (true) {
            DownloadMerger.mergeFinished(context)
            val ids = records.flatMap {
                listOf(
                    it.downloadId,
                    it.audioDownloadId,
                )
            }
            val found = DownloadProgress.query(
                context,
                ids.filter { it != NO_PART },
            )
            value = records.associate {
                it.downloadId to combinedStatus(
                    it,
                    found,
                )
            }
            delay(POLL_INTERVAL_MS)
        }
    }

    if (records.isEmpty()) {
        StatusMessage(messageRes = R.string.online_downloads_empty)
        return
    }

    LazyColumn {
        items(
            items = records,
            key = { it.downloadId },
        ) { record ->
            DownloadRow(
                record = record,
                status = statuses[record.downloadId],
                onRemove = { recordToRemove = record },
            )
        }
    }

    recordToRemove?.let { record ->
        ConfirmDialog(
            title = stringResource(R.string.online_remove_download),
            message = stringResource(R.string.online_remove_download_message),
            confirmLabelRes = R.string.online_remove,
            onConfirm = {
                OnlineDownloads.remove(
                    context,
                    record,
                )
                recordToRemove = null
            },
            onDismiss = { recordToRemove = null },
        )
    }
}

/** One status for a record, whether it is a single file or two parts waiting to be joined. */
private fun combinedStatus(
    record: DownloadRecord,
    found: Map<Long, DownloadStatus>,
): DownloadStatus? {
    val main = found[record.downloadId]
    if (record.audioDownloadId == NO_PART) return main
    val sound = found[record.audioDownloadId]
    val state = when {
        record.mergedUri != null -> DownloadState.DONE

        record.mergeFailed -> DownloadState.FAILED

        main?.state == DownloadState.DONE && sound?.state == DownloadState.DONE ->
            DownloadState.JOINING

        main?.state == DownloadState.DONE -> sound?.state

        else -> main?.state
    } ?: DownloadState.WAITING
    return DownloadStatus(
        state = state,
        bytes = main?.bytes ?: 0L,
        totalBytes = main?.totalBytes ?: 0L,
    )
}

@Composable
private fun DownloadRow(record: DownloadRecord, status: DownloadStatus?, onRemove: () -> Unit) {
    val context = LocalContext.current
    val isDone = status?.state == DownloadState.DONE
    ListItem(
        modifier = Modifier.clickable(enabled = isDone) {
            playDownload(
                context,
                record,
            )
        },
        headlineContent = {
            Text(
                text = record.title,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        },
        supportingContent = {
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "${record.uploader} • ${statusText(status)}",
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (status?.state == DownloadState.RUNNING) {
                    ProgressBar(percent = status?.percent)
                }
            }
        },
        leadingContent = {
            Thumbnail(
                url = record.thumbnailUrl,
                modifier = Modifier.size(
                    width = 96.dp,
                    height = 54.dp,
                ),
            )
        },
        trailingContent = {
            IconButton(onClick = onRemove) {
                Icon(
                    imageVector = Icons.Rounded.Delete,
                    contentDescription = stringResource(R.string.online_remove_download),
                )
            }
        },
        colors = ListItemDefaults.colors(containerColor = Color.Transparent),
    )
}

@Composable
private fun ProgressBar(percent: Int?) {
    val modifier = Modifier
        .fillMaxWidth()
        .padding(top = 4.dp)
    if (percent == null) {
        LinearProgressIndicator(modifier = modifier)
    } else {
        LinearProgressIndicator(
            progress = { percent / PERCENT_SCALE },
            modifier = modifier,
        )
    }
}

@Composable
private fun statusText(status: DownloadStatus?): String = when (status?.state) {
    null, DownloadState.WAITING -> stringResource(R.string.online_status_waiting)

    DownloadState.RUNNING -> status?.percent?.let {
        stringResource(
            R.string.online_status_running,
            it,
        )
    } ?: stringResource(R.string.online_status_running_unknown)

    DownloadState.PAUSED -> stringResource(R.string.online_status_paused)

    DownloadState.DONE -> stringResource(R.string.online_status_done)

    DownloadState.FAILED -> stringResource(R.string.online_status_failed)

    DownloadState.MISSING -> stringResource(R.string.online_status_missing)

    DownloadState.JOINING -> stringResource(R.string.online_status_joining)
}

private const val PERCENT_SCALE = 100f
