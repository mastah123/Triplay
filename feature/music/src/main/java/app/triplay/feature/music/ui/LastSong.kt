package app.triplay.feature.music.ui

import android.content.Context
import app.triplay.feature.music.R
import app.triplay.feature.music.history.SongHistory
import app.triplay.feature.music.lastplayed.LastPlayed
import app.triplay.feature.music.lastplayed.LastPlayedEntry
import app.triplay.feature.music.model.Song
import app.triplay.feature.music.playback.MusicController
import app.triplay.feature.music.util.showMessage

/** Carries on whatever was played last, online or on this device, from where it stopped. */
internal fun playLastSong(
    context: Context,
    songs: List<Song>,
    onResumeOnline: (LastPlayedEntry) -> Unit,
) {
    val nowPlaying = MusicController.state.value
    if (nowPlaying.hasMedia) {
        if (!nowPlaying.isPlaying) MusicController.togglePlayPause()
        return
    }
    LastPlayed.initialize(context)
    val latest = LastPlayed.state.value
    if (latest?.onlineUrl != null) {
        onResumeOnline(latest)
        return
    }
    SongHistory.load(context)
    val entry = latest?.takeIf { !it.isVideo }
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
