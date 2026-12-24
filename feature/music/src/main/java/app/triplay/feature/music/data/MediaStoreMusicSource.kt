package app.triplay.feature.music.data

import android.content.Context
import android.provider.MediaStore
import app.triplay.feature.music.model.Song
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

internal object MediaStoreMusicSource {

    private const val MEDIASTORE_UNKNOWN = "<unknown>"
    private const val UNKNOWN_ARTIST = "Unknown artist"
    private const val UNKNOWN_ALBUM = "Unknown album"
    private const val DISC_TRACK_DIVISOR = 1000

    private val projection = arrayOf(
        MediaStore.Audio.Media._ID,
        MediaStore.Audio.Media.TITLE,
        MediaStore.Audio.Media.ARTIST,
        MediaStore.Audio.Media.ALBUM,
        MediaStore.Audio.Media.ALBUM_ID,
        MediaStore.Audio.Media.DURATION,
        MediaStore.Audio.Media.TRACK,
        MediaStore.Audio.Media.DATE_ADDED,
    )

    suspend fun loadSongs(context: Context): List<Song> = withContext(Dispatchers.IO) {
        val songs = mutableListOf<Song>()
        val genres = loadGenres(context)
        context.contentResolver.query(
            MediaStore.Audio.Media.EXTERNAL_CONTENT_URI,
            projection,
            "${MediaStore.Audio.Media.IS_MUSIC} != 0",
            null,
            "${MediaStore.Audio.Media.TITLE} COLLATE NOCASE ASC",
        )?.use { cursor ->
            val idColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media._ID)
            val titleColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.TITLE)
            val artistColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ARTIST)
            val albumColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ALBUM)
            val albumIdColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ALBUM_ID)
            val durationColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.DURATION)
            val trackColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.TRACK)

            val addedColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.DATE_ADDED)
            while (cursor.moveToNext()) {
                songs += Song(
                    id = cursor.getLong(idColumn),
                    title = cursor.getString(titleColumn).orEmpty(),
                    artist = cursor.getString(artistColumn).orFallback(UNKNOWN_ARTIST),
                    album = cursor.getString(albumColumn).orFallback(UNKNOWN_ALBUM),
                    albumId = cursor.getLong(albumIdColumn),
                    durationMs = cursor.getLong(durationColumn),
                    trackNumber = cursor.getInt(trackColumn) % DISC_TRACK_DIVISOR,
                    dateAddedSeconds = cursor.getLong(addedColumn),
                    genre = genres[cursor.getLong(idColumn)].orEmpty(),
                )
            }
        }
        songs
    }

    private fun String?.orFallback(fallback: String): String =
        if (isNullOrBlank() || this == MEDIASTORE_UNKNOWN) fallback else this
}
