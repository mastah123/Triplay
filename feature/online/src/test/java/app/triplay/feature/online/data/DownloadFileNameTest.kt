package app.triplay.feature.online.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class DownloadFileNameTest {

    @Test
    fun removesCharactersThatAreNotAllowedInFileNames() {
        val name = buildDownloadFileName(
            title = "AC/DC: Back <In> Black?",
            url = "https://example.com/1",
            extension = "m4a",
        )

        assertFalse(name.any { it in "/:<>?*\"|\\" })
        assertTrue(name.endsWith(".m4a"))
        assertTrue(name.startsWith("AC DC Back In Black"))
    }

    @Test
    fun emptyTitlesFallBackToDownload() {
        val name = buildDownloadFileName(
            title = "///",
            url = "https://example.com/1",
            extension = ".mp4",
        )

        assertTrue(name.startsWith("download ["))
        assertTrue(name.endsWith(".mp4"))
    }

    @Test
    fun differentItemsWithTheSameTitleGetDifferentNames() {
        val first = buildDownloadFileName(
            title = "Song",
            url = "https://example.com/1",
            extension = "m4a",
        )
        val second = buildDownloadFileName(
            title = "Song",
            url = "https://example.com/2",
            extension = "m4a",
        )

        assertFalse(first == second)
    }

    @Test
    fun longTitlesAreShortened() {
        val name = buildDownloadFileName(
            title = "x".repeat(300),
            url = "https://example.com/1",
            extension = "m4a",
        )

        assertTrue(name.length < 130)
    }

    @Test
    fun percentIsUnknownUntilTheSizeIsKnown() {
        assertEquals(
            null,
            DownloadStatus(
                state = DownloadState.RUNNING,
                bytes = 10L,
                totalBytes = -1L,
            ).percent,
        )
        assertEquals(
            50,
            DownloadStatus(
                state = DownloadState.RUNNING,
                bytes = 50L,
                totalBytes = 100L,
            ).percent,
        )
    }
}
