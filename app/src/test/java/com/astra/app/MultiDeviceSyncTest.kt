package com.astra.app

import com.astra.app.data.remote.AstraCloudSnapshot
import com.astra.app.data.remote.AuthMode
import com.astra.app.data.remote.AuthSessionStateMachine
import com.astra.app.data.remote.AuthState
import com.astra.app.data.remote.CloudAiCitation
import com.astra.app.data.remote.CloudAiCoachConfig
import com.astra.app.data.remote.CloudAiMessage
import com.astra.app.data.remote.CloudAiMessagePayload
import com.astra.app.data.remote.CloudAuthoredRecipe
import com.astra.app.data.remote.CloudElectricPreferences
import com.astra.app.data.remote.CloudExerciseEnergy
import com.astra.app.data.remote.CloudFocusSession
import com.astra.app.data.remote.CloudFoodItem
import com.astra.app.data.remote.CloudFoodLog
import com.astra.app.data.remote.CloudGoal
import com.astra.app.data.remote.CloudHabit
import com.astra.app.data.remote.CloudHabitLog
import com.astra.app.data.remote.CloudJournalEntry
import com.astra.app.data.remote.CloudMoodLog
import com.astra.app.data.remote.CloudMusicPreferences
import com.astra.app.data.remote.CloudPersonalRecord
import com.astra.app.data.remote.CloudQuickNote
import com.astra.app.data.remote.CloudReminderPreferences
import com.astra.app.data.remote.CloudSavedMeal
import com.astra.app.data.remote.CloudSessionExercise
import com.astra.app.data.remote.CloudSessionSet
import com.astra.app.data.remote.CloudSleepLog
import com.astra.app.data.remote.CloudSyncTombstones
import com.astra.app.data.remote.CloudTask
import com.astra.app.data.remote.CloudTaskCategory
import com.astra.app.data.remote.CloudTaskSubTask
import com.astra.app.data.remote.CloudUserPreferences
import com.astra.app.data.remote.CloudUserProfile
import com.astra.app.data.remote.CloudWaterLog
import com.astra.app.data.remote.CloudWeightLog
import com.astra.app.data.remote.CloudWorkoutPlan
import com.astra.app.data.remote.CloudWorkoutSession
import com.astra.app.data.remote.CloudWorkoutSet
import com.astra.app.data.remote.SignInSyncAdapter
import com.astra.app.data.remote.UserCloudVaultRow
import com.astra.app.data.remote.UserLivePlaybackRow
import com.astra.app.data.remote.UserSessionManager
import com.astra.app.data.remote.LIVE_PLAYBACK_STALE_WINDOW_MS
import com.astra.app.data.remote.LivePlaybackSyncManager
import com.astra.app.data.remote.PENDING_COMMAND_EXPIRY_MS
import com.astra.app.data.remote.PendingCommandLock
import com.astra.app.data.remote.PlaybackActionOp
import com.astra.app.data.remote.REMOTE_CMD_NEXT
import com.astra.app.data.remote.REMOTE_CMD_PAUSE
import com.astra.app.data.remote.REMOTE_CMD_PLAY
import com.astra.app.data.remote.executeSignInSyncPlan
import com.astra.app.data.remote.extractPendingRemoteCommand
import com.astra.app.data.remote.mergeCloudSnapshots
import com.astra.app.data.remote.resolveIdempotentPlaybackOp
import com.astra.app.data.remote.resolveRemotePlaybackState
import com.astra.app.data.remote.shouldIgnoreStaleRemoteRow
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Instant

class MultiDeviceSyncTest {

    private val json = Json {
        encodeDefaults = true
        ignoreUnknownKeys = true
    }

