package com.astra.app.`data`.local.dao

import androidx.collection.LongSparseArray
import androidx.room.EntityDeleteOrUpdateAdapter
import androidx.room.EntityInsertAdapter
import androidx.room.RoomDatabase
import androidx.room.coroutines.createFlow
import androidx.room.util.appendPlaceholders
import androidx.room.util.getColumnIndex
import androidx.room.util.getColumnIndexOrThrow
import androidx.room.util.performSuspending
import androidx.room.util.recursiveFetchLongSparseArray
import androidx.sqlite.SQLiteConnection
import androidx.sqlite.SQLiteStatement
import com.astra.app.`data`.local.Converters
import com.astra.app.`data`.local.entity.AuthoredRecipeEntity
import com.astra.app.`data`.local.entity.AuthoredRecipeWithIngredients
import com.astra.app.`data`.local.entity.ExerciseEnergyEntity
import com.astra.app.`data`.local.entity.FoodItemEntity
import com.astra.app.`data`.local.entity.FoodLogEntity
import com.astra.app.`data`.local.entity.NutritionGoalHistoryEntity
import com.astra.app.`data`.local.entity.RecipeIngredientEntity
import com.astra.app.`data`.local.entity.SavedMealEntity
import com.astra.app.`data`.local.entity.SavedMealItemEntity
import com.astra.app.`data`.local.entity.SavedMealWithItems
import com.astra.app.`data`.local.entity.StepsLogEntity
import com.astra.app.`data`.model.MealType
import javax.`annotation`.processing.Generated
import kotlin.Boolean
import kotlin.Double
import kotlin.Int
import kotlin.Long
import kotlin.String
import kotlin.Suppress
import kotlin.Unit
import kotlin.collections.List
import kotlin.collections.MutableList
import kotlin.collections.mutableListOf
import kotlin.reflect.KClass
import kotlin.text.StringBuilder
import kotlinx.coroutines.flow.Flow

