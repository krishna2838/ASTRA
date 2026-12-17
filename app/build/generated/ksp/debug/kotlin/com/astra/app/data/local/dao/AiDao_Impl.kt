package com.astra.app.`data`.local.dao

import androidx.room.EntityInsertAdapter
import androidx.room.RoomDatabase
import androidx.room.coroutines.createFlow
import androidx.room.util.getColumnIndexOrThrow
import androidx.room.util.performSuspending
import androidx.sqlite.SQLiteStatement
import com.astra.app.`data`.local.entity.AiMessageEntity
import javax.`annotation`.processing.Generated
import kotlin.Int
import kotlin.Long
import kotlin.String
import kotlin.Suppress
import kotlin.collections.List
import kotlin.collections.MutableList
import kotlin.collections.mutableListOf
import kotlin.reflect.KClass
import kotlinx.coroutines.flow.Flow

@Generated(value = ["androidx.room.RoomProcessor"])
@Suppress(names = ["UNCHECKED_CAST", "DEPRECATION", "REDUNDANT_PROJECTION", "REMOVAL"])
public class AiDao_Impl(
  __db: RoomDatabase,
) : AiDao {
  private val __db: RoomDatabase

  private val __insertAdapterOfAiMessageEntity: EntityInsertAdapter<AiMessageEntity>
  init {
    this.__db = __db
    this.__insertAdapterOfAiMessageEntity = object : EntityInsertAdapter<AiMessageEntity>() {
      protected override fun createQuery(): String = "INSERT OR REPLACE INTO `ai_messages` (`id`,`role`,`content`,`sourceLabel`,`createdAt`) VALUES (nullif(?, 0),?,?,?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: AiMessageEntity) {
        statement.bindLong(1, entity.id)
        statement.bindText(2, entity.role)
        statement.bindText(3, entity.content)
        statement.bindText(4, entity.sourceLabel)
        statement.bindLong(5, entity.createdAt)
      }
    }
  }

  public override suspend fun insertMessage(message: AiMessageEntity): Long = performSuspending(__db, false, true) { _connection ->
    val _result: Long = __insertAdapterOfAiMessageEntity.insertAndReturnId(_connection, message)
    _result
  }

  public override fun observeMessages(): Flow<List<AiMessageEntity>> {
    val _sql: String = "SELECT * FROM ai_messages ORDER BY createdAt ASC, id ASC"
    return createFlow(__db, false, arrayOf("ai_messages")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfRole: Int = getColumnIndexOrThrow(_stmt, "role")
        val _columnIndexOfContent: Int = getColumnIndexOrThrow(_stmt, "content")
        val _columnIndexOfSourceLabel: Int = getColumnIndexOrThrow(_stmt, "sourceLabel")
        val _columnIndexOfCreatedAt: Int = getColumnIndexOrThrow(_stmt, "createdAt")
        val _result: MutableList<AiMessageEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: AiMessageEntity
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpRole: String
          _tmpRole = _stmt.getText(_columnIndexOfRole)
          val _tmpContent: String
          _tmpContent = _stmt.getText(_columnIndexOfContent)
          val _tmpSourceLabel: String
          _tmpSourceLabel = _stmt.getText(_columnIndexOfSourceLabel)
          val _tmpCreatedAt: Long
          _tmpCreatedAt = _stmt.getLong(_columnIndexOfCreatedAt)
          _item = AiMessageEntity(_tmpId,_tmpRole,_tmpContent,_tmpSourceLabel,_tmpCreatedAt)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun getAllMessagesOnce(): List<AiMessageEntity> {
    val _sql: String = "SELECT * FROM ai_messages ORDER BY createdAt ASC, id ASC"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfRole: Int = getColumnIndexOrThrow(_stmt, "role")
        val _columnIndexOfContent: Int = getColumnIndexOrThrow(_stmt, "content")
        val _columnIndexOfSourceLabel: Int = getColumnIndexOrThrow(_stmt, "sourceLabel")
        val _columnIndexOfCreatedAt: Int = getColumnIndexOrThrow(_stmt, "createdAt")
        val _result: MutableList<AiMessageEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: AiMessageEntity
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpRole: String
          _tmpRole = _stmt.getText(_columnIndexOfRole)
          val _tmpContent: String
          _tmpContent = _stmt.getText(_columnIndexOfContent)
          val _tmpSourceLabel: String
          _tmpSourceLabel = _stmt.getText(_columnIndexOfSourceLabel)
          val _tmpCreatedAt: Long
          _tmpCreatedAt = _stmt.getLong(_columnIndexOfCreatedAt)
          _item = AiMessageEntity(_tmpId,_tmpRole,_tmpContent,_tmpSourceLabel,_tmpCreatedAt)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun clearMessages() {
    val _sql: String = "DELETE FROM ai_messages"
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
