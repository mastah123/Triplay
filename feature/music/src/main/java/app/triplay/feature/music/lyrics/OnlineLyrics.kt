package app.triplay.feature.music.lyrics

import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive

private const val SEARCH_URL = "https://lrclib.net/api/search?q="
private const val TIMEOUT_MS = 10_000

/**
 * Looks the song up on LRCLIB, preferring timed lyrics. Null when there is no match; throws when
 * the service cannot be reached.
 */
internal suspend fun fetchLyrics(title: String, artist: String): String? =
    withContext(Dispatchers.IO) {
        val terms = searchTerms(
            title,
            artist,
        )
        val query = URLEncoder.encode(
            terms,
            "UTF-8",
        )
        val connection = URL(SEARCH_URL + query).openConnection() as HttpURLConnection
        connection.connectTimeout = TIMEOUT_MS
        connection.readTimeout = TIMEOUT_MS
        connection.setRequestProperty(
            "User-Agent",
            "Triplay",
        )
        try {
            val body = connection.inputStream.bufferedReader().use { it.readText() }
            val matches = Json.parseToJsonElement(body).jsonArray
            matches.firstNotNullOfOrNull { it.field("syncedLyrics") }
                ?: matches.firstNotNullOfOrNull { it.field("plainLyrics") }
        } finally {
            connection.disconnect()
        }
    }

private fun JsonElement.field(name: String): String? =
    jsonObject[name]?.jsonPrimitive?.contentOrNull?.takeIf { it.isNotBlank() }
