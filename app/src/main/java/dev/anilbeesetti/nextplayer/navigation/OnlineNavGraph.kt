package dev.anilbeesetti.nextplayer.navigation

import android.content.Context
import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import app.triplay.feature.online.navigation.onlineEntry
import dev.anilbeesetti.nextplayer.feature.network.navigation.NetworkSection
import dev.anilbeesetti.nextplayer.feature.network.navigation.navigateToAddConnection
import dev.anilbeesetti.nextplayer.feature.network.navigation.navigateToNetworkBrowse

fun EntryProviderScope<NavKey>.onlineNavGraph(context: Context, backStack: NavBackStack<NavKey>) {
    onlineEntry(
        networkContent = {
            NetworkSection(
                onAddConnection = { backStack.navigateToAddConnection() },
                onEditConnection = { id -> backStack.navigateToAddConnection(connectionId = id) },
                onOpenConnection = { id -> backStack.navigateToNetworkBrowse(connectionId = id) },
                onOpenStream = { uri -> context.startPlayback(uri = uri) },
            )
        },
    )
}
