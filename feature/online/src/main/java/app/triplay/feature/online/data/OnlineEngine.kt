package app.triplay.feature.online.data

import org.schabi.newpipe.extractor.NewPipe

internal object OnlineEngine {

    private var isInitialized = false

    @Synchronized
    fun ensureInitialized() {
        if (isInitialized) return
        NewPipe.init(NewPipeDownloader())
        isInitialized = true
    }
}
