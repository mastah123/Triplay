package app.triplay.feature.music.navigation

import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import app.triplay.feature.music.ui.MusicScreen
import kotlinx.serialization.Serializable

@Serializable
object MusicRoute : NavKey

fun EntryProviderScope<NavKey>.musicEntry() {
    entry<MusicRoute> {
        MusicScreen()
    }
}
