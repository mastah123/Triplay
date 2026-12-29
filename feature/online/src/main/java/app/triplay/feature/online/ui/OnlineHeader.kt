package app.triplay.feature.online.ui

import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import app.triplay.feature.online.R
import dev.anilbeesetti.nextplayer.core.ui.components.NextTopAppBar
import dev.anilbeesetti.nextplayer.core.ui.designsystem.NextIcons

private val menuSections = listOf(
    OnlineSection.HISTORY,
    OnlineSection.DOWNLOADS,
    OnlineSection.NETWORK,
)

/** The app title bar on Home; other sections show their name and a way back. */
@Composable
internal fun OnlineHeader(section: OnlineSection, onSelect: (OnlineSection) -> Unit) {
    var showMenu by remember { mutableStateOf(value = false) }
    var isImporting by remember { mutableStateOf(value = false) }
    if (isImporting) ImportPlaylistDialog(onDismiss = { isImporting = false })
    val isHome = section == OnlineSection.HOME
    NextTopAppBar(
        title = if (isHome) {
            stringResource(dev.anilbeesetti.nextplayer.core.ui.R.string.app_name)
        } else {
            stringResource(section.titleRes)
        },
        fontWeight = FontWeight.Bold,
        navigationIcon = {
            if (!isHome) {
                IconButton(onClick = { onSelect(OnlineSection.HOME) }) {
                    Icon(
                        imageVector = NextIcons.ArrowBack,
                        contentDescription = stringResource(R.string.online_back),
                    )
                }
            }
        },
        actions = {
            if (isHome) {
                IconButton(onClick = { onSelect(OnlineSection.SEARCH) }) {
                    Icon(
                        imageVector = NextIcons.Search,
                        contentDescription = stringResource(R.string.online_tab_search),
                    )
                }
                IconButton(onClick = { showMenu = true }) {
                    Icon(
                        imageVector = NextIcons.MoreVert,
                        contentDescription = stringResource(R.string.online_more),
                    )
                    DropdownMenu(
                        expanded = showMenu,
                        onDismissRequest = { showMenu = false },
                    ) {
                        DropdownMenuItem(
                            text = {
                                Text(text = stringResource(R.string.online_import_playlist))
                            },
                            onClick = {
                                showMenu = false
                                isImporting = true
                            },
                        )
                        menuSections.forEach { entry ->
                            DropdownMenuItem(
                                text = { Text(text = stringResource(entry.titleRes)) },
                                onClick = {
                                    showMenu = false
                                    onSelect(entry)
                                },
                            )
                        }
                    }
                }
            }
        },
    )
}
