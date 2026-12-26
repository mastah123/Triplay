package app.triplay.feature.music.lyrics

import android.content.Context
import android.net.Uri
import java.io.File
import java.io.IOException
import java.security.MessageDigest

private const val MAX_CHARS = 100_000

/** Lyrics kept in the app's private storage, one file per song or online page. */
internal object LyricsStore {

    fun read(context: Context, key: String): String? = file(
        context,
        key,
    ).takeIf { it.exists() }?.readText()

    fun write(context: Context, key: String, content: String) {
        file(
            context,
            key,
        ).writeText(content)
    }

    fun remove(context: Context, key: String) {
        file(
            context,
            key,
        ).delete()
    }

    /** Copies a file the user picked. Returns its text, or null if it cannot be read. */
    fun import(context: Context, key: String, source: Uri): String? = try {
        val content = context.contentResolver.openInputStream(source)?.use { stream ->
            stream.bufferedReader().readText().take(MAX_CHARS)
        }
        content?.takeIf { it.isNotBlank() }?.also {
            write(
                context,
                key,
                it,
            )
        }
    } catch (exception: IOException) {
        null
    } catch (exception: SecurityException) {
        null
    }

    private fun file(context: Context, key: String): File {
        val folder = File(
            context.filesDir,
            "lyrics",
        ).apply { mkdirs() }
        val digest = MessageDigest.getInstance("SHA-256").digest(key.toByteArray())
        return File(
            folder,
            digest.joinToString("") { "%02x".format(it) } + ".lrc",
        )
    }
}
