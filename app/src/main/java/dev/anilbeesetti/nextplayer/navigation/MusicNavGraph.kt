package dev.anilbeesetti.nextplayer.navigation

import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import app.triplay.feature.music.navigation.musicEntry

fun EntryProviderScope<NavKey>.musicNavGraph() {
    musicEntry()
}
