package app.triplay.feature.music.ui

import android.content.Context
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import app.triplay.feature.music.lastplayed.LastPlayedEntry
import app.triplay.feature.music.util.hasAudioPermission
import app.triplay.feature.music.util.openAppSettings
import app.triplay.feature.music.util.permissionsToRequest
import kotlinx.coroutines.launch

@Composable
fun MusicScreen(onResumeOnline: suspend (Context, LastPlayedEntry) -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var hasPermission by remember { mutableStateOf(value = context.hasAudioPermission()) }
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions(),
        onResult = { hasPermission = context.hasAudioPermission() },
    )

    LifecycleEventEffect(event = Lifecycle.Event.ON_RESUME) {
        hasPermission = context.hasAudioPermission()
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.surfaceContainer,
    ) {
        if (hasPermission) {
            MusicLibraryContent(
                onResumeOnline = { entry ->
                    scope.launch {
                        onResumeOnline(
                            context,
                            entry,
                        )
                    }
                },
            )
        } else {
            MusicPermissionRequest(
                onGrantClick = { permissionLauncher.launch(permissionsToRequest()) },
                onSettingsClick = { context.openAppSettings() },
            )
        }
    }
}
