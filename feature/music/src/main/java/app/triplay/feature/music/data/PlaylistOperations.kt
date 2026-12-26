package app.triplay.feature.music.data

import app.triplay.feature.music.model.FAVORITES_ID
import app.triplay.feature.music.model.Playlist
import app.triplay.feature.music.model.SavedTrack

internal fun List<Playlist>.withNewPlaylist(name: String): List<Playlist> {
    val highest = maxOfOrNull { it.id }?.coerceAtLeast(0L) ?: 0L
    val nextId = highest + 1L
    return this + Playlist(
        id = nextId,
        name = name.trim(),
    )
}

internal fun List<Playlist>.withSong(playlistId: Long, songId: Long): List<Playlist> = map {
    if (it.id == playlistId && songId !in it.songIds) {
        it.copy(songIds = it.songIds + songId)
    } else {
        it
    }
}

internal fun List<Playlist>.withoutSong(playlistId: Long, songId: Long): List<Playlist> = map {
    if (it.id == playlistId) it.copy(songIds = it.songIds - songId) else it
}

internal fun List<Playlist>.withoutPlaylist(playlistId: Long): List<Playlist> = filterNot {
    it.id == playlistId
}

/** The list with the favorites playlist first, creating it if needed. */
internal fun List<Playlist>.withFavorites(): List<Playlist> {
    if (any { it.id == FAVORITES_ID }) return this
    val favorites = Playlist(
        id = FAVORITES_ID,
        name = "Favorites",
    )
    return listOf(favorites) + this
}

internal fun List<Playlist>.withTrack(playlistId: Long, track: SavedTrack): List<Playlist> = map {
    if (it.id == playlistId && it.tracks.none { saved -> saved.url == track.url }) {
        it.copy(tracks = it.tracks + track)
    } else {
        it
    }
}

internal fun List<Playlist>.withoutTrack(playlistId: Long, url: String): List<Playlist> = map {
    if (it.id != playlistId) return@map it
    it.copy(tracks = it.tracks.filterNot { saved -> saved.url == url })
}
