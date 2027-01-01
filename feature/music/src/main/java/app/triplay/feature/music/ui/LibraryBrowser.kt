package app.triplay.feature.music.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.PrimaryScrollableTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.triplay.feature.music.R
import app.triplay.feature.music.data.LibraryState
import app.triplay.feature.music.data.MusicPlaylists
import app.triplay.feature.music.data.searchAlbums
import app.triplay.feature.music.data.searchArtists
import app.triplay.feature.music.data.searchSongs
import app.triplay.feature.music.data.sortSongs
import app.triplay.feature.music.lastplayed.LastPlayed
import app.triplay.feature.music.lastplayed.LastPlayedEntry
import app.triplay.feature.music.playback.PlaylistContinuation
import app.triplay.feature.music.settings.MusicSettings

private const val PLAYLISTS_TAB = 4

private val tabTitles = listOf(
    R.string.music_tab_songs,
    R.string.music_tab_albums,
    R.string.music_tab_artists,
    R.string.music_tab_genres,
    R.string.music_tab_playlists,
)

@Composable
internal fun LibraryBrowser(
    library: LibraryState.Ready,
    currentMediaId: String?,
    onResumeOnline: (LastPlayedEntry) -> Unit,
) {
    val playlists by MusicPlaylists.state.collectAsStateWithLifecycle()
    var selectedTab by rememberSaveable { mutableIntStateOf(value = 0) }
    var selectedAlbumId by rememberSaveable { mutableStateOf<Long?>(value = null) }
    var selectedArtist by rememberSaveable { mutableStateOf<String?>(value = null) }
    var selectedPlaylistId by rememberSaveable { mutableStateOf<Long?>(value = null) }
    var query by rememberSaveable { mutableStateOf(value = "") }
    var isSearching by rememberSaveable { mutableStateOf(value = false) }
    var selectedGenre by rememberSaveable { mutableStateOf<String?>(value = null) }
    val context = LocalContext.current
    val settings by MusicSettings.state.collectAsStateWithLifecycle()
    LaunchedEffect(key1 = Unit) {
        MusicSettings.initialize(context)
        LastPlayed.initialize(context)
    }
    val genre = library.genres.firstOrNull { it.name == selectedGenre }
    val songsById = remember(library.songs) { library.songs.associateBy { it.id } }

    val album = library.albums.firstOrNull { it.id == selectedAlbumId }
    val artist = library.artists.firstOrNull { it.name == selectedArtist }
    val playlist = playlists.firstOrNull { it.id == selectedPlaylistId }

    val isDetail = album != null || artist != null || playlist != null || genre != null
    BackHandler(enabled = isDetail) {
        selectedGenre = null
        selectedAlbumId = null
        selectedArtist = null
        selectedPlaylistId = null
    }

    when {
        genre != null -> CollectionDetail(
            title = genre.name,
            subtitle = pluralStringResource(
                R.plurals.music_song_count,
                genre.songs.size,
                genre.songs.size,
            ),
            songs = genre.songs,
            currentMediaId = currentMediaId,
            onBack = { selectedGenre = null },
        )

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
                playlist.size,
                playlist.size,
            ),
            tracks = playlist.tracks,
            onPlayTrack = { track ->
                PlaylistContinuation.set(
                    startUrl = track.url,
                    rest = playlist.tracks.dropWhile { it.url != track.url }.drop(1),
                )
                onResumeOnline(track.toLastPlayedEntry())
            },
            onRemoveTrack = {
                MusicPlaylists.removeTrack(
                    playlist.id,
                    it.url,
                )
            },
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
            MusicHeader(
                sort = settings.songSort,
                onToggleSearch = {
                    isSearching = !isSearching
                    query = ""
                    if (selectedTab == PLAYLISTS_TAB) selectedTab = 0
                },
                onSortChange = {
                    MusicSettings.setSongSort(
                        context = context,
                        sort = it,
                    )
                    selectedTab = 0
                },
            )
            PrimaryScrollableTabRow(
                selectedTabIndex = selectedTab,
                edgePadding = 0.dp,
            ) {
                tabTitles.forEachIndexed { index, titleRes ->
                    Tab(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        text = { Text(text = stringResource(titleRes)) },
                    )
                }
            }
            if (isSearching && selectedTab != PLAYLISTS_TAB) {
                SearchField(
                    query = query,
                    onQueryChange = { query = it },
                )
            }
            when (selectedTab) {
                0 -> SongsTab(
                    songs = sortSongs(
                        searchSongs(
                            library.songs,
                            query,
                        ),
                        settings.songSort,
                    ),
                    currentMediaId = currentMediaId,
                    onPlayLast = {
                        playLastSong(
                            context = context,
                            songs = library.songs,
                            onResumeOnline = onResumeOnline,
                        )
                    },
                )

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

                3 -> GenreList(
                    genres = library.genres.filter {
                        it.name.contains(
                            query.trim(),
                            ignoreCase = true,
                        )
                    },
                    onGenreClick = { selectedGenre = it.name },
                )

                else -> PlaylistList(
                    playlists = playlists,
                    onPlaylistClick = { selectedPlaylistId = it.id },
                )
            }
        }
    }
}
