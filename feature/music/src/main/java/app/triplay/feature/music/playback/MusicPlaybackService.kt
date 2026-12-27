package app.triplay.feature.music.playback

import android.app.PendingIntent
import android.content.Intent
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.util.UnstableApi
import androidx.media3.datasource.DefaultDataSource
import androidx.media3.datasource.DefaultHttpDataSource
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory
import androidx.media3.session.DefaultMediaNotificationProvider
import androidx.media3.session.MediaSession
import androidx.media3.session.MediaSessionService
import app.triplay.feature.music.R
import app.triplay.feature.music.equalizer.EqualizerEngine
import app.triplay.feature.music.equalizer.EqualizerSettings
import app.triplay.feature.music.settings.MusicSettings
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch

/** Plays music in the background. Kept separate from the video player's own service. */
@OptIn(UnstableApi::class)
class MusicPlaybackService : MediaSessionService() {

    private var mediaSession: MediaSession? = null
    private val equalizer = EqualizerEngine()
    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    override fun onCreate() {
        super.onCreate()
        val httpDataSourceFactory = DefaultHttpDataSource.Factory()
            .setUserAgent(StreamHttp.USER_AGENT)
            .setAllowCrossProtocolRedirects(true)
        val mediaSourceFactory = DefaultMediaSourceFactory(
            DefaultDataSource.Factory(
                this,
                httpDataSourceFactory,
            ),
        )
        val player = ExoPlayer.Builder(this)
            .setMediaSourceFactory(MergedAudioSourceFactory(mediaSourceFactory))
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(C.USAGE_MEDIA)
                    .setContentType(C.AUDIO_CONTENT_TYPE_MUSIC)
                    .build(),
                true,
            )
            .setHandleAudioBecomingNoisy(true)
            .setWakeMode(C.WAKE_MODE_LOCAL)
            .build()

        MusicSettings.initialize(this)
        serviceScope.launch {
            MusicSettings.state.collect { settings ->
                player.setHandleAudioBecomingNoisy(settings.pauseOnHeadsetDisconnect)
                player.skipSilenceEnabled = settings.skipSilence
            }
        }

        player.addListener(PlaybackRecovery(player))
        EqualizerSettings.initialize(this)
        player.addListener(equalizer)
        equalizer.attach(player.audioSessionId)
        serviceScope.launch {
            EqualizerSettings.state.collect(equalizer::apply)
        }
        val sessionBuilder = MediaSession.Builder(
            this,
            OnlineSkipPlayer(player),
        ).setId(SESSION_ID)
        createSessionActivity()?.let(sessionBuilder::setSessionActivity)
        mediaSession = sessionBuilder.build()

        setMediaNotificationProvider(
            DefaultMediaNotificationProvider.Builder(this)
                .setNotificationId(NOTIFICATION_ID)
                .setChannelId(NOTIFICATION_CHANNEL_ID)
                .setChannelName(R.string.music_notification_channel)
                .build(),
        )
    }

    override fun onGetSession(controllerInfo: MediaSession.ControllerInfo): MediaSession? =
        mediaSession

    override fun onTaskRemoved(rootIntent: Intent?) {
        val player = mediaSession?.player
        if (player == null || !player.playWhenReady || player.mediaItemCount == 0) {
            stopSelf()
        }
    }

    override fun onDestroy() {
        serviceScope.cancel()
        equalizer.release()
        mediaSession?.run {
            player.release()
            release()
        }
        mediaSession = null
        super.onDestroy()
    }

    private fun createSessionActivity(): PendingIntent? {
        val launchIntent = packageManager.getLaunchIntentForPackage(packageName) ?: return null
        return PendingIntent.getActivity(
            this,
            0,
            launchIntent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
        )
    }

    private companion object {
        const val SESSION_ID = "triplay_music"
        const val NOTIFICATION_ID = 2001
        const val NOTIFICATION_CHANNEL_ID = "triplay_music"
    }
}
