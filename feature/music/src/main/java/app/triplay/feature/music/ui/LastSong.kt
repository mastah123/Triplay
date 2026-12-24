package app.triplay.feature.music.ui

import android.content.Context
import app.triplay.feature.music.R
import app.triplay.feature.music.history.SongHistory
import app.triplay.feature.music.lastplayed.LastPlayed
import app.triplay.feature.music.model.Song
import app.triplay.feature.music.playback.MusicController
import app.triplay.feature.music.util.showMessage

/** Carries on the last song played on this device, from where it stopped when that is known. */
internal fun playLastSong(context: Context, songs: List<Song>) {
    val nowPlaying = MusicController.state.value
    if (nowPlaying.hasMedia && !nowPlaying.isOnline) {
        if (!nowPlaying.isPlaying) MusicController.togglePlayPause()
        return
    }
    LastPlayed.initialize(context)
    SongHistory.load(context)
    val entry = LastPlayed.state.value?.takeIf { !it.isVideo && it.onlineUrl == null }
    val last = songs.firstOrNull { it.id.toString() == entry?.mediaId }
    val song = last ?: SongHistory.state.value.firstNotNullOfOrNull { played ->
        songs.firstOrNull { it.uri.toString() == played.key }
    }
    if (song == null) {
        context.showMessage(R.string.music_nothing_played)
        return
    }
    MusicController.playSongs(
        songs = songs,
        startIndex = songs.indexOf(song),
        startPositionMs = if (last != null) entry?.positionMs ?: 0L else 0L,
    )
}