@Generated(value = ["androidx.room.RoomProcessor"])
@Suppress(names = ["UNCHECKED_CAST", "DEPRECATION", "REDUNDANT_PROJECTION", "REMOVAL"])
public class NutritionDao_Impl(
  __db: RoomDatabase,
) : NutritionDao {
  private val __db: RoomDatabase

  private val __insertAdapterOfFoodItemEntity: EntityInsertAdapter<FoodItemEntity>

  private val __insertAdapterOfFoodLogEntity: EntityInsertAdapter<FoodLogEntity>

  private val __converters: Converters = Converters()

  private val __insertAdapterOfSavedMealEntity: EntityInsertAdapter<SavedMealEntity>

  private val __insertAdapterOfSavedMealItemEntity: EntityInsertAdapter<SavedMealItemEntity>

  private val __insertAdapterOfAuthoredRecipeEntity: EntityInsertAdapter<AuthoredRecipeEntity>

  private val __insertAdapterOfRecipeIngredientEntity: EntityInsertAdapter<RecipeIngredientEntity>

  private val __insertAdapterOfExerciseEnergyEntity: EntityInsertAdapter<ExerciseEnergyEntity>

  private val __insertAdapterOfNutritionGoalHistoryEntity:
      EntityInsertAdapter<NutritionGoalHistoryEntity>

  private val __insertAdapterOfStepsLogEntity: EntityInsertAdapter<StepsLogEntity>

  private val __deleteAdapterOfFoodItemEntity: EntityDeleteOrUpdateAdapter<FoodItemEntity>

  private val __deleteAdapterOfFoodLogEntity: EntityDeleteOrUpdateAdapter<FoodLogEntity>

  private val __deleteAdapterOfSavedMealEntity: EntityDeleteOrUpdateAdapter<SavedMealEntity>

  private val __deleteAdapterOfAuthoredRecipeEntity:
      EntityDeleteOrUpdateAdapter<AuthoredRecipeEntity>

  private val __deleteAdapterOfExerciseEnergyEntity:
      EntityDeleteOrUpdateAdapter<ExerciseEnergyEntity>

  private val __updateAdapterOfFoodLogEntity: EntityDeleteOrUpdateAdapter<FoodLogEntity>

  private val __updateAdapterOfFoodItemEntity: EntityDeleteOrUpdateAdapter<FoodItemEntity>

  private val __updateAdapterOfSavedMealEntity: EntityDeleteOrUpdateAdapter<SavedMealEntity>

  private val __updateAdapterOfAuthoredRecipeEntity:
      EntityDeleteOrUpdateAdapter<AuthoredRecipeEntity>
  init {
    this.__db = __db
    this.__insertAdapterOfFoodItemEntity = object : EntityInsertAdapter<FoodItemEntity>() {
      protected override fun createQuery(): String = "INSERT OR REPLACE INTO `food_items` (`id`,`name`,`category`,`servingLabel`,`servingGrams`,`calories`,`proteinG`,`carbsG`,`fatG`,`fiberG`,`sugarG`,`sodiumMg`,`isIndianFood`,`isCustomRecipe`,`ingredientsNote`,`barcode`,`source`,`imageUrl`,`localPhotoPath`,`saturatedFatG`,`polyFatG`,`monoFatG`,`transFatG`,`cholesterolMg`,`isCustomFood`,`isVerified`,`nutrientPresenceFlags`) VALUES (nullif(?, 0),?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: FoodItemEntity) {
        statement.bindLong(1, entity.id)
        statement.bindText(2, entity.name)
        statement.bindText(3, entity.category)
        statement.bindText(4, entity.servingLabel)
        statement.bindLong(5, entity.servingGrams.toLong())
        statement.bindLong(6, entity.calories.toLong())
        statement.bindDouble(7, entity.proteinG)
        statement.bindDouble(8, entity.carbsG)
        statement.bindDouble(9, entity.fatG)
        statement.bindDouble(10, entity.fiberG)
        statement.bindDouble(11, entity.sugarG)
        statement.bindLong(12, entity.sodiumMg.toLong())
        val _tmp: Int = if (entity.isIndianFood) 1 else 0
        statement.bindLong(13, _tmp.toLong())
        val _tmp_1: Int = if (entity.isCustomRecipe) 1 else 0
        statement.bindLong(14, _tmp_1.toLong())
        statement.bindText(15, entity.ingredientsNote)
        statement.bindText(16, entity.barcode)
        statement.bindText(17, entity.source)
        statement.bindText(18, entity.imageUrl)
        statement.bindText(19, entity.localPhotoPath)
        val _tmpSaturatedFatG: Double? = entity.saturatedFatG
        if (_tmpSaturatedFatG == null) {
          statement.bindNull(20)
        } else {
          statement.bindDouble(20, _tmpSaturatedFatG)
        }
        val _tmpPolyFatG: Double? = entity.polyFatG
        if (_tmpPolyFatG == null) {
          statement.bindNull(21)
        } else {
          statement.bindDouble(21, _tmpPolyFatG)
        }
        val _tmpMonoFatG: Double? = entity.monoFatG
        if (_tmpMonoFatG == null) {
          statement.bindNull(22)
        } else {
          statement.bindDouble(22, _tmpMonoFatG)
        }
        val _tmpTransFatG: Double? = entity.transFatG
        if (_tmpTransFatG == null) {
          statement.bindNull(23)
        } else {
          statement.bindDouble(23, _tmpTransFatG)
        }
        val _tmpCholesterolMg: Double? = entity.cholesterolMg
        if (_tmpCholesterolMg == null) {
          statement.bindNull(24)
        } else {
          statement.bindDouble(24, _tmpCholesterolMg)
        }
        val _tmp_2: Int = if (entity.isCustomFood) 1 else 0
        statement.bindLong(25, _tmp_2.toLong())
        val _tmp_3: Int = if (entity.isVerified) 1 else 0
        statement.bindLong(26, _tmp_3.toLong())
        statement.bindText(27, entity.nutrientPresenceFlags)
      }
    }
    this.__insertAdapterOfFoodLogEntity = object : EntityInsertAdapter<FoodLogEntity>() {
      protected override fun createQuery(): String = "INSERT OR REPLACE INTO `food_logs` (`id`,`dateEpochDay`,`mealType`,`foodItemId`,`foodName`,`servingLabel`,`servings`,`calories`,`proteinG`,`carbsG`,`fatG`,`fiberG`,`sugarG`,`sodiumMg`,`imageUrl`,`localPhotoPath`,`loggedAt`,`saturatedFatG`,`polyFatG`,`monoFatG`,`transFatG`,`cholesterolMg`,`nutrientPresenceFlags`,`sourceTag`) VALUES (nullif(?, 0),?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: FoodLogEntity) {
        statement.bindLong(1, entity.id)
        statement.bindLong(2, entity.dateEpochDay)
        val _tmp: String = __converters.fromMealType(entity.mealType)
        statement.bindText(3, _tmp)
        val _tmpFoodItemId: Long? = entity.foodItemId
        if (_tmpFoodItemId == null) {
          statement.bindNull(4)
        } else {
          statement.bindLong(4, _tmpFoodItemId)
        }
        statement.bindText(5, entity.foodName)
        statement.bindText(6, entity.servingLabel)
        statement.bindDouble(7, entity.servings)
        statement.bindLong(8, entity.calories.toLong())
        statement.bindDouble(9, entity.proteinG)
        statement.bindDouble(10, entity.carbsG)
        statement.bindDouble(11, entity.fatG)
        statement.bindDouble(12, entity.fiberG)
        statement.bindDouble(13, entity.sugarG)
        statement.bindLong(14, entity.sodiumMg.toLong())
        statement.bindText(15, entity.imageUrl)
        statement.bindText(16, entity.localPhotoPath)
        statement.bindLong(17, entity.loggedAt)
        val _tmpSaturatedFatG: Double? = entity.saturatedFatG
        if (_tmpSaturatedFatG == null) {
          statement.bindNull(18)
        } else {
          statement.bindDouble(18, _tmpSaturatedFatG)
        }
        val _tmpPolyFatG: Double? = entity.polyFatG
        if (_tmpPolyFatG == null) {
          statement.bindNull(19)
        } else {
          statement.bindDouble(19, _tmpPolyFatG)
        }
        val _tmpMonoFatG: Double? = entity.monoFatG
        if (_tmpMonoFatG == null) {
          statement.bindNull(20)
        } else {
          statement.bindDouble(20, _tmpMonoFatG)
        }
        val _tmpTransFatG: Double? = entity.transFatG
        if (_tmpTransFatG == null) {
          statement.bindNull(21)
        } else {
          statement.bindDouble(21, _tmpTransFatG)
        }
        val _tmpCholesterolMg: Double? = entity.cholesterolMg
        if (_tmpCholesterolMg == null) {
          statement.bindNull(22)
        } else {
          statement.bindDouble(22, _tmpCholesterolMg)
        }
        statement.bindText(23, entity.nutrientPresenceFlags)
        statement.bindText(24, entity.sourceTag)
      }
    }
    this.__insertAdapterOfSavedMealEntity = object : EntityInsertAdapter<SavedMealEntity>() {
      protected override fun createQuery(): String = "INSERT OR REPLACE INTO `saved_meals` (`id`,`name`,`createdAt`,`updatedAt`) VALUES (nullif(?, 0),?,?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: SavedMealEntity) {
        statement.bindLong(1, entity.id)
        statement.bindText(2, entity.name)
        statement.bindLong(3, entity.createdAt)
        statement.bindLong(4, entity.updatedAt)
      }
    }
    this.__insertAdapterOfSavedMealItemEntity = object : EntityInsertAdapter<SavedMealItemEntity>() {
      protected override fun createQuery(): String = "INSERT OR REPLACE INTO `saved_meal_items` (`id`,`savedMealId`,`foodItemId`,`position`,`foodName`,`servingLabel`,`servings`,`baseCalories`,`baseProteinG`,`baseCarbsG`,`baseFatG`,`baseFiberG`,`baseSugarG`,`baseSodiumMg`,`baseSaturatedFatG`,`basePolyFatG`,`baseMonoFatG`,`baseTransFatG`,`baseCholesterolMg`,`nutrientPresenceFlags`,`imageUrl`,`localPhotoPath`) VALUES (nullif(?, 0),?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: SavedMealItemEntity) {
        statement.bindLong(1, entity.id)
        statement.bindLong(2, entity.savedMealId)
        val _tmpFoodItemId: Long? = entity.foodItemId
        if (_tmpFoodItemId == null) {
          statement.bindNull(3)
        } else {
          statement.bindLong(3, _tmpFoodItemId)
        }
        statement.bindLong(4, entity.position.toLong())
        statement.bindText(5, entity.foodName)
        statement.bindText(6, entity.servingLabel)
        statement.bindDouble(7, entity.servings)
        statement.bindLong(8, entity.baseCalories.toLong())
        statement.bindDouble(9, entity.baseProteinG)
        statement.bindDouble(10, entity.baseCarbsG)
        statement.bindDouble(11, entity.baseFatG)
        statement.bindDouble(12, entity.baseFiberG)
        statement.bindDouble(13, entity.baseSugarG)
        statement.bindLong(14, entity.baseSodiumMg.toLong())
        val _tmpBaseSaturatedFatG: Double? = entity.baseSaturatedFatG
        if (_tmpBaseSaturatedFatG == null) {
          statement.bindNull(15)
        } else {
          statement.bindDouble(15, _tmpBaseSaturatedFatG)
        }
        val _tmpBasePolyFatG: Double? = entity.basePolyFatG
        if (_tmpBasePolyFatG == null) {
          statement.bindNull(16)
        } else {
          statement.bindDouble(16, _tmpBasePolyFatG)
        }
        val _tmpBaseMonoFatG: Double? = entity.baseMonoFatG
        if (_tmpBaseMonoFatG == null) {
          statement.bindNull(17)
        } else {
          statement.bindDouble(17, _tmpBaseMonoFatG)
        }
        val _tmpBaseTransFatG: Double? = entity.baseTransFatG
        if (_tmpBaseTransFatG == null) {
          statement.bindNull(18)
        } else {
          statement.bindDouble(18, _tmpBaseTransFatG)
        }
        val _tmpBaseCholesterolMg: Double? = entity.baseCholesterolMg
        if (_tmpBaseCholesterolMg == null) {
          statement.bindNull(19)
        } else {
          statement.bindDouble(19, _tmpBaseCholesterolMg)
        }
        statement.bindText(20, entity.nutrientPresenceFlags)
        statement.bindText(21, entity.imageUrl)
        statement.bindText(22, entity.localPhotoPath)
      }
    }
    this.__insertAdapterOfAuthoredRecipeEntity = object : EntityInsertAdapter<AuthoredRecipeEntity>() {
      protected override fun createQuery(): String = "INSERT OR REPLACE INTO `authored_recipes` (`id`,`name`,`catalogFoodId`,`yieldServings`,`servingLabel`,`notes`,`localPhotoPath`,`createdAt`,`updatedAt`) VALUES (nullif(?, 0),?,?,?,?,?,?,?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: AuthoredRecipeEntity) {
        statement.bindLong(1, entity.id)
        statement.bindText(2, entity.name)
        val _tmpCatalogFoodId: Long? = entity.catalogFoodId
        if (_tmpCatalogFoodId == null) {
          statement.bindNull(3)
        } else {
          statement.bindLong(3, _tmpCatalogFoodId)
        }
        statement.bindDouble(4, entity.yieldServings)
        statement.bindText(5, entity.servingLabel)
        statement.bindText(6, entity.notes)
        statement.bindText(7, entity.localPhotoPath)
        statement.bindLong(8, entity.createdAt)
        statement.bindLong(9, entity.updatedAt)
      }
    }
    this.__insertAdapterOfRecipeIngredientEntity = object : EntityInsertAdapter<RecipeIngredientEntity>() {
      protected override fun createQuery(): String = "INSERT OR REPLACE INTO `recipe_ingredients` (`id`,`recipeId`,`foodItemId`,`position`,`ingredientName`,`servingLabel`,`servings`,`baseCalories`,`baseProteinG`,`baseCarbsG`,`baseFatG`,`baseFiberG`,`baseSugarG`,`baseSodiumMg`,`baseSaturatedFatG`,`basePolyFatG`,`baseMonoFatG`,`baseTransFatG`,`baseCholesterolMg`,`nutrientPresenceFlags`) VALUES (nullif(?, 0),?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: RecipeIngredientEntity) {
        statement.bindLong(1, entity.id)
        statement.bindLong(2, entity.recipeId)
        val _tmpFoodItemId: Long? = entity.foodItemId
        if (_tmpFoodItemId == null) {
          statement.bindNull(3)
        } else {
          statement.bindLong(3, _tmpFoodItemId)
        }
        statement.bindLong(4, entity.position.toLong())
        statement.bindText(5, entity.ingredientName)
        statement.bindText(6, entity.servingLabel)
        statement.bindDouble(7, entity.servings)
        statement.bindLong(8, entity.baseCalories.toLong())
        statement.bindDouble(9, entity.baseProteinG)
        statement.bindDouble(10, entity.baseCarbsG)
        statement.bindDouble(11, entity.baseFatG)
        statement.bindDouble(12, entity.baseFiberG)
        statement.bindDouble(13, entity.baseSugarG)
        statement.bindLong(14, entity.baseSodiumMg.toLong())
        val _tmpBaseSaturatedFatG: Double? = entity.baseSaturatedFatG
        if (_tmpBaseSaturatedFatG == null) {
          statement.bindNull(15)
        } else {
          statement.bindDouble(15, _tmpBaseSaturatedFatG)
        }
        val _tmpBasePolyFatG: Double? = entity.basePolyFatG
        if (_tmpBasePolyFatG == null) {
          statement.bindNull(16)
        } else {
          statement.bindDouble(16, _tmpBasePolyFatG)
        }
        val _tmpBaseMonoFatG: Double? = entity.baseMonoFatG
        if (_tmpBaseMonoFatG == null) {
          statement.bindNull(17)
        } else {
          statement.bindDouble(17, _tmpBaseMonoFatG)
        }
        val _tmpBaseTransFatG: Double? = entity.baseTransFatG
        if (_tmpBaseTransFatG == null) {
          statement.bindNull(18)
        } else {
          statement.bindDouble(18, _tmpBaseTransFatG)
        }
        val _tmpBaseCholesterolMg: Double? = entity.baseCholesterolMg
        if (_tmpBaseCholesterolMg == null) {
          statement.bindNull(19)
        } else {
          statement.bindDouble(19, _tmpBaseCholesterolMg)
        }
        statement.bindText(20, entity.nutrientPresenceFlags)
      }
    }
    this.__insertAdapterOfExerciseEnergyEntity = object : EntityInsertAdapter<ExerciseEnergyEntity>() {
      protected override fun createQuery(): String = "INSERT OR REPLACE INTO `exercise_energy_logs` (`id`,`dateEpochDay`,`title`,`caloriesBurned`,`durationMinutes`,`workoutSessionId`,`originKey`,`createdAt`) VALUES (nullif(?, 0),?,?,?,?,?,?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: ExerciseEnergyEntity) {
        statement.bindLong(1, entity.id)
        statement.bindLong(2, entity.dateEpochDay)
        statement.bindText(3, entity.title)
        statement.bindLong(4, entity.caloriesBurned.toLong())
        statement.bindLong(5, entity.durationMinutes.toLong())
        val _tmpWorkoutSessionId: Long? = entity.workoutSessionId
        if (_tmpWorkoutSessionId == null) {
          statement.bindNull(6)
        } else {
          statement.bindLong(6, _tmpWorkoutSessionId)
        }
        val _tmpOriginKey: String? = entity.originKey
        if (_tmpOriginKey == null) {
          statement.bindNull(7)
        } else {
          statement.bindText(7, _tmpOriginKey)
        }
        statement.bindLong(8, entity.createdAt)
      }
    }
    this.__insertAdapterOfNutritionGoalHistoryEntity = object : EntityInsertAdapter<NutritionGoalHistoryEntity>() {
      protected override fun createQuery(): String = "INSERT OR REPLACE INTO `nutrition_goal_history` (`id`,`effectiveEpochDay`,`calorieTarget`,`proteinTargetG`,`carbsTargetG`,`fatTargetG`,`proteinPct`,`carbsPct`,`fatPct`,`fiberTargetG`,`sugarTargetG`,`sodiumTargetMg`,`saturatedFatTargetG`,`cholesterolTargetMg`,`isEstimate`,`updatedAt`) VALUES (nullif(?, 0),?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: NutritionGoalHistoryEntity) {
        statement.bindLong(1, entity.id)
        statement.bindLong(2, entity.effectiveEpochDay)
        statement.bindLong(3, entity.calorieTarget.toLong())
        statement.bindLong(4, entity.proteinTargetG.toLong())
        statement.bindLong(5, entity.carbsTargetG.toLong())
        statement.bindLong(6, entity.fatTargetG.toLong())
        statement.bindLong(7, entity.proteinPct.toLong())
        statement.bindLong(8, entity.carbsPct.toLong())
        statement.bindLong(9, entity.fatPct.toLong())
        val _tmpFiberTargetG: Double? = entity.fiberTargetG
        if (_tmpFiberTargetG == null) {
          statement.bindNull(10)
        } else {
          statement.bindDouble(10, _tmpFiberTargetG)
        }
        val _tmpSugarTargetG: Double? = entity.sugarTargetG
        if (_tmpSugarTargetG == null) {
          statement.bindNull(11)
        } else {
          statement.bindDouble(11, _tmpSugarTargetG)
        }
        val _tmpSodiumTargetMg: Int? = entity.sodiumTargetMg
        if (_tmpSodiumTargetMg == null) {
          statement.bindNull(12)
        } else {
          statement.bindLong(12, _tmpSodiumTargetMg.toLong())
        }
        val _tmpSaturatedFatTargetG: Double? = entity.saturatedFatTargetG
        if (_tmpSaturatedFatTargetG == null) {
          statement.bindNull(13)
        } else {
          statement.bindDouble(13, _tmpSaturatedFatTargetG)
        }
        val _tmpCholesterolTargetMg: Double? = entity.cholesterolTargetMg
        if (_tmpCholesterolTargetMg == null) {
          statement.bindNull(14)
        } else {
          statement.bindDouble(14, _tmpCholesterolTargetMg)
        }
        statement.bindLong(15, entity.isEstimate.toLong())
        statement.bindLong(16, entity.updatedAt)
      }
    }
    this.__insertAdapterOfStepsLogEntity = object : EntityInsertAdapter<StepsLogEntity>() {
      protected override fun createQuery(): String = "INSERT OR REPLACE INTO `steps_logs` (`id`,`dateEpochDay`,`steps`,`source`,`updatedAt`) VALUES (nullif(?, 0),?,?,?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: StepsLogEntity) {
        statement.bindLong(1, entity.id)
        statement.bindLong(2, entity.dateEpochDay)
        statement.bindLong(3, entity.steps.toLong())
        statement.bindText(4, entity.source)
        statement.bindLong(5, entity.updatedAt)
      }
    }
    this.__deleteAdapterOfFoodItemEntity = object : EntityDeleteOrUpdateAdapter<FoodItemEntity>() {
      protected override fun createQuery(): String = "DELETE FROM `food_items` WHERE `id` = ?"

      protected override fun bind(statement: SQLiteStatement, entity: FoodItemEntity) {
        statement.bindLong(1, entity.id)
      }
    }
    this.__deleteAdapterOfFoodLogEntity = object : EntityDeleteOrUpdateAdapter<FoodLogEntity>() {
      protected override fun createQuery(): String = "DELETE FROM `food_logs` WHERE `id` = ?"

      protected override fun bind(statement: SQLiteStatement, entity: FoodLogEntity) {
        statement.bindLong(1, entity.id)
      }
    }
    this.__deleteAdapterOfSavedMealEntity = object : EntityDeleteOrUpdateAdapter<SavedMealEntity>() {
      protected override fun createQuery(): String = "DELETE FROM `saved_meals` WHERE `id` = ?"

      protected override fun bind(statement: SQLiteStatement, entity: SavedMealEntity) {
        statement.bindLong(1, entity.id)
      }
    }
    this.__deleteAdapterOfAuthoredRecipeEntity = object : EntityDeleteOrUpdateAdapter<AuthoredRecipeEntity>() {
      protected override fun createQuery(): String = "DELETE FROM `authored_recipes` WHERE `id` = ?"

      protected override fun bind(statement: SQLiteStatement, entity: AuthoredRecipeEntity) {
        statement.bindLong(1, entity.id)
      }
    }
    this.__deleteAdapterOfExerciseEnergyEntity = object : EntityDeleteOrUpdateAdapter<ExerciseEnergyEntity>() {
      protected override fun createQuery(): String = "DELETE FROM `exercise_energy_logs` WHERE `id` = ?"

      protected override fun bind(statement: SQLiteStatement, entity: ExerciseEnergyEntity) {
        statement.bindLong(1, entity.id)
      }
    }
    this.__updateAdapterOfFoodLogEntity = object : EntityDeleteOrUpdateAdapter<FoodLogEntity>() {
      protected override fun createQuery(): String = "UPDATE OR ABORT `food_logs` SET `id` = ?,`dateEpochDay` = ?,`mealType` = ?,`foodItemId` = ?,`foodName` = ?,`servingLabel` = ?,`servings` = ?,`calories` = ?,`proteinG` = ?,`carbsG` = ?,`fatG` = ?,`fiberG` = ?,`sugarG` = ?,`sodiumMg` = ?,`imageUrl` = ?,`localPhotoPath` = ?,`loggedAt` = ?,`saturatedFatG` = ?,`polyFatG` = ?,`monoFatG` = ?,`transFatG` = ?,`cholesterolMg` = ?,`nutrientPresenceFlags` = ?,`sourceTag` = ? WHERE `id` = ?"

      protected override fun bind(statement: SQLiteStatement, entity: FoodLogEntity) {
        statement.bindLong(1, entity.id)
        statement.bindLong(2, entity.dateEpochDay)
        val _tmp: String = __converters.fromMealType(entity.mealType)
        statement.bindText(3, _tmp)
        val _tmpFoodItemId: Long? = entity.foodItemId
        if (_tmpFoodItemId == null) {
          statement.bindNull(4)
        } else {
          statement.bindLong(4, _tmpFoodItemId)
        }
        statement.bindText(5, entity.foodName)
        statement.bindText(6, entity.servingLabel)
        statement.bindDouble(7, entity.servings)
        statement.bindLong(8, entity.calories.toLong())
        statement.bindDouble(9, entity.proteinG)
        statement.bindDouble(10, entity.carbsG)
        statement.bindDouble(11, entity.fatG)
        statement.bindDouble(12, entity.fiberG)
        statement.bindDouble(13, entity.sugarG)
        statement.bindLong(14, entity.sodiumMg.toLong())
        statement.bindText(15, entity.imageUrl)
        statement.bindText(16, entity.localPhotoPath)
        statement.bindLong(17, entity.loggedAt)
        val _tmpSaturatedFatG: Double? = entity.saturatedFatG
        if (_tmpSaturatedFatG == null) {
          statement.bindNull(18)
        } else {
          statement.bindDouble(18, _tmpSaturatedFatG)
        }
        val _tmpPolyFatG: Double? = entity.polyFatG
        if (_tmpPolyFatG == null) {
          statement.bindNull(19)
        } else {
          statement.bindDouble(19, _tmpPolyFatG)
        }
        val _tmpMonoFatG: Double? = entity.monoFatG
        if (_tmpMonoFatG == null) {
          statement.bindNull(20)
        } else {
          statement.bindDouble(20, _tmpMonoFatG)
        }
        val _tmpTransFatG: Double? = entity.transFatG
        if (_tmpTransFatG == null) {
          statement.bindNull(21)
        } else {
          statement.bindDouble(21, _tmpTransFatG)
        }
        val _tmpCholesterolMg: Double? = entity.cholesterolMg
        if (_tmpCholesterolMg == null) {
          statement.bindNull(22)
        } else {
          statement.bindDouble(22, _tmpCholesterolMg)
        }
        statement.bindText(23, entity.nutrientPresenceFlags)
        statement.bindText(24, entity.sourceTag)
        statement.bindLong(25, entity.id)
      }
    }
    this.__updateAdapterOfFoodItemEntity = object : EntityDeleteOrUpdateAdapter<FoodItemEntity>() {
      protected override fun createQuery(): String = "UPDATE OR ABORT `food_items` SET `id` = ?,`name` = ?,`category` = ?,`servingLabel` = ?,`servingGrams` = ?,`calories` = ?,`proteinG` = ?,`carbsG` = ?,`fatG` = ?,`fiberG` = ?,`sugarG` = ?,`sodiumMg` = ?,`isIndianFood` = ?,`isCustomRecipe` = ?,`ingredientsNote` = ?,`barcode` = ?,`source` = ?,`imageUrl` = ?,`localPhotoPath` = ?,`saturatedFatG` = ?,`polyFatG` = ?,`monoFatG` = ?,`transFatG` = ?,`cholesterolMg` = ?,`isCustomFood` = ?,`isVerified` = ?,`nutrientPresenceFlags` = ? WHERE `id` = ?"

      protected override fun bind(statement: SQLiteStatement, entity: FoodItemEntity) {
        statement.bindLong(1, entity.id)
        statement.bindText(2, entity.name)
        statement.bindText(3, entity.category)
        statement.bindText(4, entity.servingLabel)
        statement.bindLong(5, entity.servingGrams.toLong())
        statement.bindLong(6, entity.calories.toLong())
        statement.bindDouble(7, entity.proteinG)
        statement.bindDouble(8, entity.carbsG)
        statement.bindDouble(9, entity.fatG)
        statement.bindDouble(10, entity.fiberG)
        statement.bindDouble(11, entity.sugarG)
        statement.bindLong(12, entity.sodiumMg.toLong())
        val _tmp: Int = if (entity.isIndianFood) 1 else 0
        statement.bindLong(13, _tmp.toLong())
        val _tmp_1: Int = if (entity.isCustomRecipe) 1 else 0
        statement.bindLong(14, _tmp_1.toLong())
        statement.bindText(15, entity.ingredientsNote)
        statement.bindText(16, entity.barcode)
        statement.bindText(17, entity.source)
        statement.bindText(18, entity.imageUrl)
        statement.bindText(19, entity.localPhotoPath)
        val _tmpSaturatedFatG: Double? = entity.saturatedFatG
        if (_tmpSaturatedFatG == null) {
          statement.bindNull(20)
        } else {
          statement.bindDouble(20, _tmpSaturatedFatG)
        }
        val _tmpPolyFatG: Double? = entity.polyFatG
        if (_tmpPolyFatG == null) {
          statement.bindNull(21)
        } else {
          statement.bindDouble(21, _tmpPolyFatG)
        }
        val _tmpMonoFatG: Double? = entity.monoFatG
        if (_tmpMonoFatG == null) {
          statement.bindNull(22)
        } else {
          statement.bindDouble(22, _tmpMonoFatG)
        }
        val _tmpTransFatG: Double? = entity.transFatG
        if (_tmpTransFatG == null) {
          statement.bindNull(23)
        } else {
          statement.bindDouble(23, _tmpTransFatG)
        }
        val _tmpCholesterolMg: Double? = entity.cholesterolMg
        if (_tmpCholesterolMg == null) {
          statement.bindNull(24)
        } else {
          statement.bindDouble(24, _tmpCholesterolMg)
        }
        val _tmp_2: Int = if (entity.isCustomFood) 1 else 0
        statement.bindLong(25, _tmp_2.toLong())
        val _tmp_3: Int = if (entity.isVerified) 1 else 0
        statement.bindLong(26, _tmp_3.toLong())
        statement.bindText(27, entity.nutrientPresenceFlags)
        statement.bindLong(28, entity.id)
      }
    }
    this.__updateAdapterOfSavedMealEntity = object : EntityDeleteOrUpdateAdapter<SavedMealEntity>() {
      protected override fun createQuery(): String = "UPDATE OR ABORT `saved_meals` SET `id` = ?,`name` = ?,`createdAt` = ?,`updatedAt` = ? WHERE `id` = ?"

      protected override fun bind(statement: SQLiteStatement, entity: SavedMealEntity) {
        statement.bindLong(1, entity.id)
        statement.bindText(2, entity.name)
        statement.bindLong(3, entity.createdAt)
        statement.bindLong(4, entity.updatedAt)
        statement.bindLong(5, entity.id)
      }
    }
    this.__updateAdapterOfAuthoredRecipeEntity = object : EntityDeleteOrUpdateAdapter<AuthoredRecipeEntity>() {
      protected override fun createQuery(): String = "UPDATE OR ABORT `authored_recipes` SET `id` = ?,`name` = ?,`catalogFoodId` = ?,`yieldServings` = ?,`servingLabel` = ?,`notes` = ?,`localPhotoPath` = ?,`createdAt` = ?,`updatedAt` = ? WHERE `id` = ?"

      protected override fun bind(statement: SQLiteStatement, entity: AuthoredRecipeEntity) {
        statement.bindLong(1, entity.id)
        statement.bindText(2, entity.name)
        val _tmpCatalogFoodId: Long? = entity.catalogFoodId
        if (_tmpCatalogFoodId == null) {
          statement.bindNull(3)
        } else {
          statement.bindLong(3, _tmpCatalogFoodId)
        }
        statement.bindDouble(4, entity.yieldServings)
        statement.bindText(5, entity.servingLabel)
        statement.bindText(6, entity.notes)
        statement.bindText(7, entity.localPhotoPath)
        statement.bindLong(8, entity.createdAt)
        statement.bindLong(9, entity.updatedAt)
        statement.bindLong(10, entity.id)
      }
    }
  }

  public override suspend fun insertFoodItems(items: List<FoodItemEntity>): Unit = performSuspending(__db, false, true) { _connection ->
    __insertAdapterOfFoodItemEntity.insert(_connection, items)
  }

  public override suspend fun insertFoodItem(item: FoodItemEntity): Long = performSuspending(__db, false, true) { _connection ->
    val _result: Long = __insertAdapterOfFoodItemEntity.insertAndReturnId(_connection, item)
    _result
  }

  public override suspend fun insertFoodLog(log: FoodLogEntity): Long = performSuspending(__db, false, true) { _connection ->
    val _result: Long = __insertAdapterOfFoodLogEntity.insertAndReturnId(_connection, log)
    _result
  }

  public override suspend fun insertSavedMeal(meal: SavedMealEntity): Long = performSuspending(__db, false, true) { _connection ->
    val _result: Long = __insertAdapterOfSavedMealEntity.insertAndReturnId(_connection, meal)
    _result
  }

  public override suspend fun insertSavedMealItems(items: List<SavedMealItemEntity>): Unit = performSuspending(__db, false, true) { _connection ->
    __insertAdapterOfSavedMealItemEntity.insert(_connection, items)
  }

  public override suspend fun insertAuthoredRecipe(recipe: AuthoredRecipeEntity): Long = performSuspending(__db, false, true) { _connection ->
    val _result: Long = __insertAdapterOfAuthoredRecipeEntity.insertAndReturnId(_connection, recipe)
    _result
  }

  public override suspend fun insertRecipeIngredients(ingredients: List<RecipeIngredientEntity>): Unit = performSuspending(__db, false, true) { _connection ->
    __insertAdapterOfRecipeIngredientEntity.insert(_connection, ingredients)
  }

  public override suspend fun insertExerciseEnergy(entry: ExerciseEnergyEntity): Long = performSuspending(__db, false, true) { _connection ->
    val _result: Long = __insertAdapterOfExerciseEnergyEntity.insertAndReturnId(_connection, entry)
    _result
  }

  public override suspend fun upsertNutritionGoalHistory(entry: NutritionGoalHistoryEntity): Long = performSuspending(__db, false, true) { _connection ->
    val _result: Long = __insertAdapterOfNutritionGoalHistoryEntity.insertAndReturnId(_connection, entry)
    _result
  }

  public override suspend fun upsertSteps(entry: StepsLogEntity): Long = performSuspending(__db, false, true) { _connection ->
    val _result: Long = __insertAdapterOfStepsLogEntity.insertAndReturnId(_connection, entry)
    _result
  }

  public override suspend fun deleteFoodItem(item: FoodItemEntity): Unit = performSuspending(__db, false, true) { _connection ->
    __deleteAdapterOfFoodItemEntity.handle(_connection, item)
  }

  public override suspend fun deleteFoodLog(log: FoodLogEntity): Unit = performSuspending(__db, false, true) { _connection ->
    __deleteAdapterOfFoodLogEntity.handle(_connection, log)
  }

  public override suspend fun deleteSavedMeal(meal: SavedMealEntity): Unit = performSuspending(__db, false, true) { _connection ->
    __deleteAdapterOfSavedMealEntity.handle(_connection, meal)
  }

  public override suspend fun deleteAuthoredRecipe(recipe: AuthoredRecipeEntity): Unit = performSuspending(__db, false, true) { _connection ->
    __deleteAdapterOfAuthoredRecipeEntity.handle(_connection, recipe)
  }

  public override suspend fun deleteExerciseEnergy(entry: ExerciseEnergyEntity): Unit = performSuspending(__db, false, true) { _connection ->
    __deleteAdapterOfExerciseEnergyEntity.handle(_connection, entry)
  }

  public override suspend fun updateFoodLog(log: FoodLogEntity): Unit = performSuspending(__db, false, true) { _connection ->
    __updateAdapterOfFoodLogEntity.handle(_connection, log)
  }

  public override suspend fun updateFoodItem(item: FoodItemEntity): Unit = performSuspending(__db, false, true) { _connection ->
    __updateAdapterOfFoodItemEntity.handle(_connection, item)
  }

  public override suspend fun updateSavedMeal(meal: SavedMealEntity): Unit = performSuspending(__db, false, true) { _connection ->
    __updateAdapterOfSavedMealEntity.handle(_connection, meal)
  }

  public override suspend fun updateAuthoredRecipe(recipe: AuthoredRecipeEntity): Unit = performSuspending(__db, false, true) { _connection ->
    __updateAdapterOfAuthoredRecipeEntity.handle(_connection, recipe)
  }

  public override fun observeFoodCatalog(): Flow<List<FoodItemEntity>> {
    val _sql: String = "SELECT * FROM food_items ORDER BY isCustomRecipe DESC, isIndianFood DESC, name ASC"
    return createFlow(__db, false, arrayOf("food_items")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfName: Int = getColumnIndexOrThrow(_stmt, "name")
        val _columnIndexOfCategory: Int = getColumnIndexOrThrow(_stmt, "category")
        val _columnIndexOfServingLabel: Int = getColumnIndexOrThrow(_stmt, "servingLabel")
        val _columnIndexOfServingGrams: Int = getColumnIndexOrThrow(_stmt, "servingGrams")
        val _columnIndexOfCalories: Int = getColumnIndexOrThrow(_stmt, "calories")
        val _columnIndexOfProteinG: Int = getColumnIndexOrThrow(_stmt, "proteinG")
        val _columnIndexOfCarbsG: Int = getColumnIndexOrThrow(_stmt, "carbsG")
        val _columnIndexOfFatG: Int = getColumnIndexOrThrow(_stmt, "fatG")
        val _columnIndexOfFiberG: Int = getColumnIndexOrThrow(_stmt, "fiberG")
        val _columnIndexOfSugarG: Int = getColumnIndexOrThrow(_stmt, "sugarG")
        val _columnIndexOfSodiumMg: Int = getColumnIndexOrThrow(_stmt, "sodiumMg")
        val _columnIndexOfIsIndianFood: Int = getColumnIndexOrThrow(_stmt, "isIndianFood")
        val _columnIndexOfIsCustomRecipe: Int = getColumnIndexOrThrow(_stmt, "isCustomRecipe")
        val _columnIndexOfIngredientsNote: Int = getColumnIndexOrThrow(_stmt, "ingredientsNote")
        val _columnIndexOfBarcode: Int = getColumnIndexOrThrow(_stmt, "barcode")
        val _columnIndexOfSource: Int = getColumnIndexOrThrow(_stmt, "source")
        val _columnIndexOfImageUrl: Int = getColumnIndexOrThrow(_stmt, "imageUrl")
        val _columnIndexOfLocalPhotoPath: Int = getColumnIndexOrThrow(_stmt, "localPhotoPath")
        val _columnIndexOfSaturatedFatG: Int = getColumnIndexOrThrow(_stmt, "saturatedFatG")
        val _columnIndexOfPolyFatG: Int = getColumnIndexOrThrow(_stmt, "polyFatG")
        val _columnIndexOfMonoFatG: Int = getColumnIndexOrThrow(_stmt, "monoFatG")
        val _columnIndexOfTransFatG: Int = getColumnIndexOrThrow(_stmt, "transFatG")
        val _columnIndexOfCholesterolMg: Int = getColumnIndexOrThrow(_stmt, "cholesterolMg")
        val _columnIndexOfIsCustomFood: Int = getColumnIndexOrThrow(_stmt, "isCustomFood")
        val _columnIndexOfIsVerified: Int = getColumnIndexOrThrow(_stmt, "isVerified")
        val _columnIndexOfNutrientPresenceFlags: Int = getColumnIndexOrThrow(_stmt, "nutrientPresenceFlags")
        val _result: MutableList<FoodItemEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: FoodItemEntity
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpName: String
          _tmpName = _stmt.getText(_columnIndexOfName)
          val _tmpCategory: String
          _tmpCategory = _stmt.getText(_columnIndexOfCategory)
          val _tmpServingLabel: String
          _tmpServingLabel = _stmt.getText(_columnIndexOfServingLabel)
          val _tmpServingGrams: Int
          _tmpServingGrams = _stmt.getLong(_columnIndexOfServingGrams).toInt()
          val _tmpCalories: Int
          _tmpCalories = _stmt.getLong(_columnIndexOfCalories).toInt()
          val _tmpProteinG: Double
          _tmpProteinG = _stmt.getDouble(_columnIndexOfProteinG)
          val _tmpCarbsG: Double
          _tmpCarbsG = _stmt.getDouble(_columnIndexOfCarbsG)
          val _tmpFatG: Double
          _tmpFatG = _stmt.getDouble(_columnIndexOfFatG)
          val _tmpFiberG: Double
          _tmpFiberG = _stmt.getDouble(_columnIndexOfFiberG)
          val _tmpSugarG: Double
          _tmpSugarG = _stmt.getDouble(_columnIndexOfSugarG)
          val _tmpSodiumMg: Int
          _tmpSodiumMg = _stmt.getLong(_columnIndexOfSodiumMg).toInt()
          val _tmpIsIndianFood: Boolean
          val _tmp: Int
          _tmp = _stmt.getLong(_columnIndexOfIsIndianFood).toInt()
          _tmpIsIndianFood = _tmp != 0
          val _tmpIsCustomRecipe: Boolean
          val _tmp_1: Int
          _tmp_1 = _stmt.getLong(_columnIndexOfIsCustomRecipe).toInt()
          _tmpIsCustomRecipe = _tmp_1 != 0
          val _tmpIngredientsNote: String
          _tmpIngredientsNote = _stmt.getText(_columnIndexOfIngredientsNote)
          val _tmpBarcode: String
          _tmpBarcode = _stmt.getText(_columnIndexOfBarcode)
          val _tmpSource: String
          _tmpSource = _stmt.getText(_columnIndexOfSource)
          val _tmpImageUrl: String
          _tmpImageUrl = _stmt.getText(_columnIndexOfImageUrl)
          val _tmpLocalPhotoPath: String
          _tmpLocalPhotoPath = _stmt.getText(_columnIndexOfLocalPhotoPath)
          val _tmpSaturatedFatG: Double?
          if (_stmt.isNull(_columnIndexOfSaturatedFatG)) {
            _tmpSaturatedFatG = null
          } else {
            _tmpSaturatedFatG = _stmt.getDouble(_columnIndexOfSaturatedFatG)
          }
          val _tmpPolyFatG: Double?
          if (_stmt.isNull(_columnIndexOfPolyFatG)) {
            _tmpPolyFatG = null
          } else {
            _tmpPolyFatG = _stmt.getDouble(_columnIndexOfPolyFatG)
          }
          val _tmpMonoFatG: Double?
          if (_stmt.isNull(_columnIndexOfMonoFatG)) {
            _tmpMonoFatG = null
          } else {
            _tmpMonoFatG = _stmt.getDouble(_columnIndexOfMonoFatG)
          }
          val _tmpTransFatG: Double?
          if (_stmt.isNull(_columnIndexOfTransFatG)) {
            _tmpTransFatG = null
          } else {
            _tmpTransFatG = _stmt.getDouble(_columnIndexOfTransFatG)
          }
          val _tmpCholesterolMg: Double?
          if (_stmt.isNull(_columnIndexOfCholesterolMg)) {
            _tmpCholesterolMg = null
          } else {
            _tmpCholesterolMg = _stmt.getDouble(_columnIndexOfCholesterolMg)
          }
          val _tmpIsCustomFood: Boolean
          val _tmp_2: Int
          _tmp_2 = _stmt.getLong(_columnIndexOfIsCustomFood).toInt()
          _tmpIsCustomFood = _tmp_2 != 0
          val _tmpIsVerified: Boolean
          val _tmp_3: Int
          _tmp_3 = _stmt.getLong(_columnIndexOfIsVerified).toInt()
          _tmpIsVerified = _tmp_3 != 0
          val _tmpNutrientPresenceFlags: String
          _tmpNutrientPresenceFlags = _stmt.getText(_columnIndexOfNutrientPresenceFlags)
          _item = FoodItemEntity(_tmpId,_tmpName,_tmpCategory,_tmpServingLabel,_tmpServingGrams,_tmpCalories,_tmpProteinG,_tmpCarbsG,_tmpFatG,_tmpFiberG,_tmpSugarG,_tmpSodiumMg,_tmpIsIndianFood,_tmpIsCustomRecipe,_tmpIngredientsNote,_tmpBarcode,_tmpSource,_tmpImageUrl,_tmpLocalPhotoPath,_tmpSaturatedFatG,_tmpPolyFatG,_tmpMonoFatG,_tmpTransFatG,_tmpCholesterolMg,_tmpIsCustomFood,_tmpIsVerified,_tmpNutrientPresenceFlags)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun countFoodItems(): Int {
    val _sql: String = "SELECT COUNT(*) FROM food_items"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _result: Int
        if (_stmt.step()) {
          val _tmp: Int
          _tmp = _stmt.getLong(0).toInt()
          _result = _tmp
        } else {
          _result = 0
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override fun observeFoodLogsForDay(epochDay: Long): Flow<List<FoodLogEntity>> {
    val _sql: String = "SELECT * FROM food_logs WHERE dateEpochDay = ? ORDER BY loggedAt DESC"
    return createFlow(__db, false, arrayOf("food_logs")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, epochDay)
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfDateEpochDay: Int = getColumnIndexOrThrow(_stmt, "dateEpochDay")
        val _columnIndexOfMealType: Int = getColumnIndexOrThrow(_stmt, "mealType")
        val _columnIndexOfFoodItemId: Int = getColumnIndexOrThrow(_stmt, "foodItemId")
        val _columnIndexOfFoodName: Int = getColumnIndexOrThrow(_stmt, "foodName")
        val _columnIndexOfServingLabel: Int = getColumnIndexOrThrow(_stmt, "servingLabel")
        val _columnIndexOfServings: Int = getColumnIndexOrThrow(_stmt, "servings")
        val _columnIndexOfCalories: Int = getColumnIndexOrThrow(_stmt, "calories")
        val _columnIndexOfProteinG: Int = getColumnIndexOrThrow(_stmt, "proteinG")
        val _columnIndexOfCarbsG: Int = getColumnIndexOrThrow(_stmt, "carbsG")
        val _columnIndexOfFatG: Int = getColumnIndexOrThrow(_stmt, "fatG")
        val _columnIndexOfFiberG: Int = getColumnIndexOrThrow(_stmt, "fiberG")
        val _columnIndexOfSugarG: Int = getColumnIndexOrThrow(_stmt, "sugarG")
        val _columnIndexOfSodiumMg: Int = getColumnIndexOrThrow(_stmt, "sodiumMg")
        val _columnIndexOfImageUrl: Int = getColumnIndexOrThrow(_stmt, "imageUrl")
        val _columnIndexOfLocalPhotoPath: Int = getColumnIndexOrThrow(_stmt, "localPhotoPath")
        val _columnIndexOfLoggedAt: Int = getColumnIndexOrThrow(_stmt, "loggedAt")
        val _columnIndexOfSaturatedFatG: Int = getColumnIndexOrThrow(_stmt, "saturatedFatG")
        val _columnIndexOfPolyFatG: Int = getColumnIndexOrThrow(_stmt, "polyFatG")
        val _columnIndexOfMonoFatG: Int = getColumnIndexOrThrow(_stmt, "monoFatG")
        val _columnIndexOfTransFatG: Int = getColumnIndexOrThrow(_stmt, "transFatG")
        val _columnIndexOfCholesterolMg: Int = getColumnIndexOrThrow(_stmt, "cholesterolMg")
        val _columnIndexOfNutrientPresenceFlags: Int = getColumnIndexOrThrow(_stmt, "nutrientPresenceFlags")
        val _columnIndexOfSourceTag: Int = getColumnIndexOrThrow(_stmt, "sourceTag")
        val _result: MutableList<FoodLogEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: FoodLogEntity
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpDateEpochDay: Long
          _tmpDateEpochDay = _stmt.getLong(_columnIndexOfDateEpochDay)
          val _tmpMealType: MealType
          val _tmp: String
          _tmp = _stmt.getText(_columnIndexOfMealType)
          _tmpMealType = __converters.toMealType(_tmp)
          val _tmpFoodItemId: Long?
          if (_stmt.isNull(_columnIndexOfFoodItemId)) {
            _tmpFoodItemId = null
          } else {
            _tmpFoodItemId = _stmt.getLong(_columnIndexOfFoodItemId)
          }
          val _tmpFoodName: String
          _tmpFoodName = _stmt.getText(_columnIndexOfFoodName)
          val _tmpServingLabel: String
          _tmpServingLabel = _stmt.getText(_columnIndexOfServingLabel)
          val _tmpServings: Double
          _tmpServings = _stmt.getDouble(_columnIndexOfServings)
          val _tmpCalories: Int
          _tmpCalories = _stmt.getLong(_columnIndexOfCalories).toInt()
          val _tmpProteinG: Double
          _tmpProteinG = _stmt.getDouble(_columnIndexOfProteinG)
          val _tmpCarbsG: Double
          _tmpCarbsG = _stmt.getDouble(_columnIndexOfCarbsG)
          val _tmpFatG: Double
          _tmpFatG = _stmt.getDouble(_columnIndexOfFatG)
          val _tmpFiberG: Double
          _tmpFiberG = _stmt.getDouble(_columnIndexOfFiberG)
          val _tmpSugarG: Double
          _tmpSugarG = _stmt.getDouble(_columnIndexOfSugarG)
          val _tmpSodiumMg: Int
          _tmpSodiumMg = _stmt.getLong(_columnIndexOfSodiumMg).toInt()
          val _tmpImageUrl: String
          _tmpImageUrl = _stmt.getText(_columnIndexOfImageUrl)
          val _tmpLocalPhotoPath: String
          _tmpLocalPhotoPath = _stmt.getText(_columnIndexOfLocalPhotoPath)
          val _tmpLoggedAt: Long
          _tmpLoggedAt = _stmt.getLong(_columnIndexOfLoggedAt)
          val _tmpSaturatedFatG: Double?
          if (_stmt.isNull(_columnIndexOfSaturatedFatG)) {
            _tmpSaturatedFatG = null
          } else {
            _tmpSaturatedFatG = _stmt.getDouble(_columnIndexOfSaturatedFatG)
          }
          val _tmpPolyFatG: Double?
          if (_stmt.isNull(_columnIndexOfPolyFatG)) {
            _tmpPolyFatG = null
          } else {
            _tmpPolyFatG = _stmt.getDouble(_columnIndexOfPolyFatG)
          }
          val _tmpMonoFatG: Double?
          if (_stmt.isNull(_columnIndexOfMonoFatG)) {
            _tmpMonoFatG = null
          } else {
            _tmpMonoFatG = _stmt.getDouble(_columnIndexOfMonoFatG)
          }
          val _tmpTransFatG: Double?
          if (_stmt.isNull(_columnIndexOfTransFatG)) {
            _tmpTransFatG = null
          } else {
            _tmpTransFatG = _stmt.getDouble(_columnIndexOfTransFatG)
          }
          val _tmpCholesterolMg: Double?
          if (_stmt.isNull(_columnIndexOfCholesterolMg)) {
            _tmpCholesterolMg = null
          } else {
            _tmpCholesterolMg = _stmt.getDouble(_columnIndexOfCholesterolMg)
          }
          val _tmpNutrientPresenceFlags: String
          _tmpNutrientPresenceFlags = _stmt.getText(_columnIndexOfNutrientPresenceFlags)
          val _tmpSourceTag: String
          _tmpSourceTag = _stmt.getText(_columnIndexOfSourceTag)
          _item = FoodLogEntity(_tmpId,_tmpDateEpochDay,_tmpMealType,_tmpFoodItemId,_tmpFoodName,_tmpServingLabel,_tmpServings,_tmpCalories,_tmpProteinG,_tmpCarbsG,_tmpFatG,_tmpFiberG,_tmpSugarG,_tmpSodiumMg,_tmpImageUrl,_tmpLocalPhotoPath,_tmpLoggedAt,_tmpSaturatedFatG,_tmpPolyFatG,_tmpMonoFatG,_tmpTransFatG,_tmpCholesterolMg,_tmpNutrientPresenceFlags,_tmpSourceTag)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override fun observeFoodLogsSince(startEpochDay: Long): Flow<List<FoodLogEntity>> {
    val _sql: String = "SELECT * FROM food_logs WHERE dateEpochDay >= ? ORDER BY dateEpochDay DESC"
    return createFlow(__db, false, arrayOf("food_logs")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, startEpochDay)
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfDateEpochDay: Int = getColumnIndexOrThrow(_stmt, "dateEpochDay")
        val _columnIndexOfMealType: Int = getColumnIndexOrThrow(_stmt, "mealType")
        val _columnIndexOfFoodItemId: Int = getColumnIndexOrThrow(_stmt, "foodItemId")
        val _columnIndexOfFoodName: Int = getColumnIndexOrThrow(_stmt, "foodName")
        val _columnIndexOfServingLabel: Int = getColumnIndexOrThrow(_stmt, "servingLabel")
        val _columnIndexOfServings: Int = getColumnIndexOrThrow(_stmt, "servings")
        val _columnIndexOfCalories: Int = getColumnIndexOrThrow(_stmt, "calories")
        val _columnIndexOfProteinG: Int = getColumnIndexOrThrow(_stmt, "proteinG")
        val _columnIndexOfCarbsG: Int = getColumnIndexOrThrow(_stmt, "carbsG")
        val _columnIndexOfFatG: Int = getColumnIndexOrThrow(_stmt, "fatG")
        val _columnIndexOfFiberG: Int = getColumnIndexOrThrow(_stmt, "fiberG")
        val _columnIndexOfSugarG: Int = getColumnIndexOrThrow(_stmt, "sugarG")
        val _columnIndexOfSodiumMg: Int = getColumnIndexOrThrow(_stmt, "sodiumMg")
        val _columnIndexOfImageUrl: Int = getColumnIndexOrThrow(_stmt, "imageUrl")
        val _columnIndexOfLocalPhotoPath: Int = getColumnIndexOrThrow(_stmt, "localPhotoPath")
        val _columnIndexOfLoggedAt: Int = getColumnIndexOrThrow(_stmt, "loggedAt")
        val _columnIndexOfSaturatedFatG: Int = getColumnIndexOrThrow(_stmt, "saturatedFatG")
        val _columnIndexOfPolyFatG: Int = getColumnIndexOrThrow(_stmt, "polyFatG")
        val _columnIndexOfMonoFatG: Int = getColumnIndexOrThrow(_stmt, "monoFatG")
        val _columnIndexOfTransFatG: Int = getColumnIndexOrThrow(_stmt, "transFatG")
        val _columnIndexOfCholesterolMg: Int = getColumnIndexOrThrow(_stmt, "cholesterolMg")
        val _columnIndexOfNutrientPresenceFlags: Int = getColumnIndexOrThrow(_stmt, "nutrientPresenceFlags")
        val _columnIndexOfSourceTag: Int = getColumnIndexOrThrow(_stmt, "sourceTag")
        val _result: MutableList<FoodLogEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: FoodLogEntity
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpDateEpochDay: Long
          _tmpDateEpochDay = _stmt.getLong(_columnIndexOfDateEpochDay)
          val _tmpMealType: MealType
          val _tmp: String
          _tmp = _stmt.getText(_columnIndexOfMealType)
          _tmpMealType = __converters.toMealType(_tmp)
          val _tmpFoodItemId: Long?
          if (_stmt.isNull(_columnIndexOfFoodItemId)) {
            _tmpFoodItemId = null
          } else {
            _tmpFoodItemId = _stmt.getLong(_columnIndexOfFoodItemId)
          }
          val _tmpFoodName: String
          _tmpFoodName = _stmt.getText(_columnIndexOfFoodName)
          val _tmpServingLabel: String
          _tmpServingLabel = _stmt.getText(_columnIndexOfServingLabel)
          val _tmpServings: Double
          _tmpServings = _stmt.getDouble(_columnIndexOfServings)
          val _tmpCalories: Int
          _tmpCalories = _stmt.getLong(_columnIndexOfCalories).toInt()
          val _tmpProteinG: Double
          _tmpProteinG = _stmt.getDouble(_columnIndexOfProteinG)
          val _tmpCarbsG: Double
          _tmpCarbsG = _stmt.getDouble(_columnIndexOfCarbsG)
          val _tmpFatG: Double
          _tmpFatG = _stmt.getDouble(_columnIndexOfFatG)
          val _tmpFiberG: Double
          _tmpFiberG = _stmt.getDouble(_columnIndexOfFiberG)
          val _tmpSugarG: Double
          _tmpSugarG = _stmt.getDouble(_columnIndexOfSugarG)
          val _tmpSodiumMg: Int
          _tmpSodiumMg = _stmt.getLong(_columnIndexOfSodiumMg).toInt()
          val _tmpImageUrl: String
          _tmpImageUrl = _stmt.getText(_columnIndexOfImageUrl)
          val _tmpLocalPhotoPath: String
          _tmpLocalPhotoPath = _stmt.getText(_columnIndexOfLocalPhotoPath)
          val _tmpLoggedAt: Long
          _tmpLoggedAt = _stmt.getLong(_columnIndexOfLoggedAt)
          val _tmpSaturatedFatG: Double?
          if (_stmt.isNull(_columnIndexOfSaturatedFatG)) {
            _tmpSaturatedFatG = null
          } else {
            _tmpSaturatedFatG = _stmt.getDouble(_columnIndexOfSaturatedFatG)
          }
          val _tmpPolyFatG: Double?
          if (_stmt.isNull(_columnIndexOfPolyFatG)) {
            _tmpPolyFatG = null
          } else {
            _tmpPolyFatG = _stmt.getDouble(_columnIndexOfPolyFatG)
          }
          val _tmpMonoFatG: Double?
          if (_stmt.isNull(_columnIndexOfMonoFatG)) {
            _tmpMonoFatG = null
          } else {
            _tmpMonoFatG = _stmt.getDouble(_columnIndexOfMonoFatG)
          }
          val _tmpTransFatG: Double?
          if (_stmt.isNull(_columnIndexOfTransFatG)) {
            _tmpTransFatG = null
          } else {
            _tmpTransFatG = _stmt.getDouble(_columnIndexOfTransFatG)
          }
          val _tmpCholesterolMg: Double?
          if (_stmt.isNull(_columnIndexOfCholesterolMg)) {
            _tmpCholesterolMg = null
          } else {
            _tmpCholesterolMg = _stmt.getDouble(_columnIndexOfCholesterolMg)
          }
          val _tmpNutrientPresenceFlags: String
          _tmpNutrientPresenceFlags = _stmt.getText(_columnIndexOfNutrientPresenceFlags)
          val _tmpSourceTag: String
          _tmpSourceTag = _stmt.getText(_columnIndexOfSourceTag)
          _item = FoodLogEntity(_tmpId,_tmpDateEpochDay,_tmpMealType,_tmpFoodItemId,_tmpFoodName,_tmpServingLabel,_tmpServings,_tmpCalories,_tmpProteinG,_tmpCarbsG,_tmpFatG,_tmpFiberG,_tmpSugarG,_tmpSodiumMg,_tmpImageUrl,_tmpLocalPhotoPath,_tmpLoggedAt,_tmpSaturatedFatG,_tmpPolyFatG,_tmpMonoFatG,_tmpTransFatG,_tmpCholesterolMg,_tmpNutrientPresenceFlags,_tmpSourceTag)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override fun observeFoodLogsInRange(startEpochDay: Long, endEpochDay: Long): Flow<List<FoodLogEntity>> {
    val _sql: String = "SELECT * FROM food_logs WHERE dateEpochDay BETWEEN ? AND ? ORDER BY dateEpochDay ASC, loggedAt ASC"
    return createFlow(__db, false, arrayOf("food_logs")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, startEpochDay)
        _argIndex = 2
        _stmt.bindLong(_argIndex, endEpochDay)
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfDateEpochDay: Int = getColumnIndexOrThrow(_stmt, "dateEpochDay")
        val _columnIndexOfMealType: Int = getColumnIndexOrThrow(_stmt, "mealType")
        val _columnIndexOfFoodItemId: Int = getColumnIndexOrThrow(_stmt, "foodItemId")
        val _columnIndexOfFoodName: Int = getColumnIndexOrThrow(_stmt, "foodName")
        val _columnIndexOfServingLabel: Int = getColumnIndexOrThrow(_stmt, "servingLabel")
        val _columnIndexOfServings: Int = getColumnIndexOrThrow(_stmt, "servings")
        val _columnIndexOfCalories: Int = getColumnIndexOrThrow(_stmt, "calories")
        val _columnIndexOfProteinG: Int = getColumnIndexOrThrow(_stmt, "proteinG")
        val _columnIndexOfCarbsG: Int = getColumnIndexOrThrow(_stmt, "carbsG")
        val _columnIndexOfFatG: Int = getColumnIndexOrThrow(_stmt, "fatG")
        val _columnIndexOfFiberG: Int = getColumnIndexOrThrow(_stmt, "fiberG")
        val _columnIndexOfSugarG: Int = getColumnIndexOrThrow(_stmt, "sugarG")
        val _columnIndexOfSodiumMg: Int = getColumnIndexOrThrow(_stmt, "sodiumMg")
        val _columnIndexOfImageUrl: Int = getColumnIndexOrThrow(_stmt, "imageUrl")
        val _columnIndexOfLocalPhotoPath: Int = getColumnIndexOrThrow(_stmt, "localPhotoPath")
        val _columnIndexOfLoggedAt: Int = getColumnIndexOrThrow(_stmt, "loggedAt")
        val _columnIndexOfSaturatedFatG: Int = getColumnIndexOrThrow(_stmt, "saturatedFatG")
        val _columnIndexOfPolyFatG: Int = getColumnIndexOrThrow(_stmt, "polyFatG")
        val _columnIndexOfMonoFatG: Int = getColumnIndexOrThrow(_stmt, "monoFatG")
        val _columnIndexOfTransFatG: Int = getColumnIndexOrThrow(_stmt, "transFatG")
        val _columnIndexOfCholesterolMg: Int = getColumnIndexOrThrow(_stmt, "cholesterolMg")
        val _columnIndexOfNutrientPresenceFlags: Int = getColumnIndexOrThrow(_stmt, "nutrientPresenceFlags")
        val _columnIndexOfSourceTag: Int = getColumnIndexOrThrow(_stmt, "sourceTag")
        val _result: MutableList<FoodLogEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: FoodLogEntity
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpDateEpochDay: Long
          _tmpDateEpochDay = _stmt.getLong(_columnIndexOfDateEpochDay)
          val _tmpMealType: MealType
          val _tmp: String
          _tmp = _stmt.getText(_columnIndexOfMealType)
          _tmpMealType = __converters.toMealType(_tmp)
          val _tmpFoodItemId: Long?
          if (_stmt.isNull(_columnIndexOfFoodItemId)) {
            _tmpFoodItemId = null
          } else {
            _tmpFoodItemId = _stmt.getLong(_columnIndexOfFoodItemId)
          }
          val _tmpFoodName: String
          _tmpFoodName = _stmt.getText(_columnIndexOfFoodName)
          val _tmpServingLabel: String
          _tmpServingLabel = _stmt.getText(_columnIndexOfServingLabel)
          val _tmpServings: Double
          _tmpServings = _stmt.getDouble(_columnIndexOfServings)
          val _tmpCalories: Int
          _tmpCalories = _stmt.getLong(_columnIndexOfCalories).toInt()
          val _tmpProteinG: Double
          _tmpProteinG = _stmt.getDouble(_columnIndexOfProteinG)
          val _tmpCarbsG: Double
          _tmpCarbsG = _stmt.getDouble(_columnIndexOfCarbsG)
          val _tmpFatG: Double
          _tmpFatG = _stmt.getDouble(_columnIndexOfFatG)
          val _tmpFiberG: Double
          _tmpFiberG = _stmt.getDouble(_columnIndexOfFiberG)
          val _tmpSugarG: Double
          _tmpSugarG = _stmt.getDouble(_columnIndexOfSugarG)
          val _tmpSodiumMg: Int
          _tmpSodiumMg = _stmt.getLong(_columnIndexOfSodiumMg).toInt()
          val _tmpImageUrl: String
          _tmpImageUrl = _stmt.getText(_columnIndexOfImageUrl)
          val _tmpLocalPhotoPath: String
          _tmpLocalPhotoPath = _stmt.getText(_columnIndexOfLocalPhotoPath)
          val _tmpLoggedAt: Long
          _tmpLoggedAt = _stmt.getLong(_columnIndexOfLoggedAt)
          val _tmpSaturatedFatG: Double?
          if (_stmt.isNull(_columnIndexOfSaturatedFatG)) {
            _tmpSaturatedFatG = null
          } else {
            _tmpSaturatedFatG = _stmt.getDouble(_columnIndexOfSaturatedFatG)
          }
          val _tmpPolyFatG: Double?
          if (_stmt.isNull(_columnIndexOfPolyFatG)) {
            _tmpPolyFatG = null
          } else {
            _tmpPolyFatG = _stmt.getDouble(_columnIndexOfPolyFatG)
          }
          val _tmpMonoFatG: Double?
          if (_stmt.isNull(_columnIndexOfMonoFatG)) {
            _tmpMonoFatG = null
          } else {
            _tmpMonoFatG = _stmt.getDouble(_columnIndexOfMonoFatG)
          }
          val _tmpTransFatG: Double?
          if (_stmt.isNull(_columnIndexOfTransFatG)) {
            _tmpTransFatG = null
          } else {
            _tmpTransFatG = _stmt.getDouble(_columnIndexOfTransFatG)
          }
          val _tmpCholesterolMg: Double?
          if (_stmt.isNull(_columnIndexOfCholesterolMg)) {
            _tmpCholesterolMg = null
          } else {
            _tmpCholesterolMg = _stmt.getDouble(_columnIndexOfCholesterolMg)
          }
          val _tmpNutrientPresenceFlags: String
          _tmpNutrientPresenceFlags = _stmt.getText(_columnIndexOfNutrientPresenceFlags)
          val _tmpSourceTag: String
          _tmpSourceTag = _stmt.getText(_columnIndexOfSourceTag)
          _item = FoodLogEntity(_tmpId,_tmpDateEpochDay,_tmpMealType,_tmpFoodItemId,_tmpFoodName,_tmpServingLabel,_tmpServings,_tmpCalories,_tmpProteinG,_tmpCarbsG,_tmpFatG,_tmpFiberG,_tmpSugarG,_tmpSodiumMg,_tmpImageUrl,_tmpLocalPhotoPath,_tmpLoggedAt,_tmpSaturatedFatG,_tmpPolyFatG,_tmpMonoFatG,_tmpTransFatG,_tmpCholesterolMg,_tmpNutrientPresenceFlags,_tmpSourceTag)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override fun observeAllFoodLogs(): Flow<List<FoodLogEntity>> {
    val _sql: String = "SELECT * FROM food_logs ORDER BY dateEpochDay DESC"
    return createFlow(__db, false, arrayOf("food_logs")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfDateEpochDay: Int = getColumnIndexOrThrow(_stmt, "dateEpochDay")
        val _columnIndexOfMealType: Int = getColumnIndexOrThrow(_stmt, "mealType")
        val _columnIndexOfFoodItemId: Int = getColumnIndexOrThrow(_stmt, "foodItemId")
        val _columnIndexOfFoodName: Int = getColumnIndexOrThrow(_stmt, "foodName")
        val _columnIndexOfServingLabel: Int = getColumnIndexOrThrow(_stmt, "servingLabel")
        val _columnIndexOfServings: Int = getColumnIndexOrThrow(_stmt, "servings")
        val _columnIndexOfCalories: Int = getColumnIndexOrThrow(_stmt, "calories")
        val _columnIndexOfProteinG: Int = getColumnIndexOrThrow(_stmt, "proteinG")
        val _columnIndexOfCarbsG: Int = getColumnIndexOrThrow(_stmt, "carbsG")
        val _columnIndexOfFatG: Int = getColumnIndexOrThrow(_stmt, "fatG")
        val _columnIndexOfFiberG: Int = getColumnIndexOrThrow(_stmt, "fiberG")
        val _columnIndexOfSugarG: Int = getColumnIndexOrThrow(_stmt, "sugarG")
        val _columnIndexOfSodiumMg: Int = getColumnIndexOrThrow(_stmt, "sodiumMg")
        val _columnIndexOfImageUrl: Int = getColumnIndexOrThrow(_stmt, "imageUrl")
        val _columnIndexOfLocalPhotoPath: Int = getColumnIndexOrThrow(_stmt, "localPhotoPath")
        val _columnIndexOfLoggedAt: Int = getColumnIndexOrThrow(_stmt, "loggedAt")
        val _columnIndexOfSaturatedFatG: Int = getColumnIndexOrThrow(_stmt, "saturatedFatG")
        val _columnIndexOfPolyFatG: Int = getColumnIndexOrThrow(_stmt, "polyFatG")
        val _columnIndexOfMonoFatG: Int = getColumnIndexOrThrow(_stmt, "monoFatG")
        val _columnIndexOfTransFatG: Int = getColumnIndexOrThrow(_stmt, "transFatG")
        val _columnIndexOfCholesterolMg: Int = getColumnIndexOrThrow(_stmt, "cholesterolMg")
        val _columnIndexOfNutrientPresenceFlags: Int = getColumnIndexOrThrow(_stmt, "nutrientPresenceFlags")
        val _columnIndexOfSourceTag: Int = getColumnIndexOrThrow(_stmt, "sourceTag")
        val _result: MutableList<FoodLogEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: FoodLogEntity
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpDateEpochDay: Long
          _tmpDateEpochDay = _stmt.getLong(_columnIndexOfDateEpochDay)
          val _tmpMealType: MealType
          val _tmp: String
          _tmp = _stmt.getText(_columnIndexOfMealType)
          _tmpMealType = __converters.toMealType(_tmp)
          val _tmpFoodItemId: Long?
          if (_stmt.isNull(_columnIndexOfFoodItemId)) {
            _tmpFoodItemId = null
          } else {
            _tmpFoodItemId = _stmt.getLong(_columnIndexOfFoodItemId)
          }
          val _tmpFoodName: String
          _tmpFoodName = _stmt.getText(_columnIndexOfFoodName)
          val _tmpServingLabel: String
          _tmpServingLabel = _stmt.getText(_columnIndexOfServingLabel)
          val _tmpServings: Double
          _tmpServings = _stmt.getDouble(_columnIndexOfServings)
          val _tmpCalories: Int
          _tmpCalories = _stmt.getLong(_columnIndexOfCalories).toInt()
          val _tmpProteinG: Double
          _tmpProteinG = _stmt.getDouble(_columnIndexOfProteinG)
          val _tmpCarbsG: Double
          _tmpCarbsG = _stmt.getDouble(_columnIndexOfCarbsG)
          val _tmpFatG: Double
          _tmpFatG = _stmt.getDouble(_columnIndexOfFatG)
          val _tmpFiberG: Double
          _tmpFiberG = _stmt.getDouble(_columnIndexOfFiberG)
          val _tmpSugarG: Double
          _tmpSugarG = _stmt.getDouble(_columnIndexOfSugarG)
          val _tmpSodiumMg: Int
          _tmpSodiumMg = _stmt.getLong(_columnIndexOfSodiumMg).toInt()
          val _tmpImageUrl: String
          _tmpImageUrl = _stmt.getText(_columnIndexOfImageUrl)
          val _tmpLocalPhotoPath: String
          _tmpLocalPhotoPath = _stmt.getText(_columnIndexOfLocalPhotoPath)
          val _tmpLoggedAt: Long
          _tmpLoggedAt = _stmt.getLong(_columnIndexOfLoggedAt)
          val _tmpSaturatedFatG: Double?
          if (_stmt.isNull(_columnIndexOfSaturatedFatG)) {
            _tmpSaturatedFatG = null
          } else {
            _tmpSaturatedFatG = _stmt.getDouble(_columnIndexOfSaturatedFatG)
          }
          val _tmpPolyFatG: Double?
          if (_stmt.isNull(_columnIndexOfPolyFatG)) {
            _tmpPolyFatG = null
          } else {
            _tmpPolyFatG = _stmt.getDouble(_columnIndexOfPolyFatG)
          }
          val _tmpMonoFatG: Double?
          if (_stmt.isNull(_columnIndexOfMonoFatG)) {
            _tmpMonoFatG = null
          } else {
            _tmpMonoFatG = _stmt.getDouble(_columnIndexOfMonoFatG)
          }
          val _tmpTransFatG: Double?
          if (_stmt.isNull(_columnIndexOfTransFatG)) {
            _tmpTransFatG = null
          } else {
            _tmpTransFatG = _stmt.getDouble(_columnIndexOfTransFatG)
          }
          val _tmpCholesterolMg: Double?
          if (_stmt.isNull(_columnIndexOfCholesterolMg)) {
            _tmpCholesterolMg = null
          } else {
            _tmpCholesterolMg = _stmt.getDouble(_columnIndexOfCholesterolMg)
          }
          val _tmpNutrientPresenceFlags: String
          _tmpNutrientPresenceFlags = _stmt.getText(_columnIndexOfNutrientPresenceFlags)
          val _tmpSourceTag: String
          _tmpSourceTag = _stmt.getText(_columnIndexOfSourceTag)
          _item = FoodLogEntity(_tmpId,_tmpDateEpochDay,_tmpMealType,_tmpFoodItemId,_tmpFoodName,_tmpServingLabel,_tmpServings,_tmpCalories,_tmpProteinG,_tmpCarbsG,_tmpFatG,_tmpFiberG,_tmpSugarG,_tmpSodiumMg,_tmpImageUrl,_tmpLocalPhotoPath,_tmpLoggedAt,_tmpSaturatedFatG,_tmpPolyFatG,_tmpMonoFatG,_tmpTransFatG,_tmpCholesterolMg,_tmpNutrientPresenceFlags,_tmpSourceTag)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun getAllFoodLogsOnce(): List<FoodLogEntity> {
    val _sql: String = "SELECT * FROM food_logs ORDER BY dateEpochDay DESC, loggedAt DESC"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfDateEpochDay: Int = getColumnIndexOrThrow(_stmt, "dateEpochDay")
        val _columnIndexOfMealType: Int = getColumnIndexOrThrow(_stmt, "mealType")
        val _columnIndexOfFoodItemId: Int = getColumnIndexOrThrow(_stmt, "foodItemId")
        val _columnIndexOfFoodName: Int = getColumnIndexOrThrow(_stmt, "foodName")
        val _columnIndexOfServingLabel: Int = getColumnIndexOrThrow(_stmt, "servingLabel")
        val _columnIndexOfServings: Int = getColumnIndexOrThrow(_stmt, "servings")
        val _columnIndexOfCalories: Int = getColumnIndexOrThrow(_stmt, "calories")
        val _columnIndexOfProteinG: Int = getColumnIndexOrThrow(_stmt, "proteinG")
        val _columnIndexOfCarbsG: Int = getColumnIndexOrThrow(_stmt, "carbsG")
        val _columnIndexOfFatG: Int = getColumnIndexOrThrow(_stmt, "fatG")
        val _columnIndexOfFiberG: Int = getColumnIndexOrThrow(_stmt, "fiberG")
        val _columnIndexOfSugarG: Int = getColumnIndexOrThrow(_stmt, "sugarG")
        val _columnIndexOfSodiumMg: Int = getColumnIndexOrThrow(_stmt, "sodiumMg")
        val _columnIndexOfImageUrl: Int = getColumnIndexOrThrow(_stmt, "imageUrl")
        val _columnIndexOfLocalPhotoPath: Int = getColumnIndexOrThrow(_stmt, "localPhotoPath")
        val _columnIndexOfLoggedAt: Int = getColumnIndexOrThrow(_stmt, "loggedAt")
        val _columnIndexOfSaturatedFatG: Int = getColumnIndexOrThrow(_stmt, "saturatedFatG")
        val _columnIndexOfPolyFatG: Int = getColumnIndexOrThrow(_stmt, "polyFatG")
        val _columnIndexOfMonoFatG: Int = getColumnIndexOrThrow(_stmt, "monoFatG")
        val _columnIndexOfTransFatG: Int = getColumnIndexOrThrow(_stmt, "transFatG")
        val _columnIndexOfCholesterolMg: Int = getColumnIndexOrThrow(_stmt, "cholesterolMg")
        val _columnIndexOfNutrientPresenceFlags: Int = getColumnIndexOrThrow(_stmt, "nutrientPresenceFlags")
        val _columnIndexOfSourceTag: Int = getColumnIndexOrThrow(_stmt, "sourceTag")
        val _result: MutableList<FoodLogEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: FoodLogEntity
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpDateEpochDay: Long
          _tmpDateEpochDay = _stmt.getLong(_columnIndexOfDateEpochDay)
          val _tmpMealType: MealType
          val _tmp: String
          _tmp = _stmt.getText(_columnIndexOfMealType)
          _tmpMealType = __converters.toMealType(_tmp)
          val _tmpFoodItemId: Long?
          if (_stmt.isNull(_columnIndexOfFoodItemId)) {
            _tmpFoodItemId = null
          } else {
            _tmpFoodItemId = _stmt.getLong(_columnIndexOfFoodItemId)
          }
          val _tmpFoodName: String
          _tmpFoodName = _stmt.getText(_columnIndexOfFoodName)
          val _tmpServingLabel: String
          _tmpServingLabel = _stmt.getText(_columnIndexOfServingLabel)
          val _tmpServings: Double
          _tmpServings = _stmt.getDouble(_columnIndexOfServings)
          val _tmpCalories: Int
          _tmpCalories = _stmt.getLong(_columnIndexOfCalories).toInt()
          val _tmpProteinG: Double
          _tmpProteinG = _stmt.getDouble(_columnIndexOfProteinG)
          val _tmpCarbsG: Double
          _tmpCarbsG = _stmt.getDouble(_columnIndexOfCarbsG)
          val _tmpFatG: Double
          _tmpFatG = _stmt.getDouble(_columnIndexOfFatG)
          val _tmpFiberG: Double
          _tmpFiberG = _stmt.getDouble(_columnIndexOfFiberG)
          val _tmpSugarG: Double
          _tmpSugarG = _stmt.getDouble(_columnIndexOfSugarG)
          val _tmpSodiumMg: Int
          _tmpSodiumMg = _stmt.getLong(_columnIndexOfSodiumMg).toInt()
          val _tmpImageUrl: String
          _tmpImageUrl = _stmt.getText(_columnIndexOfImageUrl)
          val _tmpLocalPhotoPath: String
          _tmpLocalPhotoPath = _stmt.getText(_columnIndexOfLocalPhotoPath)
          val _tmpLoggedAt: Long
          _tmpLoggedAt = _stmt.getLong(_columnIndexOfLoggedAt)
          val _tmpSaturatedFatG: Double?
          if (_stmt.isNull(_columnIndexOfSaturatedFatG)) {
            _tmpSaturatedFatG = null
          } else {
            _tmpSaturatedFatG = _stmt.getDouble(_columnIndexOfSaturatedFatG)
          }
          val _tmpPolyFatG: Double?
          if (_stmt.isNull(_columnIndexOfPolyFatG)) {
            _tmpPolyFatG = null
          } else {
            _tmpPolyFatG = _stmt.getDouble(_columnIndexOfPolyFatG)
          }
          val _tmpMonoFatG: Double?
          if (_stmt.isNull(_columnIndexOfMonoFatG)) {
            _tmpMonoFatG = null
          } else {
            _tmpMonoFatG = _stmt.getDouble(_columnIndexOfMonoFatG)
          }
          val _tmpTransFatG: Double?
          if (_stmt.isNull(_columnIndexOfTransFatG)) {
            _tmpTransFatG = null
          } else {
            _tmpTransFatG = _stmt.getDouble(_columnIndexOfTransFatG)
          }
          val _tmpCholesterolMg: Double?
          if (_stmt.isNull(_columnIndexOfCholesterolMg)) {
            _tmpCholesterolMg = null
          } else {
            _tmpCholesterolMg = _stmt.getDouble(_columnIndexOfCholesterolMg)
          }
          val _tmpNutrientPresenceFlags: String
          _tmpNutrientPresenceFlags = _stmt.getText(_columnIndexOfNutrientPresenceFlags)
          val _tmpSourceTag: String
          _tmpSourceTag = _stmt.getText(_columnIndexOfSourceTag)
          _item = FoodLogEntity(_tmpId,_tmpDateEpochDay,_tmpMealType,_tmpFoodItemId,_tmpFoodName,_tmpServingLabel,_tmpServings,_tmpCalories,_tmpProteinG,_tmpCarbsG,_tmpFatG,_tmpFiberG,_tmpSugarG,_tmpSodiumMg,_tmpImageUrl,_tmpLocalPhotoPath,_tmpLoggedAt,_tmpSaturatedFatG,_tmpPolyFatG,_tmpMonoFatG,_tmpTransFatG,_tmpCholesterolMg,_tmpNutrientPresenceFlags,_tmpSourceTag)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun findFoodByBarcode(barcode: String): FoodItemEntity? {
    val _sql: String = "SELECT * FROM food_items WHERE barcode = ? AND barcode != '' LIMIT 1"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindText(_argIndex, barcode)
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfName: Int = getColumnIndexOrThrow(_stmt, "name")
        val _columnIndexOfCategory: Int = getColumnIndexOrThrow(_stmt, "category")
        val _columnIndexOfServingLabel: Int = getColumnIndexOrThrow(_stmt, "servingLabel")
        val _columnIndexOfServingGrams: Int = getColumnIndexOrThrow(_stmt, "servingGrams")
        val _columnIndexOfCalories: Int = getColumnIndexOrThrow(_stmt, "calories")
        val _columnIndexOfProteinG: Int = getColumnIndexOrThrow(_stmt, "proteinG")
        val _columnIndexOfCarbsG: Int = getColumnIndexOrThrow(_stmt, "carbsG")
        val _columnIndexOfFatG: Int = getColumnIndexOrThrow(_stmt, "fatG")
        val _columnIndexOfFiberG: Int = getColumnIndexOrThrow(_stmt, "fiberG")
        val _columnIndexOfSugarG: Int = getColumnIndexOrThrow(_stmt, "sugarG")
        val _columnIndexOfSodiumMg: Int = getColumnIndexOrThrow(_stmt, "sodiumMg")
        val _columnIndexOfIsIndianFood: Int = getColumnIndexOrThrow(_stmt, "isIndianFood")
        val _columnIndexOfIsCustomRecipe: Int = getColumnIndexOrThrow(_stmt, "isCustomRecipe")
        val _columnIndexOfIngredientsNote: Int = getColumnIndexOrThrow(_stmt, "ingredientsNote")
        val _columnIndexOfBarcode: Int = getColumnIndexOrThrow(_stmt, "barcode")
        val _columnIndexOfSource: Int = getColumnIndexOrThrow(_stmt, "source")
        val _columnIndexOfImageUrl: Int = getColumnIndexOrThrow(_stmt, "imageUrl")
        val _columnIndexOfLocalPhotoPath: Int = getColumnIndexOrThrow(_stmt, "localPhotoPath")
        val _columnIndexOfSaturatedFatG: Int = getColumnIndexOrThrow(_stmt, "saturatedFatG")
        val _columnIndexOfPolyFatG: Int = getColumnIndexOrThrow(_stmt, "polyFatG")
        val _columnIndexOfMonoFatG: Int = getColumnIndexOrThrow(_stmt, "monoFatG")
        val _columnIndexOfTransFatG: Int = getColumnIndexOrThrow(_stmt, "transFatG")
        val _columnIndexOfCholesterolMg: Int = getColumnIndexOrThrow(_stmt, "cholesterolMg")
        val _columnIndexOfIsCustomFood: Int = getColumnIndexOrThrow(_stmt, "isCustomFood")
        val _columnIndexOfIsVerified: Int = getColumnIndexOrThrow(_stmt, "isVerified")
        val _columnIndexOfNutrientPresenceFlags: Int = getColumnIndexOrThrow(_stmt, "nutrientPresenceFlags")
        val _result: FoodItemEntity?
        if (_stmt.step()) {
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpName: String
          _tmpName = _stmt.getText(_columnIndexOfName)
          val _tmpCategory: String
          _tmpCategory = _stmt.getText(_columnIndexOfCategory)
          val _tmpServingLabel: String
          _tmpServingLabel = _stmt.getText(_columnIndexOfServingLabel)
          val _tmpServingGrams: Int
          _tmpServingGrams = _stmt.getLong(_columnIndexOfServingGrams).toInt()
          val _tmpCalories: Int
          _tmpCalories = _stmt.getLong(_columnIndexOfCalories).toInt()
          val _tmpProteinG: Double
          _tmpProteinG = _stmt.getDouble(_columnIndexOfProteinG)
          val _tmpCarbsG: Double
          _tmpCarbsG = _stmt.getDouble(_columnIndexOfCarbsG)
          val _tmpFatG: Double
          _tmpFatG = _stmt.getDouble(_columnIndexOfFatG)
          val _tmpFiberG: Double
          _tmpFiberG = _stmt.getDouble(_columnIndexOfFiberG)
          val _tmpSugarG: Double
          _tmpSugarG = _stmt.getDouble(_columnIndexOfSugarG)
          val _tmpSodiumMg: Int
          _tmpSodiumMg = _stmt.getLong(_columnIndexOfSodiumMg).toInt()
          val _tmpIsIndianFood: Boolean
          val _tmp: Int
          _tmp = _stmt.getLong(_columnIndexOfIsIndianFood).toInt()
          _tmpIsIndianFood = _tmp != 0
          val _tmpIsCustomRecipe: Boolean
          val _tmp_1: Int
          _tmp_1 = _stmt.getLong(_columnIndexOfIsCustomRecipe).toInt()
          _tmpIsCustomRecipe = _tmp_1 != 0
          val _tmpIngredientsNote: String
          _tmpIngredientsNote = _stmt.getText(_columnIndexOfIngredientsNote)
          val _tmpBarcode: String
          _tmpBarcode = _stmt.getText(_columnIndexOfBarcode)
          val _tmpSource: String
          _tmpSource = _stmt.getText(_columnIndexOfSource)
          val _tmpImageUrl: String
          _tmpImageUrl = _stmt.getText(_columnIndexOfImageUrl)
          val _tmpLocalPhotoPath: String
          _tmpLocalPhotoPath = _stmt.getText(_columnIndexOfLocalPhotoPath)
          val _tmpSaturatedFatG: Double?
          if (_stmt.isNull(_columnIndexOfSaturatedFatG)) {
            _tmpSaturatedFatG = null
          } else {
            _tmpSaturatedFatG = _stmt.getDouble(_columnIndexOfSaturatedFatG)
          }
          val _tmpPolyFatG: Double?
          if (_stmt.isNull(_columnIndexOfPolyFatG)) {
            _tmpPolyFatG = null
          } else {
            _tmpPolyFatG = _stmt.getDouble(_columnIndexOfPolyFatG)
          }
          val _tmpMonoFatG: Double?
          if (_stmt.isNull(_columnIndexOfMonoFatG)) {
            _tmpMonoFatG = null
          } else {
            _tmpMonoFatG = _stmt.getDouble(_columnIndexOfMonoFatG)
          }
          val _tmpTransFatG: Double?
          if (_stmt.isNull(_columnIndexOfTransFatG)) {
            _tmpTransFatG = null
          } else {
            _tmpTransFatG = _stmt.getDouble(_columnIndexOfTransFatG)
          }
          val _tmpCholesterolMg: Double?
          if (_stmt.isNull(_columnIndexOfCholesterolMg)) {
            _tmpCholesterolMg = null
          } else {
            _tmpCholesterolMg = _stmt.getDouble(_columnIndexOfCholesterolMg)
          }
          val _tmpIsCustomFood: Boolean
          val _tmp_2: Int
          _tmp_2 = _stmt.getLong(_columnIndexOfIsCustomFood).toInt()
          _tmpIsCustomFood = _tmp_2 != 0
          val _tmpIsVerified: Boolean
          val _tmp_3: Int
          _tmp_3 = _stmt.getLong(_columnIndexOfIsVerified).toInt()
          _tmpIsVerified = _tmp_3 != 0
          val _tmpNutrientPresenceFlags: String
          _tmpNutrientPresenceFlags = _stmt.getText(_columnIndexOfNutrientPresenceFlags)
          _result = FoodItemEntity(_tmpId,_tmpName,_tmpCategory,_tmpServingLabel,_tmpServingGrams,_tmpCalories,_tmpProteinG,_tmpCarbsG,_tmpFatG,_tmpFiberG,_tmpSugarG,_tmpSodiumMg,_tmpIsIndianFood,_tmpIsCustomRecipe,_tmpIngredientsNote,_tmpBarcode,_tmpSource,_tmpImageUrl,_tmpLocalPhotoPath,_tmpSaturatedFatG,_tmpPolyFatG,_tmpMonoFatG,_tmpTransFatG,_tmpCholesterolMg,_tmpIsCustomFood,_tmpIsVerified,_tmpNutrientPresenceFlags)
        } else {
          _result = null
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun findFoodByName(name: String): FoodItemEntity? {
    val _sql: String = "SELECT * FROM food_items WHERE name = ? LIMIT 1"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindText(_argIndex, name)
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfName: Int = getColumnIndexOrThrow(_stmt, "name")
        val _columnIndexOfCategory: Int = getColumnIndexOrThrow(_stmt, "category")
        val _columnIndexOfServingLabel: Int = getColumnIndexOrThrow(_stmt, "servingLabel")
        val _columnIndexOfServingGrams: Int = getColumnIndexOrThrow(_stmt, "servingGrams")
        val _columnIndexOfCalories: Int = getColumnIndexOrThrow(_stmt, "calories")
        val _columnIndexOfProteinG: Int = getColumnIndexOrThrow(_stmt, "proteinG")
        val _columnIndexOfCarbsG: Int = getColumnIndexOrThrow(_stmt, "carbsG")
        val _columnIndexOfFatG: Int = getColumnIndexOrThrow(_stmt, "fatG")
        val _columnIndexOfFiberG: Int = getColumnIndexOrThrow(_stmt, "fiberG")
        val _columnIndexOfSugarG: Int = getColumnIndexOrThrow(_stmt, "sugarG")
        val _columnIndexOfSodiumMg: Int = getColumnIndexOrThrow(_stmt, "sodiumMg")
        val _columnIndexOfIsIndianFood: Int = getColumnIndexOrThrow(_stmt, "isIndianFood")
        val _columnIndexOfIsCustomRecipe: Int = getColumnIndexOrThrow(_stmt, "isCustomRecipe")
        val _columnIndexOfIngredientsNote: Int = getColumnIndexOrThrow(_stmt, "ingredientsNote")
        val _columnIndexOfBarcode: Int = getColumnIndexOrThrow(_stmt, "barcode")
        val _columnIndexOfSource: Int = getColumnIndexOrThrow(_stmt, "source")
        val _columnIndexOfImageUrl: Int = getColumnIndexOrThrow(_stmt, "imageUrl")
        val _columnIndexOfLocalPhotoPath: Int = getColumnIndexOrThrow(_stmt, "localPhotoPath")
        val _columnIndexOfSaturatedFatG: Int = getColumnIndexOrThrow(_stmt, "saturatedFatG")
        val _columnIndexOfPolyFatG: Int = getColumnIndexOrThrow(_stmt, "polyFatG")
        val _columnIndexOfMonoFatG: Int = getColumnIndexOrThrow(_stmt, "monoFatG")
        val _columnIndexOfTransFatG: Int = getColumnIndexOrThrow(_stmt, "transFatG")
        val _columnIndexOfCholesterolMg: Int = getColumnIndexOrThrow(_stmt, "cholesterolMg")
        val _columnIndexOfIsCustomFood: Int = getColumnIndexOrThrow(_stmt, "isCustomFood")
        val _columnIndexOfIsVerified: Int = getColumnIndexOrThrow(_stmt, "isVerified")
        val _columnIndexOfNutrientPresenceFlags: Int = getColumnIndexOrThrow(_stmt, "nutrientPresenceFlags")
        val _result: FoodItemEntity?
        if (_stmt.step()) {
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpName: String
          _tmpName = _stmt.getText(_columnIndexOfName)
          val _tmpCategory: String
          _tmpCategory = _stmt.getText(_columnIndexOfCategory)
          val _tmpServingLabel: String
          _tmpServingLabel = _stmt.getText(_columnIndexOfServingLabel)
          val _tmpServingGrams: Int
          _tmpServingGrams = _stmt.getLong(_columnIndexOfServingGrams).toInt()
          val _tmpCalories: Int
          _tmpCalories = _stmt.getLong(_columnIndexOfCalories).toInt()
          val _tmpProteinG: Double
          _tmpProteinG = _stmt.getDouble(_columnIndexOfProteinG)
          val _tmpCarbsG: Double
          _tmpCarbsG = _stmt.getDouble(_columnIndexOfCarbsG)
          val _tmpFatG: Double
          _tmpFatG = _stmt.getDouble(_columnIndexOfFatG)
          val _tmpFiberG: Double
          _tmpFiberG = _stmt.getDouble(_columnIndexOfFiberG)
          val _tmpSugarG: Double
          _tmpSugarG = _stmt.getDouble(_columnIndexOfSugarG)
          val _tmpSodiumMg: Int
          _tmpSodiumMg = _stmt.getLong(_columnIndexOfSodiumMg).toInt()
          val _tmpIsIndianFood: Boolean
          val _tmp: Int
          _tmp = _stmt.getLong(_columnIndexOfIsIndianFood).toInt()
          _tmpIsIndianFood = _tmp != 0
          val _tmpIsCustomRecipe: Boolean
          val _tmp_1: Int
          _tmp_1 = _stmt.getLong(_columnIndexOfIsCustomRecipe).toInt()
          _tmpIsCustomRecipe = _tmp_1 != 0
          val _tmpIngredientsNote: String
          _tmpIngredientsNote = _stmt.getText(_columnIndexOfIngredientsNote)
          val _tmpBarcode: String
          _tmpBarcode = _stmt.getText(_columnIndexOfBarcode)
          val _tmpSource: String
          _tmpSource = _stmt.getText(_columnIndexOfSource)
          val _tmpImageUrl: String
          _tmpImageUrl = _stmt.getText(_columnIndexOfImageUrl)
          val _tmpLocalPhotoPath: String
          _tmpLocalPhotoPath = _stmt.getText(_columnIndexOfLocalPhotoPath)
          val _tmpSaturatedFatG: Double?
          if (_stmt.isNull(_columnIndexOfSaturatedFatG)) {
            _tmpSaturatedFatG = null
          } else {
            _tmpSaturatedFatG = _stmt.getDouble(_columnIndexOfSaturatedFatG)
          }
          val _tmpPolyFatG: Double?
          if (_stmt.isNull(_columnIndexOfPolyFatG)) {
            _tmpPolyFatG = null
          } else {
            _tmpPolyFatG = _stmt.getDouble(_columnIndexOfPolyFatG)
          }
          val _tmpMonoFatG: Double?
          if (_stmt.isNull(_columnIndexOfMonoFatG)) {
            _tmpMonoFatG = null
          } else {
            _tmpMonoFatG = _stmt.getDouble(_columnIndexOfMonoFatG)
          }
          val _tmpTransFatG: Double?
          if (_stmt.isNull(_columnIndexOfTransFatG)) {
            _tmpTransFatG = null
          } else {
            _tmpTransFatG = _stmt.getDouble(_columnIndexOfTransFatG)
          }
          val _tmpCholesterolMg: Double?
          if (_stmt.isNull(_columnIndexOfCholesterolMg)) {
            _tmpCholesterolMg = null
          } else {
            _tmpCholesterolMg = _stmt.getDouble(_columnIndexOfCholesterolMg)
          }
          val _tmpIsCustomFood: Boolean
          val _tmp_2: Int
          _tmp_2 = _stmt.getLong(_columnIndexOfIsCustomFood).toInt()
          _tmpIsCustomFood = _tmp_2 != 0
          val _tmpIsVerified: Boolean
          val _tmp_3: Int
          _tmp_3 = _stmt.getLong(_columnIndexOfIsVerified).toInt()
          _tmpIsVerified = _tmp_3 != 0
          val _tmpNutrientPresenceFlags: String
          _tmpNutrientPresenceFlags = _stmt.getText(_columnIndexOfNutrientPresenceFlags)
          _result = FoodItemEntity(_tmpId,_tmpName,_tmpCategory,_tmpServingLabel,_tmpServingGrams,_tmpCalories,_tmpProteinG,_tmpCarbsG,_tmpFatG,_tmpFiberG,_tmpSugarG,_tmpSodiumMg,_tmpIsIndianFood,_tmpIsCustomRecipe,_tmpIngredientsNote,_tmpBarcode,_tmpSource,_tmpImageUrl,_tmpLocalPhotoPath,_tmpSaturatedFatG,_tmpPolyFatG,_tmpMonoFatG,_tmpTransFatG,_tmpCholesterolMg,_tmpIsCustomFood,_tmpIsVerified,_tmpNutrientPresenceFlags)
        } else {
          _result = null
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun getAllFoodItemsOnce(): List<FoodItemEntity> {
    val _sql: String = "SELECT * FROM food_items"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfName: Int = getColumnIndexOrThrow(_stmt, "name")
        val _columnIndexOfCategory: Int = getColumnIndexOrThrow(_stmt, "category")
        val _columnIndexOfServingLabel: Int = getColumnIndexOrThrow(_stmt, "servingLabel")
        val _columnIndexOfServingGrams: Int = getColumnIndexOrThrow(_stmt, "servingGrams")
        val _columnIndexOfCalories: Int = getColumnIndexOrThrow(_stmt, "calories")
        val _columnIndexOfProteinG: Int = getColumnIndexOrThrow(_stmt, "proteinG")
        val _columnIndexOfCarbsG: Int = getColumnIndexOrThrow(_stmt, "carbsG")
        val _columnIndexOfFatG: Int = getColumnIndexOrThrow(_stmt, "fatG")
        val _columnIndexOfFiberG: Int = getColumnIndexOrThrow(_stmt, "fiberG")
        val _columnIndexOfSugarG: Int = getColumnIndexOrThrow(_stmt, "sugarG")
        val _columnIndexOfSodiumMg: Int = getColumnIndexOrThrow(_stmt, "sodiumMg")
        val _columnIndexOfIsIndianFood: Int = getColumnIndexOrThrow(_stmt, "isIndianFood")
        val _columnIndexOfIsCustomRecipe: Int = getColumnIndexOrThrow(_stmt, "isCustomRecipe")
        val _columnIndexOfIngredientsNote: Int = getColumnIndexOrThrow(_stmt, "ingredientsNote")
        val _columnIndexOfBarcode: Int = getColumnIndexOrThrow(_stmt, "barcode")
        val _columnIndexOfSource: Int = getColumnIndexOrThrow(_stmt, "source")
        val _columnIndexOfImageUrl: Int = getColumnIndexOrThrow(_stmt, "imageUrl")
        val _columnIndexOfLocalPhotoPath: Int = getColumnIndexOrThrow(_stmt, "localPhotoPath")
        val _columnIndexOfSaturatedFatG: Int = getColumnIndexOrThrow(_stmt, "saturatedFatG")
        val _columnIndexOfPolyFatG: Int = getColumnIndexOrThrow(_stmt, "polyFatG")
        val _columnIndexOfMonoFatG: Int = getColumnIndexOrThrow(_stmt, "monoFatG")
        val _columnIndexOfTransFatG: Int = getColumnIndexOrThrow(_stmt, "transFatG")
        val _columnIndexOfCholesterolMg: Int = getColumnIndexOrThrow(_stmt, "cholesterolMg")
        val _columnIndexOfIsCustomFood: Int = getColumnIndexOrThrow(_stmt, "isCustomFood")
        val _columnIndexOfIsVerified: Int = getColumnIndexOrThrow(_stmt, "isVerified")
        val _columnIndexOfNutrientPresenceFlags: Int = getColumnIndexOrThrow(_stmt, "nutrientPresenceFlags")
        val _result: MutableList<FoodItemEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: FoodItemEntity
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpName: String
          _tmpName = _stmt.getText(_columnIndexOfName)
          val _tmpCategory: String
          _tmpCategory = _stmt.getText(_columnIndexOfCategory)
          val _tmpServingLabel: String
          _tmpServingLabel = _stmt.getText(_columnIndexOfServingLabel)
          val _tmpServingGrams: Int
          _tmpServingGrams = _stmt.getLong(_columnIndexOfServingGrams).toInt()
          val _tmpCalories: Int
          _tmpCalories = _stmt.getLong(_columnIndexOfCalories).toInt()
          val _tmpProteinG: Double
          _tmpProteinG = _stmt.getDouble(_columnIndexOfProteinG)
          val _tmpCarbsG: Double
          _tmpCarbsG = _stmt.getDouble(_columnIndexOfCarbsG)
          val _tmpFatG: Double
          _tmpFatG = _stmt.getDouble(_columnIndexOfFatG)
          val _tmpFiberG: Double
          _tmpFiberG = _stmt.getDouble(_columnIndexOfFiberG)
          val _tmpSugarG: Double
          _tmpSugarG = _stmt.getDouble(_columnIndexOfSugarG)
          val _tmpSodiumMg: Int
          _tmpSodiumMg = _stmt.getLong(_columnIndexOfSodiumMg).toInt()
          val _tmpIsIndianFood: Boolean
          val _tmp: Int
          _tmp = _stmt.getLong(_columnIndexOfIsIndianFood).toInt()
          _tmpIsIndianFood = _tmp != 0
          val _tmpIsCustomRecipe: Boolean
          val _tmp_1: Int
          _tmp_1 = _stmt.getLong(_columnIndexOfIsCustomRecipe).toInt()
          _tmpIsCustomRecipe = _tmp_1 != 0
          val _tmpIngredientsNote: String
          _tmpIngredientsNote = _stmt.getText(_columnIndexOfIngredientsNote)
          val _tmpBarcode: String
          _tmpBarcode = _stmt.getText(_columnIndexOfBarcode)
          val _tmpSource: String
          _tmpSource = _stmt.getText(_columnIndexOfSource)
          val _tmpImageUrl: String
          _tmpImageUrl = _stmt.getText(_columnIndexOfImageUrl)
          val _tmpLocalPhotoPath: String
          _tmpLocalPhotoPath = _stmt.getText(_columnIndexOfLocalPhotoPath)
          val _tmpSaturatedFatG: Double?
          if (_stmt.isNull(_columnIndexOfSaturatedFatG)) {
            _tmpSaturatedFatG = null
          } else {
            _tmpSaturatedFatG = _stmt.getDouble(_columnIndexOfSaturatedFatG)
          }
          val _tmpPolyFatG: Double?
          if (_stmt.isNull(_columnIndexOfPolyFatG)) {
            _tmpPolyFatG = null
          } else {
            _tmpPolyFatG = _stmt.getDouble(_columnIndexOfPolyFatG)
          }
          val _tmpMonoFatG: Double?
          if (_stmt.isNull(_columnIndexOfMonoFatG)) {
            _tmpMonoFatG = null
          } else {
            _tmpMonoFatG = _stmt.getDouble(_columnIndexOfMonoFatG)
          }
          val _tmpTransFatG: Double?
          if (_stmt.isNull(_columnIndexOfTransFatG)) {
            _tmpTransFatG = null
          } else {
            _tmpTransFatG = _stmt.getDouble(_columnIndexOfTransFatG)
          }
          val _tmpCholesterolMg: Double?
          if (_stmt.isNull(_columnIndexOfCholesterolMg)) {
            _tmpCholesterolMg = null
          } else {
            _tmpCholesterolMg = _stmt.getDouble(_columnIndexOfCholesterolMg)
          }
          val _tmpIsCustomFood: Boolean
          val _tmp_2: Int
          _tmp_2 = _stmt.getLong(_columnIndexOfIsCustomFood).toInt()
          _tmpIsCustomFood = _tmp_2 != 0
          val _tmpIsVerified: Boolean
          val _tmp_3: Int
          _tmp_3 = _stmt.getLong(_columnIndexOfIsVerified).toInt()
          _tmpIsVerified = _tmp_3 != 0
          val _tmpNutrientPresenceFlags: String
          _tmpNutrientPresenceFlags = _stmt.getText(_columnIndexOfNutrientPresenceFlags)
          _item = FoodItemEntity(_tmpId,_tmpName,_tmpCategory,_tmpServingLabel,_tmpServingGrams,_tmpCalories,_tmpProteinG,_tmpCarbsG,_tmpFatG,_tmpFiberG,_tmpSugarG,_tmpSodiumMg,_tmpIsIndianFood,_tmpIsCustomRecipe,_tmpIngredientsNote,_tmpBarcode,_tmpSource,_tmpImageUrl,_tmpLocalPhotoPath,_tmpSaturatedFatG,_tmpPolyFatG,_tmpMonoFatG,_tmpTransFatG,_tmpCholesterolMg,_tmpIsCustomFood,_tmpIsVerified,_tmpNutrientPresenceFlags)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun getFoodLogsForDayAndMealOnce(epochDay: Long, mealType: MealType): List<FoodLogEntity> {
    val _sql: String = "SELECT * FROM food_logs WHERE dateEpochDay = ? AND mealType = ? ORDER BY loggedAt ASC, id ASC"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, epochDay)
        _argIndex = 2
        val _tmp: String = __converters.fromMealType(mealType)
        _stmt.bindText(_argIndex, _tmp)
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfDateEpochDay: Int = getColumnIndexOrThrow(_stmt, "dateEpochDay")
        val _columnIndexOfMealType: Int = getColumnIndexOrThrow(_stmt, "mealType")
        val _columnIndexOfFoodItemId: Int = getColumnIndexOrThrow(_stmt, "foodItemId")
        val _columnIndexOfFoodName: Int = getColumnIndexOrThrow(_stmt, "foodName")
        val _columnIndexOfServingLabel: Int = getColumnIndexOrThrow(_stmt, "servingLabel")
        val _columnIndexOfServings: Int = getColumnIndexOrThrow(_stmt, "servings")
        val _columnIndexOfCalories: Int = getColumnIndexOrThrow(_stmt, "calories")
        val _columnIndexOfProteinG: Int = getColumnIndexOrThrow(_stmt, "proteinG")
        val _columnIndexOfCarbsG: Int = getColumnIndexOrThrow(_stmt, "carbsG")
        val _columnIndexOfFatG: Int = getColumnIndexOrThrow(_stmt, "fatG")
        val _columnIndexOfFiberG: Int = getColumnIndexOrThrow(_stmt, "fiberG")
        val _columnIndexOfSugarG: Int = getColumnIndexOrThrow(_stmt, "sugarG")
        val _columnIndexOfSodiumMg: Int = getColumnIndexOrThrow(_stmt, "sodiumMg")
        val _columnIndexOfImageUrl: Int = getColumnIndexOrThrow(_stmt, "imageUrl")
        val _columnIndexOfLocalPhotoPath: Int = getColumnIndexOrThrow(_stmt, "localPhotoPath")
        val _columnIndexOfLoggedAt: Int = getColumnIndexOrThrow(_stmt, "loggedAt")
        val _columnIndexOfSaturatedFatG: Int = getColumnIndexOrThrow(_stmt, "saturatedFatG")
        val _columnIndexOfPolyFatG: Int = getColumnIndexOrThrow(_stmt, "polyFatG")
        val _columnIndexOfMonoFatG: Int = getColumnIndexOrThrow(_stmt, "monoFatG")
        val _columnIndexOfTransFatG: Int = getColumnIndexOrThrow(_stmt, "transFatG")
        val _columnIndexOfCholesterolMg: Int = getColumnIndexOrThrow(_stmt, "cholesterolMg")
        val _columnIndexOfNutrientPresenceFlags: Int = getColumnIndexOrThrow(_stmt, "nutrientPresenceFlags")
        val _columnIndexOfSourceTag: Int = getColumnIndexOrThrow(_stmt, "sourceTag")
        val _result: MutableList<FoodLogEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: FoodLogEntity
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpDateEpochDay: Long
          _tmpDateEpochDay = _stmt.getLong(_columnIndexOfDateEpochDay)
          val _tmpMealType: MealType
          val _tmp_1: String
          _tmp_1 = _stmt.getText(_columnIndexOfMealType)
          _tmpMealType = __converters.toMealType(_tmp_1)
          val _tmpFoodItemId: Long?
          if (_stmt.isNull(_columnIndexOfFoodItemId)) {
            _tmpFoodItemId = null
          } else {
            _tmpFoodItemId = _stmt.getLong(_columnIndexOfFoodItemId)
          }
          val _tmpFoodName: String
          _tmpFoodName = _stmt.getText(_columnIndexOfFoodName)
          val _tmpServingLabel: String
          _tmpServingLabel = _stmt.getText(_columnIndexOfServingLabel)
          val _tmpServings: Double
          _tmpServings = _stmt.getDouble(_columnIndexOfServings)
          val _tmpCalories: Int
          _tmpCalories = _stmt.getLong(_columnIndexOfCalories).toInt()
          val _tmpProteinG: Double
          _tmpProteinG = _stmt.getDouble(_columnIndexOfProteinG)
          val _tmpCarbsG: Double
          _tmpCarbsG = _stmt.getDouble(_columnIndexOfCarbsG)
          val _tmpFatG: Double
          _tmpFatG = _stmt.getDouble(_columnIndexOfFatG)
          val _tmpFiberG: Double
          _tmpFiberG = _stmt.getDouble(_columnIndexOfFiberG)
          val _tmpSugarG: Double
          _tmpSugarG = _stmt.getDouble(_columnIndexOfSugarG)
          val _tmpSodiumMg: Int
          _tmpSodiumMg = _stmt.getLong(_columnIndexOfSodiumMg).toInt()
          val _tmpImageUrl: String
          _tmpImageUrl = _stmt.getText(_columnIndexOfImageUrl)
          val _tmpLocalPhotoPath: String
          _tmpLocalPhotoPath = _stmt.getText(_columnIndexOfLocalPhotoPath)
          val _tmpLoggedAt: Long
          _tmpLoggedAt = _stmt.getLong(_columnIndexOfLoggedAt)
          val _tmpSaturatedFatG: Double?
          if (_stmt.isNull(_columnIndexOfSaturatedFatG)) {
            _tmpSaturatedFatG = null
          } else {
            _tmpSaturatedFatG = _stmt.getDouble(_columnIndexOfSaturatedFatG)
          }
          val _tmpPolyFatG: Double?
          if (_stmt.isNull(_columnIndexOfPolyFatG)) {
            _tmpPolyFatG = null
          } else {
            _tmpPolyFatG = _stmt.getDouble(_columnIndexOfPolyFatG)
          }
          val _tmpMonoFatG: Double?
          if (_stmt.isNull(_columnIndexOfMonoFatG)) {
            _tmpMonoFatG = null
          } else {
            _tmpMonoFatG = _stmt.getDouble(_columnIndexOfMonoFatG)
          }
          val _tmpTransFatG: Double?
          if (_stmt.isNull(_columnIndexOfTransFatG)) {
            _tmpTransFatG = null
          } else {
            _tmpTransFatG = _stmt.getDouble(_columnIndexOfTransFatG)
          }
          val _tmpCholesterolMg: Double?
          if (_stmt.isNull(_columnIndexOfCholesterolMg)) {
            _tmpCholesterolMg = null
          } else {
            _tmpCholesterolMg = _stmt.getDouble(_columnIndexOfCholesterolMg)
          }
          val _tmpNutrientPresenceFlags: String
          _tmpNutrientPresenceFlags = _stmt.getText(_columnIndexOfNutrientPresenceFlags)
          val _tmpSourceTag: String
          _tmpSourceTag = _stmt.getText(_columnIndexOfSourceTag)
          _item = FoodLogEntity(_tmpId,_tmpDateEpochDay,_tmpMealType,_tmpFoodItemId,_tmpFoodName,_tmpServingLabel,_tmpServings,_tmpCalories,_tmpProteinG,_tmpCarbsG,_tmpFatG,_tmpFiberG,_tmpSugarG,_tmpSodiumMg,_tmpImageUrl,_tmpLocalPhotoPath,_tmpLoggedAt,_tmpSaturatedFatG,_tmpPolyFatG,_tmpMonoFatG,_tmpTransFatG,_tmpCholesterolMg,_tmpNutrientPresenceFlags,_tmpSourceTag)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun getFoodItemByIdOnce(id: Long): FoodItemEntity? {
    val _sql: String = "SELECT * FROM food_items WHERE id = ? LIMIT 1"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, id)
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfName: Int = getColumnIndexOrThrow(_stmt, "name")
        val _columnIndexOfCategory: Int = getColumnIndexOrThrow(_stmt, "category")
        val _columnIndexOfServingLabel: Int = getColumnIndexOrThrow(_stmt, "servingLabel")
        val _columnIndexOfServingGrams: Int = getColumnIndexOrThrow(_stmt, "servingGrams")
        val _columnIndexOfCalories: Int = getColumnIndexOrThrow(_stmt, "calories")
        val _columnIndexOfProteinG: Int = getColumnIndexOrThrow(_stmt, "proteinG")
        val _columnIndexOfCarbsG: Int = getColumnIndexOrThrow(_stmt, "carbsG")
        val _columnIndexOfFatG: Int = getColumnIndexOrThrow(_stmt, "fatG")
        val _columnIndexOfFiberG: Int = getColumnIndexOrThrow(_stmt, "fiberG")
        val _columnIndexOfSugarG: Int = getColumnIndexOrThrow(_stmt, "sugarG")
        val _columnIndexOfSodiumMg: Int = getColumnIndexOrThrow(_stmt, "sodiumMg")
        val _columnIndexOfIsIndianFood: Int = getColumnIndexOrThrow(_stmt, "isIndianFood")
        val _columnIndexOfIsCustomRecipe: Int = getColumnIndexOrThrow(_stmt, "isCustomRecipe")
        val _columnIndexOfIngredientsNote: Int = getColumnIndexOrThrow(_stmt, "ingredientsNote")
        val _columnIndexOfBarcode: Int = getColumnIndexOrThrow(_stmt, "barcode")
        val _columnIndexOfSource: Int = getColumnIndexOrThrow(_stmt, "source")
        val _columnIndexOfImageUrl: Int = getColumnIndexOrThrow(_stmt, "imageUrl")
        val _columnIndexOfLocalPhotoPath: Int = getColumnIndexOrThrow(_stmt, "localPhotoPath")
        val _columnIndexOfSaturatedFatG: Int = getColumnIndexOrThrow(_stmt, "saturatedFatG")
        val _columnIndexOfPolyFatG: Int = getColumnIndexOrThrow(_stmt, "polyFatG")
        val _columnIndexOfMonoFatG: Int = getColumnIndexOrThrow(_stmt, "monoFatG")
        val _columnIndexOfTransFatG: Int = getColumnIndexOrThrow(_stmt, "transFatG")
        val _columnIndexOfCholesterolMg: Int = getColumnIndexOrThrow(_stmt, "cholesterolMg")
        val _columnIndexOfIsCustomFood: Int = getColumnIndexOrThrow(_stmt, "isCustomFood")
        val _columnIndexOfIsVerified: Int = getColumnIndexOrThrow(_stmt, "isVerified")
        val _columnIndexOfNutrientPresenceFlags: Int = getColumnIndexOrThrow(_stmt, "nutrientPresenceFlags")
        val _result: FoodItemEntity?
        if (_stmt.step()) {
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpName: String
          _tmpName = _stmt.getText(_columnIndexOfName)
          val _tmpCategory: String
          _tmpCategory = _stmt.getText(_columnIndexOfCategory)
          val _tmpServingLabel: String
          _tmpServingLabel = _stmt.getText(_columnIndexOfServingLabel)
          val _tmpServingGrams: Int
          _tmpServingGrams = _stmt.getLong(_columnIndexOfServingGrams).toInt()
          val _tmpCalories: Int
          _tmpCalories = _stmt.getLong(_columnIndexOfCalories).toInt()
          val _tmpProteinG: Double
          _tmpProteinG = _stmt.getDouble(_columnIndexOfProteinG)
          val _tmpCarbsG: Double
          _tmpCarbsG = _stmt.getDouble(_columnIndexOfCarbsG)
          val _tmpFatG: Double
          _tmpFatG = _stmt.getDouble(_columnIndexOfFatG)
          val _tmpFiberG: Double
          _tmpFiberG = _stmt.getDouble(_columnIndexOfFiberG)
          val _tmpSugarG: Double
          _tmpSugarG = _stmt.getDouble(_columnIndexOfSugarG)
          val _tmpSodiumMg: Int
          _tmpSodiumMg = _stmt.getLong(_columnIndexOfSodiumMg).toInt()
          val _tmpIsIndianFood: Boolean
          val _tmp: Int
          _tmp = _stmt.getLong(_columnIndexOfIsIndianFood).toInt()
          _tmpIsIndianFood = _tmp != 0
          val _tmpIsCustomRecipe: Boolean
          val _tmp_1: Int
          _tmp_1 = _stmt.getLong(_columnIndexOfIsCustomRecipe).toInt()
          _tmpIsCustomRecipe = _tmp_1 != 0
          val _tmpIngredientsNote: String
          _tmpIngredientsNote = _stmt.getText(_columnIndexOfIngredientsNote)
          val _tmpBarcode: String
          _tmpBarcode = _stmt.getText(_columnIndexOfBarcode)
          val _tmpSource: String
          _tmpSource = _stmt.getText(_columnIndexOfSource)
          val _tmpImageUrl: String
          _tmpImageUrl = _stmt.getText(_columnIndexOfImageUrl)
          val _tmpLocalPhotoPath: String
          _tmpLocalPhotoPath = _stmt.getText(_columnIndexOfLocalPhotoPath)
          val _tmpSaturatedFatG: Double?
          if (_stmt.isNull(_columnIndexOfSaturatedFatG)) {
            _tmpSaturatedFatG = null
          } else {
            _tmpSaturatedFatG = _stmt.getDouble(_columnIndexOfSaturatedFatG)
          }
          val _tmpPolyFatG: Double?
          if (_stmt.isNull(_columnIndexOfPolyFatG)) {
            _tmpPolyFatG = null
          } else {
            _tmpPolyFatG = _stmt.getDouble(_columnIndexOfPolyFatG)
          }
          val _tmpMonoFatG: Double?
          if (_stmt.isNull(_columnIndexOfMonoFatG)) {
            _tmpMonoFatG = null
          } else {
            _tmpMonoFatG = _stmt.getDouble(_columnIndexOfMonoFatG)
          }
          val _tmpTransFatG: Double?
          if (_stmt.isNull(_columnIndexOfTransFatG)) {
            _tmpTransFatG = null
          } else {
            _tmpTransFatG = _stmt.getDouble(_columnIndexOfTransFatG)
          }
          val _tmpCholesterolMg: Double?
          if (_stmt.isNull(_columnIndexOfCholesterolMg)) {
            _tmpCholesterolMg = null
          } else {
            _tmpCholesterolMg = _stmt.getDouble(_columnIndexOfCholesterolMg)
          }
          val _tmpIsCustomFood: Boolean
          val _tmp_2: Int
          _tmp_2 = _stmt.getLong(_columnIndexOfIsCustomFood).toInt()
          _tmpIsCustomFood = _tmp_2 != 0
          val _tmpIsVerified: Boolean
          val _tmp_3: Int
          _tmp_3 = _stmt.getLong(_columnIndexOfIsVerified).toInt()
          _tmpIsVerified = _tmp_3 != 0
          val _tmpNutrientPresenceFlags: String
          _tmpNutrientPresenceFlags = _stmt.getText(_columnIndexOfNutrientPresenceFlags)
          _result = FoodItemEntity(_tmpId,_tmpName,_tmpCategory,_tmpServingLabel,_tmpServingGrams,_tmpCalories,_tmpProteinG,_tmpCarbsG,_tmpFatG,_tmpFiberG,_tmpSugarG,_tmpSodiumMg,_tmpIsIndianFood,_tmpIsCustomRecipe,_tmpIngredientsNote,_tmpBarcode,_tmpSource,_tmpImageUrl,_tmpLocalPhotoPath,_tmpSaturatedFatG,_tmpPolyFatG,_tmpMonoFatG,_tmpTransFatG,_tmpCholesterolMg,_tmpIsCustomFood,_tmpIsVerified,_tmpNutrientPresenceFlags)
        } else {
          _result = null
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override fun observeSavedMealsWithItems(): Flow<List<SavedMealWithItems>> {
    val _sql: String = "SELECT * FROM saved_meals ORDER BY updatedAt DESC, id DESC"
    return createFlow(__db, true, arrayOf("saved_meal_items", "saved_meals")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfName: Int = getColumnIndexOrThrow(_stmt, "name")
        val _columnIndexOfCreatedAt: Int = getColumnIndexOrThrow(_stmt, "createdAt")
        val _columnIndexOfUpdatedAt: Int = getColumnIndexOrThrow(_stmt, "updatedAt")
        val _collectionItems: LongSparseArray<MutableList<SavedMealItemEntity>> = LongSparseArray<MutableList<SavedMealItemEntity>>()
        while (_stmt.step()) {
          val _tmpKey: Long
          _tmpKey = _stmt.getLong(_columnIndexOfId)
          if (!_collectionItems.containsKey(_tmpKey)) {
            _collectionItems.put(_tmpKey, mutableListOf())
          }
        }
        _stmt.reset()
        __fetchRelationshipsavedMealItemsAscomAstraAppDataLocalEntitySavedMealItemEntity(_connection, _collectionItems)
        val _result: MutableList<SavedMealWithItems> = mutableListOf()
        while (_stmt.step()) {
          val _item: SavedMealWithItems
          val _tmpMeal: SavedMealEntity
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpName: String
          _tmpName = _stmt.getText(_columnIndexOfName)
          val _tmpCreatedAt: Long
          _tmpCreatedAt = _stmt.getLong(_columnIndexOfCreatedAt)
          val _tmpUpdatedAt: Long
          _tmpUpdatedAt = _stmt.getLong(_columnIndexOfUpdatedAt)
          _tmpMeal = SavedMealEntity(_tmpId,_tmpName,_tmpCreatedAt,_tmpUpdatedAt)
          val _tmpItemsCollection: MutableList<SavedMealItemEntity>
          val _tmpKey_1: Long
          _tmpKey_1 = _stmt.getLong(_columnIndexOfId)
          _tmpItemsCollection = checkNotNull(_collectionItems.get(_tmpKey_1))
          _item = SavedMealWithItems(_tmpMeal,_tmpItemsCollection)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun getAllSavedMealsWithItemsOnce(): List<SavedMealWithItems> {
    val _sql: String = "SELECT * FROM saved_meals ORDER BY updatedAt DESC, id DESC"
    return performSuspending(__db, true, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfName: Int = getColumnIndexOrThrow(_stmt, "name")
        val _columnIndexOfCreatedAt: Int = getColumnIndexOrThrow(_stmt, "createdAt")
        val _columnIndexOfUpdatedAt: Int = getColumnIndexOrThrow(_stmt, "updatedAt")
        val _collectionItems: LongSparseArray<MutableList<SavedMealItemEntity>> = LongSparseArray<MutableList<SavedMealItemEntity>>()
        while (_stmt.step()) {
          val _tmpKey: Long
          _tmpKey = _stmt.getLong(_columnIndexOfId)
          if (!_collectionItems.containsKey(_tmpKey)) {
            _collectionItems.put(_tmpKey, mutableListOf())
          }
        }
        _stmt.reset()
        __fetchRelationshipsavedMealItemsAscomAstraAppDataLocalEntitySavedMealItemEntity(_connection, _collectionItems)
        val _result: MutableList<SavedMealWithItems> = mutableListOf()
        while (_stmt.step()) {
          val _item: SavedMealWithItems
          val _tmpMeal: SavedMealEntity
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpName: String
          _tmpName = _stmt.getText(_columnIndexOfName)
          val _tmpCreatedAt: Long
          _tmpCreatedAt = _stmt.getLong(_columnIndexOfCreatedAt)
          val _tmpUpdatedAt: Long
          _tmpUpdatedAt = _stmt.getLong(_columnIndexOfUpdatedAt)
          _tmpMeal = SavedMealEntity(_tmpId,_tmpName,_tmpCreatedAt,_tmpUpdatedAt)
          val _tmpItemsCollection: MutableList<SavedMealItemEntity>
          val _tmpKey_1: Long
          _tmpKey_1 = _stmt.getLong(_columnIndexOfId)
          _tmpItemsCollection = checkNotNull(_collectionItems.get(_tmpKey_1))
          _item = SavedMealWithItems(_tmpMeal,_tmpItemsCollection)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override fun observeAuthoredRecipesWithIngredients(): Flow<List<AuthoredRecipeWithIngredients>> {
    val _sql: String = "SELECT * FROM authored_recipes ORDER BY updatedAt DESC, id DESC"
    return createFlow(__db, true, arrayOf("recipe_ingredients", "authored_recipes")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfName: Int = getColumnIndexOrThrow(_stmt, "name")
        val _columnIndexOfCatalogFoodId: Int = getColumnIndexOrThrow(_stmt, "catalogFoodId")
        val _columnIndexOfYieldServings: Int = getColumnIndexOrThrow(_stmt, "yieldServings")
        val _columnIndexOfServingLabel: Int = getColumnIndexOrThrow(_stmt, "servingLabel")
        val _columnIndexOfNotes: Int = getColumnIndexOrThrow(_stmt, "notes")
        val _columnIndexOfLocalPhotoPath: Int = getColumnIndexOrThrow(_stmt, "localPhotoPath")
        val _columnIndexOfCreatedAt: Int = getColumnIndexOrThrow(_stmt, "createdAt")
        val _columnIndexOfUpdatedAt: Int = getColumnIndexOrThrow(_stmt, "updatedAt")
        val _collectionIngredients: LongSparseArray<MutableList<RecipeIngredientEntity>> = LongSparseArray<MutableList<RecipeIngredientEntity>>()
        while (_stmt.step()) {
          val _tmpKey: Long
          _tmpKey = _stmt.getLong(_columnIndexOfId)
          if (!_collectionIngredients.containsKey(_tmpKey)) {
            _collectionIngredients.put(_tmpKey, mutableListOf())
          }
        }
        _stmt.reset()
        __fetchRelationshiprecipeIngredientsAscomAstraAppDataLocalEntityRecipeIngredientEntity(_connection, _collectionIngredients)
        val _result: MutableList<AuthoredRecipeWithIngredients> = mutableListOf()
        while (_stmt.step()) {
          val _item: AuthoredRecipeWithIngredients
          val _tmpRecipe: AuthoredRecipeEntity
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpName: String
          _tmpName = _stmt.getText(_columnIndexOfName)
          val _tmpCatalogFoodId: Long?
          if (_stmt.isNull(_columnIndexOfCatalogFoodId)) {
            _tmpCatalogFoodId = null
          } else {
            _tmpCatalogFoodId = _stmt.getLong(_columnIndexOfCatalogFoodId)
          }
          val _tmpYieldServings: Double
          _tmpYieldServings = _stmt.getDouble(_columnIndexOfYieldServings)
          val _tmpServingLabel: String
          _tmpServingLabel = _stmt.getText(_columnIndexOfServingLabel)
          val _tmpNotes: String
          _tmpNotes = _stmt.getText(_columnIndexOfNotes)
          val _tmpLocalPhotoPath: String
          _tmpLocalPhotoPath = _stmt.getText(_columnIndexOfLocalPhotoPath)
          val _tmpCreatedAt: Long
          _tmpCreatedAt = _stmt.getLong(_columnIndexOfCreatedAt)
          val _tmpUpdatedAt: Long
          _tmpUpdatedAt = _stmt.getLong(_columnIndexOfUpdatedAt)
          _tmpRecipe = AuthoredRecipeEntity(_tmpId,_tmpName,_tmpCatalogFoodId,_tmpYieldServings,_tmpServingLabel,_tmpNotes,_tmpLocalPhotoPath,_tmpCreatedAt,_tmpUpdatedAt)
          val _tmpIngredientsCollection: MutableList<RecipeIngredientEntity>
          val _tmpKey_1: Long
          _tmpKey_1 = _stmt.getLong(_columnIndexOfId)
          _tmpIngredientsCollection = checkNotNull(_collectionIngredients.get(_tmpKey_1))
          _item = AuthoredRecipeWithIngredients(_tmpRecipe,_tmpIngredientsCollection)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun getAllAuthoredRecipesWithIngredientsOnce(): List<AuthoredRecipeWithIngredients> {
    val _sql: String = "SELECT * FROM authored_recipes ORDER BY updatedAt DESC, id DESC"
    return performSuspending(__db, true, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfName: Int = getColumnIndexOrThrow(_stmt, "name")
        val _columnIndexOfCatalogFoodId: Int = getColumnIndexOrThrow(_stmt, "catalogFoodId")
        val _columnIndexOfYieldServings: Int = getColumnIndexOrThrow(_stmt, "yieldServings")
        val _columnIndexOfServingLabel: Int = getColumnIndexOrThrow(_stmt, "servingLabel")
        val _columnIndexOfNotes: Int = getColumnIndexOrThrow(_stmt, "notes")
        val _columnIndexOfLocalPhotoPath: Int = getColumnIndexOrThrow(_stmt, "localPhotoPath")
        val _columnIndexOfCreatedAt: Int = getColumnIndexOrThrow(_stmt, "createdAt")
        val _columnIndexOfUpdatedAt: Int = getColumnIndexOrThrow(_stmt, "updatedAt")
        val _collectionIngredients: LongSparseArray<MutableList<RecipeIngredientEntity>> = LongSparseArray<MutableList<RecipeIngredientEntity>>()
        while (_stmt.step()) {
          val _tmpKey: Long
          _tmpKey = _stmt.getLong(_columnIndexOfId)
          if (!_collectionIngredients.containsKey(_tmpKey)) {
            _collectionIngredients.put(_tmpKey, mutableListOf())
          }
        }
        _stmt.reset()
        __fetchRelationshiprecipeIngredientsAscomAstraAppDataLocalEntityRecipeIngredientEntity(_connection, _collectionIngredients)
        val _result: MutableList<AuthoredRecipeWithIngredients> = mutableListOf()
        while (_stmt.step()) {
          val _item: AuthoredRecipeWithIngredients
          val _tmpRecipe: AuthoredRecipeEntity
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpName: String
          _tmpName = _stmt.getText(_columnIndexOfName)
          val _tmpCatalogFoodId: Long?
          if (_stmt.isNull(_columnIndexOfCatalogFoodId)) {
            _tmpCatalogFoodId = null
          } else {
            _tmpCatalogFoodId = _stmt.getLong(_columnIndexOfCatalogFoodId)
          }
          val _tmpYieldServings: Double
          _tmpYieldServings = _stmt.getDouble(_columnIndexOfYieldServings)
          val _tmpServingLabel: String
          _tmpServingLabel = _stmt.getText(_columnIndexOfServingLabel)
          val _tmpNotes: String
          _tmpNotes = _stmt.getText(_columnIndexOfNotes)
          val _tmpLocalPhotoPath: String
          _tmpLocalPhotoPath = _stmt.getText(_columnIndexOfLocalPhotoPath)
          val _tmpCreatedAt: Long
          _tmpCreatedAt = _stmt.getLong(_columnIndexOfCreatedAt)
          val _tmpUpdatedAt: Long
          _tmpUpdatedAt = _stmt.getLong(_columnIndexOfUpdatedAt)
          _tmpRecipe = AuthoredRecipeEntity(_tmpId,_tmpName,_tmpCatalogFoodId,_tmpYieldServings,_tmpServingLabel,_tmpNotes,_tmpLocalPhotoPath,_tmpCreatedAt,_tmpUpdatedAt)
          val _tmpIngredientsCollection: MutableList<RecipeIngredientEntity>
          val _tmpKey_1: Long
          _tmpKey_1 = _stmt.getLong(_columnIndexOfId)
          _tmpIngredientsCollection = checkNotNull(_collectionIngredients.get(_tmpKey_1))
          _item = AuthoredRecipeWithIngredients(_tmpRecipe,_tmpIngredientsCollection)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun findAuthoredRecipeByCatalogFoodId(catalogFoodId: Long): AuthoredRecipeEntity? {
    val _sql: String = "SELECT * FROM authored_recipes WHERE catalogFoodId = ? LIMIT 1"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, catalogFoodId)
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfName: Int = getColumnIndexOrThrow(_stmt, "name")
        val _columnIndexOfCatalogFoodId: Int = getColumnIndexOrThrow(_stmt, "catalogFoodId")
        val _columnIndexOfYieldServings: Int = getColumnIndexOrThrow(_stmt, "yieldServings")
        val _columnIndexOfServingLabel: Int = getColumnIndexOrThrow(_stmt, "servingLabel")
        val _columnIndexOfNotes: Int = getColumnIndexOrThrow(_stmt, "notes")
        val _columnIndexOfLocalPhotoPath: Int = getColumnIndexOrThrow(_stmt, "localPhotoPath")
        val _columnIndexOfCreatedAt: Int = getColumnIndexOrThrow(_stmt, "createdAt")
        val _columnIndexOfUpdatedAt: Int = getColumnIndexOrThrow(_stmt, "updatedAt")
        val _result: AuthoredRecipeEntity?
        if (_stmt.step()) {
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpName: String
          _tmpName = _stmt.getText(_columnIndexOfName)
          val _tmpCatalogFoodId: Long?
          if (_stmt.isNull(_columnIndexOfCatalogFoodId)) {
            _tmpCatalogFoodId = null
          } else {
            _tmpCatalogFoodId = _stmt.getLong(_columnIndexOfCatalogFoodId)
          }
          val _tmpYieldServings: Double
          _tmpYieldServings = _stmt.getDouble(_columnIndexOfYieldServings)
          val _tmpServingLabel: String
          _tmpServingLabel = _stmt.getText(_columnIndexOfServingLabel)
          val _tmpNotes: String
          _tmpNotes = _stmt.getText(_columnIndexOfNotes)
          val _tmpLocalPhotoPath: String
          _tmpLocalPhotoPath = _stmt.getText(_columnIndexOfLocalPhotoPath)
          val _tmpCreatedAt: Long
          _tmpCreatedAt = _stmt.getLong(_columnIndexOfCreatedAt)
          val _tmpUpdatedAt: Long
          _tmpUpdatedAt = _stmt.getLong(_columnIndexOfUpdatedAt)
          _result = AuthoredRecipeEntity(_tmpId,_tmpName,_tmpCatalogFoodId,_tmpYieldServings,_tmpServingLabel,_tmpNotes,_tmpLocalPhotoPath,_tmpCreatedAt,_tmpUpdatedAt)
        } else {
          _result = null
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override fun observeExerciseEnergyForDay(epochDay: Long): Flow<List<ExerciseEnergyEntity>> {
    val _sql: String = "SELECT * FROM exercise_energy_logs WHERE dateEpochDay = ? ORDER BY createdAt DESC, id DESC"
    return createFlow(__db, false, arrayOf("exercise_energy_logs")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, epochDay)
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfDateEpochDay: Int = getColumnIndexOrThrow(_stmt, "dateEpochDay")
        val _columnIndexOfTitle: Int = getColumnIndexOrThrow(_stmt, "title")
        val _columnIndexOfCaloriesBurned: Int = getColumnIndexOrThrow(_stmt, "caloriesBurned")
        val _columnIndexOfDurationMinutes: Int = getColumnIndexOrThrow(_stmt, "durationMinutes")
        val _columnIndexOfWorkoutSessionId: Int = getColumnIndexOrThrow(_stmt, "workoutSessionId")
        val _columnIndexOfOriginKey: Int = getColumnIndexOrThrow(_stmt, "originKey")
        val _columnIndexOfCreatedAt: Int = getColumnIndexOrThrow(_stmt, "createdAt")
        val _result: MutableList<ExerciseEnergyEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: ExerciseEnergyEntity
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpDateEpochDay: Long
          _tmpDateEpochDay = _stmt.getLong(_columnIndexOfDateEpochDay)
          val _tmpTitle: String
          _tmpTitle = _stmt.getText(_columnIndexOfTitle)
          val _tmpCaloriesBurned: Int
          _tmpCaloriesBurned = _stmt.getLong(_columnIndexOfCaloriesBurned).toInt()
          val _tmpDurationMinutes: Int
          _tmpDurationMinutes = _stmt.getLong(_columnIndexOfDurationMinutes).toInt()
          val _tmpWorkoutSessionId: Long?
          if (_stmt.isNull(_columnIndexOfWorkoutSessionId)) {
            _tmpWorkoutSessionId = null
          } else {
            _tmpWorkoutSessionId = _stmt.getLong(_columnIndexOfWorkoutSessionId)
          }
          val _tmpOriginKey: String?
          if (_stmt.isNull(_columnIndexOfOriginKey)) {
            _tmpOriginKey = null
          } else {
            _tmpOriginKey = _stmt.getText(_columnIndexOfOriginKey)
          }
          val _tmpCreatedAt: Long
          _tmpCreatedAt = _stmt.getLong(_columnIndexOfCreatedAt)
          _item = ExerciseEnergyEntity(_tmpId,_tmpDateEpochDay,_tmpTitle,_tmpCaloriesBurned,_tmpDurationMinutes,_tmpWorkoutSessionId,_tmpOriginKey,_tmpCreatedAt)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override fun observeExerciseEnergyInRange(startEpochDay: Long, endEpochDay: Long): Flow<List<ExerciseEnergyEntity>> {
    val _sql: String = "SELECT * FROM exercise_energy_logs WHERE dateEpochDay BETWEEN ? AND ? ORDER BY dateEpochDay ASC, createdAt ASC"
    return createFlow(__db, false, arrayOf("exercise_energy_logs")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, startEpochDay)
        _argIndex = 2
        _stmt.bindLong(_argIndex, endEpochDay)
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfDateEpochDay: Int = getColumnIndexOrThrow(_stmt, "dateEpochDay")
        val _columnIndexOfTitle: Int = getColumnIndexOrThrow(_stmt, "title")
        val _columnIndexOfCaloriesBurned: Int = getColumnIndexOrThrow(_stmt, "caloriesBurned")
        val _columnIndexOfDurationMinutes: Int = getColumnIndexOrThrow(_stmt, "durationMinutes")
        val _columnIndexOfWorkoutSessionId: Int = getColumnIndexOrThrow(_stmt, "workoutSessionId")
        val _columnIndexOfOriginKey: Int = getColumnIndexOrThrow(_stmt, "originKey")
        val _columnIndexOfCreatedAt: Int = getColumnIndexOrThrow(_stmt, "createdAt")
        val _result: MutableList<ExerciseEnergyEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: ExerciseEnergyEntity
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpDateEpochDay: Long
          _tmpDateEpochDay = _stmt.getLong(_columnIndexOfDateEpochDay)
          val _tmpTitle: String
          _tmpTitle = _stmt.getText(_columnIndexOfTitle)
          val _tmpCaloriesBurned: Int
          _tmpCaloriesBurned = _stmt.getLong(_columnIndexOfCaloriesBurned).toInt()
          val _tmpDurationMinutes: Int
          _tmpDurationMinutes = _stmt.getLong(_columnIndexOfDurationMinutes).toInt()
          val _tmpWorkoutSessionId: Long?
          if (_stmt.isNull(_columnIndexOfWorkoutSessionId)) {
            _tmpWorkoutSessionId = null
          } else {
            _tmpWorkoutSessionId = _stmt.getLong(_columnIndexOfWorkoutSessionId)
          }
          val _tmpOriginKey: String?
          if (_stmt.isNull(_columnIndexOfOriginKey)) {
            _tmpOriginKey = null
          } else {
            _tmpOriginKey = _stmt.getText(_columnIndexOfOriginKey)
          }
          val _tmpCreatedAt: Long
          _tmpCreatedAt = _stmt.getLong(_columnIndexOfCreatedAt)
          _item = ExerciseEnergyEntity(_tmpId,_tmpDateEpochDay,_tmpTitle,_tmpCaloriesBurned,_tmpDurationMinutes,_tmpWorkoutSessionId,_tmpOriginKey,_tmpCreatedAt)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override fun observeAllExerciseEnergy(): Flow<List<ExerciseEnergyEntity>> {
    val _sql: String = "SELECT * FROM exercise_energy_logs ORDER BY dateEpochDay DESC, createdAt DESC"
    return createFlow(__db, false, arrayOf("exercise_energy_logs")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfDateEpochDay: Int = getColumnIndexOrThrow(_stmt, "dateEpochDay")
        val _columnIndexOfTitle: Int = getColumnIndexOrThrow(_stmt, "title")
        val _columnIndexOfCaloriesBurned: Int = getColumnIndexOrThrow(_stmt, "caloriesBurned")
        val _columnIndexOfDurationMinutes: Int = getColumnIndexOrThrow(_stmt, "durationMinutes")
        val _columnIndexOfWorkoutSessionId: Int = getColumnIndexOrThrow(_stmt, "workoutSessionId")
        val _columnIndexOfOriginKey: Int = getColumnIndexOrThrow(_stmt, "originKey")
        val _columnIndexOfCreatedAt: Int = getColumnIndexOrThrow(_stmt, "createdAt")
        val _result: MutableList<ExerciseEnergyEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: ExerciseEnergyEntity
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpDateEpochDay: Long
          _tmpDateEpochDay = _stmt.getLong(_columnIndexOfDateEpochDay)
          val _tmpTitle: String
          _tmpTitle = _stmt.getText(_columnIndexOfTitle)
          val _tmpCaloriesBurned: Int
          _tmpCaloriesBurned = _stmt.getLong(_columnIndexOfCaloriesBurned).toInt()
          val _tmpDurationMinutes: Int
          _tmpDurationMinutes = _stmt.getLong(_columnIndexOfDurationMinutes).toInt()
          val _tmpWorkoutSessionId: Long?
          if (_stmt.isNull(_columnIndexOfWorkoutSessionId)) {
            _tmpWorkoutSessionId = null
          } else {
            _tmpWorkoutSessionId = _stmt.getLong(_columnIndexOfWorkoutSessionId)
          }
          val _tmpOriginKey: String?
          if (_stmt.isNull(_columnIndexOfOriginKey)) {
            _tmpOriginKey = null
          } else {
            _tmpOriginKey = _stmt.getText(_columnIndexOfOriginKey)
          }
          val _tmpCreatedAt: Long
          _tmpCreatedAt = _stmt.getLong(_columnIndexOfCreatedAt)
          _item = ExerciseEnergyEntity(_tmpId,_tmpDateEpochDay,_tmpTitle,_tmpCaloriesBurned,_tmpDurationMinutes,_tmpWorkoutSessionId,_tmpOriginKey,_tmpCreatedAt)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun getAllExerciseEnergyOnce(): List<ExerciseEnergyEntity> {
    val _sql: String = "SELECT * FROM exercise_energy_logs ORDER BY dateEpochDay DESC, createdAt DESC"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfDateEpochDay: Int = getColumnIndexOrThrow(_stmt, "dateEpochDay")
        val _columnIndexOfTitle: Int = getColumnIndexOrThrow(_stmt, "title")
        val _columnIndexOfCaloriesBurned: Int = getColumnIndexOrThrow(_stmt, "caloriesBurned")
        val _columnIndexOfDurationMinutes: Int = getColumnIndexOrThrow(_stmt, "durationMinutes")
        val _columnIndexOfWorkoutSessionId: Int = getColumnIndexOrThrow(_stmt, "workoutSessionId")
        val _columnIndexOfOriginKey: Int = getColumnIndexOrThrow(_stmt, "originKey")
        val _columnIndexOfCreatedAt: Int = getColumnIndexOrThrow(_stmt, "createdAt")
        val _result: MutableList<ExerciseEnergyEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: ExerciseEnergyEntity
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpDateEpochDay: Long
          _tmpDateEpochDay = _stmt.getLong(_columnIndexOfDateEpochDay)
          val _tmpTitle: String
          _tmpTitle = _stmt.getText(_columnIndexOfTitle)
          val _tmpCaloriesBurned: Int
          _tmpCaloriesBurned = _stmt.getLong(_columnIndexOfCaloriesBurned).toInt()
          val _tmpDurationMinutes: Int
          _tmpDurationMinutes = _stmt.getLong(_columnIndexOfDurationMinutes).toInt()
          val _tmpWorkoutSessionId: Long?
          if (_stmt.isNull(_columnIndexOfWorkoutSessionId)) {
            _tmpWorkoutSessionId = null
          } else {
            _tmpWorkoutSessionId = _stmt.getLong(_columnIndexOfWorkoutSessionId)
          }
          val _tmpOriginKey: String?
          if (_stmt.isNull(_columnIndexOfOriginKey)) {
            _tmpOriginKey = null
          } else {
            _tmpOriginKey = _stmt.getText(_columnIndexOfOriginKey)
          }
          val _tmpCreatedAt: Long
          _tmpCreatedAt = _stmt.getLong(_columnIndexOfCreatedAt)
          _item = ExerciseEnergyEntity(_tmpId,_tmpDateEpochDay,_tmpTitle,_tmpCaloriesBurned,_tmpDurationMinutes,_tmpWorkoutSessionId,_tmpOriginKey,_tmpCreatedAt)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun findExerciseEnergyByOrigin(originKey: String): ExerciseEnergyEntity? {
    val _sql: String = "SELECT * FROM exercise_energy_logs WHERE originKey = ? LIMIT 1"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindText(_argIndex, originKey)
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfDateEpochDay: Int = getColumnIndexOrThrow(_stmt, "dateEpochDay")
        val _columnIndexOfTitle: Int = getColumnIndexOrThrow(_stmt, "title")
        val _columnIndexOfCaloriesBurned: Int = getColumnIndexOrThrow(_stmt, "caloriesBurned")
        val _columnIndexOfDurationMinutes: Int = getColumnIndexOrThrow(_stmt, "durationMinutes")
        val _columnIndexOfWorkoutSessionId: Int = getColumnIndexOrThrow(_stmt, "workoutSessionId")
        val _columnIndexOfOriginKey: Int = getColumnIndexOrThrow(_stmt, "originKey")
        val _columnIndexOfCreatedAt: Int = getColumnIndexOrThrow(_stmt, "createdAt")
        val _result: ExerciseEnergyEntity?
        if (_stmt.step()) {
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpDateEpochDay: Long
          _tmpDateEpochDay = _stmt.getLong(_columnIndexOfDateEpochDay)
          val _tmpTitle: String
          _tmpTitle = _stmt.getText(_columnIndexOfTitle)
          val _tmpCaloriesBurned: Int
          _tmpCaloriesBurned = _stmt.getLong(_columnIndexOfCaloriesBurned).toInt()
          val _tmpDurationMinutes: Int
          _tmpDurationMinutes = _stmt.getLong(_columnIndexOfDurationMinutes).toInt()
          val _tmpWorkoutSessionId: Long?
          if (_stmt.isNull(_columnIndexOfWorkoutSessionId)) {
            _tmpWorkoutSessionId = null
          } else {
            _tmpWorkoutSessionId = _stmt.getLong(_columnIndexOfWorkoutSessionId)
          }
          val _tmpOriginKey: String?
          if (_stmt.isNull(_columnIndexOfOriginKey)) {
            _tmpOriginKey = null
          } else {
            _tmpOriginKey = _stmt.getText(_columnIndexOfOriginKey)
          }
          val _tmpCreatedAt: Long
          _tmpCreatedAt = _stmt.getLong(_columnIndexOfCreatedAt)
          _result = ExerciseEnergyEntity(_tmpId,_tmpDateEpochDay,_tmpTitle,_tmpCaloriesBurned,_tmpDurationMinutes,_tmpWorkoutSessionId,_tmpOriginKey,_tmpCreatedAt)
        } else {
          _result = null
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override fun observeNutritionGoalHistory(): Flow<List<NutritionGoalHistoryEntity>> {
    val _sql: String = "SELECT * FROM nutrition_goal_history ORDER BY effectiveEpochDay DESC"
    return createFlow(__db, false, arrayOf("nutrition_goal_history")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfEffectiveEpochDay: Int = getColumnIndexOrThrow(_stmt, "effectiveEpochDay")
        val _columnIndexOfCalorieTarget: Int = getColumnIndexOrThrow(_stmt, "calorieTarget")
        val _columnIndexOfProteinTargetG: Int = getColumnIndexOrThrow(_stmt, "proteinTargetG")
        val _columnIndexOfCarbsTargetG: Int = getColumnIndexOrThrow(_stmt, "carbsTargetG")
        val _columnIndexOfFatTargetG: Int = getColumnIndexOrThrow(_stmt, "fatTargetG")
        val _columnIndexOfProteinPct: Int = getColumnIndexOrThrow(_stmt, "proteinPct")
        val _columnIndexOfCarbsPct: Int = getColumnIndexOrThrow(_stmt, "carbsPct")
        val _columnIndexOfFatPct: Int = getColumnIndexOrThrow(_stmt, "fatPct")
        val _columnIndexOfFiberTargetG: Int = getColumnIndexOrThrow(_stmt, "fiberTargetG")
        val _columnIndexOfSugarTargetG: Int = getColumnIndexOrThrow(_stmt, "sugarTargetG")
        val _columnIndexOfSodiumTargetMg: Int = getColumnIndexOrThrow(_stmt, "sodiumTargetMg")
        val _columnIndexOfSaturatedFatTargetG: Int = getColumnIndexOrThrow(_stmt, "saturatedFatTargetG")
        val _columnIndexOfCholesterolTargetMg: Int = getColumnIndexOrThrow(_stmt, "cholesterolTargetMg")
        val _columnIndexOfIsEstimate: Int = getColumnIndexOrThrow(_stmt, "isEstimate")
        val _columnIndexOfUpdatedAt: Int = getColumnIndexOrThrow(_stmt, "updatedAt")
        val _result: MutableList<NutritionGoalHistoryEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: NutritionGoalHistoryEntity
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpEffectiveEpochDay: Long
          _tmpEffectiveEpochDay = _stmt.getLong(_columnIndexOfEffectiveEpochDay)
          val _tmpCalorieTarget: Int
          _tmpCalorieTarget = _stmt.getLong(_columnIndexOfCalorieTarget).toInt()
          val _tmpProteinTargetG: Int
          _tmpProteinTargetG = _stmt.getLong(_columnIndexOfProteinTargetG).toInt()
          val _tmpCarbsTargetG: Int
          _tmpCarbsTargetG = _stmt.getLong(_columnIndexOfCarbsTargetG).toInt()
          val _tmpFatTargetG: Int
          _tmpFatTargetG = _stmt.getLong(_columnIndexOfFatTargetG).toInt()
          val _tmpProteinPct: Int
          _tmpProteinPct = _stmt.getLong(_columnIndexOfProteinPct).toInt()
          val _tmpCarbsPct: Int
          _tmpCarbsPct = _stmt.getLong(_columnIndexOfCarbsPct).toInt()
          val _tmpFatPct: Int
          _tmpFatPct = _stmt.getLong(_columnIndexOfFatPct).toInt()
          val _tmpFiberTargetG: Double?
          if (_stmt.isNull(_columnIndexOfFiberTargetG)) {
            _tmpFiberTargetG = null
          } else {
            _tmpFiberTargetG = _stmt.getDouble(_columnIndexOfFiberTargetG)
          }
          val _tmpSugarTargetG: Double?
          if (_stmt.isNull(_columnIndexOfSugarTargetG)) {
            _tmpSugarTargetG = null
          } else {
            _tmpSugarTargetG = _stmt.getDouble(_columnIndexOfSugarTargetG)
          }
          val _tmpSodiumTargetMg: Int?
          if (_stmt.isNull(_columnIndexOfSodiumTargetMg)) {
            _tmpSodiumTargetMg = null
          } else {
            _tmpSodiumTargetMg = _stmt.getLong(_columnIndexOfSodiumTargetMg).toInt()
          }
          val _tmpSaturatedFatTargetG: Double?
          if (_stmt.isNull(_columnIndexOfSaturatedFatTargetG)) {
            _tmpSaturatedFatTargetG = null
          } else {
            _tmpSaturatedFatTargetG = _stmt.getDouble(_columnIndexOfSaturatedFatTargetG)
          }
          val _tmpCholesterolTargetMg: Double?
          if (_stmt.isNull(_columnIndexOfCholesterolTargetMg)) {
            _tmpCholesterolTargetMg = null
          } else {
            _tmpCholesterolTargetMg = _stmt.getDouble(_columnIndexOfCholesterolTargetMg)
          }
          val _tmpIsEstimate: Int
          _tmpIsEstimate = _stmt.getLong(_columnIndexOfIsEstimate).toInt()
          val _tmpUpdatedAt: Long
          _tmpUpdatedAt = _stmt.getLong(_columnIndexOfUpdatedAt)
          _item = NutritionGoalHistoryEntity(_tmpId,_tmpEffectiveEpochDay,_tmpCalorieTarget,_tmpProteinTargetG,_tmpCarbsTargetG,_tmpFatTargetG,_tmpProteinPct,_tmpCarbsPct,_tmpFatPct,_tmpFiberTargetG,_tmpSugarTargetG,_tmpSodiumTargetMg,_tmpSaturatedFatTargetG,_tmpCholesterolTargetMg,_tmpIsEstimate,_tmpUpdatedAt)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun getAllNutritionGoalHistoryOnce(): List<NutritionGoalHistoryEntity> {
    val _sql: String = "SELECT * FROM nutrition_goal_history ORDER BY effectiveEpochDay DESC"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfEffectiveEpochDay: Int = getColumnIndexOrThrow(_stmt, "effectiveEpochDay")
        val _columnIndexOfCalorieTarget: Int = getColumnIndexOrThrow(_stmt, "calorieTarget")
        val _columnIndexOfProteinTargetG: Int = getColumnIndexOrThrow(_stmt, "proteinTargetG")
        val _columnIndexOfCarbsTargetG: Int = getColumnIndexOrThrow(_stmt, "carbsTargetG")
        val _columnIndexOfFatTargetG: Int = getColumnIndexOrThrow(_stmt, "fatTargetG")
        val _columnIndexOfProteinPct: Int = getColumnIndexOrThrow(_stmt, "proteinPct")
        val _columnIndexOfCarbsPct: Int = getColumnIndexOrThrow(_stmt, "carbsPct")
        val _columnIndexOfFatPct: Int = getColumnIndexOrThrow(_stmt, "fatPct")
        val _columnIndexOfFiberTargetG: Int = getColumnIndexOrThrow(_stmt, "fiberTargetG")
        val _columnIndexOfSugarTargetG: Int = getColumnIndexOrThrow(_stmt, "sugarTargetG")
        val _columnIndexOfSodiumTargetMg: Int = getColumnIndexOrThrow(_stmt, "sodiumTargetMg")
        val _columnIndexOfSaturatedFatTargetG: Int = getColumnIndexOrThrow(_stmt, "saturatedFatTargetG")
        val _columnIndexOfCholesterolTargetMg: Int = getColumnIndexOrThrow(_stmt, "cholesterolTargetMg")
        val _columnIndexOfIsEstimate: Int = getColumnIndexOrThrow(_stmt, "isEstimate")
        val _columnIndexOfUpdatedAt: Int = getColumnIndexOrThrow(_stmt, "updatedAt")
        val _result: MutableList<NutritionGoalHistoryEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: NutritionGoalHistoryEntity
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpEffectiveEpochDay: Long
          _tmpEffectiveEpochDay = _stmt.getLong(_columnIndexOfEffectiveEpochDay)
          val _tmpCalorieTarget: Int
          _tmpCalorieTarget = _stmt.getLong(_columnIndexOfCalorieTarget).toInt()
          val _tmpProteinTargetG: Int
          _tmpProteinTargetG = _stmt.getLong(_columnIndexOfProteinTargetG).toInt()
          val _tmpCarbsTargetG: Int
          _tmpCarbsTargetG = _stmt.getLong(_columnIndexOfCarbsTargetG).toInt()
          val _tmpFatTargetG: Int
          _tmpFatTargetG = _stmt.getLong(_columnIndexOfFatTargetG).toInt()
          val _tmpProteinPct: Int
          _tmpProteinPct = _stmt.getLong(_columnIndexOfProteinPct).toInt()
          val _tmpCarbsPct: Int
          _tmpCarbsPct = _stmt.getLong(_columnIndexOfCarbsPct).toInt()
          val _tmpFatPct: Int
          _tmpFatPct = _stmt.getLong(_columnIndexOfFatPct).toInt()
          val _tmpFiberTargetG: Double?
          if (_stmt.isNull(_columnIndexOfFiberTargetG)) {
            _tmpFiberTargetG = null
          } else {
            _tmpFiberTargetG = _stmt.getDouble(_columnIndexOfFiberTargetG)
          }
          val _tmpSugarTargetG: Double?
          if (_stmt.isNull(_columnIndexOfSugarTargetG)) {
            _tmpSugarTargetG = null
          } else {
            _tmpSugarTargetG = _stmt.getDouble(_columnIndexOfSugarTargetG)
          }
          val _tmpSodiumTargetMg: Int?
          if (_stmt.isNull(_columnIndexOfSodiumTargetMg)) {
            _tmpSodiumTargetMg = null
          } else {
            _tmpSodiumTargetMg = _stmt.getLong(_columnIndexOfSodiumTargetMg).toInt()
          }
          val _tmpSaturatedFatTargetG: Double?
          if (_stmt.isNull(_columnIndexOfSaturatedFatTargetG)) {
            _tmpSaturatedFatTargetG = null
          } else {
            _tmpSaturatedFatTargetG = _stmt.getDouble(_columnIndexOfSaturatedFatTargetG)
          }
          val _tmpCholesterolTargetMg: Double?
          if (_stmt.isNull(_columnIndexOfCholesterolTargetMg)) {
            _tmpCholesterolTargetMg = null
          } else {
            _tmpCholesterolTargetMg = _stmt.getDouble(_columnIndexOfCholesterolTargetMg)
          }
          val _tmpIsEstimate: Int
          _tmpIsEstimate = _stmt.getLong(_columnIndexOfIsEstimate).toInt()
          val _tmpUpdatedAt: Long
          _tmpUpdatedAt = _stmt.getLong(_columnIndexOfUpdatedAt)
          _item = NutritionGoalHistoryEntity(_tmpId,_tmpEffectiveEpochDay,_tmpCalorieTarget,_tmpProteinTargetG,_tmpCarbsTargetG,_tmpFatTargetG,_tmpProteinPct,_tmpCarbsPct,_tmpFatPct,_tmpFiberTargetG,_tmpSugarTargetG,_tmpSodiumTargetMg,_tmpSaturatedFatTargetG,_tmpCholesterolTargetMg,_tmpIsEstimate,_tmpUpdatedAt)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override fun observeAllSteps(): Flow<List<StepsLogEntity>> {
    val _sql: String = "SELECT * FROM steps_logs ORDER BY dateEpochDay DESC"
    return createFlow(__db, false, arrayOf("steps_logs")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfDateEpochDay: Int = getColumnIndexOrThrow(_stmt, "dateEpochDay")
        val _columnIndexOfSteps: Int = getColumnIndexOrThrow(_stmt, "steps")
        val _columnIndexOfSource: Int = getColumnIndexOrThrow(_stmt, "source")
        val _columnIndexOfUpdatedAt: Int = getColumnIndexOrThrow(_stmt, "updatedAt")
        val _result: MutableList<StepsLogEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: StepsLogEntity
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpDateEpochDay: Long
          _tmpDateEpochDay = _stmt.getLong(_columnIndexOfDateEpochDay)
          val _tmpSteps: Int
          _tmpSteps = _stmt.getLong(_columnIndexOfSteps).toInt()
          val _tmpSource: String
          _tmpSource = _stmt.getText(_columnIndexOfSource)
          val _tmpUpdatedAt: Long
          _tmpUpdatedAt = _stmt.getLong(_columnIndexOfUpdatedAt)
          _item = StepsLogEntity(_tmpId,_tmpDateEpochDay,_tmpSteps,_tmpSource,_tmpUpdatedAt)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override fun observeStepsForDay(epochDay: Long): Flow<StepsLogEntity?> {
    val _sql: String = "SELECT * FROM steps_logs WHERE dateEpochDay = ? LIMIT 1"
    return createFlow(__db, false, arrayOf("steps_logs")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, epochDay)
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfDateEpochDay: Int = getColumnIndexOrThrow(_stmt, "dateEpochDay")
        val _columnIndexOfSteps: Int = getColumnIndexOrThrow(_stmt, "steps")
        val _columnIndexOfSource: Int = getColumnIndexOrThrow(_stmt, "source")
        val _columnIndexOfUpdatedAt: Int = getColumnIndexOrThrow(_stmt, "updatedAt")
        val _result: StepsLogEntity?
        if (_stmt.step()) {
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpDateEpochDay: Long
          _tmpDateEpochDay = _stmt.getLong(_columnIndexOfDateEpochDay)
          val _tmpSteps: Int
          _tmpSteps = _stmt.getLong(_columnIndexOfSteps).toInt()
          val _tmpSource: String
          _tmpSource = _stmt.getText(_columnIndexOfSource)
          val _tmpUpdatedAt: Long
          _tmpUpdatedAt = _stmt.getLong(_columnIndexOfUpdatedAt)
          _result = StepsLogEntity(_tmpId,_tmpDateEpochDay,_tmpSteps,_tmpSource,_tmpUpdatedAt)
        } else {
          _result = null
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun getAllStepsOnce(): List<StepsLogEntity> {
    val _sql: String = "SELECT * FROM steps_logs ORDER BY dateEpochDay DESC"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfDateEpochDay: Int = getColumnIndexOrThrow(_stmt, "dateEpochDay")
        val _columnIndexOfSteps: Int = getColumnIndexOrThrow(_stmt, "steps")
        val _columnIndexOfSource: Int = getColumnIndexOrThrow(_stmt, "source")
        val _columnIndexOfUpdatedAt: Int = getColumnIndexOrThrow(_stmt, "updatedAt")
        val _result: MutableList<StepsLogEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: StepsLogEntity
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpDateEpochDay: Long
          _tmpDateEpochDay = _stmt.getLong(_columnIndexOfDateEpochDay)
          val _tmpSteps: Int
          _tmpSteps = _stmt.getLong(_columnIndexOfSteps).toInt()
          val _tmpSource: String
          _tmpSource = _stmt.getText(_columnIndexOfSource)
          val _tmpUpdatedAt: Long
          _tmpUpdatedAt = _stmt.getLong(_columnIndexOfUpdatedAt)
          _item = StepsLogEntity(_tmpId,_tmpDateEpochDay,_tmpSteps,_tmpSource,_tmpUpdatedAt)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun deleteFoodLogsForDayAndMeal(epochDay: Long, mealType: MealType) {
    val _sql: String = "DELETE FROM food_logs WHERE dateEpochDay = ? AND mealType = ?"
    return performSuspending(__db, false, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, epochDay)
        _argIndex = 2
        val _tmp: String = __converters.fromMealType(mealType)
        _stmt.bindText(_argIndex, _tmp)
        _stmt.step()
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun clearLogs() {
    val _sql: String = "DELETE FROM food_logs"
    return performSuspending(__db, false, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        _stmt.step()
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun clearCustomFoodItems() {
    val _sql: String = "DELETE FROM food_items WHERE isCustomRecipe = 1 OR isCustomFood = 1"
    return performSuspending(__db, false, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        _stmt.step()
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun deleteSavedMealItemsForMeal(mealId: Long) {
    val _sql: String = "DELETE FROM saved_meal_items WHERE savedMealId = ?"
    return performSuspending(__db, false, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, mealId)
        _stmt.step()
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun clearSavedMealItems() {
    val _sql: String = "DELETE FROM saved_meal_items"
    return performSuspending(__db, false, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        _stmt.step()
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun clearSavedMeals() {
    val _sql: String = "DELETE FROM saved_meals"
    return performSuspending(__db, false, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        _stmt.step()
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun deleteRecipeIngredientsForRecipe(recipeId: Long) {
    val _sql: String = "DELETE FROM recipe_ingredients WHERE recipeId = ?"
    return performSuspending(__db, false, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, recipeId)
        _stmt.step()
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun clearRecipeIngredients() {
    val _sql: String = "DELETE FROM recipe_ingredients"
    return performSuspending(__db, false, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        _stmt.step()
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun clearAuthoredRecipes() {
    val _sql: String = "DELETE FROM authored_recipes"
    return performSuspending(__db, false, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        _stmt.step()
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun clearExerciseEnergyLogs() {
    val _sql: String = "DELETE FROM exercise_energy_logs"
    return performSuspending(__db, false, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        _stmt.step()
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun clearNutritionGoalHistory() {
    val _sql: String = "DELETE FROM nutrition_goal_history"
    return performSuspending(__db, false, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        _stmt.step()
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun deleteStepsForDay(epochDay: Long) {
    val _sql: String = "DELETE FROM steps_logs WHERE dateEpochDay = ?"
    return performSuspending(__db, false, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, epochDay)
        _stmt.step()
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun clearStepsLogs() {
    val _sql: String = "DELETE FROM steps_logs"
    return performSuspending(__db, false, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        _stmt.step()
      } finally {
        _stmt.close()
      }
    }
  }

  private fun __fetchRelationshipsavedMealItemsAscomAstraAppDataLocalEntitySavedMealItemEntity(_connection: SQLiteConnection, _map: LongSparseArray<MutableList<SavedMealItemEntity>>) {
    if (_map.isEmpty()) {
      return
    }
    if (_map.size() > 999) {
      recursiveFetchLongSparseArray(_map, true) { _tmpMap ->
        __fetchRelationshipsavedMealItemsAscomAstraAppDataLocalEntitySavedMealItemEntity(_connection, _tmpMap)
      }
      return
    }
    val _stringBuilder: StringBuilder = StringBuilder()
    _stringBuilder.append("SELECT `id`,`savedMealId`,`foodItemId`,`position`,`foodName`,`servingLabel`,`servings`,`baseCalories`,`baseProteinG`,`baseCarbsG`,`baseFatG`,`baseFiberG`,`baseSugarG`,`baseSodiumMg`,`baseSaturatedFatG`,`basePolyFatG`,`baseMonoFatG`,`baseTransFatG`,`baseCholesterolMg`,`nutrientPresenceFlags`,`imageUrl`,`localPhotoPath` FROM `saved_meal_items` WHERE `savedMealId` IN (")
    val _inputSize: Int = _map.size()
    appendPlaceholders(_stringBuilder, _inputSize)
    _stringBuilder.append(")")
    val _sql: String = _stringBuilder.toString()
    val _stmt: SQLiteStatement = _connection.prepare(_sql)
    var _argIndex: Int = 1
    for (i in 0 until _map.size()) {
      val _item: Long = _map.keyAt(i)
      _stmt.bindLong(_argIndex, _item)
      _argIndex++
    }
    try {
      val _itemKeyIndex: Int = getColumnIndex(_stmt, "savedMealId")
      if (_itemKeyIndex == -1) {
        return
      }
      val _columnIndexOfId: Int = 0
      val _columnIndexOfSavedMealId: Int = 1
      val _columnIndexOfFoodItemId: Int = 2
      val _columnIndexOfPosition: Int = 3
      val _columnIndexOfFoodName: Int = 4
      val _columnIndexOfServingLabel: Int = 5
      val _columnIndexOfServings: Int = 6
      val _columnIndexOfBaseCalories: Int = 7
      val _columnIndexOfBaseProteinG: Int = 8
      val _columnIndexOfBaseCarbsG: Int = 9
      val _columnIndexOfBaseFatG: Int = 10
      val _columnIndexOfBaseFiberG: Int = 11
      val _columnIndexOfBaseSugarG: Int = 12
      val _columnIndexOfBaseSodiumMg: Int = 13
      val _columnIndexOfBaseSaturatedFatG: Int = 14
      val _columnIndexOfBasePolyFatG: Int = 15
      val _columnIndexOfBaseMonoFatG: Int = 16
      val _columnIndexOfBaseTransFatG: Int = 17
      val _columnIndexOfBaseCholesterolMg: Int = 18
      val _columnIndexOfNutrientPresenceFlags: Int = 19
      val _columnIndexOfImageUrl: Int = 20
      val _columnIndexOfLocalPhotoPath: Int = 21
      while (_stmt.step()) {
        val _tmpKey: Long
        _tmpKey = _stmt.getLong(_itemKeyIndex)
        val _tmpRelation: MutableList<SavedMealItemEntity>? = _map.get(_tmpKey)
        if (_tmpRelation != null) {
          val _item_1: SavedMealItemEntity
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpSavedMealId: Long
          _tmpSavedMealId = _stmt.getLong(_columnIndexOfSavedMealId)
          val _tmpFoodItemId: Long?
          if (_stmt.isNull(_columnIndexOfFoodItemId)) {
            _tmpFoodItemId = null
          } else {
            _tmpFoodItemId = _stmt.getLong(_columnIndexOfFoodItemId)
          }
          val _tmpPosition: Int
          _tmpPosition = _stmt.getLong(_columnIndexOfPosition).toInt()
          val _tmpFoodName: String
          _tmpFoodName = _stmt.getText(_columnIndexOfFoodName)
          val _tmpServingLabel: String
          _tmpServingLabel = _stmt.getText(_columnIndexOfServingLabel)
          val _tmpServings: Double
          _tmpServings = _stmt.getDouble(_columnIndexOfServings)
          val _tmpBaseCalories: Int
          _tmpBaseCalories = _stmt.getLong(_columnIndexOfBaseCalories).toInt()
          val _tmpBaseProteinG: Double
          _tmpBaseProteinG = _stmt.getDouble(_columnIndexOfBaseProteinG)
          val _tmpBaseCarbsG: Double
          _tmpBaseCarbsG = _stmt.getDouble(_columnIndexOfBaseCarbsG)
          val _tmpBaseFatG: Double
          _tmpBaseFatG = _stmt.getDouble(_columnIndexOfBaseFatG)
          val _tmpBaseFiberG: Double
          _tmpBaseFiberG = _stmt.getDouble(_columnIndexOfBaseFiberG)
          val _tmpBaseSugarG: Double
          _tmpBaseSugarG = _stmt.getDouble(_columnIndexOfBaseSugarG)
          val _tmpBaseSodiumMg: Int
          _tmpBaseSodiumMg = _stmt.getLong(_columnIndexOfBaseSodiumMg).toInt()
          val _tmpBaseSaturatedFatG: Double?
          if (_stmt.isNull(_columnIndexOfBaseSaturatedFatG)) {
            _tmpBaseSaturatedFatG = null
          } else {
            _tmpBaseSaturatedFatG = _stmt.getDouble(_columnIndexOfBaseSaturatedFatG)
          }
          val _tmpBasePolyFatG: Double?
          if (_stmt.isNull(_columnIndexOfBasePolyFatG)) {
            _tmpBasePolyFatG = null
          } else {
            _tmpBasePolyFatG = _stmt.getDouble(_columnIndexOfBasePolyFatG)
          }
          val _tmpBaseMonoFatG: Double?
          if (_stmt.isNull(_columnIndexOfBaseMonoFatG)) {
            _tmpBaseMonoFatG = null
          } else {
            _tmpBaseMonoFatG = _stmt.getDouble(_columnIndexOfBaseMonoFatG)
          }
          val _tmpBaseTransFatG: Double?
          if (_stmt.isNull(_columnIndexOfBaseTransFatG)) {
            _tmpBaseTransFatG = null
          } else {
            _tmpBaseTransFatG = _stmt.getDouble(_columnIndexOfBaseTransFatG)
          }
          val _tmpBaseCholesterolMg: Double?
          if (_stmt.isNull(_columnIndexOfBaseCholesterolMg)) {
            _tmpBaseCholesterolMg = null
          } else {
            _tmpBaseCholesterolMg = _stmt.getDouble(_columnIndexOfBaseCholesterolMg)
          }
          val _tmpNutrientPresenceFlags: String
          _tmpNutrientPresenceFlags = _stmt.getText(_columnIndexOfNutrientPresenceFlags)
          val _tmpImageUrl: String
          _tmpImageUrl = _stmt.getText(_columnIndexOfImageUrl)
          val _tmpLocalPhotoPath: String
          _tmpLocalPhotoPath = _stmt.getText(_columnIndexOfLocalPhotoPath)
          _item_1 = SavedMealItemEntity(_tmpId,_tmpSavedMealId,_tmpFoodItemId,_tmpPosition,_tmpFoodName,_tmpServingLabel,_tmpServings,_tmpBaseCalories,_tmpBaseProteinG,_tmpBaseCarbsG,_tmpBaseFatG,_tmpBaseFiberG,_tmpBaseSugarG,_tmpBaseSodiumMg,_tmpBaseSaturatedFatG,_tmpBasePolyFatG,_tmpBaseMonoFatG,_tmpBaseTransFatG,_tmpBaseCholesterolMg,_tmpNutrientPresenceFlags,_tmpImageUrl,_tmpLocalPhotoPath)
          _tmpRelation.add(_item_1)
        }
      }
    } finally {
      _stmt.close()
    }
  }

  private fun __fetchRelationshiprecipeIngredientsAscomAstraAppDataLocalEntityRecipeIngredientEntity(_connection: SQLiteConnection, _map: LongSparseArray<MutableList<RecipeIngredientEntity>>) {
    if (_map.isEmpty()) {
      return
    }
    if (_map.size() > 999) {
      recursiveFetchLongSparseArray(_map, true) { _tmpMap ->
        __fetchRelationshiprecipeIngredientsAscomAstraAppDataLocalEntityRecipeIngredientEntity(_connection, _tmpMap)
      }
      return
    }
    val _stringBuilder: StringBuilder = StringBuilder()
    _stringBuilder.append("SELECT `id`,`recipeId`,`foodItemId`,`position`,`ingredientName`,`servingLabel`,`servings`,`baseCalories`,`baseProteinG`,`baseCarbsG`,`baseFatG`,`baseFiberG`,`baseSugarG`,`baseSodiumMg`,`baseSaturatedFatG`,`basePolyFatG`,`baseMonoFatG`,`baseTransFatG`,`baseCholesterolMg`,`nutrientPresenceFlags` FROM `recipe_ingredients` WHERE `recipeId` IN (")
    val _inputSize: Int = _map.size()
    appendPlaceholders(_stringBuilder, _inputSize)
    _stringBuilder.append(")")
    val _sql: String = _stringBuilder.toString()
    val _stmt: SQLiteStatement = _connection.prepare(_sql)
    var _argIndex: Int = 1
    for (i in 0 until _map.size()) {
      val _item: Long = _map.keyAt(i)
      _stmt.bindLong(_argIndex, _item)
      _argIndex++
    }
    try {
      val _itemKeyIndex: Int = getColumnIndex(_stmt, "recipeId")
      if (_itemKeyIndex == -1) {
        return
      }
      val _columnIndexOfId: Int = 0
      val _columnIndexOfRecipeId: Int = 1
      val _columnIndexOfFoodItemId: Int = 2
      val _columnIndexOfPosition: Int = 3
      val _columnIndexOfIngredientName: Int = 4
      val _columnIndexOfServingLabel: Int = 5
      val _columnIndexOfServings: Int = 6
      val _columnIndexOfBaseCalories: Int = 7
      val _columnIndexOfBaseProteinG: Int = 8
      val _columnIndexOfBaseCarbsG: Int = 9
      val _columnIndexOfBaseFatG: Int = 10
      val _columnIndexOfBaseFiberG: Int = 11
      val _columnIndexOfBaseSugarG: Int = 12
      val _columnIndexOfBaseSodiumMg: Int = 13
      val _columnIndexOfBaseSaturatedFatG: Int = 14
      val _columnIndexOfBasePolyFatG: Int = 15
      val _columnIndexOfBaseMonoFatG: Int = 16
      val _columnIndexOfBaseTransFatG: Int = 17
      val _columnIndexOfBaseCholesterolMg: Int = 18
      val _columnIndexOfNutrientPresenceFlags: Int = 19
      while (_stmt.step()) {
        val _tmpKey: Long
        _tmpKey = _stmt.getLong(_itemKeyIndex)
        val _tmpRelation: MutableList<RecipeIngredientEntity>? = _map.get(_tmpKey)
        if (_tmpRelation != null) {
          val _item_1: RecipeIngredientEntity
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpRecipeId: Long
          _tmpRecipeId = _stmt.getLong(_columnIndexOfRecipeId)
          val _tmpFoodItemId: Long?
          if (_stmt.isNull(_columnIndexOfFoodItemId)) {
            _tmpFoodItemId = null
          } else {
            _tmpFoodItemId = _stmt.getLong(_columnIndexOfFoodItemId)
          }
          val _tmpPosition: Int
          _tmpPosition = _stmt.getLong(_columnIndexOfPosition).toInt()
          val _tmpIngredientName: String
          _tmpIngredientName = _stmt.getText(_columnIndexOfIngredientName)
          val _tmpServingLabel: String
          _tmpServingLabel = _stmt.getText(_columnIndexOfServingLabel)
          val _tmpServings: Double
          _tmpServings = _stmt.getDouble(_columnIndexOfServings)
          val _tmpBaseCalories: Int
          _tmpBaseCalories = _stmt.getLong(_columnIndexOfBaseCalories).toInt()
          val _tmpBaseProteinG: Double
          _tmpBaseProteinG = _stmt.getDouble(_columnIndexOfBaseProteinG)
          val _tmpBaseCarbsG: Double
          _tmpBaseCarbsG = _stmt.getDouble(_columnIndexOfBaseCarbsG)
          val _tmpBaseFatG: Double
          _tmpBaseFatG = _stmt.getDouble(_columnIndexOfBaseFatG)
          val _tmpBaseFiberG: Double
          _tmpBaseFiberG = _stmt.getDouble(_columnIndexOfBaseFiberG)
          val _tmpBaseSugarG: Double
          _tmpBaseSugarG = _stmt.getDouble(_columnIndexOfBaseSugarG)
          val _tmpBaseSodiumMg: Int
          _tmpBaseSodiumMg = _stmt.getLong(_columnIndexOfBaseSodiumMg).toInt()
          val _tmpBaseSaturatedFatG: Double?
          if (_stmt.isNull(_columnIndexOfBaseSaturatedFatG)) {
            _tmpBaseSaturatedFatG = null
          } else {
            _tmpBaseSaturatedFatG = _stmt.getDouble(_columnIndexOfBaseSaturatedFatG)
          }
          val _tmpBasePolyFatG: Double?
          if (_stmt.isNull(_columnIndexOfBasePolyFatG)) {
            _tmpBasePolyFatG = null
          } else {
            _tmpBasePolyFatG = _stmt.getDouble(_columnIndexOfBasePolyFatG)
          }
          val _tmpBaseMonoFatG: Double?
          if (_stmt.isNull(_columnIndexOfBaseMonoFatG)) {
            _tmpBaseMonoFatG = null
          } else {
            _tmpBaseMonoFatG = _stmt.getDouble(_columnIndexOfBaseMonoFatG)
          }
          val _tmpBaseTransFatG: Double?
          if (_stmt.isNull(_columnIndexOfBaseTransFatG)) {
            _tmpBaseTransFatG = null
          } else {
            _tmpBaseTransFatG = _stmt.getDouble(_columnIndexOfBaseTransFatG)
          }
          val _tmpBaseCholesterolMg: Double?
          if (_stmt.isNull(_columnIndexOfBaseCholesterolMg)) {
            _tmpBaseCholesterolMg = null
          } else {
            _tmpBaseCholesterolMg = _stmt.getDouble(_columnIndexOfBaseCholesterolMg)
          }
          val _tmpNutrientPresenceFlags: String
          _tmpNutrientPresenceFlags = _stmt.getText(_columnIndexOfNutrientPresenceFlags)
          _item_1 = RecipeIngredientEntity(_tmpId,_tmpRecipeId,_tmpFoodItemId,_tmpPosition,_tmpIngredientName,_tmpServingLabel,_tmpServings,_tmpBaseCalories,_tmpBaseProteinG,_tmpBaseCarbsG,_tmpBaseFatG,_tmpBaseFiberG,_tmpBaseSugarG,_tmpBaseSodiumMg,_tmpBaseSaturatedFatG,_tmpBasePolyFatG,_tmpBaseMonoFatG,_tmpBaseTransFatG,_tmpBaseCholesterolMg,_tmpNutrientPresenceFlags)
          _tmpRelation.add(_item_1)
        }
      }
    } finally {
      _stmt.close()
    }
  }

  public companion object {
    public fun getRequiredConverters(): List<KClass<*>> = emptyList()
  }
}
