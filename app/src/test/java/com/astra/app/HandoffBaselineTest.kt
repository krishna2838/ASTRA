package com.astra.app

import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/**
 * Phase 00 baseline fixtures & Room v5 schema guardrails for the handoff overhaul.
 */
class HandoffBaselineTest {

    private fun resolveSchemaFile(): File {
        val candidates = listOf(
            File("schemas/com.astra.app.data.local.AstraDatabase/5.json"),
            File("app/schemas/com.astra.app.data.local.AstraDatabase/5.json")
        )
        return candidates.firstOrNull { it.exists() }
            ?: error("Room v5 schema file not found from ${File(".").absolutePath}")
    }

    @Test
    fun roomV5SchemaBaselineIsPresentAndIntact() {
        val schemaJson = JSONObject(resolveSchemaFile().readText())
        val db = schemaJson.getJSONObject("database")
        assertEquals(5, db.getInt("version"))

        val entities = db.getJSONArray("entities")
        val tableNames = (0 until entities.length()).map { idx ->
            entities.getJSONObject(idx).getString("tableName")
        }.toSet()

        val expectedCoreTables = setOf(
            "user_profile",
            "weight_logs",
            "food_items",
            "food_logs",
            "water_logs",
            "exercises",
            "workout_plans",
            "workout_sessions",
            "workout_sets",
            "tasks",
            "goals",
            "goal_subtasks",
            "focus_sessions"
        )
        assertTrue(
            "Missing baseline tables: ${expectedCoreTables - tableNames}",
            tableNames.containsAll(expectedCoreTables)
        )
    }

    @Test
    fun phase00QaFixtureMathConstantsAreConsistent() {
        // Routine fixture ("Upper A"): 12 kg x 11 reps -> 132 kg volume
        assertEquals(132, 12 * 11)

        // Planner fixture: 3 completed / 4 total due = 75%, weekly focus = 25 + 20 = 45m
        val completed = 3
        val total = 4
        assertEquals(75, (completed * 100) / total)
        assertEquals(45, 25 + 20)

        // Nutrition fixture: (170*2) + 100 = 440 kcal intake; 440 - 100 exercise = 340 net
        val intakeKcal = (170 * 2) + 100
        val netKcal = intakeKcal - 100
        val proteinG = (8 * 2) + 0
        val carbsG = (21 * 2) + 25
        val fatG = (6 * 2) + 0
        assertEquals(440, intakeKcal)
        assertEquals(340, netKcal)
        assertEquals(16, proteinG)
        assertEquals(67, carbsG)
        assertEquals(12, fatG)

        val macroEnergy = (4 * carbsG) + (4 * proteinG) + (9 * fatG)
        assertEquals(440, macroEnergy)
    }
}