    @Test
    fun `full module round trip serializes and restores all modules preferences ai payloads and photoUrl`() {
        val now = 1_765_000_000_000L
        val remotePhotoUrl = "https://example.supabase.co/storage/v1/object/sign/workout-photos/u1/workout_1.jpg"
        val deviceASnapshot = AstraCloudSnapshot(
            schemaVersion = 1,
            exportedAtMillis = now,
            deviceId = "phone-pixel-9",
            preferences = CloudUserPreferences(
                preferredWeightUnit = "LBS",
                preferredHeightUnit = "FT_IN",
                selectedTheme = null,
                themeMode = "DARK",
                profileSetupCompleted = true,
                waterTargetOverrideMl = 3250,
                weeklyWorkoutTargetDays = 5,
                calorieTargetOverride = 2400,
                mealRemindersEnabled = true,
                workoutRemindersEnabled = true,
                taskSortOption = "PRIORITY",
                showTaskSubtasks = true,
                miniPlayerEnabled = true,
                preferredMusicPackage = "com.google.android.apps.youtube.music",
                rememberMusicProvider = true,
                electricPreferences = CloudElectricPreferences(
                    masterEnabled = true,
                    hapticsEnabled = true,
                    hapticIntensity = "STRONG",
                    sparkParticlesEnabled = false,
                    glowAndSpringPhysicsEnabled = true,
                    prCelebrationEffectsEnabled = true
                ),
                musicPreferences = CloudMusicPreferences(
                    preferredProvider = "YOUTUBE_MUSIC",
                    miniPlayerEnabled = true,
                    rememberMusicProvider = true
                ),
                reminderPreferences = CloudReminderPreferences(
                    hydrationRemindersEnabled = true,
                    mealRemindersEnabled = true,
                    workoutRemindersEnabled = true,
                    windDownRemindersEnabled = true,
                    windDownHour = 22,
                    windDownMinute = 30
                ),
                aiCoachConfig = CloudAiCoachConfig(
                    useSelfHostedAi = true,
                    serverBaseUrl = "https://astra-ai.example.trycloudflare.com"
                )
            ),
            profile = CloudUserProfile(
                name = "Krishna",
                age = 26,
                heightCm = 178.0,
                currentWeightKg = 74.2,
                targetWeightKg = 72.0,
                hydrationRemindersEnabled = true,
                windDownRemindersEnabled = true,
                windDownHour = 22,
                windDownMinute = 30,
                updatedAt = now
            ),
            weightLogs = listOf(CloudWeightLog(dateEpochDay = 20400L, weightKg = 74.2, loggedAt = now)),
            customFoods = listOf(CloudFoodItem(name = "Paneer Bhurji", calories = 320, isCustomFood = true)),
            foodLogs = listOf(
                CloudFoodLog(
                    dateEpochDay = 20400L,
                    mealType = "LUNCH",
                    foodName = "Paneer Bhurji",
                    calories = 320,
                    proteinG = 22.0,
                    loggedAt = now
                )
            ),
            savedMeals = listOf(CloudSavedMeal(name = "Post Workout Shake", createdAt = now, updatedAt = now)),
            authoredRecipes = listOf(CloudAuthoredRecipe(name = "Masala Oats", createdAt = now, updatedAt = now)),
            exerciseEnergyLogs = listOf(CloudExerciseEnergy(dateEpochDay = 20400L, title = "Pull Day", caloriesBurned = 410, createdAt = now)),
            waterLogs = listOf(CloudWaterLog(dateEpochDay = 20400L, amountMl = 750, loggedAt = now)),
            routines = listOf(CloudWorkoutPlan(id = 1L, name = "Upper Power", scheduleDaysCsv = "1,4")),
            workoutSessions = listOf(
                CloudWorkoutSession(
                    id = 10L,
                    dateEpochDay = 20400L,
                    title = "Upper Power",
                    startedAt = now - 3_600_000L,
                    completedAt = now,
                    photoRemoteUrl = remotePhotoUrl,
                    photoSyncStatus = "UPLOADED",
                    exercises = listOf(
                        CloudSessionExercise(
                            nameSnapshot = "Weighted Pull Up",
                            muscleGroup = "BACK",
                            sets = listOf(CloudSessionSet(id = 99L, position = 0, draftKgText = "20", draftRepsText = "8", isCompleted = true))
                        )
                    )
                )
            ),
            workoutSets = listOf(
                CloudWorkoutSet(
                    sourceSessionId = 10L,
                    sourceSessionStartedAt = now - 3_600_000L,
                    sourceSessionTitle = "Upper Power",
                    exerciseName = "Weighted Pull Up",
                    muscleGroup = "BACK",
                    setNumber = 1,
                    reps = 8,
                    weightKg = 20.0,
                    isPersonalRecord = true,
                    loggedAt = now
                )
            ),
            personalRecords = listOf(
                CloudPersonalRecord(
                    exerciseName = "Weighted Pull Up",
                    sourceSessionId = 10L,
                    sourceSessionStartedAt = now - 3_600_000L,
                    weightKg = 20.0,
                    reps = 8,
                    achievedAt = now
                )
            ),
            moodLogs = listOf(CloudMoodLog(dateEpochDay = 20400L, moodScore = 5, stressLevel = 2, energyLevel = 5, loggedAt = now)),
            journalEntries = listOf(CloudJournalEntry(dateEpochDay = 20400L, content = "Locked in", createdAt = now)),
            sleepLogs = listOf(
                CloudSleepLog(
                    dateEpochDay = 20400L,
                    durationHours = 7.75,
                    qualityRating = 4,
                    bedtimeLabel = "10:45 PM",
                    wakeTimeLabel = "06:30 AM",
                    loggedAt = now,
                    dateKey = "2026-12-16"
                )
            ),
            habits = listOf(CloudHabit(id = 5L, title = "Creapure 5g", routineTime = "MORNING", createdAt = now)),
            habitLogs = listOf(CloudHabitLog(habitId = 5L, habitTitle = "Creapure 5g", dateEpochDay = 20400L, dateKey = "2026-12-16")),
            taskCategories = listOf(CloudTaskCategory(id = 2L, name = "Training", isSystemSeed = false)),
            tasks = listOf(
                CloudTask(
                    id = 8L,
                    title = "Order Magnesium Glycinate",
                    priority = "HIGH",
                    categoryName = "Training",
                    createdAt = now,
                    subtasks = listOf(CloudTaskSubTask(title = "Check 400mg dose", createdAt = now))
                )
            ),
            goals = listOf(CloudGoal(title = "Bench 100kg", createdAt = now)),
            focusSessions = listOf(CloudFocusSession(dateEpochDay = 20400L, label = "Deep Study", durationMinutes = 50, completedAt = now)),
            quickNotes = listOf(CloudQuickNote(content = "Warm up rotator cuff", createdAt = now)),
            aiMessages = listOf(
                CloudAiMessage(role = "user", content = "Analyze my week", createdAt = now),
                CloudAiMessage(
                    role = "assistant",
                    content = "Upper volume and sleep are peaking cleanly.",
                    sourceLabel = "ASTRA AI",
                    createdAt = now + 500L,
                    aiPayload = CloudAiMessagePayload(
                        citations = listOf(CloudAiCitation(title = "PubMed", url = "https://pubmed.ncbi.nlm.nih.gov/123", domain = "pubmed.ncbi.nlm.nih.gov")),
                        uiBlocksJson = listOf("""{"type":"macro_card","calories":2400}"""),
                        appActionsJson = listOf("""{"action":"log_water","amount_ml":500}"""),
                        appliedActionIndices = setOf(0)
                    )
                )
            )
        )

        val rawPayload = json.encodeToString(
            UserCloudVaultRow(
                userId = "user-krishna-1",
                schemaVersion = 1,
                snapshot = deviceASnapshot,
                lastDeviceId = "phone-pixel-9",
                updatedAt = Instant.ofEpochMilli(now).toString()
            )
        )
        val decoded = json.decodeFromString<UserCloudVaultRow>(rawPayload).snapshot

        assertTrue(decoded.hasMeaningfulData())
        assertEquals("Krishna", decoded.profile?.name)
        assertEquals("LBS", decoded.preferences?.preferredWeightUnit)
        assertEquals("STRONG", decoded.preferences?.electricPreferences?.hapticIntensity)
        assertFalse(decoded.preferences?.electricPreferences?.sparkParticlesEnabled ?: true)
        assertEquals("YOUTUBE_MUSIC", decoded.preferences?.musicPreferences?.preferredProvider)
        assertTrue(decoded.preferences?.reminderPreferences?.windDownRemindersEnabled == true)
        assertEquals(22, decoded.preferences?.reminderPreferences?.windDownHour)
        assertEquals(30, decoded.preferences?.reminderPreferences?.windDownMinute)
        assertEquals("https://astra-ai.example.trycloudflare.com", decoded.preferences?.aiCoachConfig?.serverBaseUrl)
        assertEquals(remotePhotoUrl, decoded.workoutSessions.single().photoRemoteUrl)
        assertEquals(1, decoded.personalRecords.size)
        assertEquals(1, decoded.foodLogs.size)
        assertEquals(1, decoded.waterLogs.size)
        assertEquals(1, decoded.sleepLogs.size)
        assertEquals(1, decoded.habits.size)
        assertEquals(1, decoded.tasks.size)
        assertEquals(2, decoded.aiMessages.size)
        val assistantPayload = decoded.aiMessages[1].aiPayload
        assertNotNull(assistantPayload)
        assertEquals(setOf(0), assistantPayload?.appliedActionIndices)
        assertEquals(1, assistantPayload?.citations?.size)
        assertEquals(1, assistantPayload?.uiBlocksJson?.size)
    }

