package app.triplay.feature.online

import android.content.Context
import app.triplay.feature.music.history.PlayedEntry
import app.triplay.feature.online.data.OnlineHistory
import app.triplay.feature.online.ui.playOnlineAudio
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/** The online history, for screens outside the Online tab. */
object OnlineRecents {

    val entries: Flow<List<PlayedEntry>> = OnlineHistory.state.map { history ->
        history.map {
            PlayedEntry(
                key = it.url,
                title = it.title,
                subtitle = it.uploader,
                artworkUrl = it.thumbnailUrl,
                playedAt = it.watchedAt,
            )
        }
    }

    suspend fun load(context: Context) = OnlineHistory.load(context)

    suspend fun play(context: Context, url: String) {
        val entry = OnlineHistory.state.value.firstOrNull { it.url == url } ?: return
        playOnlineAudio(
            context = context,
            service = entry.service,
            item = entry.toOnlineItem(),
        )
    }

    fun remove(url: String) = OnlineHistory.remove(url)

    fun clear() = OnlineHistory.clear()
}
