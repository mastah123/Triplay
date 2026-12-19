package app.triplay.feature.music.data

import app.triplay.feature.music.model.Album
import app.triplay.feature.music.model.Artist
import app.triplay.feature.music.model.Song

internal fun groupAlbums(songs: List<Song>): List<Album> = songs
    .groupBy { it.albumId }
    .map { (albumId, albumSongs) ->
        val ordered = albumSongs.sortedBy { it.trackNumber }
        Album(
            id = albumId,
            title = ordered.first().album,
            artist = ordered.first().artist,
            songs = ordered,
        )
    }
    .sortedBy { it.title.lowercase() }

internal fun groupArtists(songs: List<Song>): List<Artist> = songs
    .groupBy { it.artist }
    .map { (name, artistSongs) ->
        Artist(
            name = name,
            songs = artistSongs,
        )
    }
    .sortedBy { it.name.lowercase() }
