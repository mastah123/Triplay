package app.triplay.feature.music.lyrics

/** One line of lyrics. [timeMs] is null when the lyrics are not timed. */
data class LyricLine(val timeMs: Long?, val text: String)

private val TIME_TAG = Regex("""\[(\d{1,3}):(\d{2})(?:[.:](\d{1,3}))?]""")
private val INFO_TAG = Regex("""^\[[a-zA-Z#]+:.*]$""")
private val BRACKETS = Regex("""\([^)]*\)|\[[^]]*]""")

/** Reads plain text or the timed LRC format. */
internal fun parseLyrics(content: String): List<LyricLine> {
    val lines = content.lines().map { it.trim() }.filterNot { INFO_TAG.matches(it) }
    val timed = lines.flatMap { line ->
        val text = line.replace(
            TIME_TAG,
            "",
        ).trim()
        TIME_TAG.findAll(line).map {
            LyricLine(
                timeMs = toMillis(it),
                text = text,
            )
        }.toList()
    }
    if (timed.isNotEmpty()) return timed.sortedBy { it.timeMs }
    return lines.dropWhile { it.isEmpty() }.map {
        LyricLine(
            timeMs = null,
            text = it,
        )
    }
}

private fun toMillis(tag: MatchResult): Long {
    val (minutes, seconds, fraction) = tag.destructured
    val millis = fraction.padEnd(
        3,
        '0',
    ).toLong()
    return (minutes.toLong() * 60 + seconds.toLong()) * 1000 + millis
}

/** The line being sung at [positionMs], or -1 before the first one. */
internal fun currentLine(lines: List<LyricLine>, positionMs: Long): Int =
    lines.indexOfLast { it.timeMs != null && it.timeMs <= positionMs }

/** What to search for: video titles carry extra notes and often name the artist themselves. */
internal fun searchTerms(title: String, artist: String): String {
    val cleaned = title.replace(
        BRACKETS,
        " ",
    ).substringBefore('|').trim()
    val needsArtist = " - " !in cleaned && !artist.startsWith("Unknown")
    val terms = if (needsArtist) {
        "$artist $cleaned"
    } else {
        cleaned.replace(
            " - ",
            " ",
        )
    }
    return terms.split(' ').filter { it.isNotBlank() }.joinToString(" ")
}
