package com.astra.app

import com.astra.app.data.local.entity.HabitEntity
import com.astra.app.data.local.entity.TaskEntity
import com.astra.app.data.local.entity.WorkoutSessionEntity
import com.astra.app.data.model.DockBadgeEventState
import com.astra.app.data.model.HabitStats
import com.astra.app.data.model.RoutineTime
import com.astra.app.data.model.TaskPriority
import com.astra.app.data.model.computeDockBadges
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class DockBadgeEventsTest {

    private val today = 20_800L

    @Test
    fun `blank slate shows zero badges across all tabs when no logs or events exist`() {
        val summary = computeDockBadges(
            todayEpoch = today,
            events = DockBadgeEventState(),
            activeSession = null,
            restTimerRunning = false,
            activeSessionHasPr = false,
            tasks = emptyList(),
            habitStats = emptyList()
        )
        assertFalse(summary.nutritionActive)
        assertFalse(summary.workoutsActive)
        assertFalse(summary.wellnessActive)
        assertEquals(0, summary.planPendingCount)
    }

    @Test
    fun `nutrition badge activates strictly on fired undismissed reminder today`() {
        val fired = computeDockBadges(
            todayEpoch = today,
            events = DockBadgeEventState(nutritionReminderFiredEpochDay = today),
            activeSession = null,
            restTimerRunning = false,
            activeSessionHasPr = false,
            tasks = emptyList(),
            habitStats = emptyList()
        )
        assertTrue(fired.nutritionActive)

        val dismissed = computeDockBadges(
            todayEpoch = today,
            events = DockBadgeEventState(
                nutritionReminderFiredEpochDay = today,
                nutritionReminderDismissedEpochDay = today
            ),
            activeSession = null,
            restTimerRunning = false,
            activeSessionHasPr = false,
            tasks = emptyList(),
            habitStats = emptyList()
        )
        assertFalse(dismissed.nutritionActive)
    }

    @Test
    fun `workouts and wellness and plan follow strict real event rules`() {
        val activeWorkout = WorkoutSessionEntity(id = 1L, dateEpochDay = today, title = "Push")
        val tasks = listOf(
            TaskEntity(id = 1L, title = "Buy whey", dueEpochDay = today, isCompleted = false, priority = TaskPriority.MEDIUM),
            TaskEntity(id = 2L, title = "Done task", dueEpochDay = today, isCompleted = true, priority = TaskPriority.LOW)
        )
        val habits = listOf(
            HabitStats(
                habit = HabitEntity(id = 1L, title = "Creatine", routineTime = RoutineTime.MORNING),
                completedToday = false,
                forgivingStreakDays = 2,
                resiliencePercent = 80,
                missedYesterdayPreserved = false
            )
        )

        val active = computeDockBadges(
            todayEpoch = today,
            events = DockBadgeEventState(sleepReportReadyEpochDay = today),
            activeSession = activeWorkout,
            restTimerRunning = false,
            activeSessionHasPr = false,
            tasks = tasks,
            habitStats = habits
        )
        assertTrue(active.workoutsActive)
        assertTrue(active.wellnessActive)
        assertEquals(2, active.planPendingCount)

        val wellnessViewed = computeDockBadges(
            todayEpoch = today,
            events = DockBadgeEventState(
                sleepReportReadyEpochDay = today,
                sleepReportViewedEpochDay = today
            ),
            activeSession = null,
            restTimerRunning = false,
            activeSessionHasPr = true,
            tasks = emptyList(),
            habitStats = emptyList()
        )
        assertTrue(wellnessViewed.workoutsActive)
        assertFalse(wellnessViewed.wellnessActive)
        assertEquals(0, wellnessViewed.planPendingCount)
    }
}
