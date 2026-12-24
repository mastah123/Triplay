package app.triplay.feature.music.model

import android.content.ContentUris
import android.net.Uri
import android.provider.MediaStore

data class Song(
    val id: Long,
    val title: String,
    val artist: String,
    val album: String,
    val albumId: Long,
    val durationMs: Long,
    val trackNumber: Int,
    val dateAddedSeconds: Long = 0L,
    val genre: String = "",
) {
    val uri: Uri
        get() = ContentUris.withAppendedId(
            MediaStore.Audio.Media.EXTERNAL_CONTENT_URI,
            id,
        )

    val artworkUri: Uri
        get() = Uri.parse("content://media/external/audio/albumart/$albumId")
}
