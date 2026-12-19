package com.astra.app

import com.astra.app.media.ExternalRouteDispatcher
import com.astra.app.media.MEDIA_ACTION_PAUSE
import com.astra.app.media.MEDIA_ACTION_PLAY
import com.astra.app.media.MEDIA_ACTION_PLAY_PAUSE
import com.astra.app.media.MEDIA_ACTION_SKIP_NEXT
import com.astra.app.media.MEDIA_ACTION_SKIP_PREVIOUS
import com.astra.app.media.MediaSessionCandidate
import com.astra.app.media.MusicLaunchOutcome
import com.astra.app.media.InAppMusicPlayer
import com.astra.app.media.InAppPlayerState
import com.astra.app.media.MusicProvider
import com.astra.app.media.MusicSearchClient
import com.astra.app.media.MusicTrackResult
import com.astra.app.media.NowPlayingState
import com.astra.app.media.ProviderLauncher
import com.astra.app.media.computeMediaCapabilities
import com.astra.app.media.computeSeekTargetMs
import com.astra.app.media.resolveNowPlayingSnapshot
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class WorkoutMusicTest {

    private class FakeDispatcher(
        private val installedPackages: Set<String> = emptySet(),
        private val launchSuccessPackages: Set<String> = installedPackages,
        private val searchSuccessPackages: Set<String> = installedPackages,
        private val handledUris: (String) -> Boolean = { false }
    ) : ExternalRouteDispatcher {
        val launchedPackages = mutableListOf<String>()
        val searchedPairs = mutableListOf<Pair<String, String>>()
        val openedUris = mutableListOf<String>()

        override fun hasLaunchablePackage(packageName: String): Boolean =
            packageName in installedPackages

        override fun launchPackage(packageName: String): Boolean {
            launchedPackages.add(packageName)
            return packageName in launchSuccessPackages
        }

        override fun playMediaFromSearch(packageName: String, query: String): Boolean {
            searchedPairs.add(packageName to query)
            return packageName in searchSuccessPackages
        }

        override fun openUri(uriString: String): Boolean {
            openedUris.add(uriString)
            return handledUris(uriString)
        }
    }

    @Test
    fun bothInstalledLaunchesChosenProviderWithoutPermissions() {
        val dispatcher = FakeDispatcher(
            installedPackages = setOf(
                MusicProvider.SPOTIFY.packageName,
                MusicProvider.YOUTUBE_MUSIC.packageName
            )
        )
        val launcher = ProviderLauncher(dispatcher)

        assertTrue(launcher.isInstalled(MusicProvider.SPOTIFY))
        assertTrue(launcher.isInstalled(MusicProvider.YOUTUBE_MUSIC))

        val spotifyResult = launcher.launchProvider(MusicProvider.SPOTIFY)
        val ytResult = launcher.launchProvider(MusicProvider.YOUTUBE_MUSIC)

        assertEquals(MusicLaunchOutcome.LaunchedApp(MusicProvider.SPOTIFY), spotifyResult)
        assertEquals(MusicLaunchOutcome.LaunchedApp(MusicProvider.YOUTUBE_MUSIC), ytResult)
        assertEquals(
            listOf(MusicProvider.SPOTIFY.packageName, MusicProvider.YOUTUBE_MUSIC.packageName),
            dispatcher.launchedPackages
        )
    }

    @Test
    fun searchAndPlayTargetsInstalledProviderAndFallsBackCleanly() {
        val dispatcher = FakeDispatcher(
            installedPackages = setOf(MusicProvider.SPOTIFY.packageName),
            handledUris = { it.startsWith("https://music.youtube.com/search?q=") }
        )
        val launcher = ProviderLauncher(dispatcher)

        val spotifyPlay = launcher.searchAndPlay(MusicProvider.SPOTIFY, "Phonk Gym")
        assertEquals(MusicLaunchOutcome.LaunchedSearch(MusicProvider.SPOTIFY, "Phonk Gym", false), spotifyPlay)
        assertEquals(listOf(MusicProvider.SPOTIFY.packageName to "Phonk Gym"), dispatcher.searchedPairs)

        val missingYt = launcher.searchAndPlay(MusicProvider.YOUTUBE_MUSIC, "Heavy Metal Lift")
        assertEquals(MusicLaunchOutcome.NotInstalled(MusicProvider.YOUTUBE_MUSIC), missingYt)

        val webFallback = launcher.openSearchWebFallback(MusicProvider.YOUTUBE_MUSIC, "Heavy Metal Lift")
        assertEquals(MusicLaunchOutcome.OpenedWeb(MusicProvider.YOUTUBE_MUSIC), webFallback)
        assertTrue(dispatcher.openedUris.last().contains("Heavy%20Metal%20Lift"))
    }

    @Test
    fun missingProviderFallsBackToStoreOrWebAndRecoversWhenNoHandler() {
        val storeOnly = FakeDispatcher(
            installedPackages = setOf(MusicProvider.SPOTIFY.packageName),
            handledUris = { it.startsWith("market://") }
        )
        val singleLauncher = ProviderLauncher(storeOnly)
        assertEquals(
            MusicLaunchOutcome.LaunchedApp(MusicProvider.SPOTIFY),
            singleLauncher.launchProvider(MusicProvider.SPOTIFY)
        )
        assertEquals(
            MusicLaunchOutcome.NotInstalled(MusicProvider.YOUTUBE_MUSIC),
            singleLauncher.launchProvider(MusicProvider.YOUTUBE_MUSIC)
        )
        assertEquals(
            MusicLaunchOutcome.OpenedStore(MusicProvider.YOUTUBE_MUSIC),
            singleLauncher.openStore(MusicProvider.YOUTUBE_MUSIC)
        )

        val webOnly = FakeDispatcher(
            installedPackages = emptySet(),
            handledUris = { it.startsWith("https://open.spotify.com") }
        )
        val webLauncher = ProviderLauncher(webOnly)
        assertEquals(
            MusicLaunchOutcome.NotInstalled(MusicProvider.SPOTIFY),
            webLauncher.launchProvider(MusicProvider.SPOTIFY)
        )
        assertEquals(
            MusicLaunchOutcome.OpenedWeb(MusicProvider.SPOTIFY),
            webLauncher.openWeb(MusicProvider.SPOTIFY)
        )

        val noHandlers = FakeDispatcher(
            installedPackages = emptySet(),
            handledUris = { false }
        )
        val blockedLauncher = ProviderLauncher(noHandlers)
        val storeFail = blockedLauncher.openStore(MusicProvider.SPOTIFY)
        val webFail = blockedLauncher.openWeb(MusicProvider.YOUTUBE_MUSIC)
        assertTrue(storeFail is MusicLaunchOutcome.NoHandler)
        assertTrue(webFail is MusicLaunchOutcome.NoHandler)
    }

    @Test
    fun competingMediaSessionsPreferChosenProviderAndRespectCapabilities() {
        val spotify = MediaSessionCandidate(
            packageName = MusicProvider.SPOTIFY.packageName,
            isPlaying = true,
            hasActiveState = true,
            title = "Eye of the Tiger",
            artist = "Survivor",
            actions = MEDIA_ACTION_PAUSE or MEDIA_ACTION_SKIP_NEXT
        )
        val ytMusic = MediaSessionCandidate(
            packageName = MusicProvider.YOUTUBE_MUSIC.packageName,
            isPlaying = true,
            hasActiveState = true,
            title = "Till I Collapse",
            artist = "Eminem",
            actions = MEDIA_ACTION_PLAY_PAUSE or MEDIA_ACTION_SKIP_PREVIOUS or MEDIA_ACTION_SKIP_NEXT
        )

        val preferYt = resolveNowPlayingSnapshot(
            hasPermission = true,
            preferredPackage = MusicProvider.YOUTUBE_MUSIC.packageName,
            candidates = listOf(spotify, ytMusic)
        )
        assertEquals("Till I Collapse", preferYt.title)
        assertEquals("YouTube Music", preferYt.providerLabel)
        assertEquals(2, preferYt.competingSessions.size)
        assertTrue(preferYt.canPlayPause)
        assertTrue(preferYt.canSkipPrevious)
        assertTrue(preferYt.canSkipNext)

        val preferSpotify = resolveNowPlayingSnapshot(
            hasPermission = true,
            preferredPackage = MusicProvider.SPOTIFY.packageName,
            candidates = listOf(spotify, ytMusic)
        )
        assertEquals("Eye of the Tiger", preferSpotify.title)
        assertTrue(preferSpotify.canPlayPause)
        assertFalse(preferSpotify.canSkipPrevious)
        assertTrue(preferSpotify.canSkipNext)
    }

    @Test
    fun missingMetadataNoTrackAndRevokedPermissionStatesAreAccurate() {
        val missingMeta = resolveNowPlayingSnapshot(
            hasPermission = true,
            preferredPackage = MusicProvider.SPOTIFY.packageName,
            candidates = listOf(
                MediaSessionCandidate(
                    packageName = MusicProvider.SPOTIFY.packageName,
                    isPlaying = true,
                    hasActiveState = true,
                    title = "",
                    artist = "",
                    actions = MEDIA_ACTION_PLAY_PAUSE
                )
            )
        )
        assertTrue(missingMeta.hasActiveSession)
        assertTrue(missingMeta.isMetadataMissing)
        assertEquals("Active playback", missingMeta.title)
        assertEquals("Spotify", missingMeta.artist)
        assertTrue(missingMeta.canPlayPause)
        assertFalse(missingMeta.canSkipPrevious)
        assertFalse(missingMeta.canSkipNext)

        val noTrack = resolveNowPlayingSnapshot(
            hasPermission = true,
            preferredPackage = null,
            candidates = emptyList()
        )
        assertTrue(noTrack.hasPermission)
        assertFalse(noTrack.hasActiveSession)

        val revoked = resolveNowPlayingSnapshot(
            hasPermission = false,
            preferredPackage = MusicProvider.SPOTIFY.packageName,
            candidates = listOf(
                MediaSessionCandidate(
                    packageName = MusicProvider.SPOTIFY.packageName,
                    isPlaying = true,
                    hasActiveState = true,
                    title = "Track",
                    artist = "Artist",
                    actions = MEDIA_ACTION_PLAY_PAUSE or MEDIA_ACTION_SKIP_NEXT
                )
            )
        )
        assertFalse(revoked.hasPermission)
        assertFalse(revoked.hasActiveSession)
        assertEquals("", revoked.title)
        assertFalse(revoked.canPlayPause)
        assertFalse(revoked.canSkipNext)

        val playOnlyWhenPaused = computeMediaCapabilities(
            isPlaying = false,
            actions = MEDIA_ACTION_PLAY,
            hasController = true
        )
        assertTrue(playOnlyWhenPaused.canPlayPause)
        assertFalse(
            computeMediaCapabilities(
                isPlaying = true,
                actions = MEDIA_ACTION_PLAY,
                hasController = true
            ).canPlayPause
        )
    }

    @Test
    fun seekArithmeticClampsAndWorkoutSuggestionsFilterCleanly() {
        assertEquals(45_000L, computeSeekTargetMs(30_000L, 240_000L, 15_000L))
        assertEquals(0L, computeSeekTargetMs(5_000L, 240_000L, -15_000L))
        assertEquals(240_000L, computeSeekTargetMs(235_000L, 240_000L, 15_000L))

        val defaults = MusicSearchClient.defaultWorkoutSuggestions()
        assertTrue(defaults.isNotEmpty())
        assertTrue(defaults.any { it.title == "High Energy Workout" })
        assertTrue(defaults.any { it.title == "Heavy Lifting" })
        assertTrue(defaults.any { it.title == "Cardio 140 BPM" })
        assertTrue(defaults.all { it.artworkUrl.isBlank() && it.isCuratedFallback })

        val cardioFiltered = MusicSearchClient.searchWorkoutSuggestions("Cardio")
        assertTrue(cardioFiltered.any { it.title == "Cardio 140 BPM" })

        val customSearch = MusicSearchClient.searchWorkoutSuggestions("Deadlift Mix")
        assertEquals("Deadlift Mix", customSearch.first().title)
        assertEquals("Deadlift Mix", customSearch.first().playbackQuery)

        // External MediaSession state flows cleanly when in-app player is inactive
        val track = MusicTrackResult(
            id = "workout-1",
            title = "Heavy Lifting",
            artist = "Workout Search",
            durationMs = 0L
        )
        val merged = InAppMusicPlayer.resolveMergedNowPlaying(
            inApp = InAppPlayerState(
                isPlaying = true,
                currentPositionMs = 12_000L,
                durationMs = 30_000L,
                currentTrack = track
            ),
            external = NowPlayingState(hasPermission = false, hasActiveSession = false)
        )
        assertTrue(merged.hasActiveSession)
        assertTrue(merged.hasPermission)
        assertEquals("ASTRA Audio", merged.providerLabel)
        assertEquals("Heavy Lifting", merged.title)
        assertEquals(12_000L, merged.positionMs)
        assertEquals(null, merged.artworkUrl)
    }

    @Test
    fun playSearchInBackgroundNeverForcesBrowserUriWhenUnhandled() {
        val dispatcher = FakeDispatcher(
            installedPackages = setOf(MusicProvider.SPOTIFY.packageName),
            searchSuccessPackages = emptySet(),
            handledUris = { true }
        )
        val launcher = ProviderLauncher(dispatcher)
        val outcome = launcher.playSearchInBackground(MusicProvider.SPOTIFY, "METAMORPHOSIS")
        assertTrue(outcome is MusicLaunchOutcome.NoHandler)
        assertTrue(dispatcher.openedUris.isEmpty())
    }

    @Test
    fun stopAndClearMarksInAppPlayerDismissedAndClearDismissedResetsFlag() {
        InAppMusicPlayer.stopAndClear(dismissed = true)
        assertTrue(InAppMusicPlayer.state.value.isDismissed)
        assertEquals(null, InAppMusicPlayer.state.value.currentTrack)

        InAppMusicPlayer.clearDismissed()
        assertFalse(InAppMusicPlayer.state.value.isDismissed)
    }
}
