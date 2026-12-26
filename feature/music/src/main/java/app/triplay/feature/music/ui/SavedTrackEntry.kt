package app.triplay.feature.music.ui

import app.triplay.feature.music.lastplayed.LastPlayedEntry
import app.triplay.feature.music.model.SavedTrack

/** A saved online item in the form the app already knows how to resume, from the start. */
internal fun SavedTrack.toLastPlayedEntry(): LastPlayedEntry = LastPlayedEntry(
    isVideo = false,
    mediaId = url,
    uri = null,
    title = title,
    subtitle = artist,
    artworkUrl = artworkUrl,
    positionMs = 0L,
    onlineUrl = url,
    onlineService = service,
    playedAt = 0L,
)
