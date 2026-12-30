package app.triplay.feature.music.data

import android.content.Context
import app.triplay.feature.music.model.FAVORITES_ID
import app.triplay.feature.music.model.Playlist
import app.triplay.feature.music.model.SavedTrack
import java.io.File
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.flow.updateAndGet
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

/** The user's music playlists. Changes apply immediately and are saved in the background. */
object MusicPlaylists {

    private const val FILE_NAME = "music_playlists.json"

    private val stateInternal = MutableStateFlow<List<Playlist>>(value = emptyList())
    val state: StateFlow<List<Playlist>> = stateInternal.asStateFlow()

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val writeMutex = Mutex()
    private var file: File? = null

    suspend fun load(context: Context) {
        if (file != null) return
        val target = File(
            context.applicationContext.filesDir,
            FILE_NAME,
        )
        file = target
        stateInternal.value = withContext(Dispatchers.IO) { PlaylistStore.read(target) }
    }

    fun create(name: String): Long {
        val updated = stateInternal.updateAndGet { it.withNewPlaylist(name) }
        persist()
        return updated.last().id
    }

    /** A new playlist that already holds [tracks]. */
    fun createWithTracks(name: String, tracks: List<SavedTrack>) {
        val id = create(name)
        change { lists ->
            lists.map { list ->
                if (list.id == id) list.copy(tracks = tracks.distinctBy { it.url }) else list
            }
        }
    }

    fun addSongs(playlistId: Long, songIds: List<Long>) = change { current ->
        val lists = if (playlistId == FAVORITES_ID) current.withFavorites() else current
        songIds.fold(lists) { updated, songId ->
            updated.withSong(
                playlistId,
                songId,
            )
        }
    }

    fun addTrack(playlistId: Long, track: SavedTrack) = change {
        val lists = if (playlistId == FAVORITES_ID) it.withFavorites() else it
        lists.withTrack(
            playlistId,
            track,
        )
    }

    fun removeTrack(playlistId: Long, url: String) = change {
        it.withoutTrack(
            playlistId,
            url,
        )
    }

    fun toggleFavorite(songId: Long) {
        val favorites = state.value.firstOrNull { it.id == FAVORITES_ID }
        if (favorites != null && songId in favorites.songIds) {
            removeSong(
                FAVORITES_ID,
                songId,
            )
        } else {
            change {
                it.withFavorites().withSong(
                    FAVORITES_ID,
                    songId,
                )
            }
        }
    }

    fun toggleFavorite(track: SavedTrack) {
        val favorites = state.value.firstOrNull { it.id == FAVORITES_ID }
        if (favorites != null && favorites.tracks.any { it.url == track.url }) {
            removeTrack(
                FAVORITES_ID,
                track.url,
            )
        } else {
            addTrack(
                FAVORITES_ID,
                track,
            )
        }
    }

    fun delete(playlistId: Long) = change { it.withoutPlaylist(playlistId) }

    fun addSong(playlistId: Long, songId: Long) = change {
        it.withSong(
            playlistId,
            songId,
        )
    }

    fun removeSong(playlistId: Long, songId: Long) = change {
        it.withoutSong(
            playlistId,
            songId,
        )
    }

    private fun change(transform: (List<Playlist>) -> List<Playlist>) {
        stateInternal.update(transform)
        persist()
    }

    private fun persist() {
        val target = file ?: return
        scope.launch {
            writeMutex.withLock {
                PlaylistStore.write(
                    target,
                    stateInternal.value,
                )
            }
        }
    }
}
