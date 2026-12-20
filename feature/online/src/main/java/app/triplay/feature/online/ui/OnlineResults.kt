package app.triplay.feature.online.ui

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import app.triplay.feature.online.R
import app.triplay.feature.online.data.OnlineError
import app.triplay.feature.online.data.OnlineSearchController
import app.triplay.feature.online.data.SearchUiState
import app.triplay.feature.online.model.OnlineItem

@Composable
internal fun OnlineResults(
    state: SearchUiState,
    resolvingUrl: String?,
    onPlayAudio: (OnlineItem) -> Unit,
    onPlayVideo: (OnlineItem) -> Unit,
) {
    when {
        state.isLoading -> Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center,
        ) {
            CircularProgressIndicator()
        }

        state.error != null && state.items.isEmpty() -> StatusMessage(
            messageRes = errorMessage(state.error),
            actionRes = R.string.online_retry,
            onAction = { OnlineSearchController.search(state.query) },
        )

        !state.hasSearched -> StatusMessage(messageRes = R.string.online_start)

        state.items.isEmpty() -> StatusMessage(messageRes = R.string.online_no_results)

        else -> LazyColumn {
            items(
                items = state.items,
                key = { it.url },
            ) { item ->
                OnlineItemRow(
                    item = item,
                    service = state.service,
                    isResolving = resolvingUrl == item.url,
                    onPlayAudio = { onPlayAudio(item) },
                    onPlayVideo = { onPlayVideo(item) },
                )
            }
            if (state.nextPage != null || state.isLoadingMore || state.error != null) {
                item(key = "footer") {
                    ResultsFooter(state = state)
                }
            }
        }
    }
}

@StringRes
private fun errorMessage(error: OnlineError?): Int = when (error) {
    OnlineError.NETWORK -> R.string.online_error_network
    OnlineError.BLOCKED -> R.string.online_error_blocked
    else -> R.string.online_error_unknown
}

@Composable
private fun ResultsFooter(state: SearchUiState) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        if (state.error != null) {
            Text(
                text = stringResource(errorMessage(state.error)),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.error,
            )
        }
        if (state.isLoadingMore) {
            CircularProgressIndicator()
        } else {
            OutlinedButton(onClick = OnlineSearchController::loadMore) {
                Text(
                    text = stringResource(
                        if (state.error !=
                            null
                        ) {
                            R.string.online_retry
                        } else {
                            R.string.online_load_more
                        },
                    ),
                )
            }
        }
    }
}

@Composable
private fun StatusMessage(
    @StringRes messageRes: Int,
    @StringRes actionRes: Int? = null,
    onAction: () -> Unit = {},
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text(
            text = stringResource(messageRes),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
        if (actionRes != null) {
            OutlinedButton(onClick = onAction) {
                Text(text = stringResource(actionRes))
            }
        }
    }
}
