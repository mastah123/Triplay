package app.triplay.feature.online.navigation

import androidx.compose.runtime.Composable
import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import app.triplay.feature.online.ui.OnlineScreen
import kotlinx.serialization.Serializable

@Serializable
object OnlineRoute : NavKey

fun EntryProviderScope<NavKey>.onlineEntry(networkContent: @Composable () -> Unit) {
    entry<OnlineRoute> {
        OnlineScreen(networkContent = networkContent)
    }
}
