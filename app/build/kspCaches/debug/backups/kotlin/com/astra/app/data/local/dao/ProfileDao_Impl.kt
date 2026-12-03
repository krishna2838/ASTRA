package com.astra.app.`data`.local.dao

import androidx.room.EntityInsertAdapter
import androidx.room.RoomDatabase
import androidx.room.coroutines.createFlow
import androidx.room.util.getColumnIndexOrThrow
import androidx.room.util.performSuspending
import androidx.sqlite.SQLiteStatement
import com.astra.app.`data`.local.Converters
import com.astra.app.`data`.local.entity.UserProfileEntity
import com.astra.app.`data`.model.ActivityLevel
import com.astra.app.`data`.model.FitnessGoal
import com.astra.app.`data`.model.Gender
import com.astra.app.`data`.model.ThemeMode
import javax.`annotation`.processing.Generated
import kotlin.Boolean
import kotlin.Double
import kotlin.Int
import kotlin.Long
import kotlin.String
import kotlin.Suppress
import kotlin.Unit
import kotlin.collections.List
import kotlin.reflect.KClass
import kotlinx.coroutines.flow.Flow

@Generated(value = ["androidx.room.RoomProcessor"])
@Suppress(names = ["UNCHECKED_CAST", "DEPRECATION", "REDUNDANT_PROJECTION", "REMOVAL"])
public class ProfileDao_Impl(
  __db: RoomDatabase,
) : ProfileDao {
  private val __db: RoomDatabase

  private val __insertAdapterOfUserProfileEntity: EntityInsertAdapter<UserProfileEntity>

  private val __converters: Converters = Converters()
  init {
    this.__db = __db
    this.__insertAdapterOfUserProfileEntity = object : EntityInsertAdapter<UserProfileEntity>() {
      protected override fun createQuery(): String = "INSERT OR REPLACE INTO `user_profile` (`id`,`name`,`age`,`gender`,`heightCm`,`currentWeightKg`,`targetWeightKg`,`bodyFatPercent`,`activityLevel`,`goal`,`themeMode`,`hydrationRemindersEnabled`,`sleepTargetHours`,`windDownRemindersEnabled`,`windDownHour`,`windDownMinute`,`updatedAt`) VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: UserProfileEntity) {
        statement.bindLong(1, entity.id.toLong())
        statement.bindText(2, entity.name)
        statement.bindLong(3, entity.age.toLong())
        val _tmp: String = __converters.fromGender(entity.gender)
        statement.bindText(4, _tmp)
        statement.bindDouble(5, entity.heightCm)
        statement.bindDouble(6, entity.currentWeightKg)
        statement.bindDouble(7, entity.targetWeightKg)
        val _tmpBodyFatPercent: Double? = entity.bodyFatPercent
        if (_tmpBodyFatPercent == null) {
          statement.bindNull(8)
        } else {
          statement.bindDouble(8, _tmpBodyFatPercent)
        }
        val _tmp_1: String = __converters.fromActivityLevel(entity.activityLevel)
        statement.bindText(9, _tmp_1)
        val _tmp_2: String = __converters.fromFitnessGoal(entity.goal)
        statement.bindText(10, _tmp_2)
        val _tmp_3: String = __converters.fromThemeMode(entity.themeMode)
        statement.bindText(11, _tmp_3)
        val _tmp_4: Int = if (entity.hydrationRemindersEnabled) 1 else 0
        statement.bindLong(12, _tmp_4.toLong())
        statement.bindDouble(13, entity.sleepTargetHours)
        val _tmp_5: Int = if (entity.windDownRemindersEnabled) 1 else 0
        statement.bindLong(14, _tmp_5.toLong())
        statement.bindLong(15, entity.windDownHour.toLong())
        statement.bindLong(16, entity.windDownMinute.toLong())
        statement.bindLong(17, entity.updatedAt)
      }
    }
  }

  public override suspend fun upsertProfile(profile: UserProfileEntity): Unit = performSuspending(__db, false, true) { _connection ->
    __insertAdapterOfUserProfileEntity.insert(_connection, profile)
  }

  public override fun observeProfile(): Flow<UserProfileEntity?> {
    val _sql: String = "SELECT * FROM user_profile WHERE id = 1"
    return createFlow(__db, false, arrayOf("user_profile")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfName: Int = getColumnIndexOrThrow(_stmt, "name")
        val _columnIndexOfAge: Int = getColumnIndexOrThrow(_stmt, "age")
        val _columnIndexOfGender: Int = getColumnIndexOrThrow(_stmt, "gender")
        val _columnIndexOfHeightCm: Int = getColumnIndexOrThrow(_stmt, "heightCm")
        val _columnIndexOfCurrentWeightKg: Int = getColumnIndexOrThrow(_stmt, "currentWeightKg")
        val _columnIndexOfTargetWeightKg: Int = getColumnIndexOrThrow(_stmt, "targetWeightKg")
        val _columnIndexOfBodyFatPercent: Int = getColumnIndexOrThrow(_stmt, "bodyFatPercent")
        val _columnIndexOfActivityLevel: Int = getColumnIndexOrThrow(_stmt, "activityLevel")
        val _columnIndexOfGoal: Int = getColumnIndexOrThrow(_stmt, "goal")
        val _columnIndexOfThemeMode: Int = getColumnIndexOrThrow(_stmt, "themeMode")
        val _columnIndexOfHydrationRemindersEnabled: Int = getColumnIndexOrThrow(_stmt, "hydrationRemindersEnabled")
        val _columnIndexOfSleepTargetHours: Int = getColumnIndexOrThrow(_stmt, "sleepTargetHours")
        val _columnIndexOfWindDownRemindersEnabled: Int = getColumnIndexOrThrow(_stmt, "windDownRemindersEnabled")
        val _columnIndexOfWindDownHour: Int = getColumnIndexOrThrow(_stmt, "windDownHour")
        val _columnIndexOfWindDownMinute: Int = getColumnIndexOrThrow(_stmt, "windDownMinute")
        val _columnIndexOfUpdatedAt: Int = getColumnIndexOrThrow(_stmt, "updatedAt")
        val _result: UserProfileEntity?
        if (_stmt.step()) {
          val _tmpId: Int
          _tmpId = _stmt.getLong(_columnIndexOfId).toInt()
          val _tmpName: String
          _tmpName = _stmt.getText(_columnIndexOfName)
          val _tmpAge: Int
          _tmpAge = _stmt.getLong(_columnIndexOfAge).toInt()
          val _tmpGender: Gender
          val _tmp: String
          _tmp = _stmt.getText(_columnIndexOfGender)
          _tmpGender = __converters.toGender(_tmp)
          val _tmpHeightCm: Double
          _tmpHeightCm = _stmt.getDouble(_columnIndexOfHeightCm)
          val _tmpCurrentWeightKg: Double
          _tmpCurrentWeightKg = _stmt.getDouble(_columnIndexOfCurrentWeightKg)
          val _tmpTargetWeightKg: Double
          _tmpTargetWeightKg = _stmt.getDouble(_columnIndexOfTargetWeightKg)
          val _tmpBodyFatPercent: Double?
          if (_stmt.isNull(_columnIndexOfBodyFatPercent)) {
            _tmpBodyFatPercent = null
          } else {
            _tmpBodyFatPercent = _stmt.getDouble(_columnIndexOfBodyFatPercent)
          }
          val _tmpActivityLevel: ActivityLevel
          val _tmp_1: String
          _tmp_1 = _stmt.getText(_columnIndexOfActivityLevel)
          _tmpActivityLevel = __converters.toActivityLevel(_tmp_1)
          val _tmpGoal: FitnessGoal
          val _tmp_2: String
          _tmp_2 = _stmt.getText(_columnIndexOfGoal)
          _tmpGoal = __converters.toFitnessGoal(_tmp_2)
          val _tmpThemeMode: ThemeMode
          val _tmp_3: String
          _tmp_3 = _stmt.getText(_columnIndexOfThemeMode)
          _tmpThemeMode = __converters.toThemeMode(_tmp_3)
          val _tmpHydrationRemindersEnabled: Boolean
          val _tmp_4: Int
          _tmp_4 = _stmt.getLong(_columnIndexOfHydrationRemindersEnabled).toInt()
          _tmpHydrationRemindersEnabled = _tmp_4 != 0
          val _tmpSleepTargetHours: Double
          _tmpSleepTargetHours = _stmt.getDouble(_columnIndexOfSleepTargetHours)
          val _tmpWindDownRemindersEnabled: Boolean
          val _tmp_5: Int
          _tmp_5 = _stmt.getLong(_columnIndexOfWindDownRemindersEnabled).toInt()
          _tmpWindDownRemindersEnabled = _tmp_5 != 0
          val _tmpWindDownHour: Int
          _tmpWindDownHour = _stmt.getLong(_columnIndexOfWindDownHour).toInt()
          val _tmpWindDownMinute: Int
          _tmpWindDownMinute = _stmt.getLong(_columnIndexOfWindDownMinute).toInt()
          val _tmpUpdatedAt: Long
          _tmpUpdatedAt = _stmt.getLong(_columnIndexOfUpdatedAt)
          _result = UserProfileEntity(_tmpId,_tmpName,_tmpAge,_tmpGender,_tmpHeightCm,_tmpCurrentWeightKg,_tmpTargetWeightKg,_tmpBodyFatPercent,_tmpActivityLevel,_tmpGoal,_tmpThemeMode,_tmpHydrationRemindersEnabled,_tmpSleepTargetHours,_tmpWindDownRemindersEnabled,_tmpWindDownHour,_tmpWindDownMinute,_tmpUpdatedAt)
        } else {
          _result = null
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun getProfileOnce(): UserProfileEntity? {
    val _sql: String = "SELECT * FROM user_profile WHERE id = 1"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfName: Int = getColumnIndexOrThrow(_stmt, "name")
        val _columnIndexOfAge: Int = getColumnIndexOrThrow(_stmt, "age")
        val _columnIndexOfGender: Int = getColumnIndexOrThrow(_stmt, "gender")
        val _columnIndexOfHeightCm: Int = getColumnIndexOrThrow(_stmt, "heightCm")
        val _columnIndexOfCurrentWeightKg: Int = getColumnIndexOrThrow(_stmt, "currentWeightKg")
        val _columnIndexOfTargetWeightKg: Int = getColumnIndexOrThrow(_stmt, "targetWeightKg")
        val _columnIndexOfBodyFatPercent: Int = getColumnIndexOrThrow(_stmt, "bodyFatPercent")
        val _columnIndexOfActivityLevel: Int = getColumnIndexOrThrow(_stmt, "activityLevel")
        val _columnIndexOfGoal: Int = getColumnIndexOrThrow(_stmt, "goal")
        val _columnIndexOfThemeMode: Int = getColumnIndexOrThrow(_stmt, "themeMode")
        val _columnIndexOfHydrationRemindersEnabled: Int = getColumnIndexOrThrow(_stmt, "hydrationRemindersEnabled")
        val _columnIndexOfSleepTargetHours: Int = getColumnIndexOrThrow(_stmt, "sleepTargetHours")
        val _columnIndexOfWindDownRemindersEnabled: Int = getColumnIndexOrThrow(_stmt, "windDownRemindersEnabled")
        val _columnIndexOfWindDownHour: Int = getColumnIndexOrThrow(_stmt, "windDownHour")
        val _columnIndexOfWindDownMinute: Int = getColumnIndexOrThrow(_stmt, "windDownMinute")
        val _columnIndexOfUpdatedAt: Int = getColumnIndexOrThrow(_stmt, "updatedAt")
        val _result: UserProfileEntity?
        if (_stmt.step()) {
          val _tmpId: Int
          _tmpId = _stmt.getLong(_columnIndexOfId).toInt()
          val _tmpName: String
          _tmpName = _stmt.getText(_columnIndexOfName)
          val _tmpAge: Int
          _tmpAge = _stmt.getLong(_columnIndexOfAge).toInt()
          val _tmpGender: Gender
          val _tmp: String
          _tmp = _stmt.getText(_columnIndexOfGender)
          _tmpGender = __converters.toGender(_tmp)
          val _tmpHeightCm: Double
          _tmpHeightCm = _stmt.getDouble(_columnIndexOfHeightCm)
          val _tmpCurrentWeightKg: Double
          _tmpCurrentWeightKg = _stmt.getDouble(_columnIndexOfCurrentWeightKg)
          val _tmpTargetWeightKg: Double
          _tmpTargetWeightKg = _stmt.getDouble(_columnIndexOfTargetWeightKg)
          val _tmpBodyFatPercent: Double?
          if (_stmt.isNull(_columnIndexOfBodyFatPercent)) {
            _tmpBodyFatPercent = null
          } else {
            _tmpBodyFatPercent = _stmt.getDouble(_columnIndexOfBodyFatPercent)
          }
          val _tmpActivityLevel: ActivityLevel
          val _tmp_1: String
          _tmp_1 = _stmt.getText(_columnIndexOfActivityLevel)
          _tmpActivityLevel = __converters.toActivityLevel(_tmp_1)
          val _tmpGoal: FitnessGoal
          val _tmp_2: String
          _tmp_2 = _stmt.getText(_columnIndexOfGoal)
          _tmpGoal = __converters.toFitnessGoal(_tmp_2)
          val _tmpThemeMode: ThemeMode
          val _tmp_3: String
          _tmp_3 = _stmt.getText(_columnIndexOfThemeMode)
          _tmpThemeMode = __converters.toThemeMode(_tmp_3)
          val _tmpHydrationRemindersEnabled: Boolean
          val _tmp_4: Int
          _tmp_4 = _stmt.getLong(_columnIndexOfHydrationRemindersEnabled).toInt()
          _tmpHydrationRemindersEnabled = _tmp_4 != 0
          val _tmpSleepTargetHours: Double
          _tmpSleepTargetHours = _stmt.getDouble(_columnIndexOfSleepTargetHours)
          val _tmpWindDownRemindersEnabled: Boolean
          val _tmp_5: Int
          _tmp_5 = _stmt.getLong(_columnIndexOfWindDownRemindersEnabled).toInt()
          _tmpWindDownRemindersEnabled = _tmp_5 != 0
          val _tmpWindDownHour: Int
          _tmpWindDownHour = _stmt.getLong(_columnIndexOfWindDownHour).toInt()
          val _tmpWindDownMinute: Int
          _tmpWindDownMinute = _stmt.getLong(_columnIndexOfWindDownMinute).toInt()
          val _tmpUpdatedAt: Long
          _tmpUpdatedAt = _stmt.getLong(_columnIndexOfUpdatedAt)
          _result = UserProfileEntity(_tmpId,_tmpName,_tmpAge,_tmpGender,_tmpHeightCm,_tmpCurrentWeightKg,_tmpTargetWeightKg,_tmpBodyFatPercent,_tmpActivityLevel,_tmpGoal,_tmpThemeMode,_tmpHydrationRemindersEnabled,_tmpSleepTargetHours,_tmpWindDownRemindersEnabled,_tmpWindDownHour,_tmpWindDownMinute,_tmpUpdatedAt)
        } else {
          _result = null
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun clearAll() {
    val _sql: String = "DELETE FROM user_profile"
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
