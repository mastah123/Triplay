package app.triplay.feature.music.settings

import android.content.Context
import android.content.SharedPreferences
import app.triplay.feature.music.data.SongSort
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class MusicSettingsState(
    val pauseOnHeadsetDisconnect: Boolean = true,
    val skipSilence: Boolean = false,
    val autoNextOnline: Boolean = true,
    val preferredVideoHeight: Int = DEFAULT_VIDEO_HEIGHT,
    val songSort: SongSort = SongSort.TITLE,
    val onlineLyrics: Boolean = false,
)

private const val DEFAULT_VIDEO_HEIGHT = 720

/** Settings of the music player, kept in the app's private storage. */
object MusicSettings {

    private const val PREFS_NAME = "music_settings"
    private const val KEY_PAUSE_ON_HEADSET = "pause_on_headset_disconnect"
    private const val KEY_SKIP_SILENCE = "skip_silence"
    private const val KEY_AUTO_NEXT_ONLINE = "auto_next_online"
    private const val KEY_VIDEO_HEIGHT = "preferred_video_height"
    private const val KEY_SONG_SORT = "song_sort"
    private const val KEY_ONLINE_LYRICS = "online_lyrics"

    private val stateInternal = MutableStateFlow(value = MusicSettingsState())
    val state: StateFlow<MusicSettingsState> = stateInternal.asStateFlow()

    private var preferences: SharedPreferences? = null

    @Synchronized
    fun initialize(context: Context) {
        if (preferences != null) return
        val saved = context.applicationContext.getSharedPreferences(
            PREFS_NAME,
            Context.MODE_PRIVATE,
        )
        preferences = saved
        stateInternal.value = MusicSettingsState(
            pauseOnHeadsetDisconnect = saved.getBoolean(
                KEY_PAUSE_ON_HEADSET,
                true,
            ),
            skipSilence = saved.getBoolean(
                KEY_SKIP_SILENCE,
                false,
            ),
            autoNextOnline = saved.getBoolean(
                KEY_AUTO_NEXT_ONLINE,
                true,
            ),
            preferredVideoHeight = saved.getInt(
                KEY_VIDEO_HEIGHT,
                DEFAULT_VIDEO_HEIGHT,
            ),
            songSort = SongSort.entries.firstOrNull {
                it.name == saved.getString(
                    KEY_SONG_SORT,
                    null,
                )
            } ?: SongSort.TITLE,
            onlineLyrics = saved.getBoolean(
                KEY_ONLINE_LYRICS,
                false,
            ),
        )
    }

    fun setPauseOnHeadsetDisconnect(context: Context, enabled: Boolean) {
        update(context) { it.copy(pauseOnHeadsetDisconnect = enabled) }
    }

    fun setSkipSilence(context: Context, enabled: Boolean) {
        update(context) { it.copy(skipSilence = enabled) }
    }

    fun setAutoNextOnline(context: Context, enabled: Boolean) {
        update(context) { it.copy(autoNextOnline = enabled) }
    }

    fun setPreferredVideoHeight(context: Context, height: Int) {
        update(context) { it.copy(preferredVideoHeight = height) }
    }

    fun setSongSort(context: Context, sort: SongSort) {
        update(context) { it.copy(songSort = sort) }
    }

    fun setOnlineLyrics(context: Context, enabled: Boolean) {
        update(context) { it.copy(onlineLyrics = enabled) }
    }

    fun reset(context: Context) {
        update(context) { MusicSettingsState() }
    }

    private fun update(context: Context, transform: (MusicSettingsState) -> MusicSettingsState) {
        initialize(context)
        val updated = transform(stateInternal.value)
        stateInternal.value = updated
        preferences?.edit()
            ?.putBoolean(
                KEY_PAUSE_ON_HEADSET,
                updated.pauseOnHeadsetDisconnect,
            )
            ?.putBoolean(
                KEY_SKIP_SILENCE,
                updated.skipSilence,
            )
            ?.putBoolean(
                KEY_AUTO_NEXT_ONLINE,
                updated.autoNextOnline,
            )
            ?.putInt(
                KEY_VIDEO_HEIGHT,
                updated.preferredVideoHeight,
            )
            ?.putString(
                KEY_SONG_SORT,
                updated.songSort.name,
            )
            ?.putBoolean(
                KEY_ONLINE_LYRICS,
                updated.onlineLyrics,
            )
            ?.apply()
    }
}
