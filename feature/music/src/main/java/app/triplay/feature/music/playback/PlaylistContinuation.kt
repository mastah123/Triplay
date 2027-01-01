package app.triplay.feature.music.playback

import app.triplay.feature.music.model.SavedTrack

/** The rest of a saved playlist, handed to the online player along with the tapped track. */
object PlaylistContinuation {

    private var startUrl: String? = null
    private var rest: List<SavedTrack> = emptyList()

    fun set(startUrl: String, rest: List<SavedTrack>) {
        this.startUrl = startUrl
        this.rest = rest
    }

    /** The tracks that follow [url], once. Empty for anything else. */
    fun take(url: String): List<SavedTrack> {
        val tracks = if (url == startUrl) rest else emptyList()
        startUrl = null
        rest = emptyList()
        return tracks
    }
}
