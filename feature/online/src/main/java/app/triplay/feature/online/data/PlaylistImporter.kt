package app.triplay.feature.online.data

import app.triplay.feature.music.model.SavedTrack
import app.triplay.feature.online.model.OnlineService
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.schabi.newpipe.extractor.InfoItem
import org.schabi.newpipe.extractor.playlist.PlaylistInfo

private const val TRACK_LIMIT = 300
private val YOUTUBE_HOSTS = setOf(
    "youtube.com",
    "m.youtube.com",
    "music.youtube.com",
    "youtu.be",
)

internal data class ImportedPlaylist(val name: String, val tracks: List<SavedTrack>)

/** True for a YouTube or YouTube Music link that names a playlist. */
internal fun isYouTubePlaylistLink(link: String): Boolean {
    val address = link.trim().substringAfter("://")
    val host = address.substringBefore('/').removePrefix("www.")
    return host in YOUTUBE_HOSTS && "list=" in address
}

/** Reads a public playlist, page by page, up to a sensible length. */
internal object PlaylistImporter {

    suspend fun load(link: String): ImportedPlaylist = withContext(Dispatchers.IO) {
        OnlineEngine.ensureInitialized()
        val service = OnlineService.YOUTUBE.streamingService
        val url = link.trim()
        val info = PlaylistInfo.getInfo(
            service,
            url,
        )
        val items = mutableListOf<InfoItem>()
        items.addAll(info.relatedItems)
        var next = info.nextPage
        while (next != null && items.size < TRACK_LIMIT) {
            val page = PlaylistInfo.getMoreItems(
                service,
                url,
                next,
            )
            items.addAll(page.items)
            next = page.nextPage
        }
        val tracks = with(OnlineSearch) { items.toOnlineItems() }.take(TRACK_LIMIT).map {
            SavedTrack(
                url = it.url,
                title = it.title,
                artist = it.uploader,
                artworkUrl = it.thumbnailUrl,
                service = OnlineService.YOUTUBE.name,
            )
        }
        ImportedPlaylist(
            name = info.name,
            tracks = tracks,
        )
    }
}
