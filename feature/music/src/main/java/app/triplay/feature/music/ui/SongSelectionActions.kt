package app.triplay.feature.music.ui

import android.app.Activity
import android.content.Context
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.IntentSenderRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material3.AlertDialog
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
import app.triplay.feature.music.R
import app.triplay.feature.music.data.MusicLibrary
import app.triplay.feature.music.data.MusicPlaylists
import app.triplay.feature.music.data.copySongs
import app.triplay.feature.music.data.deleteSongs
import app.triplay.feature.music.data.shareSongs
import app.triplay.feature.music.model.FAVORITES_ID
import app.triplay.feature.music.model.Song
import app.triplay.feature.music.playback.MusicController
import app.triplay.feature.music.util.showMessage
import kotlinx.coroutines.launch

/** The bar for the selected songs, with the dialogs and system screens its actions need. */
@Composable
internal fun SongSelectionActions(selected: List<Song>, onDone: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var pending by remember { mutableStateOf<List<Song>>(value = emptyList()) }
    var isMoving by remember { mutableStateOf(value = false) }
    var isAdding by remember { mutableStateOf(value = false) }
    var isConfirming by remember { mutableStateOf(value = false) }

    fun finish(messageRes: Int) {
        context.showMessage(messageRes)
        scope.launch {
            MusicLibrary.refresh(context)
            onDone()
        }
    }

    val deleteRequest = rememberLauncherForActivityResult(
        ActivityResultContracts.StartIntentSenderForResult(),
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) finish(R.string.music_files_done)
    }

    fun delete(songs: List<Song>) {
        if (songs.isEmpty()) return
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            deleteRequest.launch(
                deleteSender(
                    context,
                    songs,
                ),
            )
        } else {
            scope.launch {
                val removed = deleteSongs(
                    context,
                    songs,
                )
                finish(
                    if (removed == songs.size) {
                        R.string.music_files_done
                    } else {
                        R.string.music_files_failed
                    },
                )
            }
        }
    }

    fun transfer(folder: Uri) {
        val songs = pending
        scope.launch {
            val copied = copySongs(
                context = context,
                songs = songs,
                folder = folder,
            )
            if (copied.size < songs.size) context.showMessage(R.string.music_files_failed)
            if (isMoving) {
                delete(copied)
            } else if (copied.size == songs.size) {
                finish(R.string.music_files_done)
            }
        }
    }

    val pickFolder = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocumentTree(),
    ) { folder -> if (folder != null) transfer(folder) }

    SongSelectionBar(
        onAction = { action ->
            pending = selected
            when (action) {
                SongAction.PLAY -> {
                    MusicController.playSongs(
                        songs = selected,
                        startIndex = 0,
                    )
                    onDone()
                }

                SongAction.MOVE, SongAction.COPY -> {
                    isMoving = action == SongAction.MOVE
                    pickFolder.launch(null)
                }

                SongAction.DELETE -> if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                    delete(selected)
                } else {
                    isConfirming = true
                }

                SongAction.PLAYLIST -> isAdding = true

                SongAction.FAVORITE -> {
                    val songIds = selected.map { it.id }
                    scope.launch {
                        MusicPlaylists.load(context)
                        MusicPlaylists.addSongs(
                            FAVORITES_ID,
                            songIds,
                        )
                        onDone()
                    }
                }

                SongAction.QUEUE -> {
                    selected.forEach(MusicController::addToQueue)
                    onDone()
                }

                SongAction.SHARE -> {
                    shareSongs(
                        context,
                        selected,
                    )
                    onDone()
                }
            }
        },
    )

    if (isAdding) {
        LaunchedEffect(key1 = Unit) { MusicPlaylists.load(context) }
        AddSongsDialog(
            songIds = pending.map { it.id },
            onDismiss = {
                isAdding = false
                onDone()
            },
        )
    }
    if (isConfirming) {
        AlertDialog(
            onDismissRequest = { isConfirming = false },
            title = { Text(text = stringResource(R.string.music_delete_files)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        isConfirming = false
                        delete(pending)
                    },
                ) {
                    Text(text = stringResource(R.string.music_action_delete))
                }
            },
            dismissButton = {
                TextButton(onClick = { isConfirming = false }) {
                    Text(text = stringResource(android.R.string.cancel))
                }
            },
        )
    }
}

@androidx.annotation.RequiresApi(Build.VERSION_CODES.R)
private fun deleteSender(context: Context, songs: List<Song>): IntentSenderRequest {
    val request = MediaStore.createDeleteRequest(
        context.contentResolver,
        songs.map { it.uri },
    )
    return IntentSenderRequest.Builder(request.intentSender).build()
}
