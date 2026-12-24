package app.triplay.feature.music.history

import android.content.Context
import android.content.SharedPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.json.Json

/** Songs played on this device, newest first. Kept in the app's private storage. */
object SongHistory {

    private const val PREFS_NAME = "song_history"
    private const val KEY_ENTRIES = "entries"
    private const val KEY_ENABLED = "enabled"

    private val serializer = ListSerializer(PlayedEntry.serializer())
    private val stateInternal = MutableStateFlow<List<PlayedEntry>>(value = emptyList())
    val state: StateFlow<List<PlayedEntry>> = stateInternal.asStateFlow()

    private var preferences: SharedPreferences? = null

    @Synchronized
    fun load(context: Context): SharedPreferences {
        preferences?.let { return it }
        val saved = context.applicationContext.getSharedPreferences(
            PREFS_NAME,
            Context.MODE_PRIVATE,
        )
        preferences = saved
        stateInternal.value = saved.getString(
            KEY_ENTRIES,
            null,
        )?.let { text ->
            runCatching {
                Json.decodeFromString(
                    serializer,
                    text,
                )
            }.getOrNull()
        }.orEmpty()
        return saved
    }

    fun record(context: Context, entry: PlayedEntry) {
        val saved = load(context)
        val isEnabled = saved.getBoolean(
            KEY_ENABLED,
            true,
        )
        if (!isEnabled) return
        save(stateInternal.value.withPlayed(entry))
    }

    fun remove(context: Context, key: String) {
        load(context)
        save(stateInternal.value.filterNot { it.key == key })
    }

    fun clear(context: Context) {
        load(context)
        save(emptyList())
    }

    /** Follows the watch history switch. Turning it off also forgets what was stored. */
    fun setEnabled(context: Context, enabled: Boolean) {
        load(context).edit().putBoolean(
            KEY_ENABLED,
            enabled,
        ).apply()
        if (!enabled) save(emptyList())
    }

    private fun save(entries: List<PlayedEntry>) {
        stateInternal.value = entries
        preferences?.edit()?.putString(
            KEY_ENTRIES,
            Json.encodeToString(
                serializer,
                entries,
            ),
        )?.apply()
    }
}