    @Test
    fun `empty new device pulls cloud vault without overwriting or losing cloud data`() = runBlocking {
        val cloudRow = UserCloudVaultRow(
            userId = "user-1",
            snapshot = AstraCloudSnapshot(
                profile = CloudUserProfile(name = "Krishna", updatedAt = 5000L),
                preferences = CloudUserPreferences(profileSetupCompleted = true),
                workoutSessions = listOf(CloudWorkoutSession(id = 1L, title = "Leg Day", startedAt = 4000L, dateEpochDay = 20400L))
            ),
            lastDeviceId = "phone-a",
            updatedAt = "2026-12-16T08:00:00Z"
        )

        var appliedSnapshot: AstraCloudSnapshot? = null
        var mergeFlag: Boolean? = null
        var pushCount = 0
        var setupCompleted = false

        val deviceBAdapter = object : SignInSyncAdapter {
            override suspend fun fetchCloudVault(): UserCloudVaultRow = cloudRow
            override suspend fun hasMeaningfulLocalData(): Boolean = false
            override suspend fun applyCloudSnapshot(snapshot: AstraCloudSnapshot, mergeWithLocal: Boolean) {
                appliedSnapshot = snapshot
                mergeFlag = mergeWithLocal
            }
            override suspend fun exportLocalSnapshot(): AstraCloudSnapshot = AstraCloudSnapshot()
            override suspend fun pushCloudVault(snapshot: AstraCloudSnapshot, updatedAtIso: String) {
                pushCount++
            }
            override fun markProfileSetupCompleted(completed: Boolean) {
                setupCompleted = completed
            }
            override fun markSynced(timestampMillis: Long) = Unit
        }

        val synced = executeSignInSyncPlan(deviceBAdapter)
        assertTrue(synced)
        assertEquals(0, pushCount)
        assertEquals(false, mergeFlag)
        assertTrue(setupCompleted)
        assertEquals("Leg Day", appliedSnapshot?.workoutSessions?.single()?.title)
    }

