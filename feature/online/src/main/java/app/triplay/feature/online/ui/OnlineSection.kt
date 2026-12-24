package app.triplay.feature.online.ui

import androidx.annotation.StringRes
import app.triplay.feature.online.R

internal enum class OnlineSection(@StringRes val titleRes: Int) {
    HOME(R.string.online_tab_home),
    SEARCH(R.string.online_tab_search),
    HISTORY(R.string.online_tab_history),
    DOWNLOADS(R.string.online_tab_downloads),
    NETWORK(R.string.online_tab_network),
}
