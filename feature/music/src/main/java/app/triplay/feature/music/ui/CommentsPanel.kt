package app.triplay.feature.music.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import app.triplay.feature.music.R
import app.triplay.feature.music.playback.CommentCursor
import app.triplay.feature.music.playback.ItemComment
import app.triplay.feature.music.playback.OnlineInfo
import kotlinx.coroutines.launch

/** Comments with more pages and replies on request. */
@Composable
internal fun CommentsPanel(pageUrl: String, serviceName: String) {
    val scope = rememberCoroutineScope()
    fun pagerAt(start: CommentCursor?) = CommentPager(start) { cursor ->
        checkNotNull(OnlineInfo.source).comments(
            pageUrl,
            serviceName,
            cursor,
        )
    }
    val pager = remember(pageUrl) { pagerAt(null) }
    val replies = remember(pageUrl) { mutableStateMapOf<Int, CommentPager>() }

    LaunchedEffect(key1 = pager) { pager.loadNext() }

    LazyColumn(modifier = Modifier.fillMaxSize()) {
        pager.comments.forEachIndexed { index, comment ->
            item { CommentRow(comment) }
            val thread = replies[index]
            val cursor = comment.replies
            if (thread == null && cursor != null) {
                item {
                    TextButton(
                        onClick = {
                            val opened = pagerAt(cursor)
                            replies[index] = opened
                            scope.launch { opened.loadNext() }
                        },
                        modifier = Modifier.padding(start = 32.dp),
                    ) {
                        Text(text = repliesLabel(comment.replyCount))
                    }
                }
            }
            if (thread != null) {
                thread.comments.forEach { reply ->
                    item {
                        CommentRow(
                            comment = reply,
                            modifier = Modifier.padding(start = 32.dp),
                        )
                    }
                }
                pagerStatus(
                    pager = thread,
                    onLoad = { scope.launch { thread.loadNext() } },
                )
            }
        }
        pagerStatus(
            pager = pager,
            onLoad = { scope.launch { pager.loadNext() } },
        )
        if (pager.comments.isEmpty() && !pager.canLoadMore) {
            item {
                Text(
                    text = stringResource(R.string.music_no_comments),
                    modifier = Modifier.padding(24.dp),
                )
            }
        }
    }
}

/** A spinner while loading, otherwise a button when there is more to load or a retry. */
private fun LazyListScope.pagerStatus(pager: CommentPager, onLoad: () -> Unit) {
    if (!pager.isLoading && !pager.hasFailed && !pager.canLoadMore) return
    item {
        Box(
            modifier = Modifier.fillMaxWidth(),
            contentAlignment = Alignment.Center,
        ) {
            if (pager.isLoading) {
                CircularProgressIndicator(modifier = Modifier.padding(16.dp))
            } else {
                TextButton(onClick = onLoad) {
                    val label = if (pager.hasFailed) {
                        R.string.music_info_retry
                    } else {
                        R.string.music_load_more
                    }
                    Text(text = stringResource(label))
                }
            }
        }
    }
}

@Composable
private fun CommentRow(comment: ItemComment, modifier: Modifier = Modifier) {
    ListItem(
        modifier = modifier,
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

/** Some services do not say how many replies there are. */
@Composable
private fun repliesLabel(count: Int): String = if (count > 0) {
    stringResource(
        R.string.music_show_reply_count,
        count,
    )
} else {
    stringResource(R.string.music_show_replies)
}
