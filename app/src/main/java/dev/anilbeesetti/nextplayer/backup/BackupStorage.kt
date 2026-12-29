package dev.anilbeesetti.nextplayer.backup

import android.content.Context
import android.content.SharedPreferences
import java.io.File

/** Reads and replaces what a backup covers. Only these names are ever written. */
object BackupStorage {

    private val fileNames = listOf(
        "music_playlists.json",
        "online_history.json",
    )
    private val settingNames = listOf(
        "music_settings",
        "equalizer",
        "song_history",
    )

    fun read(context: Context): BackupArchive = BackupArchive(
        files = fileNames
            .map {
                it to File(
                    context.filesDir,
                    it,
                )
            }
            .filter { it.second.exists() }
            .associate { it.first to it.second.readText() },
        settings = settingNames.associateWith { name ->
            preferences(
                context,
                name,
            ).all.mapNotNull { (key, value) -> value?.let { key to it } }.toMap()
        },
    )

    /** Replaces the covered data. The app must restart right after. */
    fun restore(context: Context, archive: BackupArchive) {
        fileNames.forEach { name ->
            val file = File(
                context.filesDir,
                name,
            )
            val content = archive.files[name]
            if (content == null) file.delete() else file.writeText(content)
        }
        settingNames.forEach { name ->
            val editor = preferences(
                context,
                name,
            ).edit().clear()
            archive.settings[name]?.forEach { (key, value) ->
                editor.put(
                    key,
                    value,
                )
            }
            editor.commit()
        }
    }

    private fun preferences(context: Context, name: String): SharedPreferences =
        context.getSharedPreferences(
            name,
            Context.MODE_PRIVATE,
        )

    private fun SharedPreferences.Editor.put(key: String, value: Any) {
        when (value) {
            is Boolean -> putBoolean(
                key,
                value,
            )

            is Int -> putInt(
                key,
                value,
            )

            is Long -> putLong(
                key,
                value,
            )

            is Float -> putFloat(
                key,
                value,
            )

            else -> putString(
                key,
                value.toString(),
            )
        }
    }
}
