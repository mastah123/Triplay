package app.triplay.feature.online.ui

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri

internal fun shareLink(context: Context, url: String) {
    val intent = Intent(Intent.ACTION_SEND)
        .setType("text/plain")
        .putExtra(
            Intent.EXTRA_TEXT,
            url,
        )
    context.startActivity(
        Intent.createChooser(
            intent,
            null,
        ),
    )
}

internal fun openInBrowser(context: Context, url: String) {
    try {
        context.startActivity(
            Intent(
                Intent.ACTION_VIEW,
                Uri.parse(url),
            ),
        )
    } catch (exception: ActivityNotFoundException) {
        // No browser is installed, so there is nothing to open the link with.
    }
}
