package dev.anilbeesetti.nextplayer.feature.more.screens.history

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.triplay.feature.music.history.SongHistory
import app.triplay.feature.music.playback.MusicController
import app.triplay.feature.online.OnlineRecents
import dev.anilbeesetti.nextplayer.core.ui.R
import dev.anilbeesetti.nextplayer.core.ui.base.DataState
import dev.anilbeesetti.nextplayer.core.ui.components.NextDialog
import dev.anilbeesetti.nextplayer.core.ui.components.NextTopAppBar
import dev.anilbeesetti.nextplayer.core.ui.components.WatchHistoryConfirmationDialog
import dev.anilbeesetti.nextplayer.core.ui.components.tvFocusRing
import dev.anilbeesetti.nextplayer.core.ui.designsystem.NextIcons
import dev.anilbeesetti.nextplayer.core.ui.extensions.copy
import dev.anilbeesetti.nextplayer.feature.more.components.HistoryEmptyState
import dev.anilbeesetti.nextplayer.feature.more.components.PlayedListItem
import dev.anilbeesetti.nextplayer.feature.videopicker.composables.CenterCircularProgressBar
import dev.anilbeesetti.nextplayer.feature.videopicker.composables.VideoListItem
import dev.anilbeesetti.nextplayer.feature.videopicker.state.rememberSelectionManager
import kotlinx.coroutines.launch

@Composable
fun HistoryScreen(viewModel: HistoryViewModel) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    HistoryScreenContent(
        state = state,
        onAction = viewModel::onAction,
    )
}

