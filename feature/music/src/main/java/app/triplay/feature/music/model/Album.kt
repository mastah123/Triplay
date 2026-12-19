package app.triplay.feature.music.model

data class Album(
    val id: Long,
    val title: String,
    val artist: String,
    val songs: List<Song>,
) {
    val artworkUri: String
        get() = songs.first().artworkUri.toString()
}
