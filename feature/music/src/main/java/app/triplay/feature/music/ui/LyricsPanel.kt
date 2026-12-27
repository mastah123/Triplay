package app.triplay.feature.music.ui

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.triplay.feature.music.R
import app.triplay.feature.music.lyrics.LyricLine
import app.triplay.feature.music.lyrics.LyricsStore
import app.triplay.feature.music.lyrics.currentLine
import app.triplay.feature.music.lyrics.fetchLyrics
import app.triplay.feature.music.lyrics.parseLyrics
import app.triplay.feature.music.playback.NowPlayingState
import app.triplay.feature.music.settings.MusicSettings
import app.triplay.feature.music.util.showMessage
import kotlin.coroutines.cancellation.CancellationException

/** Lyrics from a chosen file or, when switched on, from an online lookup. */
@Composable
internal fun LyricsPanel(state: NowPlayingState) {
    val context = LocalContext.current
    val settings by MusicSettings.state.collectAsStateWithLifecycle()
    val key = state.pageUrl ?: state.mediaId ?: return
    var content by remember(key) {
        mutableStateOf(
            LyricsStore.read(
                context,
                key,
            ),
        )
    }
    var isLoading by remember(key) { mutableStateOf(value = false) }
    var hasFailed by remember(key) { mutableStateOf(value = false) }
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        val imported = LyricsStore.import(
            context,
            key,
            uri,
        )
        if (imported == null) {
            context.showMessage(R.string.music_lyrics_unreadable)
        } else {
            content = imported
        }
    }

    LaunchedEffect(key1 = Unit) { MusicSettings.initialize(context) }
    LaunchedEffect(
        key,
        settings.onlineLyrics,
    ) {
        if (content != null || !settings.onlineLyrics) return@LaunchedEffect
        isLoading = true
        hasFailed = false
        try {
            content = fetchLyrics(
                state.title,
                state.artist,
            )?.also {
                LyricsStore.write(
                    context,
                    key,
                    it,
                )
            }
        } catch (exception: CancellationException) {
            throw exception
        } catch (exception: Exception) {
            hasFailed = true
        } finally {
            isLoading = false
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        val lines = remember(content) { content?.let(::parseLyrics).orEmpty() }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(weight = 1f),
            contentAlignment = Alignment.Center,
        ) {
            when {
                isLoading -> CircularProgressIndicator()

                lines.isNotEmpty() -> LyricLines(
                    lines = lines,
                    state = state,
                )

                hasFailed -> Text(text = stringResource(R.string.music_info_failed))

                else -> Text(text = stringResource(R.string.music_no_lyrics))
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = { picker.launch(arrayOf("*/*")) }) {
                Icon(
                    imageVector = Icons.Rounded.FolderOpen,
                    contentDescription = stringResource(R.string.music_lyrics_choose),
                )
            }
            if (content != null) {
                IconButton(
                    onClick = {
                        LyricsStore.remove(
                            context,
                            key,
                        )
                        content = null
                    },
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Delete,
                        contentDescription = stringResource(R.string.music_lyrics_remove),
                    )
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = stringResource(R.string.music_lyrics_online),
                    style = MaterialTheme.typography.labelLarge,
                    modifier = Modifier.padding(end = 8.dp),
                )
                Switch(
                    checked = settings.onlineLyrics,
                    onCheckedChange = {
                        MusicSettings.setOnlineLyrics(
                            context = context,
                            enabled = it,
                        )
                    },
                )
            }
        }
    }
}

/** Timed lyrics highlight and follow the current line. */
@Composable
private fun LyricLines(lines: List<LyricLine>, state: NowPlayingState) {
    val positionMs by rememberPlaybackPosition(state)
    val current = currentLine(
        lines,
        positionMs,
    )
    val listState = rememberLazyListState()

    LaunchedEffect(key1 = current) {
        if (current >= 0) listState.animateScrollToItem((current - 3).coerceAtLeast(0))
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        state = listState,
    ) {
        itemsIndexed(items = lines) { index, line ->
            Text(
                text = line.text,
                style = MaterialTheme.typography.titleMedium,
                color = if (index == current) {
                    MaterialTheme.colorScheme.primary
                } else {
                    MaterialTheme.colorScheme.onSurface
                },
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 6.dp),
            )
        }
    }
}
