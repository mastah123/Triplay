package app.triplay.feature.music.ui

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Sort
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import app.triplay.feature.music.R
import app.triplay.feature.music.data.SongSort

/** Play-last button on the left, search and sort on the right. */
@Composable
internal fun MusicHeader(
    sort: SongSort,
    onPlayLast: () -> Unit,
    onToggleSearch: () -> Unit,
    onSortChange: (SongSort) -> Unit,
) {
    var showSort by remember { mutableStateOf(value = false) }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(
                horizontal = 16.dp,
                vertical = 8.dp,
            ),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        FilledIconButton(
            onClick = onPlayLast,
            modifier = Modifier.size(56.dp),
        ) {
            Icon(
                imageVector = Icons.Rounded.PlayArrow,
                contentDescription = stringResource(R.string.music_play_last),
                modifier = Modifier.size(32.dp),
            )
        }
        Spacer(modifier = Modifier.weight(weight = 1f))
        IconButton(onClick = onToggleSearch) {
            Icon(
                imageVector = Icons.Rounded.Search,
                contentDescription = stringResource(R.string.music_search),
            )
        }
        IconButton(onClick = { showSort = true }) {
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.Sort,
                contentDescription = stringResource(R.string.music_sort),
            )
            DropdownMenu(
                expanded = showSort,
                onDismissRequest = { showSort = false },
            ) {
                SongSort.entries.forEach { option ->
                    DropdownMenuItem(
                        text = {
                            Text(
                                text = stringResource(sortLabel(option)),
                                color = if (option == sort) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.onSurface
                                },
                            )
                        },
                        onClick = {
                            showSort = false
                            onSortChange(option)
                        },
                    )
                }
            }
        }
    }
}

private fun sortLabel(sort: SongSort): Int = when (sort) {
    SongSort.TITLE -> R.string.music_sort_title
    SongSort.ARTIST -> R.string.music_sort_artist
    SongSort.NEWEST -> R.string.music_sort_newest
    SongSort.LONGEST -> R.string.music_sort_longest
}
