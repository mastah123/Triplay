package app.triplay.feature.online.navigation

import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import app.triplay.feature.online.ui.OnlineScreen
import kotlinx.serialization.Serializable

@Serializable
object OnlineRoute : NavKey

fun EntryProviderScope<NavKey>.onlineEntry() {
    entry<OnlineRoute> {
        OnlineScreen()
    }
}
