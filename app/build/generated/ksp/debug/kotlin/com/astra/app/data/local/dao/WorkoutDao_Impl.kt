package com.astra.app.`data`.local.dao

import androidx.room.EntityDeleteOrUpdateAdapter
import androidx.room.EntityInsertAdapter
import androidx.room.RoomDatabase
import androidx.room.coroutines.createFlow
import androidx.room.util.getColumnIndexOrThrow
import androidx.room.util.performInTransactionSuspending
import androidx.room.util.performSuspending
import androidx.sqlite.SQLiteStatement
import com.astra.app.`data`.local.Converters
import com.astra.app.`data`.local.entity.ExerciseEntity
import com.astra.app.`data`.local.entity.WorkoutPlanEntity
import com.astra.app.`data`.local.entity.WorkoutSessionEntity
import com.astra.app.`data`.local.entity.WorkoutSetEntity
import com.astra.app.`data`.model.MuscleGroup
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
public class WorkoutDao_Impl(
  __db: RoomDatabase,
) : WorkoutDao {
  private val __db: RoomDatabase

  private val __insertAdapterOfExerciseEntity: EntityInsertAdapter<ExerciseEntity>

  private val __converters: Converters = Converters()

  private val __insertAdapterOfWorkoutPlanEntity: EntityInsertAdapter<WorkoutPlanEntity>

  private val __insertAdapterOfWorkoutSessionEntity: EntityInsertAdapter<WorkoutSessionEntity>

  private val __insertAdapterOfWorkoutSetEntity: EntityInsertAdapter<WorkoutSetEntity>

  private val __deleteAdapterOfWorkoutPlanEntity: EntityDeleteOrUpdateAdapter<WorkoutPlanEntity>

  private val __deleteAdapterOfWorkoutSessionEntity:
      EntityDeleteOrUpdateAdapter<WorkoutSessionEntity>

  private val __deleteAdapterOfWorkoutSetEntity: EntityDeleteOrUpdateAdapter<WorkoutSetEntity>

  private val __updateAdapterOfExerciseEntity: EntityDeleteOrUpdateAdapter<ExerciseEntity>

  private val __updateAdapterOfWorkoutSessionEntity:
      EntityDeleteOrUpdateAdapter<WorkoutSessionEntity>

  private val __updateAdapterOfWorkoutSetEntity: EntityDeleteOrUpdateAdapter<WorkoutSetEntity>
  init {
    this.__db = __db
    this.__insertAdapterOfExerciseEntity = object : EntityInsertAdapter<ExerciseEntity>() {
      protected override fun createQuery(): String = "INSERT OR REPLACE INTO `exercises` (`id`,`name`,`muscleGroup`,`equipment`,`formCue`,`isBodyweight`,`gifUrl`,`videoUrl`,`localGifPath`,`instructions`) VALUES (nullif(?, 0),?,?,?,?,?,?,?,?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: ExerciseEntity) {
        statement.bindLong(1, entity.id)
        statement.bindText(2, entity.name)
        val _tmp: String = __converters.fromMuscleGroup(entity.muscleGroup)
        statement.bindText(3, _tmp)
        statement.bindText(4, entity.equipment)
        statement.bindText(5, entity.formCue)
        val _tmp_1: Int = if (entity.isBodyweight) 1 else 0
        statement.bindLong(6, _tmp_1.toLong())
        statement.bindText(7, entity.gifUrl)
        statement.bindText(8, entity.videoUrl)
        statement.bindText(9, entity.localGifPath)
        statement.bindText(10, entity.instructions)
      }
    }
    this.__insertAdapterOfWorkoutPlanEntity = object : EntityInsertAdapter<WorkoutPlanEntity>() {
      protected override fun createQuery(): String = "INSERT OR REPLACE INTO `workout_plans` (`id`,`name`,`subtitle`,`exerciseNamesCsv`,`isHomeFriendly`) VALUES (nullif(?, 0),?,?,?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: WorkoutPlanEntity) {
        statement.bindLong(1, entity.id)
        statement.bindText(2, entity.name)
        statement.bindText(3, entity.subtitle)
        statement.bindText(4, entity.exerciseNamesCsv)
        val _tmp: Int = if (entity.isHomeFriendly) 1 else 0
        statement.bindLong(5, _tmp.toLong())
      }
    }
    this.__insertAdapterOfWorkoutSessionEntity = object : EntityInsertAdapter<WorkoutSessionEntity>() {
      protected override fun createQuery(): String = "INSERT OR REPLACE INTO `workout_sessions` (`id`,`dateEpochDay`,`title`,`startedAt`,`completedAt`,`notes`) VALUES (nullif(?, 0),?,?,?,?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: WorkoutSessionEntity) {
        statement.bindLong(1, entity.id)
        statement.bindLong(2, entity.dateEpochDay)
        statement.bindText(3, entity.title)
        statement.bindLong(4, entity.startedAt)
        val _tmpCompletedAt: Long? = entity.completedAt
        if (_tmpCompletedAt == null) {
          statement.bindNull(5)
        } else {
          statement.bindLong(5, _tmpCompletedAt)
        }
        statement.bindText(6, entity.notes)
      }
    }
    this.__insertAdapterOfWorkoutSetEntity = object : EntityInsertAdapter<WorkoutSetEntity>() {
      protected override fun createQuery(): String = "INSERT OR REPLACE INTO `workout_sets` (`id`,`sessionId`,`exerciseId`,`exerciseName`,`muscleGroup`,`setNumber`,`reps`,`weightKg`,`rpe`,`isPersonalRecord`,`loggedAt`) VALUES (nullif(?, 0),?,?,?,?,?,?,?,?,?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: WorkoutSetEntity) {
        statement.bindLong(1, entity.id)
        statement.bindLong(2, entity.sessionId)
        statement.bindLong(3, entity.exerciseId)
        statement.bindText(4, entity.exerciseName)
        val _tmp: String = __converters.fromMuscleGroup(entity.muscleGroup)
        statement.bindText(5, _tmp)
        statement.bindLong(6, entity.setNumber.toLong())
        statement.bindLong(7, entity.reps.toLong())
        statement.bindDouble(8, entity.weightKg)
        statement.bindDouble(9, entity.rpe)
        val _tmp_1: Int = if (entity.isPersonalRecord) 1 else 0
        statement.bindLong(10, _tmp_1.toLong())
        statement.bindLong(11, entity.loggedAt)
      }
    }
    this.__deleteAdapterOfWorkoutPlanEntity = object : EntityDeleteOrUpdateAdapter<WorkoutPlanEntity>() {
      protected override fun createQuery(): String = "DELETE FROM `workout_plans` WHERE `id` = ?"

      protected override fun bind(statement: SQLiteStatement, entity: WorkoutPlanEntity) {
        statement.bindLong(1, entity.id)
      }
    }
    this.__deleteAdapterOfWorkoutSessionEntity = object : EntityDeleteOrUpdateAdapter<WorkoutSessionEntity>() {
      protected override fun createQuery(): String = "DELETE FROM `workout_sessions` WHERE `id` = ?"

      protected override fun bind(statement: SQLiteStatement, entity: WorkoutSessionEntity) {
        statement.bindLong(1, entity.id)
      }
    }
    this.__deleteAdapterOfWorkoutSetEntity = object : EntityDeleteOrUpdateAdapter<WorkoutSetEntity>() {
      protected override fun createQuery(): String = "DELETE FROM `workout_sets` WHERE `id` = ?"

      protected override fun bind(statement: SQLiteStatement, entity: WorkoutSetEntity) {
        statement.bindLong(1, entity.id)
      }
    }
    this.__updateAdapterOfExerciseEntity = object : EntityDeleteOrUpdateAdapter<ExerciseEntity>() {
      protected override fun createQuery(): String = "UPDATE OR ABORT `exercises` SET `id` = ?,`name` = ?,`muscleGroup` = ?,`equipment` = ?,`formCue` = ?,`isBodyweight` = ?,`gifUrl` = ?,`videoUrl` = ?,`localGifPath` = ?,`instructions` = ? WHERE `id` = ?"

      protected override fun bind(statement: SQLiteStatement, entity: ExerciseEntity) {
        statement.bindLong(1, entity.id)
        statement.bindText(2, entity.name)
        val _tmp: String = __converters.fromMuscleGroup(entity.muscleGroup)
        statement.bindText(3, _tmp)
        statement.bindText(4, entity.equipment)
        statement.bindText(5, entity.formCue)
        val _tmp_1: Int = if (entity.isBodyweight) 1 else 0
        statement.bindLong(6, _tmp_1.toLong())
        statement.bindText(7, entity.gifUrl)
        statement.bindText(8, entity.videoUrl)
        statement.bindText(9, entity.localGifPath)
        statement.bindText(10, entity.instructions)
        statement.bindLong(11, entity.id)
      }
    }
    this.__updateAdapterOfWorkoutSessionEntity = object : EntityDeleteOrUpdateAdapter<WorkoutSessionEntity>() {
      protected override fun createQuery(): String = "UPDATE OR ABORT `workout_sessions` SET `id` = ?,`dateEpochDay` = ?,`title` = ?,`startedAt` = ?,`completedAt` = ?,`notes` = ? WHERE `id` = ?"

      protected override fun bind(statement: SQLiteStatement, entity: WorkoutSessionEntity) {
        statement.bindLong(1, entity.id)
        statement.bindLong(2, entity.dateEpochDay)
        statement.bindText(3, entity.title)
        statement.bindLong(4, entity.startedAt)
        val _tmpCompletedAt: Long? = entity.completedAt
        if (_tmpCompletedAt == null) {
          statement.bindNull(5)
        } else {
          statement.bindLong(5, _tmpCompletedAt)
        }
        statement.bindText(6, entity.notes)
        statement.bindLong(7, entity.id)
      }
    }
    this.__updateAdapterOfWorkoutSetEntity = object : EntityDeleteOrUpdateAdapter<WorkoutSetEntity>() {
      protected override fun createQuery(): String = "UPDATE OR ABORT `workout_sets` SET `id` = ?,`sessionId` = ?,`exerciseId` = ?,`exerciseName` = ?,`muscleGroup` = ?,`setNumber` = ?,`reps` = ?,`weightKg` = ?,`rpe` = ?,`isPersonalRecord` = ?,`loggedAt` = ? WHERE `id` = ?"

      protected override fun bind(statement: SQLiteStatement, entity: WorkoutSetEntity) {
        statement.bindLong(1, entity.id)
        statement.bindLong(2, entity.sessionId)
        statement.bindLong(3, entity.exerciseId)
        statement.bindText(4, entity.exerciseName)
        val _tmp: String = __converters.fromMuscleGroup(entity.muscleGroup)
        statement.bindText(5, _tmp)
        statement.bindLong(6, entity.setNumber.toLong())
        statement.bindLong(7, entity.reps.toLong())
        statement.bindDouble(8, entity.weightKg)
        statement.bindDouble(9, entity.rpe)
        val _tmp_1: Int = if (entity.isPersonalRecord) 1 else 0
        statement.bindLong(10, _tmp_1.toLong())
        statement.bindLong(11, entity.loggedAt)
        statement.bindLong(12, entity.id)
      }
    }
  }

  public override suspend fun insertExercises(exercises: List<ExerciseEntity>): Unit = performSuspending(__db, false, true) { _connection ->
    __insertAdapterOfExerciseEntity.insert(_connection, exercises)
  }

  public override suspend fun insertExercise(exercise: ExerciseEntity): Long = performSuspending(__db, false, true) { _connection ->
    val _result: Long = __insertAdapterOfExerciseEntity.insertAndReturnId(_connection, exercise)
    _result
  }

  public override suspend fun insertWorkoutPlans(plans: List<WorkoutPlanEntity>): Unit = performSuspending(__db, false, true) { _connection ->
    __insertAdapterOfWorkoutPlanEntity.insert(_connection, plans)
  }

  public override suspend fun insertWorkoutPlan(plan: WorkoutPlanEntity): Long = performSuspending(__db, false, true) { _connection ->
    val _result: Long = __insertAdapterOfWorkoutPlanEntity.insertAndReturnId(_connection, plan)
    _result
  }

  public override suspend fun insertSession(session: WorkoutSessionEntity): Long = performSuspending(__db, false, true) { _connection ->
    val _result: Long = __insertAdapterOfWorkoutSessionEntity.insertAndReturnId(_connection, session)
    _result
  }

  public override suspend fun insertSet(`set`: WorkoutSetEntity): Long = performSuspending(__db, false, true) { _connection ->
    val _result: Long = __insertAdapterOfWorkoutSetEntity.insertAndReturnId(_connection, set)
    _result
  }

  public override suspend fun deleteWorkoutPlan(plan: WorkoutPlanEntity): Unit = performSuspending(__db, false, true) { _connection ->
    __deleteAdapterOfWorkoutPlanEntity.handle(_connection, plan)
  }

  public override suspend fun deleteSession(session: WorkoutSessionEntity): Unit = performSuspending(__db, false, true) { _connection ->
    __deleteAdapterOfWorkoutSessionEntity.handle(_connection, session)
  }

  public override suspend fun deleteSet(`set`: WorkoutSetEntity): Unit = performSuspending(__db, false, true) { _connection ->
    __deleteAdapterOfWorkoutSetEntity.handle(_connection, set)
  }

  public override suspend fun updateExercise(exercise: ExerciseEntity): Unit = performSuspending(__db, false, true) { _connection ->
    __updateAdapterOfExerciseEntity.handle(_connection, exercise)
  }

  public override suspend fun updateSession(session: WorkoutSessionEntity): Unit = performSuspending(__db, false, true) { _connection ->
    __updateAdapterOfWorkoutSessionEntity.handle(_connection, session)
  }

  public override suspend fun updateSet(`set`: WorkoutSetEntity): Unit = performSuspending(__db, false, true) { _connection ->
    __updateAdapterOfWorkoutSetEntity.handle(_connection, set)
  }

  public override suspend fun deleteSessionAndSets(session: WorkoutSessionEntity): Unit = performInTransactionSuspending(__db) {
    super@WorkoutDao_Impl.deleteSessionAndSets(session)
  }

  public override fun observeExercises(): Flow<List<ExerciseEntity>> {
    val _sql: String = "SELECT * FROM exercises ORDER BY muscleGroup ASC, name ASC"
    return createFlow(__db, false, arrayOf("exercises")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfName: Int = getColumnIndexOrThrow(_stmt, "name")
        val _columnIndexOfMuscleGroup: Int = getColumnIndexOrThrow(_stmt, "muscleGroup")
        val _columnIndexOfEquipment: Int = getColumnIndexOrThrow(_stmt, "equipment")
        val _columnIndexOfFormCue: Int = getColumnIndexOrThrow(_stmt, "formCue")
        val _columnIndexOfIsBodyweight: Int = getColumnIndexOrThrow(_stmt, "isBodyweight")
        val _columnIndexOfGifUrl: Int = getColumnIndexOrThrow(_stmt, "gifUrl")
        val _columnIndexOfVideoUrl: Int = getColumnIndexOrThrow(_stmt, "videoUrl")
        val _columnIndexOfLocalGifPath: Int = getColumnIndexOrThrow(_stmt, "localGifPath")
        val _columnIndexOfInstructions: Int = getColumnIndexOrThrow(_stmt, "instructions")
        val _result: MutableList<ExerciseEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: ExerciseEntity
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpName: String
          _tmpName = _stmt.getText(_columnIndexOfName)
          val _tmpMuscleGroup: MuscleGroup
          val _tmp: String
          _tmp = _stmt.getText(_columnIndexOfMuscleGroup)
          _tmpMuscleGroup = __converters.toMuscleGroup(_tmp)
          val _tmpEquipment: String
          _tmpEquipment = _stmt.getText(_columnIndexOfEquipment)
          val _tmpFormCue: String
          _tmpFormCue = _stmt.getText(_columnIndexOfFormCue)
          val _tmpIsBodyweight: Boolean
          val _tmp_1: Int
          _tmp_1 = _stmt.getLong(_columnIndexOfIsBodyweight).toInt()
          _tmpIsBodyweight = _tmp_1 != 0
          val _tmpGifUrl: String
          _tmpGifUrl = _stmt.getText(_columnIndexOfGifUrl)
          val _tmpVideoUrl: String
          _tmpVideoUrl = _stmt.getText(_columnIndexOfVideoUrl)
          val _tmpLocalGifPath: String
          _tmpLocalGifPath = _stmt.getText(_columnIndexOfLocalGifPath)
          val _tmpInstructions: String
          _tmpInstructions = _stmt.getText(_columnIndexOfInstructions)
          _item = ExerciseEntity(_tmpId,_tmpName,_tmpMuscleGroup,_tmpEquipment,_tmpFormCue,_tmpIsBodyweight,_tmpGifUrl,_tmpVideoUrl,_tmpLocalGifPath,_tmpInstructions)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun getAllExercisesOnce(): List<ExerciseEntity> {
    val _sql: String = "SELECT * FROM exercises ORDER BY muscleGroup ASC, name ASC"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfName: Int = getColumnIndexOrThrow(_stmt, "name")
        val _columnIndexOfMuscleGroup: Int = getColumnIndexOrThrow(_stmt, "muscleGroup")
        val _columnIndexOfEquipment: Int = getColumnIndexOrThrow(_stmt, "equipment")
        val _columnIndexOfFormCue: Int = getColumnIndexOrThrow(_stmt, "formCue")
        val _columnIndexOfIsBodyweight: Int = getColumnIndexOrThrow(_stmt, "isBodyweight")
        val _columnIndexOfGifUrl: Int = getColumnIndexOrThrow(_stmt, "gifUrl")
        val _columnIndexOfVideoUrl: Int = getColumnIndexOrThrow(_stmt, "videoUrl")
        val _columnIndexOfLocalGifPath: Int = getColumnIndexOrThrow(_stmt, "localGifPath")
        val _columnIndexOfInstructions: Int = getColumnIndexOrThrow(_stmt, "instructions")
        val _result: MutableList<ExerciseEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: ExerciseEntity
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpName: String
          _tmpName = _stmt.getText(_columnIndexOfName)
          val _tmpMuscleGroup: MuscleGroup
          val _tmp: String
          _tmp = _stmt.getText(_columnIndexOfMuscleGroup)
          _tmpMuscleGroup = __converters.toMuscleGroup(_tmp)
          val _tmpEquipment: String
          _tmpEquipment = _stmt.getText(_columnIndexOfEquipment)
          val _tmpFormCue: String
          _tmpFormCue = _stmt.getText(_columnIndexOfFormCue)
          val _tmpIsBodyweight: Boolean
          val _tmp_1: Int
          _tmp_1 = _stmt.getLong(_columnIndexOfIsBodyweight).toInt()
          _tmpIsBodyweight = _tmp_1 != 0
          val _tmpGifUrl: String
          _tmpGifUrl = _stmt.getText(_columnIndexOfGifUrl)
          val _tmpVideoUrl: String
          _tmpVideoUrl = _stmt.getText(_columnIndexOfVideoUrl)
          val _tmpLocalGifPath: String
          _tmpLocalGifPath = _stmt.getText(_columnIndexOfLocalGifPath)
          val _tmpInstructions: String
          _tmpInstructions = _stmt.getText(_columnIndexOfInstructions)
          _item = ExerciseEntity(_tmpId,_tmpName,_tmpMuscleGroup,_tmpEquipment,_tmpFormCue,_tmpIsBodyweight,_tmpGifUrl,_tmpVideoUrl,_tmpLocalGifPath,_tmpInstructions)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun countExercises(): Int {
    val _sql: String = "SELECT COUNT(*) FROM exercises"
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

  public override suspend fun findExerciseByName(name: String): ExerciseEntity? {
    val _sql: String = "SELECT * FROM exercises WHERE name = ? LIMIT 1"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindText(_argIndex, name)
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfName: Int = getColumnIndexOrThrow(_stmt, "name")
        val _columnIndexOfMuscleGroup: Int = getColumnIndexOrThrow(_stmt, "muscleGroup")
        val _columnIndexOfEquipment: Int = getColumnIndexOrThrow(_stmt, "equipment")
        val _columnIndexOfFormCue: Int = getColumnIndexOrThrow(_stmt, "formCue")
        val _columnIndexOfIsBodyweight: Int = getColumnIndexOrThrow(_stmt, "isBodyweight")
        val _columnIndexOfGifUrl: Int = getColumnIndexOrThrow(_stmt, "gifUrl")
        val _columnIndexOfVideoUrl: Int = getColumnIndexOrThrow(_stmt, "videoUrl")
        val _columnIndexOfLocalGifPath: Int = getColumnIndexOrThrow(_stmt, "localGifPath")
        val _columnIndexOfInstructions: Int = getColumnIndexOrThrow(_stmt, "instructions")
        val _result: ExerciseEntity?
        if (_stmt.step()) {
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpName: String
          _tmpName = _stmt.getText(_columnIndexOfName)
          val _tmpMuscleGroup: MuscleGroup
          val _tmp: String
          _tmp = _stmt.getText(_columnIndexOfMuscleGroup)
          _tmpMuscleGroup = __converters.toMuscleGroup(_tmp)
          val _tmpEquipment: String
          _tmpEquipment = _stmt.getText(_columnIndexOfEquipment)
          val _tmpFormCue: String
          _tmpFormCue = _stmt.getText(_columnIndexOfFormCue)
          val _tmpIsBodyweight: Boolean
          val _tmp_1: Int
          _tmp_1 = _stmt.getLong(_columnIndexOfIsBodyweight).toInt()
          _tmpIsBodyweight = _tmp_1 != 0
          val _tmpGifUrl: String
          _tmpGifUrl = _stmt.getText(_columnIndexOfGifUrl)
          val _tmpVideoUrl: String
          _tmpVideoUrl = _stmt.getText(_columnIndexOfVideoUrl)
          val _tmpLocalGifPath: String
          _tmpLocalGifPath = _stmt.getText(_columnIndexOfLocalGifPath)
          val _tmpInstructions: String
          _tmpInstructions = _stmt.getText(_columnIndexOfInstructions)
          _result = ExerciseEntity(_tmpId,_tmpName,_tmpMuscleGroup,_tmpEquipment,_tmpFormCue,_tmpIsBodyweight,_tmpGifUrl,_tmpVideoUrl,_tmpLocalGifPath,_tmpInstructions)
        } else {
          _result = null
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override fun observeWorkoutPlans(): Flow<List<WorkoutPlanEntity>> {
    val _sql: String = "SELECT * FROM workout_plans ORDER BY id ASC"
    return createFlow(__db, false, arrayOf("workout_plans")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfName: Int = getColumnIndexOrThrow(_stmt, "name")
        val _columnIndexOfSubtitle: Int = getColumnIndexOrThrow(_stmt, "subtitle")
        val _columnIndexOfExerciseNamesCsv: Int = getColumnIndexOrThrow(_stmt, "exerciseNamesCsv")
        val _columnIndexOfIsHomeFriendly: Int = getColumnIndexOrThrow(_stmt, "isHomeFriendly")
        val _result: MutableList<WorkoutPlanEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: WorkoutPlanEntity
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpName: String
          _tmpName = _stmt.getText(_columnIndexOfName)
          val _tmpSubtitle: String
          _tmpSubtitle = _stmt.getText(_columnIndexOfSubtitle)
          val _tmpExerciseNamesCsv: String
          _tmpExerciseNamesCsv = _stmt.getText(_columnIndexOfExerciseNamesCsv)
          val _tmpIsHomeFriendly: Boolean
          val _tmp: Int
          _tmp = _stmt.getLong(_columnIndexOfIsHomeFriendly).toInt()
          _tmpIsHomeFriendly = _tmp != 0
          _item = WorkoutPlanEntity(_tmpId,_tmpName,_tmpSubtitle,_tmpExerciseNamesCsv,_tmpIsHomeFriendly)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun countWorkoutPlans(): Int {
    val _sql: String = "SELECT COUNT(*) FROM workout_plans"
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

  public override fun observeSessions(): Flow<List<WorkoutSessionEntity>> {
    val _sql: String = "SELECT * FROM workout_sessions ORDER BY dateEpochDay DESC, startedAt DESC"
    return createFlow(__db, false, arrayOf("workout_sessions")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfDateEpochDay: Int = getColumnIndexOrThrow(_stmt, "dateEpochDay")
        val _columnIndexOfTitle: Int = getColumnIndexOrThrow(_stmt, "title")
        val _columnIndexOfStartedAt: Int = getColumnIndexOrThrow(_stmt, "startedAt")
        val _columnIndexOfCompletedAt: Int = getColumnIndexOrThrow(_stmt, "completedAt")
        val _columnIndexOfNotes: Int = getColumnIndexOrThrow(_stmt, "notes")
        val _result: MutableList<WorkoutSessionEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: WorkoutSessionEntity
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpDateEpochDay: Long
          _tmpDateEpochDay = _stmt.getLong(_columnIndexOfDateEpochDay)
          val _tmpTitle: String
          _tmpTitle = _stmt.getText(_columnIndexOfTitle)
          val _tmpStartedAt: Long
          _tmpStartedAt = _stmt.getLong(_columnIndexOfStartedAt)
          val _tmpCompletedAt: Long?
          if (_stmt.isNull(_columnIndexOfCompletedAt)) {
            _tmpCompletedAt = null
          } else {
            _tmpCompletedAt = _stmt.getLong(_columnIndexOfCompletedAt)
          }
          val _tmpNotes: String
          _tmpNotes = _stmt.getText(_columnIndexOfNotes)
          _item = WorkoutSessionEntity(_tmpId,_tmpDateEpochDay,_tmpTitle,_tmpStartedAt,_tmpCompletedAt,_tmpNotes)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override fun observeActiveSession(): Flow<WorkoutSessionEntity?> {
    val _sql: String = "SELECT * FROM workout_sessions WHERE completedAt IS NULL ORDER BY startedAt DESC LIMIT 1"
    return createFlow(__db, false, arrayOf("workout_sessions")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfDateEpochDay: Int = getColumnIndexOrThrow(_stmt, "dateEpochDay")
        val _columnIndexOfTitle: Int = getColumnIndexOrThrow(_stmt, "title")
        val _columnIndexOfStartedAt: Int = getColumnIndexOrThrow(_stmt, "startedAt")
        val _columnIndexOfCompletedAt: Int = getColumnIndexOrThrow(_stmt, "completedAt")
        val _columnIndexOfNotes: Int = getColumnIndexOrThrow(_stmt, "notes")
        val _result: WorkoutSessionEntity?
        if (_stmt.step()) {
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpDateEpochDay: Long
          _tmpDateEpochDay = _stmt.getLong(_columnIndexOfDateEpochDay)
          val _tmpTitle: String
          _tmpTitle = _stmt.getText(_columnIndexOfTitle)
          val _tmpStartedAt: Long
          _tmpStartedAt = _stmt.getLong(_columnIndexOfStartedAt)
          val _tmpCompletedAt: Long?
          if (_stmt.isNull(_columnIndexOfCompletedAt)) {
            _tmpCompletedAt = null
          } else {
            _tmpCompletedAt = _stmt.getLong(_columnIndexOfCompletedAt)
          }
          val _tmpNotes: String
          _tmpNotes = _stmt.getText(_columnIndexOfNotes)
          _result = WorkoutSessionEntity(_tmpId,_tmpDateEpochDay,_tmpTitle,_tmpStartedAt,_tmpCompletedAt,_tmpNotes)
        } else {
          _result = null
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun getAllSessionsOnce(): List<WorkoutSessionEntity> {
    val _sql: String = "SELECT * FROM workout_sessions ORDER BY dateEpochDay DESC, startedAt DESC"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfDateEpochDay: Int = getColumnIndexOrThrow(_stmt, "dateEpochDay")
        val _columnIndexOfTitle: Int = getColumnIndexOrThrow(_stmt, "title")
        val _columnIndexOfStartedAt: Int = getColumnIndexOrThrow(_stmt, "startedAt")
        val _columnIndexOfCompletedAt: Int = getColumnIndexOrThrow(_stmt, "completedAt")
        val _columnIndexOfNotes: Int = getColumnIndexOrThrow(_stmt, "notes")
        val _result: MutableList<WorkoutSessionEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: WorkoutSessionEntity
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpDateEpochDay: Long
          _tmpDateEpochDay = _stmt.getLong(_columnIndexOfDateEpochDay)
          val _tmpTitle: String
          _tmpTitle = _stmt.getText(_columnIndexOfTitle)
          val _tmpStartedAt: Long
          _tmpStartedAt = _stmt.getLong(_columnIndexOfStartedAt)
          val _tmpCompletedAt: Long?
          if (_stmt.isNull(_columnIndexOfCompletedAt)) {
            _tmpCompletedAt = null
          } else {
            _tmpCompletedAt = _stmt.getLong(_columnIndexOfCompletedAt)
          }
          val _tmpNotes: String
          _tmpNotes = _stmt.getText(_columnIndexOfNotes)
          _item = WorkoutSessionEntity(_tmpId,_tmpDateEpochDay,_tmpTitle,_tmpStartedAt,_tmpCompletedAt,_tmpNotes)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override fun observeSetsForSession(sessionId: Long): Flow<List<WorkoutSetEntity>> {
    val _sql: String = "SELECT * FROM workout_sets WHERE sessionId = ? ORDER BY loggedAt ASC"
    return createFlow(__db, false, arrayOf("workout_sets")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, sessionId)
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfSessionId: Int = getColumnIndexOrThrow(_stmt, "sessionId")
        val _columnIndexOfExerciseId: Int = getColumnIndexOrThrow(_stmt, "exerciseId")
        val _columnIndexOfExerciseName: Int = getColumnIndexOrThrow(_stmt, "exerciseName")
        val _columnIndexOfMuscleGroup: Int = getColumnIndexOrThrow(_stmt, "muscleGroup")
        val _columnIndexOfSetNumber: Int = getColumnIndexOrThrow(_stmt, "setNumber")
        val _columnIndexOfReps: Int = getColumnIndexOrThrow(_stmt, "reps")
        val _columnIndexOfWeightKg: Int = getColumnIndexOrThrow(_stmt, "weightKg")
        val _columnIndexOfRpe: Int = getColumnIndexOrThrow(_stmt, "rpe")
        val _columnIndexOfIsPersonalRecord: Int = getColumnIndexOrThrow(_stmt, "isPersonalRecord")
        val _columnIndexOfLoggedAt: Int = getColumnIndexOrThrow(_stmt, "loggedAt")
        val _result: MutableList<WorkoutSetEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: WorkoutSetEntity
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpSessionId: Long
          _tmpSessionId = _stmt.getLong(_columnIndexOfSessionId)
          val _tmpExerciseId: Long
          _tmpExerciseId = _stmt.getLong(_columnIndexOfExerciseId)
          val _tmpExerciseName: String
          _tmpExerciseName = _stmt.getText(_columnIndexOfExerciseName)
          val _tmpMuscleGroup: MuscleGroup
          val _tmp: String
          _tmp = _stmt.getText(_columnIndexOfMuscleGroup)
          _tmpMuscleGroup = __converters.toMuscleGroup(_tmp)
          val _tmpSetNumber: Int
          _tmpSetNumber = _stmt.getLong(_columnIndexOfSetNumber).toInt()
          val _tmpReps: Int
          _tmpReps = _stmt.getLong(_columnIndexOfReps).toInt()
          val _tmpWeightKg: Double
          _tmpWeightKg = _stmt.getDouble(_columnIndexOfWeightKg)
          val _tmpRpe: Double
          _tmpRpe = _stmt.getDouble(_columnIndexOfRpe)
          val _tmpIsPersonalRecord: Boolean
          val _tmp_1: Int
          _tmp_1 = _stmt.getLong(_columnIndexOfIsPersonalRecord).toInt()
          _tmpIsPersonalRecord = _tmp_1 != 0
          val _tmpLoggedAt: Long
          _tmpLoggedAt = _stmt.getLong(_columnIndexOfLoggedAt)
          _item = WorkoutSetEntity(_tmpId,_tmpSessionId,_tmpExerciseId,_tmpExerciseName,_tmpMuscleGroup,_tmpSetNumber,_tmpReps,_tmpWeightKg,_tmpRpe,_tmpIsPersonalRecord,_tmpLoggedAt)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override fun observeAllSets(): Flow<List<WorkoutSetEntity>> {
    val _sql: String = "SELECT * FROM workout_sets ORDER BY loggedAt DESC"
    return createFlow(__db, false, arrayOf("workout_sets")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfSessionId: Int = getColumnIndexOrThrow(_stmt, "sessionId")
        val _columnIndexOfExerciseId: Int = getColumnIndexOrThrow(_stmt, "exerciseId")
        val _columnIndexOfExerciseName: Int = getColumnIndexOrThrow(_stmt, "exerciseName")
        val _columnIndexOfMuscleGroup: Int = getColumnIndexOrThrow(_stmt, "muscleGroup")
        val _columnIndexOfSetNumber: Int = getColumnIndexOrThrow(_stmt, "setNumber")
        val _columnIndexOfReps: Int = getColumnIndexOrThrow(_stmt, "reps")
        val _columnIndexOfWeightKg: Int = getColumnIndexOrThrow(_stmt, "weightKg")
        val _columnIndexOfRpe: Int = getColumnIndexOrThrow(_stmt, "rpe")
        val _columnIndexOfIsPersonalRecord: Int = getColumnIndexOrThrow(_stmt, "isPersonalRecord")
        val _columnIndexOfLoggedAt: Int = getColumnIndexOrThrow(_stmt, "loggedAt")
        val _result: MutableList<WorkoutSetEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: WorkoutSetEntity
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpSessionId: Long
          _tmpSessionId = _stmt.getLong(_columnIndexOfSessionId)
          val _tmpExerciseId: Long
          _tmpExerciseId = _stmt.getLong(_columnIndexOfExerciseId)
          val _tmpExerciseName: String
          _tmpExerciseName = _stmt.getText(_columnIndexOfExerciseName)
          val _tmpMuscleGroup: MuscleGroup
          val _tmp: String
          _tmp = _stmt.getText(_columnIndexOfMuscleGroup)
          _tmpMuscleGroup = __converters.toMuscleGroup(_tmp)
          val _tmpSetNumber: Int
          _tmpSetNumber = _stmt.getLong(_columnIndexOfSetNumber).toInt()
          val _tmpReps: Int
          _tmpReps = _stmt.getLong(_columnIndexOfReps).toInt()
          val _tmpWeightKg: Double
          _tmpWeightKg = _stmt.getDouble(_columnIndexOfWeightKg)
          val _tmpRpe: Double
          _tmpRpe = _stmt.getDouble(_columnIndexOfRpe)
          val _tmpIsPersonalRecord: Boolean
          val _tmp_1: Int
          _tmp_1 = _stmt.getLong(_columnIndexOfIsPersonalRecord).toInt()
          _tmpIsPersonalRecord = _tmp_1 != 0
          val _tmpLoggedAt: Long
          _tmpLoggedAt = _stmt.getLong(_columnIndexOfLoggedAt)
          _item = WorkoutSetEntity(_tmpId,_tmpSessionId,_tmpExerciseId,_tmpExerciseName,_tmpMuscleGroup,_tmpSetNumber,_tmpReps,_tmpWeightKg,_tmpRpe,_tmpIsPersonalRecord,_tmpLoggedAt)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun getSetsForExercise(exerciseId: Long): List<WorkoutSetEntity> {
    val _sql: String = "SELECT * FROM workout_sets WHERE exerciseId = ?"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, exerciseId)
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfSessionId: Int = getColumnIndexOrThrow(_stmt, "sessionId")
        val _columnIndexOfExerciseId: Int = getColumnIndexOrThrow(_stmt, "exerciseId")
        val _columnIndexOfExerciseName: Int = getColumnIndexOrThrow(_stmt, "exerciseName")
        val _columnIndexOfMuscleGroup: Int = getColumnIndexOrThrow(_stmt, "muscleGroup")
        val _columnIndexOfSetNumber: Int = getColumnIndexOrThrow(_stmt, "setNumber")
        val _columnIndexOfReps: Int = getColumnIndexOrThrow(_stmt, "reps")
        val _columnIndexOfWeightKg: Int = getColumnIndexOrThrow(_stmt, "weightKg")
        val _columnIndexOfRpe: Int = getColumnIndexOrThrow(_stmt, "rpe")
        val _columnIndexOfIsPersonalRecord: Int = getColumnIndexOrThrow(_stmt, "isPersonalRecord")
        val _columnIndexOfLoggedAt: Int = getColumnIndexOrThrow(_stmt, "loggedAt")
        val _result: MutableList<WorkoutSetEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: WorkoutSetEntity
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpSessionId: Long
          _tmpSessionId = _stmt.getLong(_columnIndexOfSessionId)
          val _tmpExerciseId: Long
          _tmpExerciseId = _stmt.getLong(_columnIndexOfExerciseId)
          val _tmpExerciseName: String
          _tmpExerciseName = _stmt.getText(_columnIndexOfExerciseName)
          val _tmpMuscleGroup: MuscleGroup
          val _tmp: String
          _tmp = _stmt.getText(_columnIndexOfMuscleGroup)
          _tmpMuscleGroup = __converters.toMuscleGroup(_tmp)
          val _tmpSetNumber: Int
          _tmpSetNumber = _stmt.getLong(_columnIndexOfSetNumber).toInt()
          val _tmpReps: Int
          _tmpReps = _stmt.getLong(_columnIndexOfReps).toInt()
          val _tmpWeightKg: Double
          _tmpWeightKg = _stmt.getDouble(_columnIndexOfWeightKg)
          val _tmpRpe: Double
          _tmpRpe = _stmt.getDouble(_columnIndexOfRpe)
          val _tmpIsPersonalRecord: Boolean
          val _tmp_1: Int
          _tmp_1 = _stmt.getLong(_columnIndexOfIsPersonalRecord).toInt()
          _tmpIsPersonalRecord = _tmp_1 != 0
          val _tmpLoggedAt: Long
          _tmpLoggedAt = _stmt.getLong(_columnIndexOfLoggedAt)
          _item = WorkoutSetEntity(_tmpId,_tmpSessionId,_tmpExerciseId,_tmpExerciseName,_tmpMuscleGroup,_tmpSetNumber,_tmpReps,_tmpWeightKg,_tmpRpe,_tmpIsPersonalRecord,_tmpLoggedAt)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun getLastSetForExercise(exerciseId: Long): WorkoutSetEntity? {
    val _sql: String = """
        |
        |        SELECT ws.* FROM workout_sets ws
        |        INNER JOIN workout_sessions s ON ws.sessionId = s.id
        |        WHERE ws.exerciseId = ? AND s.completedAt IS NOT NULL
        |        ORDER BY s.completedAt DESC, ws.loggedAt DESC
        |        LIMIT 1
        |        
        """.trimMargin()
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, exerciseId)
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfSessionId: Int = getColumnIndexOrThrow(_stmt, "sessionId")
        val _columnIndexOfExerciseId: Int = getColumnIndexOrThrow(_stmt, "exerciseId")
        val _columnIndexOfExerciseName: Int = getColumnIndexOrThrow(_stmt, "exerciseName")
        val _columnIndexOfMuscleGroup: Int = getColumnIndexOrThrow(_stmt, "muscleGroup")
        val _columnIndexOfSetNumber: Int = getColumnIndexOrThrow(_stmt, "setNumber")
        val _columnIndexOfReps: Int = getColumnIndexOrThrow(_stmt, "reps")
        val _columnIndexOfWeightKg: Int = getColumnIndexOrThrow(_stmt, "weightKg")
        val _columnIndexOfRpe: Int = getColumnIndexOrThrow(_stmt, "rpe")
        val _columnIndexOfIsPersonalRecord: Int = getColumnIndexOrThrow(_stmt, "isPersonalRecord")
        val _columnIndexOfLoggedAt: Int = getColumnIndexOrThrow(_stmt, "loggedAt")
        val _result: WorkoutSetEntity?
        if (_stmt.step()) {
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpSessionId: Long
          _tmpSessionId = _stmt.getLong(_columnIndexOfSessionId)
          val _tmpExerciseId: Long
          _tmpExerciseId = _stmt.getLong(_columnIndexOfExerciseId)
          val _tmpExerciseName: String
          _tmpExerciseName = _stmt.getText(_columnIndexOfExerciseName)
          val _tmpMuscleGroup: MuscleGroup
          val _tmp: String
          _tmp = _stmt.getText(_columnIndexOfMuscleGroup)
          _tmpMuscleGroup = __converters.toMuscleGroup(_tmp)
          val _tmpSetNumber: Int
          _tmpSetNumber = _stmt.getLong(_columnIndexOfSetNumber).toInt()
          val _tmpReps: Int
          _tmpReps = _stmt.getLong(_columnIndexOfReps).toInt()
          val _tmpWeightKg: Double
          _tmpWeightKg = _stmt.getDouble(_columnIndexOfWeightKg)
          val _tmpRpe: Double
          _tmpRpe = _stmt.getDouble(_columnIndexOfRpe)
          val _tmpIsPersonalRecord: Boolean
          val _tmp_1: Int
          _tmp_1 = _stmt.getLong(_columnIndexOfIsPersonalRecord).toInt()
          _tmpIsPersonalRecord = _tmp_1 != 0
          val _tmpLoggedAt: Long
          _tmpLoggedAt = _stmt.getLong(_columnIndexOfLoggedAt)
          _result = WorkoutSetEntity(_tmpId,_tmpSessionId,_tmpExerciseId,_tmpExerciseName,_tmpMuscleGroup,_tmpSetNumber,_tmpReps,_tmpWeightKg,_tmpRpe,_tmpIsPersonalRecord,_tmpLoggedAt)
        } else {
          _result = null
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun getAllSetsOnce(): List<WorkoutSetEntity> {
    val _sql: String = "SELECT * FROM workout_sets ORDER BY loggedAt DESC"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfSessionId: Int = getColumnIndexOrThrow(_stmt, "sessionId")
        val _columnIndexOfExerciseId: Int = getColumnIndexOrThrow(_stmt, "exerciseId")
        val _columnIndexOfExerciseName: Int = getColumnIndexOrThrow(_stmt, "exerciseName")
        val _columnIndexOfMuscleGroup: Int = getColumnIndexOrThrow(_stmt, "muscleGroup")
        val _columnIndexOfSetNumber: Int = getColumnIndexOrThrow(_stmt, "setNumber")
        val _columnIndexOfReps: Int = getColumnIndexOrThrow(_stmt, "reps")
        val _columnIndexOfWeightKg: Int = getColumnIndexOrThrow(_stmt, "weightKg")
        val _columnIndexOfRpe: Int = getColumnIndexOrThrow(_stmt, "rpe")
        val _columnIndexOfIsPersonalRecord: Int = getColumnIndexOrThrow(_stmt, "isPersonalRecord")
        val _columnIndexOfLoggedAt: Int = getColumnIndexOrThrow(_stmt, "loggedAt")
        val _result: MutableList<WorkoutSetEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: WorkoutSetEntity
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpSessionId: Long
          _tmpSessionId = _stmt.getLong(_columnIndexOfSessionId)
          val _tmpExerciseId: Long
          _tmpExerciseId = _stmt.getLong(_columnIndexOfExerciseId)
          val _tmpExerciseName: String
          _tmpExerciseName = _stmt.getText(_columnIndexOfExerciseName)
          val _tmpMuscleGroup: MuscleGroup
          val _tmp: String
          _tmp = _stmt.getText(_columnIndexOfMuscleGroup)
          _tmpMuscleGroup = __converters.toMuscleGroup(_tmp)
          val _tmpSetNumber: Int
          _tmpSetNumber = _stmt.getLong(_columnIndexOfSetNumber).toInt()
          val _tmpReps: Int
          _tmpReps = _stmt.getLong(_columnIndexOfReps).toInt()
          val _tmpWeightKg: Double
          _tmpWeightKg = _stmt.getDouble(_columnIndexOfWeightKg)
          val _tmpRpe: Double
          _tmpRpe = _stmt.getDouble(_columnIndexOfRpe)
          val _tmpIsPersonalRecord: Boolean
          val _tmp_1: Int
          _tmp_1 = _stmt.getLong(_columnIndexOfIsPersonalRecord).toInt()
          _tmpIsPersonalRecord = _tmp_1 != 0
          val _tmpLoggedAt: Long
          _tmpLoggedAt = _stmt.getLong(_columnIndexOfLoggedAt)
          _item = WorkoutSetEntity(_tmpId,_tmpSessionId,_tmpExerciseId,_tmpExerciseName,_tmpMuscleGroup,_tmpSetNumber,_tmpReps,_tmpWeightKg,_tmpRpe,_tmpIsPersonalRecord,_tmpLoggedAt)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun deleteSetsForSession(sessionId: Long) {
    val _sql: String = "DELETE FROM workout_sets WHERE sessionId = ?"
    return performSuspending(__db, false, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, sessionId)
        _stmt.step()
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun clearSets() {
    val _sql: String = "DELETE FROM workout_sets"
    return performSuspending(__db, false, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        _stmt.step()
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun clearSessions() {
    val _sql: String = "DELETE FROM workout_sessions"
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
