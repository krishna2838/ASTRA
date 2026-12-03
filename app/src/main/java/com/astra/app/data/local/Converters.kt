package com.astra.app.data.local

import androidx.room.TypeConverter
import com.astra.app.data.model.ActivityLevel
import com.astra.app.data.model.FitnessGoal
import com.astra.app.data.model.Gender
import com.astra.app.data.model.GoalCategory
import com.astra.app.data.model.JournalType
import com.astra.app.data.model.MealType
import com.astra.app.data.model.MuscleGroup
import com.astra.app.data.model.RepMode
import com.astra.app.data.model.RoutineTime
import com.astra.app.data.model.TaskPriority
import com.astra.app.data.model.ThemeMode

class Converters {
    @TypeConverter fun fromGender(value: Gender): String = value.name
    @TypeConverter fun toGender(value: String): Gender = Gender.valueOf(value)

    @TypeConverter fun fromActivityLevel(value: ActivityLevel): String = value.name
    @TypeConverter fun toActivityLevel(value: String): ActivityLevel = ActivityLevel.valueOf(value)

    @TypeConverter fun fromFitnessGoal(value: FitnessGoal): String = value.name
    @TypeConverter fun toFitnessGoal(value: String): FitnessGoal = FitnessGoal.valueOf(value)

    @TypeConverter fun fromMealType(value: MealType): String = value.name
    @TypeConverter fun toMealType(value: String): MealType = MealType.valueOf(value)

    @TypeConverter fun fromMuscleGroup(value: MuscleGroup): String = value.name
    @TypeConverter fun toMuscleGroup(value: String): MuscleGroup = MuscleGroup.valueOf(value)

    @TypeConverter fun fromRepMode(value: RepMode): String = value.name
    @TypeConverter fun toRepMode(value: String): RepMode = RepMode.valueOf(value)

    @TypeConverter fun fromThemeMode(value: ThemeMode): String = value.name
    @TypeConverter fun toThemeMode(value: String): ThemeMode = ThemeMode.valueOf(value)

    @TypeConverter fun fromRoutineTime(value: RoutineTime): String = value.name
    @TypeConverter fun toRoutineTime(value: String): RoutineTime = RoutineTime.valueOf(value)

    @TypeConverter fun fromJournalType(value: JournalType): String = value.name
    @TypeConverter fun toJournalType(value: String): JournalType = JournalType.valueOf(value)

    @TypeConverter fun fromTaskPriority(value: TaskPriority): String = value.name
    @TypeConverter fun toTaskPriority(value: String): TaskPriority = TaskPriority.valueOf(value)

    @TypeConverter fun fromGoalCategory(value: GoalCategory): String = value.name
    @TypeConverter fun toGoalCategory(value: String): GoalCategory = GoalCategory.valueOf(value)
}
