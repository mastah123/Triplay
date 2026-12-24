package app.triplay.feature.online.data

import java.io.IOException
import org.schabi.newpipe.extractor.exceptions.ReCaptchaException

internal fun Exception.toOnlineError(): OnlineError = when (this) {
    is ReCaptchaException -> OnlineError.BLOCKED
    is IOException -> OnlineError.NETWORK
    else -> OnlineError.UNKNOWN
}
