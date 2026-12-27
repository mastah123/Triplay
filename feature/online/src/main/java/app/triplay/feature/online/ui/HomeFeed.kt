package app.triplay.feature.online.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.repeatOnLifecycle
import app.triplay.feature.online.R
import app.triplay.feature.online.data.HomeChip
import app.triplay.feature.online.data.HomeFeedController
import app.triplay.feature.online.data.HomeUiState
import app.triplay.feature.online.data.OnlineHistory

/** Recommended and trending songs, filtered by mood or genre chips. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun HomeFeed(handler: OnlineActionHandler) {
    val context = LocalContext.current
    val state by HomeFeedController.state.collectAsStateWithLifecycle()

    val owner = LocalLifecycleOwner.current
    LaunchedEffect(key1 = owner) {
        owner.lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
            OnlineHistory.load(context)
            HomeFeedController.loadIfEmpty()
        }
    }

    HomeChips(selected = state.chip)
    PullToRefreshBox(
        isRefreshing = state.isLoading,
        onRefresh = HomeFeedController::refresh,
        modifier = Modifier.fillMaxSize(),
    ) {
        HomeItems(
            state = state,
            handler = handler,
        )
    }
}

@Composable
private fun HomeChips(selected: HomeChip) {
    LazyRow(
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        items(items = HomeChip.entries) { chip ->
            FilterChip(
                selected = chip == selected,
                onClick = { HomeFeedController.select(chip) },
                label = { Text(text = stringResource(chip.labelRes)) },
            )
        }
    }
}

@Composable
private fun HomeItems(state: HomeUiState, handler: OnlineActionHandler) {
    LazyColumn(modifier = Modifier.fillMaxSize()) {
        if (state.items.isEmpty() && !state.isLoading) {
            item(key = "message") {
                Box(modifier = Modifier.fillParentMaxSize()) {
                    StatusMessage(
                        messageRes = state.error?.let(::errorMessage)
                            ?: R.string.online_no_results,
                        actionRes = R.string.online_retry,
                        onAction = HomeFeedController::refresh,
                    )
                }
            }
        }
        items(
            items = state.items,
            key = { it.url },
        ) { item ->
            OnlineItemRow(
                item = item,
                service = item.service,
                isResolving = handler.resolvingUrl == item.url,
                actions = handler.actionsFor(
                    item,
                    item.service,
                    state.items,
                ),
            )
        }
    }
}
