package app.triplay.feature.music.lastplayed

import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Test

class LastPlayedEntryTest {

    private val json = Json { ignoreUnknownKeys = true }

    @Test
    fun anOnlineEntrySurvivesSavingAndLoading() {
        val entry = LastPlayedEntry(
            isVideo = false,
            mediaId = "https://stream.example/a",
            uri = "https://stream.example/a",
            title = "Song",
            subtitle = "Artist",
            artworkUrl = "https://img.example/a.jpg",
            positionMs = 42_000L,
            onlineUrl = "https://www.youtube.com/watch?v=abc",
            onlineService = "YOUTUBE",
            playedAt = 1L,
        )

        val text = json.encodeToString(
            LastPlayedEntry.serializer(),
            entry,
        )

        assertEquals(
            entry,
            json.decodeFromString(
                LastPlayedEntry.serializer(),
                text,
            ),
        )
    }

    @Test
    fun unknownFieldsFromNewerVersionsAreIgnored() {
        val text = """
            {"isVideo":true,"mediaId":"m","uri":"content://v/1","title":"Clip","subtitle":"",
            "artworkUrl":null,"positionMs":0,"onlineUrl":null,"onlineService":null,
            "playedAt":5,"somethingNew":1}
        """.trimIndent()

        val entry = json.decodeFromString(
            LastPlayedEntry.serializer(),
            text,
        )

        assertEquals(
            "Clip",
            entry.title,
        )
    }
}
