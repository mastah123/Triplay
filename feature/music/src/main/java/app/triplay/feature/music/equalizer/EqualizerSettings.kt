package app.triplay.feature.music.equalizer

import android.content.Context
import android.content.SharedPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/** What the user chose. [levels] has one gain in millibels per band. */
internal data class EqualizerState(
    val enabled: Boolean = false,
    val levels: List<Int> = emptyList(),
)

/** What this device's equalizer offers. */
internal data class EqualizerBands(val frequenciesHz: List<Int>, val range: IntRange)

/** Shared by the player screen, which edits it, and the playback service, which applies it. */
internal object EqualizerSettings {

    private const val PREFS_NAME = "equalizer"
    private const val KEY_ENABLED = "enabled"
    private const val KEY_LEVELS = "levels"

    private var preferences: SharedPreferences? = null

    private val stateInternal = MutableStateFlow(value = EqualizerState())
    val state: StateFlow<EqualizerState> = stateInternal.asStateFlow()

    /** Null until the service has an equalizer, and on devices without one. */
    val bands = MutableStateFlow<EqualizerBands?>(value = null)

    fun initialize(context: Context) {
        if (preferences != null) return
        val saved = context.applicationContext.getSharedPreferences(
            PREFS_NAME,
            Context.MODE_PRIVATE,
        )
        preferences = saved
        stateInternal.value = EqualizerState(
            enabled = saved.getBoolean(
                KEY_ENABLED,
                false,
            ),
            levels = saved.getString(
                KEY_LEVELS,
                null,
            )?.split(',')?.mapNotNull { it.toIntOrNull() }.orEmpty(),
        )
    }

    fun update(state: EqualizerState) {
        stateInternal.value = state
        preferences?.edit()
            ?.putBoolean(
                KEY_ENABLED,
                state.enabled,
            )
            ?.putString(
                KEY_LEVELS,
                state.levels.joinToString(","),
            )
            ?.apply()
    }
}
