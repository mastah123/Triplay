package app.triplay.feature.music.data

import android.content.Context
import android.util.Log
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/** In-memory view of the device's music, rebuilt from MediaStore on [refresh]. */
object MusicLibrary {

    private const val TAG = "MusicLibrary"

    private val stateInternal = MutableStateFlow<LibraryState>(value = LibraryState.Loading)
    val state: StateFlow<LibraryState> = stateInternal.asStateFlow()

    suspend fun refresh(context: Context) {
        val songs = try {
            MediaStoreMusicSource.loadSongs(context.applicationContext)
        } catch (exception: CancellationException) {
            throw exception
        } catch (exception: Exception) {
            Log.e(
                TAG,
                "Failed to load the music library",
                exception,
            )
            stateInternal.value = LibraryState.Failed
            return
        }
        stateInternal.value = LibraryState.Ready(
            songs = songs,
            albums = groupAlbums(songs),
            artists = groupArtists(songs),
            genres = groupGenres(songs),
        )
    }
}
