package app.triplay.feature.music.playback

private const val MAX_RETRIES = 3
private const val PROGRESS_MS = 10_000L

/** Counts retries of one item. Getting further into it earns a fresh set. */
internal class RetryLimit {

    private var mediaId: String? = null
    private var attempts = 0
    private var failedAt = 0L

    fun allowRetry(id: String, positionMs: Long): Boolean {
        if (id != mediaId || positionMs > failedAt + PROGRESS_MS) attempts = 0
        mediaId = id
        failedAt = positionMs
        if (attempts >= MAX_RETRIES) return false
        attempts++
        return true
    }

    fun reset() {
        mediaId = null
        attempts = 0
    }
}