    @Test
    fun `deletion tombstones delete workouts tasks and food logs across devices without resurrecting`() {
        val now = 2_000_000_000_000L
        val w1 = CloudWorkoutSession(id = 1L, dateEpochDay = 20400L, title = "Push Day", startedAt = 1_000L)
        val w2 = CloudWorkoutSession(id = 2L, dateEpochDay = 20401L, title = "Pull Day", startedAt = 2_000L)
        val w3OfflineB = CloudWorkoutSession(id = 3L, dateEpochDay = 20402L, title = "Leg Day", startedAt = 3_000L)

        val t1 = CloudTask(id = 10L, title = "Buy Whey", createdAt = 1_000L)
        val t2 = CloudTask(id = 11L, title = "Stretch Hips", createdAt = 2_000L)
        val t3OfflineB = CloudTask(id = 12L, title = "Meal Prep", createdAt = 3_000L)

        val f1 = CloudFoodLog(dateEpochDay = 20400L, mealType = "BREAKFAST", foodName = "Oats", calories = 300, loggedAt = 1_000L)
        val f2 = CloudFoodLog(dateEpochDay = 20400L, mealType = "LUNCH", foodName = "Dal Rice", calories = 520, loggedAt = 2_000L)

        val expiredTombstoneKey = CloudSyncTombstones.workoutKey(999L, "Old Deleted", 19000L)
        val staleTs = now - CloudSyncTombstones.MAX_AGE_MILLIS - 10_000L

        // Device A deletes w1, t1, f1 and syncs tombstones to Cloud
        val deviceAAfterDeletes = AstraCloudSnapshot(
            exportedAtMillis = now,
            deviceId = "phone-a",
            workoutSessions = listOf(w2),
            tasks = listOf(t2),
            foodLogs = listOf(f2),
            deletedRecordKeys = mapOf(
                CloudSyncTombstones.workoutKey(w1.startedAt, w1.title, w1.dateEpochDay) to (now - 1_000L),
                CloudSyncTombstones.taskKey(t1.title, t1.createdAt) to (now - 1_000L),
                CloudSyncTombstones.foodKey(f1.dateEpochDay, f1.mealType, f1.foodName, f1.loggedAt, f1.calories) to (now - 1_000L),
                expiredTombstoneKey to staleTs
            )
        )

        // Device B still had w1, t1, f1 locally PLUS added w3OfflineB & t3OfflineB while offline
        val deviceBLocalBeforeSync = AstraCloudSnapshot(
            exportedAtMillis = now - 5_000L,
            deviceId = "emulator-b",
            workoutSessions = listOf(w1, w2, w3OfflineB),
            tasks = listOf(t1, t2, t3OfflineB),
            foodLogs = listOf(f1, f2)
        )

        val merged = mergeCloudSnapshots(
            local = deviceBLocalBeforeSync,
            cloud = deviceAAfterDeletes,
            nowMillis = now
        )

        assertEquals(listOf("Pull Day", "Leg Day"), merged.workoutSessions.map { it.title })
        assertEquals(listOf("Stretch Hips", "Meal Prep"), merged.tasks.map { it.title })
        assertEquals(listOf("Dal Rice"), merged.foodLogs.map { it.foodName })
        assertFalse(expiredTombstoneKey in merged.deletedRecordKeys)
        assertEquals(3, merged.deletedRecordKeys.size)
    }

    @Test
    fun `sleep protection prevents emulator without usage access from overwriting phone auto sleep nights`() {
        val now = 2_000_000_000_000L
        val phoneNights = (1..5).map { idx ->
            CloudSleepLog(
                dateEpochDay = 20400L + idx,
                durationHours = 7.0 + idx * 0.2,
                qualityRating = 4,
                bedtimeLabel = "11:00 PM",
                wakeTimeLabel = "06:45 AM",
                loggedAt = now - 50_000L,
                dateKey = "2026-12-${10 + idx}",
                bedtimeMillis = now - 90_000L,
                wakeTimeMillis = now - 60_000L
            )
        }
        val phoneSnapshot = AstraCloudSnapshot(
            exportedAtMillis = now - 10_000L,
            deviceId = "phone-usage-ok",
            sleepLogs = phoneNights
        )

        // Emulator has NO Usage Access and even carries a bogus 0-hour placeholder with a NEWER loggedAt
        val emulatorSnapshot = AstraCloudSnapshot(
            exportedAtMillis = now,
            deviceId = "emulator-no-usage",
            sleepLogs = listOf(
                CloudSleepLog(
                    dateEpochDay = 20401L,
                    durationHours = 0.0,
                    qualityRating = 1,
                    loggedAt = now,
                    dateKey = "2026-12-11"
                )
            )
        )

        val mergedPhoneToEmu = mergeCloudSnapshots(local = emulatorSnapshot, cloud = phoneSnapshot, nowMillis = now)
        val mergedEmuToPhone = mergeCloudSnapshots(local = phoneSnapshot, cloud = emulatorSnapshot, nowMillis = now)

        assertEquals(5, mergedPhoneToEmu.sleepLogs.size)
        assertEquals(5, mergedEmuToPhone.sleepLogs.size)
        assertTrue(mergedPhoneToEmu.sleepLogs.all { it.durationHours >= 7.0 })
        assertTrue(mergedEmuToPhone.sleepLogs.all { it.durationHours >= 7.0 })
        val dec11 = mergedEmuToPhone.sleepLogs.first { it.dateKey == "2026-12-11" }
        assertEquals(7.2, dec11.durationHours, 0.001)
    }

