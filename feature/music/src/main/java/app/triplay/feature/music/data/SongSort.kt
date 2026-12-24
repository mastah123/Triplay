package app.triplay.feature.music.data

import app.triplay.feature.music.model.Song

enum class SongSort { TITLE, ARTIST, NEWEST, LONGEST }

internal fun sortSongs(songs: List<Song>, sort: SongSort): List<Song> = when (sort) {
    SongSort.TITLE -> songs.sortedBy { it.title.lowercase() }
    SongSort.ARTIST -> songs.sortedBy { it.artist.lowercase() }
    SongSort.NEWEST -> songs.sortedByDescending { it.dateAddedSeconds }
    SongSort.LONGEST -> songs.sortedByDescending { it.durationMs }
}
