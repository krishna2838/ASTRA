package com.astra.app.`data`.local.dao

import androidx.collection.LongSparseArray
import androidx.room.EntityDeleteOrUpdateAdapter
import androidx.room.EntityInsertAdapter
import androidx.room.RoomDatabase
import androidx.room.coroutines.createFlow
import androidx.room.util.appendPlaceholders
import androidx.room.util.getColumnIndex
import androidx.room.util.getColumnIndexOrThrow
import androidx.room.util.performInTransactionSuspending
import androidx.room.util.performSuspending
import androidx.room.util.recursiveFetchLongSparseArray
import androidx.sqlite.SQLiteConnection
import androidx.sqlite.SQLiteStatement
import com.astra.app.`data`.local.Converters
import com.astra.app.`data`.local.entity.ExerciseEntity
import com.astra.app.`data`.local.entity.PersonalRecordEntity
import com.astra.app.`data`.local.entity.RoutineExerciseEntity
import com.astra.app.`data`.local.entity.RoutineExerciseWithSets
import com.astra.app.`data`.local.entity.RoutineSetEntity
import com.astra.app.`data`.local.entity.RoutineWithExercises
import com.astra.app.`data`.local.entity.SessionExerciseEntity
import com.astra.app.`data`.local.entity.SessionExerciseWithSets
import com.astra.app.`data`.local.entity.SessionSetEntity
import com.astra.app.`data`.local.entity.WorkoutPlanEntity
import com.astra.app.`data`.local.entity.WorkoutSessionEntity
import com.astra.app.`data`.local.entity.WorkoutSetEntity
import com.astra.app.`data`.model.MuscleGroup
import com.astra.app.`data`.model.RepMode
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
public class WorkoutDao_Impl(
  __db: RoomDatabase,
) : WorkoutDao {
  private val __db: RoomDatabase

  private val __insertAdapterOfExerciseEntity: EntityInsertAdapter<ExerciseEntity>

  private val __converters: Converters = Converters()

  private val __insertAdapterOfWorkoutPlanEntity: EntityInsertAdapter<WorkoutPlanEntity>

  private val __insertAdapterOfWorkoutPlanEntity_1: EntityInsertAdapter<WorkoutPlanEntity>

  private val __insertAdapterOfRoutineExerciseEntity: EntityInsertAdapter<RoutineExerciseEntity>

  private val __insertAdapterOfRoutineSetEntity: EntityInsertAdapter<RoutineSetEntity>

  private val __insertAdapterOfWorkoutSessionEntity: EntityInsertAdapter<WorkoutSessionEntity>

  private val __insertAdapterOfSessionExerciseEntity: EntityInsertAdapter<SessionExerciseEntity>

  private val __insertAdapterOfSessionSetEntity: EntityInsertAdapter<SessionSetEntity>

  private val __insertAdapterOfWorkoutSetEntity: EntityInsertAdapter<WorkoutSetEntity>

  private val __insertAdapterOfWorkoutSetEntity_1: EntityInsertAdapter<WorkoutSetEntity>

  private val __insertAdapterOfPersonalRecordEntity: EntityInsertAdapter<PersonalRecordEntity>

  private val __deleteAdapterOfWorkoutPlanEntity: EntityDeleteOrUpdateAdapter<WorkoutPlanEntity>

  private val __deleteAdapterOfWorkoutSessionEntity:
      EntityDeleteOrUpdateAdapter<WorkoutSessionEntity>

  private val __deleteAdapterOfSessionExerciseEntity:
      EntityDeleteOrUpdateAdapter<SessionExerciseEntity>

  private val __deleteAdapterOfSessionSetEntity: EntityDeleteOrUpdateAdapter<SessionSetEntity>

  private val __deleteAdapterOfWorkoutSetEntity: EntityDeleteOrUpdateAdapter<WorkoutSetEntity>

  private val __updateAdapterOfExerciseEntity: EntityDeleteOrUpdateAdapter<ExerciseEntity>

  private val __updateAdapterOfWorkoutPlanEntity: EntityDeleteOrUpdateAdapter<WorkoutPlanEntity>

  private val __updateAdapterOfRoutineExerciseEntity:
      EntityDeleteOrUpdateAdapter<RoutineExerciseEntity>

  private val __updateAdapterOfWorkoutSessionEntity:
      EntityDeleteOrUpdateAdapter<WorkoutSessionEntity>

  private val __updateAdapterOfSessionExerciseEntity:
      EntityDeleteOrUpdateAdapter<SessionExerciseEntity>

  private val __updateAdapterOfSessionSetEntity: EntityDeleteOrUpdateAdapter<SessionSetEntity>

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
      protected override fun createQuery(): String = "INSERT OR REPLACE INTO `workout_plans` (`id`,`name`,`subtitle`,`exerciseNamesCsv`,`isHomeFriendly`,`scheduleDaysCsv`) VALUES (nullif(?, 0),?,?,?,?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: WorkoutPlanEntity) {
        statement.bindLong(1, entity.id)
        statement.bindText(2, entity.name)
        statement.bindText(3, entity.subtitle)
        statement.bindText(4, entity.exerciseNamesCsv)
        val _tmp: Int = if (entity.isHomeFriendly) 1 else 0
        statement.bindLong(5, _tmp.toLong())
        statement.bindText(6, entity.scheduleDaysCsv)
      }
    }
    this.__insertAdapterOfWorkoutPlanEntity_1 = object : EntityInsertAdapter<WorkoutPlanEntity>() {
      protected override fun createQuery(): String = "INSERT OR ABORT INTO `workout_plans` (`id`,`name`,`subtitle`,`exerciseNamesCsv`,`isHomeFriendly`,`scheduleDaysCsv`) VALUES (nullif(?, 0),?,?,?,?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: WorkoutPlanEntity) {
        statement.bindLong(1, entity.id)
        statement.bindText(2, entity.name)
        statement.bindText(3, entity.subtitle)
        statement.bindText(4, entity.exerciseNamesCsv)
        val _tmp: Int = if (entity.isHomeFriendly) 1 else 0
        statement.bindLong(5, _tmp.toLong())
        statement.bindText(6, entity.scheduleDaysCsv)
      }
    }
    this.__insertAdapterOfRoutineExerciseEntity = object : EntityInsertAdapter<RoutineExerciseEntity>() {
      protected override fun createQuery(): String = "INSERT OR ABORT INTO `routine_exercise` (`id`,`planId`,`exerciseId`,`nameSnapshot`,`position`,`restSeconds`,`note`,`repMode`) VALUES (nullif(?, 0),?,?,?,?,?,?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: RoutineExerciseEntity) {
        statement.bindLong(1, entity.id)
        statement.bindLong(2, entity.planId)
        val _tmpExerciseId: Long? = entity.exerciseId
        if (_tmpExerciseId == null) {
          statement.bindNull(3)
        } else {
          statement.bindLong(3, _tmpExerciseId)
        }
        statement.bindText(4, entity.nameSnapshot)
        statement.bindLong(5, entity.position.toLong())
        val _tmpRestSeconds: Int? = entity.restSeconds
        if (_tmpRestSeconds == null) {
          statement.bindNull(6)
        } else {
          statement.bindLong(6, _tmpRestSeconds.toLong())
        }
        statement.bindText(7, entity.note)
        val _tmp: String = __converters.fromRepMode(entity.repMode)
        statement.bindText(8, _tmp)
      }
    }
    this.__insertAdapterOfRoutineSetEntity = object : EntityInsertAdapter<RoutineSetEntity>() {
      protected override fun createQuery(): String = "INSERT OR ABORT INTO `routine_set` (`id`,`routineExerciseId`,`position`,`kg`,`repsMin`,`repsMax`) VALUES (nullif(?, 0),?,?,?,?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: RoutineSetEntity) {
        statement.bindLong(1, entity.id)
        statement.bindLong(2, entity.routineExerciseId)
        statement.bindLong(3, entity.position.toLong())
        val _tmpKg: Double? = entity.kg
        if (_tmpKg == null) {
          statement.bindNull(4)
        } else {
          statement.bindDouble(4, _tmpKg)
        }
        val _tmpRepsMin: Int? = entity.repsMin
        if (_tmpRepsMin == null) {
          statement.bindNull(5)
        } else {
          statement.bindLong(5, _tmpRepsMin.toLong())
        }
        val _tmpRepsMax: Int? = entity.repsMax
        if (_tmpRepsMax == null) {
          statement.bindNull(6)
        } else {
          statement.bindLong(6, _tmpRepsMax.toLong())
        }
      }
    }
    this.__insertAdapterOfWorkoutSessionEntity = object : EntityInsertAdapter<WorkoutSessionEntity>() {
      protected override fun createQuery(): String = "INSERT OR REPLACE INTO `workout_sessions` (`id`,`dateEpochDay`,`title`,`startedAt`,`completedAt`,`notes`,`sourcePlanId`,`restTimerExerciseId`,`restTimerDeadlineMs`,`ownerUserId`,`gymName`,`photoLocalPath`,`photoRemoteUrl`,`photoSyncStatus`) VALUES (nullif(?, 0),?,?,?,?,?,?,?,?,?,?,?,?,?)"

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
        val _tmpSourcePlanId: Long? = entity.sourcePlanId
        if (_tmpSourcePlanId == null) {
          statement.bindNull(7)
        } else {
          statement.bindLong(7, _tmpSourcePlanId)
        }
        val _tmpRestTimerExerciseId: Long? = entity.restTimerExerciseId
        if (_tmpRestTimerExerciseId == null) {
          statement.bindNull(8)
        } else {
          statement.bindLong(8, _tmpRestTimerExerciseId)
        }
        val _tmpRestTimerDeadlineMs: Long? = entity.restTimerDeadlineMs
        if (_tmpRestTimerDeadlineMs == null) {
          statement.bindNull(9)
        } else {
          statement.bindLong(9, _tmpRestTimerDeadlineMs)
        }
        statement.bindText(10, entity.ownerUserId)
        val _tmpGymName: String? = entity.gymName
        if (_tmpGymName == null) {
          statement.bindNull(11)
        } else {
          statement.bindText(11, _tmpGymName)
        }
        val _tmpPhotoLocalPath: String? = entity.photoLocalPath
        if (_tmpPhotoLocalPath == null) {
          statement.bindNull(12)
        } else {
          statement.bindText(12, _tmpPhotoLocalPath)
        }
        val _tmpPhotoRemoteUrl: String? = entity.photoRemoteUrl
        if (_tmpPhotoRemoteUrl == null) {
          statement.bindNull(13)
        } else {
          statement.bindText(13, _tmpPhotoRemoteUrl)
        }
        statement.bindText(14, entity.photoSyncStatus)
      }
    }
    this.__insertAdapterOfSessionExerciseEntity = object : EntityInsertAdapter<SessionExerciseEntity>() {
      protected override fun createQuery(): String = "INSERT OR ABORT INTO `session_exercise` (`id`,`sessionId`,`exerciseId`,`nameSnapshot`,`muscleGroup`,`equipmentSnapshot`,`isBodyweight`,`position`,`restSeconds`,`note`,`repMode`) VALUES (nullif(?, 0),?,?,?,?,?,?,?,?,?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: SessionExerciseEntity) {
        statement.bindLong(1, entity.id)
        statement.bindLong(2, entity.sessionId)
        val _tmpExerciseId: Long? = entity.exerciseId
        if (_tmpExerciseId == null) {
          statement.bindNull(3)
        } else {
          statement.bindLong(3, _tmpExerciseId)
        }
        statement.bindText(4, entity.nameSnapshot)
        val _tmp: String = __converters.fromMuscleGroup(entity.muscleGroup)
        statement.bindText(5, _tmp)
        statement.bindText(6, entity.equipmentSnapshot)
        val _tmp_1: Int = if (entity.isBodyweight) 1 else 0
        statement.bindLong(7, _tmp_1.toLong())
        statement.bindLong(8, entity.position.toLong())
        val _tmpRestSeconds: Int? = entity.restSeconds
        if (_tmpRestSeconds == null) {
          statement.bindNull(9)
        } else {
          statement.bindLong(9, _tmpRestSeconds.toLong())
        }
        statement.bindText(10, entity.note)
        val _tmp_2: String = __converters.fromRepMode(entity.repMode)
        statement.bindText(11, _tmp_2)
      }
    }
    this.__insertAdapterOfSessionSetEntity = object : EntityInsertAdapter<SessionSetEntity>() {
      protected override fun createQuery(): String = "INSERT OR ABORT INTO `session_set` (`id`,`sessionExerciseId`,`position`,`targetKg`,`targetRepsMin`,`targetRepsMax`,`draftKgText`,`draftRepsText`,`isCompleted`) VALUES (nullif(?, 0),?,?,?,?,?,?,?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: SessionSetEntity) {
        statement.bindLong(1, entity.id)
        statement.bindLong(2, entity.sessionExerciseId)
        statement.bindLong(3, entity.position.toLong())
        val _tmpTargetKg: Double? = entity.targetKg
        if (_tmpTargetKg == null) {
          statement.bindNull(4)
        } else {
          statement.bindDouble(4, _tmpTargetKg)
        }
        val _tmpTargetRepsMin: Int? = entity.targetRepsMin
        if (_tmpTargetRepsMin == null) {
          statement.bindNull(5)
        } else {
          statement.bindLong(5, _tmpTargetRepsMin.toLong())
        }
        val _tmpTargetRepsMax: Int? = entity.targetRepsMax
        if (_tmpTargetRepsMax == null) {
          statement.bindNull(6)
        } else {
          statement.bindLong(6, _tmpTargetRepsMax.toLong())
        }
        statement.bindText(7, entity.draftKgText)
        statement.bindText(8, entity.draftRepsText)
        val _tmp: Int = if (entity.isCompleted) 1 else 0
        statement.bindLong(9, _tmp.toLong())
      }
    }
    this.__insertAdapterOfWorkoutSetEntity = object : EntityInsertAdapter<WorkoutSetEntity>() {
      protected override fun createQuery(): String = "INSERT OR IGNORE INTO `workout_sets` (`id`,`sessionId`,`exerciseId`,`exerciseName`,`muscleGroup`,`setNumber`,`reps`,`weightKg`,`rpe`,`isPersonalRecord`,`prDetail`,`loggedAt`,`sessionSetId`) VALUES (nullif(?, 0),?,?,?,?,?,?,?,?,?,?,?,?)"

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
        statement.bindText(11, entity.prDetail)
        statement.bindLong(12, entity.loggedAt)
        val _tmpSessionSetId: Long? = entity.sessionSetId
        if (_tmpSessionSetId == null) {
          statement.bindNull(13)
        } else {
          statement.bindLong(13, _tmpSessionSetId)
        }
      }
    }
    this.__insertAdapterOfWorkoutSetEntity_1 = object : EntityInsertAdapter<WorkoutSetEntity>() {
      protected override fun createQuery(): String = "INSERT OR REPLACE INTO `workout_sets` (`id`,`sessionId`,`exerciseId`,`exerciseName`,`muscleGroup`,`setNumber`,`reps`,`weightKg`,`rpe`,`isPersonalRecord`,`prDetail`,`loggedAt`,`sessionSetId`) VALUES (nullif(?, 0),?,?,?,?,?,?,?,?,?,?,?,?)"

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
        statement.bindText(11, entity.prDetail)
        statement.bindLong(12, entity.loggedAt)
        val _tmpSessionSetId: Long? = entity.sessionSetId
        if (_tmpSessionSetId == null) {
          statement.bindNull(13)
        } else {
          statement.bindLong(13, _tmpSessionSetId)
        }
      }
    }
    this.__insertAdapterOfPersonalRecordEntity = object : EntityInsertAdapter<PersonalRecordEntity>() {
      protected override fun createQuery(): String = "INSERT OR REPLACE INTO `personal_records` (`id`,`exerciseId`,`exerciseName`,`sessionId`,`weightKg`,`reps`,`estimatedOneRmKg`,`volumeKg`,`prDetail`,`achievedAt`,`sessionSetId`) VALUES (nullif(?, 0),?,?,?,?,?,?,?,?,?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: PersonalRecordEntity) {
        statement.bindLong(1, entity.id)
        statement.bindLong(2, entity.exerciseId)
        statement.bindText(3, entity.exerciseName)
        statement.bindLong(4, entity.sessionId)
        statement.bindDouble(5, entity.weightKg)
        statement.bindLong(6, entity.reps.toLong())
        statement.bindDouble(7, entity.estimatedOneRmKg)
        statement.bindDouble(8, entity.volumeKg)
        statement.bindText(9, entity.prDetail)
        statement.bindLong(10, entity.achievedAt)
        val _tmpSessionSetId: Long? = entity.sessionSetId
        if (_tmpSessionSetId == null) {
          statement.bindNull(11)
        } else {
          statement.bindLong(11, _tmpSessionSetId)
        }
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
    this.__deleteAdapterOfSessionExerciseEntity = object : EntityDeleteOrUpdateAdapter<SessionExerciseEntity>() {
      protected override fun createQuery(): String = "DELETE FROM `session_exercise` WHERE `id` = ?"

      protected override fun bind(statement: SQLiteStatement, entity: SessionExerciseEntity) {
        statement.bindLong(1, entity.id)
      }
    }
    this.__deleteAdapterOfSessionSetEntity = object : EntityDeleteOrUpdateAdapter<SessionSetEntity>() {
      protected override fun createQuery(): String = "DELETE FROM `session_set` WHERE `id` = ?"

      protected override fun bind(statement: SQLiteStatement, entity: SessionSetEntity) {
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
    this.__updateAdapterOfWorkoutPlanEntity = object : EntityDeleteOrUpdateAdapter<WorkoutPlanEntity>() {
      protected override fun createQuery(): String = "UPDATE OR ABORT `workout_plans` SET `id` = ?,`name` = ?,`subtitle` = ?,`exerciseNamesCsv` = ?,`isHomeFriendly` = ?,`scheduleDaysCsv` = ? WHERE `id` = ?"

      protected override fun bind(statement: SQLiteStatement, entity: WorkoutPlanEntity) {
        statement.bindLong(1, entity.id)
        statement.bindText(2, entity.name)
        statement.bindText(3, entity.subtitle)
        statement.bindText(4, entity.exerciseNamesCsv)
        val _tmp: Int = if (entity.isHomeFriendly) 1 else 0
        statement.bindLong(5, _tmp.toLong())
        statement.bindText(6, entity.scheduleDaysCsv)
        statement.bindLong(7, entity.id)
      }
    }
    this.__updateAdapterOfRoutineExerciseEntity = object : EntityDeleteOrUpdateAdapter<RoutineExerciseEntity>() {
      protected override fun createQuery(): String = "UPDATE OR ABORT `routine_exercise` SET `id` = ?,`planId` = ?,`exerciseId` = ?,`nameSnapshot` = ?,`position` = ?,`restSeconds` = ?,`note` = ?,`repMode` = ? WHERE `id` = ?"

      protected override fun bind(statement: SQLiteStatement, entity: RoutineExerciseEntity) {
        statement.bindLong(1, entity.id)
        statement.bindLong(2, entity.planId)
        val _tmpExerciseId: Long? = entity.exerciseId
        if (_tmpExerciseId == null) {
          statement.bindNull(3)
        } else {
          statement.bindLong(3, _tmpExerciseId)
        }
        statement.bindText(4, entity.nameSnapshot)
        statement.bindLong(5, entity.position.toLong())
        val _tmpRestSeconds: Int? = entity.restSeconds
        if (_tmpRestSeconds == null) {
          statement.bindNull(6)
        } else {
          statement.bindLong(6, _tmpRestSeconds.toLong())
        }
        statement.bindText(7, entity.note)
        val _tmp: String = __converters.fromRepMode(entity.repMode)
        statement.bindText(8, _tmp)
        statement.bindLong(9, entity.id)
      }
    }
    this.__updateAdapterOfWorkoutSessionEntity = object : EntityDeleteOrUpdateAdapter<WorkoutSessionEntity>() {
      protected override fun createQuery(): String = "UPDATE OR ABORT `workout_sessions` SET `id` = ?,`dateEpochDay` = ?,`title` = ?,`startedAt` = ?,`completedAt` = ?,`notes` = ?,`sourcePlanId` = ?,`restTimerExerciseId` = ?,`restTimerDeadlineMs` = ?,`ownerUserId` = ?,`gymName` = ?,`photoLocalPath` = ?,`photoRemoteUrl` = ?,`photoSyncStatus` = ? WHERE `id` = ?"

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
        val _tmpSourcePlanId: Long? = entity.sourcePlanId
        if (_tmpSourcePlanId == null) {
          statement.bindNull(7)
        } else {
          statement.bindLong(7, _tmpSourcePlanId)
        }
        val _tmpRestTimerExerciseId: Long? = entity.restTimerExerciseId
        if (_tmpRestTimerExerciseId == null) {
          statement.bindNull(8)
        } else {
          statement.bindLong(8, _tmpRestTimerExerciseId)
        }
        val _tmpRestTimerDeadlineMs: Long? = entity.restTimerDeadlineMs
        if (_tmpRestTimerDeadlineMs == null) {
          statement.bindNull(9)
        } else {
          statement.bindLong(9, _tmpRestTimerDeadlineMs)
        }
        statement.bindText(10, entity.ownerUserId)
        val _tmpGymName: String? = entity.gymName
        if (_tmpGymName == null) {
          statement.bindNull(11)
        } else {
          statement.bindText(11, _tmpGymName)
        }
        val _tmpPhotoLocalPath: String? = entity.photoLocalPath
        if (_tmpPhotoLocalPath == null) {
          statement.bindNull(12)
        } else {
          statement.bindText(12, _tmpPhotoLocalPath)
        }
        val _tmpPhotoRemoteUrl: String? = entity.photoRemoteUrl
        if (_tmpPhotoRemoteUrl == null) {
          statement.bindNull(13)
        } else {
          statement.bindText(13, _tmpPhotoRemoteUrl)
        }
        statement.bindText(14, entity.photoSyncStatus)
        statement.bindLong(15, entity.id)
      }
    }
    this.__updateAdapterOfSessionExerciseEntity = object : EntityDeleteOrUpdateAdapter<SessionExerciseEntity>() {
      protected override fun createQuery(): String = "UPDATE OR ABORT `session_exercise` SET `id` = ?,`sessionId` = ?,`exerciseId` = ?,`nameSnapshot` = ?,`muscleGroup` = ?,`equipmentSnapshot` = ?,`isBodyweight` = ?,`position` = ?,`restSeconds` = ?,`note` = ?,`repMode` = ? WHERE `id` = ?"

      protected override fun bind(statement: SQLiteStatement, entity: SessionExerciseEntity) {
        statement.bindLong(1, entity.id)
        statement.bindLong(2, entity.sessionId)
        val _tmpExerciseId: Long? = entity.exerciseId
        if (_tmpExerciseId == null) {
          statement.bindNull(3)
        } else {
          statement.bindLong(3, _tmpExerciseId)
        }
        statement.bindText(4, entity.nameSnapshot)
        val _tmp: String = __converters.fromMuscleGroup(entity.muscleGroup)
        statement.bindText(5, _tmp)
        statement.bindText(6, entity.equipmentSnapshot)
        val _tmp_1: Int = if (entity.isBodyweight) 1 else 0
        statement.bindLong(7, _tmp_1.toLong())
        statement.bindLong(8, entity.position.toLong())
        val _tmpRestSeconds: Int? = entity.restSeconds
        if (_tmpRestSeconds == null) {
          statement.bindNull(9)
        } else {
          statement.bindLong(9, _tmpRestSeconds.toLong())
        }
        statement.bindText(10, entity.note)
        val _tmp_2: String = __converters.fromRepMode(entity.repMode)
        statement.bindText(11, _tmp_2)
        statement.bindLong(12, entity.id)
      }
    }
    this.__updateAdapterOfSessionSetEntity = object : EntityDeleteOrUpdateAdapter<SessionSetEntity>() {
      protected override fun createQuery(): String = "UPDATE OR ABORT `session_set` SET `id` = ?,`sessionExerciseId` = ?,`position` = ?,`targetKg` = ?,`targetRepsMin` = ?,`targetRepsMax` = ?,`draftKgText` = ?,`draftRepsText` = ?,`isCompleted` = ? WHERE `id` = ?"

      protected override fun bind(statement: SQLiteStatement, entity: SessionSetEntity) {
        statement.bindLong(1, entity.id)
        statement.bindLong(2, entity.sessionExerciseId)
        statement.bindLong(3, entity.position.toLong())
        val _tmpTargetKg: Double? = entity.targetKg
        if (_tmpTargetKg == null) {
          statement.bindNull(4)
        } else {
          statement.bindDouble(4, _tmpTargetKg)
        }
        val _tmpTargetRepsMin: Int? = entity.targetRepsMin
        if (_tmpTargetRepsMin == null) {
          statement.bindNull(5)
        } else {
          statement.bindLong(5, _tmpTargetRepsMin.toLong())
        }
        val _tmpTargetRepsMax: Int? = entity.targetRepsMax
        if (_tmpTargetRepsMax == null) {
          statement.bindNull(6)
        } else {
          statement.bindLong(6, _tmpTargetRepsMax.toLong())
        }
        statement.bindText(7, entity.draftKgText)
        statement.bindText(8, entity.draftRepsText)
        val _tmp: Int = if (entity.isCompleted) 1 else 0
        statement.bindLong(9, _tmp.toLong())
        statement.bindLong(10, entity.id)
      }
    }
    this.__updateAdapterOfWorkoutSetEntity = object : EntityDeleteOrUpdateAdapter<WorkoutSetEntity>() {
      protected override fun createQuery(): String = "UPDATE OR ABORT `workout_sets` SET `id` = ?,`sessionId` = ?,`exerciseId` = ?,`exerciseName` = ?,`muscleGroup` = ?,`setNumber` = ?,`reps` = ?,`weightKg` = ?,`rpe` = ?,`isPersonalRecord` = ?,`prDetail` = ?,`loggedAt` = ?,`sessionSetId` = ? WHERE `id` = ?"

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
        statement.bindText(11, entity.prDetail)
        statement.bindLong(12, entity.loggedAt)
        val _tmpSessionSetId: Long? = entity.sessionSetId
        if (_tmpSessionSetId == null) {
          statement.bindNull(13)
        } else {
          statement.bindLong(13, _tmpSessionSetId)
        }
        statement.bindLong(14, entity.id)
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
    val _result: Long = __insertAdapterOfWorkoutPlanEntity_1.insertAndReturnId(_connection, plan)
    _result
  }

  public override suspend fun insertRoutineExercise(item: RoutineExerciseEntity): Long = performSuspending(__db, false, true) { _connection ->
    val _result: Long = __insertAdapterOfRoutineExerciseEntity.insertAndReturnId(_connection, item)
    _result
  }

  public override suspend fun insertRoutineSets(sets: List<RoutineSetEntity>): Unit = performSuspending(__db, false, true) { _connection ->
    __insertAdapterOfRoutineSetEntity.insert(_connection, sets)
  }

  public override suspend fun insertSession(session: WorkoutSessionEntity): Long = performSuspending(__db, false, true) { _connection ->
    val _result: Long = __insertAdapterOfWorkoutSessionEntity.insertAndReturnId(_connection, session)
    _result
  }

  public override suspend fun insertSessionExercise(item: SessionExerciseEntity): Long = performSuspending(__db, false, true) { _connection ->
    val _result: Long = __insertAdapterOfSessionExerciseEntity.insertAndReturnId(_connection, item)
    _result
  }

  public override suspend fun insertSessionSet(`set`: SessionSetEntity): Long = performSuspending(__db, false, true) { _connection ->
    val _result: Long = __insertAdapterOfSessionSetEntity.insertAndReturnId(_connection, set)
    _result
  }

  public override suspend fun insertSessionSets(sets: List<SessionSetEntity>): Unit = performSuspending(__db, false, true) { _connection ->
    __insertAdapterOfSessionSetEntity.insert(_connection, sets)
  }

  public override suspend fun insertSetIfAbsent(`set`: WorkoutSetEntity): Long = performSuspending(__db, false, true) { _connection ->
    val _result: Long = __insertAdapterOfWorkoutSetEntity.insertAndReturnId(_connection, set)
    _result
  }

  public override suspend fun insertSet(`set`: WorkoutSetEntity): Long = performSuspending(__db, false, true) { _connection ->
    val _result: Long = __insertAdapterOfWorkoutSetEntity_1.insertAndReturnId(_connection, set)
    _result
  }

  public override suspend fun insertPersonalRecord(record: PersonalRecordEntity): Long = performSuspending(__db, false, true) { _connection ->
    val _result: Long = __insertAdapterOfPersonalRecordEntity.insertAndReturnId(_connection, record)
    _result
  }

  public override suspend fun deleteWorkoutPlan(plan: WorkoutPlanEntity): Unit = performSuspending(__db, false, true) { _connection ->
    __deleteAdapterOfWorkoutPlanEntity.handle(_connection, plan)
  }

  public override suspend fun deleteSession(session: WorkoutSessionEntity): Unit = performSuspending(__db, false, true) { _connection ->
    __deleteAdapterOfWorkoutSessionEntity.handle(_connection, session)
  }

  public override suspend fun deleteSessionExercise(item: SessionExerciseEntity): Unit = performSuspending(__db, false, true) { _connection ->
    __deleteAdapterOfSessionExerciseEntity.handle(_connection, item)
  }

  public override suspend fun deleteSessionSet(`set`: SessionSetEntity): Unit = performSuspending(__db, false, true) { _connection ->
    __deleteAdapterOfSessionSetEntity.handle(_connection, set)
  }

  public override suspend fun deleteSet(`set`: WorkoutSetEntity): Unit = performSuspending(__db, false, true) { _connection ->
    __deleteAdapterOfWorkoutSetEntity.handle(_connection, set)
  }

  public override suspend fun updateExercise(exercise: ExerciseEntity): Unit = performSuspending(__db, false, true) { _connection ->
    __updateAdapterOfExerciseEntity.handle(_connection, exercise)
  }

  public override suspend fun updateWorkoutPlan(plan: WorkoutPlanEntity): Unit = performSuspending(__db, false, true) { _connection ->
    __updateAdapterOfWorkoutPlanEntity.handle(_connection, plan)
  }

  public override suspend fun updateRoutineExercise(item: RoutineExerciseEntity): Unit = performSuspending(__db, false, true) { _connection ->
    __updateAdapterOfRoutineExerciseEntity.handle(_connection, item)
  }

  public override suspend fun updateSession(session: WorkoutSessionEntity): Unit = performSuspending(__db, false, true) { _connection ->
    __updateAdapterOfWorkoutSessionEntity.handle(_connection, session)
  }

  public override suspend fun updateSessionExercise(item: SessionExerciseEntity): Unit = performSuspending(__db, false, true) { _connection ->
    __updateAdapterOfSessionExerciseEntity.handle(_connection, item)
  }

  public override suspend fun updateSessionSet(`set`: SessionSetEntity): Unit = performSuspending(__db, false, true) { _connection ->
    __updateAdapterOfSessionSetEntity.handle(_connection, set)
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
        val _columnIndexOfScheduleDaysCsv: Int = getColumnIndexOrThrow(_stmt, "scheduleDaysCsv")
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
          val _tmpScheduleDaysCsv: String
          _tmpScheduleDaysCsv = _stmt.getText(_columnIndexOfScheduleDaysCsv)
          _item = WorkoutPlanEntity(_tmpId,_tmpName,_tmpSubtitle,_tmpExerciseNamesCsv,_tmpIsHomeFriendly,_tmpScheduleDaysCsv)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override fun observeRoutinesWithExercises(): Flow<List<RoutineWithExercises>> {
    val _sql: String = "SELECT * FROM workout_plans ORDER BY id ASC"
    return createFlow(__db, true, arrayOf("routine_set", "routine_exercise", "workout_plans")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfName: Int = getColumnIndexOrThrow(_stmt, "name")
        val _columnIndexOfSubtitle: Int = getColumnIndexOrThrow(_stmt, "subtitle")
        val _columnIndexOfExerciseNamesCsv: Int = getColumnIndexOrThrow(_stmt, "exerciseNamesCsv")
        val _columnIndexOfIsHomeFriendly: Int = getColumnIndexOrThrow(_stmt, "isHomeFriendly")
        val _columnIndexOfScheduleDaysCsv: Int = getColumnIndexOrThrow(_stmt, "scheduleDaysCsv")
        val _collectionExercises: LongSparseArray<MutableList<RoutineExerciseWithSets>> = LongSparseArray<MutableList<RoutineExerciseWithSets>>()
        while (_stmt.step()) {
          val _tmpKey: Long
          _tmpKey = _stmt.getLong(_columnIndexOfId)
          if (!_collectionExercises.containsKey(_tmpKey)) {
            _collectionExercises.put(_tmpKey, mutableListOf())
          }
        }
        _stmt.reset()
        __fetchRelationshiproutineExerciseAscomAstraAppDataLocalEntityRoutineExerciseWithSets(_connection, _collectionExercises)
        val _result: MutableList<RoutineWithExercises> = mutableListOf()
        while (_stmt.step()) {
          val _item: RoutineWithExercises
          val _tmpPlan: WorkoutPlanEntity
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
          val _tmpScheduleDaysCsv: String
          _tmpScheduleDaysCsv = _stmt.getText(_columnIndexOfScheduleDaysCsv)
          _tmpPlan = WorkoutPlanEntity(_tmpId,_tmpName,_tmpSubtitle,_tmpExerciseNamesCsv,_tmpIsHomeFriendly,_tmpScheduleDaysCsv)
          val _tmpExercisesCollection: MutableList<RoutineExerciseWithSets>
          val _tmpKey_1: Long
          _tmpKey_1 = _stmt.getLong(_columnIndexOfId)
          _tmpExercisesCollection = checkNotNull(_collectionExercises.get(_tmpKey_1))
          _item = RoutineWithExercises(_tmpPlan,_tmpExercisesCollection)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun getRoutineWithExercisesOnce(planId: Long): RoutineWithExercises? {
    val _sql: String = "SELECT * FROM workout_plans WHERE id = ? LIMIT 1"
    return performSuspending(__db, true, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, planId)
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfName: Int = getColumnIndexOrThrow(_stmt, "name")
        val _columnIndexOfSubtitle: Int = getColumnIndexOrThrow(_stmt, "subtitle")
        val _columnIndexOfExerciseNamesCsv: Int = getColumnIndexOrThrow(_stmt, "exerciseNamesCsv")
        val _columnIndexOfIsHomeFriendly: Int = getColumnIndexOrThrow(_stmt, "isHomeFriendly")
        val _columnIndexOfScheduleDaysCsv: Int = getColumnIndexOrThrow(_stmt, "scheduleDaysCsv")
        val _collectionExercises: LongSparseArray<MutableList<RoutineExerciseWithSets>> = LongSparseArray<MutableList<RoutineExerciseWithSets>>()
        while (_stmt.step()) {
          val _tmpKey: Long
          _tmpKey = _stmt.getLong(_columnIndexOfId)
          if (!_collectionExercises.containsKey(_tmpKey)) {
            _collectionExercises.put(_tmpKey, mutableListOf())
          }
        }
        _stmt.reset()
        __fetchRelationshiproutineExerciseAscomAstraAppDataLocalEntityRoutineExerciseWithSets(_connection, _collectionExercises)
        val _result: RoutineWithExercises?
        if (_stmt.step()) {
          val _tmpPlan: WorkoutPlanEntity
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
          val _tmpScheduleDaysCsv: String
          _tmpScheduleDaysCsv = _stmt.getText(_columnIndexOfScheduleDaysCsv)
          _tmpPlan = WorkoutPlanEntity(_tmpId,_tmpName,_tmpSubtitle,_tmpExerciseNamesCsv,_tmpIsHomeFriendly,_tmpScheduleDaysCsv)
          val _tmpExercisesCollection: MutableList<RoutineExerciseWithSets>
          val _tmpKey_1: Long
          _tmpKey_1 = _stmt.getLong(_columnIndexOfId)
          _tmpExercisesCollection = checkNotNull(_collectionExercises.get(_tmpKey_1))
          _result = RoutineWithExercises(_tmpPlan,_tmpExercisesCollection)
        } else {
          _result = null
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun getAllWorkoutPlansOnce(): List<WorkoutPlanEntity> {
    val _sql: String = "SELECT * FROM workout_plans ORDER BY id ASC"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfName: Int = getColumnIndexOrThrow(_stmt, "name")
        val _columnIndexOfSubtitle: Int = getColumnIndexOrThrow(_stmt, "subtitle")
        val _columnIndexOfExerciseNamesCsv: Int = getColumnIndexOrThrow(_stmt, "exerciseNamesCsv")
        val _columnIndexOfIsHomeFriendly: Int = getColumnIndexOrThrow(_stmt, "isHomeFriendly")
        val _columnIndexOfScheduleDaysCsv: Int = getColumnIndexOrThrow(_stmt, "scheduleDaysCsv")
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
          val _tmpScheduleDaysCsv: String
          _tmpScheduleDaysCsv = _stmt.getText(_columnIndexOfScheduleDaysCsv)
          _item = WorkoutPlanEntity(_tmpId,_tmpName,_tmpSubtitle,_tmpExerciseNamesCsv,_tmpIsHomeFriendly,_tmpScheduleDaysCsv)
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

  public override suspend fun getRoutineExercisesForPlanOnce(planId: Long): List<RoutineExerciseEntity> {
    val _sql: String = "SELECT * FROM routine_exercise WHERE planId = ? ORDER BY position ASC"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, planId)
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfPlanId: Int = getColumnIndexOrThrow(_stmt, "planId")
        val _columnIndexOfExerciseId: Int = getColumnIndexOrThrow(_stmt, "exerciseId")
        val _columnIndexOfNameSnapshot: Int = getColumnIndexOrThrow(_stmt, "nameSnapshot")
        val _columnIndexOfPosition: Int = getColumnIndexOrThrow(_stmt, "position")
        val _columnIndexOfRestSeconds: Int = getColumnIndexOrThrow(_stmt, "restSeconds")
        val _columnIndexOfNote: Int = getColumnIndexOrThrow(_stmt, "note")
        val _columnIndexOfRepMode: Int = getColumnIndexOrThrow(_stmt, "repMode")
        val _result: MutableList<RoutineExerciseEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: RoutineExerciseEntity
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpPlanId: Long
          _tmpPlanId = _stmt.getLong(_columnIndexOfPlanId)
          val _tmpExerciseId: Long?
          if (_stmt.isNull(_columnIndexOfExerciseId)) {
            _tmpExerciseId = null
          } else {
            _tmpExerciseId = _stmt.getLong(_columnIndexOfExerciseId)
          }
          val _tmpNameSnapshot: String
          _tmpNameSnapshot = _stmt.getText(_columnIndexOfNameSnapshot)
          val _tmpPosition: Int
          _tmpPosition = _stmt.getLong(_columnIndexOfPosition).toInt()
          val _tmpRestSeconds: Int?
          if (_stmt.isNull(_columnIndexOfRestSeconds)) {
            _tmpRestSeconds = null
          } else {
            _tmpRestSeconds = _stmt.getLong(_columnIndexOfRestSeconds).toInt()
          }
          val _tmpNote: String
          _tmpNote = _stmt.getText(_columnIndexOfNote)
          val _tmpRepMode: RepMode
          val _tmp: String
          _tmp = _stmt.getText(_columnIndexOfRepMode)
          _tmpRepMode = __converters.toRepMode(_tmp)
          _item = RoutineExerciseEntity(_tmpId,_tmpPlanId,_tmpExerciseId,_tmpNameSnapshot,_tmpPosition,_tmpRestSeconds,_tmpNote,_tmpRepMode)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun getAllRoutineExercisesOnce(): List<RoutineExerciseEntity> {
    val _sql: String = "SELECT * FROM routine_exercise ORDER BY planId ASC, position ASC"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfPlanId: Int = getColumnIndexOrThrow(_stmt, "planId")
        val _columnIndexOfExerciseId: Int = getColumnIndexOrThrow(_stmt, "exerciseId")
        val _columnIndexOfNameSnapshot: Int = getColumnIndexOrThrow(_stmt, "nameSnapshot")
        val _columnIndexOfPosition: Int = getColumnIndexOrThrow(_stmt, "position")
        val _columnIndexOfRestSeconds: Int = getColumnIndexOrThrow(_stmt, "restSeconds")
        val _columnIndexOfNote: Int = getColumnIndexOrThrow(_stmt, "note")
        val _columnIndexOfRepMode: Int = getColumnIndexOrThrow(_stmt, "repMode")
        val _result: MutableList<RoutineExerciseEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: RoutineExerciseEntity
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpPlanId: Long
          _tmpPlanId = _stmt.getLong(_columnIndexOfPlanId)
          val _tmpExerciseId: Long?
          if (_stmt.isNull(_columnIndexOfExerciseId)) {
            _tmpExerciseId = null
          } else {
            _tmpExerciseId = _stmt.getLong(_columnIndexOfExerciseId)
          }
          val _tmpNameSnapshot: String
          _tmpNameSnapshot = _stmt.getText(_columnIndexOfNameSnapshot)
          val _tmpPosition: Int
          _tmpPosition = _stmt.getLong(_columnIndexOfPosition).toInt()
          val _tmpRestSeconds: Int?
          if (_stmt.isNull(_columnIndexOfRestSeconds)) {
            _tmpRestSeconds = null
          } else {
            _tmpRestSeconds = _stmt.getLong(_columnIndexOfRestSeconds).toInt()
          }
          val _tmpNote: String
          _tmpNote = _stmt.getText(_columnIndexOfNote)
          val _tmpRepMode: RepMode
          val _tmp: String
          _tmp = _stmt.getText(_columnIndexOfRepMode)
          _tmpRepMode = __converters.toRepMode(_tmp)
          _item = RoutineExerciseEntity(_tmpId,_tmpPlanId,_tmpExerciseId,_tmpNameSnapshot,_tmpPosition,_tmpRestSeconds,_tmpNote,_tmpRepMode)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun getUnlinkedRoutineExercisesOnce(): List<RoutineExerciseEntity> {
    val _sql: String = "SELECT * FROM routine_exercise WHERE exerciseId IS NULL"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfPlanId: Int = getColumnIndexOrThrow(_stmt, "planId")
        val _columnIndexOfExerciseId: Int = getColumnIndexOrThrow(_stmt, "exerciseId")
        val _columnIndexOfNameSnapshot: Int = getColumnIndexOrThrow(_stmt, "nameSnapshot")
        val _columnIndexOfPosition: Int = getColumnIndexOrThrow(_stmt, "position")
        val _columnIndexOfRestSeconds: Int = getColumnIndexOrThrow(_stmt, "restSeconds")
        val _columnIndexOfNote: Int = getColumnIndexOrThrow(_stmt, "note")
        val _columnIndexOfRepMode: Int = getColumnIndexOrThrow(_stmt, "repMode")
        val _result: MutableList<RoutineExerciseEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: RoutineExerciseEntity
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpPlanId: Long
          _tmpPlanId = _stmt.getLong(_columnIndexOfPlanId)
          val _tmpExerciseId: Long?
          if (_stmt.isNull(_columnIndexOfExerciseId)) {
            _tmpExerciseId = null
          } else {
            _tmpExerciseId = _stmt.getLong(_columnIndexOfExerciseId)
          }
          val _tmpNameSnapshot: String
          _tmpNameSnapshot = _stmt.getText(_columnIndexOfNameSnapshot)
          val _tmpPosition: Int
          _tmpPosition = _stmt.getLong(_columnIndexOfPosition).toInt()
          val _tmpRestSeconds: Int?
          if (_stmt.isNull(_columnIndexOfRestSeconds)) {
            _tmpRestSeconds = null
          } else {
            _tmpRestSeconds = _stmt.getLong(_columnIndexOfRestSeconds).toInt()
          }
          val _tmpNote: String
          _tmpNote = _stmt.getText(_columnIndexOfNote)
          val _tmpRepMode: RepMode
          val _tmp: String
          _tmp = _stmt.getText(_columnIndexOfRepMode)
          _tmpRepMode = __converters.toRepMode(_tmp)
          _item = RoutineExerciseEntity(_tmpId,_tmpPlanId,_tmpExerciseId,_tmpNameSnapshot,_tmpPosition,_tmpRestSeconds,_tmpNote,_tmpRepMode)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun countRoutineExercisesForPlan(planId: Long): Int {
    val _sql: String = "SELECT COUNT(*) FROM routine_exercise WHERE planId = ?"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, planId)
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

  public override suspend fun getRoutineSetsForExerciseOnce(routineExerciseId: Long): List<RoutineSetEntity> {
    val _sql: String = "SELECT * FROM routine_set WHERE routineExerciseId = ? ORDER BY position ASC"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, routineExerciseId)
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfRoutineExerciseId: Int = getColumnIndexOrThrow(_stmt, "routineExerciseId")
        val _columnIndexOfPosition: Int = getColumnIndexOrThrow(_stmt, "position")
        val _columnIndexOfKg: Int = getColumnIndexOrThrow(_stmt, "kg")
        val _columnIndexOfRepsMin: Int = getColumnIndexOrThrow(_stmt, "repsMin")
        val _columnIndexOfRepsMax: Int = getColumnIndexOrThrow(_stmt, "repsMax")
        val _result: MutableList<RoutineSetEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: RoutineSetEntity
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpRoutineExerciseId: Long
          _tmpRoutineExerciseId = _stmt.getLong(_columnIndexOfRoutineExerciseId)
          val _tmpPosition: Int
          _tmpPosition = _stmt.getLong(_columnIndexOfPosition).toInt()
          val _tmpKg: Double?
          if (_stmt.isNull(_columnIndexOfKg)) {
            _tmpKg = null
          } else {
            _tmpKg = _stmt.getDouble(_columnIndexOfKg)
          }
          val _tmpRepsMin: Int?
          if (_stmt.isNull(_columnIndexOfRepsMin)) {
            _tmpRepsMin = null
          } else {
            _tmpRepsMin = _stmt.getLong(_columnIndexOfRepsMin).toInt()
          }
          val _tmpRepsMax: Int?
          if (_stmt.isNull(_columnIndexOfRepsMax)) {
            _tmpRepsMax = null
          } else {
            _tmpRepsMax = _stmt.getLong(_columnIndexOfRepsMax).toInt()
          }
          _item = RoutineSetEntity(_tmpId,_tmpRoutineExerciseId,_tmpPosition,_tmpKg,_tmpRepsMin,_tmpRepsMax)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun getAllRoutineSetsOnce(): List<RoutineSetEntity> {
    val _sql: String = "SELECT * FROM routine_set ORDER BY routineExerciseId ASC, position ASC"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfRoutineExerciseId: Int = getColumnIndexOrThrow(_stmt, "routineExerciseId")
        val _columnIndexOfPosition: Int = getColumnIndexOrThrow(_stmt, "position")
        val _columnIndexOfKg: Int = getColumnIndexOrThrow(_stmt, "kg")
        val _columnIndexOfRepsMin: Int = getColumnIndexOrThrow(_stmt, "repsMin")
        val _columnIndexOfRepsMax: Int = getColumnIndexOrThrow(_stmt, "repsMax")
        val _result: MutableList<RoutineSetEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: RoutineSetEntity
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpRoutineExerciseId: Long
          _tmpRoutineExerciseId = _stmt.getLong(_columnIndexOfRoutineExerciseId)
          val _tmpPosition: Int
          _tmpPosition = _stmt.getLong(_columnIndexOfPosition).toInt()
          val _tmpKg: Double?
          if (_stmt.isNull(_columnIndexOfKg)) {
            _tmpKg = null
          } else {
            _tmpKg = _stmt.getDouble(_columnIndexOfKg)
          }
          val _tmpRepsMin: Int?
          if (_stmt.isNull(_columnIndexOfRepsMin)) {
            _tmpRepsMin = null
          } else {
            _tmpRepsMin = _stmt.getLong(_columnIndexOfRepsMin).toInt()
          }
          val _tmpRepsMax: Int?
          if (_stmt.isNull(_columnIndexOfRepsMax)) {
            _tmpRepsMax = null
          } else {
            _tmpRepsMax = _stmt.getLong(_columnIndexOfRepsMax).toInt()
          }
          _item = RoutineSetEntity(_tmpId,_tmpRoutineExerciseId,_tmpPosition,_tmpKg,_tmpRepsMin,_tmpRepsMax)
          _result.add(_item)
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
        val _columnIndexOfSourcePlanId: Int = getColumnIndexOrThrow(_stmt, "sourcePlanId")
        val _columnIndexOfRestTimerExerciseId: Int = getColumnIndexOrThrow(_stmt, "restTimerExerciseId")
        val _columnIndexOfRestTimerDeadlineMs: Int = getColumnIndexOrThrow(_stmt, "restTimerDeadlineMs")
        val _columnIndexOfOwnerUserId: Int = getColumnIndexOrThrow(_stmt, "ownerUserId")
        val _columnIndexOfGymName: Int = getColumnIndexOrThrow(_stmt, "gymName")
        val _columnIndexOfPhotoLocalPath: Int = getColumnIndexOrThrow(_stmt, "photoLocalPath")
        val _columnIndexOfPhotoRemoteUrl: Int = getColumnIndexOrThrow(_stmt, "photoRemoteUrl")
        val _columnIndexOfPhotoSyncStatus: Int = getColumnIndexOrThrow(_stmt, "photoSyncStatus")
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
          val _tmpSourcePlanId: Long?
          if (_stmt.isNull(_columnIndexOfSourcePlanId)) {
            _tmpSourcePlanId = null
          } else {
            _tmpSourcePlanId = _stmt.getLong(_columnIndexOfSourcePlanId)
          }
          val _tmpRestTimerExerciseId: Long?
          if (_stmt.isNull(_columnIndexOfRestTimerExerciseId)) {
            _tmpRestTimerExerciseId = null
          } else {
            _tmpRestTimerExerciseId = _stmt.getLong(_columnIndexOfRestTimerExerciseId)
          }
          val _tmpRestTimerDeadlineMs: Long?
          if (_stmt.isNull(_columnIndexOfRestTimerDeadlineMs)) {
            _tmpRestTimerDeadlineMs = null
          } else {
            _tmpRestTimerDeadlineMs = _stmt.getLong(_columnIndexOfRestTimerDeadlineMs)
          }
          val _tmpOwnerUserId: String
          _tmpOwnerUserId = _stmt.getText(_columnIndexOfOwnerUserId)
          val _tmpGymName: String?
          if (_stmt.isNull(_columnIndexOfGymName)) {
            _tmpGymName = null
          } else {
            _tmpGymName = _stmt.getText(_columnIndexOfGymName)
          }
          val _tmpPhotoLocalPath: String?
          if (_stmt.isNull(_columnIndexOfPhotoLocalPath)) {
            _tmpPhotoLocalPath = null
          } else {
            _tmpPhotoLocalPath = _stmt.getText(_columnIndexOfPhotoLocalPath)
          }
          val _tmpPhotoRemoteUrl: String?
          if (_stmt.isNull(_columnIndexOfPhotoRemoteUrl)) {
            _tmpPhotoRemoteUrl = null
          } else {
            _tmpPhotoRemoteUrl = _stmt.getText(_columnIndexOfPhotoRemoteUrl)
          }
          val _tmpPhotoSyncStatus: String
          _tmpPhotoSyncStatus = _stmt.getText(_columnIndexOfPhotoSyncStatus)
          _item = WorkoutSessionEntity(_tmpId,_tmpDateEpochDay,_tmpTitle,_tmpStartedAt,_tmpCompletedAt,_tmpNotes,_tmpSourcePlanId,_tmpRestTimerExerciseId,_tmpRestTimerDeadlineMs,_tmpOwnerUserId,_tmpGymName,_tmpPhotoLocalPath,_tmpPhotoRemoteUrl,_tmpPhotoSyncStatus)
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
        val _columnIndexOfSourcePlanId: Int = getColumnIndexOrThrow(_stmt, "sourcePlanId")
        val _columnIndexOfRestTimerExerciseId: Int = getColumnIndexOrThrow(_stmt, "restTimerExerciseId")
        val _columnIndexOfRestTimerDeadlineMs: Int = getColumnIndexOrThrow(_stmt, "restTimerDeadlineMs")
        val _columnIndexOfOwnerUserId: Int = getColumnIndexOrThrow(_stmt, "ownerUserId")
        val _columnIndexOfGymName: Int = getColumnIndexOrThrow(_stmt, "gymName")
        val _columnIndexOfPhotoLocalPath: Int = getColumnIndexOrThrow(_stmt, "photoLocalPath")
        val _columnIndexOfPhotoRemoteUrl: Int = getColumnIndexOrThrow(_stmt, "photoRemoteUrl")
        val _columnIndexOfPhotoSyncStatus: Int = getColumnIndexOrThrow(_stmt, "photoSyncStatus")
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
          val _tmpSourcePlanId: Long?
          if (_stmt.isNull(_columnIndexOfSourcePlanId)) {
            _tmpSourcePlanId = null
          } else {
            _tmpSourcePlanId = _stmt.getLong(_columnIndexOfSourcePlanId)
          }
          val _tmpRestTimerExerciseId: Long?
          if (_stmt.isNull(_columnIndexOfRestTimerExerciseId)) {
            _tmpRestTimerExerciseId = null
          } else {
            _tmpRestTimerExerciseId = _stmt.getLong(_columnIndexOfRestTimerExerciseId)
          }
          val _tmpRestTimerDeadlineMs: Long?
          if (_stmt.isNull(_columnIndexOfRestTimerDeadlineMs)) {
            _tmpRestTimerDeadlineMs = null
          } else {
            _tmpRestTimerDeadlineMs = _stmt.getLong(_columnIndexOfRestTimerDeadlineMs)
          }
          val _tmpOwnerUserId: String
          _tmpOwnerUserId = _stmt.getText(_columnIndexOfOwnerUserId)
          val _tmpGymName: String?
          if (_stmt.isNull(_columnIndexOfGymName)) {
            _tmpGymName = null
          } else {
            _tmpGymName = _stmt.getText(_columnIndexOfGymName)
          }
          val _tmpPhotoLocalPath: String?
          if (_stmt.isNull(_columnIndexOfPhotoLocalPath)) {
            _tmpPhotoLocalPath = null
          } else {
            _tmpPhotoLocalPath = _stmt.getText(_columnIndexOfPhotoLocalPath)
          }
          val _tmpPhotoRemoteUrl: String?
          if (_stmt.isNull(_columnIndexOfPhotoRemoteUrl)) {
            _tmpPhotoRemoteUrl = null
          } else {
            _tmpPhotoRemoteUrl = _stmt.getText(_columnIndexOfPhotoRemoteUrl)
          }
          val _tmpPhotoSyncStatus: String
          _tmpPhotoSyncStatus = _stmt.getText(_columnIndexOfPhotoSyncStatus)
          _result = WorkoutSessionEntity(_tmpId,_tmpDateEpochDay,_tmpTitle,_tmpStartedAt,_tmpCompletedAt,_tmpNotes,_tmpSourcePlanId,_tmpRestTimerExerciseId,_tmpRestTimerDeadlineMs,_tmpOwnerUserId,_tmpGymName,_tmpPhotoLocalPath,_tmpPhotoRemoteUrl,_tmpPhotoSyncStatus)
        } else {
          _result = null
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun getActiveSessionOnce(): WorkoutSessionEntity? {
    val _sql: String = "SELECT * FROM workout_sessions WHERE completedAt IS NULL ORDER BY startedAt DESC LIMIT 1"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfDateEpochDay: Int = getColumnIndexOrThrow(_stmt, "dateEpochDay")
        val _columnIndexOfTitle: Int = getColumnIndexOrThrow(_stmt, "title")
        val _columnIndexOfStartedAt: Int = getColumnIndexOrThrow(_stmt, "startedAt")
        val _columnIndexOfCompletedAt: Int = getColumnIndexOrThrow(_stmt, "completedAt")
        val _columnIndexOfNotes: Int = getColumnIndexOrThrow(_stmt, "notes")
        val _columnIndexOfSourcePlanId: Int = getColumnIndexOrThrow(_stmt, "sourcePlanId")
        val _columnIndexOfRestTimerExerciseId: Int = getColumnIndexOrThrow(_stmt, "restTimerExerciseId")
        val _columnIndexOfRestTimerDeadlineMs: Int = getColumnIndexOrThrow(_stmt, "restTimerDeadlineMs")
        val _columnIndexOfOwnerUserId: Int = getColumnIndexOrThrow(_stmt, "ownerUserId")
        val _columnIndexOfGymName: Int = getColumnIndexOrThrow(_stmt, "gymName")
        val _columnIndexOfPhotoLocalPath: Int = getColumnIndexOrThrow(_stmt, "photoLocalPath")
        val _columnIndexOfPhotoRemoteUrl: Int = getColumnIndexOrThrow(_stmt, "photoRemoteUrl")
        val _columnIndexOfPhotoSyncStatus: Int = getColumnIndexOrThrow(_stmt, "photoSyncStatus")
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
          val _tmpSourcePlanId: Long?
          if (_stmt.isNull(_columnIndexOfSourcePlanId)) {
            _tmpSourcePlanId = null
          } else {
            _tmpSourcePlanId = _stmt.getLong(_columnIndexOfSourcePlanId)
          }
          val _tmpRestTimerExerciseId: Long?
          if (_stmt.isNull(_columnIndexOfRestTimerExerciseId)) {
            _tmpRestTimerExerciseId = null
          } else {
            _tmpRestTimerExerciseId = _stmt.getLong(_columnIndexOfRestTimerExerciseId)
          }
          val _tmpRestTimerDeadlineMs: Long?
          if (_stmt.isNull(_columnIndexOfRestTimerDeadlineMs)) {
            _tmpRestTimerDeadlineMs = null
          } else {
            _tmpRestTimerDeadlineMs = _stmt.getLong(_columnIndexOfRestTimerDeadlineMs)
          }
          val _tmpOwnerUserId: String
          _tmpOwnerUserId = _stmt.getText(_columnIndexOfOwnerUserId)
          val _tmpGymName: String?
          if (_stmt.isNull(_columnIndexOfGymName)) {
            _tmpGymName = null
          } else {
            _tmpGymName = _stmt.getText(_columnIndexOfGymName)
          }
          val _tmpPhotoLocalPath: String?
          if (_stmt.isNull(_columnIndexOfPhotoLocalPath)) {
            _tmpPhotoLocalPath = null
          } else {
            _tmpPhotoLocalPath = _stmt.getText(_columnIndexOfPhotoLocalPath)
          }
          val _tmpPhotoRemoteUrl: String?
          if (_stmt.isNull(_columnIndexOfPhotoRemoteUrl)) {
            _tmpPhotoRemoteUrl = null
          } else {
            _tmpPhotoRemoteUrl = _stmt.getText(_columnIndexOfPhotoRemoteUrl)
          }
          val _tmpPhotoSyncStatus: String
          _tmpPhotoSyncStatus = _stmt.getText(_columnIndexOfPhotoSyncStatus)
          _result = WorkoutSessionEntity(_tmpId,_tmpDateEpochDay,_tmpTitle,_tmpStartedAt,_tmpCompletedAt,_tmpNotes,_tmpSourcePlanId,_tmpRestTimerExerciseId,_tmpRestTimerDeadlineMs,_tmpOwnerUserId,_tmpGymName,_tmpPhotoLocalPath,_tmpPhotoRemoteUrl,_tmpPhotoSyncStatus)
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
        val _columnIndexOfSourcePlanId: Int = getColumnIndexOrThrow(_stmt, "sourcePlanId")
        val _columnIndexOfRestTimerExerciseId: Int = getColumnIndexOrThrow(_stmt, "restTimerExerciseId")
        val _columnIndexOfRestTimerDeadlineMs: Int = getColumnIndexOrThrow(_stmt, "restTimerDeadlineMs")
        val _columnIndexOfOwnerUserId: Int = getColumnIndexOrThrow(_stmt, "ownerUserId")
        val _columnIndexOfGymName: Int = getColumnIndexOrThrow(_stmt, "gymName")
        val _columnIndexOfPhotoLocalPath: Int = getColumnIndexOrThrow(_stmt, "photoLocalPath")
        val _columnIndexOfPhotoRemoteUrl: Int = getColumnIndexOrThrow(_stmt, "photoRemoteUrl")
        val _columnIndexOfPhotoSyncStatus: Int = getColumnIndexOrThrow(_stmt, "photoSyncStatus")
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
          val _tmpSourcePlanId: Long?
          if (_stmt.isNull(_columnIndexOfSourcePlanId)) {
            _tmpSourcePlanId = null
          } else {
            _tmpSourcePlanId = _stmt.getLong(_columnIndexOfSourcePlanId)
          }
          val _tmpRestTimerExerciseId: Long?
          if (_stmt.isNull(_columnIndexOfRestTimerExerciseId)) {
            _tmpRestTimerExerciseId = null
          } else {
            _tmpRestTimerExerciseId = _stmt.getLong(_columnIndexOfRestTimerExerciseId)
          }
          val _tmpRestTimerDeadlineMs: Long?
          if (_stmt.isNull(_columnIndexOfRestTimerDeadlineMs)) {
            _tmpRestTimerDeadlineMs = null
          } else {
            _tmpRestTimerDeadlineMs = _stmt.getLong(_columnIndexOfRestTimerDeadlineMs)
          }
          val _tmpOwnerUserId: String
          _tmpOwnerUserId = _stmt.getText(_columnIndexOfOwnerUserId)
          val _tmpGymName: String?
          if (_stmt.isNull(_columnIndexOfGymName)) {
            _tmpGymName = null
          } else {
            _tmpGymName = _stmt.getText(_columnIndexOfGymName)
          }
          val _tmpPhotoLocalPath: String?
          if (_stmt.isNull(_columnIndexOfPhotoLocalPath)) {
            _tmpPhotoLocalPath = null
          } else {
            _tmpPhotoLocalPath = _stmt.getText(_columnIndexOfPhotoLocalPath)
          }
          val _tmpPhotoRemoteUrl: String?
          if (_stmt.isNull(_columnIndexOfPhotoRemoteUrl)) {
            _tmpPhotoRemoteUrl = null
          } else {
            _tmpPhotoRemoteUrl = _stmt.getText(_columnIndexOfPhotoRemoteUrl)
          }
          val _tmpPhotoSyncStatus: String
          _tmpPhotoSyncStatus = _stmt.getText(_columnIndexOfPhotoSyncStatus)
          _item = WorkoutSessionEntity(_tmpId,_tmpDateEpochDay,_tmpTitle,_tmpStartedAt,_tmpCompletedAt,_tmpNotes,_tmpSourcePlanId,_tmpRestTimerExerciseId,_tmpRestTimerDeadlineMs,_tmpOwnerUserId,_tmpGymName,_tmpPhotoLocalPath,_tmpPhotoRemoteUrl,_tmpPhotoSyncStatus)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun getSessionById(id: Long): WorkoutSessionEntity? {
    val _sql: String = "SELECT * FROM workout_sessions WHERE id = ? LIMIT 1"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, id)
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfDateEpochDay: Int = getColumnIndexOrThrow(_stmt, "dateEpochDay")
        val _columnIndexOfTitle: Int = getColumnIndexOrThrow(_stmt, "title")
        val _columnIndexOfStartedAt: Int = getColumnIndexOrThrow(_stmt, "startedAt")
        val _columnIndexOfCompletedAt: Int = getColumnIndexOrThrow(_stmt, "completedAt")
        val _columnIndexOfNotes: Int = getColumnIndexOrThrow(_stmt, "notes")
        val _columnIndexOfSourcePlanId: Int = getColumnIndexOrThrow(_stmt, "sourcePlanId")
        val _columnIndexOfRestTimerExerciseId: Int = getColumnIndexOrThrow(_stmt, "restTimerExerciseId")
        val _columnIndexOfRestTimerDeadlineMs: Int = getColumnIndexOrThrow(_stmt, "restTimerDeadlineMs")
        val _columnIndexOfOwnerUserId: Int = getColumnIndexOrThrow(_stmt, "ownerUserId")
        val _columnIndexOfGymName: Int = getColumnIndexOrThrow(_stmt, "gymName")
        val _columnIndexOfPhotoLocalPath: Int = getColumnIndexOrThrow(_stmt, "photoLocalPath")
        val _columnIndexOfPhotoRemoteUrl: Int = getColumnIndexOrThrow(_stmt, "photoRemoteUrl")
        val _columnIndexOfPhotoSyncStatus: Int = getColumnIndexOrThrow(_stmt, "photoSyncStatus")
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
          val _tmpSourcePlanId: Long?
          if (_stmt.isNull(_columnIndexOfSourcePlanId)) {
            _tmpSourcePlanId = null
          } else {
            _tmpSourcePlanId = _stmt.getLong(_columnIndexOfSourcePlanId)
          }
          val _tmpRestTimerExerciseId: Long?
          if (_stmt.isNull(_columnIndexOfRestTimerExerciseId)) {
            _tmpRestTimerExerciseId = null
          } else {
            _tmpRestTimerExerciseId = _stmt.getLong(_columnIndexOfRestTimerExerciseId)
          }
          val _tmpRestTimerDeadlineMs: Long?
          if (_stmt.isNull(_columnIndexOfRestTimerDeadlineMs)) {
            _tmpRestTimerDeadlineMs = null
          } else {
            _tmpRestTimerDeadlineMs = _stmt.getLong(_columnIndexOfRestTimerDeadlineMs)
          }
          val _tmpOwnerUserId: String
          _tmpOwnerUserId = _stmt.getText(_columnIndexOfOwnerUserId)
          val _tmpGymName: String?
          if (_stmt.isNull(_columnIndexOfGymName)) {
            _tmpGymName = null
          } else {
            _tmpGymName = _stmt.getText(_columnIndexOfGymName)
          }
          val _tmpPhotoLocalPath: String?
          if (_stmt.isNull(_columnIndexOfPhotoLocalPath)) {
            _tmpPhotoLocalPath = null
          } else {
            _tmpPhotoLocalPath = _stmt.getText(_columnIndexOfPhotoLocalPath)
          }
          val _tmpPhotoRemoteUrl: String?
          if (_stmt.isNull(_columnIndexOfPhotoRemoteUrl)) {
            _tmpPhotoRemoteUrl = null
          } else {
            _tmpPhotoRemoteUrl = _stmt.getText(_columnIndexOfPhotoRemoteUrl)
          }
          val _tmpPhotoSyncStatus: String
          _tmpPhotoSyncStatus = _stmt.getText(_columnIndexOfPhotoSyncStatus)
          _result = WorkoutSessionEntity(_tmpId,_tmpDateEpochDay,_tmpTitle,_tmpStartedAt,_tmpCompletedAt,_tmpNotes,_tmpSourcePlanId,_tmpRestTimerExerciseId,_tmpRestTimerDeadlineMs,_tmpOwnerUserId,_tmpGymName,_tmpPhotoLocalPath,_tmpPhotoRemoteUrl,_tmpPhotoSyncStatus)
        } else {
          _result = null
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun countCompletedSessions(): Int {
    val _sql: String = "SELECT COUNT(*) FROM workout_sessions WHERE completedAt IS NOT NULL"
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

  public override fun observeSessionExercisesWithSets(sessionId: Long): Flow<List<SessionExerciseWithSets>> {
    val _sql: String = "SELECT * FROM session_exercise WHERE sessionId = ? ORDER BY position ASC"
    return createFlow(__db, true, arrayOf("session_set", "session_exercise")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, sessionId)
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfSessionId: Int = getColumnIndexOrThrow(_stmt, "sessionId")
        val _columnIndexOfExerciseId: Int = getColumnIndexOrThrow(_stmt, "exerciseId")
        val _columnIndexOfNameSnapshot: Int = getColumnIndexOrThrow(_stmt, "nameSnapshot")
        val _columnIndexOfMuscleGroup: Int = getColumnIndexOrThrow(_stmt, "muscleGroup")
        val _columnIndexOfEquipmentSnapshot: Int = getColumnIndexOrThrow(_stmt, "equipmentSnapshot")
        val _columnIndexOfIsBodyweight: Int = getColumnIndexOrThrow(_stmt, "isBodyweight")
        val _columnIndexOfPosition: Int = getColumnIndexOrThrow(_stmt, "position")
        val _columnIndexOfRestSeconds: Int = getColumnIndexOrThrow(_stmt, "restSeconds")
        val _columnIndexOfNote: Int = getColumnIndexOrThrow(_stmt, "note")
        val _columnIndexOfRepMode: Int = getColumnIndexOrThrow(_stmt, "repMode")
        val _collectionSets: LongSparseArray<MutableList<SessionSetEntity>> = LongSparseArray<MutableList<SessionSetEntity>>()
        while (_stmt.step()) {
          val _tmpKey: Long
          _tmpKey = _stmt.getLong(_columnIndexOfId)
          if (!_collectionSets.containsKey(_tmpKey)) {
            _collectionSets.put(_tmpKey, mutableListOf())
          }
        }
        _stmt.reset()
        __fetchRelationshipsessionSetAscomAstraAppDataLocalEntitySessionSetEntity(_connection, _collectionSets)
        val _result: MutableList<SessionExerciseWithSets> = mutableListOf()
        while (_stmt.step()) {
          val _item: SessionExerciseWithSets
          val _tmpExercise: SessionExerciseEntity
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpSessionId: Long
          _tmpSessionId = _stmt.getLong(_columnIndexOfSessionId)
          val _tmpExerciseId: Long?
          if (_stmt.isNull(_columnIndexOfExerciseId)) {
            _tmpExerciseId = null
          } else {
            _tmpExerciseId = _stmt.getLong(_columnIndexOfExerciseId)
          }
          val _tmpNameSnapshot: String
          _tmpNameSnapshot = _stmt.getText(_columnIndexOfNameSnapshot)
          val _tmpMuscleGroup: MuscleGroup
          val _tmp: String
          _tmp = _stmt.getText(_columnIndexOfMuscleGroup)
          _tmpMuscleGroup = __converters.toMuscleGroup(_tmp)
          val _tmpEquipmentSnapshot: String
          _tmpEquipmentSnapshot = _stmt.getText(_columnIndexOfEquipmentSnapshot)
          val _tmpIsBodyweight: Boolean
          val _tmp_1: Int
          _tmp_1 = _stmt.getLong(_columnIndexOfIsBodyweight).toInt()
          _tmpIsBodyweight = _tmp_1 != 0
          val _tmpPosition: Int
          _tmpPosition = _stmt.getLong(_columnIndexOfPosition).toInt()
          val _tmpRestSeconds: Int?
          if (_stmt.isNull(_columnIndexOfRestSeconds)) {
            _tmpRestSeconds = null
          } else {
            _tmpRestSeconds = _stmt.getLong(_columnIndexOfRestSeconds).toInt()
          }
          val _tmpNote: String
          _tmpNote = _stmt.getText(_columnIndexOfNote)
          val _tmpRepMode: RepMode
          val _tmp_2: String
          _tmp_2 = _stmt.getText(_columnIndexOfRepMode)
          _tmpRepMode = __converters.toRepMode(_tmp_2)
          _tmpExercise = SessionExerciseEntity(_tmpId,_tmpSessionId,_tmpExerciseId,_tmpNameSnapshot,_tmpMuscleGroup,_tmpEquipmentSnapshot,_tmpIsBodyweight,_tmpPosition,_tmpRestSeconds,_tmpNote,_tmpRepMode)
          val _tmpSetsCollection: MutableList<SessionSetEntity>
          val _tmpKey_1: Long
          _tmpKey_1 = _stmt.getLong(_columnIndexOfId)
          _tmpSetsCollection = checkNotNull(_collectionSets.get(_tmpKey_1))
          _item = SessionExerciseWithSets(_tmpExercise,_tmpSetsCollection)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun getSessionExercisesOnce(sessionId: Long): List<SessionExerciseEntity> {
    val _sql: String = "SELECT * FROM session_exercise WHERE sessionId = ? ORDER BY position ASC"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, sessionId)
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfSessionId: Int = getColumnIndexOrThrow(_stmt, "sessionId")
        val _columnIndexOfExerciseId: Int = getColumnIndexOrThrow(_stmt, "exerciseId")
        val _columnIndexOfNameSnapshot: Int = getColumnIndexOrThrow(_stmt, "nameSnapshot")
        val _columnIndexOfMuscleGroup: Int = getColumnIndexOrThrow(_stmt, "muscleGroup")
        val _columnIndexOfEquipmentSnapshot: Int = getColumnIndexOrThrow(_stmt, "equipmentSnapshot")
        val _columnIndexOfIsBodyweight: Int = getColumnIndexOrThrow(_stmt, "isBodyweight")
        val _columnIndexOfPosition: Int = getColumnIndexOrThrow(_stmt, "position")
        val _columnIndexOfRestSeconds: Int = getColumnIndexOrThrow(_stmt, "restSeconds")
        val _columnIndexOfNote: Int = getColumnIndexOrThrow(_stmt, "note")
        val _columnIndexOfRepMode: Int = getColumnIndexOrThrow(_stmt, "repMode")
        val _result: MutableList<SessionExerciseEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: SessionExerciseEntity
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpSessionId: Long
          _tmpSessionId = _stmt.getLong(_columnIndexOfSessionId)
          val _tmpExerciseId: Long?
          if (_stmt.isNull(_columnIndexOfExerciseId)) {
            _tmpExerciseId = null
          } else {
            _tmpExerciseId = _stmt.getLong(_columnIndexOfExerciseId)
          }
          val _tmpNameSnapshot: String
          _tmpNameSnapshot = _stmt.getText(_columnIndexOfNameSnapshot)
          val _tmpMuscleGroup: MuscleGroup
          val _tmp: String
          _tmp = _stmt.getText(_columnIndexOfMuscleGroup)
          _tmpMuscleGroup = __converters.toMuscleGroup(_tmp)
          val _tmpEquipmentSnapshot: String
          _tmpEquipmentSnapshot = _stmt.getText(_columnIndexOfEquipmentSnapshot)
          val _tmpIsBodyweight: Boolean
          val _tmp_1: Int
          _tmp_1 = _stmt.getLong(_columnIndexOfIsBodyweight).toInt()
          _tmpIsBodyweight = _tmp_1 != 0
          val _tmpPosition: Int
          _tmpPosition = _stmt.getLong(_columnIndexOfPosition).toInt()
          val _tmpRestSeconds: Int?
          if (_stmt.isNull(_columnIndexOfRestSeconds)) {
            _tmpRestSeconds = null
          } else {
            _tmpRestSeconds = _stmt.getLong(_columnIndexOfRestSeconds).toInt()
          }
          val _tmpNote: String
          _tmpNote = _stmt.getText(_columnIndexOfNote)
          val _tmpRepMode: RepMode
          val _tmp_2: String
          _tmp_2 = _stmt.getText(_columnIndexOfRepMode)
          _tmpRepMode = __converters.toRepMode(_tmp_2)
          _item = SessionExerciseEntity(_tmpId,_tmpSessionId,_tmpExerciseId,_tmpNameSnapshot,_tmpMuscleGroup,_tmpEquipmentSnapshot,_tmpIsBodyweight,_tmpPosition,_tmpRestSeconds,_tmpNote,_tmpRepMode)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun getAllSessionExercisesOnce(): List<SessionExerciseEntity> {
    val _sql: String = "SELECT * FROM session_exercise ORDER BY sessionId ASC, position ASC"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfSessionId: Int = getColumnIndexOrThrow(_stmt, "sessionId")
        val _columnIndexOfExerciseId: Int = getColumnIndexOrThrow(_stmt, "exerciseId")
        val _columnIndexOfNameSnapshot: Int = getColumnIndexOrThrow(_stmt, "nameSnapshot")
        val _columnIndexOfMuscleGroup: Int = getColumnIndexOrThrow(_stmt, "muscleGroup")
        val _columnIndexOfEquipmentSnapshot: Int = getColumnIndexOrThrow(_stmt, "equipmentSnapshot")
        val _columnIndexOfIsBodyweight: Int = getColumnIndexOrThrow(_stmt, "isBodyweight")
        val _columnIndexOfPosition: Int = getColumnIndexOrThrow(_stmt, "position")
        val _columnIndexOfRestSeconds: Int = getColumnIndexOrThrow(_stmt, "restSeconds")
        val _columnIndexOfNote: Int = getColumnIndexOrThrow(_stmt, "note")
        val _columnIndexOfRepMode: Int = getColumnIndexOrThrow(_stmt, "repMode")
        val _result: MutableList<SessionExerciseEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: SessionExerciseEntity
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpSessionId: Long
          _tmpSessionId = _stmt.getLong(_columnIndexOfSessionId)
          val _tmpExerciseId: Long?
          if (_stmt.isNull(_columnIndexOfExerciseId)) {
            _tmpExerciseId = null
          } else {
            _tmpExerciseId = _stmt.getLong(_columnIndexOfExerciseId)
          }
          val _tmpNameSnapshot: String
          _tmpNameSnapshot = _stmt.getText(_columnIndexOfNameSnapshot)
          val _tmpMuscleGroup: MuscleGroup
          val _tmp: String
          _tmp = _stmt.getText(_columnIndexOfMuscleGroup)
          _tmpMuscleGroup = __converters.toMuscleGroup(_tmp)
          val _tmpEquipmentSnapshot: String
          _tmpEquipmentSnapshot = _stmt.getText(_columnIndexOfEquipmentSnapshot)
          val _tmpIsBodyweight: Boolean
          val _tmp_1: Int
          _tmp_1 = _stmt.getLong(_columnIndexOfIsBodyweight).toInt()
          _tmpIsBodyweight = _tmp_1 != 0
          val _tmpPosition: Int
          _tmpPosition = _stmt.getLong(_columnIndexOfPosition).toInt()
          val _tmpRestSeconds: Int?
          if (_stmt.isNull(_columnIndexOfRestSeconds)) {
            _tmpRestSeconds = null
          } else {
            _tmpRestSeconds = _stmt.getLong(_columnIndexOfRestSeconds).toInt()
          }
          val _tmpNote: String
          _tmpNote = _stmt.getText(_columnIndexOfNote)
          val _tmpRepMode: RepMode
          val _tmp_2: String
          _tmp_2 = _stmt.getText(_columnIndexOfRepMode)
          _tmpRepMode = __converters.toRepMode(_tmp_2)
          _item = SessionExerciseEntity(_tmpId,_tmpSessionId,_tmpExerciseId,_tmpNameSnapshot,_tmpMuscleGroup,_tmpEquipmentSnapshot,_tmpIsBodyweight,_tmpPosition,_tmpRestSeconds,_tmpNote,_tmpRepMode)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun getSessionExerciseById(id: Long): SessionExerciseEntity? {
    val _sql: String = "SELECT * FROM session_exercise WHERE id = ? LIMIT 1"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, id)
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfSessionId: Int = getColumnIndexOrThrow(_stmt, "sessionId")
        val _columnIndexOfExerciseId: Int = getColumnIndexOrThrow(_stmt, "exerciseId")
        val _columnIndexOfNameSnapshot: Int = getColumnIndexOrThrow(_stmt, "nameSnapshot")
        val _columnIndexOfMuscleGroup: Int = getColumnIndexOrThrow(_stmt, "muscleGroup")
        val _columnIndexOfEquipmentSnapshot: Int = getColumnIndexOrThrow(_stmt, "equipmentSnapshot")
        val _columnIndexOfIsBodyweight: Int = getColumnIndexOrThrow(_stmt, "isBodyweight")
        val _columnIndexOfPosition: Int = getColumnIndexOrThrow(_stmt, "position")
        val _columnIndexOfRestSeconds: Int = getColumnIndexOrThrow(_stmt, "restSeconds")
        val _columnIndexOfNote: Int = getColumnIndexOrThrow(_stmt, "note")
        val _columnIndexOfRepMode: Int = getColumnIndexOrThrow(_stmt, "repMode")
        val _result: SessionExerciseEntity?
        if (_stmt.step()) {
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpSessionId: Long
          _tmpSessionId = _stmt.getLong(_columnIndexOfSessionId)
          val _tmpExerciseId: Long?
          if (_stmt.isNull(_columnIndexOfExerciseId)) {
            _tmpExerciseId = null
          } else {
            _tmpExerciseId = _stmt.getLong(_columnIndexOfExerciseId)
          }
          val _tmpNameSnapshot: String
          _tmpNameSnapshot = _stmt.getText(_columnIndexOfNameSnapshot)
          val _tmpMuscleGroup: MuscleGroup
          val _tmp: String
          _tmp = _stmt.getText(_columnIndexOfMuscleGroup)
          _tmpMuscleGroup = __converters.toMuscleGroup(_tmp)
          val _tmpEquipmentSnapshot: String
          _tmpEquipmentSnapshot = _stmt.getText(_columnIndexOfEquipmentSnapshot)
          val _tmpIsBodyweight: Boolean
          val _tmp_1: Int
          _tmp_1 = _stmt.getLong(_columnIndexOfIsBodyweight).toInt()
          _tmpIsBodyweight = _tmp_1 != 0
          val _tmpPosition: Int
          _tmpPosition = _stmt.getLong(_columnIndexOfPosition).toInt()
          val _tmpRestSeconds: Int?
          if (_stmt.isNull(_columnIndexOfRestSeconds)) {
            _tmpRestSeconds = null
          } else {
            _tmpRestSeconds = _stmt.getLong(_columnIndexOfRestSeconds).toInt()
          }
          val _tmpNote: String
          _tmpNote = _stmt.getText(_columnIndexOfNote)
          val _tmpRepMode: RepMode
          val _tmp_2: String
          _tmp_2 = _stmt.getText(_columnIndexOfRepMode)
          _tmpRepMode = __converters.toRepMode(_tmp_2)
          _result = SessionExerciseEntity(_tmpId,_tmpSessionId,_tmpExerciseId,_tmpNameSnapshot,_tmpMuscleGroup,_tmpEquipmentSnapshot,_tmpIsBodyweight,_tmpPosition,_tmpRestSeconds,_tmpNote,_tmpRepMode)
        } else {
          _result = null
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun getSessionSetsOnce(sessionExerciseId: Long): List<SessionSetEntity> {
    val _sql: String = "SELECT * FROM session_set WHERE sessionExerciseId = ? ORDER BY position ASC"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, sessionExerciseId)
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfSessionExerciseId: Int = getColumnIndexOrThrow(_stmt, "sessionExerciseId")
        val _columnIndexOfPosition: Int = getColumnIndexOrThrow(_stmt, "position")
        val _columnIndexOfTargetKg: Int = getColumnIndexOrThrow(_stmt, "targetKg")
        val _columnIndexOfTargetRepsMin: Int = getColumnIndexOrThrow(_stmt, "targetRepsMin")
        val _columnIndexOfTargetRepsMax: Int = getColumnIndexOrThrow(_stmt, "targetRepsMax")
        val _columnIndexOfDraftKgText: Int = getColumnIndexOrThrow(_stmt, "draftKgText")
        val _columnIndexOfDraftRepsText: Int = getColumnIndexOrThrow(_stmt, "draftRepsText")
        val _columnIndexOfIsCompleted: Int = getColumnIndexOrThrow(_stmt, "isCompleted")
        val _result: MutableList<SessionSetEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: SessionSetEntity
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpSessionExerciseId: Long
          _tmpSessionExerciseId = _stmt.getLong(_columnIndexOfSessionExerciseId)
          val _tmpPosition: Int
          _tmpPosition = _stmt.getLong(_columnIndexOfPosition).toInt()
          val _tmpTargetKg: Double?
          if (_stmt.isNull(_columnIndexOfTargetKg)) {
            _tmpTargetKg = null
          } else {
            _tmpTargetKg = _stmt.getDouble(_columnIndexOfTargetKg)
          }
          val _tmpTargetRepsMin: Int?
          if (_stmt.isNull(_columnIndexOfTargetRepsMin)) {
            _tmpTargetRepsMin = null
          } else {
            _tmpTargetRepsMin = _stmt.getLong(_columnIndexOfTargetRepsMin).toInt()
          }
          val _tmpTargetRepsMax: Int?
          if (_stmt.isNull(_columnIndexOfTargetRepsMax)) {
            _tmpTargetRepsMax = null
          } else {
            _tmpTargetRepsMax = _stmt.getLong(_columnIndexOfTargetRepsMax).toInt()
          }
          val _tmpDraftKgText: String
          _tmpDraftKgText = _stmt.getText(_columnIndexOfDraftKgText)
          val _tmpDraftRepsText: String
          _tmpDraftRepsText = _stmt.getText(_columnIndexOfDraftRepsText)
          val _tmpIsCompleted: Boolean
          val _tmp: Int
          _tmp = _stmt.getLong(_columnIndexOfIsCompleted).toInt()
          _tmpIsCompleted = _tmp != 0
          _item = SessionSetEntity(_tmpId,_tmpSessionExerciseId,_tmpPosition,_tmpTargetKg,_tmpTargetRepsMin,_tmpTargetRepsMax,_tmpDraftKgText,_tmpDraftRepsText,_tmpIsCompleted)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun getAllSessionSetsOnce(): List<SessionSetEntity> {
    val _sql: String = "SELECT * FROM session_set ORDER BY sessionExerciseId ASC, position ASC"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfSessionExerciseId: Int = getColumnIndexOrThrow(_stmt, "sessionExerciseId")
        val _columnIndexOfPosition: Int = getColumnIndexOrThrow(_stmt, "position")
        val _columnIndexOfTargetKg: Int = getColumnIndexOrThrow(_stmt, "targetKg")
        val _columnIndexOfTargetRepsMin: Int = getColumnIndexOrThrow(_stmt, "targetRepsMin")
        val _columnIndexOfTargetRepsMax: Int = getColumnIndexOrThrow(_stmt, "targetRepsMax")
        val _columnIndexOfDraftKgText: Int = getColumnIndexOrThrow(_stmt, "draftKgText")
        val _columnIndexOfDraftRepsText: Int = getColumnIndexOrThrow(_stmt, "draftRepsText")
        val _columnIndexOfIsCompleted: Int = getColumnIndexOrThrow(_stmt, "isCompleted")
        val _result: MutableList<SessionSetEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: SessionSetEntity
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpSessionExerciseId: Long
          _tmpSessionExerciseId = _stmt.getLong(_columnIndexOfSessionExerciseId)
          val _tmpPosition: Int
          _tmpPosition = _stmt.getLong(_columnIndexOfPosition).toInt()
          val _tmpTargetKg: Double?
          if (_stmt.isNull(_columnIndexOfTargetKg)) {
            _tmpTargetKg = null
          } else {
            _tmpTargetKg = _stmt.getDouble(_columnIndexOfTargetKg)
          }
          val _tmpTargetRepsMin: Int?
          if (_stmt.isNull(_columnIndexOfTargetRepsMin)) {
            _tmpTargetRepsMin = null
          } else {
            _tmpTargetRepsMin = _stmt.getLong(_columnIndexOfTargetRepsMin).toInt()
          }
          val _tmpTargetRepsMax: Int?
          if (_stmt.isNull(_columnIndexOfTargetRepsMax)) {
            _tmpTargetRepsMax = null
          } else {
            _tmpTargetRepsMax = _stmt.getLong(_columnIndexOfTargetRepsMax).toInt()
          }
          val _tmpDraftKgText: String
          _tmpDraftKgText = _stmt.getText(_columnIndexOfDraftKgText)
          val _tmpDraftRepsText: String
          _tmpDraftRepsText = _stmt.getText(_columnIndexOfDraftRepsText)
          val _tmpIsCompleted: Boolean
          val _tmp: Int
          _tmp = _stmt.getLong(_columnIndexOfIsCompleted).toInt()
          _tmpIsCompleted = _tmp != 0
          _item = SessionSetEntity(_tmpId,_tmpSessionExerciseId,_tmpPosition,_tmpTargetKg,_tmpTargetRepsMin,_tmpTargetRepsMax,_tmpDraftKgText,_tmpDraftRepsText,_tmpIsCompleted)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun getSessionSetById(id: Long): SessionSetEntity? {
    val _sql: String = "SELECT * FROM session_set WHERE id = ? LIMIT 1"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, id)
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfSessionExerciseId: Int = getColumnIndexOrThrow(_stmt, "sessionExerciseId")
        val _columnIndexOfPosition: Int = getColumnIndexOrThrow(_stmt, "position")
        val _columnIndexOfTargetKg: Int = getColumnIndexOrThrow(_stmt, "targetKg")
        val _columnIndexOfTargetRepsMin: Int = getColumnIndexOrThrow(_stmt, "targetRepsMin")
        val _columnIndexOfTargetRepsMax: Int = getColumnIndexOrThrow(_stmt, "targetRepsMax")
        val _columnIndexOfDraftKgText: Int = getColumnIndexOrThrow(_stmt, "draftKgText")
        val _columnIndexOfDraftRepsText: Int = getColumnIndexOrThrow(_stmt, "draftRepsText")
        val _columnIndexOfIsCompleted: Int = getColumnIndexOrThrow(_stmt, "isCompleted")
        val _result: SessionSetEntity?
        if (_stmt.step()) {
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpSessionExerciseId: Long
          _tmpSessionExerciseId = _stmt.getLong(_columnIndexOfSessionExerciseId)
          val _tmpPosition: Int
          _tmpPosition = _stmt.getLong(_columnIndexOfPosition).toInt()
          val _tmpTargetKg: Double?
          if (_stmt.isNull(_columnIndexOfTargetKg)) {
            _tmpTargetKg = null
          } else {
            _tmpTargetKg = _stmt.getDouble(_columnIndexOfTargetKg)
          }
          val _tmpTargetRepsMin: Int?
          if (_stmt.isNull(_columnIndexOfTargetRepsMin)) {
            _tmpTargetRepsMin = null
          } else {
            _tmpTargetRepsMin = _stmt.getLong(_columnIndexOfTargetRepsMin).toInt()
          }
          val _tmpTargetRepsMax: Int?
          if (_stmt.isNull(_columnIndexOfTargetRepsMax)) {
            _tmpTargetRepsMax = null
          } else {
            _tmpTargetRepsMax = _stmt.getLong(_columnIndexOfTargetRepsMax).toInt()
          }
          val _tmpDraftKgText: String
          _tmpDraftKgText = _stmt.getText(_columnIndexOfDraftKgText)
          val _tmpDraftRepsText: String
          _tmpDraftRepsText = _stmt.getText(_columnIndexOfDraftRepsText)
          val _tmpIsCompleted: Boolean
          val _tmp: Int
          _tmp = _stmt.getLong(_columnIndexOfIsCompleted).toInt()
          _tmpIsCompleted = _tmp != 0
          _result = SessionSetEntity(_tmpId,_tmpSessionExerciseId,_tmpPosition,_tmpTargetKg,_tmpTargetRepsMin,_tmpTargetRepsMax,_tmpDraftKgText,_tmpDraftRepsText,_tmpIsCompleted)
        } else {
          _result = null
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
        val _columnIndexOfPrDetail: Int = getColumnIndexOrThrow(_stmt, "prDetail")
        val _columnIndexOfLoggedAt: Int = getColumnIndexOrThrow(_stmt, "loggedAt")
        val _columnIndexOfSessionSetId: Int = getColumnIndexOrThrow(_stmt, "sessionSetId")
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
          val _tmpPrDetail: String
          _tmpPrDetail = _stmt.getText(_columnIndexOfPrDetail)
          val _tmpLoggedAt: Long
          _tmpLoggedAt = _stmt.getLong(_columnIndexOfLoggedAt)
          val _tmpSessionSetId: Long?
          if (_stmt.isNull(_columnIndexOfSessionSetId)) {
            _tmpSessionSetId = null
          } else {
            _tmpSessionSetId = _stmt.getLong(_columnIndexOfSessionSetId)
          }
          _item = WorkoutSetEntity(_tmpId,_tmpSessionId,_tmpExerciseId,_tmpExerciseName,_tmpMuscleGroup,_tmpSetNumber,_tmpReps,_tmpWeightKg,_tmpRpe,_tmpIsPersonalRecord,_tmpPrDetail,_tmpLoggedAt,_tmpSessionSetId)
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
        val _columnIndexOfPrDetail: Int = getColumnIndexOrThrow(_stmt, "prDetail")
        val _columnIndexOfLoggedAt: Int = getColumnIndexOrThrow(_stmt, "loggedAt")
        val _columnIndexOfSessionSetId: Int = getColumnIndexOrThrow(_stmt, "sessionSetId")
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
          val _tmpPrDetail: String
          _tmpPrDetail = _stmt.getText(_columnIndexOfPrDetail)
          val _tmpLoggedAt: Long
          _tmpLoggedAt = _stmt.getLong(_columnIndexOfLoggedAt)
          val _tmpSessionSetId: Long?
          if (_stmt.isNull(_columnIndexOfSessionSetId)) {
            _tmpSessionSetId = null
          } else {
            _tmpSessionSetId = _stmt.getLong(_columnIndexOfSessionSetId)
          }
          _item = WorkoutSetEntity(_tmpId,_tmpSessionId,_tmpExerciseId,_tmpExerciseName,_tmpMuscleGroup,_tmpSetNumber,_tmpReps,_tmpWeightKg,_tmpRpe,_tmpIsPersonalRecord,_tmpPrDetail,_tmpLoggedAt,_tmpSessionSetId)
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
        val _columnIndexOfPrDetail: Int = getColumnIndexOrThrow(_stmt, "prDetail")
        val _columnIndexOfLoggedAt: Int = getColumnIndexOrThrow(_stmt, "loggedAt")
        val _columnIndexOfSessionSetId: Int = getColumnIndexOrThrow(_stmt, "sessionSetId")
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
          val _tmpPrDetail: String
          _tmpPrDetail = _stmt.getText(_columnIndexOfPrDetail)
          val _tmpLoggedAt: Long
          _tmpLoggedAt = _stmt.getLong(_columnIndexOfLoggedAt)
          val _tmpSessionSetId: Long?
          if (_stmt.isNull(_columnIndexOfSessionSetId)) {
            _tmpSessionSetId = null
          } else {
            _tmpSessionSetId = _stmt.getLong(_columnIndexOfSessionSetId)
          }
          _item = WorkoutSetEntity(_tmpId,_tmpSessionId,_tmpExerciseId,_tmpExerciseName,_tmpMuscleGroup,_tmpSetNumber,_tmpReps,_tmpWeightKg,_tmpRpe,_tmpIsPersonalRecord,_tmpPrDetail,_tmpLoggedAt,_tmpSessionSetId)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun getSetsForExerciseName(exerciseName: String): List<WorkoutSetEntity> {
    val _sql: String = "SELECT * FROM workout_sets WHERE LOWER(exerciseName) = LOWER(?)"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindText(_argIndex, exerciseName)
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
        val _columnIndexOfPrDetail: Int = getColumnIndexOrThrow(_stmt, "prDetail")
        val _columnIndexOfLoggedAt: Int = getColumnIndexOrThrow(_stmt, "loggedAt")
        val _columnIndexOfSessionSetId: Int = getColumnIndexOrThrow(_stmt, "sessionSetId")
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
          val _tmpPrDetail: String
          _tmpPrDetail = _stmt.getText(_columnIndexOfPrDetail)
          val _tmpLoggedAt: Long
          _tmpLoggedAt = _stmt.getLong(_columnIndexOfLoggedAt)
          val _tmpSessionSetId: Long?
          if (_stmt.isNull(_columnIndexOfSessionSetId)) {
            _tmpSessionSetId = null
          } else {
            _tmpSessionSetId = _stmt.getLong(_columnIndexOfSessionSetId)
          }
          _item = WorkoutSetEntity(_tmpId,_tmpSessionId,_tmpExerciseId,_tmpExerciseName,_tmpMuscleGroup,_tmpSetNumber,_tmpReps,_tmpWeightKg,_tmpRpe,_tmpIsPersonalRecord,_tmpPrDetail,_tmpLoggedAt,_tmpSessionSetId)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun getSetBySessionSetId(sessionSetId: Long): WorkoutSetEntity? {
    val _sql: String = "SELECT * FROM workout_sets WHERE sessionSetId = ? LIMIT 1"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, sessionSetId)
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
        val _columnIndexOfPrDetail: Int = getColumnIndexOrThrow(_stmt, "prDetail")
        val _columnIndexOfLoggedAt: Int = getColumnIndexOrThrow(_stmt, "loggedAt")
        val _columnIndexOfSessionSetId: Int = getColumnIndexOrThrow(_stmt, "sessionSetId")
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
          val _tmpPrDetail: String
          _tmpPrDetail = _stmt.getText(_columnIndexOfPrDetail)
          val _tmpLoggedAt: Long
          _tmpLoggedAt = _stmt.getLong(_columnIndexOfLoggedAt)
          val _tmpSessionSetId: Long?
          if (_stmt.isNull(_columnIndexOfSessionSetId)) {
            _tmpSessionSetId = null
          } else {
            _tmpSessionSetId = _stmt.getLong(_columnIndexOfSessionSetId)
          }
          _result = WorkoutSetEntity(_tmpId,_tmpSessionId,_tmpExerciseId,_tmpExerciseName,_tmpMuscleGroup,_tmpSetNumber,_tmpReps,_tmpWeightKg,_tmpRpe,_tmpIsPersonalRecord,_tmpPrDetail,_tmpLoggedAt,_tmpSessionSetId)
        } else {
          _result = null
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
        val _columnIndexOfPrDetail: Int = getColumnIndexOrThrow(_stmt, "prDetail")
        val _columnIndexOfLoggedAt: Int = getColumnIndexOrThrow(_stmt, "loggedAt")
        val _columnIndexOfSessionSetId: Int = getColumnIndexOrThrow(_stmt, "sessionSetId")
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
          val _tmpPrDetail: String
          _tmpPrDetail = _stmt.getText(_columnIndexOfPrDetail)
          val _tmpLoggedAt: Long
          _tmpLoggedAt = _stmt.getLong(_columnIndexOfLoggedAt)
          val _tmpSessionSetId: Long?
          if (_stmt.isNull(_columnIndexOfSessionSetId)) {
            _tmpSessionSetId = null
          } else {
            _tmpSessionSetId = _stmt.getLong(_columnIndexOfSessionSetId)
          }
          _result = WorkoutSetEntity(_tmpId,_tmpSessionId,_tmpExerciseId,_tmpExerciseName,_tmpMuscleGroup,_tmpSetNumber,_tmpReps,_tmpWeightKg,_tmpRpe,_tmpIsPersonalRecord,_tmpPrDetail,_tmpLoggedAt,_tmpSessionSetId)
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
        val _columnIndexOfPrDetail: Int = getColumnIndexOrThrow(_stmt, "prDetail")
        val _columnIndexOfLoggedAt: Int = getColumnIndexOrThrow(_stmt, "loggedAt")
        val _columnIndexOfSessionSetId: Int = getColumnIndexOrThrow(_stmt, "sessionSetId")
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
          val _tmpPrDetail: String
          _tmpPrDetail = _stmt.getText(_columnIndexOfPrDetail)
          val _tmpLoggedAt: Long
          _tmpLoggedAt = _stmt.getLong(_columnIndexOfLoggedAt)
          val _tmpSessionSetId: Long?
          if (_stmt.isNull(_columnIndexOfSessionSetId)) {
            _tmpSessionSetId = null
          } else {
            _tmpSessionSetId = _stmt.getLong(_columnIndexOfSessionSetId)
          }
          _item = WorkoutSetEntity(_tmpId,_tmpSessionId,_tmpExerciseId,_tmpExerciseName,_tmpMuscleGroup,_tmpSetNumber,_tmpReps,_tmpWeightKg,_tmpRpe,_tmpIsPersonalRecord,_tmpPrDetail,_tmpLoggedAt,_tmpSessionSetId)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override fun observePersonalRecords(): Flow<List<PersonalRecordEntity>> {
    val _sql: String = "SELECT * FROM personal_records ORDER BY achievedAt DESC"
    return createFlow(__db, false, arrayOf("personal_records")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfExerciseId: Int = getColumnIndexOrThrow(_stmt, "exerciseId")
        val _columnIndexOfExerciseName: Int = getColumnIndexOrThrow(_stmt, "exerciseName")
        val _columnIndexOfSessionId: Int = getColumnIndexOrThrow(_stmt, "sessionId")
        val _columnIndexOfWeightKg: Int = getColumnIndexOrThrow(_stmt, "weightKg")
        val _columnIndexOfReps: Int = getColumnIndexOrThrow(_stmt, "reps")
        val _columnIndexOfEstimatedOneRmKg: Int = getColumnIndexOrThrow(_stmt, "estimatedOneRmKg")
        val _columnIndexOfVolumeKg: Int = getColumnIndexOrThrow(_stmt, "volumeKg")
        val _columnIndexOfPrDetail: Int = getColumnIndexOrThrow(_stmt, "prDetail")
        val _columnIndexOfAchievedAt: Int = getColumnIndexOrThrow(_stmt, "achievedAt")
        val _columnIndexOfSessionSetId: Int = getColumnIndexOrThrow(_stmt, "sessionSetId")
        val _result: MutableList<PersonalRecordEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: PersonalRecordEntity
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpExerciseId: Long
          _tmpExerciseId = _stmt.getLong(_columnIndexOfExerciseId)
          val _tmpExerciseName: String
          _tmpExerciseName = _stmt.getText(_columnIndexOfExerciseName)
          val _tmpSessionId: Long
          _tmpSessionId = _stmt.getLong(_columnIndexOfSessionId)
          val _tmpWeightKg: Double
          _tmpWeightKg = _stmt.getDouble(_columnIndexOfWeightKg)
          val _tmpReps: Int
          _tmpReps = _stmt.getLong(_columnIndexOfReps).toInt()
          val _tmpEstimatedOneRmKg: Double
          _tmpEstimatedOneRmKg = _stmt.getDouble(_columnIndexOfEstimatedOneRmKg)
          val _tmpVolumeKg: Double
          _tmpVolumeKg = _stmt.getDouble(_columnIndexOfVolumeKg)
          val _tmpPrDetail: String
          _tmpPrDetail = _stmt.getText(_columnIndexOfPrDetail)
          val _tmpAchievedAt: Long
          _tmpAchievedAt = _stmt.getLong(_columnIndexOfAchievedAt)
          val _tmpSessionSetId: Long?
          if (_stmt.isNull(_columnIndexOfSessionSetId)) {
            _tmpSessionSetId = null
          } else {
            _tmpSessionSetId = _stmt.getLong(_columnIndexOfSessionSetId)
          }
          _item = PersonalRecordEntity(_tmpId,_tmpExerciseId,_tmpExerciseName,_tmpSessionId,_tmpWeightKg,_tmpReps,_tmpEstimatedOneRmKg,_tmpVolumeKg,_tmpPrDetail,_tmpAchievedAt,_tmpSessionSetId)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun getAllPersonalRecordsOnce(): List<PersonalRecordEntity> {
    val _sql: String = "SELECT * FROM personal_records ORDER BY achievedAt DESC"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfExerciseId: Int = getColumnIndexOrThrow(_stmt, "exerciseId")
        val _columnIndexOfExerciseName: Int = getColumnIndexOrThrow(_stmt, "exerciseName")
        val _columnIndexOfSessionId: Int = getColumnIndexOrThrow(_stmt, "sessionId")
        val _columnIndexOfWeightKg: Int = getColumnIndexOrThrow(_stmt, "weightKg")
        val _columnIndexOfReps: Int = getColumnIndexOrThrow(_stmt, "reps")
        val _columnIndexOfEstimatedOneRmKg: Int = getColumnIndexOrThrow(_stmt, "estimatedOneRmKg")
        val _columnIndexOfVolumeKg: Int = getColumnIndexOrThrow(_stmt, "volumeKg")
        val _columnIndexOfPrDetail: Int = getColumnIndexOrThrow(_stmt, "prDetail")
        val _columnIndexOfAchievedAt: Int = getColumnIndexOrThrow(_stmt, "achievedAt")
        val _columnIndexOfSessionSetId: Int = getColumnIndexOrThrow(_stmt, "sessionSetId")
        val _result: MutableList<PersonalRecordEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: PersonalRecordEntity
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpExerciseId: Long
          _tmpExerciseId = _stmt.getLong(_columnIndexOfExerciseId)
          val _tmpExerciseName: String
          _tmpExerciseName = _stmt.getText(_columnIndexOfExerciseName)
          val _tmpSessionId: Long
          _tmpSessionId = _stmt.getLong(_columnIndexOfSessionId)
          val _tmpWeightKg: Double
          _tmpWeightKg = _stmt.getDouble(_columnIndexOfWeightKg)
          val _tmpReps: Int
          _tmpReps = _stmt.getLong(_columnIndexOfReps).toInt()
          val _tmpEstimatedOneRmKg: Double
          _tmpEstimatedOneRmKg = _stmt.getDouble(_columnIndexOfEstimatedOneRmKg)
          val _tmpVolumeKg: Double
          _tmpVolumeKg = _stmt.getDouble(_columnIndexOfVolumeKg)
          val _tmpPrDetail: String
          _tmpPrDetail = _stmt.getText(_columnIndexOfPrDetail)
          val _tmpAchievedAt: Long
          _tmpAchievedAt = _stmt.getLong(_columnIndexOfAchievedAt)
          val _tmpSessionSetId: Long?
          if (_stmt.isNull(_columnIndexOfSessionSetId)) {
            _tmpSessionSetId = null
          } else {
            _tmpSessionSetId = _stmt.getLong(_columnIndexOfSessionSetId)
          }
          _item = PersonalRecordEntity(_tmpId,_tmpExerciseId,_tmpExerciseName,_tmpSessionId,_tmpWeightKg,_tmpReps,_tmpEstimatedOneRmKg,_tmpVolumeKg,_tmpPrDetail,_tmpAchievedAt,_tmpSessionSetId)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun getPersonalRecordsForExerciseOnce(exerciseId: Long): List<PersonalRecordEntity> {
    val _sql: String = "SELECT * FROM personal_records WHERE exerciseId = ? ORDER BY achievedAt DESC"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, exerciseId)
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfExerciseId: Int = getColumnIndexOrThrow(_stmt, "exerciseId")
        val _columnIndexOfExerciseName: Int = getColumnIndexOrThrow(_stmt, "exerciseName")
        val _columnIndexOfSessionId: Int = getColumnIndexOrThrow(_stmt, "sessionId")
        val _columnIndexOfWeightKg: Int = getColumnIndexOrThrow(_stmt, "weightKg")
        val _columnIndexOfReps: Int = getColumnIndexOrThrow(_stmt, "reps")
        val _columnIndexOfEstimatedOneRmKg: Int = getColumnIndexOrThrow(_stmt, "estimatedOneRmKg")
        val _columnIndexOfVolumeKg: Int = getColumnIndexOrThrow(_stmt, "volumeKg")
        val _columnIndexOfPrDetail: Int = getColumnIndexOrThrow(_stmt, "prDetail")
        val _columnIndexOfAchievedAt: Int = getColumnIndexOrThrow(_stmt, "achievedAt")
        val _columnIndexOfSessionSetId: Int = getColumnIndexOrThrow(_stmt, "sessionSetId")
        val _result: MutableList<PersonalRecordEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: PersonalRecordEntity
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpExerciseId: Long
          _tmpExerciseId = _stmt.getLong(_columnIndexOfExerciseId)
          val _tmpExerciseName: String
          _tmpExerciseName = _stmt.getText(_columnIndexOfExerciseName)
          val _tmpSessionId: Long
          _tmpSessionId = _stmt.getLong(_columnIndexOfSessionId)
          val _tmpWeightKg: Double
          _tmpWeightKg = _stmt.getDouble(_columnIndexOfWeightKg)
          val _tmpReps: Int
          _tmpReps = _stmt.getLong(_columnIndexOfReps).toInt()
          val _tmpEstimatedOneRmKg: Double
          _tmpEstimatedOneRmKg = _stmt.getDouble(_columnIndexOfEstimatedOneRmKg)
          val _tmpVolumeKg: Double
          _tmpVolumeKg = _stmt.getDouble(_columnIndexOfVolumeKg)
          val _tmpPrDetail: String
          _tmpPrDetail = _stmt.getText(_columnIndexOfPrDetail)
          val _tmpAchievedAt: Long
          _tmpAchievedAt = _stmt.getLong(_columnIndexOfAchievedAt)
          val _tmpSessionSetId: Long?
          if (_stmt.isNull(_columnIndexOfSessionSetId)) {
            _tmpSessionSetId = null
          } else {
            _tmpSessionSetId = _stmt.getLong(_columnIndexOfSessionSetId)
          }
          _item = PersonalRecordEntity(_tmpId,_tmpExerciseId,_tmpExerciseName,_tmpSessionId,_tmpWeightKg,_tmpReps,_tmpEstimatedOneRmKg,_tmpVolumeKg,_tmpPrDetail,_tmpAchievedAt,_tmpSessionSetId)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun deleteExercisesByIds(ids: List<Long>) {
    val _stringBuilder: StringBuilder = StringBuilder()
    _stringBuilder.append("DELETE FROM exercises WHERE id IN (")
    val _inputSize: Int = ids.size
    appendPlaceholders(_stringBuilder, _inputSize)
    _stringBuilder.append(")")
    val _sql: String = _stringBuilder.toString()
    return performSuspending(__db, false, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        for (_item: Long in ids) {
          _stmt.bindLong(_argIndex, _item)
          _argIndex++
        }
        _stmt.step()
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun clearWorkoutPlans() {
    val _sql: String = "DELETE FROM workout_plans"
    return performSuspending(__db, false, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        _stmt.step()
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun deleteRoutineExercisesForPlan(planId: Long) {
    val _sql: String = "DELETE FROM routine_exercise WHERE planId = ?"
    return performSuspending(__db, false, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, planId)
        _stmt.step()
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun deleteIncompleteSessionSets(sessionId: Long) {
    val _sql: String = "DELETE FROM session_set WHERE isCompleted = 0 AND sessionExerciseId IN (SELECT id FROM session_exercise WHERE sessionId = ?)"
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

  public override suspend fun deleteSetBySessionSetId(sessionSetId: Long) {
    val _sql: String = "DELETE FROM workout_sets WHERE sessionSetId = ?"
    return performSuspending(__db, false, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, sessionSetId)
        _stmt.step()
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

  public override suspend fun deletePersonalRecordBySessionSetId(sessionSetId: Long) {
    val _sql: String = "DELETE FROM personal_records WHERE sessionSetId = ?"
    return performSuspending(__db, false, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, sessionSetId)
        _stmt.step()
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun deletePersonalRecordsForSession(sessionId: Long) {
    val _sql: String = "DELETE FROM personal_records WHERE sessionId = ?"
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

  public override suspend fun clearPersonalRecords() {
    val _sql: String = "DELETE FROM personal_records"
    return performSuspending(__db, false, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        _stmt.step()
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun clearRoutineSets() {
    val _sql: String = "DELETE FROM routine_set"
    return performSuspending(__db, false, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        _stmt.step()
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun clearRoutineExercises() {
    val _sql: String = "DELETE FROM routine_exercise"
    return performSuspending(__db, false, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        _stmt.step()
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun clearSessionSets() {
    val _sql: String = "DELETE FROM session_set"
    return performSuspending(__db, false, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        _stmt.step()
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun clearSessionExercises() {
    val _sql: String = "DELETE FROM session_exercise"
    return performSuspending(__db, false, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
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

  private fun __fetchRelationshiproutineSetAscomAstraAppDataLocalEntityRoutineSetEntity(_connection: SQLiteConnection, _map: LongSparseArray<MutableList<RoutineSetEntity>>) {
    if (_map.isEmpty()) {
      return
    }
    if (_map.size() > 999) {
      recursiveFetchLongSparseArray(_map, true) { _tmpMap ->
        __fetchRelationshiproutineSetAscomAstraAppDataLocalEntityRoutineSetEntity(_connection, _tmpMap)
      }
      return
    }
    val _stringBuilder: StringBuilder = StringBuilder()
    _stringBuilder.append("SELECT `id`,`routineExerciseId`,`position`,`kg`,`repsMin`,`repsMax` FROM `routine_set` WHERE `routineExerciseId` IN (")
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
      val _itemKeyIndex: Int = getColumnIndex(_stmt, "routineExerciseId")
      if (_itemKeyIndex == -1) {
        return
      }
      val _columnIndexOfId: Int = 0
      val _columnIndexOfRoutineExerciseId: Int = 1
      val _columnIndexOfPosition: Int = 2
      val _columnIndexOfKg: Int = 3
      val _columnIndexOfRepsMin: Int = 4
      val _columnIndexOfRepsMax: Int = 5
      while (_stmt.step()) {
        val _tmpKey: Long
        _tmpKey = _stmt.getLong(_itemKeyIndex)
        val _tmpRelation: MutableList<RoutineSetEntity>? = _map.get(_tmpKey)
        if (_tmpRelation != null) {
          val _item_1: RoutineSetEntity
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpRoutineExerciseId: Long
          _tmpRoutineExerciseId = _stmt.getLong(_columnIndexOfRoutineExerciseId)
          val _tmpPosition: Int
          _tmpPosition = _stmt.getLong(_columnIndexOfPosition).toInt()
          val _tmpKg: Double?
          if (_stmt.isNull(_columnIndexOfKg)) {
            _tmpKg = null
          } else {
            _tmpKg = _stmt.getDouble(_columnIndexOfKg)
          }
          val _tmpRepsMin: Int?
          if (_stmt.isNull(_columnIndexOfRepsMin)) {
            _tmpRepsMin = null
          } else {
            _tmpRepsMin = _stmt.getLong(_columnIndexOfRepsMin).toInt()
          }
          val _tmpRepsMax: Int?
          if (_stmt.isNull(_columnIndexOfRepsMax)) {
            _tmpRepsMax = null
          } else {
            _tmpRepsMax = _stmt.getLong(_columnIndexOfRepsMax).toInt()
          }
          _item_1 = RoutineSetEntity(_tmpId,_tmpRoutineExerciseId,_tmpPosition,_tmpKg,_tmpRepsMin,_tmpRepsMax)
          _tmpRelation.add(_item_1)
        }
      }
    } finally {
      _stmt.close()
    }
  }

  private fun __fetchRelationshiproutineExerciseAscomAstraAppDataLocalEntityRoutineExerciseWithSets(_connection: SQLiteConnection, _map: LongSparseArray<MutableList<RoutineExerciseWithSets>>) {
    if (_map.isEmpty()) {
      return
    }
    if (_map.size() > 999) {
      recursiveFetchLongSparseArray(_map, true) { _tmpMap ->
        __fetchRelationshiproutineExerciseAscomAstraAppDataLocalEntityRoutineExerciseWithSets(_connection, _tmpMap)
      }
      return
    }
    val _stringBuilder: StringBuilder = StringBuilder()
    _stringBuilder.append("SELECT `id`,`planId`,`exerciseId`,`nameSnapshot`,`position`,`restSeconds`,`note`,`repMode` FROM `routine_exercise` WHERE `planId` IN (")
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
      val _itemKeyIndex: Int = getColumnIndex(_stmt, "planId")
      if (_itemKeyIndex == -1) {
        return
      }
      val _columnIndexOfId: Int = 0
      val _columnIndexOfPlanId: Int = 1
      val _columnIndexOfExerciseId: Int = 2
      val _columnIndexOfNameSnapshot: Int = 3
      val _columnIndexOfPosition: Int = 4
      val _columnIndexOfRestSeconds: Int = 5
      val _columnIndexOfNote: Int = 6
      val _columnIndexOfRepMode: Int = 7
      val _collectionSets: LongSparseArray<MutableList<RoutineSetEntity>> = LongSparseArray<MutableList<RoutineSetEntity>>()
      while (_stmt.step()) {
        val _tmpKey: Long
        _tmpKey = _stmt.getLong(_columnIndexOfId)
        if (!_collectionSets.containsKey(_tmpKey)) {
          _collectionSets.put(_tmpKey, mutableListOf())
        }
      }
      _stmt.reset()
      __fetchRelationshiproutineSetAscomAstraAppDataLocalEntityRoutineSetEntity(_connection, _collectionSets)
      while (_stmt.step()) {
        val _tmpKey_1: Long
        _tmpKey_1 = _stmt.getLong(_itemKeyIndex)
        val _tmpRelation: MutableList<RoutineExerciseWithSets>? = _map.get(_tmpKey_1)
        if (_tmpRelation != null) {
          val _item_1: RoutineExerciseWithSets
          val _tmpExercise: RoutineExerciseEntity
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpPlanId: Long
          _tmpPlanId = _stmt.getLong(_columnIndexOfPlanId)
          val _tmpExerciseId: Long?
          if (_stmt.isNull(_columnIndexOfExerciseId)) {
            _tmpExerciseId = null
          } else {
            _tmpExerciseId = _stmt.getLong(_columnIndexOfExerciseId)
          }
          val _tmpNameSnapshot: String
          _tmpNameSnapshot = _stmt.getText(_columnIndexOfNameSnapshot)
          val _tmpPosition: Int
          _tmpPosition = _stmt.getLong(_columnIndexOfPosition).toInt()
          val _tmpRestSeconds: Int?
          if (_stmt.isNull(_columnIndexOfRestSeconds)) {
            _tmpRestSeconds = null
          } else {
            _tmpRestSeconds = _stmt.getLong(_columnIndexOfRestSeconds).toInt()
          }
          val _tmpNote: String
          _tmpNote = _stmt.getText(_columnIndexOfNote)
          val _tmpRepMode: RepMode
          val _tmp: String
          _tmp = _stmt.getText(_columnIndexOfRepMode)
          _tmpRepMode = __converters.toRepMode(_tmp)
          _tmpExercise = RoutineExerciseEntity(_tmpId,_tmpPlanId,_tmpExerciseId,_tmpNameSnapshot,_tmpPosition,_tmpRestSeconds,_tmpNote,_tmpRepMode)
          val _tmpSetsCollection: MutableList<RoutineSetEntity>
          val _tmpKey_2: Long
          _tmpKey_2 = _stmt.getLong(_columnIndexOfId)
          _tmpSetsCollection = checkNotNull(_collectionSets.get(_tmpKey_2))
          _item_1 = RoutineExerciseWithSets(_tmpExercise,_tmpSetsCollection)
          _tmpRelation.add(_item_1)
        }
      }
    } finally {
      _stmt.close()
    }
  }

  private fun __fetchRelationshipsessionSetAscomAstraAppDataLocalEntitySessionSetEntity(_connection: SQLiteConnection, _map: LongSparseArray<MutableList<SessionSetEntity>>) {
    if (_map.isEmpty()) {
      return
    }
    if (_map.size() > 999) {
      recursiveFetchLongSparseArray(_map, true) { _tmpMap ->
        __fetchRelationshipsessionSetAscomAstraAppDataLocalEntitySessionSetEntity(_connection, _tmpMap)
      }
      return
    }
    val _stringBuilder: StringBuilder = StringBuilder()
    _stringBuilder.append("SELECT `id`,`sessionExerciseId`,`position`,`targetKg`,`targetRepsMin`,`targetRepsMax`,`draftKgText`,`draftRepsText`,`isCompleted` FROM `session_set` WHERE `sessionExerciseId` IN (")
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
      val _itemKeyIndex: Int = getColumnIndex(_stmt, "sessionExerciseId")
      if (_itemKeyIndex == -1) {
        return
      }
      val _columnIndexOfId: Int = 0
      val _columnIndexOfSessionExerciseId: Int = 1
      val _columnIndexOfPosition: Int = 2
      val _columnIndexOfTargetKg: Int = 3
      val _columnIndexOfTargetRepsMin: Int = 4
      val _columnIndexOfTargetRepsMax: Int = 5
      val _columnIndexOfDraftKgText: Int = 6
      val _columnIndexOfDraftRepsText: Int = 7
      val _columnIndexOfIsCompleted: Int = 8
      while (_stmt.step()) {
        val _tmpKey: Long
        _tmpKey = _stmt.getLong(_itemKeyIndex)
        val _tmpRelation: MutableList<SessionSetEntity>? = _map.get(_tmpKey)
        if (_tmpRelation != null) {
          val _item_1: SessionSetEntity
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpSessionExerciseId: Long
          _tmpSessionExerciseId = _stmt.getLong(_columnIndexOfSessionExerciseId)
          val _tmpPosition: Int
          _tmpPosition = _stmt.getLong(_columnIndexOfPosition).toInt()
          val _tmpTargetKg: Double?
          if (_stmt.isNull(_columnIndexOfTargetKg)) {
            _tmpTargetKg = null
          } else {
            _tmpTargetKg = _stmt.getDouble(_columnIndexOfTargetKg)
          }
          val _tmpTargetRepsMin: Int?
          if (_stmt.isNull(_columnIndexOfTargetRepsMin)) {
            _tmpTargetRepsMin = null
          } else {
            _tmpTargetRepsMin = _stmt.getLong(_columnIndexOfTargetRepsMin).toInt()
          }
          val _tmpTargetRepsMax: Int?
          if (_stmt.isNull(_columnIndexOfTargetRepsMax)) {
            _tmpTargetRepsMax = null
          } else {
            _tmpTargetRepsMax = _stmt.getLong(_columnIndexOfTargetRepsMax).toInt()
          }
          val _tmpDraftKgText: String
          _tmpDraftKgText = _stmt.getText(_columnIndexOfDraftKgText)
          val _tmpDraftRepsText: String
          _tmpDraftRepsText = _stmt.getText(_columnIndexOfDraftRepsText)
          val _tmpIsCompleted: Boolean
          val _tmp: Int
          _tmp = _stmt.getLong(_columnIndexOfIsCompleted).toInt()
          _tmpIsCompleted = _tmp != 0
          _item_1 = SessionSetEntity(_tmpId,_tmpSessionExerciseId,_tmpPosition,_tmpTargetKg,_tmpTargetRepsMin,_tmpTargetRepsMax,_tmpDraftKgText,_tmpDraftRepsText,_tmpIsCompleted)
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
