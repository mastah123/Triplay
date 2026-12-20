package app.triplay.feature.music.data

import app.triplay.feature.music.model.Playlist

internal fun List<Playlist>.withNewPlaylist(name: String): List<Playlist> {
    val nextId = (maxOfOrNull { it.id } ?: 0L) + 1L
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

internal fun List<Playlist>.withoutPlaylist(playlistId: Long): List<Playlist> {
    return filterNot { it.id == playlistId }
}
