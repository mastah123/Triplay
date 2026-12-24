package app.triplay.feature.online.data

import androidx.annotation.StringRes
import app.triplay.feature.online.R

/** A filter on the home feed. A chip without a [query] shows the personal mix. */
internal enum class HomeChip(@StringRes val labelRes: Int, val query: String?) {
    ALL(
        labelRes = R.string.online_chip_all,
        query = null,
    ),
    POP(
        labelRes = R.string.online_chip_pop,
        query = "pop songs",
    ),
    HIP_HOP(
        labelRes = R.string.online_chip_hip_hop,
        query = "hip hop songs",
    ),
    RNB(
        labelRes = R.string.online_chip_rnb,
        query = "r&b songs",
    ),
    GOSPEL(
        labelRes = R.string.online_chip_gospel,
        query = "gospel songs",
    ),
    AFROBEATS(
        labelRes = R.string.online_chip_afrobeats,
        query = "afrobeats songs",
    ),
    CHILL(
        labelRes = R.string.online_chip_chill,
        query = "chill songs",
    ),
    WORKOUT(
        labelRes = R.string.online_chip_workout,
        query = "workout songs",
    ),
}
