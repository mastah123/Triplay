package app.triplay.feature.online.data

import android.util.Log
import app.triplay.feature.online.model.OnlineItem
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

internal data class HomeUiState(
    val chip: HomeChip = HomeChip.ALL,
    val items: List<OnlineItem> = emptyList(),
    val isLoading: Boolean = false,
    val error: OnlineError? = null,
)

/** Keeps the home feed alive while the user switches tabs. */
internal object HomeFeedController {

    private const val TAG = "HomeFeed"

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var loadJob: Job? = null
    private var isStale = false

    private val stateInternal = MutableStateFlow(value = HomeUiState())
    val state: StateFlow<HomeUiState> = stateInternal.asStateFlow()

    fun loadIfEmpty() {
        val current = stateInternal.value
        if ((current.items.isEmpty() || isStale) && !current.isLoading) refresh()
    }

    /** Makes the next visit load a new random selection. */
    fun markStale() {
        isStale = true
    }

    fun select(chip: HomeChip) {
        if (chip == stateInternal.value.chip) return
        stateInternal.value = HomeUiState(chip = chip)
        refresh()
    }

    fun refresh() {
        isStale = false
        val chip = stateInternal.value.chip
        loadJob?.cancel()
        stateInternal.update {
            it.copy(
                isLoading = true,
                error = null,
            )
        }
        loadJob = scope.launch {
            try {
                val items = HomeFeedSource.load(chip)
                stateInternal.update {
                    it.copy(
                        items = items,
                        isLoading = false,
                    )
                }
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                Log.e(
                    TAG,
                    "Home feed failed",
                    exception,
                )
                stateInternal.update {
                    it.copy(
                        isLoading = false,
                        error = exception.toOnlineError(),
                    )
                }
            }
        }
    }
}
