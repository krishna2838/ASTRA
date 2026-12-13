package com.astra.app

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.astra.app.data.ai.AstraAiActionExecutor
import com.astra.app.data.local.AstraDatabase
import com.astra.app.data.local.entity.ExerciseEntity
import com.astra.app.data.model.MuscleGroup
import com.astra.app.data.repository.AstraRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import java.time.LocalDate

@RunWith(AndroidJUnit4::class)
class AstraAiActionExecutorTest {

    private lateinit var db: AstraDatabase
    private lateinit var repo: AstraRepository

    @Before
    fun setup() {
        val ctx = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(ctx, AstraDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        repo = AstraRepository(db)
    }

    @After
    fun tearDown() {
        db.close()
    }

    @Test
    fun executesAllSixActionTypesAndWritesRealEntitiesToRoom() = runBlocking {
        val exId = db.workoutDao().insertExercise(
            ExerciseEntity(
                name = "Incline Bench Press (Dumbbell)",
                muscleGroup = MuscleGroup.CHEST,
                equipment = "Dumbbell",
                formCue = "Controlled descent"
            )
        )
        val catalog = db.workoutDao().getAllExercisesOnce()
        val today = LocalDate.of(2026, 12, 12).toEpochDay()

        val routineAction = AstraAiActionExecutor.parseAction(
            """{"action_type":"create_routine","name":"AI Upper Push","days":[1,4],"exercises":[{"name":"Incline Bench Press","sets":4,"reps":10,"rest_sec":90}]}"""
        )!!
        val foodAction = AstraAiActionExecutor.parseAction(
            """{"action_type":"log_food_entry","name":"Greek Yogurt + Whey","calories":320,"protein":38,"carbs":18,"fats":8,"meal_type":"SNACK"}"""
        )!!
        val waterAction = AstraAiActionExecutor.parseAction(
            """{"action_type":"log_water","amount_ml":500}"""
        )!!
        val taskAction = AstraAiActionExecutor.parseAction(
            """{"action_type":"add_planner_task","title":"Stretch hip flexors","due_date":"2026-12-12","priority":"HIGH"}"""
        )!!
        val habitAction = AstraAiActionExecutor.parseAction(
            """{"action_type":"add_habit","title":"5g Creatine"}"""
        )!!
        val macroAction = AstraAiActionExecutor.parseAction(
            """{"action_type":"update_macro_targets","calories":2400,"protein":175,"carbs":255,"fats":75}"""
        )!!

        listOf(routineAction, foodAction, waterAction, taskAction, habitAction, macroAction).forEach { act ->
            val res = AstraAiActionExecutor.execute(act, repo, catalog, todayEpochDay = today)
            assertTrue(res.toastMessage, res.success)
        }

        val routines = repo.routinesWithExercises.first()
        assertEquals(1, routines.size)
        assertEquals("AI Upper Push", routines.first().plan.name)
        assertEquals(exId, routines.first().exercises.first().exercise.exerciseId)

        val foods = repo.observeFoodLogsForDay(today).first()
        assertEquals(1, foods.size)
        assertEquals("Greek Yogurt + Whey", foods.first().foodName)
        assertEquals(320, foods.first().calories)

        val water = repo.allWaterLogs.first().filter { it.dateEpochDay == today }
        assertEquals(500, water.sumOf { it.amountMl })

        val tasks = repo.tasks.first()
        assertEquals(1, tasks.size)
        assertEquals("Stretch hip flexors", tasks.first().title)

        val habits = repo.habits.first()
        assertEquals(1, habits.size)
        assertEquals("5g Creatine", habits.first().title)

        val goalHistory = repo.nutritionGoalHistory.first()
        assertNotNull(goalHistory.firstOrNull())
        assertEquals(2400, goalHistory.first().calorieTarget)
        assertEquals(175, goalHistory.first().proteinTargetG)
    }
}
