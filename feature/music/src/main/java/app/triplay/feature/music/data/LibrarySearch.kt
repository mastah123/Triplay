package app.triplay.feature.music.data

import app.triplay.feature.music.model.Album
import app.triplay.feature.music.model.Artist
import app.triplay.feature.music.model.Song

private fun String.containsText(needle: String): Boolean = lowercase().contains(needle)

private fun normalize(query: String): String = query.trim().lowercase()

internal fun searchSongs(songs: List<Song>, query: String): List<Song> {
    val needle = normalize(query)
    if (needle.isEmpty()) return songs
    return songs.filter {
        it.title.containsText(needle) ||
            it.artist.containsText(needle) ||
            it.album.containsText(needle)
    }
}

internal fun searchAlbums(albums: List<Album>, query: String): List<Album> {
    val needle = normalize(query)
    if (needle.isEmpty()) return albums
    return albums.filter { it.title.containsText(needle) || it.artist.containsText(needle) }
}

internal fun searchArtists(artists: List<Artist>, query: String): List<Artist> {
    val needle = normalize(query)
    if (needle.isEmpty()) return artists
    return artists.filter { it.name.containsText(needle) }
}
