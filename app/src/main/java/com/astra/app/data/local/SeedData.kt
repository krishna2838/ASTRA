package com.astra.app.data.local

import com.astra.app.data.local.entity.ExerciseEntity
import com.astra.app.data.local.entity.FoodItemEntity
import com.astra.app.data.local.entity.HabitEntity
import com.astra.app.data.local.entity.WorkoutPlanEntity
import com.astra.app.data.model.MuscleGroup
import com.astra.app.data.model.RoutineTime

/**
 * Read-only offline food lookup catalog (Indian home/restaurant foods + whole foods),
 * fallback exercise catalog (used only if assets/exercises.json fails to parse),
 * journal prompts, and opt-in template definitions.
 *
 * Blank Slate Real Mode (Phase 1): habits, routines, tasks, and logs start at 0 items and are
 * NEVER automatically seeded on startup or database reopen.
 */
object SeedData {

    fun initialFoodItems(): List<FoodItemEntity> = listOf(
        // Indian Staples & Meals
        FoodItemEntity(
            name = "Whole Wheat Roti / Chapati",
            category = "Indian Breads",
            servingLabel = "1 medium roti (35g)",
            servingGrams = 35,
            calories = 104,
            proteinG = 3.1,
            carbsG = 21.0,
            fatG = 0.8,
            fiberG = 2.8,
            sugarG = 0.4,
            sodiumMg = 95,
            isIndianFood = true
        ),
        FoodItemEntity(
            name = "Toor Dal Tadka",
            category = "Dal & Lentils",
            servingLabel = "1 katori (150g)",
            servingGrams = 150,
            calories = 168,
            proteinG = 8.4,
            carbsG = 22.5,
            fatG = 4.6,
            fiberG = 5.1,
            sugarG = 1.2,
            sodiumMg = 320,
            isIndianFood = true
        ),
        FoodItemEntity(
            name = "Moong Dal (Yellow)",
            category = "Dal & Lentils",
            servingLabel = "1 katori (150g)",
            servingGrams = 150,
            calories = 148,
            proteinG = 9.2,
            carbsG = 20.0,
            fatG = 3.2,
            fiberG = 4.5,
            sugarG = 1.0,
            sodiumMg = 290,
            isIndianFood = true
        ),
        FoodItemEntity(
            name = "Steamed Basmati Rice",
            category = "Rice & Grains",
            servingLabel = "1 katori cooked (150g)",
            servingGrams = 150,
            calories = 195,
            proteinG = 4.0,
            carbsG = 42.5,
            fatG = 0.4,
            fiberG = 0.7,
            sugarG = 0.1,
            sodiumMg = 5,
            isIndianFood = true
        ),
        FoodItemEntity(
            name = "Rajma Masala",
            category = "Dal & Lentils",
            servingLabel = "1 bowl (200g)",
            servingGrams = 200,
            calories = 245,
            proteinG = 11.5,
            carbsG = 34.0,
            fatG = 6.5,
            fiberG = 8.5,
            sugarG = 2.8,
            sodiumMg = 460,
            isIndianFood = true
        ),
        FoodItemEntity(
            name = "Chole (Chickpea Curry)",
            category = "Dal & Lentils",
            servingLabel = "1 bowl (200g)",
            servingGrams = 200,
            calories = 265,
            proteinG = 11.0,
            carbsG = 36.0,
            fatG = 8.0,
            fiberG = 7.8,
            sugarG = 3.2,
            sodiumMg = 490,
            isIndianFood = true
        ),
        FoodItemEntity(
            name = "Paneer Bhurji",
            category = "Indian Mains",
            servingLabel = "1 bowl (150g)",
            servingGrams = 150,
            calories = 315,
            proteinG = 18.5,
            carbsG = 6.2,
            fatG = 24.0,
            fiberG = 1.2,
            sugarG = 2.1,
            sodiumMg = 380,
            isIndianFood = true
        ),
        FoodItemEntity(
            name = "Palak Paneer",
            category = "Indian Mains",
            servingLabel = "1 bowl (200g)",
            servingGrams = 200,
            calories = 290,
            proteinG = 15.0,
            carbsG = 10.5,
            fatG = 21.0,
            fiberG = 3.6,
            sugarG = 2.5,
            sodiumMg = 420,
            isIndianFood = true
        ),
        FoodItemEntity(
            name = "Home-Style Chicken Curry",
            category = "Indian Mains",
            servingLabel = "1 bowl (200g)",
            servingGrams = 200,
            calories = 310,
            proteinG = 28.0,
            carbsG = 8.5,
            fatG = 18.0,
            fiberG = 1.8,
            sugarG = 2.4,
            sodiumMg = 510,
            isIndianFood = true
        ),
        FoodItemEntity(
            name = "Aloo Gobi Sabzi",
            category = "Sabzi & Veg",
            servingLabel = "1 katori (150g)",
            servingGrams = 150,
            calories = 155,
            proteinG = 3.5,
            carbsG = 20.5,
            fatG = 6.8,
            fiberG = 3.8,
            sugarG = 2.2,
            sodiumMg = 340,
            isIndianFood = true
        ),
        FoodItemEntity(
            name = "Bhindi Masala",
            category = "Sabzi & Veg",
            servingLabel = "1 katori (140g)",
            servingGrams = 140,
            calories = 135,
            proteinG = 3.0,
            carbsG = 14.0,
            fatG = 7.4,
            fiberG = 4.2,
            sugarG = 2.5,
            sodiumMg = 310,
            isIndianFood = true
        ),
        FoodItemEntity(
            name = "Kanda Poha",
            category = "Indian Breakfast",
            servingLabel = "1 plate (180g)",
            servingGrams = 180,
            calories = 250,
            proteinG = 5.2,
            carbsG = 41.0,
            fatG = 7.0,
            fiberG = 2.6,
            sugarG = 1.8,
            sodiumMg = 390,
            isIndianFood = true
        ),
        FoodItemEntity(
            name = "Steamed Idli with Sambar",
            category = "Indian Breakfast",
            servingLabel = "2 idlis + 1 katori sambar",
            servingGrams = 220,
            calories = 215,
            proteinG = 7.8,
            carbsG = 39.5,
            fatG = 2.4,
            fiberG = 3.4,
            sugarG = 2.0,
            sodiumMg = 410,
            isIndianFood = true
        ),
        FoodItemEntity(
            name = "Plain Dosa",
            category = "Indian Breakfast",
            servingLabel = "1 medium dosa (100g)",
            servingGrams = 100,
            calories = 168,
            proteinG = 4.2,
            carbsG = 29.0,
            fatG = 3.8,
            fiberG = 1.4,
            sugarG = 0.5,
            sodiumMg = 240,
            isIndianFood = true
        ),
        FoodItemEntity(
            name = "Vegetable Upma",
            category = "Indian Breakfast",
            servingLabel = "1 bowl (180g)",
            servingGrams = 180,
            calories = 235,
            proteinG = 5.5,
            carbsG = 37.0,
            fatG = 7.2,
            fiberG = 2.9,
            sugarG = 1.5,
            sodiumMg = 360,
            isIndianFood = true
        ),
        FoodItemEntity(
            name = "Moong Sprouts Chaat",
            category = "Indian Snacks",
            servingLabel = "1 bowl (120g)",
            servingGrams = 120,
            calories = 128,
            proteinG = 8.8,
            carbsG = 19.5,
            fatG = 1.4,
            fiberG = 5.0,
            sugarG = 2.1,
            sodiumMg = 210,
            isIndianFood = true
        ),
        FoodItemEntity(
            name = "Fresh Curd / Dahi",
            category = "Dairy",
            servingLabel = "1 katori (150g)",
            servingGrams = 150,
            calories = 98,
            proteinG = 5.4,
            carbsG = 7.0,
            fatG = 5.2,
            fiberG = 0.0,
            sugarG = 6.5,
            sodiumMg = 70,
            isIndianFood = true
        ),
        FoodItemEntity(
            name = "Paneer Tikka (Grilled)",
            category = "Indian Mains",
            servingLabel = "6 pieces (150g)",
            servingGrams = 150,
            calories = 285,
            proteinG = 20.5,
            carbsG = 5.5,
            fatG = 20.0,
            fiberG = 0.8,
            sugarG = 1.5,
            sodiumMg = 430,
            isIndianFood = true
        ),
        FoodItemEntity(
            name = "Masala Chai (Low Sugar)",
            category = "Beverages",
            servingLabel = "1 cup (150ml)",
            servingGrams = 150,
            calories = 68,
            proteinG = 2.1,
            carbsG = 8.2,
            fatG = 2.8,
            fiberG = 0.0,
            sugarG = 7.2,
            sodiumMg = 30,
            isIndianFood = true
        ),
        FoodItemEntity(
            name = "Simple Vegetarian Thali (2 Roti, Dal, Sabzi, Rice, Curd)",
            category = "Indian Thali",
            servingLabel = "1 balanced plate",
            servingGrams = 550,
            calories = 670,
            proteinG = 22.0,
            carbsG = 104.0,
            fatG = 17.0,
            fiberG = 12.5,
            sugarG = 9.0,
            sodiumMg = 890,
            isIndianFood = true
        ),
        FoodItemEntity(
            name = "Jowar Bhakri (Sorghum Flatbread)",
            category = "Indian Breads",
            servingLabel = "1 medium bhakri (55g)",
            servingGrams = 55,
            calories = 128,
            proteinG = 3.8,
            carbsG = 26.2,
            fatG = 0.7,
            fiberG = 3.6,
            sugarG = 0.3,
            sodiumMg = 45,
            isIndianFood = true
        ),
        FoodItemEntity(
            name = "Bajra Roti (Pearl Millet)",
            category = "Indian Breads",
            servingLabel = "1 medium roti (50g)",
            servingGrams = 50,
            calories = 132,
            proteinG = 4.1,
            carbsG = 24.5,
            fatG = 1.9,
            fiberG = 4.0,
            sugarG = 0.4,
            sodiumMg = 40,
            isIndianFood = true
        ),
        FoodItemEntity(
            name = "Ragi Malt (Finger Millet Porridge)",
            category = "Indian Breakfast",
            servingLabel = "1 glass (250ml)",
            servingGrams = 250,
            calories = 145,
            proteinG = 4.8,
            carbsG = 26.0,
            fatG = 2.2,
            fiberG = 3.2,
            sugarG = 5.0,
            sodiumMg = 65,
            isIndianFood = true
        ),
        FoodItemEntity(
            name = "Besan Chilla (Chickpea Flour Pancake)",
            category = "Indian Breakfast",
            servingLabel = "2 chillas (130g)",
            servingGrams = 130,
            calories = 245,
            proteinG = 12.2,
            carbsG = 28.0,
            fatG = 8.8,
            fiberG = 5.4,
            sugarG = 2.0,
            sodiumMg = 320,
            isIndianFood = true
        ),
        FoodItemEntity(
            name = "Moong Dal Khichdi",
            category = "Rice & Grains",
            servingLabel = "1 bowl (220g)",
            servingGrams = 220,
            calories = 265,
            proteinG = 10.5,
            carbsG = 44.0,
            fatG = 5.2,
            fiberG = 4.2,
            sugarG = 1.4,
            sodiumMg = 410,
            isIndianFood = true
        ),
        FoodItemEntity(
            name = "Soya Chunks Bhurji",
            category = "Indian Mains",
            servingLabel = "1 bowl (150g)",
            servingGrams = 150,
            calories = 230,
            proteinG = 26.0,
            carbsG = 16.5,
            fatG = 6.2,
            fiberG = 5.8,
            sugarG = 2.0,
            sodiumMg = 390,
            isIndianFood = true
        ),
        FoodItemEntity(
            name = "Home-Style Egg Curry (2 Eggs)",
            category = "Indian Mains",
            servingLabel = "1 bowl (200g)",
            servingGrams = 200,
            calories = 260,
            proteinG = 14.5,
            carbsG = 9.0,
            fatG = 18.0,
            fiberG = 2.0,
            sugarG = 2.6,
            sodiumMg = 450,
            isIndianFood = true
        ),
        FoodItemEntity(
            name = "Indian Fish Curry",
            category = "Indian Mains",
            servingLabel = "1 bowl (180g)",
            servingGrams = 180,
            calories = 240,
            proteinG = 24.0,
            carbsG = 6.5,
            fatG = 13.0,
            fiberG = 1.2,
            sugarG = 1.8,
            sodiumMg = 430,
            isIndianFood = true
        ),
        FoodItemEntity(
            name = "Aloo Paratha (Light Ghee)",
            category = "Indian Breads",
            servingLabel = "1 stuffed paratha (120g)",
            servingGrams = 120,
            calories = 285,
            proteinG = 6.2,
            carbsG = 43.0,
            fatG = 9.8,
            fiberG = 3.5,
            sugarG = 1.4,
            sodiumMg = 380,
            isIndianFood = true
        ),
        FoodItemEntity(
            name = "Paneer Paratha",
            category = "Indian Breads",
            servingLabel = "1 stuffed paratha (130g)",
            servingGrams = 130,
            calories = 335,
            proteinG = 13.5,
            carbsG = 36.0,
            fatG = 14.8,
            fiberG = 3.2,
            sugarG = 1.6,
            sodiumMg = 410,
            isIndianFood = true
        ),
        FoodItemEntity(
            name = "Buttermilk / Masala Chaas",
            category = "Beverages",
            servingLabel = "1 glass (250ml)",
            servingGrams = 250,
            calories = 48,
            proteinG = 2.8,
            carbsG = 4.2,
            fatG = 2.1,
            fiberG = 0.0,
            sugarG = 3.8,
            sodiumMg = 240,
            isIndianFood = true
        ),
        FoodItemEntity(
            name = "Roasted Makhana (Fox Nuts)",
            category = "Indian Snacks",
            servingLabel = "1 bowl (30g)",
            servingGrams = 30,
            calories = 112,
            proteinG = 2.9,
            carbsG = 22.0,
            fatG = 1.2,
            fiberG = 2.1,
            sugarG = 0.2,
            sodiumMg = 95,
            isIndianFood = true
        ),
        FoodItemEntity(
            name = "Boiled Kala Chana Chaat",
            category = "Indian Snacks",
            servingLabel = "1 bowl (150g)",
            servingGrams = 150,
            calories = 195,
            proteinG = 11.2,
            carbsG = 31.5,
            fatG = 2.8,
            fiberG = 8.4,
            sugarG = 2.5,
            sodiumMg = 260,
            isIndianFood = true
        ),
        FoodItemEntity(
            name = "Masala Oats (Vegetable)",
            category = "Indian Breakfast",
            servingLabel = "1 bowl (220g)",
            servingGrams = 220,
            calories = 185,
            proteinG = 6.5,
            carbsG = 31.0,
            fatG = 3.8,
            fiberG = 4.5,
            sugarG = 1.5,
            sodiumMg = 380,
            isIndianFood = true
        ),

        // Core Whole Foods & Fitness Staples
        FoodItemEntity(
            name = "Boiled Whole Eggs",
            category = "Protein",
            servingLabel = "2 large eggs (100g)",
            servingGrams = 100,
            calories = 155,
            proteinG = 12.6,
            carbsG = 1.1,
            fatG = 10.6,
            fiberG = 0.0,
            sugarG = 1.1,
            sodiumMg = 124,
            isIndianFood = false
        ),
        FoodItemEntity(
            name = "Egg Whites (Boiled / Scramble)",
            category = "Protein",
            servingLabel = "4 egg whites (132g)",
            servingGrams = 132,
            calories = 68,
            proteinG = 14.4,
            carbsG = 0.9,
            fatG = 0.2,
            fiberG = 0.0,
            sugarG = 0.9,
            sodiumMg = 218,
            isIndianFood = false
        ),
        FoodItemEntity(
            name = "Grilled Chicken Breast",
            category = "Protein",
            servingLabel = "150g cooked",
            servingGrams = 150,
            calories = 248,
            proteinG = 46.5,
            carbsG = 0.0,
            fatG = 5.4,
            fiberG = 0.0,
            sugarG = 0.0,
            sodiumMg = 110,
            isIndianFood = false
        ),
        FoodItemEntity(
            name = "Whey Protein Isolate",
            category = "Supplements",
            servingLabel = "1 scoop (30g)",
            servingGrams = 30,
            calories = 118,
            proteinG = 24.5,
            carbsG = 2.0,
            fatG = 1.2,
            fiberG = 0.5,
            sugarG = 1.0,
            sodiumMg = 95,
            isIndianFood = false
        ),
        FoodItemEntity(
            name = "Rolled Oats (Dry)",
            category = "Grains & Breakfast",
            servingLabel = "1/2 cup (40g)",
            servingGrams = 40,
            calories = 152,
            proteinG = 5.4,
            carbsG = 27.0,
            fatG = 2.8,
            fiberG = 4.0,
            sugarG = 0.4,
            sodiumMg = 2,
            isIndianFood = false
        ),
        FoodItemEntity(
            name = "Banana",
            category = "Fruits",
            servingLabel = "1 medium (118g)",
            servingGrams = 118,
            calories = 105,
            proteinG = 1.3,
            carbsG = 27.0,
            fatG = 0.4,
            fiberG = 3.1,
            sugarG = 14.4,
            sodiumMg = 1,
            isIndianFood = false
        ),
        FoodItemEntity(
            name = "Apple",
            category = "Fruits",
            servingLabel = "1 medium (182g)",
            servingGrams = 182,
            calories = 95,
            proteinG = 0.5,
            carbsG = 25.0,
            fatG = 0.3,
            fiberG = 4.4,
            sugarG = 18.9,
            sodiumMg = 2,
            isIndianFood = false
        ),
        FoodItemEntity(
            name = "Roasted Peanuts",
            category = "Nuts & Fats",
            servingLabel = "1 handful (30g)",
            servingGrams = 30,
            calories = 176,
            proteinG = 7.3,
            carbsG = 6.2,
            fatG = 14.9,
            fiberG = 2.5,
            sugarG = 1.2,
            sodiumMg = 5,
            isIndianFood = false
        ),
        FoodItemEntity(
            name = "Soaked Almonds",
            category = "Nuts & Fats",
            servingLabel = "10 almonds (12g)",
            servingGrams = 12,
            calories = 70,
            proteinG = 2.5,
            carbsG = 2.6,
            fatG = 6.0,
            fiberG = 1.5,
            sugarG = 0.5,
            sodiumMg = 0,
            isIndianFood = false
        ),
        FoodItemEntity(
            name = "Greek Yogurt (Plain Low-Fat)",
            category = "Dairy",
            servingLabel = "1 cup (150g)",
            servingGrams = 150,
            calories = 110,
            proteinG = 15.0,
            carbsG = 6.0,
            fatG = 2.5,
            fiberG = 0.0,
            sugarG = 5.5,
            sodiumMg = 60,
            isIndianFood = false
        ),
        FoodItemEntity(
            name = "Peanut Butter (Natural)",
            category = "Nuts & Fats",
            servingLabel = "1 tbsp (16g)",
            servingGrams = 16,
            calories = 96,
            proteinG = 4.0,
            carbsG = 3.2,
            fatG = 8.0,
            fiberG = 1.2,
            sugarG = 1.0,
            sodiumMg = 4,
            isIndianFood = false
        )
    ).map {
        it.copy(
            isVerified = true,
            nutrientPresenceFlags = "FIB,SUG,NA"
        )
    }

