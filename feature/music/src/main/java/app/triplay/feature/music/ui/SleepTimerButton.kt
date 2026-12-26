package app.triplay.feature.music.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.triplay.feature.music.R
import app.triplay.feature.music.playback.SleepTimer

private val TIMER_MINUTES = listOf(
    15,
    30,
    45,
    60,
)

/** Sleep timer choices; the moon is highlighted while a timer runs. */
@Composable
internal fun SleepTimerButton() {
    val isActive by SleepTimer.isActive.collectAsStateWithLifecycle()
    var showMenu by remember { mutableStateOf(value = false) }
    Box {
        IconButton(onClick = { showMenu = true }) {
            Icon(
                imageVector = Icons.Rounded.Bedtime,
                contentDescription = stringResource(R.string.music_sleep_timer),
                tint = if (isActive) {
                    MaterialTheme.colorScheme.primary
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                },
            )
        }
        DropdownMenu(
            expanded = showMenu,
            onDismissRequest = { showMenu = false },
        ) {
            TIMER_MINUTES.forEach { minutes ->
                DropdownMenuItem(
                    text = {
                        Text(
                            text = stringResource(
                                R.string.music_sleep_minutes,
                                minutes,
                            ),
                        )
                    },
                    onClick = {
                        showMenu = false
                        SleepTimer.startMinutes(minutes)
                    },
                )
            }
            DropdownMenuItem(
                text = { Text(text = stringResource(R.string.music_sleep_end)) },
                onClick = {
                    showMenu = false
                    SleepTimer.startEndOfItem()
                },
            )
            if (isActive) {
                DropdownMenuItem(
                    text = { Text(text = stringResource(R.string.music_sleep_off)) },
                    onClick = {
                        showMenu = false
                        SleepTimer.cancel()
                    },
                )
            }
        }
    }
}
