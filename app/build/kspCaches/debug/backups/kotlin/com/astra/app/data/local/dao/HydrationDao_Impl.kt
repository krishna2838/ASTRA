package com.astra.app.`data`.local.dao

import androidx.room.EntityDeleteOrUpdateAdapter
import androidx.room.EntityInsertAdapter
import androidx.room.RoomDatabase
import androidx.room.coroutines.createFlow
import androidx.room.util.getColumnIndexOrThrow
import androidx.room.util.performSuspending
import androidx.sqlite.SQLiteStatement
import com.astra.app.`data`.local.entity.WaterLogEntity
import javax.`annotation`.processing.Generated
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
public class HydrationDao_Impl(
  __db: RoomDatabase,
) : HydrationDao {
  private val __db: RoomDatabase

  private val __insertAdapterOfWaterLogEntity: EntityInsertAdapter<WaterLogEntity>

  private val __deleteAdapterOfWaterLogEntity: EntityDeleteOrUpdateAdapter<WaterLogEntity>
  init {
    this.__db = __db
    this.__insertAdapterOfWaterLogEntity = object : EntityInsertAdapter<WaterLogEntity>() {
      protected override fun createQuery(): String = "INSERT OR REPLACE INTO `water_logs` (`id`,`dateEpochDay`,`amountMl`,`label`,`loggedAt`) VALUES (nullif(?, 0),?,?,?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: WaterLogEntity) {
        statement.bindLong(1, entity.id)
        statement.bindLong(2, entity.dateEpochDay)
        statement.bindLong(3, entity.amountMl.toLong())
        statement.bindText(4, entity.label)
        statement.bindLong(5, entity.loggedAt)
      }
    }
    this.__deleteAdapterOfWaterLogEntity = object : EntityDeleteOrUpdateAdapter<WaterLogEntity>() {
      protected override fun createQuery(): String = "DELETE FROM `water_logs` WHERE `id` = ?"

      protected override fun bind(statement: SQLiteStatement, entity: WaterLogEntity) {
        statement.bindLong(1, entity.id)
      }
    }
  }

  public override suspend fun insertWaterLog(log: WaterLogEntity): Long = performSuspending(__db, false, true) { _connection ->
    val _result: Long = __insertAdapterOfWaterLogEntity.insertAndReturnId(_connection, log)
    _result
  }

  public override suspend fun deleteWaterLog(log: WaterLogEntity): Unit = performSuspending(__db, false, true) { _connection ->
    __deleteAdapterOfWaterLogEntity.handle(_connection, log)
  }

  public override fun observeWaterLogsForDay(epochDay: Long): Flow<List<WaterLogEntity>> {
    val _sql: String = "SELECT * FROM water_logs WHERE dateEpochDay = ? ORDER BY loggedAt DESC"
    return createFlow(__db, false, arrayOf("water_logs")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, epochDay)
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfDateEpochDay: Int = getColumnIndexOrThrow(_stmt, "dateEpochDay")
        val _columnIndexOfAmountMl: Int = getColumnIndexOrThrow(_stmt, "amountMl")
        val _columnIndexOfLabel: Int = getColumnIndexOrThrow(_stmt, "label")
        val _columnIndexOfLoggedAt: Int = getColumnIndexOrThrow(_stmt, "loggedAt")
        val _result: MutableList<WaterLogEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: WaterLogEntity
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpDateEpochDay: Long
          _tmpDateEpochDay = _stmt.getLong(_columnIndexOfDateEpochDay)
          val _tmpAmountMl: Int
          _tmpAmountMl = _stmt.getLong(_columnIndexOfAmountMl).toInt()
          val _tmpLabel: String
          _tmpLabel = _stmt.getText(_columnIndexOfLabel)
          val _tmpLoggedAt: Long
          _tmpLoggedAt = _stmt.getLong(_columnIndexOfLoggedAt)
          _item = WaterLogEntity(_tmpId,_tmpDateEpochDay,_tmpAmountMl,_tmpLabel,_tmpLoggedAt)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override fun observeAllWaterLogs(): Flow<List<WaterLogEntity>> {
    val _sql: String = "SELECT * FROM water_logs ORDER BY dateEpochDay DESC"
    return createFlow(__db, false, arrayOf("water_logs")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfDateEpochDay: Int = getColumnIndexOrThrow(_stmt, "dateEpochDay")
        val _columnIndexOfAmountMl: Int = getColumnIndexOrThrow(_stmt, "amountMl")
        val _columnIndexOfLabel: Int = getColumnIndexOrThrow(_stmt, "label")
        val _columnIndexOfLoggedAt: Int = getColumnIndexOrThrow(_stmt, "loggedAt")
        val _result: MutableList<WaterLogEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: WaterLogEntity
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpDateEpochDay: Long
          _tmpDateEpochDay = _stmt.getLong(_columnIndexOfDateEpochDay)
          val _tmpAmountMl: Int
          _tmpAmountMl = _stmt.getLong(_columnIndexOfAmountMl).toInt()
          val _tmpLabel: String
          _tmpLabel = _stmt.getText(_columnIndexOfLabel)
          val _tmpLoggedAt: Long
          _tmpLoggedAt = _stmt.getLong(_columnIndexOfLoggedAt)
          _item = WaterLogEntity(_tmpId,_tmpDateEpochDay,_tmpAmountMl,_tmpLabel,_tmpLoggedAt)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun getAllWaterLogsOnce(): List<WaterLogEntity> {
    val _sql: String = "SELECT * FROM water_logs ORDER BY dateEpochDay DESC, loggedAt DESC"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfDateEpochDay: Int = getColumnIndexOrThrow(_stmt, "dateEpochDay")
        val _columnIndexOfAmountMl: Int = getColumnIndexOrThrow(_stmt, "amountMl")
        val _columnIndexOfLabel: Int = getColumnIndexOrThrow(_stmt, "label")
        val _columnIndexOfLoggedAt: Int = getColumnIndexOrThrow(_stmt, "loggedAt")
        val _result: MutableList<WaterLogEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: WaterLogEntity
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpDateEpochDay: Long
          _tmpDateEpochDay = _stmt.getLong(_columnIndexOfDateEpochDay)
          val _tmpAmountMl: Int
          _tmpAmountMl = _stmt.getLong(_columnIndexOfAmountMl).toInt()
          val _tmpLabel: String
          _tmpLabel = _stmt.getText(_columnIndexOfLabel)
          val _tmpLoggedAt: Long
          _tmpLoggedAt = _stmt.getLong(_columnIndexOfLoggedAt)
          _item = WaterLogEntity(_tmpId,_tmpDateEpochDay,_tmpAmountMl,_tmpLabel,_tmpLoggedAt)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun clearAll() {
    val _sql: String = "DELETE FROM water_logs"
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
