package com.astra.app.`data`.local.dao

import androidx.room.EntityDeleteOrUpdateAdapter
import androidx.room.EntityInsertAdapter
import androidx.room.RoomDatabase
import androidx.room.coroutines.createFlow
import androidx.room.util.getColumnIndexOrThrow
import androidx.room.util.performSuspending
import androidx.sqlite.SQLiteStatement
import com.astra.app.`data`.local.Converters
import com.astra.app.`data`.local.entity.FocusSessionEntity
import com.astra.app.`data`.local.entity.GoalEntity
import com.astra.app.`data`.local.entity.GoalSubTaskEntity
import com.astra.app.`data`.local.entity.QuickNoteEntity
import com.astra.app.`data`.local.entity.TaskEntity
import com.astra.app.`data`.model.GoalCategory
import com.astra.app.`data`.model.TaskPriority
import javax.`annotation`.processing.Generated
import kotlin.Boolean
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
public class ProductivityDao_Impl(
  __db: RoomDatabase,
) : ProductivityDao {
  private val __db: RoomDatabase

  private val __insertAdapterOfTaskEntity: EntityInsertAdapter<TaskEntity>

  private val __converters: Converters = Converters()

  private val __insertAdapterOfGoalEntity: EntityInsertAdapter<GoalEntity>

  private val __insertAdapterOfGoalSubTaskEntity: EntityInsertAdapter<GoalSubTaskEntity>

  private val __insertAdapterOfFocusSessionEntity: EntityInsertAdapter<FocusSessionEntity>

  private val __insertAdapterOfQuickNoteEntity: EntityInsertAdapter<QuickNoteEntity>

  private val __deleteAdapterOfTaskEntity: EntityDeleteOrUpdateAdapter<TaskEntity>

  private val __deleteAdapterOfGoalEntity: EntityDeleteOrUpdateAdapter<GoalEntity>

  private val __deleteAdapterOfGoalSubTaskEntity: EntityDeleteOrUpdateAdapter<GoalSubTaskEntity>

  private val __deleteAdapterOfFocusSessionEntity: EntityDeleteOrUpdateAdapter<FocusSessionEntity>

  private val __deleteAdapterOfQuickNoteEntity: EntityDeleteOrUpdateAdapter<QuickNoteEntity>

  private val __updateAdapterOfTaskEntity: EntityDeleteOrUpdateAdapter<TaskEntity>

  private val __updateAdapterOfGoalSubTaskEntity: EntityDeleteOrUpdateAdapter<GoalSubTaskEntity>

  private val __updateAdapterOfQuickNoteEntity: EntityDeleteOrUpdateAdapter<QuickNoteEntity>
  init {
    this.__db = __db
    this.__insertAdapterOfTaskEntity = object : EntityInsertAdapter<TaskEntity>() {
      protected override fun createQuery(): String = "INSERT OR REPLACE INTO `tasks` (`id`,`title`,`priority`,`dueEpochDay`,`isCompleted`,`completedAt`,`createdAt`) VALUES (nullif(?, 0),?,?,?,?,?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: TaskEntity) {
        statement.bindLong(1, entity.id)
        statement.bindText(2, entity.title)
        val _tmp: String = __converters.fromTaskPriority(entity.priority)
        statement.bindText(3, _tmp)
        val _tmpDueEpochDay: Long? = entity.dueEpochDay
        if (_tmpDueEpochDay == null) {
          statement.bindNull(4)
        } else {
          statement.bindLong(4, _tmpDueEpochDay)
        }
        val _tmp_1: Int = if (entity.isCompleted) 1 else 0
        statement.bindLong(5, _tmp_1.toLong())
        val _tmpCompletedAt: Long? = entity.completedAt
        if (_tmpCompletedAt == null) {
          statement.bindNull(6)
        } else {
          statement.bindLong(6, _tmpCompletedAt)
        }
        statement.bindLong(7, entity.createdAt)
      }
    }
    this.__insertAdapterOfGoalEntity = object : EntityInsertAdapter<GoalEntity>() {
      protected override fun createQuery(): String = "INSERT OR REPLACE INTO `goals` (`id`,`title`,`category`,`targetEpochDay`,`notes`,`createdAt`) VALUES (nullif(?, 0),?,?,?,?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: GoalEntity) {
        statement.bindLong(1, entity.id)
        statement.bindText(2, entity.title)
        val _tmp: String = __converters.fromGoalCategory(entity.category)
        statement.bindText(3, _tmp)
        val _tmpTargetEpochDay: Long? = entity.targetEpochDay
        if (_tmpTargetEpochDay == null) {
          statement.bindNull(4)
        } else {
          statement.bindLong(4, _tmpTargetEpochDay)
        }
        statement.bindText(5, entity.notes)
        statement.bindLong(6, entity.createdAt)
      }
    }
    this.__insertAdapterOfGoalSubTaskEntity = object : EntityInsertAdapter<GoalSubTaskEntity>() {
      protected override fun createQuery(): String = "INSERT OR REPLACE INTO `goal_subtasks` (`id`,`goalId`,`title`,`isCompleted`,`createdAt`) VALUES (nullif(?, 0),?,?,?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: GoalSubTaskEntity) {
        statement.bindLong(1, entity.id)
        statement.bindLong(2, entity.goalId)
        statement.bindText(3, entity.title)
        val _tmp: Int = if (entity.isCompleted) 1 else 0
        statement.bindLong(4, _tmp.toLong())
        statement.bindLong(5, entity.createdAt)
      }
    }
    this.__insertAdapterOfFocusSessionEntity = object : EntityInsertAdapter<FocusSessionEntity>() {
      protected override fun createQuery(): String = "INSERT OR REPLACE INTO `focus_sessions` (`id`,`dateEpochDay`,`label`,`durationMinutes`,`completedAt`) VALUES (nullif(?, 0),?,?,?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: FocusSessionEntity) {
        statement.bindLong(1, entity.id)
        statement.bindLong(2, entity.dateEpochDay)
        statement.bindText(3, entity.label)
        statement.bindLong(4, entity.durationMinutes.toLong())
        statement.bindLong(5, entity.completedAt)
      }
    }
    this.__insertAdapterOfQuickNoteEntity = object : EntityInsertAdapter<QuickNoteEntity>() {
      protected override fun createQuery(): String = "INSERT OR REPLACE INTO `quick_notes` (`id`,`content`,`isPinned`,`createdAt`) VALUES (nullif(?, 0),?,?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: QuickNoteEntity) {
        statement.bindLong(1, entity.id)
        statement.bindText(2, entity.content)
        val _tmp: Int = if (entity.isPinned) 1 else 0
        statement.bindLong(3, _tmp.toLong())
        statement.bindLong(4, entity.createdAt)
      }
    }
    this.__deleteAdapterOfTaskEntity = object : EntityDeleteOrUpdateAdapter<TaskEntity>() {
      protected override fun createQuery(): String = "DELETE FROM `tasks` WHERE `id` = ?"

      protected override fun bind(statement: SQLiteStatement, entity: TaskEntity) {
        statement.bindLong(1, entity.id)
      }
    }
    this.__deleteAdapterOfGoalEntity = object : EntityDeleteOrUpdateAdapter<GoalEntity>() {
      protected override fun createQuery(): String = "DELETE FROM `goals` WHERE `id` = ?"

      protected override fun bind(statement: SQLiteStatement, entity: GoalEntity) {
        statement.bindLong(1, entity.id)
      }
    }
    this.__deleteAdapterOfGoalSubTaskEntity = object : EntityDeleteOrUpdateAdapter<GoalSubTaskEntity>() {
      protected override fun createQuery(): String = "DELETE FROM `goal_subtasks` WHERE `id` = ?"

      protected override fun bind(statement: SQLiteStatement, entity: GoalSubTaskEntity) {
        statement.bindLong(1, entity.id)
      }
    }
    this.__deleteAdapterOfFocusSessionEntity = object : EntityDeleteOrUpdateAdapter<FocusSessionEntity>() {
      protected override fun createQuery(): String = "DELETE FROM `focus_sessions` WHERE `id` = ?"

      protected override fun bind(statement: SQLiteStatement, entity: FocusSessionEntity) {
        statement.bindLong(1, entity.id)
      }
    }
    this.__deleteAdapterOfQuickNoteEntity = object : EntityDeleteOrUpdateAdapter<QuickNoteEntity>() {
      protected override fun createQuery(): String = "DELETE FROM `quick_notes` WHERE `id` = ?"

      protected override fun bind(statement: SQLiteStatement, entity: QuickNoteEntity) {
        statement.bindLong(1, entity.id)
      }
    }
    this.__updateAdapterOfTaskEntity = object : EntityDeleteOrUpdateAdapter<TaskEntity>() {
      protected override fun createQuery(): String = "UPDATE OR ABORT `tasks` SET `id` = ?,`title` = ?,`priority` = ?,`dueEpochDay` = ?,`isCompleted` = ?,`completedAt` = ?,`createdAt` = ? WHERE `id` = ?"

      protected override fun bind(statement: SQLiteStatement, entity: TaskEntity) {
        statement.bindLong(1, entity.id)
        statement.bindText(2, entity.title)
        val _tmp: String = __converters.fromTaskPriority(entity.priority)
        statement.bindText(3, _tmp)
        val _tmpDueEpochDay: Long? = entity.dueEpochDay
        if (_tmpDueEpochDay == null) {
          statement.bindNull(4)
        } else {
          statement.bindLong(4, _tmpDueEpochDay)
        }
        val _tmp_1: Int = if (entity.isCompleted) 1 else 0
        statement.bindLong(5, _tmp_1.toLong())
        val _tmpCompletedAt: Long? = entity.completedAt
        if (_tmpCompletedAt == null) {
          statement.bindNull(6)
        } else {
          statement.bindLong(6, _tmpCompletedAt)
        }
        statement.bindLong(7, entity.createdAt)
        statement.bindLong(8, entity.id)
      }
    }
    this.__updateAdapterOfGoalSubTaskEntity = object : EntityDeleteOrUpdateAdapter<GoalSubTaskEntity>() {
      protected override fun createQuery(): String = "UPDATE OR ABORT `goal_subtasks` SET `id` = ?,`goalId` = ?,`title` = ?,`isCompleted` = ?,`createdAt` = ? WHERE `id` = ?"

      protected override fun bind(statement: SQLiteStatement, entity: GoalSubTaskEntity) {
        statement.bindLong(1, entity.id)
        statement.bindLong(2, entity.goalId)
        statement.bindText(3, entity.title)
        val _tmp: Int = if (entity.isCompleted) 1 else 0
        statement.bindLong(4, _tmp.toLong())
        statement.bindLong(5, entity.createdAt)
        statement.bindLong(6, entity.id)
      }
    }
    this.__updateAdapterOfQuickNoteEntity = object : EntityDeleteOrUpdateAdapter<QuickNoteEntity>() {
      protected override fun createQuery(): String = "UPDATE OR ABORT `quick_notes` SET `id` = ?,`content` = ?,`isPinned` = ?,`createdAt` = ? WHERE `id` = ?"

      protected override fun bind(statement: SQLiteStatement, entity: QuickNoteEntity) {
        statement.bindLong(1, entity.id)
        statement.bindText(2, entity.content)
        val _tmp: Int = if (entity.isPinned) 1 else 0
        statement.bindLong(3, _tmp.toLong())
        statement.bindLong(4, entity.createdAt)
        statement.bindLong(5, entity.id)
      }
    }
  }

  public override suspend fun insertTask(task: TaskEntity): Long = performSuspending(__db, false, true) { _connection ->
    val _result: Long = __insertAdapterOfTaskEntity.insertAndReturnId(_connection, task)
    _result
  }

  public override suspend fun insertGoal(goal: GoalEntity): Long = performSuspending(__db, false, true) { _connection ->
    val _result: Long = __insertAdapterOfGoalEntity.insertAndReturnId(_connection, goal)
    _result
  }

  public override suspend fun insertGoalSubTask(subTask: GoalSubTaskEntity): Long = performSuspending(__db, false, true) { _connection ->
    val _result: Long = __insertAdapterOfGoalSubTaskEntity.insertAndReturnId(_connection, subTask)
    _result
  }

  public override suspend fun insertFocusSession(session: FocusSessionEntity): Long = performSuspending(__db, false, true) { _connection ->
    val _result: Long = __insertAdapterOfFocusSessionEntity.insertAndReturnId(_connection, session)
    _result
  }

  public override suspend fun insertQuickNote(note: QuickNoteEntity): Long = performSuspending(__db, false, true) { _connection ->
    val _result: Long = __insertAdapterOfQuickNoteEntity.insertAndReturnId(_connection, note)
    _result
  }

  public override suspend fun deleteTask(task: TaskEntity): Unit = performSuspending(__db, false, true) { _connection ->
    __deleteAdapterOfTaskEntity.handle(_connection, task)
  }

  public override suspend fun deleteGoal(goal: GoalEntity): Unit = performSuspending(__db, false, true) { _connection ->
    __deleteAdapterOfGoalEntity.handle(_connection, goal)
  }

  public override suspend fun deleteGoalSubTask(subTask: GoalSubTaskEntity): Unit = performSuspending(__db, false, true) { _connection ->
    __deleteAdapterOfGoalSubTaskEntity.handle(_connection, subTask)
  }

  public override suspend fun deleteFocusSession(session: FocusSessionEntity): Unit = performSuspending(__db, false, true) { _connection ->
    __deleteAdapterOfFocusSessionEntity.handle(_connection, session)
  }

  public override suspend fun deleteQuickNote(note: QuickNoteEntity): Unit = performSuspending(__db, false, true) { _connection ->
    __deleteAdapterOfQuickNoteEntity.handle(_connection, note)
  }

  public override suspend fun updateTask(task: TaskEntity): Unit = performSuspending(__db, false, true) { _connection ->
    __updateAdapterOfTaskEntity.handle(_connection, task)
  }

  public override suspend fun updateGoalSubTask(subTask: GoalSubTaskEntity): Unit = performSuspending(__db, false, true) { _connection ->
    __updateAdapterOfGoalSubTaskEntity.handle(_connection, subTask)
  }

  public override suspend fun updateQuickNote(note: QuickNoteEntity): Unit = performSuspending(__db, false, true) { _connection ->
    __updateAdapterOfQuickNoteEntity.handle(_connection, note)
  }

  public override fun observeTasks(): Flow<List<TaskEntity>> {
    val _sql: String = "SELECT * FROM tasks ORDER BY isCompleted ASC, createdAt DESC"
    return createFlow(__db, false, arrayOf("tasks")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfTitle: Int = getColumnIndexOrThrow(_stmt, "title")
        val _columnIndexOfPriority: Int = getColumnIndexOrThrow(_stmt, "priority")
        val _columnIndexOfDueEpochDay: Int = getColumnIndexOrThrow(_stmt, "dueEpochDay")
        val _columnIndexOfIsCompleted: Int = getColumnIndexOrThrow(_stmt, "isCompleted")
        val _columnIndexOfCompletedAt: Int = getColumnIndexOrThrow(_stmt, "completedAt")
        val _columnIndexOfCreatedAt: Int = getColumnIndexOrThrow(_stmt, "createdAt")
        val _result: MutableList<TaskEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: TaskEntity
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpTitle: String
          _tmpTitle = _stmt.getText(_columnIndexOfTitle)
          val _tmpPriority: TaskPriority
          val _tmp: String
          _tmp = _stmt.getText(_columnIndexOfPriority)
          _tmpPriority = __converters.toTaskPriority(_tmp)
          val _tmpDueEpochDay: Long?
          if (_stmt.isNull(_columnIndexOfDueEpochDay)) {
            _tmpDueEpochDay = null
          } else {
            _tmpDueEpochDay = _stmt.getLong(_columnIndexOfDueEpochDay)
          }
          val _tmpIsCompleted: Boolean
          val _tmp_1: Int
          _tmp_1 = _stmt.getLong(_columnIndexOfIsCompleted).toInt()
          _tmpIsCompleted = _tmp_1 != 0
          val _tmpCompletedAt: Long?
          if (_stmt.isNull(_columnIndexOfCompletedAt)) {
            _tmpCompletedAt = null
          } else {
            _tmpCompletedAt = _stmt.getLong(_columnIndexOfCompletedAt)
          }
          val _tmpCreatedAt: Long
          _tmpCreatedAt = _stmt.getLong(_columnIndexOfCreatedAt)
          _item = TaskEntity(_tmpId,_tmpTitle,_tmpPriority,_tmpDueEpochDay,_tmpIsCompleted,_tmpCompletedAt,_tmpCreatedAt)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun getAllTasksOnce(): List<TaskEntity> {
    val _sql: String = "SELECT * FROM tasks ORDER BY createdAt DESC"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfTitle: Int = getColumnIndexOrThrow(_stmt, "title")
        val _columnIndexOfPriority: Int = getColumnIndexOrThrow(_stmt, "priority")
        val _columnIndexOfDueEpochDay: Int = getColumnIndexOrThrow(_stmt, "dueEpochDay")
        val _columnIndexOfIsCompleted: Int = getColumnIndexOrThrow(_stmt, "isCompleted")
        val _columnIndexOfCompletedAt: Int = getColumnIndexOrThrow(_stmt, "completedAt")
        val _columnIndexOfCreatedAt: Int = getColumnIndexOrThrow(_stmt, "createdAt")
        val _result: MutableList<TaskEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: TaskEntity
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpTitle: String
          _tmpTitle = _stmt.getText(_columnIndexOfTitle)
          val _tmpPriority: TaskPriority
          val _tmp: String
          _tmp = _stmt.getText(_columnIndexOfPriority)
          _tmpPriority = __converters.toTaskPriority(_tmp)
          val _tmpDueEpochDay: Long?
          if (_stmt.isNull(_columnIndexOfDueEpochDay)) {
            _tmpDueEpochDay = null
          } else {
            _tmpDueEpochDay = _stmt.getLong(_columnIndexOfDueEpochDay)
          }
          val _tmpIsCompleted: Boolean
          val _tmp_1: Int
          _tmp_1 = _stmt.getLong(_columnIndexOfIsCompleted).toInt()
          _tmpIsCompleted = _tmp_1 != 0
          val _tmpCompletedAt: Long?
          if (_stmt.isNull(_columnIndexOfCompletedAt)) {
            _tmpCompletedAt = null
          } else {
            _tmpCompletedAt = _stmt.getLong(_columnIndexOfCompletedAt)
          }
          val _tmpCreatedAt: Long
          _tmpCreatedAt = _stmt.getLong(_columnIndexOfCreatedAt)
          _item = TaskEntity(_tmpId,_tmpTitle,_tmpPriority,_tmpDueEpochDay,_tmpIsCompleted,_tmpCompletedAt,_tmpCreatedAt)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override fun observeGoals(): Flow<List<GoalEntity>> {
    val _sql: String = "SELECT * FROM goals ORDER BY createdAt DESC"
    return createFlow(__db, false, arrayOf("goals")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfTitle: Int = getColumnIndexOrThrow(_stmt, "title")
        val _columnIndexOfCategory: Int = getColumnIndexOrThrow(_stmt, "category")
        val _columnIndexOfTargetEpochDay: Int = getColumnIndexOrThrow(_stmt, "targetEpochDay")
        val _columnIndexOfNotes: Int = getColumnIndexOrThrow(_stmt, "notes")
        val _columnIndexOfCreatedAt: Int = getColumnIndexOrThrow(_stmt, "createdAt")
        val _result: MutableList<GoalEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: GoalEntity
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpTitle: String
          _tmpTitle = _stmt.getText(_columnIndexOfTitle)
          val _tmpCategory: GoalCategory
          val _tmp: String
          _tmp = _stmt.getText(_columnIndexOfCategory)
          _tmpCategory = __converters.toGoalCategory(_tmp)
          val _tmpTargetEpochDay: Long?
          if (_stmt.isNull(_columnIndexOfTargetEpochDay)) {
            _tmpTargetEpochDay = null
          } else {
            _tmpTargetEpochDay = _stmt.getLong(_columnIndexOfTargetEpochDay)
          }
          val _tmpNotes: String
          _tmpNotes = _stmt.getText(_columnIndexOfNotes)
          val _tmpCreatedAt: Long
          _tmpCreatedAt = _stmt.getLong(_columnIndexOfCreatedAt)
          _item = GoalEntity(_tmpId,_tmpTitle,_tmpCategory,_tmpTargetEpochDay,_tmpNotes,_tmpCreatedAt)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun getAllGoalsOnce(): List<GoalEntity> {
    val _sql: String = "SELECT * FROM goals ORDER BY createdAt DESC"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfTitle: Int = getColumnIndexOrThrow(_stmt, "title")
        val _columnIndexOfCategory: Int = getColumnIndexOrThrow(_stmt, "category")
        val _columnIndexOfTargetEpochDay: Int = getColumnIndexOrThrow(_stmt, "targetEpochDay")
        val _columnIndexOfNotes: Int = getColumnIndexOrThrow(_stmt, "notes")
        val _columnIndexOfCreatedAt: Int = getColumnIndexOrThrow(_stmt, "createdAt")
        val _result: MutableList<GoalEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: GoalEntity
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpTitle: String
          _tmpTitle = _stmt.getText(_columnIndexOfTitle)
          val _tmpCategory: GoalCategory
          val _tmp: String
          _tmp = _stmt.getText(_columnIndexOfCategory)
          _tmpCategory = __converters.toGoalCategory(_tmp)
          val _tmpTargetEpochDay: Long?
          if (_stmt.isNull(_columnIndexOfTargetEpochDay)) {
            _tmpTargetEpochDay = null
          } else {
            _tmpTargetEpochDay = _stmt.getLong(_columnIndexOfTargetEpochDay)
          }
          val _tmpNotes: String
          _tmpNotes = _stmt.getText(_columnIndexOfNotes)
          val _tmpCreatedAt: Long
          _tmpCreatedAt = _stmt.getLong(_columnIndexOfCreatedAt)
          _item = GoalEntity(_tmpId,_tmpTitle,_tmpCategory,_tmpTargetEpochDay,_tmpNotes,_tmpCreatedAt)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override fun observeGoalSubTasks(): Flow<List<GoalSubTaskEntity>> {
    val _sql: String = "SELECT * FROM goal_subtasks ORDER BY isCompleted ASC, id ASC"
    return createFlow(__db, false, arrayOf("goal_subtasks")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfGoalId: Int = getColumnIndexOrThrow(_stmt, "goalId")
        val _columnIndexOfTitle: Int = getColumnIndexOrThrow(_stmt, "title")
        val _columnIndexOfIsCompleted: Int = getColumnIndexOrThrow(_stmt, "isCompleted")
        val _columnIndexOfCreatedAt: Int = getColumnIndexOrThrow(_stmt, "createdAt")
        val _result: MutableList<GoalSubTaskEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: GoalSubTaskEntity
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpGoalId: Long
          _tmpGoalId = _stmt.getLong(_columnIndexOfGoalId)
          val _tmpTitle: String
          _tmpTitle = _stmt.getText(_columnIndexOfTitle)
          val _tmpIsCompleted: Boolean
          val _tmp: Int
          _tmp = _stmt.getLong(_columnIndexOfIsCompleted).toInt()
          _tmpIsCompleted = _tmp != 0
          val _tmpCreatedAt: Long
          _tmpCreatedAt = _stmt.getLong(_columnIndexOfCreatedAt)
          _item = GoalSubTaskEntity(_tmpId,_tmpGoalId,_tmpTitle,_tmpIsCompleted,_tmpCreatedAt)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun getAllGoalSubTasksOnce(): List<GoalSubTaskEntity> {
    val _sql: String = "SELECT * FROM goal_subtasks"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfGoalId: Int = getColumnIndexOrThrow(_stmt, "goalId")
        val _columnIndexOfTitle: Int = getColumnIndexOrThrow(_stmt, "title")
        val _columnIndexOfIsCompleted: Int = getColumnIndexOrThrow(_stmt, "isCompleted")
        val _columnIndexOfCreatedAt: Int = getColumnIndexOrThrow(_stmt, "createdAt")
        val _result: MutableList<GoalSubTaskEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: GoalSubTaskEntity
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpGoalId: Long
          _tmpGoalId = _stmt.getLong(_columnIndexOfGoalId)
          val _tmpTitle: String
          _tmpTitle = _stmt.getText(_columnIndexOfTitle)
          val _tmpIsCompleted: Boolean
          val _tmp: Int
          _tmp = _stmt.getLong(_columnIndexOfIsCompleted).toInt()
          _tmpIsCompleted = _tmp != 0
          val _tmpCreatedAt: Long
          _tmpCreatedAt = _stmt.getLong(_columnIndexOfCreatedAt)
          _item = GoalSubTaskEntity(_tmpId,_tmpGoalId,_tmpTitle,_tmpIsCompleted,_tmpCreatedAt)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override fun observeFocusSessions(): Flow<List<FocusSessionEntity>> {
    val _sql: String = "SELECT * FROM focus_sessions ORDER BY completedAt DESC"
    return createFlow(__db, false, arrayOf("focus_sessions")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfDateEpochDay: Int = getColumnIndexOrThrow(_stmt, "dateEpochDay")
        val _columnIndexOfLabel: Int = getColumnIndexOrThrow(_stmt, "label")
        val _columnIndexOfDurationMinutes: Int = getColumnIndexOrThrow(_stmt, "durationMinutes")
        val _columnIndexOfCompletedAt: Int = getColumnIndexOrThrow(_stmt, "completedAt")
        val _result: MutableList<FocusSessionEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: FocusSessionEntity
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpDateEpochDay: Long
          _tmpDateEpochDay = _stmt.getLong(_columnIndexOfDateEpochDay)
          val _tmpLabel: String
          _tmpLabel = _stmt.getText(_columnIndexOfLabel)
          val _tmpDurationMinutes: Int
          _tmpDurationMinutes = _stmt.getLong(_columnIndexOfDurationMinutes).toInt()
          val _tmpCompletedAt: Long
          _tmpCompletedAt = _stmt.getLong(_columnIndexOfCompletedAt)
          _item = FocusSessionEntity(_tmpId,_tmpDateEpochDay,_tmpLabel,_tmpDurationMinutes,_tmpCompletedAt)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun getAllFocusSessionsOnce(): List<FocusSessionEntity> {
    val _sql: String = "SELECT * FROM focus_sessions ORDER BY completedAt DESC"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfDateEpochDay: Int = getColumnIndexOrThrow(_stmt, "dateEpochDay")
        val _columnIndexOfLabel: Int = getColumnIndexOrThrow(_stmt, "label")
        val _columnIndexOfDurationMinutes: Int = getColumnIndexOrThrow(_stmt, "durationMinutes")
        val _columnIndexOfCompletedAt: Int = getColumnIndexOrThrow(_stmt, "completedAt")
        val _result: MutableList<FocusSessionEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: FocusSessionEntity
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpDateEpochDay: Long
          _tmpDateEpochDay = _stmt.getLong(_columnIndexOfDateEpochDay)
          val _tmpLabel: String
          _tmpLabel = _stmt.getText(_columnIndexOfLabel)
          val _tmpDurationMinutes: Int
          _tmpDurationMinutes = _stmt.getLong(_columnIndexOfDurationMinutes).toInt()
          val _tmpCompletedAt: Long
          _tmpCompletedAt = _stmt.getLong(_columnIndexOfCompletedAt)
          _item = FocusSessionEntity(_tmpId,_tmpDateEpochDay,_tmpLabel,_tmpDurationMinutes,_tmpCompletedAt)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override fun observeQuickNotes(): Flow<List<QuickNoteEntity>> {
    val _sql: String = "SELECT * FROM quick_notes ORDER BY isPinned DESC, createdAt DESC"
    return createFlow(__db, false, arrayOf("quick_notes")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfContent: Int = getColumnIndexOrThrow(_stmt, "content")
        val _columnIndexOfIsPinned: Int = getColumnIndexOrThrow(_stmt, "isPinned")
        val _columnIndexOfCreatedAt: Int = getColumnIndexOrThrow(_stmt, "createdAt")
        val _result: MutableList<QuickNoteEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: QuickNoteEntity
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpContent: String
          _tmpContent = _stmt.getText(_columnIndexOfContent)
          val _tmpIsPinned: Boolean
          val _tmp: Int
          _tmp = _stmt.getLong(_columnIndexOfIsPinned).toInt()
          _tmpIsPinned = _tmp != 0
          val _tmpCreatedAt: Long
          _tmpCreatedAt = _stmt.getLong(_columnIndexOfCreatedAt)
          _item = QuickNoteEntity(_tmpId,_tmpContent,_tmpIsPinned,_tmpCreatedAt)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun getAllQuickNotesOnce(): List<QuickNoteEntity> {
    val _sql: String = "SELECT * FROM quick_notes ORDER BY createdAt DESC"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfContent: Int = getColumnIndexOrThrow(_stmt, "content")
        val _columnIndexOfIsPinned: Int = getColumnIndexOrThrow(_stmt, "isPinned")
        val _columnIndexOfCreatedAt: Int = getColumnIndexOrThrow(_stmt, "createdAt")
        val _result: MutableList<QuickNoteEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: QuickNoteEntity
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpContent: String
          _tmpContent = _stmt.getText(_columnIndexOfContent)
          val _tmpIsPinned: Boolean
          val _tmp: Int
          _tmp = _stmt.getLong(_columnIndexOfIsPinned).toInt()
          _tmpIsPinned = _tmp != 0
          val _tmpCreatedAt: Long
          _tmpCreatedAt = _stmt.getLong(_columnIndexOfCreatedAt)
          _item = QuickNoteEntity(_tmpId,_tmpContent,_tmpIsPinned,_tmpCreatedAt)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun clearTasks() {
    val _sql: String = "DELETE FROM tasks"
    return performSuspending(__db, false, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        _stmt.step()
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun deleteSubTasksForGoal(goalId: Long) {
    val _sql: String = "DELETE FROM goal_subtasks WHERE goalId = ?"
    return performSuspending(__db, false, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, goalId)
        _stmt.step()
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun clearGoalSubTasks() {
    val _sql: String = "DELETE FROM goal_subtasks"
    return performSuspending(__db, false, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        _stmt.step()
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun clearGoals() {
    val _sql: String = "DELETE FROM goals"
    return performSuspending(__db, false, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        _stmt.step()
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun clearFocusSessions() {
    val _sql: String = "DELETE FROM focus_sessions"
    return performSuspending(__db, false, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        _stmt.step()
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun clearQuickNotes() {
    val _sql: String = "DELETE FROM quick_notes"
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
