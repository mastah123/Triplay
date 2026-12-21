package dev.anilbeesetti.nextplayer.lastplayed

import android.content.Context
import android.net.Uri
import app.triplay.feature.music.lastplayed.LastPlayedEntry
import app.triplay.feature.music.playback.MusicController
import app.triplay.feature.online.OnlineResume
import dev.anilbeesetti.nextplayer.navigation.startPlayback

/** Starts [entry] again in the player that matches it. */
internal suspend fun resumeLastPlayed(context: Context, entry: LastPlayedEntry) {
    val pageUrl = entry.onlineUrl
    val serviceName = entry.onlineService
    val uri = entry.uri
    when {
        entry.isVideo && pageUrl != null && serviceName != null -> OnlineResume.video(
            context = context,
            serviceName = serviceName,
            pageUrl = pageUrl,
            title = entry.title,
            uploader = entry.subtitle,
            thumbnailUrl = entry.artworkUrl,
        )

        entry.isVideo -> uri?.let { context.startPlayback(uri = Uri.parse(it)) }

        pageUrl != null && serviceName != null -> OnlineResume.audio(
            context = context,
            serviceName = serviceName,
            pageUrl = pageUrl,
            title = entry.title,
            uploader = entry.subtitle,
            thumbnailUrl = entry.artworkUrl,
            positionMs = entry.positionMs,
        )

        else -> uri?.let {
            MusicController.playUri(
                uri = it,
                mediaId = entry.mediaId,
                title = entry.title,
                artist = entry.subtitle,
                artworkUrl = entry.artworkUrl,
                startPositionMs = entry.positionMs,
            )
        }
    }
}
