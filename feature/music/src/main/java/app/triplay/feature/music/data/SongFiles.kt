package app.triplay.feature.music.data

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.DocumentsContract
import android.provider.OpenableColumns
import android.util.Log
import app.triplay.feature.music.model.Song
import java.io.IOException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private const val TAG = "SongFiles"

/** Copies each song's file into the chosen folder. Returns the songs that were copied whole. */
internal suspend fun copySongs(context: Context, songs: List<Song>, folder: Uri): List<Song> =
    withContext(Dispatchers.IO) {
        val parent = DocumentsContract.buildDocumentUriUsingTree(
            folder,
            DocumentsContract.getTreeDocumentId(folder),
        )
        songs.filter {
            copySong(
                context,
                it,
                parent,
            )
        }
    }

private fun copySong(context: Context, song: Song, parent: Uri): Boolean {
    val resolver = context.contentResolver
    var target: Uri? = null
    return try {
        val created = checkNotNull(
            DocumentsContract.createDocument(
                resolver,
                parent,
                resolver.getType(song.uri) ?: "audio/mpeg",
                fileName(
                    context,
                    song,
                ),
            ),
        )
        target = created
        checkNotNull(resolver.openInputStream(song.uri)).use { input ->
            checkNotNull(resolver.openOutputStream(created)).use { output ->
                input.copyTo(output)
            }
        }
        true
    } catch (exception: IOException) {
        discard(
            context,
            target,
            exception,
        )
    } catch (exception: SecurityException) {
        discard(
            context,
            target,
            exception,
        )
    } catch (exception: IllegalStateException) {
        discard(
            context,
            target,
            exception,
        )
    }
}

/** Removes a half written copy. Always false, so the original is never deleted for it. */
private fun discard(context: Context, target: Uri?, cause: Exception): Boolean {
    Log.w(
        TAG,
        "Could not copy a song",
        cause,
    )
    if (target != null) {
        runCatching {
            DocumentsContract.deleteDocument(
                context.contentResolver,
                target,
            )
        }
    }
    return false
}

private fun fileName(context: Context, song: Song): String {
    val columns = arrayOf(OpenableColumns.DISPLAY_NAME)
    val name = context.contentResolver.query(
        song.uri,
        columns,
        null,
        null,
        null,
    )?.use { cursor -> if (cursor.moveToFirst()) cursor.getString(0) else null }
    return name ?: song.title
}

/** Deletes without a system dialog, for Android 10 and older. Returns how many were removed. */
internal suspend fun deleteSongs(context: Context, songs: List<Song>): Int =
    withContext(Dispatchers.IO) {
        songs.count { song ->
            try {
                context.contentResolver.delete(
                    song.uri,
                    null,
                    null,
                ) > 0
            } catch (exception: SecurityException) {
                Log.w(
                    TAG,
                    "Could not delete a song",
                    exception,
                )
                false
            }
        }
    }

internal fun shareSongs(context: Context, songs: List<Song>) {
    val intent = Intent(Intent.ACTION_SEND_MULTIPLE)
        .setType("audio/*")
        .putParcelableArrayListExtra(
            Intent.EXTRA_STREAM,
            ArrayList(songs.map { it.uri }),
        )
        .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    context.startActivity(
        Intent.createChooser(
            intent,
            null,
        ),
    )
}
