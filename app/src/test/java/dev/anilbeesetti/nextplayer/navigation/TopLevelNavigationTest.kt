package dev.anilbeesetti.nextplayer.navigation

import androidx.compose.runtime.mutableIntStateOf
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import dev.anilbeesetti.nextplayer.feature.network.navigation.AddConnectionRoute
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class TopLevelNavigationTest {

    private fun newState(): Pair<Map<NavKey, NavBackStack<NavKey>>, TopLevelNavState> {
        val stacks = TopLevelDestination.entries.associate { destination ->
            destination.route to NavBackStack<NavKey>(destination.route)
        }
        val state = TopLevelNavState(
            destinations = TopLevelDestination.entries,
            backStacks = stacks,
            selectedIndexState = mutableIntStateOf(value = 0),
        )
        return stacks to state
    }

    @Test
    fun topLevelDestinationsAreInOrder() {
        assertEquals(
            listOf(
                TopLevelDestination.MEDIA,
                TopLevelDestination.MUSIC,
                TopLevelDestination.ONLINE,
                TopLevelDestination.MORE,
            ),
            TopLevelDestination.entries,
        )
    }

    @Test
    fun switchingTabsPreservesEachTabsStack() {
        val (stacks, state) = newState()
        val onlineStack = stacks.getValue(TopLevelDestination.ONLINE.route)

        state.switchTo(TopLevelDestination.ONLINE.route)
        onlineStack += AddConnectionRoute(connectionId = 7)
        state.switchTo(TopLevelDestination.MEDIA.route)
        state.switchTo(TopLevelDestination.ONLINE.route)

        assertEquals(
            listOf(
                TopLevelDestination.ONLINE.route,
                AddConnectionRoute(connectionId = 7),
            ),
            state.currentStack,
        )
    }

    @Test
    fun topLevelContentKeysContainsDestinations() {
        val (_, state) = newState()
        val provider = entryProvider<NavKey> {
            TopLevelDestination.entries.forEach { destination ->
                entry(key = destination.route) {}
            }
        }
        for (dest in TopLevelDestination.entries) {
            assertTrue(state.topLevelContentKeys.contains(dest.route))
            assertTrue(state.topLevelContentKeys.contains(provider(dest.route).contentKey))
        }
    }
}
