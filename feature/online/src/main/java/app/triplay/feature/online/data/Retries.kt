package app.triplay.feature.online.data

import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.delay

private const val RETRIES = 3
private const val RETRY_DELAY_MS = 1_000L

/** Runs [block], retrying it three times before letting its failure through. */
internal suspend fun <T> withRetries(block: suspend () -> T): T {
    repeat(RETRIES) {
        try {
            return block()
        } catch (exception: CancellationException) {
            throw exception
        } catch (exception: Exception) {
            delay(RETRY_DELAY_MS)
        }
    }
    return block()
}
