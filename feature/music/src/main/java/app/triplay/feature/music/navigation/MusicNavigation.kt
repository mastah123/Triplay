package app.triplay.feature.music.navigation

import android.content.Context
import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import app.triplay.feature.music.lastplayed.LastPlayedEntry
import app.triplay.feature.music.ui.MusicScreen
import kotlinx.serialization.Serializable

@Serializable
object MusicRoute : NavKey

fun EntryProviderScope<NavKey>.musicEntry(
    onResumeOnline: suspend (Context, LastPlayedEntry) -> Unit,
) {
    entry<MusicRoute> {
        MusicScreen(onResumeOnline = onResumeOnline)
    }
}
