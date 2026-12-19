package com.astra.app

import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.astra.app.data.ai.AiPreferences
import com.astra.app.media.MediaPlaybackController
import com.astra.app.media.MusicLaunchOutcome
import com.astra.app.media.MusicProvider
import com.astra.app.media.MusicSearchClient
import com.astra.app.media.ProviderLauncher
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class WorkoutMusicInstrumentedTest {

    @Test
    fun scopedQueriesAndRevokedAccessClearStaleMetadata() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val launcher = ProviderLauncher(context)

        // When notification access is revoked/cleared, stale session/metadata must clear cleanly;
        // launching providers remains independent of notification access.
        MediaPlaybackController.setPreferredPackage(MusicProvider.SPOTIFY.packageName, context)
        MediaPlaybackController.syncPermissionAndRefresh(context)
        val permissionEnabled = MediaPlaybackController.isNotificationAccessEnabled(context)
        assertEquals(permissionEnabled, MediaPlaybackController.state.value.hasPermission)

        MediaPlaybackController.clearControllerAndMetadata(hasPermission = false)
        val cleared = MediaPlaybackController.state.value
        assertFalse(cleared.hasPermission)
        assertFalse(cleared.hasActiveSession)
        assertEquals("", cleared.title)
        assertFalse(cleared.canPlayPause)

        val spotifyInstalled = launcher.isInstalled(MusicProvider.SPOTIFY)
        val outcome = launcher.launchProvider(MusicProvider.SPOTIFY)
        if (spotifyInstalled) {
            assertEquals(MusicLaunchOutcome.LaunchedApp(MusicProvider.SPOTIFY), outcome)
        } else {
            assertEquals(MusicLaunchOutcome.NotInstalled(MusicProvider.SPOTIFY), outcome)
        }
    }

    @Test
    fun rememberedMusicPreferencePersistsAndClearsCleanly() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val prefs = AiPreferences(context)
        prefs.setRememberMusicProvider(true)
        prefs.setPreferredMusicPackage(MusicProvider.YOUTUBE_MUSIC.packageName)

        assertTrue(prefs.isRememberMusicProvider())
        assertEquals(MusicProvider.YOUTUBE_MUSIC.packageName, prefs.getPreferredMusicPackage())

        prefs.clear()
        assertFalse(prefs.isRememberMusicProvider())
        assertNull(prefs.getPreferredMusicPackage())
        assertTrue(prefs.isMiniPlayerEnabled())
    }

    @Test
    fun workoutSuggestionsHaveNoUnauthorizedStreamingUrls() {
        val suggestions = MusicSearchClient.defaultWorkoutSuggestions()
        assertTrue(suggestions.isNotEmpty())
        assertTrue(suggestions.any { it.title == "High Energy Workout" })
        assertTrue(suggestions.any { it.title == "Heavy Lifting" })
        assertTrue(suggestions.all { it.artworkUrl.isBlank() && it.isCuratedFallback })
    }
}
