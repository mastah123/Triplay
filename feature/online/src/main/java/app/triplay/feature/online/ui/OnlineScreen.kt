package app.triplay.feature.online.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.triplay.feature.music.playback.MusicController
import app.triplay.feature.music.ui.MiniPlayer
import app.triplay.feature.online.data.OnlineSearchController
import app.triplay.feature.online.model.OnlineItem
import dev.anilbeesetti.nextplayer.core.ui.components.LocalNavigationBottomPadding
import kotlinx.coroutines.launch

@Composable
fun OnlineScreen() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val state by OnlineSearchController.state.collectAsStateWithLifecycle()
    var resolvingUrl by remember { mutableStateOf<String?>(value = null) }

    LaunchedEffect(key1 = Unit) {
        MusicController.connect(context)
    }

    fun play(item: OnlineItem, asVideo: Boolean) {
        if (resolvingUrl != null) return
        scope.launch {
            resolvingUrl = item.url
            try {
                if (asVideo) {
                    playOnlineVideo(
                        context,
                        state.service,
                        item,
                    )
                } else {
                    playOnlineAudio(
                        context,
                        state.service,
                        item,
                    )
                }
            } finally {
                resolvingUrl = null
            }
        }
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
            OnlineSearchBar(
                service = state.service,
                initialQuery = state.query,
                onSearch = OnlineSearchController::search,
                onServiceSelected = OnlineSearchController::selectService,
            )
            Column(modifier = Modifier.weight(weight = 1f)) {
                OnlineResults(
                    state = state,
                    resolvingUrl = resolvingUrl,
                    onPlayAudio = {
                        play(
                            item = it,
                            asVideo = false,
                        )
                    },
                    onPlayVideo = {
                        play(
                            item = it,
                            asVideo = true,
                        )
                    },
                )
            }
            MiniPlayer()
        }
    }
}
