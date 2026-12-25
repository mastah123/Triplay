package app.triplay.feature.online.data

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/** Joins finished downloads even when the app is closed. */
internal class DownloadCompleteReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val pending = goAsync()
        val appContext = context.applicationContext
        CoroutineScope(Dispatchers.Main).launch {
            try {
                OnlineDownloads.load(appContext)
                DownloadMerger.mergeFinished(appContext)
            } finally {
                pending.finish()
            }
        }
    }
}
