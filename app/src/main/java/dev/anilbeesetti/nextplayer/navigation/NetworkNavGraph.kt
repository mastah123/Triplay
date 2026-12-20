package dev.anilbeesetti.nextplayer.navigation

import android.content.Context
import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import dev.anilbeesetti.nextplayer.feature.network.navigation.addConnectionEntry
import dev.anilbeesetti.nextplayer.feature.network.navigation.navigateToNetworkBrowse
import dev.anilbeesetti.nextplayer.feature.network.navigation.networkBrowseEntry

/** Screens opened from the Network section of the Online tab. */
fun EntryProviderScope<NavKey>.networkNavGraph(context: Context, backStack: NavBackStack<NavKey>) {
    addConnectionEntry(
        onNavigateUp = { backStack.removeLastIfNotRoot() },
    )

    networkBrowseEntry(
        onNavigateUp = { backStack.removeLastIfNotRoot() },
        onPlayVideos = { uris, startUri ->
            context.startPlayback(
                uris = uris,
                startUri = startUri,
            )
        },
        onNavigateToFolder = { id, path ->
            backStack.navigateToNetworkBrowse(
                connectionId = id,
                path = path,
            )
        },
    )
}