    @Test
    fun `guest and cross account isolation prevent leakage across accounts`() = runBlocking {
        // 1. Storage namespace isolation
        assertEquals("astra_db_guest.db", UserSessionManager.databaseNameForUser("guest"))
        assertEquals("astra_db_user-alpha.db", UserSessionManager.databaseNameForUser("user-alpha"))
        assertEquals("astra_db_user-beta.db", UserSessionManager.databaseNameForUser("user-beta"))

        // 2. Cloud vault separation across Guest, Account A, Account B
        val remoteVaults = mutableMapOf<String, UserCloudVaultRow>(
            "user-alpha" to UserCloudVaultRow(
                userId = "user-alpha",
                snapshot = AstraCloudSnapshot(profile = CloudUserProfile(name = "Alpha Athlete", updatedAt = 100L))
            ),
            "user-beta" to UserCloudVaultRow(
                userId = "user-beta",
                snapshot = AstraCloudSnapshot(profile = CloudUserProfile(name = "Beta Athlete", updatedAt = 200L))
            )
        )

        var activeMode = AuthMode.NONE
        var persistedUserId = UserSessionManager.GUEST_USER_ID
        val stateMachine = AuthSessionStateMachine(
            getPersistedMode = { activeMode },
            setPersistedMode = { activeMode = it },
            clearPersistedGoogleSession = { persistedUserId = UserSessionManager.GUEST_USER_ID },
            onSwitchUserDb = { persistedUserId = it }
        )

        // Account Alpha signs in and pulls strictly Alpha's vault
        stateMachine.onAuthenticated(AuthState.Authenticated("user-alpha", "a@astra.app", "Alpha", null))
        var appliedBeta: AstraCloudSnapshot? = null
        val alphaRow = remoteVaults[persistedUserId]
        assertEquals("Alpha Athlete", alphaRow?.snapshot?.profile?.name)

        // Sign out and switch to Guest -> Guest never reads or writes cloud vaults
        stateMachine.signOut({}, {}, {})
        stateMachine.continueAsGuest()
        assertEquals(AuthMode.GUEST, activeMode)
        assertEquals(UserSessionManager.GUEST_USER_ID, persistedUserId)
        assertNull(remoteVaults[persistedUserId])

        // Sign in as Account Beta -> receives ONLY Beta's vault, never Alpha's
        stateMachine.onAuthenticated(AuthState.Authenticated("user-beta", "b@astra.app", "Beta", null))
        val syncedBeta = executeSignInSyncPlan(object : SignInSyncAdapter {
            override suspend fun fetchCloudVault(): UserCloudVaultRow? = remoteVaults[persistedUserId]
            override suspend fun hasMeaningfulLocalData(): Boolean = false
            override suspend fun applyCloudSnapshot(snapshot: AstraCloudSnapshot, mergeWithLocal: Boolean) {
                appliedBeta = snapshot
            }
            override suspend fun exportLocalSnapshot(): AstraCloudSnapshot = AstraCloudSnapshot()
            override suspend fun pushCloudVault(snapshot: AstraCloudSnapshot, updatedAtIso: String) = Unit
            override fun markProfileSetupCompleted(completed: Boolean) = Unit
            override fun markSynced(timestampMillis: Long) = Unit
        })

        assertTrue(syncedBeta)
        assertEquals("Beta Athlete", appliedBeta?.profile?.name)
        assertEquals("Alpha Athlete", remoteVaults["user-alpha"]?.snapshot?.profile?.name)
    }

