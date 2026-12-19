package com.astra.app.data.model

import com.astra.app.data.local.entity.ExerciseEntity
import com.astra.app.data.local.entity.WorkoutSessionEntity
import com.astra.app.data.local.entity.WorkoutSetEntity
import java.util.Locale
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.roundToInt

data class RoutineSetDraft(
    val clientId: Long,
    val kg: Double? = null,
    val repsMin: Int? = null,
    val repsMax: Int? = null
) {
    val isValid: Boolean
        get() {
            if (kg != null && kg < 0.0) return false
            if (repsMin != null && repsMin <= 0) return false
            if (repsMax != null && repsMax <= 0) return false
            if (repsMin != null && repsMax != null && repsMax < repsMin) return false
            return true
        }
}

data class RoutineExerciseDraft(
    val clientId: Long,
    val exerciseId: Long?,
    val nameSnapshot: String,
    val muscleGroup: MuscleGroup = MuscleGroup.CHEST,
    val equipmentSnapshot: String = "",
    val gifUrl: String = "",
    val localGifPath: String = "",
    val restSeconds: Int? = 90,
    val note: String = "",
    val repMode: RepMode = RepMode.FIXED,
    val sets: List<RoutineSetDraft> = listOf(RoutineSetDraft(clientId = 1L))
)

data class RoutineEditorDraft(
    val editingPlanId: Long? = null,
    val title: String = "",
    val subtitle: String = "",
    val isHomeFriendly: Boolean = false,
    val scheduleDays: Set<Int> = emptySet(),
    val exercises: List<RoutineExerciseDraft> = emptyList()
)

fun parseScheduleDaysCsv(csv: String): Set<Int> =
    csv.split(",").mapNotNull { it.trim().toIntOrNull()?.takeIf { d -> d in 0..6 } }.toSet()

fun formatScheduleDaysCsv(days: Set<Int>): String =
    days.filter { it in 0..6 }.sorted().joinToString(",")

fun formatScheduleDaysSummary(days: Set<Int>): String {
    val shortNames = listOf("Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat")
    return when {
        days.isEmpty() -> ""
        days == setOf(0, 1, 2, 3, 4, 5, 6) -> "Every day"
        days == setOf(1, 2, 3, 4, 5) -> "Weekdays"
        days == setOf(0, 6) -> "Weekends"
        else -> days.sorted().joinToString(" · ") { shortNames.getOrElse(it) { "" } }
    }
}

data class PendingWorkoutStartConflict(
    val newTitle: String,
    val newPlanId: Long?,
    val activeSessionTitle: String
)

/**
 * Automatic fuzzy exercise resolver for matching legacy CSV/routine exercise names
 * against the bundled exercises library without manual "Repair" badges.
 */
object ExerciseFuzzyMatcher {

    private val ALIAS_KEYWORDS: Map<String, List<String>> = mapOf(
        "pull ups assisted pull ups" to listOf("pullup", "pull up", "assisted pull"),
        "barbell bench press" to listOf("barbell bench press", "bench press barbell"),
        "incline dumbbell press" to listOf("incline dumbbell press", "dumbbell incline press"),
        "overhead dumbbell press" to listOf("dumbbell shoulder press", "overhead dumbbell press"),
        "lateral raises" to listOf("side lateral raise", "dumbbell lateral raise"),
        "tricep rope pushdown" to listOf("triceps pushdown rope", "tricep pushdown"),
        "barbell bent over row" to listOf("bent over barbell row", "barbell bent over row"),
        "lat pulldown" to listOf("lat pulldown", "wide grip lat pulldown"),
        "one arm dumbbell row" to listOf("one arm dumbbell row", "single arm dumbbell row"),
        "dumbbell bicep curls" to listOf("dumbbell bicep curl", "bicep curl dumbbell"),
        "barbell back squat" to listOf("barbell squat", "barbell full squat", "back squat"),
        "romanian deadlift rdl" to listOf("romanian deadlift", "rdl"),
        "bulgarian split squat" to listOf("bulgarian split squat", "split squat"),
        "standing calf raises" to listOf("standing calf raise"),
        "dead bug" to listOf("dead bug")
    )

    fun normalize(raw: String): String = raw
        .lowercase(Locale.US)
        .replace(Regex("[()\\[\\]/\\-_,.]+"), " ")
        .replace(Regex("\\s+"), " ")
        .trim()

    private fun tokenize(normalized: String): Set<String> = normalized
        .split(" ")
        .map { tok ->
            if (tok.length > 3 && tok.endsWith("s") && !tok.endsWith("ss")) tok.dropLast(1) else tok
        }
        .filter { it.isNotBlank() }
        .toSet()

