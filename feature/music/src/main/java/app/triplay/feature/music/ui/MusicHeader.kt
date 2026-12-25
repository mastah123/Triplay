package app.triplay.feature.music.ui

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Sort
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import app.triplay.feature.music.R
import app.triplay.feature.music.data.SongSort
import dev.anilbeesetti.nextplayer.core.ui.components.NextTopAppBar

/** The same title bar as the Videos tab, with search and sort. */
@Composable
internal fun MusicHeader(
    sort: SongSort,
    onToggleSearch: () -> Unit,
    onSortChange: (SongSort) -> Unit,
) {
    var showSort by remember { mutableStateOf(value = false) }
    NextTopAppBar(
        title = stringResource(dev.anilbeesetti.nextplayer.core.ui.R.string.app_name),
        fontWeight = FontWeight.Bold,
        actions = {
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
        },
    )
}

private fun sortLabel(sort: SongSort): Int = when (sort) {
    SongSort.TITLE -> R.string.music_sort_title
    SongSort.ARTIST -> R.string.music_sort_artist
    SongSort.NEWEST -> R.string.music_sort_newest
    SongSort.LONGEST -> R.string.music_sort_longest
}
