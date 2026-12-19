package app.triplay.feature.music.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import app.triplay.feature.music.R
import app.triplay.feature.music.data.LibraryState

private val tabTitles = listOf(
    R.string.music_tab_songs,
    R.string.music_tab_albums,
    R.string.music_tab_artists,
)

@Composable
internal fun LibraryBrowser(library: LibraryState.Ready, currentMediaId: String?) {
    var selectedTab by rememberSaveable { mutableIntStateOf(value = 0) }
    var selectedAlbumId by rememberSaveable { mutableStateOf<Long?>(value = null) }
    var selectedArtist by rememberSaveable { mutableStateOf<String?>(value = null) }

    val album = library.albums.firstOrNull { it.id == selectedAlbumId }
    val artist = library.artists.firstOrNull { it.name == selectedArtist }

    BackHandler(enabled = album != null || artist != null) {
        selectedAlbumId = null
        selectedArtist = null
    }

    when {
        album != null -> CollectionDetail(
            title = album.title,
            subtitle = album.artist,
            songs = album.songs,
            currentMediaId = currentMediaId,
            onBack = { selectedAlbumId = null },
        )

        artist != null -> CollectionDetail(
            title = artist.name,
            subtitle = pluralStringResource(
                R.plurals.music_album_count,
                artist.albumCount,
                artist.albumCount,
            ),
            songs = artist.songs,
            currentMediaId = currentMediaId,
            onBack = { selectedArtist = null },
        )

        else -> Column {
            PrimaryTabRow(selectedTabIndex = selectedTab) {
                tabTitles.forEachIndexed { index, titleRes ->
                    Tab(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        text = { Text(text = stringResource(titleRes)) },
                    )
                }
            }
            when (selectedTab) {
                0 -> SongList(
                    songs = library.songs,
                    currentMediaId = currentMediaId,
                )

                1 -> AlbumList(
                    albums = library.albums,
                    onAlbumClick = { selectedAlbumId = it.id },
                )

                else -> ArtistList(
                    artists = library.artists,
                    onArtistClick = { selectedArtist = it.name },
                )
            }
        }
    }
}
