package app.triplay.feature.music.data

import app.triplay.feature.music.model.Album
import app.triplay.feature.music.model.Artist
import app.triplay.feature.music.model.Genre
import app.triplay.feature.music.model.Song

sealed interface LibraryState {

    data object Loading : LibraryState

    data object Failed : LibraryState

    data class Ready(
        val songs: List<Song>,
        val albums: List<Album>,
        val artists: List<Artist>,
        val genres: List<Genre> = emptyList(),
    ) : LibraryState
}
