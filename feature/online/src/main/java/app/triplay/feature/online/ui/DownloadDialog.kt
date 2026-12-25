package app.triplay.feature.online.ui

import android.content.Context
import android.os.Build
import android.util.Log
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import app.triplay.feature.music.util.showMessage
import app.triplay.feature.online.R
import app.triplay.feature.online.data.DownloadChoice
import app.triplay.feature.online.data.OnlineDownloads
import app.triplay.feature.online.data.StreamResolver
import app.triplay.feature.online.model.OnlineItem
import app.triplay.feature.online.model.OnlineService
import kotlin.coroutines.cancellation.CancellationException

/** Lets the user pick a resolution or audio format. [onlyVideo] limits the list to one kind. */
@Composable
internal fun DownloadDialog(
    item: OnlineItem,
    service: OnlineService,
    onlyVideo: Boolean?,
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val choices by produceState<List<DownloadChoice>?>(
        initialValue = null,
        key1 = item.url,
    ) {
        value = loadChoices(
            service = service,
            url = item.url,
        ).filter { onlyVideo == null || it.isVideo == onlyVideo }
    }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text = stringResource(R.string.online_download_quality)) },
        text = {
            val loaded = choices
            if (loaded == null) {
                CircularProgressIndicator()
            } else if (loaded.isEmpty()) {
                Text(text = stringResource(R.string.online_download_unavailable))
            } else {
                LazyColumn(modifier = Modifier.heightIn(max = 360.dp)) {
                    items(items = loaded) { choice ->
                        ListItem(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    download(
                                        context = context,
                                        item = item,
                                        choice = choice,
                                    )
                                    onDismiss()
                                },
                            headlineContent = { Text(text = choiceLabel(choice)) },
                            colors = ListItemDefaults.colors(containerColor = Color.Transparent),
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(text = stringResource(android.R.string.cancel))
            }
        },
    )
}

private suspend fun loadChoices(service: OnlineService, url: String): List<DownloadChoice> = try {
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
    emptyList()
}

@Composable
private fun choiceLabel(choice: DownloadChoice): String {
    val format = choice.stream.extension.uppercase()
    return if (choice.isVideo) {
        stringResource(
            R.string.online_download_video_choice,
            choice.stream.height,
            format,
        )
    } else {
        stringResource(
            R.string.online_download_audio_choice,
            format,
            choice.stream.bitrate,
        )
    }
}

private fun download(context: Context, item: OnlineItem, choice: DownloadChoice) {
    val isTracked = OnlineDownloads.isTracked(
        item.url,
        choice.isVideo,
    )
    if (isTracked) {
        context.showMessage(R.string.online_download_exists)
        return
    }
    val started = OnlineDownloads.enqueue(
        context = context,
        item = item,
        choice = choice,
    )
    context.showMessage(
        if (started) R.string.online_download_started else R.string.online_download_unavailable,
    )
}
