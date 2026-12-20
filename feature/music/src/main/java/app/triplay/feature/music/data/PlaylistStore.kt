package app.triplay.feature.music.data

import android.util.Log
import app.triplay.feature.music.model.Playlist
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import java.io.File

/** Reads and writes playlists as one JSON file in the app's private storage. */
internal object PlaylistStore {

    private const val TAG = "PlaylistStore"

    private val json = Json { ignoreUnknownKeys = true }

    @Serializable
    private data class PlaylistFile(val playlists: List<Playlist>)

    fun read(file: File): List<Playlist> {
        if (!file.exists()) return emptyList()
        return try {
            json.decodeFromString(
                PlaylistFile.serializer(),
                file.readText(),
            ).playlists
        } catch (exception: Exception) {
            Log.e(
                TAG,
                "Could not read playlists",
                exception,
            )
            emptyList()
        }
    }

    fun write(file: File, playlists: List<Playlist>) {
        try {
            val temporary = File(
                file.parentFile,
                "${file.name}.tmp",
            )
            temporary.writeText(
                json.encodeToString(
                    PlaylistFile.serializer(),
                    PlaylistFile(playlists),
                ),
            )
            if (!temporary.renameTo(file)) {
                file.writeText(temporary.readText())
                temporary.delete()
            }
        } catch (exception: Exception) {
            Log.e(
                TAG,
                "Could not save playlists",
                exception,
            )
        }
    }
}
