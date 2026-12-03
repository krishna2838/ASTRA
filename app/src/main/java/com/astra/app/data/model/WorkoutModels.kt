package com.astra.app.data.model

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
    val exercises: List<RoutineExerciseDraft> = emptyList()
)

data class PendingWorkoutStartConflict(
    val newTitle: String,
    val newPlanId: Long?,
    val activeSessionTitle: String
)
