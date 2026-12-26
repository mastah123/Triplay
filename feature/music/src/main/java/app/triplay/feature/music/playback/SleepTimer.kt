package app.triplay.feature.music.playback

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/** Pauses playback after a while, or just before the current item ends. */
object SleepTimer {

    private const val MINUTE_MS = 60_000L
    private const val CHECK_MS = 250L
    private const val END_MARGIN_MS = 700L

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var job: Job? = null

    private val activeInternal = MutableStateFlow(value = false)
    val isActive: StateFlow<Boolean> = activeInternal.asStateFlow()

    fun startMinutes(minutes: Int) = start { delay(minutes * MINUTE_MS) }

    fun startEndOfItem() = start {
        val mediaId = MusicController.state.value.mediaId
        while (MusicController.state.value.mediaId == mediaId && !isNearEnd()) {
            delay(CHECK_MS)
        }
    }

    fun cancel() {
        job?.cancel()
        activeInternal.value = false
    }

    private fun isNearEnd(): Boolean {
        val duration = MusicController.state.value.durationMs
        return duration > 0 && duration - MusicController.currentPositionMs() <= END_MARGIN_MS
    }

    private fun start(wait: suspend () -> Unit) {
        cancel()
        activeInternal.value = true
        job = scope.launch {
            wait()
            if (MusicController.state.value.isPlaying) MusicController.togglePlayPause()
            activeInternal.value = false
        }
    }
}
