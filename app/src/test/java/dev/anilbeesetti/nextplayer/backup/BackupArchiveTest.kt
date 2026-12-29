package dev.anilbeesetti.nextplayer.backup

import org.junit.Assert.assertEquals
import org.junit.Test

class BackupArchiveTest {

    @Test
    fun keepsFilesAndSettingTypes() {
        val archive = BackupArchive(
            files = mapOf("a.json" to "[1]"),
            settings = mapOf(
                "s" to mapOf(
                    "flag" to true,
                    "count" to 3,
                    "name" to "x",
                ),
            ),
        )
        assertEquals(
            archive,
            BackupArchive.decode(archive.encode()),
        )
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectsOtherFiles() {
        BackupArchive.decode("{}")
    }
}
