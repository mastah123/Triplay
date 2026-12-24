package app.triplay.feature.music.data

import android.content.Context
import android.net.Uri
import android.provider.MediaStore
import android.util.Log

private const val VOLUME = "external"

/** The genre of each song id. An empty map when the device cannot list genres. */
internal fun loadGenres(context: Context): Map<Long, String> = try {
    val genres = mutableMapOf<Long, String>()
    context.readRows(
        uri = MediaStore.Audio.Genres.EXTERNAL_CONTENT_URI,
        columns = arrayOf(
            MediaStore.Audio.Genres._ID,
            MediaStore.Audio.Genres.NAME,
        ),
    ) { genreId, name ->
        if (!name.isNullOrBlank()) {
            context.readRows(
                uri = MediaStore.Audio.Genres.Members.getContentUri(
                    VOLUME,
                    genreId,
                ),
                columns = arrayOf(MediaStore.Audio.Genres.Members.AUDIO_ID),
            ) { songId, _ -> genres[songId] = name }
        }
    }
    genres
} catch (exception: Exception) {
    Log.w(
        "MediaStoreGenres",
        "Genres could not be read",
        exception,
    )
    emptyMap()
}

/** Calls [onRow] with the number in the first column and the text in the second, if asked for. */
private fun Context.readRows(uri: Uri, columns: Array<String>, onRow: (Long, String?) -> Unit) {
    contentResolver.query(
        uri,
        columns,
        null,
        null,
        null,
    )?.use { cursor ->
        while (cursor.moveToNext()) {
            onRow(
                cursor.getLong(0),
                if (columns.size > 1) cursor.getString(1) else null,
            )
        }
    }
}
