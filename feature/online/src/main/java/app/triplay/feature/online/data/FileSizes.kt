package app.triplay.feature.online.data

import app.triplay.feature.music.playback.StreamHttp
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withContext

private const val TIMEOUT_MS = 8_000

/** The size of each address that reports one. */
internal suspend fun fetchSizes(urls: List<String>): Map<String, Long> = coroutineScope {
    urls.distinct()
        .map { url -> async { url to fetchSize(url) } }
        .awaitAll()
        .mapNotNull { (url, size) -> size?.let { url to it } }
        .toMap()
}

private suspend fun fetchSize(url: String): Long? = withContext(Dispatchers.IO) {
    try {
        val connection = URL(url).openConnection() as HttpURLConnection
        connection.requestMethod = "HEAD"
        connection.connectTimeout = TIMEOUT_MS
        connection.readTimeout = TIMEOUT_MS
        connection.setRequestProperty(
            "User-Agent",
            StreamHttp.USER_AGENT,
        )
        try {
            connection.contentLengthLong.takeIf { it > 0 }
        } finally {
            connection.disconnect()
        }
    } catch (exception: IOException) {
        null
    }
}
