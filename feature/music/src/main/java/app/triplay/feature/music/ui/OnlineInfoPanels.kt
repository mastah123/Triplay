package app.triplay.feature.music.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import app.triplay.feature.music.R
import app.triplay.feature.music.playback.ItemComment
import app.triplay.feature.music.playback.ItemDetails
import app.triplay.feature.music.playback.OnlineInfo
import java.text.NumberFormat

@Composable
internal fun CommentsPanel(pageUrl: String, serviceName: String) {
    Loaded(
        key = pageUrl,
        load = {
            checkNotNull(OnlineInfo.source).comments(
                pageUrl,
                serviceName,
            )
        },
    ) { comments -> CommentList(comments) }
}

@Composable
internal fun DetailsPanel(pageUrl: String, serviceName: String) {
    Loaded(
        key = pageUrl,
        load = {
            checkNotNull(OnlineInfo.source).details(
                pageUrl,
                serviceName,
            )
        },
    ) { details -> DetailsText(details) }
}

/** Shows progress while [load] runs, then its result, or a retry button when it fails. */
@Composable
private fun <T> Loaded(key: String, load: suspend () -> T, content: @Composable (T) -> Unit) {
    var attempt by remember(key) { mutableIntStateOf(value = 0) }
    val result by produceState<Result<T>?>(
        initialValue = null,
        key,
        attempt,
    ) {
        value = null
        value = runCatching { load() }
    }
    val loaded = result
    if (loaded != null && loaded.isSuccess) {
        content(loaded.getOrThrow())
        return
    }
    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        if (loaded == null) {
            CircularProgressIndicator()
        } else {
            Text(text = stringResource(R.string.music_info_failed))
            OutlinedButton(onClick = { attempt++ }) {
                Text(text = stringResource(R.string.music_info_retry))
            }
        }
    }
}

@Composable
private fun CommentList(comments: List<ItemComment>) {
    if (comments.isEmpty()) {
        Text(text = stringResource(R.string.music_no_comments))
        return
    }
    LazyColumn(modifier = Modifier.fillMaxSize()) {
        items(items = comments) { comment ->
            ListItem(
                overlineContent = { Text(text = "${comment.author} • ${comment.date}") },
                headlineContent = {
                    Text(
                        text = comment.text,
                        style = MaterialTheme.typography.bodyMedium,
                    )
                },
                supportingContent = {
                    if (comment.likes > 0) Text(text = likesLabel(comment.likes.toLong()))
                },
                colors = ListItemDefaults.colors(containerColor = Color.Transparent),
            )
        }
    }
}

@Composable
private fun DetailsText(details: ItemDetails) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        if (details.uploaded.isNotEmpty()) {
            Text(
                text = stringResource(
                    R.string.music_published,
                    details.uploaded,
                ),
                style = MaterialTheme.typography.titleSmall,
            )
        }
        if (details.views >= 0) {
            Text(
                text = stringResource(
                    R.string.music_views,
                    NumberFormat.getIntegerInstance().format(details.views),
                ),
            )
        }
        if (details.likes >= 0) Text(text = likesLabel(details.likes))
        SelectionContainer {
            Text(
                text = details.description.ifBlank {
                    stringResource(R.string.music_no_description)
                },
                style = MaterialTheme.typography.bodyMedium,
            )
        }
    }
}

@Composable
private fun likesLabel(likes: Long): String = stringResource(
    R.string.music_likes,
    NumberFormat.getIntegerInstance().format(likes),
)