    fun resolve(rawName: String, exercises: List<ExerciseEntity>): ExerciseEntity? {
        val trimmed = rawName.trim()
        if (trimmed.isBlank() || exercises.isEmpty()) return null

        val lower = trimmed.lowercase(Locale.US)
        val exact = exercises.filter { it.name.trim().lowercase(Locale.US) == lower }
        if (exact.isNotEmpty()) {
            return exact.sortedWith(compareByDescending<ExerciseEntity> { it.gifUrl.isNotBlank() }.thenBy { it.id })
                .first()
        }

        val normQuery = normalize(trimmed)
        val normExact = exercises.filter { normalize(it.name) == normQuery }
        if (normExact.isNotEmpty()) {
            return normExact.sortedWith(compareByDescending<ExerciseEntity> { it.gifUrl.isNotBlank() }.thenBy { it.id })
                .first()
        }

        val aliasHints = ALIAS_KEYWORDS[normQuery].orEmpty()
        for (hint in aliasHints) {
            val aliasHit = exercises.filter { normalize(it.name) == hint || normalize(it.name).contains(hint) }
                .minByOrNull { it.name.length }
            if (aliasHit != null) return aliasHit
        }

        val queryTokens = tokenize(normQuery)
        if (queryTokens.isEmpty()) return null

        var bestMatch: ExerciseEntity? = null
        var bestScore = 0.0
        for (candidate in exercises) {
            val candNorm = normalize(candidate.name)
            val candTokens = tokenize(candNorm)
            if (candTokens.isEmpty()) continue
            val overlap = queryTokens.intersect(candTokens).size
            if (overlap == 0) continue

            val jaccard = overlap.toDouble() / queryTokens.union(candTokens).size.toDouble()
            val recall = overlap.toDouble() / queryTokens.size.toDouble()
            val containsBonus = if (candNorm.contains(normQuery) || normQuery.contains(candNorm)) 0.25 else 0.0
            val score = (0.55 * jaccard) + (0.45 * recall) + containsBonus
            if (score > bestScore) {
                bestScore = score
                bestMatch = candidate
            }
        }
        return if (bestScore >= 0.45) bestMatch else null
    }
}

data class PersonalRecordEvaluation(
    val isPersonalRecord: Boolean,
    val detailLabel: String,
    val estimated1RmKg: Double,
    val weightKg: Double,
    val setVolumeKg: Double
)

/**
 * Evaluates weight, set volume (kg * reps), and Epley 1RM against historical sets.
 */
object PersonalRecordEngine {

    private fun fmtKg(v: Double): String {
        val rounded = (v * 10.0).roundToInt() / 10.0
        return if (abs(rounded - rounded.roundToInt()) < 0.05) {
            rounded.roundToInt().toString()
        } else {
            String.format(Locale.US, "%.1f", rounded)
        }
    }

    fun evaluateSet(
        weightKg: Double,
        reps: Int,
        isBodyweight: Boolean,
        priorSets: List<WorkoutSetEntity>
    ): PersonalRecordEvaluation {
        val safeReps = max(1, reps)
        val safeWeight = max(0.0, weightKg)
        val curVolume = safeWeight * safeReps
        val cur1Rm = if (isBodyweight && safeWeight <= 0.0) {
            safeReps.toDouble()
        } else {
            HealthCalculations.estimateOneRepMax(safeWeight, safeReps)
        }

        if (priorSets.isEmpty()) {
            return PersonalRecordEvaluation(
                isPersonalRecord = false,
                detailLabel = "",
                estimated1RmKg = cur1Rm,
                weightKg = safeWeight,
                setVolumeKg = curVolume
            )
        }

        val isUnweightedBw = isBodyweight && safeWeight <= 0.0
        val comparableSets = if (isUnweightedBw) {
            priorSets.filter { it.weightKg <= 0.0 }
        } else {
            priorSets.filter { it.weightKg > 0.0 }
        }
        val prevMaxWeight = priorSets.maxOf { it.weightKg }
        val prevMaxVol = priorSets.maxOf { it.weightKg * it.reps }
        val prevMax1Rm = if (comparableSets.isEmpty()) {
            0.0
        } else {
            comparableSets.maxOf { prev ->
                if (isUnweightedBw) {
                    prev.reps.toDouble()
                } else {
                    HealthCalculations.estimateOneRepMax(prev.weightKg, prev.reps)
                }
            }
        }

        val weightPr = safeWeight > 0.0 && safeWeight > prevMaxWeight + 0.01
        val volumePr = curVolume > 0.0 && curVolume > prevMaxVol + 0.01
        val epleyPr = comparableSets.isNotEmpty() && cur1Rm > prevMax1Rm + 0.01

        val label = when {
            weightPr -> "+${fmtKg(safeWeight - prevMaxWeight)} kg"
            volumePr -> "Best Vol"
            epleyPr -> if (isUnweightedBw) "$safeReps reps" else "+${fmtKg(cur1Rm - prevMax1Rm)} 1RM"
            else -> ""
        }

        return PersonalRecordEvaluation(
            isPersonalRecord = weightPr || volumePr || epleyPr,
            detailLabel = label,
            estimated1RmKg = cur1Rm,
            weightKg = safeWeight,
            setVolumeKg = curVolume
        )
    }
}

