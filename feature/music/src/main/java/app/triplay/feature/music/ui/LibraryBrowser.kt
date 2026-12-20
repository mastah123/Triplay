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
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.triplay.feature.music.R
import app.triplay.feature.music.data.LibraryState
import app.triplay.feature.music.data.MusicPlaylists
import app.triplay.feature.music.data.searchAlbums
import app.triplay.feature.music.data.searchArtists
import app.triplay.feature.music.data.searchSongs

private const val PLAYLISTS_TAB = 3

private val tabTitles = listOf(
    R.string.music_tab_songs,
    R.string.music_tab_albums,
    R.string.music_tab_artists,
    R.string.music_tab_playlists,
)

@Composable
internal fun LibraryBrowser(library: LibraryState.Ready, currentMediaId: String?) {
    val playlists by MusicPlaylists.state.collectAsStateWithLifecycle()
    var selectedTab by rememberSaveable { mutableIntStateOf(value = 0) }
    var selectedAlbumId by rememberSaveable { mutableStateOf<Long?>(value = null) }
    var selectedArtist by rememberSaveable { mutableStateOf<String?>(value = null) }
    var selectedPlaylistId by rememberSaveable { mutableStateOf<Long?>(value = null) }
    var query by rememberSaveable { mutableStateOf(value = "") }
    val songsById = remember(library.songs) { library.songs.associateBy { it.id } }

    val album = library.albums.firstOrNull { it.id == selectedAlbumId }
    val artist = library.artists.firstOrNull { it.name == selectedArtist }
    val playlist = playlists.firstOrNull { it.id == selectedPlaylistId }

    BackHandler(enabled = album != null || artist != null || playlist != null) {
        selectedAlbumId = null
        selectedArtist = null
        selectedPlaylistId = null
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

        playlist != null -> CollectionDetail(
            title = playlist.name,
            subtitle = pluralStringResource(
                R.plurals.music_song_count,
                playlist.songIds.size,
                playlist.songIds.size,
            ),
            songs = playlist.songIds.mapNotNull { songsById[it] },
            currentMediaId = currentMediaId,
            onBack = { selectedPlaylistId = null },
            onRemoveSong = { song ->
                MusicPlaylists.removeSong(
                    playlist.id,
                    song.id,
                )
            },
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
            if (selectedTab != PLAYLISTS_TAB) {
                SearchField(
                    query = query,
                    onQueryChange = { query = it },
                )
            }
            when (selectedTab) {
                0 -> {
                    val songs = searchSongs(
                        library.songs,
                        query,
                    )
                    if (songs.isEmpty()) {
                        CenteredMessage(messageRes = R.string.music_no_results)
                    } else {
                        SongList(
                            songs = songs,
                            currentMediaId = currentMediaId,
                        )
                    }
                }

                1 -> {
                    val albums = searchAlbums(
                        library.albums,
                        query,
                    )
                    if (albums.isEmpty()) {
                        CenteredMessage(messageRes = R.string.music_no_results)
                    } else {
                        AlbumList(
                            albums = albums,
                            onAlbumClick = { selectedAlbumId = it.id },
                        )
                    }
                }

                2 -> {
                    val artists = searchArtists(
                        library.artists,
                        query,
                    )
                    if (artists.isEmpty()) {
                        CenteredMessage(messageRes = R.string.music_no_results)
                    } else {
                        ArtistList(
                            artists = artists,
                            onArtistClick = { selectedArtist = it.name },
                        )
                    }
                }

                else -> PlaylistList(
                    playlists = playlists,
                    onPlaylistClick = { selectedPlaylistId = it.id },
                )
            }
        }
    }
}
