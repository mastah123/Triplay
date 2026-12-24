package app.triplay.feature.music.ui

import android.app.PictureInPictureParams
import android.content.pm.PackageManager
import android.os.Build
import android.util.Rational
import androidx.activity.ComponentActivity
import androidx.activity.compose.LocalActivity
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.core.app.PictureInPictureModeChangedInfo
import androidx.core.util.Consumer
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.triplay.feature.music.playback.MusicController

/** Keeps an online video on screen in a small window when the user leaves the app. */
@Composable
fun VideoPictureInPicture() {
    val activity = LocalActivity.current as? ComponentActivity ?: return
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
    if (!activity.packageManager.hasSystemFeature(PackageManager.FEATURE_PICTURE_IN_PICTURE)) return
    val state by MusicController.state.collectAsStateWithLifecycle()
    val isActive by MusicController.inPictureInPicture.collectAsStateWithLifecycle()
    val canEnter = state.isVideo && state.isPlaying

    LaunchedEffect(key1 = canEnter) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            activity.setPictureInPictureParams(
                PictureInPictureParams.Builder()
                    .setAspectRatio(videoRatio())
                    .setAutoEnterEnabled(canEnter)
                    .build(),
            )
        }
    }

    DisposableEffect(key1 = activity) {
        val modeListener = Consumer<PictureInPictureModeChangedInfo> {
            MusicController.setInPictureInPicture(it.isInPictureInPictureMode)
        }
        val leaveListener = Runnable { enterOnLeave(activity) }
        activity.addOnPictureInPictureModeChangedListener(modeListener)
        activity.addOnUserLeaveHintListener(leaveListener)
        onDispose {
            activity.removeOnPictureInPictureModeChangedListener(modeListener)
            activity.removeOnUserLeaveHintListener(leaveListener)
        }
    }

    if (isActive && state.isVideo) {
        VideoSurface(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black),
        )
    }
}

/** Android 12 and newer enter by themselves; older versions need to be asked. */
private fun enterOnLeave(activity: ComponentActivity) {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) return
    val state = MusicController.state.value
    if (!state.isVideo || !state.isPlaying) return
    activity.enterPictureInPictureMode(
        PictureInPictureParams.Builder()
            .setAspectRatio(videoRatio())
            .build(),
    )
}

private fun videoRatio() = Rational(
    16,
    9,
)
