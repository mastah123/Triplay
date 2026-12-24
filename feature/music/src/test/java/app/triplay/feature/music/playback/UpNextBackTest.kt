package app.triplay.feature.music.playback

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class UpNextBackTest {

    @Test
    fun goesBackOnlyWhenThereIsAnEarlierItem() {
        UpNext.hasPrevious = false
        assertFalse(UpNext.back())
        UpNext.hasPrevious = true
        assertTrue(UpNext.back())
        UpNext.hasPrevious = false
    }
}
