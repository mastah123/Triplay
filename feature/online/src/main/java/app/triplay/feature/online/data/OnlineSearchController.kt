package app.triplay.feature.online.data

import android.util.Log
import app.triplay.feature.online.model.OnlineItem
import app.triplay.feature.online.model.OnlineService
import java.io.IOException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.schabi.newpipe.extractor.Page
import org.schabi.newpipe.extractor.exceptions.ReCaptchaException

internal enum class OnlineError { NETWORK, BLOCKED, UNKNOWN }

internal data class SearchUiState(
    val service: OnlineService = OnlineService.YOUTUBE,
    val query: String = "",
    val items: List<OnlineItem> = emptyList(),
    val nextPage: Page? = null,
    val isLoading: Boolean = false,
    val isLoadingMore: Boolean = false,
    val error: OnlineError? = null,
    val hasSearched: Boolean = false,
)

/** Keeps search results alive while the user switches tabs. */
internal object OnlineSearchController {

    private const val TAG = "OnlineSearch"

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private var searchJob: Job? = null

    private val stateInternal = MutableStateFlow(value = SearchUiState())
    val state: StateFlow<SearchUiState> = stateInternal.asStateFlow()

    fun selectService(service: OnlineService) {
        stateInternal.update { it.copy(service = service) }
        val query = stateInternal.value.query
        if (query.isNotEmpty()) search(query)
    }

    fun search(query: String) {
        val trimmed = query.trim()
        if (trimmed.isEmpty()) return
        val service = stateInternal.value.service
        searchJob?.cancel()
        stateInternal.update {
            it.copy(
                query = trimmed,
                items = emptyList(),
                nextPage = null,
                isLoading = true,
                isLoadingMore = false,
                error = null,
                hasSearched = true,
            )
        }
        searchJob = scope.launch {
            try {
                val page = OnlineSearch.search(
                    service,
                    trimmed,
                )
                stateInternal.update {
                    it.copy(
                        items = page.items,
                        nextPage = page.nextPage,
                        isLoading = false,
                    )
                }
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                fail(exception)
            }
        }
    }

    fun loadMore() {
        val current = stateInternal.value
        val page = current.nextPage ?: return
        if (current.isLoading || current.isLoadingMore) return
        stateInternal.update {
            it.copy(
                isLoadingMore = true,
                error = null,
            )
        }
        searchJob = scope.launch {
            try {
                val result = OnlineSearch.loadMore(
                    current.service,
                    current.query,
                    page,
                )
                stateInternal.update {
                    it.copy(
                        items = (it.items + result.items).distinctBy { item -> item.url },
                        nextPage = result.nextPage,
                        isLoadingMore = false,
                    )
                }
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                fail(exception)
            }
        }
    }

    private fun fail(exception: Exception) {
        Log.e(
            TAG,
            "Online request failed",
            exception,
        )
        val error = when (exception) {
            is ReCaptchaException -> OnlineError.BLOCKED
            is IOException -> OnlineError.NETWORK
            else -> OnlineError.UNKNOWN
        }
        stateInternal.update {
            it.copy(
                isLoading = false,
                isLoadingMore = false,
                error = error,
            )
        }
    }
}
