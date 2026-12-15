package com.astra.app.data.model

enum class Gender(val label: String) {
    MALE("Male"),
    FEMALE("Female"),
    OTHER("Other")
}

enum class ActivityLevel(
    val label: String,
    val shortLabel: String,
    val multiplier: Double,
    val waterBonusMl: Int
) {
    SEDENTARY("Sedentary (desk job, little exercise)", "Sedentary", 1.2, 0),
    LIGHT("Lightly Active (1-3 workouts/week)", "Light", 1.375, 250),
    MODERATE("Moderately Active (3-5 workouts/week)", "Moderate", 1.55, 500),
    ACTIVE("Very Active (6-7 workouts/week)", "Active", 1.725, 750),
    VERY_ACTIVE("Athlete / Physical Job", "Athlete", 1.9, 1000)
}

enum class FitnessGoal(
    val label: String,
    val calorieDelta: Int,
    val proteinPerKg: Double,
    val fatShare: Double
) {
    CUT("Lose Fat", -450, 2.0, 0.25),
    BULK("Build Muscle", 300, 1.9, 0.25),
    RECOMP("Body Recomp", -150, 2.0, 0.25),
    MAINTAIN("Maintain", 0, 1.8, 0.28)
}

enum class MealType(val label: String) {
    BREAKFAST("Breakfast"),
    LUNCH("Lunch"),
    DINNER("Dinner"),
    SNACK("Snacks")
}

enum class MuscleGroup(val label: String) {
    CHEST("Chest"),
    BACK("Back"),
    LEGS("Legs"),
    SHOULDERS("Shoulders"),
    ARMS("Arms"),
    CORE("Core"),
    CARDIO("Cardio"),
    FULL_BODY("Full Body")
}

enum class RepMode {
    FIXED,
    RANGE
}

enum class ThemeMode(val label: String) {
    SYSTEM("System"),
    DARK("Dark"),
    LIGHT("Light")
}

enum class RoutineTime(val label: String) {
    MORNING("Morning"),
    ANYTIME("Anytime"),
    EVENING("Evening")
}

enum class JournalType(val label: String) {
    JOURNAL("Journal"),
    GRATITUDE("Gratitude"),
    STRESS_CHECK("Stress Check-In")
}

enum class BreathingPattern(
    val title: String,
    val subtitle: String,
    val inhaleSec: Int,
    val holdAfterInhaleSec: Int,
    val exhaleSec: Int,
    val holdAfterExhaleSec: Int
) {
    BOX("Box Breathing (4-4-4-4)", "Calms nervous system & sharpens focus", 4, 4, 4, 4),
    FOUR_SEVEN_EIGHT("4-7-8 Relax", "Ideal for wind-down & pre-sleep anxiety", 4, 7, 8, 0),
    NSDR("NSDR Reset", "Deep non-sleep rest & vagal down-regulation", 4, 2, 6, 2)
}

enum class TaskPriority(val label: String, val sortOrder: Int) {
    HIGH("High", 0),
    MEDIUM("Medium", 1),
    LOW("Low", 2)
}

enum class TaskSortOption(val label: String) {
    DUE_DATE("Due Date & Time"),
    PRIORITY("Priority"),
    FLAGGED("Flagged First"),
    CREATED("Newest Created"),
    TITLE("Title (A-Z)")
}

enum class GoalCategory(val label: String) {
    FITNESS("Fitness"),
    CAREER("Career / Coding"),
    ACADEMIC("College / Study"),
    PERSONAL("Personal")
}


