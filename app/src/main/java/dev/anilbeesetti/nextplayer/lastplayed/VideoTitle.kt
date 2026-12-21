package dev.anilbeesetti.nextplayer.lastplayed

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns

/** A readable name for a video address: the file's display name, or its last path part. */
internal fun Context.videoTitleOf(uri: Uri): String {
    if (uri.scheme == "content") {
        val displayName = try {
            contentResolver.query(
                uri,
                arrayOf(OpenableColumns.DISPLAY_NAME),
                null,
                null,
                null,
            )?.use { cursor ->
                if (cursor.moveToFirst()) cursor.getString(0) else null
            }
        } catch (exception: Exception) {
            null
        }
        if (!displayName.isNullOrBlank()) return displayName.substringBeforeLast('.')
    }
    return Uri.decode(uri.lastPathSegment.orEmpty())
        .substringAfterLast('/')
        .substringBeforeLast('.')
        .ifBlank { uri.toString() }
}
