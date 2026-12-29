package app.triplay.feature.online.ui

import android.util.Log
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import app.triplay.feature.music.data.MusicPlaylists
import app.triplay.feature.music.util.showMessage
import app.triplay.feature.online.R
import app.triplay.feature.online.data.PlaylistImporter
import app.triplay.feature.online.data.isYouTubePlaylistLink
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.launch

/** Copies a public YouTube playlist into the app's playlists. */
@Composable
internal fun ImportPlaylistDialog(onDismiss: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var link by remember { mutableStateOf(value = "") }
    var isLoading by remember { mutableStateOf(value = false) }
    LaunchedEffect(key1 = Unit) { MusicPlaylists.load(context) }

    fun import() {
        isLoading = true
        scope.launch {
            try {
                val playlist = PlaylistImporter.load(link)
                if (playlist.tracks.isEmpty()) {
                    context.showMessage(R.string.online_import_failed)
                } else {
                    MusicPlaylists.createWithTracks(
                        name = playlist.name,
                        tracks = playlist.tracks,
                    )
                    context.showMessage(R.string.online_import_done)
                    onDismiss()
                }
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                Log.e(
                    "ImportPlaylist",
                    "Could not import a playlist",
                    exception,
                )
                context.showMessage(R.string.online_import_failed)
            }
            isLoading = false
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text = stringResource(R.string.online_import_playlist)) },
        text = {
            Column {
                OutlinedTextField(
                    value = link,
                    onValueChange = { link = it },
                    label = { Text(text = stringResource(R.string.online_import_hint)) },
                    singleLine = true,
                )
                if (isLoading) CircularProgressIndicator()
            }
        },
        confirmButton = {
            TextButton(
                onClick = ::import,
                enabled = !isLoading && isYouTubePlaylistLink(link),
            ) {
                Text(text = stringResource(R.string.online_import))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(text = stringResource(android.R.string.cancel))
            }
        },
    )
}
