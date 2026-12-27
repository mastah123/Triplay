package app.triplay.feature.music.equalizer

import android.media.audiofx.Equalizer
import android.util.Log
import androidx.media3.common.Player

/** Keeps Android's equalizer attached to the player's audio session. */
internal class EqualizerEngine : Player.Listener {

    private var equalizer: Equalizer? = null

    override fun onAudioSessionIdChanged(audioSessionId: Int) = attach(audioSessionId)

    fun attach(audioSessionId: Int) {
        release()
        if (audioSessionId <= 0) return
        try {
            val created = Equalizer(
                0,
                audioSessionId,
            )
            equalizer = created
            val range = created.bandLevelRange
            EqualizerSettings.bands.value = EqualizerBands(
                frequenciesHz = (0 until created.numberOfBands).map {
                    created.getCenterFreq(it.toShort()) / 1000
                },
                range = range[0].toInt()..range[1].toInt(),
            )
            apply(EqualizerSettings.state.value)
        } catch (exception: RuntimeException) {
            Log.w(
                "EqualizerEngine",
                "No equalizer on this device",
                exception,
            )
        }
    }

    fun apply(state: EqualizerState) {
        val current = equalizer ?: return
        try {
            for (band in 0 until current.numberOfBands) {
                val level = state.levels.getOrElse(band) { 0 }
                current.setBandLevel(
                    band.toShort(),
                    level.toShort(),
                )
            }
            current.enabled = state.enabled
        } catch (exception: RuntimeException) {
            Log.w(
                "EqualizerEngine",
                "Could not apply the equalizer",
                exception,
            )
        }
    }

    fun release() {
        equalizer?.release()
        equalizer = null
    }
}
