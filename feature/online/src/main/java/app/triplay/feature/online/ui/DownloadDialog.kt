package app.triplay.feature.online.ui

import android.content.Context
import android.os.Build
import android.util.Log
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import app.triplay.feature.music.util.showMessage
import app.triplay.feature.online.R
import app.triplay.feature.online.data.DownloadOptions
import app.triplay.feature.online.data.OnlineDownloads
import app.triplay.feature.online.data.StreamResolver
import app.triplay.feature.online.data.buildDownloadFileName
import app.triplay.feature.online.data.fetchSizes
import app.triplay.feature.online.model.OnlineItem
import app.triplay.feature.online.model.OnlineService
import kotlin.coroutines.cancellation.CancellationException

/** File name, kind and quality of a download. [startWithVideo] preselects the video list. */
@Composable
internal fun DownloadDialog(
    item: OnlineItem,
    service: OnlineService,
    startWithVideo: Boolean,
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    var fileName by remember(item.url) { mutableStateOf(value = item.title) }
    var kind by remember(item.url) {
        mutableStateOf(value = if (startWithVideo) DownloadKind.VIDEO else DownloadKind.AUDIO)
    }
    var picked by remember(
        item.url,
        kind,
    ) { mutableIntStateOf(value = 0) }
    val options by produceState<DownloadOptions?>(
        initialValue = null,
        key1 = item.url,
    ) {
        value = loadOptions(
            service = service,
            url = item.url,
        )
    }
    val sizes by produceState(
        initialValue = emptyMap<String, Long>(),
        key1 = options,
    ) {
        val choices = options?.choices.orEmpty()
        value = fetchSizes(
            choices.flatMap {
                listOfNotNull(
                    it.stream.url,
                    it.audio?.url,
                )
            },
        )
    }
    val loaded = options
    val entries = loaded?.let {
        downloadEntries(
            options = it,
            kind = kind,
            sizes = sizes,
        )
    }.orEmpty()
    val entry = entries.getOrNull(picked)

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text = stringResource(R.string.online_download_title)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = fileName,
                    onValueChange = { fileName = it },
                    label = { Text(text = stringResource(R.string.online_download_file_name)) },
                    singleLine = true,
                )
                DownloadKindPicker(
                    selected = kind,
                    onSelect = { kind = it },
                )
                if (loaded == null) {
                    CircularProgressIndicator()
                } else if (entry == null) {
                    Text(text = stringResource(R.string.online_download_unavailable))
                } else {
                    DownloadQualityPicker(
                        entries = entries,
                        selected = entry,
                        onSelect = { picked = it },
                    )
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    if (entry != null) {
                        save(
                            context = context,
                            item = item.copy(title = fileName.ifBlank { item.title }),
                            entry = entry,
                        )
                    }
                    onDismiss()
                },
                enabled = entry != null,
            ) {
                Text(text = stringResource(android.R.string.ok))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(text = stringResource(android.R.string.cancel))
            }
        },
    )
}

private suspend fun loadOptions(service: OnlineService, url: String): DownloadOptions = try {
    StreamResolver.resolveDownloads(
        service = service,
        url = url,
        canJoin = Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q,
    )
} catch (exception: CancellationException) {
    throw exception
} catch (exception: Exception) {
    Log.e(
        "DownloadDialog",
        "Could not list the qualities",
        exception,
    )
    DownloadOptions()
}

private fun save(context: Context, item: OnlineItem, entry: DownloadEntryOption) {
    val caption = entry.caption
    val choice = entry.choice
    val started = if (caption != null) {
        OnlineDownloads.saveCaption(
            context = context,
            fileName = buildDownloadFileName(
                item.title,
                item.url,
                caption.extension,
            ),
            url = caption.url,
        )
    } else if (choice == null) {
        false
    } else if (OnlineDownloads.isTracked(
            item.url,
            choice.isVideo,
        )) {
        context.showMessage(R.string.online_download_exists)
        return
    } else {
        OnlineDownloads.enqueue(
            context = context,
            item = item,
            choice = choice,
        )
    }
    context.showMessage(
        if (started) R.string.online_download_started else R.string.online_download_unavailable,
    )
}
