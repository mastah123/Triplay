package dev.anilbeesetti.nextplayer.settings.navigation

import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import dev.anilbeesetti.nextplayer.settings.screens.music.MusicPreferencesScreen
import kotlinx.serialization.Serializable

@Serializable
object MusicPreferencesRoute : NavKey

fun NavBackStack<NavKey>.navigateToMusicPreferences() {
    add(element = MusicPreferencesRoute)
}

fun EntryProviderScope<NavKey>.musicPreferencesEntry(onNavigateUp: () -> Unit) {
    entry<MusicPreferencesRoute> {
        MusicPreferencesScreen(onNavigateUp = onNavigateUp)
    }
}
