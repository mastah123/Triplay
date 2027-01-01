package app.triplay.feature.online.ui

import android.util.Log
import androidx.compose.foundation.clickable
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
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import app.triplay.feature.online.R
import app.triplay.feature.online.data.Channel
import app.triplay.feature.online.data.ChannelLoader
import app.triplay.feature.online.model.OnlineService
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.launch

/** A channel's latest uploads. Tapping one plays it. */
@Composable
internal fun ChannelDialog(service: OnlineService, itemUrl: String, onDismiss: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val result by produceState<Result<Channel>?>(
        initialValue = null,
        key1 = itemUrl,
    ) {
        value = try {
            Result.success(
                ChannelLoader.load(
                    service = service,
                    url = itemUrl,
                ),
            )
        } catch (exception: CancellationException) {
            throw exception
        } catch (exception: Exception) {
            Log.e(
                "ChannelDialog",
                "Could not load a channel",
                exception,
            )
            Result.failure(exception)
        }
    }
    val channel = result?.getOrNull()

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(text = channel?.name ?: stringResource(R.string.online_show_channel))
        },
        text = {
            if (result == null) {
                CircularProgressIndicator()
            } else if (channel == null || channel.uploads.isEmpty()) {
                Text(text = stringResource(R.string.online_channel_failed))
            } else {
                LazyColumn(modifier = Modifier.heightIn(max = 400.dp)) {
                    items(items = channel.uploads) { upload ->
                        ListItem(
                            modifier = Modifier.clickable {
                                scope.launch {
                                    playOnlineAudio(
                                        context = context,
                                        service = service,
                                        item = upload,
                                        siblings = channel.uploads,
                                    )
                                    onDismiss()
                                }
                            },
                            headlineContent = { Text(text = upload.title) },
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
