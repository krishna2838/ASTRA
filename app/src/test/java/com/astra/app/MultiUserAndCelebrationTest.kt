package com.astra.app

import com.astra.app.data.model.VolumeIllustrationTier
import com.astra.app.data.model.WorkoutCelebrationFormatter
import com.astra.app.data.model.WorkoutCelebrationSummary
import com.astra.app.data.remote.UserSessionManager
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class MultiUserAndCelebrationTest {

    @Test
    fun `database and preferences isolate per user and guest`() {
        assertEquals("astra_db_guest.db", UserSessionManager.databaseNameForUser(null))
        assertEquals("astra_db_guest.db", UserSessionManager.databaseNameForUser("guest"))
        assertEquals("astra_db_user_abc-123.db", UserSessionManager.databaseNameForUser("user_abc-123"))
        assertEquals("astra_db_user_1.db", UserSessionManager.databaseNameForUser("user/1"))

        assertEquals("astra_prefs_guest", UserSessionManager.userPrefsName("astra_prefs", null))
        assertEquals("astra_prefs_abc", UserSessionManager.userPrefsName("astra_prefs", "abc"))
        assertEquals("astra_ai_prefs_abc", UserSessionManager.userPrefsName("astra_ai_prefs", "abc"))
    }

    @Test
    fun `volume comparison maps weight tiers accurately`() {
        assertEquals(
            VolumeIllustrationTier.GRAND_PIANO,
            WorkoutCelebrationFormatter.volumeComparisonForKg(420.0).tier
        )
        assertEquals(
            "a grizzly bear",
            WorkoutCelebrationFormatter.volumeComparisonForKg(950.0).articlePhrase
        )
        assertEquals(
            "a pickup truck",
            WorkoutCelebrationFormatter.volumeComparisonForKg(3012.5).articlePhrase
        )
        assertEquals(
            "an African elephant",
            WorkoutCelebrationFormatter.volumeComparisonForKg(4800.0).articlePhrase
        )
        assertEquals(
            "a city bus",
            WorkoutCelebrationFormatter.volumeComparisonForKg(7200.0).articlePhrase
        )
    }

    @Test
    fun `ordinals and share summary text format accurately`() {
        assertEquals("1st", WorkoutCelebrationFormatter.ordinal(1))
        assertEquals("2nd", WorkoutCelebrationFormatter.ordinal(2))
        assertEquals("3rd", WorkoutCelebrationFormatter.ordinal(3))
        assertEquals("11th", WorkoutCelebrationFormatter.ordinal(11))
        assertEquals("12th", WorkoutCelebrationFormatter.ordinal(12))
        assertEquals("13th", WorkoutCelebrationFormatter.ordinal(13))
        assertEquals("21st", WorkoutCelebrationFormatter.ordinal(21))

        val summary = WorkoutCelebrationSummary(
            sessionId = 10L,
            title = "Monday [ Chest + Triceps ]",
            notes = "Strong bench session",
            durationMinutes = 50,
            totalVolumeKg = 3012.5,
            totalSets = 18,
            completedWorkoutsCount = 7,
            gymName = "Iron Club",
            photoLocalPath = null,
            photoUriString = null,
            topExerciseLabel = "Bench Press · 90.0 kg × 5",
            prCount = 1,
            prHighlights = listOf("Bench Press"),
            handle = "@krishna",
            completedAtMillis = 1_700_000_000_000L
        )
        val shared = WorkoutCelebrationFormatter.buildShareSummaryText(summary)
        assertTrue(shared.contains("Monday [ Chest + Triceps ]"))
        assertTrue(shared.contains("50min"))
        assertTrue(shared.contains("18 sets"))
        assertTrue(shared.contains("a pickup truck"))
        assertTrue(shared.contains("Gym: Iron Club"))
        assertTrue(shared.contains("@krishna"))
    }
}
