package com.astra.app

import com.astra.app.data.local.UserDatabaseRegistry
import com.astra.app.data.model.VolumeIllustrationTier
import com.astra.app.data.model.WorkoutCelebrationFormatter
import com.astra.app.data.model.WorkoutCelebrationSummary
import com.astra.app.data.remote.AstraCloudSnapshot
import com.astra.app.data.remote.AuthMode
import com.astra.app.data.remote.AuthSessionStateMachine
import com.astra.app.data.remote.AuthState
import com.astra.app.data.remote.CloudFoodLog
import com.astra.app.data.remote.CloudHabit
import com.astra.app.data.remote.CloudHabitLog
import com.astra.app.data.remote.CloudPersonalRecord
import com.astra.app.data.remote.CloudSessionExercise
import com.astra.app.data.remote.CloudSessionSet
import com.astra.app.data.remote.CloudSleepLog
import com.astra.app.data.remote.CloudTask
import com.astra.app.data.remote.CloudTaskSubTask
import com.astra.app.data.remote.CloudUserPreferences
import com.astra.app.data.remote.CloudUserProfile
import com.astra.app.data.remote.CloudWaterLog
import com.astra.app.data.remote.CloudWorkoutPlan
import com.astra.app.data.remote.CloudWorkoutSession
import com.astra.app.data.remote.CloudWorkoutSet
import com.astra.app.data.remote.SignInSyncAdapter
import com.astra.app.data.remote.SignInSyncDecision
import com.astra.app.data.remote.UserCloudVaultRow
import com.astra.app.data.remote.UserSessionManager
import com.astra.app.data.remote.WorkoutPhotoStorage
import com.astra.app.data.remote.executeSignInSyncPlan
import com.astra.app.data.remote.resolveSignInSyncDecision
import com.astra.app.ui.AstraAccessGuards
import io.github.jan.supabase.auth.status.SessionStatus
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Collections
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicInteger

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

    private class FakeUserDatabase(val dbName: String) {
        val open = AtomicBoolean(true)
        private val rows: MutableList<String> = Collections.synchronizedList(mutableListOf())

        fun writeTransaction(row: String) {
            if (!open.get()) throw IllegalStateException("Database is closed")
            rows.add(row)
        }

        fun readRows(): List<String> {
            if (!open.get()) throw IllegalStateException("Database is closed")
            return rows.toList()
        }

        fun close() {
            open.set(false)
        }
    }

    @Test
    fun `rapid concurrent switching between guest user_a user_b never closes active DBs and isolates rows`() = runBlocking {
        val creations = AtomicInteger(0)
        val registry = UserDatabaseRegistry<FakeUserDatabase>(
            isOpen = { it.open.get() },
            closeFn = { it.close() }
        )

        fun openFor(userId: String): FakeUserDatabase {
            val dbName = UserSessionManager.databaseNameForUser(userId)
            return registry.getOrCreate(dbName) {
                creations.incrementAndGet()
                FakeUserDatabase(dbName)
            }
        }

        // Rapid sequential switches: guest -> user_a -> user_b -> user_a
        val guestDbInitial = openFor("guest")
        guestDbInitial.writeTransaction("guest-seed")
        val userADbFirst = openFor("user_a")
        val userBDbFirst = openFor("user_b")
        val userADbSecond = openFor("user_a")

        assertTrue(guestDbInitial.open.get())
        assertTrue(userADbFirst.open.get())
        assertTrue(userBDbFirst.open.get())
        assertSame(userADbFirst, userADbSecond)
        assertEquals(3, registry.activeCount())
        assertEquals(3, creations.get())

        // Concurrent readers & writers across switching sequence without throwing IllegalStateException
        val switchSequence = listOf("guest", "user_a", "user_b", "user_a")
        (0 until 40).map { idx ->
            async(Dispatchers.Default) {
                val userId = switchSequence[idx % switchSequence.size]
                val db = openFor(userId)
                db.writeTransaction("${userId}_row_$idx")
                db.readRows()
            }
        }.awaitAll()

        assertTrue(guestDbInitial.open.get())
        assertTrue(userADbFirst.open.get())
        assertTrue(userBDbFirst.open.get())

        val guestRows = openFor("guest").readRows()
        val userARows = openFor("user_a").readRows()
        val userBRows = openFor("user_b").readRows()

        assertTrue(guestRows.all { it.startsWith("guest") })
        assertTrue(userARows.all { it.startsWith("user_a") })
        assertTrue(userBRows.all { it.startsWith("user_b") })
        assertEquals(11, guestRows.size) // 1 seed + 10 concurrent
        assertEquals(20, userARows.size) // appears twice in 4-step sequence -> 20 concurrent
        assertEquals(10, userBRows.size)

        // Explicit wipe cleanup closes ONLY guest and leaves user_a & user_b open
        registry.closeAndRemove(UserSessionManager.databaseNameForUser("guest"))
        assertFalse(guestDbInitial.open.get())
        assertTrue(userADbFirst.open.get())
        assertTrue(userBDbFirst.open.get())
        assertEquals(2, registry.activeCount())

        // Re-opening guest transparently builds a fresh open database
        val guestReopened = openFor("guest")
        assertTrue(guestReopened.open.get())
        assertTrue(guestReopened !== guestDbInitial)
    }

    @Test
    fun `workout photo scaling math preserves aspect ratio within 1080px and computes safe sample size`() {
        assertEquals(1080 to 810, WorkoutPhotoStorage.computeScaledDimensions(4032, 3024, 1080))
        assertEquals(810 to 1080, WorkoutPhotoStorage.computeScaledDimensions(3024, 4032, 1080))
        assertEquals(800 to 600, WorkoutPhotoStorage.computeScaledDimensions(800, 600, 1080))

        assertEquals(1, WorkoutPhotoStorage.calculatePowerOfTwoSampleSize(1080, 1440, 1080))
        assertEquals(2, WorkoutPhotoStorage.calculatePowerOfTwoSampleSize(4032, 3024, 1080))
        assertEquals(4, WorkoutPhotoStorage.calculatePowerOfTwoSampleSize(8192, 6144, 1080))
    }

    @Test
    fun `guest mode blocks ASTRA AI and workout photo upload while authenticated mode allows both`() {
        val authed = AuthState.Authenticated(
            userId = "uid_123",
            email = "krishna@example.com",
            name = "Krishna",
            avatarUrl = null
        )

        // ASTRA AI gating
        assertFalse(AstraAccessGuards.isAiCoachAllowed(AuthState.Guest))
        assertFalse(AstraAccessGuards.isAiCoachAllowed(AuthState.Unauthenticated))
        assertFalse(AstraAccessGuards.isAiCoachAllowed(AuthState.Loading))
        assertTrue(AstraAccessGuards.isAiCoachAllowed(authed))

        // Workout photo storage & upload gating
        assertFalse(AstraAccessGuards.isWorkoutPhotoAllowed(AuthState.Guest, "guest"))
        assertFalse(AstraAccessGuards.isWorkoutPhotoAllowed(AuthState.Guest, "uid_123"))
        assertFalse(AstraAccessGuards.isWorkoutPhotoAllowed(authed, "guest"))
        assertFalse(AstraAccessGuards.isWorkoutPhotoAllowed(authed, ""))
        assertTrue(AstraAccessGuards.isWorkoutPhotoAllowed(authed, "uid_123"))

        assertTrue(WorkoutPhotoStorage.isGuestOrInvalidUser("guest"))
        assertTrue(WorkoutPhotoStorage.isGuestOrInvalidUser("   "))
        assertFalse(WorkoutPhotoStorage.isGuestOrInvalidUser("uid_123"))

        assertFalse(WorkoutPhotoStorage.isUploadAuthorized(activeSupaUid = null, userId = "uid_123"))
        assertFalse(WorkoutPhotoStorage.isUploadAuthorized(activeSupaUid = "uid_123", userId = "guest"))
        assertTrue(WorkoutPhotoStorage.isUploadAuthorized(activeSupaUid = "uid_123", userId = "uid_123"))
    }

    @Test
    fun `guest mode survives delayed Supabase NotAuthenticated isSignOut and stale Initializing events after signOut`() = runBlocking {
        var persistedMode = AuthMode.NONE
        val switchedUsers = mutableListOf<String>()
        val machine = AuthSessionStateMachine(
            getPersistedMode = { persistedMode },
            setPersistedMode = { persistedMode = it },
            clearPersistedGoogleSession = { persistedMode = AuthMode.NONE },
            onSwitchUserDb = { userId -> switchedUsers.add(userId) }
        )

        val authed = AuthState.Authenticated(
            userId = "uid_123",
            email = "krishna@example.com",
            name = "Krishna",
            avatarUrl = null
        )
        machine.onAuthenticated(authed)
        assertEquals(authed, machine.state.value)
        assertEquals(AuthMode.GOOGLE, persistedMode)

        // 1. User taps Sign Out -> state immediately becomes Unauthenticated before delayed callback
        machine.signOut(
            cancelWorkers = {},
            localSignOut = {},
            clearCredentials = {}
        )
        assertEquals(AuthState.Unauthenticated, machine.state.value)
        assertEquals(AuthMode.NONE, persistedMode)

        // 2. User taps Continue as Guest -> AuthMode.GUEST persisted BEFORE state updates
        val guestResult = machine.continueAsGuest()
        assertEquals(AuthState.Guest, guestResult)
        assertEquals(AuthState.Guest, machine.state.value)
        assertEquals(AuthMode.GUEST, persistedMode)

        // 3. Delayed Supabase SessionStatus.NotAuthenticated(isSignOut = true) arrives 2s later
        machine.handleSessionStatus(
            status = SessionStatus.NotAuthenticated(isSignOut = true),
            onSupabaseUser = { error("Should not reactivate user when Guest is active") },
            onOfflineFallback = { AuthState.Unauthenticated }
        )
        assertEquals(AuthState.Guest, machine.state.value)
        assertEquals(AuthMode.GUEST, persistedMode)

        // 4. Stale Initializing or RefreshFailure(network) must also never evict Guest
        machine.handleSessionStatus(
            status = SessionStatus.Initializing,
            onSupabaseUser = { error("Should not reactivate user") },
            onOfflineFallback = { AuthState.Unauthenticated }
        )
        assertEquals(AuthState.Guest, machine.state.value)

        machine.handleSessionStatus(
            status = SessionStatus.RefreshFailure(io.github.jan.supabase.auth.status.RefreshFailureCause.NetworkError(Exception("offline"))),
            onSupabaseUser = { error("Should not reactivate user") },
            onOfflineFallback = { AuthState.Unauthenticated }
        )
        assertEquals(AuthState.Guest, machine.state.value)
        assertEquals(UserSessionManager.GUEST_USER_ID, switchedUsers.last())
    }

    @Test
    fun `cloud snapshot serializes and deserializes full cross-module state cleanly`() {
        val sampleSnapshot = AstraCloudSnapshot(
            schemaVersion = 1,
            exportedAtMillis = 1_700_000_123_000L,
            deviceId = "device-phone-1",
            preferences = CloudUserPreferences(
                preferredWeightUnit = "LBS",
                preferredHeightUnit = "FEET_INCHES",
                selectedTheme = "obsidian_dark",
                themeMode = "DARK",
                profileSetupCompleted = true,
                waterTargetOverrideMl = 3500
            ),
            profile = CloudUserProfile(
                name = "Krishna",
                age = 25,
                gender = "MALE",
                heightCm = 178.0,
                currentWeightKg = 74.5,
                targetWeightKg = 76.0,
                activityLevel = "ACTIVE",
                goal = "MUSCLE_GAIN",
                updatedAt = 1_700_000_100_000L
            ),
            foodLogs = listOf(
                CloudFoodLog(
                    dateEpochDay = 20438L,
                    mealType = "BREAKFAST",
                    foodName = "Paneer Bhurji",
                    servingLabel = "1 bowl",
                    servings = 1.5,
                    calories = 420,
                    proteinG = 28.0,
                    carbsG = 12.0,
                    fatG = 26.0,
                    loggedAt = 1_700_000_050_000L
                )
            ),
            waterLogs = listOf(
                CloudWaterLog(dateEpochDay = 20438L, amountMl = 500, label = "500 ml bottle", loggedAt = 1_700_000_060_000L)
            ),
            routines = listOf(
                CloudWorkoutPlan(
                    id = 10L,
                    name = "Upper Push",
                    subtitle = "Chest & Shoulders",
                    exerciseNamesCsv = "Bench Press, Overhead Press",
                    scheduleDaysCsv = "1,4"
                )
            ),
            workoutSessions = listOf(
                CloudWorkoutSession(
                    id = 20L,
                    dateEpochDay = 20438L,
                    title = "Upper Push",
                    startedAt = 1_700_000_010_000L,
                    completedAt = 1_700_000_040_000L,
                    gymName = "Gold's Gym",
                    ownerUserId = "uid_123",
                    photoRemoteUrl = "uid_123/workout_20_1700000040000.jpg",
                    photoSyncStatus = "UPLOADED",
                    exercises = listOf(
                        CloudSessionExercise(
                            nameSnapshot = "Bench Press",
                            muscleGroup = "CHEST",
                            sets = listOf(
                                CloudSessionSet(id = 30L, position = 0, draftKgText = "90", draftRepsText = "5", isCompleted = true)
                            )
                        )
                    )
                )
            ),
            workoutSets = listOf(
                CloudWorkoutSet(
                    sourceSessionId = 20L,
                    sourceSessionStartedAt = 1_700_000_010_000L,
                    sourceSessionTitle = "Upper Push",
                    exerciseName = "Bench Press",
                    muscleGroup = "CHEST",
                    setNumber = 1,
                    reps = 5,
                    weightKg = 90.0,
                    isPersonalRecord = true,
                    prDetail = "Max Weight",
                    loggedAt = 1_700_000_020_000L,
                    sourceSessionSetId = 30L
                )
            ),
            personalRecords = listOf(
                CloudPersonalRecord(
                    exerciseName = "Bench Press",
                    sourceSessionId = 20L,
                    sourceSessionStartedAt = 1_700_000_010_000L,
                    sourceSessionTitle = "Upper Push",
                    weightKg = 90.0,
                    reps = 5,
                    estimatedOneRmKg = 105.0,
                    volumeKg = 450.0,
                    prDetail = "Max Weight",
                    achievedAt = 1_700_000_020_000L,
                    sourceSessionSetId = 30L
                )
            ),
            sleepLogs = listOf(
                CloudSleepLog(
                    dateEpochDay = 20438L,
                    durationHours = 7.7,
                    qualityRating = 4,
                    bedtimeLabel = "11:15 PM",
                    wakeTimeLabel = "07:00 AM",
                    dateKey = "2026-12-17"
                )
            ),
            habits = listOf(
                CloudHabit(id = 1L, title = "Creatine 5g", routineTime = "MORNING", createdAt = 1_700_000_000_000L)
            ),
            habitLogs = listOf(
                CloudHabitLog(habitId = 1L, habitTitle = "Creatine 5g", dateEpochDay = 20438L, dateKey = "2026-12-17", completed = true)
            ),
            tasks = listOf(
                CloudTask(
                    id = 5L,
                    title = "Meal prep chicken",
                    priority = "HIGH",
                    dueEpochDay = 20438L,
                    createdAt = 1_700_000_001_000L,
                    subtasks = listOf(CloudTaskSubTask(title = "Marinate", position = 0, isCompleted = true))
                )
            )
        )

        val json = Json { encodeDefaults = true; ignoreUnknownKeys = true }
        val vaultRow = UserCloudVaultRow(
            userId = "uid_123",
            schemaVersion = 1,
            snapshot = sampleSnapshot,
            lastDeviceId = "device-phone-1",
            updatedAt = "2026-12-17T03:30:00Z"
        )
        val encoded = json.encodeToString(vaultRow)
        val decoded = json.decodeFromString<UserCloudVaultRow>(encoded)

        assertEquals(vaultRow, decoded)
        assertTrue(decoded.snapshot.hasMeaningfulData())
        assertEquals("uid_123/workout_20_1700000040000.jpg", decoded.snapshot.workoutSessions.first().photoRemoteUrl)
        assertEquals(
            "uid_123/workout_20_1700000040000.jpg",
            WorkoutPhotoStorage.extractStorageObjectPath(
                "https://abc.supabase.co/storage/v1/object/public/workout-photos/uid_123/workout_20_1700000040000.jpg?t=123"
            )
        )
    }

    @Test
    fun `empty local database pulling existing cloud vault restores data and never overwrites cloud`() = runBlocking {
        assertEquals(SignInSyncDecision.APPLY_CLOUD_ONLY, resolveSignInSyncDecision(hasCloudVault = true, hasMeaningfulLocal = false))
        assertEquals(SignInSyncDecision.MERGE_AND_PUSH, resolveSignInSyncDecision(hasCloudVault = true, hasMeaningfulLocal = true))
        assertEquals(SignInSyncDecision.PUSH_LOCAL_ONLY, resolveSignInSyncDecision(hasCloudVault = false, hasMeaningfulLocal = true))
        assertEquals(SignInSyncDecision.NO_OP_EMPTY, resolveSignInSyncDecision(hasCloudVault = false, hasMeaningfulLocal = false))

        val cloudSnapshot = AstraCloudSnapshot(
            profile = CloudUserProfile(name = "Krishna", age = 25, gender = "MALE"),
            preferences = CloudUserPreferences(profileSetupCompleted = true, themeMode = "DARK"),
            workoutSessions = listOf(CloudWorkoutSession(id = 1L, dateEpochDay = 20438L, title = "Push Day", completedAt = 1000L)),
            foodLogs = listOf(CloudFoodLog(dateEpochDay = 20438L, mealType = "LUNCH", foodName = "Oats", calories = 350)),
            waterLogs = listOf(CloudWaterLog(dateEpochDay = 20438L, amountMl = 500))
        )
        val cloudVault = UserCloudVaultRow(
            userId = "uid_123",
            snapshot = cloudSnapshot,
            lastDeviceId = "phone-uuid",
            updatedAt = "2026-12-17T03:00:00Z"
        )

        var appliedSnapshot: AstraCloudSnapshot? = null
        var appliedMergeWithLocal: Boolean? = null
        var pushCalled = false
        var markedSetupComplete = false
        var syncedTimestamp = 0L

        val didSync = executeSignInSyncPlan(
            adapter = object : SignInSyncAdapter {
                override suspend fun fetchCloudVault(): UserCloudVaultRow = cloudVault
                override suspend fun hasMeaningfulLocalData(): Boolean = false
                override suspend fun applyCloudSnapshot(snapshot: AstraCloudSnapshot, mergeWithLocal: Boolean) {
                    appliedSnapshot = snapshot
                    appliedMergeWithLocal = mergeWithLocal
                }
                override suspend fun exportLocalSnapshot(): AstraCloudSnapshot = error("Must not export/push empty local DB")
                override suspend fun pushCloudVault(snapshot: AstraCloudSnapshot, updatedAtIso: String) {
                    pushCalled = true
                }
                override fun markProfileSetupCompleted(completed: Boolean) {
                    markedSetupComplete = completed
                }
                override fun markSynced(timestampMillis: Long) {
                    syncedTimestamp = timestampMillis
                }
            }
        )

        assertTrue(didSync)
        assertEquals(cloudSnapshot, appliedSnapshot)
        assertEquals(false, appliedMergeWithLocal)
        assertFalse(pushCalled)
        assertTrue(markedSetupComplete)
        assertTrue(syncedTimestamp > 0L)
    }
}
