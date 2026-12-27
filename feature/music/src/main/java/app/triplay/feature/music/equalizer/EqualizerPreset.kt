package app.triplay.feature.music.equalizer

private const val BOOST = 600
private const val SOFT_BOOST = 300
private const val VOCAL_BOOST = 400
private const val VOCAL_CUT = -200

/** Ready-made curves. Gains are in millibels, chosen by each band's frequency. */
internal enum class EqualizerPreset {
    FLAT,
    BASS,
    VOCAL,
    TREBLE,
    ;

    fun levels(frequenciesHz: List<Int>, range: IntRange): List<Int> = frequenciesHz.map {
        gain(it).coerceIn(range)
    }

    private fun gain(hz: Int): Int = when (this) {
        FLAT -> 0

        BASS -> if (hz < 150) {
            BOOST
        } else if (hz < 500) {
            SOFT_BOOST
        } else {
            0
        }

        VOCAL -> if (hz < 150) {
            VOCAL_CUT
        } else if (hz in 500..4_000) {
            VOCAL_BOOST
        } else {
            0
        }

        TREBLE -> if (hz > 6_000) {
            BOOST
        } else if (hz > 2_000) {
            SOFT_BOOST
        } else {
            0
        }
    }
}
