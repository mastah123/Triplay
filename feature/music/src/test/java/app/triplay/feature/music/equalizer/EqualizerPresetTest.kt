package app.triplay.feature.music.equalizer

import org.junit.Assert.assertEquals
import org.junit.Test

class EqualizerPresetTest {

    private val bands = listOf(
        60,
        1_000,
        14_000,
    )

    @Test
    fun boostsLowBandsWithinTheDeviceRange() {
        val levels = EqualizerPreset.BASS.levels(
            frequenciesHz = bands,
            range = -300..300,
        )
        assertEquals(
            listOf(
                300,
                0,
                0,
            ),
            levels,
        )
    }
}
