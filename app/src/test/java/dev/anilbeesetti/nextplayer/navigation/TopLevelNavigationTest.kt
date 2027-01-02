package dev.anilbeesetti.nextplayer.navigation

import androidx.compose.runtime.mutableIntStateOf
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import dev.anilbeesetti.nextplayer.feature.playlist.navigation.PlaylistDetailRoute
import dev.anilbeesetti.nextplayer.feature.videopicker.navigation.MediaPickerRoute
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class TopLevelNavigationTest {

    @Test
    fun topLevelDestinationsAreInOrder() {
        assertEquals(
            listOf(
                TopLevelDestination.MEDIA,
                TopLevelDestination.PLAYLISTS,
                TopLevelDestination.NETWORK,
                TopLevelDestination.MORE,
            ),
            TopLevelDestination.entries,
        )
    }

    @Test
    fun switchingTabsPreservesPlaylistDetailStack() {
        val stacks = TopLevelDestination.entries.associate { destination ->
            destination.route to NavBackStack<NavKey>(destination.route)
        }
        val state = TopLevelNavState(
            destinations = TopLevelDestination.entries,
            backStacks = stacks,
            selectedIndexState = mutableIntStateOf(value = 0),
        )
        val playlistStack = stacks.getValue(TopLevelDestination.PLAYLISTS.route)

        state.switchTo(TopLevelDestination.PLAYLISTS.route)
        playlistStack += PlaylistDetailRoute(playlistId = 7)
        state.switchTo(TopLevelDestination.MEDIA.route)
        state.switchTo(TopLevelDestination.PLAYLISTS.route)

        assertEquals(
            listOf(
                TopLevelDestination.PLAYLISTS.route,
                PlaylistDetailRoute(playlistId = 7),
            ),
            state.currentStack,
        )
    }

    @Test
    fun shortcutSelectsPlaylistAndReplacesPreviousPlaylistStack() {
        val stacks = TopLevelDestination.entries.associate { destination ->
            destination.route to NavBackStack<NavKey>(destination.route)
        }
        val state = TopLevelNavState(
            destinations = TopLevelDestination.entries,
            backStacks = stacks,
            selectedIndexState = mutableIntStateOf(value = 0),
        )
        stacks.getValue(
            TopLevelDestination.PLAYLISTS.route,
        ).add(element = PlaylistDetailRoute(playlistId = 7))
        state.switchTo(TopLevelDestination.NETWORK.route)

        state.openPlaylist(playlistId = 42)
        state.openPlaylist(playlistId = 42)

        assertEquals(
            TopLevelDestination.PLAYLISTS.route,
            state.topLevelRoute,
        )
        assertEquals(
            listOf(
                TopLevelDestination.PLAYLISTS.route,
                PlaylistDetailRoute(playlistId = 42),
            ),
            state.currentStack,
        )
        state.goBack()
        assertEquals(
            listOf(TopLevelDestination.PLAYLISTS.route),
            state.currentStack,
        )
        state.goBack()
        assertEquals(
            TopLevelDestination.MEDIA.route,
            state.topLevelRoute,
        )
    }

    @Test
    fun topLevelContentKeysContainsDestinations() {
        val stacks = TopLevelDestination.entries.associate { destination ->
            destination.route to NavBackStack<NavKey>(destination.route)
        }
        val state = TopLevelNavState(
            destinations = TopLevelDestination.entries,
            backStacks = stacks,
            selectedIndexState = mutableIntStateOf(value = 0),
        )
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

    @Test
    fun persistentHomeRootAndEmptySlotSkipNavTransitionDecorator() {
        val stacks = TopLevelDestination.entries.associate { destination ->
            destination.route to NavBackStack<NavKey>(destination.route)
        }
        val state = TopLevelNavState(
            destinations = TopLevelDestination.entries,
            backStacks = stacks,
            selectedIndexState = mutableIntStateOf(value = 0),
        )
        val mediaRootEntryKey = NavEntry(key = TopLevelDestination.MEDIA.route) {}.contentKey
        val emptySlotEntryKey = NavEntry(key = EmptyHomeSlotKey) {}.contentKey
        val folderEntryKey = NavEntry(key = MediaPickerRoute(folderId = "folder_1")) {}.contentKey
        val playlistDetailEntryKey = NavEntry(key = PlaylistDetailRoute(playlistId = 3)) {}.contentKey

        // Home root is rendered outside NavDisplay (no LocalNavAnimatedContentScope),
        // and EmptyHomeSlotKey is an un-decorated placeholder slot.
        assertTrue(state.isMediaRootKey(TopLevelDestination.MEDIA.route))
        assertTrue(state.isMediaRootKey(mediaRootEntryKey))
        assertFalse(state.shouldApplyNavTransition(TopLevelDestination.MEDIA.route))
        assertFalse(state.shouldApplyNavTransition(mediaRootEntryKey))

        assertTrue(state.isEmptyHomeSlotKey(EmptyHomeSlotKey))
        assertTrue(state.isEmptyHomeSlotKey(emptySlotEntryKey))
        assertTrue(state.topLevelContentKeys.contains(EmptyHomeSlotKey))
        assertTrue(state.topLevelContentKeys.contains(emptySlotEntryKey))
        assertFalse(state.shouldApplyNavTransition(EmptyHomeSlotKey))
        assertFalse(state.shouldApplyNavTransition(emptySlotEntryKey))

        // Entries rendered inside NavDisplay must keep receiving navigationTransitionModifier.
        assertTrue(state.shouldApplyNavTransition(folderEntryKey))
        assertTrue(state.shouldApplyNavTransition(playlistDetailEntryKey))
        for (dest in TopLevelDestination.entries.drop(1)) {
            assertTrue(state.shouldApplyNavTransition(dest.route))
            assertTrue(state.shouldApplyNavTransition(NavEntry(key = dest.route) {}.contentKey))
        }
    }

    @Test
    fun homeRootActiveTracksTabAndFolderDepth() {
        val stacks = TopLevelDestination.entries.associate { destination ->
            destination.route to NavBackStack<NavKey>(destination.route)
        }
        val state = TopLevelNavState(
            destinations = TopLevelDestination.entries,
            backStacks = stacks,
            selectedIndexState = mutableIntStateOf(value = 0),
        )
        assertTrue(state.isHomeRootActive)

        stacks.getValue(TopLevelDestination.MEDIA.route).add(MediaPickerRoute(folderId = "anime"))
        assertFalse(state.isHomeRootActive)

        state.switchTo(TopLevelDestination.PLAYLISTS.route)
        assertFalse(state.isHomeRootActive)

        state.switchTo(TopLevelDestination.MEDIA.route)
        assertFalse(state.isHomeRootActive)

        state.goBack()
        assertTrue(state.isHomeRootActive)
    }

    @Test
    fun backstacksNeverContainEmptyHomeSlotAndAllRoutesResolve() {
        val stacks = TopLevelDestination.entries.associate { destination ->
            destination.route to NavBackStack<NavKey>(destination.route)
        }
        stacks.getValue(TopLevelDestination.MEDIA.route).add(MediaPickerRoute(folderId = "movies"))
        stacks.getValue(TopLevelDestination.PLAYLISTS.route).add(PlaylistDetailRoute(playlistId = 1))

        val provider = entryProvider<NavKey> {
            TopLevelDestination.entries.forEach { destination ->
                entry(key = destination.route) {}
            }
            entry<MediaPickerRoute> {}
            entry<PlaylistDetailRoute> {}
        }
        val state = TopLevelNavState(
            destinations = TopLevelDestination.entries,
            backStacks = stacks,
            selectedIndexState = mutableIntStateOf(value = 0),
        )

        for ((_, stack) in state.backStacks) {
            for (key in stack) {
                assertFalse(state.isEmptyHomeSlotKey(key))
                assertNotNull(provider(key))
            }
        }
    }
}
