package com.astra.app.`data`.local.dao

import androidx.room.EntityDeleteOrUpdateAdapter
import androidx.room.EntityInsertAdapter
import androidx.room.RoomDatabase
import androidx.room.coroutines.createFlow
import androidx.room.util.getColumnIndexOrThrow
import androidx.room.util.performSuspending
import androidx.sqlite.SQLiteStatement
import com.astra.app.`data`.local.entity.WeightLogEntity
import javax.`annotation`.processing.Generated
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
public class WeightDao_Impl(
  __db: RoomDatabase,
) : WeightDao {
  private val __db: RoomDatabase

  private val __insertAdapterOfWeightLogEntity: EntityInsertAdapter<WeightLogEntity>

  private val __deleteAdapterOfWeightLogEntity: EntityDeleteOrUpdateAdapter<WeightLogEntity>

  private val __updateAdapterOfWeightLogEntity: EntityDeleteOrUpdateAdapter<WeightLogEntity>
  init {
    this.__db = __db
    this.__insertAdapterOfWeightLogEntity = object : EntityInsertAdapter<WeightLogEntity>() {
      protected override fun createQuery(): String = "INSERT OR REPLACE INTO `weight_logs` (`id`,`dateEpochDay`,`weightKg`,`note`,`photoPath`,`loggedAt`) VALUES (nullif(?, 0),?,?,?,?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: WeightLogEntity) {
        statement.bindLong(1, entity.id)
        statement.bindLong(2, entity.dateEpochDay)
        statement.bindDouble(3, entity.weightKg)
        statement.bindText(4, entity.note)
        statement.bindText(5, entity.photoPath)
        statement.bindLong(6, entity.loggedAt)
      }
    }
    this.__deleteAdapterOfWeightLogEntity = object : EntityDeleteOrUpdateAdapter<WeightLogEntity>() {
      protected override fun createQuery(): String = "DELETE FROM `weight_logs` WHERE `id` = ?"

      protected override fun bind(statement: SQLiteStatement, entity: WeightLogEntity) {
        statement.bindLong(1, entity.id)
      }
    }
    this.__updateAdapterOfWeightLogEntity = object : EntityDeleteOrUpdateAdapter<WeightLogEntity>() {
      protected override fun createQuery(): String = "UPDATE OR ABORT `weight_logs` SET `id` = ?,`dateEpochDay` = ?,`weightKg` = ?,`note` = ?,`photoPath` = ?,`loggedAt` = ? WHERE `id` = ?"

      protected override fun bind(statement: SQLiteStatement, entity: WeightLogEntity) {
        statement.bindLong(1, entity.id)
        statement.bindLong(2, entity.dateEpochDay)
        statement.bindDouble(3, entity.weightKg)
        statement.bindText(4, entity.note)
        statement.bindText(5, entity.photoPath)
        statement.bindLong(6, entity.loggedAt)
        statement.bindLong(7, entity.id)
      }
    }
  }

  public override suspend fun insertWeight(log: WeightLogEntity): Long = performSuspending(__db, false, true) { _connection ->
    val _result: Long = __insertAdapterOfWeightLogEntity.insertAndReturnId(_connection, log)
    _result
  }

  public override suspend fun deleteWeight(log: WeightLogEntity): Unit = performSuspending(__db, false, true) { _connection ->
    __deleteAdapterOfWeightLogEntity.handle(_connection, log)
  }

  public override suspend fun updateWeight(log: WeightLogEntity): Unit = performSuspending(__db, false, true) { _connection ->
    __updateAdapterOfWeightLogEntity.handle(_connection, log)
  }

  public override fun observeAllWeights(): Flow<List<WeightLogEntity>> {
    val _sql: String = "SELECT * FROM weight_logs ORDER BY dateEpochDay ASC, loggedAt ASC"
    return createFlow(__db, false, arrayOf("weight_logs")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfDateEpochDay: Int = getColumnIndexOrThrow(_stmt, "dateEpochDay")
        val _columnIndexOfWeightKg: Int = getColumnIndexOrThrow(_stmt, "weightKg")
        val _columnIndexOfNote: Int = getColumnIndexOrThrow(_stmt, "note")
        val _columnIndexOfPhotoPath: Int = getColumnIndexOrThrow(_stmt, "photoPath")
        val _columnIndexOfLoggedAt: Int = getColumnIndexOrThrow(_stmt, "loggedAt")
        val _result: MutableList<WeightLogEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: WeightLogEntity
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpDateEpochDay: Long
          _tmpDateEpochDay = _stmt.getLong(_columnIndexOfDateEpochDay)
          val _tmpWeightKg: Double
          _tmpWeightKg = _stmt.getDouble(_columnIndexOfWeightKg)
          val _tmpNote: String
          _tmpNote = _stmt.getText(_columnIndexOfNote)
          val _tmpPhotoPath: String
          _tmpPhotoPath = _stmt.getText(_columnIndexOfPhotoPath)
          val _tmpLoggedAt: Long
          _tmpLoggedAt = _stmt.getLong(_columnIndexOfLoggedAt)
          _item = WeightLogEntity(_tmpId,_tmpDateEpochDay,_tmpWeightKg,_tmpNote,_tmpPhotoPath,_tmpLoggedAt)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun getAllOnce(): List<WeightLogEntity> {
    val _sql: String = "SELECT * FROM weight_logs ORDER BY dateEpochDay ASC, loggedAt ASC"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfDateEpochDay: Int = getColumnIndexOrThrow(_stmt, "dateEpochDay")
        val _columnIndexOfWeightKg: Int = getColumnIndexOrThrow(_stmt, "weightKg")
        val _columnIndexOfNote: Int = getColumnIndexOrThrow(_stmt, "note")
        val _columnIndexOfPhotoPath: Int = getColumnIndexOrThrow(_stmt, "photoPath")
        val _columnIndexOfLoggedAt: Int = getColumnIndexOrThrow(_stmt, "loggedAt")
        val _result: MutableList<WeightLogEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: WeightLogEntity
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpDateEpochDay: Long
          _tmpDateEpochDay = _stmt.getLong(_columnIndexOfDateEpochDay)
          val _tmpWeightKg: Double
          _tmpWeightKg = _stmt.getDouble(_columnIndexOfWeightKg)
          val _tmpNote: String
          _tmpNote = _stmt.getText(_columnIndexOfNote)
          val _tmpPhotoPath: String
          _tmpPhotoPath = _stmt.getText(_columnIndexOfPhotoPath)
          val _tmpLoggedAt: Long
          _tmpLoggedAt = _stmt.getLong(_columnIndexOfLoggedAt)
          _item = WeightLogEntity(_tmpId,_tmpDateEpochDay,_tmpWeightKg,_tmpNote,_tmpPhotoPath,_tmpLoggedAt)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun clearAll() {
    val _sql: String = "DELETE FROM weight_logs"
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