    @Test
    fun `live playback row serializes cleanly and maps remote metadata for mini bar`() {
        val now = 1_765_500_000_000L
        val row = UserLivePlaybackRow(
            userId = "user-123",
            sourceDeviceId = "phone-pixel-9",
            sourceDeviceName = "Pixel 9",
            title = "Hanuman Chalisa",
            artist = "Hariharan",
            artworkUrl = "https://cdn.example.com/art_600.jpg",
            isPlaying = true,
            positionMs = 42_000L,
            durationMs = 580_000L,
            remoteCommand = REMOTE_CMD_PAUSE,
            commandId = 4L,
            handledCommandId = 3L,
            updatedAt = Instant.ofEpochMilli(now).toString()
        )

        val encoded = json.encodeToString(row)
        assertTrue(encoded.contains("\"source_device_id\""))
        assertTrue(encoded.contains("\"source_device_name\""))
        assertTrue(encoded.contains("\"artwork_url\""))
        assertTrue(encoded.contains("\"command_id\""))
        assertTrue(encoded.contains("\"handled_command_id\""))

        val decoded = json.decodeFromString<UserLivePlaybackRow>(encoded)
        assertEquals(row, decoded)

        val remote = resolveRemotePlaybackState(
            row = decoded,
            currentDeviceId = "emulator-tablet",
            nowMillis = now + 2_000L
        )
        assertNotNull(remote)
        val miniBarState = remote!!.toNowPlayingState()
        assertEquals("Hanuman Chalisa", miniBarState.title)
        assertEquals("Hariharan", miniBarState.artist)
        assertEquals("Pixel 9", miniBarState.providerLabel)
        assertEquals("https://cdn.example.com/art_600.jpg", miniBarState.artworkUrl)
        assertTrue(miniBarState.isPlaying)
        assertTrue(miniBarState.canPlayPause)
        assertTrue(miniBarState.canSkipNext)
        assertTrue(miniBarState.canSkipPrevious)
    }

    @Test
    fun `stale playback older than 10 minutes same device or cleared title is ignored`() {
        val now = 1_765_500_000_000L
        val staleRow = UserLivePlaybackRow(
            userId = "user-123",
            sourceDeviceId = "phone-a",
            sourceDeviceName = "Pixel 9",
            title = "Ashke",
            artist = "Babbu Maan",
            isPlaying = true,
            updatedAt = Instant.ofEpochMilli(now - LIVE_PLAYBACK_STALE_WINDOW_MS - 1_000L).toString()
        )
        assertNull(resolveRemotePlaybackState(staleRow, currentDeviceId = "device-b", nowMillis = now))

        val freshAtBoundary = staleRow.copy(
            updatedAt = Instant.ofEpochMilli(now - LIVE_PLAYBACK_STALE_WINDOW_MS + 1_000L).toString()
        )
        assertNotNull(resolveRemotePlaybackState(freshAtBoundary, currentDeviceId = "device-b", nowMillis = now))

        // Same device should never show its own row as remote playback
        assertNull(resolveRemotePlaybackState(freshAtBoundary, currentDeviceId = "phone-a", nowMillis = now))

        // Cleared title (stopped/dismissed) hides remote playback bar
        assertNull(resolveRemotePlaybackState(freshAtBoundary.copy(title = null, isPlaying = false), currentDeviceId = "device-b", nowMillis = now))
    }

    @Test
    fun `remote commands execute only on source device and deduplicate by command id`() {
        val cmdRow = UserLivePlaybackRow(
            userId = "user-123",
            sourceDeviceId = "phone-a",
            sourceDeviceName = "Pixel 9",
            title = "Hanuman Chalisa",
            remoteCommand = REMOTE_CMD_NEXT,
            commandId = 5L,
            updatedAt = "2026-12-17T05:00:00Z"
        )

        // Receiving device should never execute commands targeted to phone-a
        assertNull(extractPendingRemoteCommand(cmdRow, currentDeviceId = "device-b", lastHandledCommandId = 0L))

        // Source device executes command 5 once when lastHandledCommandId < 5
        val extracted = extractPendingRemoteCommand(cmdRow, currentDeviceId = "phone-a", lastHandledCommandId = 4L)
        assertEquals(REMOTE_CMD_NEXT to 5L, extracted)

        // Duplicate polls seeing the same or lower command_id must be ignored
        assertNull(extractPendingRemoteCommand(cmdRow, currentDeviceId = "phone-a", lastHandledCommandId = 5L))
        assertNull(extractPendingRemoteCommand(cmdRow.copy(commandId = 3L), currentDeviceId = "phone-a", lastHandledCommandId = 5L))

        // Blank command ignored even with higher command_id
        assertNull(extractPendingRemoteCommand(cmdRow.copy(remoteCommand = null, commandId = 6L), currentDeviceId = "phone-a", lastHandledCommandId = 5L))

        LivePlaybackSyncManager.stopAndClearSession()
        assertNull(LivePlaybackSyncManager.remotePlaybackState.value)
    }

    @Test
    fun `explicit play and pause commands are strictly idempotent`() {
        // PAUSE when already paused stays NO_OP (never accidentally resumes)
        assertEquals(PlaybackActionOp.NO_OP, resolveIdempotentPlaybackOp(REMOTE_CMD_PAUSE, currentlyPlaying = false))
        assertEquals(PlaybackActionOp.PAUSE, resolveIdempotentPlaybackOp(REMOTE_CMD_PAUSE, currentlyPlaying = true))

        // PLAY when already playing stays NO_OP (never accidentally pauses)
        assertEquals(PlaybackActionOp.NO_OP, resolveIdempotentPlaybackOp(REMOTE_CMD_PLAY, currentlyPlaying = true))
        assertEquals(PlaybackActionOp.PLAY, resolveIdempotentPlaybackOp(REMOTE_CMD_PLAY, currentlyPlaying = false))
    }

