package app.triplay.feature.music.model

data class Artist(
    val name: String,
    val songs: List<Song>,
) {
    val albumCount: Int
        get() = songs.map { it.albumId }.distinct().size
}