    fun initialExercises(): List<ExerciseEntity> = listOf(
        // Chest
        ExerciseEntity(name = "Barbell Bench Press", muscleGroup = MuscleGroup.CHEST, equipment = "Barbell", formCue = "Retract shoulder blades, lower bar to mid-chest with controlled tempo."),
        ExerciseEntity(name = "Incline Dumbbell Press", muscleGroup = MuscleGroup.CHEST, equipment = "Dumbbells", formCue = "30-degree bench, elbows at ~45°, full stretch at bottom."),
        ExerciseEntity(name = "Push-Ups", muscleGroup = MuscleGroup.CHEST, equipment = "Bodyweight", formCue = "Rigid plank torso, chest near floor, press through palms.", isBodyweight = true),
        ExerciseEntity(name = "Cable / Dumbbell Chest Fly", muscleGroup = MuscleGroup.CHEST, equipment = "Cables / Dumbbells", formCue = "Soft elbow bend, feel deep chest stretch without shrugging."),

        // Back
        ExerciseEntity(name = "Pull-Ups / Assisted Pull-Ups", muscleGroup = MuscleGroup.BACK, equipment = "Pull-Up Bar", formCue = "Drive elbows down toward hips, chin clear of bar.", isBodyweight = true),
        ExerciseEntity(name = "Barbell Bent-Over Row", muscleGroup = MuscleGroup.BACK, equipment = "Barbell", formCue = "Hinge at hips ~45°, brace core, pull bar toward lower ribs."),
        ExerciseEntity(name = "Lat Pulldown", muscleGroup = MuscleGroup.BACK, equipment = "Cable Machine", formCue = "Slight torso lean, pull bar to upper chest, control eccentric."),
        ExerciseEntity(name = "One-Arm Dumbbell Row", muscleGroup = MuscleGroup.BACK, equipment = "Dumbbell", formCue = "Pull elbow back toward hip, avoid twisting torso."),
        ExerciseEntity(name = "Inverted Bodyweight Row", muscleGroup = MuscleGroup.BACK, equipment = "Bodyweight / Table / Bar", formCue = "Keep body straight, squeeze shoulder blades at top.", isBodyweight = true),

        // Legs
        ExerciseEntity(name = "Barbell Back Squat", muscleGroup = MuscleGroup.LEGS, equipment = "Barbell", formCue = "Brace core, sit hips back and down, knees track over toes."),
        ExerciseEntity(name = "Romanian Deadlift (RDL)", muscleGroup = MuscleGroup.LEGS, equipment = "Barbell / Dumbbells", formCue = "Push hips straight back, soft knees, feel hamstring stretch."),
        ExerciseEntity(name = "Bulgarian Split Squat", muscleGroup = MuscleGroup.LEGS, equipment = "Dumbbells / Bodyweight", formCue = "Front foot flat, control descent, drive through mid-foot."),
        ExerciseEntity(name = "Bodyweight Squats", muscleGroup = MuscleGroup.LEGS, equipment = "Bodyweight", formCue = "Chest tall, break parallel comfortably, steady cadence.", isBodyweight = true),
        ExerciseEntity(name = "Walking Lunges", muscleGroup = MuscleGroup.LEGS, equipment = "Bodyweight / Dumbbells", formCue = "Long stride, back knee kisses floor gently, upright torso."),
        ExerciseEntity(name = "Standing Calf Raises", muscleGroup = MuscleGroup.LEGS, equipment = "Bodyweight / Machine", formCue = "Pause 1s at bottom stretch and 1s at top contraction."),

        // Shoulders
        ExerciseEntity(name = "Overhead Dumbbell Press", muscleGroup = MuscleGroup.SHOULDERS, equipment = "Dumbbells", formCue = "Ribs stacked over pelvis, press straight overhead without arching."),
        ExerciseEntity(name = "Lateral Raises", muscleGroup = MuscleGroup.SHOULDERS, equipment = "Dumbbells", formCue = "Lead with elbows slightly forward in scapular plane, no swinging."),
        ExerciseEntity(name = "Pike Push-Ups", muscleGroup = MuscleGroup.SHOULDERS, equipment = "Bodyweight", formCue = "Hips high in inverted V, lower crown of head forward of hands.", isBodyweight = true),

        // Arms
        ExerciseEntity(name = "Dumbbell Bicep Curls", muscleGroup = MuscleGroup.ARMS, equipment = "Dumbbells", formCue = "Elbows pinned by sides, full extension at bottom."),
        ExerciseEntity(name = "Hammer Curls", muscleGroup = MuscleGroup.ARMS, equipment = "Dumbbells", formCue = "Neutral palms facing in, squeeze brachialis at top."),
        ExerciseEntity(name = "Tricep Rope Pushdown", muscleGroup = MuscleGroup.ARMS, equipment = "Cable Machine", formCue = "Keep upper arms stationary, spread rope at full lockout."),
        ExerciseEntity(name = "Bench / Chair Dips", muscleGroup = MuscleGroup.ARMS, equipment = "Bodyweight", formCue = "Keep shoulders depressed away from ears, lower to 90°.", isBodyweight = true),

        // Core
        ExerciseEntity(name = "Forearm Plank", muscleGroup = MuscleGroup.CORE, equipment = "Bodyweight", formCue = "Glutes squeezed, ribs tucked down, log seconds as reps.", isBodyweight = true),
        ExerciseEntity(name = "Hanging / Lying Leg Raises", muscleGroup = MuscleGroup.CORE, equipment = "Bodyweight", formCue = "Curl pelvis upward rather than swinging legs.", isBodyweight = true),
        ExerciseEntity(name = "Dead Bug", muscleGroup = MuscleGroup.CORE, equipment = "Bodyweight", formCue = "Keep lower back pressed gently into the mat throughout.", isBodyweight = true),

        // Cardio
        ExerciseEntity(name = "Brisk Walk / Treadmill Incline", muscleGroup = MuscleGroup.CARDIO, equipment = "Cardio", formCue = "Log minutes as reps for steady Zone 2 tracking.", isBodyweight = true),
        ExerciseEntity(name = "Running", muscleGroup = MuscleGroup.CARDIO, equipment = "Outdoor / Treadmill", formCue = "Log minutes or km consistently.", isBodyweight = true)
    )