data class ExerciseSessionHistoryGroup(
    val sessionId: Long,
    val sessionTitle: String,
    val dateEpochDay: Long,
    val completedAt: Long,
    val sets: List<WorkoutSetEntity>
)

data class ExerciseRecordSummary(
    val exerciseKey: String,
    val exerciseId: Long,
    val exerciseName: String,
    val muscleGroup: MuscleGroup,
    val heaviestWeightKg: Double,
    val bestSetVolumeKg: Double,
    val bestSetLabel: String,
    val estimated1RmKg: Double,
    val totalSets: Int,
    val totalPrs: Int,
    val sessions: List<ExerciseSessionHistoryGroup>
)

object WorkoutHistoryCalculator {

    fun buildExerciseRecords(
        exerciseId: Long,
        exerciseName: String,
        allSets: List<WorkoutSetEntity>,
        sessions: List<WorkoutSessionEntity>
    ): ExerciseRecordSummary? {
        val completedMap = sessions.filter { it.completedAt != null }.associateBy { it.id }
        val matchingSets = allSets.filter { set ->
            set.sessionId in completedMap && (
                (exerciseId > 0L && set.exerciseId == exerciseId) ||
                    set.exerciseName.equals(exerciseName, ignoreCase = true)
                )
        }
        if (matchingSets.isEmpty()) return null

        val heaviest = matchingSets.maxBy { it.weightKg }
        val bestVolSet = matchingSets.maxBy { it.weightKg * it.reps }
        val best1Rm = matchingSets.maxOf { set ->
            if (set.weightKg <= 0.0) set.reps.toDouble() else HealthCalculations.estimateOneRepMax(set.weightKg, set.reps)
        }
        val bestVolLabel = if (bestVolSet.weightKg > 0.0) {
            val w = if (abs(bestVolSet.weightKg - bestVolSet.weightKg.roundToInt()) < 0.05) {
                bestVolSet.weightKg.roundToInt().toString()
            } else {
                String.format(Locale.US, "%.1f", bestVolSet.weightKg)
            }
            "$w kg × ${bestVolSet.reps}"
        } else {
            "BW × ${bestVolSet.reps}"
        }

        val grouped = matchingSets
            .groupBy { it.sessionId }
            .mapNotNull { (sessId, sets) ->
                val sess = completedMap[sessId] ?: return@mapNotNull null
                ExerciseSessionHistoryGroup(
                    sessionId = sess.id,
                    sessionTitle = sess.title,
                    dateEpochDay = sess.dateEpochDay,
                    completedAt = sess.completedAt ?: sess.startedAt,
                    sets = sets.sortedBy { it.setNumber }
                )
            }
            .sortedByDescending { it.completedAt }

        return ExerciseRecordSummary(
            exerciseKey = if (exerciseId > 0L) "id:$exerciseId" else "name:${exerciseName.lowercase(Locale.US)}",
            exerciseId = exerciseId,
            exerciseName = matchingSets.first().exerciseName,
            muscleGroup = matchingSets.first().muscleGroup,
            heaviestWeightKg = heaviest.weightKg,
            bestSetVolumeKg = bestVolSet.weightKg * bestVolSet.reps,
            bestSetLabel = bestVolLabel,
            estimated1RmKg = best1Rm,
            totalSets = matchingSets.size,
            totalPrs = matchingSets.count { it.isPersonalRecord },
            sessions = grouped
        )
    }

    fun emptySummary(
        exerciseId: Long,
        exerciseName: String,
        muscleGroup: MuscleGroup = MuscleGroup.CHEST
    ): ExerciseRecordSummary = ExerciseRecordSummary(
        exerciseKey = if (exerciseId > 0L) "id:$exerciseId" else "name:${exerciseName.lowercase(Locale.US)}",
        exerciseId = exerciseId,
        exerciseName = exerciseName,
        muscleGroup = muscleGroup,
        heaviestWeightKg = 0.0,
        bestSetVolumeKg = 0.0,
        bestSetLabel = "—",
        estimated1RmKg = 0.0,
        totalSets = 0,
        totalPrs = 0,
        sessions = emptyList()
    )

    fun buildAllExerciseSummaries(
        allSets: List<WorkoutSetEntity>,
        sessions: List<WorkoutSessionEntity>
    ): List<ExerciseRecordSummary> {
        val completedIds = sessions.filter { it.completedAt != null }.map { it.id }.toSet()
        val distinctExercises = allSets
            .filter { it.sessionId in completedIds }
            .distinctBy { if (it.exerciseId > 0L) "id:${it.exerciseId}" else "name:${it.exerciseName.lowercase(Locale.US)}" }

        return distinctExercises.mapNotNull { sample ->
            buildExerciseRecords(
                exerciseId = sample.exerciseId,
                exerciseName = sample.exerciseName,
                allSets = allSets,
                sessions = sessions
            )
        }.sortedByDescending { it.totalSets }
    }
}