@Composable
internal fun HistoryScreenContent(state: HistoryUiState, onAction: (HistoryAction) -> Unit) {
    val selectionManager = rememberSelectionManager()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val songs by SongHistory.state.collectAsStateWithLifecycle()
    val online by OnlineRecents.entries.collectAsStateWithLifecycle(initialValue = emptyList())
    val rows = remember(
        state.history,
        songs,
        online,
    ) {
        mixHistory(
            videos = state.history.result.orEmpty(),
            songs = songs,
            online = online,
        )
    }
    LaunchedEffect(key1 = Unit) {
        SongHistory.load(context)
        OnlineRecents.load(context)
        MusicController.connect(context)
    }
    var showClearConfirmation by rememberSaveable { mutableStateOf(value = false) }
    var enableHistoryConfirmation by rememberSaveable { mutableStateOf<Boolean?>(value = null) }
    var menuExpanded by remember { mutableStateOf(value = false) }

    BackHandler(enabled = selectionManager.isInSelectionMode) {
        selectionManager.exitSelectionMode()
    }

    Scaffold(
        topBar = {
            NextTopAppBar(
                title = if (selectionManager.isInSelectionMode) {
                    stringResource(
                        R.string.m_n_selected,
                        selectionManager.selectionItems.size,
                        state.history.result.orEmpty().size,
                    )
                } else {
                    stringResource(R.string.history)
                },
                navigationIcon = {
                    FilledTonalIconButton(
                        onClick = {
                            if (selectionManager.isInSelectionMode) {
                                selectionManager.exitSelectionMode()
                            } else {
                                onAction(HistoryAction.NavigateUp)
                            }
                        },
                        modifier = Modifier.tvFocusRing(),
                    ) {
                        Icon(
                            imageVector = if (selectionManager.isInSelectionMode) {
                                NextIcons.Close
                            } else {
                                NextIcons.ArrowBack
                            },
                            contentDescription = stringResource(
                                if (selectionManager.isInSelectionMode) {
                                    R.string.cancel
                                } else {
                                    R.string.navigate_up
                                },
                            ),
                        )
                    }
                },
                actions = {
                    if (selectionManager.isInSelectionMode) {
                        TextButton(
                            onClick = {
                                onAction(
                                    HistoryAction.RemoveFromHistory(
                                        uris = selectionManager.selectionItems.map { it.id },
                                    ),
                                )
                                selectionManager.exitSelectionMode()
                            },
                            modifier = Modifier.tvFocusRing(),
                        ) { Text(text = stringResource(R.string.remove_from_history)) }
                    } else {
                        Box {
                            IconButton(
                                onClick = { menuExpanded = true },
                                modifier = Modifier.tvFocusRing(),
                            ) {
                                Icon(
                                    imageVector = NextIcons.MoreVert,
                                    contentDescription = stringResource(R.string.menu),
                                )
                            }
                            DropdownMenu(
                                expanded = menuExpanded,
                                onDismissRequest = { menuExpanded = false },
                            ) {
                                DropdownMenuItem(
                                    text = {
                                        Text(
                                            text = stringResource(
                                                id = if (state.preferences.isHistoryPaused) {
                                                    R.string.turn_on_watch_history
                                                } else {
                                                    R.string.turn_off_watch_history
                                                },
                                            ),
                                        )
                                    },
                                    onClick = {
                                        menuExpanded = false
                                        enableHistoryConfirmation =
                                            state.preferences.isHistoryPaused
                                    },
                                )
                                DropdownMenuItem(
                                    text = { Text(text = stringResource(R.string.clear_history)) },
                                    enabled = rows.isNotEmpty(),
                                    onClick = {
                                        menuExpanded = false
                                        showClearConfirmation = true
                                    },
                                )
                            }
                        }
                    }
                },
            )
        },
        containerColor = MaterialTheme.colorScheme.surfaceContainer,
    ) { scaffoldPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(scaffoldPadding.copy(bottom = 0.dp))
                .clip(
                    shape = RoundedCornerShape(
                        topStart = 24.dp,
                        topEnd = 24.dp,
                    ),
                )
                .background(MaterialTheme.colorScheme.background),
        ) {
            if (state.preferences.isHistoryPaused) {
                HistoryEmptyState(
                    isHistoryOff = true,
                    modifier = Modifier.fillMaxSize().verticalScroll(state = rememberScrollState()),
                )
            } else {
                when (val history = state.history) {
                    is DataState.Loading -> CenterCircularProgressBar()

                    is DataState.Error -> Text(
                        text = history.value.message.orEmpty(),
                        modifier = Modifier.padding(16.dp),
                        color = MaterialTheme.colorScheme.error,
                    )

                    is DataState.Success -> if (rows.isEmpty()) {
                        HistoryEmptyState(
                            isHistoryOff = false,
                            modifier = Modifier.fillMaxSize().verticalScroll(
                                state = rememberScrollState(),
                            ),
                        )
                    } else {
                        LazyColumn(
                            contentPadding = PaddingValues(8.dp),
                            verticalArrangement = Arrangement.spacedBy(2.dp),
                        ) {
                            itemsIndexed(
                                items = rows,
                                key = { _, row -> row.key },
                            ) { index, row ->
                                when (row) {
                                    is HistoryRow.LocalVideo -> {
                                        val video = row.video
                                        VideoListItem(
                                            video = video,
                                            isRecentlyPlayedVideo = false,
                                            preferences = state.preferences,
                                            selected = selectionManager.isVideoSelected(video),
                                            isFirstItem = index == 0,
                                            isLastItem = index == rows.lastIndex,
                                            onClick = {
                                                if (selectionManager.isInSelectionMode) {
                                                    selectionManager.toggleVideoSelection(video)
                                                } else {
                                                    onAction(
                                                        HistoryAction.PlayVideo(video.uriString),
                                                    )
                                                }
                                            },
                                            onLongClick = {
                                                selectionManager.toggleVideoSelection(video)
                                            },
                                        )
                                    }

                                    is HistoryRow.Song -> PlayedListItem(
                                        entry = row.entry,
                                        onClick = {
                                            MusicController.playUri(
                                                uri = row.entry.key,
                                                mediaId = row.entry.key,
                                                title = row.entry.title,
                                                artist = row.entry.subtitle,
                                                artworkUrl = row.entry.artworkUrl,
                                                startPositionMs = 0L,
                                            )
                                        },
                                        onRemove = {
                                            SongHistory.remove(
                                                context = context,
                                                key = row.entry.key,
                                            )
                                        },
                                    )

                                    is HistoryRow.Online -> PlayedListItem(
                                        entry = row.entry,
                                        onClick = {
                                            scope.launch {
                                                OnlineRecents.play(
                                                    context = context,
                                                    url = row.entry.key,
                                                )
                                            }
                                        },
                                        onRemove = { OnlineRecents.remove(row.entry.key) },
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    enableHistoryConfirmation?.let { enableHistory ->
        WatchHistoryConfirmationDialog(
            enableHistory = enableHistory,
            onConfirm = {
                onAction(HistoryAction.SetHistoryEnabled(enabled = enableHistory))
                SongHistory.setEnabled(
                    context = context,
                    enabled = enableHistory,
                )
                if (!enableHistory) OnlineRecents.clear()
                enableHistoryConfirmation = null
            },
            onDismiss = { enableHistoryConfirmation = null },
        )
    }

    if (showClearConfirmation) {
        NextDialog(
            onDismissRequest = { showClearConfirmation = false },
            title = { Text(text = stringResource(R.string.clear_history)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        onAction(HistoryAction.ClearHistory)
                        SongHistory.clear(context)
                        OnlineRecents.clear()
                        showClearConfirmation = false
                    },
                ) { Text(text = stringResource(R.string.clear_all)) }
            },
            dismissButton = {
                TextButton(onClick = { showClearConfirmation = false }) {
                    Text(text = stringResource(R.string.cancel))
                }
            },
            content = { Text(text = stringResource(R.string.clear_history_confirmation)) },
        )
    }
}