    fun initialWorkoutPlans(): List<WorkoutPlanEntity> = listOf(
        WorkoutPlanEntity(
            name = "Push Day (Chest, Shoulders, Triceps)",
            subtitle = "5 exercises • Strength & hypertrophy",
            exerciseNamesCsv = "Barbell Bench Press,Incline Dumbbell Press,Overhead Dumbbell Press,Lateral Raises,Tricep Rope Pushdown",
            isHomeFriendly = false
        ),
        WorkoutPlanEntity(
            name = "Pull Day (Back & Biceps)",
            subtitle = "5 exercises • Upper pull focus",
            exerciseNamesCsv = "Pull-Ups / Assisted Pull-Ups,Barbell Bent-Over Row,Lat Pulldown,One-Arm Dumbbell Row,Dumbbell Bicep Curls",
            isHomeFriendly = false
        ),
        WorkoutPlanEntity(
            name = "Leg Day (Quads, Hamstrings, Calves)",
            subtitle = "5 exercises • Lower body power",
            exerciseNamesCsv = "Barbell Back Squat,Romanian Deadlift (RDL),Bulgarian Split Squat,Standing Calf Raises,Forearm Plank",
            isHomeFriendly = false
        ),
        WorkoutPlanEntity(
            name = "Full Body Gym Starter",
            subtitle = "5 compound lifts • 3x/week ideal",
            exerciseNamesCsv = "Barbell Back Squat,Barbell Bench Press,One-Arm Dumbbell Row,Overhead Dumbbell Press,Dead Bug",
            isHomeFriendly = false
        ),
        WorkoutPlanEntity(
            name = "Home No-Equipment Circuit",
            subtitle = "5 bodyweight moves • Anywhere",
            exerciseNamesCsv = "Push-Ups,Bodyweight Squats,Walking Lunges,Pike Push-Ups,Forearm Plank",
            isHomeFriendly = true
        )
    )

    fun initialHabits(): List<HabitEntity> = listOf(
        HabitEntity(
            title = "Morning sunlight & 500ml water",
            routineTime = RoutineTime.MORNING,
            stackAnchor = "Right after waking up"
        ),
        HabitEntity(
            title = "Read 10 pages",
            routineTime = RoutineTime.ANYTIME,
            stackAnchor = "After evening tea / chai"
        ),
        HabitEntity(
            title = "Practice DSA / deep study 45m",
            routineTime = RoutineTime.ANYTIME,
            stackAnchor = "Before opening social apps"
        ),
        HabitEntity(
            title = "Call family or friend",
            routineTime = RoutineTime.EVENING,
            stackAnchor = "After dinner walk"
        ),
        HabitEntity(
            title = "No phone 30 min before bed",
            routineTime = RoutineTime.EVENING,
            stackAnchor = "When wind-down reminder triggers"
        )
    )

    val journalPrompts: List<String> = listOf(
        "What's one thing that went well today?",
        "What gave you energy today, and what drained it?",
        "What is one small win you're grateful for right now?",
        "If tomorrow could have just one priority, what would make it a success?",
        "What's on your mind that you can set down before sleep?"
    )
}
