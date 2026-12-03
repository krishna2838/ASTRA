package com.astra.app.`data`.local.dao

import androidx.room.EntityDeleteOrUpdateAdapter
import androidx.room.EntityInsertAdapter
import androidx.room.RoomDatabase
import androidx.room.coroutines.createFlow
import androidx.room.util.getColumnIndexOrThrow
import androidx.room.util.performSuspending
import androidx.sqlite.SQLiteStatement
import com.astra.app.`data`.local.Converters
import com.astra.app.`data`.local.entity.FoodItemEntity
import com.astra.app.`data`.local.entity.FoodLogEntity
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

  private val __deleteAdapterOfFoodItemEntity: EntityDeleteOrUpdateAdapter<FoodItemEntity>

  private val __deleteAdapterOfFoodLogEntity: EntityDeleteOrUpdateAdapter<FoodLogEntity>
  init {
    this.__db = __db
    this.__insertAdapterOfFoodItemEntity = object : EntityInsertAdapter<FoodItemEntity>() {
      protected override fun createQuery(): String = "INSERT OR REPLACE INTO `food_items` (`id`,`name`,`category`,`servingLabel`,`servingGrams`,`calories`,`proteinG`,`carbsG`,`fatG`,`fiberG`,`sugarG`,`sodiumMg`,`isIndianFood`,`isCustomRecipe`,`ingredientsNote`,`barcode`,`source`,`imageUrl`,`localPhotoPath`) VALUES (nullif(?, 0),?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)"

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
      }
    }
    this.__insertAdapterOfFoodLogEntity = object : EntityInsertAdapter<FoodLogEntity>() {
      protected override fun createQuery(): String = "INSERT OR REPLACE INTO `food_logs` (`id`,`dateEpochDay`,`mealType`,`foodItemId`,`foodName`,`servingLabel`,`servings`,`calories`,`proteinG`,`carbsG`,`fatG`,`fiberG`,`sugarG`,`sodiumMg`,`imageUrl`,`localPhotoPath`,`loggedAt`) VALUES (nullif(?, 0),?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)"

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

  public override suspend fun deleteFoodItem(item: FoodItemEntity): Unit = performSuspending(__db, false, true) { _connection ->
    __deleteAdapterOfFoodItemEntity.handle(_connection, item)
  }

  public override suspend fun deleteFoodLog(log: FoodLogEntity): Unit = performSuspending(__db, false, true) { _connection ->
    __deleteAdapterOfFoodLogEntity.handle(_connection, log)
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
          _item = FoodItemEntity(_tmpId,_tmpName,_tmpCategory,_tmpServingLabel,_tmpServingGrams,_tmpCalories,_tmpProteinG,_tmpCarbsG,_tmpFatG,_tmpFiberG,_tmpSugarG,_tmpSodiumMg,_tmpIsIndianFood,_tmpIsCustomRecipe,_tmpIngredientsNote,_tmpBarcode,_tmpSource,_tmpImageUrl,_tmpLocalPhotoPath)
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
          _item = FoodLogEntity(_tmpId,_tmpDateEpochDay,_tmpMealType,_tmpFoodItemId,_tmpFoodName,_tmpServingLabel,_tmpServings,_tmpCalories,_tmpProteinG,_tmpCarbsG,_tmpFatG,_tmpFiberG,_tmpSugarG,_tmpSodiumMg,_tmpImageUrl,_tmpLocalPhotoPath,_tmpLoggedAt)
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
          _item = FoodLogEntity(_tmpId,_tmpDateEpochDay,_tmpMealType,_tmpFoodItemId,_tmpFoodName,_tmpServingLabel,_tmpServings,_tmpCalories,_tmpProteinG,_tmpCarbsG,_tmpFatG,_tmpFiberG,_tmpSugarG,_tmpSodiumMg,_tmpImageUrl,_tmpLocalPhotoPath,_tmpLoggedAt)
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
          _item = FoodLogEntity(_tmpId,_tmpDateEpochDay,_tmpMealType,_tmpFoodItemId,_tmpFoodName,_tmpServingLabel,_tmpServings,_tmpCalories,_tmpProteinG,_tmpCarbsG,_tmpFatG,_tmpFiberG,_tmpSugarG,_tmpSodiumMg,_tmpImageUrl,_tmpLocalPhotoPath,_tmpLoggedAt)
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
          _item = FoodLogEntity(_tmpId,_tmpDateEpochDay,_tmpMealType,_tmpFoodItemId,_tmpFoodName,_tmpServingLabel,_tmpServings,_tmpCalories,_tmpProteinG,_tmpCarbsG,_tmpFatG,_tmpFiberG,_tmpSugarG,_tmpSodiumMg,_tmpImageUrl,_tmpLocalPhotoPath,_tmpLoggedAt)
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
          _result = FoodItemEntity(_tmpId,_tmpName,_tmpCategory,_tmpServingLabel,_tmpServingGrams,_tmpCalories,_tmpProteinG,_tmpCarbsG,_tmpFatG,_tmpFiberG,_tmpSugarG,_tmpSodiumMg,_tmpIsIndianFood,_tmpIsCustomRecipe,_tmpIngredientsNote,_tmpBarcode,_tmpSource,_tmpImageUrl,_tmpLocalPhotoPath)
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
          _result = FoodItemEntity(_tmpId,_tmpName,_tmpCategory,_tmpServingLabel,_tmpServingGrams,_tmpCalories,_tmpProteinG,_tmpCarbsG,_tmpFatG,_tmpFiberG,_tmpSugarG,_tmpSodiumMg,_tmpIsIndianFood,_tmpIsCustomRecipe,_tmpIngredientsNote,_tmpBarcode,_tmpSource,_tmpImageUrl,_tmpLocalPhotoPath)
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
          _item = FoodItemEntity(_tmpId,_tmpName,_tmpCategory,_tmpServingLabel,_tmpServingGrams,_tmpCalories,_tmpProteinG,_tmpCarbsG,_tmpFatG,_tmpFiberG,_tmpSugarG,_tmpSodiumMg,_tmpIsIndianFood,_tmpIsCustomRecipe,_tmpIngredientsNote,_tmpBarcode,_tmpSource,_tmpImageUrl,_tmpLocalPhotoPath)
          _result.add(_item)
        }
        _result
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
    val _sql: String = "DELETE FROM food_items WHERE isCustomRecipe = 1"
    return performSuspending(__db, false, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        _stmt.step()
      } finally {
        _stmt.close()
      }
    }
  }

  public companion object {
    public fun getRequiredConverters(): List<KClass<*>> = emptyList()
  }
}
