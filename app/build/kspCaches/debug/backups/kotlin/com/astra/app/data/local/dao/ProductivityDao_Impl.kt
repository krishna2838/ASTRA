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
import com.astra.app.`data`.local.entity.FocusSessionEntity
import com.astra.app.`data`.local.entity.GoalEntity
import com.astra.app.`data`.local.entity.GoalSubTaskEntity
import com.astra.app.`data`.local.entity.QuickNoteEntity
import com.astra.app.`data`.local.entity.TaskCategoryEntity
import com.astra.app.`data`.local.entity.TaskEntity
import com.astra.app.`data`.local.entity.TaskSubTaskEntity
import com.astra.app.`data`.local.entity.TaskWithDetails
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
import kotlin.text.StringBuilder
import kotlinx.coroutines.flow.Flow

@Generated(value = ["androidx.room.RoomProcessor"])
@Suppress(names = ["UNCHECKED_CAST", "DEPRECATION", "REDUNDANT_PROJECTION", "REMOVAL"])
public class ProductivityDao_Impl(
  __db: RoomDatabase,
) : ProductivityDao {
  private val __db: RoomDatabase

  private val __insertAdapterOfTaskCategoryEntity: EntityInsertAdapter<TaskCategoryEntity>

  private val __insertAdapterOfTaskEntity: EntityInsertAdapter<TaskEntity>

  private val __converters: Converters = Converters()

  private val __insertAdapterOfTaskSubTaskEntity: EntityInsertAdapter<TaskSubTaskEntity>

  private val __insertAdapterOfGoalEntity: EntityInsertAdapter<GoalEntity>

  private val __insertAdapterOfGoalSubTaskEntity: EntityInsertAdapter<GoalSubTaskEntity>

  private val __insertAdapterOfFocusSessionEntity: EntityInsertAdapter<FocusSessionEntity>

  private val __insertAdapterOfQuickNoteEntity: EntityInsertAdapter<QuickNoteEntity>

  private val __deleteAdapterOfTaskEntity: EntityDeleteOrUpdateAdapter<TaskEntity>

  private val __deleteAdapterOfTaskSubTaskEntity: EntityDeleteOrUpdateAdapter<TaskSubTaskEntity>

  private val __deleteAdapterOfGoalEntity: EntityDeleteOrUpdateAdapter<GoalEntity>

  private val __deleteAdapterOfGoalSubTaskEntity: EntityDeleteOrUpdateAdapter<GoalSubTaskEntity>

  private val __deleteAdapterOfFocusSessionEntity: EntityDeleteOrUpdateAdapter<FocusSessionEntity>

  private val __deleteAdapterOfQuickNoteEntity: EntityDeleteOrUpdateAdapter<QuickNoteEntity>

  private val __updateAdapterOfTaskCategoryEntity: EntityDeleteOrUpdateAdapter<TaskCategoryEntity>

  private val __updateAdapterOfTaskEntity: EntityDeleteOrUpdateAdapter<TaskEntity>

  private val __updateAdapterOfTaskSubTaskEntity: EntityDeleteOrUpdateAdapter<TaskSubTaskEntity>

  private val __updateAdapterOfGoalSubTaskEntity: EntityDeleteOrUpdateAdapter<GoalSubTaskEntity>

  private val __updateAdapterOfQuickNoteEntity: EntityDeleteOrUpdateAdapter<QuickNoteEntity>
  init {
    this.__db = __db
    this.__insertAdapterOfTaskCategoryEntity = object : EntityInsertAdapter<TaskCategoryEntity>() {
      protected override fun createQuery(): String = "INSERT OR IGNORE INTO `task_categories` (`id`,`name`,`colorHex`,`position`,`isSystemSeed`) VALUES (nullif(?, 0),?,?,?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: TaskCategoryEntity) {
        statement.bindLong(1, entity.id)
        statement.bindText(2, entity.name)
        statement.bindText(3, entity.colorHex)
        statement.bindLong(4, entity.position.toLong())
        val _tmp: Int = if (entity.isSystemSeed) 1 else 0
        statement.bindLong(5, _tmp.toLong())
      }
    }
    this.__insertAdapterOfTaskEntity = object : EntityInsertAdapter<TaskEntity>() {
      protected override fun createQuery(): String = "INSERT OR REPLACE INTO `tasks` (`id`,`title`,`priority`,`dueEpochDay`,`isCompleted`,`completedAt`,`createdAt`,`categoryId`,`dueMinuteOfDay`,`isFlagged`,`flagColorHex`,`reminderAtMillis`,`reminderOffsetMinutes`,`notes`,`parentTaskId`) VALUES (nullif(?, 0),?,?,?,?,?,?,?,?,?,?,?,?,?,?)"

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
        val _tmpCategoryId: Long? = entity.categoryId
        if (_tmpCategoryId == null) {
          statement.bindNull(8)
        } else {
          statement.bindLong(8, _tmpCategoryId)
        }
        val _tmpDueMinuteOfDay: Int? = entity.dueMinuteOfDay
        if (_tmpDueMinuteOfDay == null) {
          statement.bindNull(9)
        } else {
          statement.bindLong(9, _tmpDueMinuteOfDay.toLong())
        }
        val _tmp_2: Int = if (entity.isFlagged) 1 else 0
        statement.bindLong(10, _tmp_2.toLong())
        statement.bindText(11, entity.flagColorHex)
        val _tmpReminderAtMillis: Long? = entity.reminderAtMillis
        if (_tmpReminderAtMillis == null) {
          statement.bindNull(12)
        } else {
          statement.bindLong(12, _tmpReminderAtMillis)
        }
        val _tmpReminderOffsetMinutes: Int? = entity.reminderOffsetMinutes
        if (_tmpReminderOffsetMinutes == null) {
          statement.bindNull(13)
        } else {
          statement.bindLong(13, _tmpReminderOffsetMinutes.toLong())
        }
        statement.bindText(14, entity.notes)
        val _tmpParentTaskId: Long? = entity.parentTaskId
        if (_tmpParentTaskId == null) {
          statement.bindNull(15)
        } else {
          statement.bindLong(15, _tmpParentTaskId)
        }
      }
    }
    this.__insertAdapterOfTaskSubTaskEntity = object : EntityInsertAdapter<TaskSubTaskEntity>() {
      protected override fun createQuery(): String = "INSERT OR REPLACE INTO `task_subtasks` (`id`,`taskId`,`title`,`position`,`isCompleted`,`createdAt`) VALUES (nullif(?, 0),?,?,?,?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: TaskSubTaskEntity) {
        statement.bindLong(1, entity.id)
        statement.bindLong(2, entity.taskId)
        statement.bindText(3, entity.title)
        statement.bindLong(4, entity.position.toLong())
        val _tmp: Int = if (entity.isCompleted) 1 else 0
        statement.bindLong(5, _tmp.toLong())
        statement.bindLong(6, entity.createdAt)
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
    this.__deleteAdapterOfTaskSubTaskEntity = object : EntityDeleteOrUpdateAdapter<TaskSubTaskEntity>() {
      protected override fun createQuery(): String = "DELETE FROM `task_subtasks` WHERE `id` = ?"

      protected override fun bind(statement: SQLiteStatement, entity: TaskSubTaskEntity) {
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
    this.__updateAdapterOfTaskCategoryEntity = object : EntityDeleteOrUpdateAdapter<TaskCategoryEntity>() {
      protected override fun createQuery(): String = "UPDATE OR ABORT `task_categories` SET `id` = ?,`name` = ?,`colorHex` = ?,`position` = ?,`isSystemSeed` = ? WHERE `id` = ?"

      protected override fun bind(statement: SQLiteStatement, entity: TaskCategoryEntity) {
        statement.bindLong(1, entity.id)
        statement.bindText(2, entity.name)
        statement.bindText(3, entity.colorHex)
        statement.bindLong(4, entity.position.toLong())
        val _tmp: Int = if (entity.isSystemSeed) 1 else 0
        statement.bindLong(5, _tmp.toLong())
        statement.bindLong(6, entity.id)
      }
    }
    this.__updateAdapterOfTaskEntity = object : EntityDeleteOrUpdateAdapter<TaskEntity>() {
      protected override fun createQuery(): String = "UPDATE OR ABORT `tasks` SET `id` = ?,`title` = ?,`priority` = ?,`dueEpochDay` = ?,`isCompleted` = ?,`completedAt` = ?,`createdAt` = ?,`categoryId` = ?,`dueMinuteOfDay` = ?,`isFlagged` = ?,`flagColorHex` = ?,`reminderAtMillis` = ?,`reminderOffsetMinutes` = ?,`notes` = ?,`parentTaskId` = ? WHERE `id` = ?"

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
        val _tmpCategoryId: Long? = entity.categoryId
        if (_tmpCategoryId == null) {
          statement.bindNull(8)
        } else {
          statement.bindLong(8, _tmpCategoryId)
        }
        val _tmpDueMinuteOfDay: Int? = entity.dueMinuteOfDay
        if (_tmpDueMinuteOfDay == null) {
          statement.bindNull(9)
        } else {
          statement.bindLong(9, _tmpDueMinuteOfDay.toLong())
        }
        val _tmp_2: Int = if (entity.isFlagged) 1 else 0
        statement.bindLong(10, _tmp_2.toLong())
        statement.bindText(11, entity.flagColorHex)
        val _tmpReminderAtMillis: Long? = entity.reminderAtMillis
        if (_tmpReminderAtMillis == null) {
          statement.bindNull(12)
        } else {
          statement.bindLong(12, _tmpReminderAtMillis)
        }
        val _tmpReminderOffsetMinutes: Int? = entity.reminderOffsetMinutes
        if (_tmpReminderOffsetMinutes == null) {
          statement.bindNull(13)
        } else {
          statement.bindLong(13, _tmpReminderOffsetMinutes.toLong())
        }
        statement.bindText(14, entity.notes)
        val _tmpParentTaskId: Long? = entity.parentTaskId
        if (_tmpParentTaskId == null) {
          statement.bindNull(15)
        } else {
          statement.bindLong(15, _tmpParentTaskId)
        }
        statement.bindLong(16, entity.id)
      }
    }
    this.__updateAdapterOfTaskSubTaskEntity = object : EntityDeleteOrUpdateAdapter<TaskSubTaskEntity>() {
      protected override fun createQuery(): String = "UPDATE OR ABORT `task_subtasks` SET `id` = ?,`taskId` = ?,`title` = ?,`position` = ?,`isCompleted` = ?,`createdAt` = ? WHERE `id` = ?"

      protected override fun bind(statement: SQLiteStatement, entity: TaskSubTaskEntity) {
        statement.bindLong(1, entity.id)
        statement.bindLong(2, entity.taskId)
        statement.bindText(3, entity.title)
        statement.bindLong(4, entity.position.toLong())
        val _tmp: Int = if (entity.isCompleted) 1 else 0
        statement.bindLong(5, _tmp.toLong())
        statement.bindLong(6, entity.createdAt)
        statement.bindLong(7, entity.id)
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

  public override suspend fun insertTaskCategory(category: TaskCategoryEntity): Long = performSuspending(__db, false, true) { _connection ->
    val _result: Long = __insertAdapterOfTaskCategoryEntity.insertAndReturnId(_connection, category)
    _result
  }

  public override suspend fun insertTask(task: TaskEntity): Long = performSuspending(__db, false, true) { _connection ->
    val _result: Long = __insertAdapterOfTaskEntity.insertAndReturnId(_connection, task)
    _result
  }

  public override suspend fun insertTaskSubTask(subTask: TaskSubTaskEntity): Long = performSuspending(__db, false, true) { _connection ->
    val _result: Long = __insertAdapterOfTaskSubTaskEntity.insertAndReturnId(_connection, subTask)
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

  public override suspend fun deleteTaskSubTask(subTask: TaskSubTaskEntity): Unit = performSuspending(__db, false, true) { _connection ->
    __deleteAdapterOfTaskSubTaskEntity.handle(_connection, subTask)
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

  public override suspend fun updateTaskCategory(category: TaskCategoryEntity): Unit = performSuspending(__db, false, true) { _connection ->
    __updateAdapterOfTaskCategoryEntity.handle(_connection, category)
  }

  public override suspend fun updateTask(task: TaskEntity): Unit = performSuspending(__db, false, true) { _connection ->
    __updateAdapterOfTaskEntity.handle(_connection, task)
  }

  public override suspend fun updateTaskSubTask(subTask: TaskSubTaskEntity): Unit = performSuspending(__db, false, true) { _connection ->
    __updateAdapterOfTaskSubTaskEntity.handle(_connection, subTask)
  }

  public override suspend fun updateGoalSubTask(subTask: GoalSubTaskEntity): Unit = performSuspending(__db, false, true) { _connection ->
    __updateAdapterOfGoalSubTaskEntity.handle(_connection, subTask)
  }

  public override suspend fun updateQuickNote(note: QuickNoteEntity): Unit = performSuspending(__db, false, true) { _connection ->
    __updateAdapterOfQuickNoteEntity.handle(_connection, note)
  }

  public override fun observeTaskCategories(): Flow<List<TaskCategoryEntity>> {
    val _sql: String = "SELECT * FROM task_categories ORDER BY position ASC, id ASC"
    return createFlow(__db, false, arrayOf("task_categories")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfName: Int = getColumnIndexOrThrow(_stmt, "name")
        val _columnIndexOfColorHex: Int = getColumnIndexOrThrow(_stmt, "colorHex")
        val _columnIndexOfPosition: Int = getColumnIndexOrThrow(_stmt, "position")
        val _columnIndexOfIsSystemSeed: Int = getColumnIndexOrThrow(_stmt, "isSystemSeed")
        val _result: MutableList<TaskCategoryEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: TaskCategoryEntity
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpName: String
          _tmpName = _stmt.getText(_columnIndexOfName)
          val _tmpColorHex: String
          _tmpColorHex = _stmt.getText(_columnIndexOfColorHex)
          val _tmpPosition: Int
          _tmpPosition = _stmt.getLong(_columnIndexOfPosition).toInt()
          val _tmpIsSystemSeed: Boolean
          val _tmp: Int
          _tmp = _stmt.getLong(_columnIndexOfIsSystemSeed).toInt()
          _tmpIsSystemSeed = _tmp != 0
          _item = TaskCategoryEntity(_tmpId,_tmpName,_tmpColorHex,_tmpPosition,_tmpIsSystemSeed)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun getAllTaskCategoriesOnce(): List<TaskCategoryEntity> {
    val _sql: String = "SELECT * FROM task_categories ORDER BY position ASC, id ASC"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfName: Int = getColumnIndexOrThrow(_stmt, "name")
        val _columnIndexOfColorHex: Int = getColumnIndexOrThrow(_stmt, "colorHex")
        val _columnIndexOfPosition: Int = getColumnIndexOrThrow(_stmt, "position")
        val _columnIndexOfIsSystemSeed: Int = getColumnIndexOrThrow(_stmt, "isSystemSeed")
        val _result: MutableList<TaskCategoryEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: TaskCategoryEntity
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpName: String
          _tmpName = _stmt.getText(_columnIndexOfName)
          val _tmpColorHex: String
          _tmpColorHex = _stmt.getText(_columnIndexOfColorHex)
          val _tmpPosition: Int
          _tmpPosition = _stmt.getLong(_columnIndexOfPosition).toInt()
          val _tmpIsSystemSeed: Boolean
          val _tmp: Int
          _tmp = _stmt.getLong(_columnIndexOfIsSystemSeed).toInt()
          _tmpIsSystemSeed = _tmp != 0
          _item = TaskCategoryEntity(_tmpId,_tmpName,_tmpColorHex,_tmpPosition,_tmpIsSystemSeed)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun countTaskCategories(): Int {
    val _sql: String = "SELECT COUNT(*) FROM task_categories"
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
        val _columnIndexOfCategoryId: Int = getColumnIndexOrThrow(_stmt, "categoryId")
        val _columnIndexOfDueMinuteOfDay: Int = getColumnIndexOrThrow(_stmt, "dueMinuteOfDay")
        val _columnIndexOfIsFlagged: Int = getColumnIndexOrThrow(_stmt, "isFlagged")
        val _columnIndexOfFlagColorHex: Int = getColumnIndexOrThrow(_stmt, "flagColorHex")
        val _columnIndexOfReminderAtMillis: Int = getColumnIndexOrThrow(_stmt, "reminderAtMillis")
        val _columnIndexOfReminderOffsetMinutes: Int = getColumnIndexOrThrow(_stmt, "reminderOffsetMinutes")
        val _columnIndexOfNotes: Int = getColumnIndexOrThrow(_stmt, "notes")
        val _columnIndexOfParentTaskId: Int = getColumnIndexOrThrow(_stmt, "parentTaskId")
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
          val _tmpCategoryId: Long?
          if (_stmt.isNull(_columnIndexOfCategoryId)) {
            _tmpCategoryId = null
          } else {
            _tmpCategoryId = _stmt.getLong(_columnIndexOfCategoryId)
          }
          val _tmpDueMinuteOfDay: Int?
          if (_stmt.isNull(_columnIndexOfDueMinuteOfDay)) {
            _tmpDueMinuteOfDay = null
          } else {
            _tmpDueMinuteOfDay = _stmt.getLong(_columnIndexOfDueMinuteOfDay).toInt()
          }
          val _tmpIsFlagged: Boolean
          val _tmp_2: Int
          _tmp_2 = _stmt.getLong(_columnIndexOfIsFlagged).toInt()
          _tmpIsFlagged = _tmp_2 != 0
          val _tmpFlagColorHex: String
          _tmpFlagColorHex = _stmt.getText(_columnIndexOfFlagColorHex)
          val _tmpReminderAtMillis: Long?
          if (_stmt.isNull(_columnIndexOfReminderAtMillis)) {
            _tmpReminderAtMillis = null
          } else {
            _tmpReminderAtMillis = _stmt.getLong(_columnIndexOfReminderAtMillis)
          }
          val _tmpReminderOffsetMinutes: Int?
          if (_stmt.isNull(_columnIndexOfReminderOffsetMinutes)) {
            _tmpReminderOffsetMinutes = null
          } else {
            _tmpReminderOffsetMinutes = _stmt.getLong(_columnIndexOfReminderOffsetMinutes).toInt()
          }
          val _tmpNotes: String
          _tmpNotes = _stmt.getText(_columnIndexOfNotes)
          val _tmpParentTaskId: Long?
          if (_stmt.isNull(_columnIndexOfParentTaskId)) {
            _tmpParentTaskId = null
          } else {
            _tmpParentTaskId = _stmt.getLong(_columnIndexOfParentTaskId)
          }
          _item = TaskEntity(_tmpId,_tmpTitle,_tmpPriority,_tmpDueEpochDay,_tmpIsCompleted,_tmpCompletedAt,_tmpCreatedAt,_tmpCategoryId,_tmpDueMinuteOfDay,_tmpIsFlagged,_tmpFlagColorHex,_tmpReminderAtMillis,_tmpReminderOffsetMinutes,_tmpNotes,_tmpParentTaskId)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override fun observeTasksWithDetails(): Flow<List<TaskWithDetails>> {
    val _sql: String = "SELECT * FROM tasks ORDER BY isCompleted ASC, createdAt DESC"
    return createFlow(__db, true, arrayOf("task_categories", "task_subtasks", "tasks")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfTitle: Int = getColumnIndexOrThrow(_stmt, "title")
        val _columnIndexOfPriority: Int = getColumnIndexOrThrow(_stmt, "priority")
        val _columnIndexOfDueEpochDay: Int = getColumnIndexOrThrow(_stmt, "dueEpochDay")
        val _columnIndexOfIsCompleted: Int = getColumnIndexOrThrow(_stmt, "isCompleted")
        val _columnIndexOfCompletedAt: Int = getColumnIndexOrThrow(_stmt, "completedAt")
        val _columnIndexOfCreatedAt: Int = getColumnIndexOrThrow(_stmt, "createdAt")
        val _columnIndexOfCategoryId: Int = getColumnIndexOrThrow(_stmt, "categoryId")
        val _columnIndexOfDueMinuteOfDay: Int = getColumnIndexOrThrow(_stmt, "dueMinuteOfDay")
        val _columnIndexOfIsFlagged: Int = getColumnIndexOrThrow(_stmt, "isFlagged")
        val _columnIndexOfFlagColorHex: Int = getColumnIndexOrThrow(_stmt, "flagColorHex")
        val _columnIndexOfReminderAtMillis: Int = getColumnIndexOrThrow(_stmt, "reminderAtMillis")
        val _columnIndexOfReminderOffsetMinutes: Int = getColumnIndexOrThrow(_stmt, "reminderOffsetMinutes")
        val _columnIndexOfNotes: Int = getColumnIndexOrThrow(_stmt, "notes")
        val _columnIndexOfParentTaskId: Int = getColumnIndexOrThrow(_stmt, "parentTaskId")
        val _collectionCategory: LongSparseArray<TaskCategoryEntity?> = LongSparseArray<TaskCategoryEntity?>()
        val _collectionSubtasks: LongSparseArray<MutableList<TaskSubTaskEntity>> = LongSparseArray<MutableList<TaskSubTaskEntity>>()
        while (_stmt.step()) {
          val _tmpKey: Long?
          if (_stmt.isNull(_columnIndexOfCategoryId)) {
            _tmpKey = null
          } else {
            _tmpKey = _stmt.getLong(_columnIndexOfCategoryId)
          }
          if (_tmpKey != null) {
            _collectionCategory.put(_tmpKey, null)
          }
          val _tmpKey_1: Long
          _tmpKey_1 = _stmt.getLong(_columnIndexOfId)
          if (!_collectionSubtasks.containsKey(_tmpKey_1)) {
            _collectionSubtasks.put(_tmpKey_1, mutableListOf())
          }
        }
        _stmt.reset()
        __fetchRelationshiptaskCategoriesAscomAstraAppDataLocalEntityTaskCategoryEntity(_connection, _collectionCategory)
        __fetchRelationshiptaskSubtasksAscomAstraAppDataLocalEntityTaskSubTaskEntity(_connection, _collectionSubtasks)
        val _result: MutableList<TaskWithDetails> = mutableListOf()
        while (_stmt.step()) {
          val _item: TaskWithDetails
          val _tmpTask: TaskEntity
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
          val _tmpCategoryId: Long?
          if (_stmt.isNull(_columnIndexOfCategoryId)) {
            _tmpCategoryId = null
          } else {
            _tmpCategoryId = _stmt.getLong(_columnIndexOfCategoryId)
          }
          val _tmpDueMinuteOfDay: Int?
          if (_stmt.isNull(_columnIndexOfDueMinuteOfDay)) {
            _tmpDueMinuteOfDay = null
          } else {
            _tmpDueMinuteOfDay = _stmt.getLong(_columnIndexOfDueMinuteOfDay).toInt()
          }
          val _tmpIsFlagged: Boolean
          val _tmp_2: Int
          _tmp_2 = _stmt.getLong(_columnIndexOfIsFlagged).toInt()
          _tmpIsFlagged = _tmp_2 != 0
          val _tmpFlagColorHex: String
          _tmpFlagColorHex = _stmt.getText(_columnIndexOfFlagColorHex)
          val _tmpReminderAtMillis: Long?
          if (_stmt.isNull(_columnIndexOfReminderAtMillis)) {
            _tmpReminderAtMillis = null
          } else {
            _tmpReminderAtMillis = _stmt.getLong(_columnIndexOfReminderAtMillis)
          }
          val _tmpReminderOffsetMinutes: Int?
          if (_stmt.isNull(_columnIndexOfReminderOffsetMinutes)) {
            _tmpReminderOffsetMinutes = null
          } else {
            _tmpReminderOffsetMinutes = _stmt.getLong(_columnIndexOfReminderOffsetMinutes).toInt()
          }
          val _tmpNotes: String
          _tmpNotes = _stmt.getText(_columnIndexOfNotes)
          val _tmpParentTaskId: Long?
          if (_stmt.isNull(_columnIndexOfParentTaskId)) {
            _tmpParentTaskId = null
          } else {
            _tmpParentTaskId = _stmt.getLong(_columnIndexOfParentTaskId)
          }
          _tmpTask = TaskEntity(_tmpId,_tmpTitle,_tmpPriority,_tmpDueEpochDay,_tmpIsCompleted,_tmpCompletedAt,_tmpCreatedAt,_tmpCategoryId,_tmpDueMinuteOfDay,_tmpIsFlagged,_tmpFlagColorHex,_tmpReminderAtMillis,_tmpReminderOffsetMinutes,_tmpNotes,_tmpParentTaskId)
          val _tmpCategory: TaskCategoryEntity?
          val _tmpKey_2: Long?
          if (_stmt.isNull(_columnIndexOfCategoryId)) {
            _tmpKey_2 = null
          } else {
            _tmpKey_2 = _stmt.getLong(_columnIndexOfCategoryId)
          }
          if (_tmpKey_2 != null) {
            _tmpCategory = _collectionCategory.get(_tmpKey_2)
          } else {
            _tmpCategory = null
          }
          val _tmpSubtasksCollection: MutableList<TaskSubTaskEntity>
          val _tmpKey_3: Long
          _tmpKey_3 = _stmt.getLong(_columnIndexOfId)
          _tmpSubtasksCollection = checkNotNull(_collectionSubtasks.get(_tmpKey_3))
          _item = TaskWithDetails(_tmpTask,_tmpCategory,_tmpSubtasksCollection)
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
        val _columnIndexOfCategoryId: Int = getColumnIndexOrThrow(_stmt, "categoryId")
        val _columnIndexOfDueMinuteOfDay: Int = getColumnIndexOrThrow(_stmt, "dueMinuteOfDay")
        val _columnIndexOfIsFlagged: Int = getColumnIndexOrThrow(_stmt, "isFlagged")
        val _columnIndexOfFlagColorHex: Int = getColumnIndexOrThrow(_stmt, "flagColorHex")
        val _columnIndexOfReminderAtMillis: Int = getColumnIndexOrThrow(_stmt, "reminderAtMillis")
        val _columnIndexOfReminderOffsetMinutes: Int = getColumnIndexOrThrow(_stmt, "reminderOffsetMinutes")
        val _columnIndexOfNotes: Int = getColumnIndexOrThrow(_stmt, "notes")
        val _columnIndexOfParentTaskId: Int = getColumnIndexOrThrow(_stmt, "parentTaskId")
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
          val _tmpCategoryId: Long?
          if (_stmt.isNull(_columnIndexOfCategoryId)) {
            _tmpCategoryId = null
          } else {
            _tmpCategoryId = _stmt.getLong(_columnIndexOfCategoryId)
          }
          val _tmpDueMinuteOfDay: Int?
          if (_stmt.isNull(_columnIndexOfDueMinuteOfDay)) {
            _tmpDueMinuteOfDay = null
          } else {
            _tmpDueMinuteOfDay = _stmt.getLong(_columnIndexOfDueMinuteOfDay).toInt()
          }
          val _tmpIsFlagged: Boolean
          val _tmp_2: Int
          _tmp_2 = _stmt.getLong(_columnIndexOfIsFlagged).toInt()
          _tmpIsFlagged = _tmp_2 != 0
          val _tmpFlagColorHex: String
          _tmpFlagColorHex = _stmt.getText(_columnIndexOfFlagColorHex)
          val _tmpReminderAtMillis: Long?
          if (_stmt.isNull(_columnIndexOfReminderAtMillis)) {
            _tmpReminderAtMillis = null
          } else {
            _tmpReminderAtMillis = _stmt.getLong(_columnIndexOfReminderAtMillis)
          }
          val _tmpReminderOffsetMinutes: Int?
          if (_stmt.isNull(_columnIndexOfReminderOffsetMinutes)) {
            _tmpReminderOffsetMinutes = null
          } else {
            _tmpReminderOffsetMinutes = _stmt.getLong(_columnIndexOfReminderOffsetMinutes).toInt()
          }
          val _tmpNotes: String
          _tmpNotes = _stmt.getText(_columnIndexOfNotes)
          val _tmpParentTaskId: Long?
          if (_stmt.isNull(_columnIndexOfParentTaskId)) {
            _tmpParentTaskId = null
          } else {
            _tmpParentTaskId = _stmt.getLong(_columnIndexOfParentTaskId)
          }
          _item = TaskEntity(_tmpId,_tmpTitle,_tmpPriority,_tmpDueEpochDay,_tmpIsCompleted,_tmpCompletedAt,_tmpCreatedAt,_tmpCategoryId,_tmpDueMinuteOfDay,_tmpIsFlagged,_tmpFlagColorHex,_tmpReminderAtMillis,_tmpReminderOffsetMinutes,_tmpNotes,_tmpParentTaskId)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun getTaskByIdOnce(taskId: Long): TaskEntity? {
    val _sql: String = "SELECT * FROM tasks WHERE id = ? LIMIT 1"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, taskId)
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfTitle: Int = getColumnIndexOrThrow(_stmt, "title")
        val _columnIndexOfPriority: Int = getColumnIndexOrThrow(_stmt, "priority")
        val _columnIndexOfDueEpochDay: Int = getColumnIndexOrThrow(_stmt, "dueEpochDay")
        val _columnIndexOfIsCompleted: Int = getColumnIndexOrThrow(_stmt, "isCompleted")
        val _columnIndexOfCompletedAt: Int = getColumnIndexOrThrow(_stmt, "completedAt")
        val _columnIndexOfCreatedAt: Int = getColumnIndexOrThrow(_stmt, "createdAt")
        val _columnIndexOfCategoryId: Int = getColumnIndexOrThrow(_stmt, "categoryId")
        val _columnIndexOfDueMinuteOfDay: Int = getColumnIndexOrThrow(_stmt, "dueMinuteOfDay")
        val _columnIndexOfIsFlagged: Int = getColumnIndexOrThrow(_stmt, "isFlagged")
        val _columnIndexOfFlagColorHex: Int = getColumnIndexOrThrow(_stmt, "flagColorHex")
        val _columnIndexOfReminderAtMillis: Int = getColumnIndexOrThrow(_stmt, "reminderAtMillis")
        val _columnIndexOfReminderOffsetMinutes: Int = getColumnIndexOrThrow(_stmt, "reminderOffsetMinutes")
        val _columnIndexOfNotes: Int = getColumnIndexOrThrow(_stmt, "notes")
        val _columnIndexOfParentTaskId: Int = getColumnIndexOrThrow(_stmt, "parentTaskId")
        val _result: TaskEntity?
        if (_stmt.step()) {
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
          val _tmpCategoryId: Long?
          if (_stmt.isNull(_columnIndexOfCategoryId)) {
            _tmpCategoryId = null
          } else {
            _tmpCategoryId = _stmt.getLong(_columnIndexOfCategoryId)
          }
          val _tmpDueMinuteOfDay: Int?
          if (_stmt.isNull(_columnIndexOfDueMinuteOfDay)) {
            _tmpDueMinuteOfDay = null
          } else {
            _tmpDueMinuteOfDay = _stmt.getLong(_columnIndexOfDueMinuteOfDay).toInt()
          }
          val _tmpIsFlagged: Boolean
          val _tmp_2: Int
          _tmp_2 = _stmt.getLong(_columnIndexOfIsFlagged).toInt()
          _tmpIsFlagged = _tmp_2 != 0
          val _tmpFlagColorHex: String
          _tmpFlagColorHex = _stmt.getText(_columnIndexOfFlagColorHex)
          val _tmpReminderAtMillis: Long?
          if (_stmt.isNull(_columnIndexOfReminderAtMillis)) {
            _tmpReminderAtMillis = null
          } else {
            _tmpReminderAtMillis = _stmt.getLong(_columnIndexOfReminderAtMillis)
          }
          val _tmpReminderOffsetMinutes: Int?
          if (_stmt.isNull(_columnIndexOfReminderOffsetMinutes)) {
            _tmpReminderOffsetMinutes = null
          } else {
            _tmpReminderOffsetMinutes = _stmt.getLong(_columnIndexOfReminderOffsetMinutes).toInt()
          }
          val _tmpNotes: String
          _tmpNotes = _stmt.getText(_columnIndexOfNotes)
          val _tmpParentTaskId: Long?
          if (_stmt.isNull(_columnIndexOfParentTaskId)) {
            _tmpParentTaskId = null
          } else {
            _tmpParentTaskId = _stmt.getLong(_columnIndexOfParentTaskId)
          }
          _result = TaskEntity(_tmpId,_tmpTitle,_tmpPriority,_tmpDueEpochDay,_tmpIsCompleted,_tmpCompletedAt,_tmpCreatedAt,_tmpCategoryId,_tmpDueMinuteOfDay,_tmpIsFlagged,_tmpFlagColorHex,_tmpReminderAtMillis,_tmpReminderOffsetMinutes,_tmpNotes,_tmpParentTaskId)
        } else {
          _result = null
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun getPendingTasksWithRemindersOnce(): List<TaskEntity> {
    val _sql: String = "SELECT * FROM tasks WHERE isCompleted = 0 AND reminderAtMillis IS NOT NULL"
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
        val _columnIndexOfCategoryId: Int = getColumnIndexOrThrow(_stmt, "categoryId")
        val _columnIndexOfDueMinuteOfDay: Int = getColumnIndexOrThrow(_stmt, "dueMinuteOfDay")
        val _columnIndexOfIsFlagged: Int = getColumnIndexOrThrow(_stmt, "isFlagged")
        val _columnIndexOfFlagColorHex: Int = getColumnIndexOrThrow(_stmt, "flagColorHex")
        val _columnIndexOfReminderAtMillis: Int = getColumnIndexOrThrow(_stmt, "reminderAtMillis")
        val _columnIndexOfReminderOffsetMinutes: Int = getColumnIndexOrThrow(_stmt, "reminderOffsetMinutes")
        val _columnIndexOfNotes: Int = getColumnIndexOrThrow(_stmt, "notes")
        val _columnIndexOfParentTaskId: Int = getColumnIndexOrThrow(_stmt, "parentTaskId")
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
          val _tmpCategoryId: Long?
          if (_stmt.isNull(_columnIndexOfCategoryId)) {
            _tmpCategoryId = null
          } else {
            _tmpCategoryId = _stmt.getLong(_columnIndexOfCategoryId)
          }
          val _tmpDueMinuteOfDay: Int?
          if (_stmt.isNull(_columnIndexOfDueMinuteOfDay)) {
            _tmpDueMinuteOfDay = null
          } else {
            _tmpDueMinuteOfDay = _stmt.getLong(_columnIndexOfDueMinuteOfDay).toInt()
          }
          val _tmpIsFlagged: Boolean
          val _tmp_2: Int
          _tmp_2 = _stmt.getLong(_columnIndexOfIsFlagged).toInt()
          _tmpIsFlagged = _tmp_2 != 0
          val _tmpFlagColorHex: String
          _tmpFlagColorHex = _stmt.getText(_columnIndexOfFlagColorHex)
          val _tmpReminderAtMillis: Long?
          if (_stmt.isNull(_columnIndexOfReminderAtMillis)) {
            _tmpReminderAtMillis = null
          } else {
            _tmpReminderAtMillis = _stmt.getLong(_columnIndexOfReminderAtMillis)
          }
          val _tmpReminderOffsetMinutes: Int?
          if (_stmt.isNull(_columnIndexOfReminderOffsetMinutes)) {
            _tmpReminderOffsetMinutes = null
          } else {
            _tmpReminderOffsetMinutes = _stmt.getLong(_columnIndexOfReminderOffsetMinutes).toInt()
          }
          val _tmpNotes: String
          _tmpNotes = _stmt.getText(_columnIndexOfNotes)
          val _tmpParentTaskId: Long?
          if (_stmt.isNull(_columnIndexOfParentTaskId)) {
            _tmpParentTaskId = null
          } else {
            _tmpParentTaskId = _stmt.getLong(_columnIndexOfParentTaskId)
          }
          _item = TaskEntity(_tmpId,_tmpTitle,_tmpPriority,_tmpDueEpochDay,_tmpIsCompleted,_tmpCompletedAt,_tmpCreatedAt,_tmpCategoryId,_tmpDueMinuteOfDay,_tmpIsFlagged,_tmpFlagColorHex,_tmpReminderAtMillis,_tmpReminderOffsetMinutes,_tmpNotes,_tmpParentTaskId)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override fun observeTaskSubTasks(): Flow<List<TaskSubTaskEntity>> {
    val _sql: String = "SELECT * FROM task_subtasks ORDER BY taskId ASC, position ASC, id ASC"
    return createFlow(__db, false, arrayOf("task_subtasks")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfTaskId: Int = getColumnIndexOrThrow(_stmt, "taskId")
        val _columnIndexOfTitle: Int = getColumnIndexOrThrow(_stmt, "title")
        val _columnIndexOfPosition: Int = getColumnIndexOrThrow(_stmt, "position")
        val _columnIndexOfIsCompleted: Int = getColumnIndexOrThrow(_stmt, "isCompleted")
        val _columnIndexOfCreatedAt: Int = getColumnIndexOrThrow(_stmt, "createdAt")
        val _result: MutableList<TaskSubTaskEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: TaskSubTaskEntity
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpTaskId: Long
          _tmpTaskId = _stmt.getLong(_columnIndexOfTaskId)
          val _tmpTitle: String
          _tmpTitle = _stmt.getText(_columnIndexOfTitle)
          val _tmpPosition: Int
          _tmpPosition = _stmt.getLong(_columnIndexOfPosition).toInt()
          val _tmpIsCompleted: Boolean
          val _tmp: Int
          _tmp = _stmt.getLong(_columnIndexOfIsCompleted).toInt()
          _tmpIsCompleted = _tmp != 0
          val _tmpCreatedAt: Long
          _tmpCreatedAt = _stmt.getLong(_columnIndexOfCreatedAt)
          _item = TaskSubTaskEntity(_tmpId,_tmpTaskId,_tmpTitle,_tmpPosition,_tmpIsCompleted,_tmpCreatedAt)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun getSubTasksForTaskOnce(taskId: Long): List<TaskSubTaskEntity> {
    val _sql: String = "SELECT * FROM task_subtasks WHERE taskId = ? ORDER BY position ASC, id ASC"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, taskId)
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfTaskId: Int = getColumnIndexOrThrow(_stmt, "taskId")
        val _columnIndexOfTitle: Int = getColumnIndexOrThrow(_stmt, "title")
        val _columnIndexOfPosition: Int = getColumnIndexOrThrow(_stmt, "position")
        val _columnIndexOfIsCompleted: Int = getColumnIndexOrThrow(_stmt, "isCompleted")
        val _columnIndexOfCreatedAt: Int = getColumnIndexOrThrow(_stmt, "createdAt")
        val _result: MutableList<TaskSubTaskEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: TaskSubTaskEntity
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpTaskId: Long
          _tmpTaskId = _stmt.getLong(_columnIndexOfTaskId)
          val _tmpTitle: String
          _tmpTitle = _stmt.getText(_columnIndexOfTitle)
          val _tmpPosition: Int
          _tmpPosition = _stmt.getLong(_columnIndexOfPosition).toInt()
          val _tmpIsCompleted: Boolean
          val _tmp: Int
          _tmp = _stmt.getLong(_columnIndexOfIsCompleted).toInt()
          _tmpIsCompleted = _tmp != 0
          val _tmpCreatedAt: Long
          _tmpCreatedAt = _stmt.getLong(_columnIndexOfCreatedAt)
          _item = TaskSubTaskEntity(_tmpId,_tmpTaskId,_tmpTitle,_tmpPosition,_tmpIsCompleted,_tmpCreatedAt)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun getAllTaskSubTasksOnce(): List<TaskSubTaskEntity> {
    val _sql: String = "SELECT * FROM task_subtasks ORDER BY taskId ASC, position ASC, id ASC"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfTaskId: Int = getColumnIndexOrThrow(_stmt, "taskId")
        val _columnIndexOfTitle: Int = getColumnIndexOrThrow(_stmt, "title")
        val _columnIndexOfPosition: Int = getColumnIndexOrThrow(_stmt, "position")
        val _columnIndexOfIsCompleted: Int = getColumnIndexOrThrow(_stmt, "isCompleted")
        val _columnIndexOfCreatedAt: Int = getColumnIndexOrThrow(_stmt, "createdAt")
        val _result: MutableList<TaskSubTaskEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: TaskSubTaskEntity
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpTaskId: Long
          _tmpTaskId = _stmt.getLong(_columnIndexOfTaskId)
          val _tmpTitle: String
          _tmpTitle = _stmt.getText(_columnIndexOfTitle)
          val _tmpPosition: Int
          _tmpPosition = _stmt.getLong(_columnIndexOfPosition).toInt()
          val _tmpIsCompleted: Boolean
          val _tmp: Int
          _tmp = _stmt.getLong(_columnIndexOfIsCompleted).toInt()
          _tmpIsCompleted = _tmp != 0
          val _tmpCreatedAt: Long
          _tmpCreatedAt = _stmt.getLong(_columnIndexOfCreatedAt)
          _item = TaskSubTaskEntity(_tmpId,_tmpTaskId,_tmpTitle,_tmpPosition,_tmpIsCompleted,_tmpCreatedAt)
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

  public override suspend fun reassignTaskCategory(oldCategoryId: Long, newCategoryId: Long?) {
    val _sql: String = "UPDATE tasks SET categoryId = ? WHERE categoryId = ?"
    return performSuspending(__db, false, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        if (newCategoryId == null) {
          _stmt.bindNull(_argIndex)
        } else {
          _stmt.bindLong(_argIndex, newCategoryId)
        }
        _argIndex = 2
        _stmt.bindLong(_argIndex, oldCategoryId)
        _stmt.step()
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun deleteTaskCategoryById(categoryId: Long) {
    val _sql: String = "DELETE FROM task_categories WHERE id = ?"
    return performSuspending(__db, false, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, categoryId)
        _stmt.step()
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun clearCustomTaskCategories() {
    val _sql: String = "DELETE FROM task_categories WHERE isSystemSeed = 0"
    return performSuspending(__db, false, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        _stmt.step()
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun deleteTasksByIds(taskIds: List<Long>) {
    val _stringBuilder: StringBuilder = StringBuilder()
    _stringBuilder.append("DELETE FROM tasks WHERE id IN (")
    val _inputSize: Int = taskIds.size
    appendPlaceholders(_stringBuilder, _inputSize)
    _stringBuilder.append(")")
    val _sql: String = _stringBuilder.toString()
    return performSuspending(__db, false, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        for (_item: Long in taskIds) {
          _stmt.bindLong(_argIndex, _item)
          _argIndex++
        }
        _stmt.step()
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun setTasksCompletedByIds(
    taskIds: List<Long>,
    completed: Boolean,
    completedAt: Long?,
  ) {
    val _stringBuilder: StringBuilder = StringBuilder()
    _stringBuilder.append("UPDATE tasks SET isCompleted = ")
    _stringBuilder.append("?")
    _stringBuilder.append(", completedAt = ")
    _stringBuilder.append("?")
    _stringBuilder.append(" WHERE id IN (")
    val _inputSize: Int = taskIds.size
    appendPlaceholders(_stringBuilder, _inputSize)
    _stringBuilder.append(")")
    val _sql: String = _stringBuilder.toString()
    return performSuspending(__db, false, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        val _tmp: Int = if (completed) 1 else 0
        _stmt.bindLong(_argIndex, _tmp.toLong())
        _argIndex = 2
        if (completedAt == null) {
          _stmt.bindNull(_argIndex)
        } else {
          _stmt.bindLong(_argIndex, completedAt)
        }
        _argIndex = 3
        for (_item: Long in taskIds) {
          _stmt.bindLong(_argIndex, _item)
          _argIndex++
        }
        _stmt.step()
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun setTasksFlaggedByIds(taskIds: List<Long>, flagged: Boolean) {
    val _stringBuilder: StringBuilder = StringBuilder()
    _stringBuilder.append("UPDATE tasks SET isFlagged = ")
    _stringBuilder.append("?")
    _stringBuilder.append(" WHERE id IN (")
    val _inputSize: Int = taskIds.size
    appendPlaceholders(_stringBuilder, _inputSize)
    _stringBuilder.append(")")
    val _sql: String = _stringBuilder.toString()
    return performSuspending(__db, false, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        val _tmp: Int = if (flagged) 1 else 0
        _stmt.bindLong(_argIndex, _tmp.toLong())
        _argIndex = 2
        for (_item: Long in taskIds) {
          _stmt.bindLong(_argIndex, _item)
          _argIndex++
        }
        _stmt.step()
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun setTasksCategoryByIds(taskIds: List<Long>, categoryId: Long?) {
    val _stringBuilder: StringBuilder = StringBuilder()
    _stringBuilder.append("UPDATE tasks SET categoryId = ")
    _stringBuilder.append("?")
    _stringBuilder.append(" WHERE id IN (")
    val _inputSize: Int = taskIds.size
    appendPlaceholders(_stringBuilder, _inputSize)
    _stringBuilder.append(")")
    val _sql: String = _stringBuilder.toString()
    return performSuspending(__db, false, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        if (categoryId == null) {
          _stmt.bindNull(_argIndex)
        } else {
          _stmt.bindLong(_argIndex, categoryId)
        }
        _argIndex = 2
        for (_item: Long in taskIds) {
          _stmt.bindLong(_argIndex, _item)
          _argIndex++
        }
        _stmt.step()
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

  public override suspend fun deleteTaskSubTasksForTask(taskId: Long) {
    val _sql: String = "DELETE FROM task_subtasks WHERE taskId = ?"
    return performSuspending(__db, false, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, taskId)
        _stmt.step()
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun clearTaskSubTasks() {
    val _sql: String = "DELETE FROM task_subtasks"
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

  private fun __fetchRelationshiptaskCategoriesAscomAstraAppDataLocalEntityTaskCategoryEntity(_connection: SQLiteConnection, _map: LongSparseArray<TaskCategoryEntity?>) {
    if (_map.isEmpty()) {
      return
    }
    if (_map.size() > 999) {
      recursiveFetchLongSparseArray(_map, false) { _tmpMap ->
        __fetchRelationshiptaskCategoriesAscomAstraAppDataLocalEntityTaskCategoryEntity(_connection, _tmpMap)
      }
      return
    }
    val _stringBuilder: StringBuilder = StringBuilder()
    _stringBuilder.append("SELECT `id`,`name`,`colorHex`,`position`,`isSystemSeed` FROM `task_categories` WHERE `id` IN (")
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
      val _itemKeyIndex: Int = getColumnIndex(_stmt, "id")
      if (_itemKeyIndex == -1) {
        return
      }
      val _columnIndexOfId: Int = 0
      val _columnIndexOfName: Int = 1
      val _columnIndexOfColorHex: Int = 2
      val _columnIndexOfPosition: Int = 3
      val _columnIndexOfIsSystemSeed: Int = 4
      while (_stmt.step()) {
        val _tmpKey: Long
        _tmpKey = _stmt.getLong(_itemKeyIndex)
        if (_map.containsKey(_tmpKey)) {
          val _item_1: TaskCategoryEntity?
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpName: String
          _tmpName = _stmt.getText(_columnIndexOfName)
          val _tmpColorHex: String
          _tmpColorHex = _stmt.getText(_columnIndexOfColorHex)
          val _tmpPosition: Int
          _tmpPosition = _stmt.getLong(_columnIndexOfPosition).toInt()
          val _tmpIsSystemSeed: Boolean
          val _tmp: Int
          _tmp = _stmt.getLong(_columnIndexOfIsSystemSeed).toInt()
          _tmpIsSystemSeed = _tmp != 0
          _item_1 = TaskCategoryEntity(_tmpId,_tmpName,_tmpColorHex,_tmpPosition,_tmpIsSystemSeed)
          _map.put(_tmpKey, _item_1)
        }
      }
    } finally {
      _stmt.close()
    }
  }

  private fun __fetchRelationshiptaskSubtasksAscomAstraAppDataLocalEntityTaskSubTaskEntity(_connection: SQLiteConnection, _map: LongSparseArray<MutableList<TaskSubTaskEntity>>) {
    if (_map.isEmpty()) {
      return
    }
    if (_map.size() > 999) {
      recursiveFetchLongSparseArray(_map, true) { _tmpMap ->
        __fetchRelationshiptaskSubtasksAscomAstraAppDataLocalEntityTaskSubTaskEntity(_connection, _tmpMap)
      }
      return
    }
    val _stringBuilder: StringBuilder = StringBuilder()
    _stringBuilder.append("SELECT `id`,`taskId`,`title`,`position`,`isCompleted`,`createdAt` FROM `task_subtasks` WHERE `taskId` IN (")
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
      val _itemKeyIndex: Int = getColumnIndex(_stmt, "taskId")
      if (_itemKeyIndex == -1) {
        return
      }
      val _columnIndexOfId: Int = 0
      val _columnIndexOfTaskId: Int = 1
      val _columnIndexOfTitle: Int = 2
      val _columnIndexOfPosition: Int = 3
      val _columnIndexOfIsCompleted: Int = 4
      val _columnIndexOfCreatedAt: Int = 5
      while (_stmt.step()) {
        val _tmpKey: Long
        _tmpKey = _stmt.getLong(_itemKeyIndex)
        val _tmpRelation: MutableList<TaskSubTaskEntity>? = _map.get(_tmpKey)
        if (_tmpRelation != null) {
          val _item_1: TaskSubTaskEntity
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpTaskId: Long
          _tmpTaskId = _stmt.getLong(_columnIndexOfTaskId)
          val _tmpTitle: String
          _tmpTitle = _stmt.getText(_columnIndexOfTitle)
          val _tmpPosition: Int
          _tmpPosition = _stmt.getLong(_columnIndexOfPosition).toInt()
          val _tmpIsCompleted: Boolean
          val _tmp: Int
          _tmp = _stmt.getLong(_columnIndexOfIsCompleted).toInt()
          _tmpIsCompleted = _tmp != 0
          val _tmpCreatedAt: Long
          _tmpCreatedAt = _stmt.getLong(_columnIndexOfCreatedAt)
          _item_1 = TaskSubTaskEntity(_tmpId,_tmpTaskId,_tmpTitle,_tmpPosition,_tmpIsCompleted,_tmpCreatedAt)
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