    @Test
    fun `optimistic lock ignores stale incoming rows until handled command id catches up or expires`() {
        val t0 = 1_765_500_000_000L
        val lock = PendingCommandLock(
            commandId = 10L,
            command = REMOTE_CMD_PAUSE,
            optimisticIsPlaying = false,
            issuedAtMillis = t0
        )

        val staleRow = UserLivePlaybackRow(
            userId = "user-123",
            sourceDeviceId = "phone-a",
            title = "Hanuman Chalisa",
            isPlaying = true,
            commandId = 10L,
            handledCommandId = 9L,
            updatedAt = Instant.ofEpochMilli(t0 + 100L).toString()
        )
        // Within 2.5s window with handled_command_id < pendingCommandId -> ignore stale flicker
        assertTrue(shouldIgnoreStaleRemoteRow(staleRow, lock, nowMillis = t0 + 800L))

        // Once source executes and writes handled_command_id == 10 -> accept immediately
        val confirmedRow = staleRow.copy(isPlaying = false, handledCommandId = 10L)
        assertFalse(shouldIgnoreStaleRemoteRow(confirmedRow, lock, nowMillis = t0 + 850L))

        // Safety timeout after 2.5s allows convergence even if command was dropped
        assertFalse(shouldIgnoreStaleRemoteRow(staleRow, lock, nowMillis = t0 + PENDING_COMMAND_EXPIRY_MS + 100L))
    }

    @Test
    fun `live playback state and commands are strictly isolated per authenticated user`() {
        val now = 1_765_500_000_000L
        val userARow = UserLivePlaybackRow(
            userId = "user-alpha",
            sourceDeviceId = "phone-alpha",
            sourceDeviceName = "Pixel Alpha",
            title = "Alpha Track",
            artist = "Artist A",
            isPlaying = true,
            remoteCommand = REMOTE_CMD_PAUSE,
            commandId = 7L,
            updatedAt = Instant.ofEpochMilli(now - 2_000L).toString()
        )

        // User B must never observe User A's live playback bar or execute User A's commands
        assertNull(
            resolveRemotePlaybackState(
                row = userARow,
                currentDeviceId = "tablet-beta",
                nowMillis = now,
                expectedUserId = "user-beta"
            )
        )
        assertNull(
            extractPendingRemoteCommand(
                row = userARow,
                currentDeviceId = "phone-alpha",
                lastHandledCommandId = 0L,
                expectedUserId = "user-beta"
            )
        )

        // Matching User A succeeds cleanly
        assertNotNull(
            resolveRemotePlaybackState(
                row = userARow,
                currentDeviceId = "tablet-beta",
                nowMillis = now,
                expectedUserId = "user-alpha"
            )
        )
    }

