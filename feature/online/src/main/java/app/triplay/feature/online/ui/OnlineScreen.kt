package app.triplay.feature.online.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.PrimaryScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.triplay.feature.music.playback.MusicController
import app.triplay.feature.online.data.OnlineDownloads
import app.triplay.feature.online.data.OnlineHistory
import app.triplay.feature.online.data.OnlineSearchController
import app.triplay.feature.online.model.OnlineItem
import app.triplay.feature.online.model.OnlineService
import dev.anilbeesetti.nextplayer.core.ui.components.LocalNavigationBottomPadding
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OnlineScreen(networkContent: @Composable () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val state by OnlineSearchController.state.collectAsStateWithLifecycle()
    val history by OnlineHistory.state.collectAsStateWithLifecycle()
    val downloads by OnlineDownloads.state.collectAsStateWithLifecycle()
    var section by rememberSaveable { mutableStateOf(value = OnlineSection.HOME) }
    var resolvingUrl by remember { mutableStateOf<String?>(value = null) }

    LaunchedEffect(key1 = Unit) {
        MusicController.connect(context)
        OnlineHistory.load(context)
        OnlineDownloads.load(context)
    }

    fun launchResolving(item: OnlineItem, block: suspend () -> Unit) {
        if (resolvingUrl != null) return
        scope.launch {
            resolvingUrl = item.url
            try {
                block()
            } finally {
                resolvingUrl = null
            }
        }
    }

    var downloadRequest by remember {
        mutableStateOf<Triple<OnlineItem, OnlineService, Boolean>?>(value = null)
    }
    LaunchedEffect(key1 = Unit) { OnlineDownloads.load(context) }
    val handler = OnlineActionHandler(
        resolvingUrl = resolvingUrl,
        onPlay = { item, service, asVideo, siblings ->
            launchResolving(item) {
                if (asVideo) {
                    playOnlineVideo(
                        context = context,
                        service = service,
                        item = item,
                        siblings = siblings,
                    )
                } else {
                    playOnlineAudio(
                        context = context,
                        service = service,
                        item = item,
                        siblings = siblings,
                    )
                }
            }
        },
        onDownload = { item, service, asVideo ->
            downloadRequest = Triple(
                item,
                service,
                asVideo,
            )
        },
    )

    downloadRequest?.let { (item, service, asVideo) ->
        DownloadDialog(
            item = item,
            service = service,
            onlyVideo = asVideo,
            onDismiss = { downloadRequest = null },
        )
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.surfaceContainer,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .padding(bottom = LocalNavigationBottomPadding.current),
        ) {
            PrimaryScrollableTabRow(
                selectedTabIndex = section.ordinal,
                edgePadding = 0.dp,
            ) {
                OnlineSection.entries.forEach { entry ->
                    Tab(
                        selected = entry == section,
                        onClick = { section = entry },
                        text = { Text(text = stringResource(entry.titleRes)) },
                    )
                }
            }
            Column(modifier = Modifier.weight(weight = 1f)) {
                when (section) {
                    OnlineSection.HOME -> HomeFeed(handler = handler)

                    OnlineSection.SEARCH -> {
                        OnlineSearchBar(
                            service = state.service,
                            initialQuery = state.query,
                            onSearch = OnlineSearchController::search,
                            onServiceSelected = OnlineSearchController::selectService,
                        )
                        OnlineResults(
                            state = state,
                            handler = handler,
                        )
                    }

                    OnlineSection.HISTORY -> HistoryList(
                        entries = history,
                        handler = handler,
                    )

                    OnlineSection.DOWNLOADS -> DownloadsList(records = downloads)

                    OnlineSection.NETWORK -> CompositionLocalProvider(
                        LocalNavigationBottomPadding provides 0.dp,
                    ) {
                        networkContent()
                    }
                }
            }
        }
    }
}
