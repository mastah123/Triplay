package app.triplay.feature.online.data

import kotlin.math.abs

private const val MAX_TITLE_LENGTH = 100
private val forbiddenCharacters = Regex("[\\\\/:*?\"<>|\\p{Cntrl}]")

/** A safe, unique file name such as `Song title [1a2b3c].m4a`. */
internal fun buildDownloadFileName(title: String, url: String, extension: String): String {
    val cleanTitle = title
        .replace(
            forbiddenCharacters,
            " ",
        )
        .replace(
            Regex("\\s+"),
            " ",
        )
        .trim()
        .take(MAX_TITLE_LENGTH)
        .trim()
        .ifEmpty { "download" }
    val tag = abs(url.hashCode()).toString(radix = 36)
    val suffix = extension.trim().trimStart('.')
    return if (suffix.isEmpty()) "$cleanTitle [$tag]" else "$cleanTitle [$tag].$suffix"
}