    @Test
    fun `clear data wipe with zero sync timestamp restores all modules and preferences without overwriting cloud`() = runBlocking {
        val t0 = 1_765_800_000_000L
        val remotePhoto = "user-krishna/workout_42_1765800000000.jpg"
        val originalCloudSnapshot = AstraCloudSnapshot(
            schemaVersion = 1,
            exportedAtMillis = t0,
            deviceId = "pixel-9-original",
            preferences = CloudUserPreferences(
                preferredWeightUnit = "LBS",
                preferredHeightUnit = "FT_IN",
                themeMode = "DARK",
                profileSetupCompleted = true,
                waterTargetOverrideMl = 3500,
                calorieTargetOverride = 2550,
                proteinTargetOverride = 180,
                electricPreferences = CloudElectricPreferences(
                    masterEnabled = true,
                    hapticsEnabled = true,
                    hapticIntensity = "STRONG",
                    sparkParticlesEnabled = true
                ),
                musicPreferences = CloudMusicPreferences(
                    preferredProvider = "YOUTUBE_MUSIC",
                    miniPlayerEnabled = true,
                    rememberMusicProvider = true
                ),
                reminderPreferences = CloudReminderPreferences(
                    hydrationRemindersEnabled = true,
                    mealRemindersEnabled = true,
                    workoutRemindersEnabled = true,
                    windDownRemindersEnabled = true,
                    windDownHour = 22,
                    windDownMinute = 15
                ),
                aiCoachConfig = CloudAiCoachConfig(
                    useSelfHostedAi = true,
                    serverBaseUrl = "https://coach.example.trycloudflare.com"
                )
            ),
            profile = CloudUserProfile(name = "Krishna", age = 26, heightCm = 178.0, currentWeightKg = 74.0, updatedAt = t0),
            foodLogs = listOf(CloudFoodLog(dateEpochDay = 20438L, mealType = "DINNER", foodName = "Paneer Tikka", calories = 420, proteinG = 32.0, loggedAt = t0)),
            waterLogs = listOf(CloudWaterLog(dateEpochDay = 20438L, amountMl = 1000, loggedAt = t0)),
            routines = listOf(CloudWorkoutPlan(id = 1L, name = "Pull Power")),
            workoutSessions = listOf(
                CloudWorkoutSession(
                    id = 42L,
                    dateEpochDay = 20438L,
                    title = "Pull Power",
                    startedAt = t0 - 3_600_000L,
                    completedAt = t0,
                    ownerUserId = "user-krishna",
                    photoRemoteUrl = remotePhoto,
                    photoSyncStatus = "UPLOADED"
                )
            ),
            personalRecords = listOf(CloudPersonalRecord(exerciseName = "Pull Up", weightKg = 25.0, reps = 8, achievedAt = t0)),
            sleepLogs = listOf(CloudSleepLog(dateEpochDay = 20438L, durationHours = 7.5, dateKey = "2026-12-17", loggedAt = t0)),
            habits = listOf(CloudHabit(id = 3L, title = "Creatine 5g", routineTime = "MORNING", createdAt = t0)),
            tasks = listOf(CloudTask(id = 7L, title = "Pack Gym Bag", priority = "HIGH", createdAt = t0)),
            aiMessages = listOf(CloudAiMessage(role = "assistant", content = "Ready for Pull Power.", createdAt = t0))
        )

        var cloudVault: UserCloudVaultRow? = UserCloudVaultRow(
            userId = "user-krishna",
            schemaVersion = 1,
            snapshot = originalCloudSnapshot,
            lastDeviceId = "pixel-9-original",
            updatedAt = Instant.ofEpochMilli(t0).toString()
        )

        // Simulate Android "Clear Data": local DB is wiped, preferences reset, lastCloudSyncedAtMillis = 0L
        var localSnapshot = AstraCloudSnapshot()
        var localLastSyncedAtMillis = 0L
        var localProfileSetupCompleted = false
        var cloudPushAttempts = 0

        val postClearDataAdapter = object : SignInSyncAdapter {
            override suspend fun fetchCloudVault(): UserCloudVaultRow? = cloudVault
            override suspend fun hasMeaningfulLocalData(): Boolean = localSnapshot.hasMeaningfulData()
            override suspend fun applyCloudSnapshot(snapshot: AstraCloudSnapshot, mergeWithLocal: Boolean) {
                assertFalse("Fresh post-Clear-Data restore must replace empty local state cleanly", mergeWithLocal)
                localSnapshot = snapshot
            }
            override suspend fun exportLocalSnapshot(): AstraCloudSnapshot = localSnapshot
            override suspend fun pushCloudVault(snapshot: AstraCloudSnapshot, updatedAtIso: String) {
                cloudPushAttempts++
                cloudVault = cloudVault?.copy(snapshot = snapshot, updatedAt = updatedAtIso)
            }
            override fun markProfileSetupCompleted(completed: Boolean) {
                localProfileSetupCompleted = completed
            }
            override fun markSynced(timestampMillis: Long) {
                localLastSyncedAtMillis = timestampMillis
            }
        }

        val restored = executeSignInSyncPlan(postClearDataAdapter, nowMillis = { t0 + 10_000L })

        // Verify full restoration and ZERO empty overwrites to cloud
        assertTrue(restored)
        assertEquals(0, cloudPushAttempts)
        assertEquals(t0, localLastSyncedAtMillis)
        assertTrue(localProfileSetupCompleted)
        assertEquals("Krishna", localSnapshot.profile?.name)
        assertEquals("LBS", localSnapshot.preferences?.preferredWeightUnit)
        assertEquals("DARK", localSnapshot.preferences?.themeMode)
        assertEquals("YOUTUBE_MUSIC", localSnapshot.preferences?.musicPreferences?.preferredProvider)
        assertEquals(1, localSnapshot.foodLogs.size)
        assertEquals(1, localSnapshot.waterLogs.size)
        assertEquals(1, localSnapshot.routines.size)
        assertEquals(remotePhoto, localSnapshot.workoutSessions.single().photoRemoteUrl)
        assertEquals(1, localSnapshot.personalRecords.size)
        assertEquals(1, localSnapshot.sleepLogs.size)
        assertEquals(1, localSnapshot.habits.size)
        assertEquals(1, localSnapshot.tasks.size)
        assertEquals(1, localSnapshot.aiMessages.size)
        assertEquals(originalCloudSnapshot, cloudVault?.snapshot)

        // Also verify completely brand-new user with no cloud vault & empty local DB does NOT push an empty vault
        cloudVault = null
        localSnapshot = AstraCloudSnapshot()
        var emptyUserPushCount = 0
        val emptyNewUserSynced = executeSignInSyncPlan(
            object : SignInSyncAdapter {
                override suspend fun fetchCloudVault(): UserCloudVaultRow? = null
                override suspend fun hasMeaningfulLocalData(): Boolean = false
                override suspend fun applyCloudSnapshot(snapshot: AstraCloudSnapshot, mergeWithLocal: Boolean) = Unit
                override suspend fun exportLocalSnapshot(): AstraCloudSnapshot = AstraCloudSnapshot()
                override suspend fun pushCloudVault(snapshot: AstraCloudSnapshot, updatedAtIso: String) {
                    emptyUserPushCount++
                }
                override fun markProfileSetupCompleted(completed: Boolean) = Unit
                override fun markSynced(timestampMillis: Long) = Unit
            }
        )
        assertFalse(emptyNewUserSynced)
        assertEquals(0, emptyUserPushCount)
    }
}
