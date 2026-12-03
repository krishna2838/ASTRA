package com.astra.app.data.local

import android.content.Context
import com.astra.app.data.local.entity.ExerciseEntity
import com.astra.app.data.model.MuscleGroup
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

@Serializable
private data class ExerciseJsonEntry(
    val name: String,
    val muscleGroup: String,
    val equipment: String,
    val formCue: String,
    val isBodyweight: Boolean = false,
    val gifUrl: String = "",
    val videoUrl: String = "",
    val instructions: String = ""
)

/**
 * Loads the bundled offline 898-exercise library from assets/exercises.json (Phase 6),
 * falling back to SeedData.initialExercises() if asset loading fails.
 */
object ExerciseDatasetLoader {

    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
    }

    fun parseJson(rawJson: String): List<ExerciseEntity> {
        val entries = json.decodeFromString<List<ExerciseJsonEntry>>(rawJson)
        return entries.map { item ->
            val group = runCatching { MuscleGroup.valueOf(item.muscleGroup.uppercase()) }
                .getOrDefault(MuscleGroup.FULL_BODY)
            ExerciseEntity(
                name = item.name.trim(),
                muscleGroup = group,
                equipment = item.equipment.trim(),
                formCue = item.formCue.trim(),
                isBodyweight = item.isBodyweight,
                gifUrl = item.gifUrl.trim(),
                videoUrl = item.videoUrl.trim(),
                instructions = item.instructions.trim()
            )
        }
    }

    fun loadFromAssets(context: Context): List<ExerciseEntity> {
        return runCatching {
            val raw = context.assets.open("exercises.json").bufferedReader().use { it.readText() }
            parseJson(raw)
        }.getOrElse {
            SeedData.initialExercises()
        }
    }
}
