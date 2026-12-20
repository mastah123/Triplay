package app.triplay.feature.music.util

import android.content.Context
import android.widget.Toast
import androidx.annotation.StringRes

internal fun Context.showMessage(@StringRes messageRes: Int, vararg formatArgs: Any) {
    Toast.makeText(
        this,
        getString(
            messageRes,
            *formatArgs,
        ),
        Toast.LENGTH_SHORT,
    ).show()
}
