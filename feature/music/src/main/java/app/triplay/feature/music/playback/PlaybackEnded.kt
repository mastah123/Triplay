package app.triplay.feature.music.playback

/** A queue played to its end. [onlineUrl] is set when the last item came from the Online tab. */
data class PlaybackEnded(val mediaId: String, val onlineUrl: String?)
