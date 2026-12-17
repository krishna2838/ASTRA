package com.astra.app.`data`.local.dao

import androidx.room.EntityDeleteOrUpdateAdapter
import androidx.room.EntityInsertAdapter
import androidx.room.RoomDatabase
import androidx.room.coroutines.createFlow
import androidx.room.util.getColumnIndexOrThrow
import androidx.room.util.performSuspending
import androidx.sqlite.SQLiteStatement
import com.astra.app.`data`.local.Converters
import com.astra.app.`data`.local.entity.HabitEntity
import com.astra.app.`data`.local.entity.HabitLogEntity
import com.astra.app.`data`.local.entity.JournalEntryEntity
import com.astra.app.`data`.local.entity.MoodLogEntity
import com.astra.app.`data`.local.entity.SleepLogEntity
import com.astra.app.`data`.model.JournalType
import com.astra.app.`data`.model.RoutineTime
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
public class WellnessDao_Impl(
  __db: RoomDatabase,
) : WellnessDao {
  private val __db: RoomDatabase

  private val __insertAdapterOfMoodLogEntity: EntityInsertAdapter<MoodLogEntity>

  private val __insertAdapterOfJournalEntryEntity: EntityInsertAdapter<JournalEntryEntity>

  private val __converters: Converters = Converters()

  private val __insertAdapterOfSleepLogEntity: EntityInsertAdapter<SleepLogEntity>

  private val __insertAdapterOfHabitEntity: EntityInsertAdapter<HabitEntity>

  private val __insertAdapterOfHabitLogEntity: EntityInsertAdapter<HabitLogEntity>

  private val __deleteAdapterOfMoodLogEntity: EntityDeleteOrUpdateAdapter<MoodLogEntity>

  private val __deleteAdapterOfJournalEntryEntity: EntityDeleteOrUpdateAdapter<JournalEntryEntity>

  private val __deleteAdapterOfSleepLogEntity: EntityDeleteOrUpdateAdapter<SleepLogEntity>

  private val __deleteAdapterOfHabitEntity: EntityDeleteOrUpdateAdapter<HabitEntity>

  private val __deleteAdapterOfHabitLogEntity: EntityDeleteOrUpdateAdapter<HabitLogEntity>
  init {
    this.__db = __db
    this.__insertAdapterOfMoodLogEntity = object : EntityInsertAdapter<MoodLogEntity>() {
      protected override fun createQuery(): String = "INSERT OR REPLACE INTO `mood_logs` (`id`,`dateEpochDay`,`moodScore`,`stressLevel`,`energyLevel`,`note`,`loggedAt`) VALUES (nullif(?, 0),?,?,?,?,?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: MoodLogEntity) {
        statement.bindLong(1, entity.id)
        statement.bindLong(2, entity.dateEpochDay)
        statement.bindLong(3, entity.moodScore.toLong())
        statement.bindLong(4, entity.stressLevel.toLong())
        statement.bindLong(5, entity.energyLevel.toLong())
        statement.bindText(6, entity.note)
        statement.bindLong(7, entity.loggedAt)
      }
    }
    this.__insertAdapterOfJournalEntryEntity = object : EntityInsertAdapter<JournalEntryEntity>() {
      protected override fun createQuery(): String = "INSERT OR REPLACE INTO `journal_entries` (`id`,`dateEpochDay`,`entryType`,`prompt`,`content`,`createdAt`) VALUES (nullif(?, 0),?,?,?,?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: JournalEntryEntity) {
        statement.bindLong(1, entity.id)
        statement.bindLong(2, entity.dateEpochDay)
        val _tmp: String = __converters.fromJournalType(entity.entryType)
        statement.bindText(3, _tmp)
        statement.bindText(4, entity.prompt)
        statement.bindText(5, entity.content)
        statement.bindLong(6, entity.createdAt)
      }
    }
    this.__insertAdapterOfSleepLogEntity = object : EntityInsertAdapter<SleepLogEntity>() {
      protected override fun createQuery(): String = "INSERT OR REPLACE INTO `sleep_logs` (`id`,`dateEpochDay`,`durationHours`,`qualityRating`,`bedtimeLabel`,`wakeTimeLabel`,`factorsCsv`,`note`,`loggedAt`,`dateKey`,`bedtimeMillis`,`wakeTimeMillis`) VALUES (nullif(?, 0),?,?,?,?,?,?,?,?,?,?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: SleepLogEntity) {
        statement.bindLong(1, entity.id)
        statement.bindLong(2, entity.dateEpochDay)
        statement.bindDouble(3, entity.durationHours)
        statement.bindLong(4, entity.qualityRating.toLong())
        statement.bindText(5, entity.bedtimeLabel)
        statement.bindText(6, entity.wakeTimeLabel)
        statement.bindText(7, entity.factorsCsv)
        statement.bindText(8, entity.note)
        statement.bindLong(9, entity.loggedAt)
        statement.bindText(10, entity.dateKey)
        val _tmpBedtimeMillis: Long? = entity.bedtimeMillis
        if (_tmpBedtimeMillis == null) {
          statement.bindNull(11)
        } else {
          statement.bindLong(11, _tmpBedtimeMillis)
        }
        val _tmpWakeTimeMillis: Long? = entity.wakeTimeMillis
        if (_tmpWakeTimeMillis == null) {
          statement.bindNull(12)
        } else {
          statement.bindLong(12, _tmpWakeTimeMillis)
        }
      }
    }
    this.__insertAdapterOfHabitEntity = object : EntityInsertAdapter<HabitEntity>() {
      protected override fun createQuery(): String = "INSERT OR REPLACE INTO `habits` (`id`,`title`,`routineTime`,`stackAnchor`,`createdAt`) VALUES (nullif(?, 0),?,?,?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: HabitEntity) {
        statement.bindLong(1, entity.id)
        statement.bindText(2, entity.title)
        val _tmp: String = __converters.fromRoutineTime(entity.routineTime)
        statement.bindText(3, _tmp)
        statement.bindText(4, entity.stackAnchor)
        statement.bindLong(5, entity.createdAt)
      }
    }
    this.__insertAdapterOfHabitLogEntity = object : EntityInsertAdapter<HabitLogEntity>() {
      protected override fun createQuery(): String = "INSERT OR REPLACE INTO `habit_logs` (`id`,`habitId`,`dateEpochDay`,`completedAt`,`dateKey`,`completed`) VALUES (nullif(?, 0),?,?,?,?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: HabitLogEntity) {
        statement.bindLong(1, entity.id)
        statement.bindLong(2, entity.habitId)
        statement.bindLong(3, entity.dateEpochDay)
        statement.bindLong(4, entity.completedAt)
        statement.bindText(5, entity.dateKey)
        val _tmp: Int = if (entity.completed) 1 else 0
        statement.bindLong(6, _tmp.toLong())
      }
    }
    this.__deleteAdapterOfMoodLogEntity = object : EntityDeleteOrUpdateAdapter<MoodLogEntity>() {
      protected override fun createQuery(): String = "DELETE FROM `mood_logs` WHERE `id` = ?"

      protected override fun bind(statement: SQLiteStatement, entity: MoodLogEntity) {
        statement.bindLong(1, entity.id)
      }
    }
    this.__deleteAdapterOfJournalEntryEntity = object : EntityDeleteOrUpdateAdapter<JournalEntryEntity>() {
      protected override fun createQuery(): String = "DELETE FROM `journal_entries` WHERE `id` = ?"

      protected override fun bind(statement: SQLiteStatement, entity: JournalEntryEntity) {
        statement.bindLong(1, entity.id)
      }
    }
    this.__deleteAdapterOfSleepLogEntity = object : EntityDeleteOrUpdateAdapter<SleepLogEntity>() {
      protected override fun createQuery(): String = "DELETE FROM `sleep_logs` WHERE `id` = ?"

      protected override fun bind(statement: SQLiteStatement, entity: SleepLogEntity) {
        statement.bindLong(1, entity.id)
      }
    }
    this.__deleteAdapterOfHabitEntity = object : EntityDeleteOrUpdateAdapter<HabitEntity>() {
      protected override fun createQuery(): String = "DELETE FROM `habits` WHERE `id` = ?"

      protected override fun bind(statement: SQLiteStatement, entity: HabitEntity) {
        statement.bindLong(1, entity.id)
      }
    }
    this.__deleteAdapterOfHabitLogEntity = object : EntityDeleteOrUpdateAdapter<HabitLogEntity>() {
      protected override fun createQuery(): String = "DELETE FROM `habit_logs` WHERE `id` = ?"

      protected override fun bind(statement: SQLiteStatement, entity: HabitLogEntity) {
        statement.bindLong(1, entity.id)
      }
    }
  }

  public override suspend fun insertMoodLog(log: MoodLogEntity): Long = performSuspending(__db, false, true) { _connection ->
    val _result: Long = __insertAdapterOfMoodLogEntity.insertAndReturnId(_connection, log)
    _result
  }

  public override suspend fun insertJournalEntry(entry: JournalEntryEntity): Long = performSuspending(__db, false, true) { _connection ->
    val _result: Long = __insertAdapterOfJournalEntryEntity.insertAndReturnId(_connection, entry)
    _result
  }

  public override suspend fun insertSleepLog(log: SleepLogEntity): Long = performSuspending(__db, false, true) { _connection ->
    val _result: Long = __insertAdapterOfSleepLogEntity.insertAndReturnId(_connection, log)
    _result
  }

  public override suspend fun insertHabits(habits: List<HabitEntity>): Unit = performSuspending(__db, false, true) { _connection ->
    __insertAdapterOfHabitEntity.insert(_connection, habits)
  }

  public override suspend fun insertHabit(habit: HabitEntity): Long = performSuspending(__db, false, true) { _connection ->
    val _result: Long = __insertAdapterOfHabitEntity.insertAndReturnId(_connection, habit)
    _result
  }

  public override suspend fun insertHabitLog(log: HabitLogEntity): Long = performSuspending(__db, false, true) { _connection ->
    val _result: Long = __insertAdapterOfHabitLogEntity.insertAndReturnId(_connection, log)
    _result
  }

  public override suspend fun deleteMoodLog(log: MoodLogEntity): Unit = performSuspending(__db, false, true) { _connection ->
    __deleteAdapterOfMoodLogEntity.handle(_connection, log)
  }

  public override suspend fun deleteJournalEntry(entry: JournalEntryEntity): Unit = performSuspending(__db, false, true) { _connection ->
    __deleteAdapterOfJournalEntryEntity.handle(_connection, entry)
  }

  public override suspend fun deleteSleepLog(log: SleepLogEntity): Unit = performSuspending(__db, false, true) { _connection ->
    __deleteAdapterOfSleepLogEntity.handle(_connection, log)
  }

  public override suspend fun deleteHabit(habit: HabitEntity): Unit = performSuspending(__db, false, true) { _connection ->
    __deleteAdapterOfHabitEntity.handle(_connection, habit)
  }

  public override suspend fun deleteHabitLog(log: HabitLogEntity): Unit = performSuspending(__db, false, true) { _connection ->
    __deleteAdapterOfHabitLogEntity.handle(_connection, log)
  }

  public override fun observeAllMoodLogs(): Flow<List<MoodLogEntity>> {
    val _sql: String = "SELECT * FROM mood_logs ORDER BY dateEpochDay DESC, loggedAt DESC"
    return createFlow(__db, false, arrayOf("mood_logs")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfDateEpochDay: Int = getColumnIndexOrThrow(_stmt, "dateEpochDay")
        val _columnIndexOfMoodScore: Int = getColumnIndexOrThrow(_stmt, "moodScore")
        val _columnIndexOfStressLevel: Int = getColumnIndexOrThrow(_stmt, "stressLevel")
        val _columnIndexOfEnergyLevel: Int = getColumnIndexOrThrow(_stmt, "energyLevel")
        val _columnIndexOfNote: Int = getColumnIndexOrThrow(_stmt, "note")
        val _columnIndexOfLoggedAt: Int = getColumnIndexOrThrow(_stmt, "loggedAt")
        val _result: MutableList<MoodLogEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: MoodLogEntity
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpDateEpochDay: Long
          _tmpDateEpochDay = _stmt.getLong(_columnIndexOfDateEpochDay)
          val _tmpMoodScore: Int
          _tmpMoodScore = _stmt.getLong(_columnIndexOfMoodScore).toInt()
          val _tmpStressLevel: Int
          _tmpStressLevel = _stmt.getLong(_columnIndexOfStressLevel).toInt()
          val _tmpEnergyLevel: Int
          _tmpEnergyLevel = _stmt.getLong(_columnIndexOfEnergyLevel).toInt()
          val _tmpNote: String
          _tmpNote = _stmt.getText(_columnIndexOfNote)
          val _tmpLoggedAt: Long
          _tmpLoggedAt = _stmt.getLong(_columnIndexOfLoggedAt)
          _item = MoodLogEntity(_tmpId,_tmpDateEpochDay,_tmpMoodScore,_tmpStressLevel,_tmpEnergyLevel,_tmpNote,_tmpLoggedAt)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun getAllMoodLogsOnce(): List<MoodLogEntity> {
    val _sql: String = "SELECT * FROM mood_logs ORDER BY dateEpochDay DESC, loggedAt DESC"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfDateEpochDay: Int = getColumnIndexOrThrow(_stmt, "dateEpochDay")
        val _columnIndexOfMoodScore: Int = getColumnIndexOrThrow(_stmt, "moodScore")
        val _columnIndexOfStressLevel: Int = getColumnIndexOrThrow(_stmt, "stressLevel")
        val _columnIndexOfEnergyLevel: Int = getColumnIndexOrThrow(_stmt, "energyLevel")
        val _columnIndexOfNote: Int = getColumnIndexOrThrow(_stmt, "note")
        val _columnIndexOfLoggedAt: Int = getColumnIndexOrThrow(_stmt, "loggedAt")
        val _result: MutableList<MoodLogEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: MoodLogEntity
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpDateEpochDay: Long
          _tmpDateEpochDay = _stmt.getLong(_columnIndexOfDateEpochDay)
          val _tmpMoodScore: Int
          _tmpMoodScore = _stmt.getLong(_columnIndexOfMoodScore).toInt()
          val _tmpStressLevel: Int
          _tmpStressLevel = _stmt.getLong(_columnIndexOfStressLevel).toInt()
          val _tmpEnergyLevel: Int
          _tmpEnergyLevel = _stmt.getLong(_columnIndexOfEnergyLevel).toInt()
          val _tmpNote: String
          _tmpNote = _stmt.getText(_columnIndexOfNote)
          val _tmpLoggedAt: Long
          _tmpLoggedAt = _stmt.getLong(_columnIndexOfLoggedAt)
          _item = MoodLogEntity(_tmpId,_tmpDateEpochDay,_tmpMoodScore,_tmpStressLevel,_tmpEnergyLevel,_tmpNote,_tmpLoggedAt)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override fun observeJournalEntries(): Flow<List<JournalEntryEntity>> {
    val _sql: String = "SELECT * FROM journal_entries ORDER BY dateEpochDay DESC, createdAt DESC"
    return createFlow(__db, false, arrayOf("journal_entries")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfDateEpochDay: Int = getColumnIndexOrThrow(_stmt, "dateEpochDay")
        val _columnIndexOfEntryType: Int = getColumnIndexOrThrow(_stmt, "entryType")
        val _columnIndexOfPrompt: Int = getColumnIndexOrThrow(_stmt, "prompt")
        val _columnIndexOfContent: Int = getColumnIndexOrThrow(_stmt, "content")
        val _columnIndexOfCreatedAt: Int = getColumnIndexOrThrow(_stmt, "createdAt")
        val _result: MutableList<JournalEntryEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: JournalEntryEntity
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpDateEpochDay: Long
          _tmpDateEpochDay = _stmt.getLong(_columnIndexOfDateEpochDay)
          val _tmpEntryType: JournalType
          val _tmp: String
          _tmp = _stmt.getText(_columnIndexOfEntryType)
          _tmpEntryType = __converters.toJournalType(_tmp)
          val _tmpPrompt: String
          _tmpPrompt = _stmt.getText(_columnIndexOfPrompt)
          val _tmpContent: String
          _tmpContent = _stmt.getText(_columnIndexOfContent)
          val _tmpCreatedAt: Long
          _tmpCreatedAt = _stmt.getLong(_columnIndexOfCreatedAt)
          _item = JournalEntryEntity(_tmpId,_tmpDateEpochDay,_tmpEntryType,_tmpPrompt,_tmpContent,_tmpCreatedAt)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun getAllJournalEntriesOnce(): List<JournalEntryEntity> {
    val _sql: String = "SELECT * FROM journal_entries ORDER BY dateEpochDay DESC, createdAt DESC"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfDateEpochDay: Int = getColumnIndexOrThrow(_stmt, "dateEpochDay")
        val _columnIndexOfEntryType: Int = getColumnIndexOrThrow(_stmt, "entryType")
        val _columnIndexOfPrompt: Int = getColumnIndexOrThrow(_stmt, "prompt")
        val _columnIndexOfContent: Int = getColumnIndexOrThrow(_stmt, "content")
        val _columnIndexOfCreatedAt: Int = getColumnIndexOrThrow(_stmt, "createdAt")
        val _result: MutableList<JournalEntryEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: JournalEntryEntity
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpDateEpochDay: Long
          _tmpDateEpochDay = _stmt.getLong(_columnIndexOfDateEpochDay)
          val _tmpEntryType: JournalType
          val _tmp: String
          _tmp = _stmt.getText(_columnIndexOfEntryType)
          _tmpEntryType = __converters.toJournalType(_tmp)
          val _tmpPrompt: String
          _tmpPrompt = _stmt.getText(_columnIndexOfPrompt)
          val _tmpContent: String
          _tmpContent = _stmt.getText(_columnIndexOfContent)
          val _tmpCreatedAt: Long
          _tmpCreatedAt = _stmt.getLong(_columnIndexOfCreatedAt)
          _item = JournalEntryEntity(_tmpId,_tmpDateEpochDay,_tmpEntryType,_tmpPrompt,_tmpContent,_tmpCreatedAt)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override fun observeSleepLogs(): Flow<List<SleepLogEntity>> {
    val _sql: String = "SELECT * FROM sleep_logs ORDER BY dateEpochDay DESC, loggedAt DESC"
    return createFlow(__db, false, arrayOf("sleep_logs")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfDateEpochDay: Int = getColumnIndexOrThrow(_stmt, "dateEpochDay")
        val _columnIndexOfDurationHours: Int = getColumnIndexOrThrow(_stmt, "durationHours")
        val _columnIndexOfQualityRating: Int = getColumnIndexOrThrow(_stmt, "qualityRating")
        val _columnIndexOfBedtimeLabel: Int = getColumnIndexOrThrow(_stmt, "bedtimeLabel")
        val _columnIndexOfWakeTimeLabel: Int = getColumnIndexOrThrow(_stmt, "wakeTimeLabel")
        val _columnIndexOfFactorsCsv: Int = getColumnIndexOrThrow(_stmt, "factorsCsv")
        val _columnIndexOfNote: Int = getColumnIndexOrThrow(_stmt, "note")
        val _columnIndexOfLoggedAt: Int = getColumnIndexOrThrow(_stmt, "loggedAt")
        val _columnIndexOfDateKey: Int = getColumnIndexOrThrow(_stmt, "dateKey")
        val _columnIndexOfBedtimeMillis: Int = getColumnIndexOrThrow(_stmt, "bedtimeMillis")
        val _columnIndexOfWakeTimeMillis: Int = getColumnIndexOrThrow(_stmt, "wakeTimeMillis")
        val _result: MutableList<SleepLogEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: SleepLogEntity
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpDateEpochDay: Long
          _tmpDateEpochDay = _stmt.getLong(_columnIndexOfDateEpochDay)
          val _tmpDurationHours: Double
          _tmpDurationHours = _stmt.getDouble(_columnIndexOfDurationHours)
          val _tmpQualityRating: Int
          _tmpQualityRating = _stmt.getLong(_columnIndexOfQualityRating).toInt()
          val _tmpBedtimeLabel: String
          _tmpBedtimeLabel = _stmt.getText(_columnIndexOfBedtimeLabel)
          val _tmpWakeTimeLabel: String
          _tmpWakeTimeLabel = _stmt.getText(_columnIndexOfWakeTimeLabel)
          val _tmpFactorsCsv: String
          _tmpFactorsCsv = _stmt.getText(_columnIndexOfFactorsCsv)
          val _tmpNote: String
          _tmpNote = _stmt.getText(_columnIndexOfNote)
          val _tmpLoggedAt: Long
          _tmpLoggedAt = _stmt.getLong(_columnIndexOfLoggedAt)
          val _tmpDateKey: String
          _tmpDateKey = _stmt.getText(_columnIndexOfDateKey)
          val _tmpBedtimeMillis: Long?
          if (_stmt.isNull(_columnIndexOfBedtimeMillis)) {
            _tmpBedtimeMillis = null
          } else {
            _tmpBedtimeMillis = _stmt.getLong(_columnIndexOfBedtimeMillis)
          }
          val _tmpWakeTimeMillis: Long?
          if (_stmt.isNull(_columnIndexOfWakeTimeMillis)) {
            _tmpWakeTimeMillis = null
          } else {
            _tmpWakeTimeMillis = _stmt.getLong(_columnIndexOfWakeTimeMillis)
          }
          _item = SleepLogEntity(_tmpId,_tmpDateEpochDay,_tmpDurationHours,_tmpQualityRating,_tmpBedtimeLabel,_tmpWakeTimeLabel,_tmpFactorsCsv,_tmpNote,_tmpLoggedAt,_tmpDateKey,_tmpBedtimeMillis,_tmpWakeTimeMillis)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun getAllSleepLogsOnce(): List<SleepLogEntity> {
    val _sql: String = "SELECT * FROM sleep_logs ORDER BY dateEpochDay DESC, loggedAt DESC"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfDateEpochDay: Int = getColumnIndexOrThrow(_stmt, "dateEpochDay")
        val _columnIndexOfDurationHours: Int = getColumnIndexOrThrow(_stmt, "durationHours")
        val _columnIndexOfQualityRating: Int = getColumnIndexOrThrow(_stmt, "qualityRating")
        val _columnIndexOfBedtimeLabel: Int = getColumnIndexOrThrow(_stmt, "bedtimeLabel")
        val _columnIndexOfWakeTimeLabel: Int = getColumnIndexOrThrow(_stmt, "wakeTimeLabel")
        val _columnIndexOfFactorsCsv: Int = getColumnIndexOrThrow(_stmt, "factorsCsv")
        val _columnIndexOfNote: Int = getColumnIndexOrThrow(_stmt, "note")
        val _columnIndexOfLoggedAt: Int = getColumnIndexOrThrow(_stmt, "loggedAt")
        val _columnIndexOfDateKey: Int = getColumnIndexOrThrow(_stmt, "dateKey")
        val _columnIndexOfBedtimeMillis: Int = getColumnIndexOrThrow(_stmt, "bedtimeMillis")
        val _columnIndexOfWakeTimeMillis: Int = getColumnIndexOrThrow(_stmt, "wakeTimeMillis")
        val _result: MutableList<SleepLogEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: SleepLogEntity
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpDateEpochDay: Long
          _tmpDateEpochDay = _stmt.getLong(_columnIndexOfDateEpochDay)
          val _tmpDurationHours: Double
          _tmpDurationHours = _stmt.getDouble(_columnIndexOfDurationHours)
          val _tmpQualityRating: Int
          _tmpQualityRating = _stmt.getLong(_columnIndexOfQualityRating).toInt()
          val _tmpBedtimeLabel: String
          _tmpBedtimeLabel = _stmt.getText(_columnIndexOfBedtimeLabel)
          val _tmpWakeTimeLabel: String
          _tmpWakeTimeLabel = _stmt.getText(_columnIndexOfWakeTimeLabel)
          val _tmpFactorsCsv: String
          _tmpFactorsCsv = _stmt.getText(_columnIndexOfFactorsCsv)
          val _tmpNote: String
          _tmpNote = _stmt.getText(_columnIndexOfNote)
          val _tmpLoggedAt: Long
          _tmpLoggedAt = _stmt.getLong(_columnIndexOfLoggedAt)
          val _tmpDateKey: String
          _tmpDateKey = _stmt.getText(_columnIndexOfDateKey)
          val _tmpBedtimeMillis: Long?
          if (_stmt.isNull(_columnIndexOfBedtimeMillis)) {
            _tmpBedtimeMillis = null
          } else {
            _tmpBedtimeMillis = _stmt.getLong(_columnIndexOfBedtimeMillis)
          }
          val _tmpWakeTimeMillis: Long?
          if (_stmt.isNull(_columnIndexOfWakeTimeMillis)) {
            _tmpWakeTimeMillis = null
          } else {
            _tmpWakeTimeMillis = _stmt.getLong(_columnIndexOfWakeTimeMillis)
          }
          _item = SleepLogEntity(_tmpId,_tmpDateEpochDay,_tmpDurationHours,_tmpQualityRating,_tmpBedtimeLabel,_tmpWakeTimeLabel,_tmpFactorsCsv,_tmpNote,_tmpLoggedAt,_tmpDateKey,_tmpBedtimeMillis,_tmpWakeTimeMillis)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override fun observeHabits(): Flow<List<HabitEntity>> {
    val _sql: String = "SELECT * FROM habits ORDER BY routineTime ASC, id ASC"
    return createFlow(__db, false, arrayOf("habits")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfTitle: Int = getColumnIndexOrThrow(_stmt, "title")
        val _columnIndexOfRoutineTime: Int = getColumnIndexOrThrow(_stmt, "routineTime")
        val _columnIndexOfStackAnchor: Int = getColumnIndexOrThrow(_stmt, "stackAnchor")
        val _columnIndexOfCreatedAt: Int = getColumnIndexOrThrow(_stmt, "createdAt")
        val _result: MutableList<HabitEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: HabitEntity
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpTitle: String
          _tmpTitle = _stmt.getText(_columnIndexOfTitle)
          val _tmpRoutineTime: RoutineTime
          val _tmp: String
          _tmp = _stmt.getText(_columnIndexOfRoutineTime)
          _tmpRoutineTime = __converters.toRoutineTime(_tmp)
          val _tmpStackAnchor: String
          _tmpStackAnchor = _stmt.getText(_columnIndexOfStackAnchor)
          val _tmpCreatedAt: Long
          _tmpCreatedAt = _stmt.getLong(_columnIndexOfCreatedAt)
          _item = HabitEntity(_tmpId,_tmpTitle,_tmpRoutineTime,_tmpStackAnchor,_tmpCreatedAt)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun countHabits(): Int {
    val _sql: String = "SELECT COUNT(*) FROM habits"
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

  public override suspend fun getAllHabitsOnce(): List<HabitEntity> {
    val _sql: String = "SELECT * FROM habits ORDER BY id ASC"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfTitle: Int = getColumnIndexOrThrow(_stmt, "title")
        val _columnIndexOfRoutineTime: Int = getColumnIndexOrThrow(_stmt, "routineTime")
        val _columnIndexOfStackAnchor: Int = getColumnIndexOrThrow(_stmt, "stackAnchor")
        val _columnIndexOfCreatedAt: Int = getColumnIndexOrThrow(_stmt, "createdAt")
        val _result: MutableList<HabitEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: HabitEntity
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpTitle: String
          _tmpTitle = _stmt.getText(_columnIndexOfTitle)
          val _tmpRoutineTime: RoutineTime
          val _tmp: String
          _tmp = _stmt.getText(_columnIndexOfRoutineTime)
          _tmpRoutineTime = __converters.toRoutineTime(_tmp)
          val _tmpStackAnchor: String
          _tmpStackAnchor = _stmt.getText(_columnIndexOfStackAnchor)
          val _tmpCreatedAt: Long
          _tmpCreatedAt = _stmt.getLong(_columnIndexOfCreatedAt)
          _item = HabitEntity(_tmpId,_tmpTitle,_tmpRoutineTime,_tmpStackAnchor,_tmpCreatedAt)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override fun observeHabitLogs(): Flow<List<HabitLogEntity>> {
    val _sql: String = "SELECT * FROM habit_logs ORDER BY dateEpochDay DESC"
    return createFlow(__db, false, arrayOf("habit_logs")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfHabitId: Int = getColumnIndexOrThrow(_stmt, "habitId")
        val _columnIndexOfDateEpochDay: Int = getColumnIndexOrThrow(_stmt, "dateEpochDay")
        val _columnIndexOfCompletedAt: Int = getColumnIndexOrThrow(_stmt, "completedAt")
        val _columnIndexOfDateKey: Int = getColumnIndexOrThrow(_stmt, "dateKey")
        val _columnIndexOfCompleted: Int = getColumnIndexOrThrow(_stmt, "completed")
        val _result: MutableList<HabitLogEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: HabitLogEntity
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpHabitId: Long
          _tmpHabitId = _stmt.getLong(_columnIndexOfHabitId)
          val _tmpDateEpochDay: Long
          _tmpDateEpochDay = _stmt.getLong(_columnIndexOfDateEpochDay)
          val _tmpCompletedAt: Long
          _tmpCompletedAt = _stmt.getLong(_columnIndexOfCompletedAt)
          val _tmpDateKey: String
          _tmpDateKey = _stmt.getText(_columnIndexOfDateKey)
          val _tmpCompleted: Boolean
          val _tmp: Int
          _tmp = _stmt.getLong(_columnIndexOfCompleted).toInt()
          _tmpCompleted = _tmp != 0
          _item = HabitLogEntity(_tmpId,_tmpHabitId,_tmpDateEpochDay,_tmpCompletedAt,_tmpDateKey,_tmpCompleted)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun getAllHabitLogsOnce(): List<HabitLogEntity> {
    val _sql: String = "SELECT * FROM habit_logs ORDER BY dateEpochDay DESC"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfHabitId: Int = getColumnIndexOrThrow(_stmt, "habitId")
        val _columnIndexOfDateEpochDay: Int = getColumnIndexOrThrow(_stmt, "dateEpochDay")
        val _columnIndexOfCompletedAt: Int = getColumnIndexOrThrow(_stmt, "completedAt")
        val _columnIndexOfDateKey: Int = getColumnIndexOrThrow(_stmt, "dateKey")
        val _columnIndexOfCompleted: Int = getColumnIndexOrThrow(_stmt, "completed")
        val _result: MutableList<HabitLogEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: HabitLogEntity
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpHabitId: Long
          _tmpHabitId = _stmt.getLong(_columnIndexOfHabitId)
          val _tmpDateEpochDay: Long
          _tmpDateEpochDay = _stmt.getLong(_columnIndexOfDateEpochDay)
          val _tmpCompletedAt: Long
          _tmpCompletedAt = _stmt.getLong(_columnIndexOfCompletedAt)
          val _tmpDateKey: String
          _tmpDateKey = _stmt.getText(_columnIndexOfDateKey)
          val _tmpCompleted: Boolean
          val _tmp: Int
          _tmp = _stmt.getLong(_columnIndexOfCompleted).toInt()
          _tmpCompleted = _tmp != 0
          _item = HabitLogEntity(_tmpId,_tmpHabitId,_tmpDateEpochDay,_tmpCompletedAt,_tmpDateKey,_tmpCompleted)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun findHabitLogForDay(habitId: Long, epochDay: Long): HabitLogEntity? {
    val _sql: String = "SELECT * FROM habit_logs WHERE habitId = ? AND dateEpochDay = ? LIMIT 1"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, habitId)
        _argIndex = 2
        _stmt.bindLong(_argIndex, epochDay)
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfHabitId: Int = getColumnIndexOrThrow(_stmt, "habitId")
        val _columnIndexOfDateEpochDay: Int = getColumnIndexOrThrow(_stmt, "dateEpochDay")
        val _columnIndexOfCompletedAt: Int = getColumnIndexOrThrow(_stmt, "completedAt")
        val _columnIndexOfDateKey: Int = getColumnIndexOrThrow(_stmt, "dateKey")
        val _columnIndexOfCompleted: Int = getColumnIndexOrThrow(_stmt, "completed")
        val _result: HabitLogEntity?
        if (_stmt.step()) {
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpHabitId: Long
          _tmpHabitId = _stmt.getLong(_columnIndexOfHabitId)
          val _tmpDateEpochDay: Long
          _tmpDateEpochDay = _stmt.getLong(_columnIndexOfDateEpochDay)
          val _tmpCompletedAt: Long
          _tmpCompletedAt = _stmt.getLong(_columnIndexOfCompletedAt)
          val _tmpDateKey: String
          _tmpDateKey = _stmt.getText(_columnIndexOfDateKey)
          val _tmpCompleted: Boolean
          val _tmp: Int
          _tmp = _stmt.getLong(_columnIndexOfCompleted).toInt()
          _tmpCompleted = _tmp != 0
          _result = HabitLogEntity(_tmpId,_tmpHabitId,_tmpDateEpochDay,_tmpCompletedAt,_tmpDateKey,_tmpCompleted)
        } else {
          _result = null
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun findHabitLogForDateKey(habitId: Long, dateKey: String): HabitLogEntity? {
    val _sql: String = "SELECT * FROM habit_logs WHERE habitId = ? AND dateKey = ? LIMIT 1"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, habitId)
        _argIndex = 2
        _stmt.bindText(_argIndex, dateKey)
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfHabitId: Int = getColumnIndexOrThrow(_stmt, "habitId")
        val _columnIndexOfDateEpochDay: Int = getColumnIndexOrThrow(_stmt, "dateEpochDay")
        val _columnIndexOfCompletedAt: Int = getColumnIndexOrThrow(_stmt, "completedAt")
        val _columnIndexOfDateKey: Int = getColumnIndexOrThrow(_stmt, "dateKey")
        val _columnIndexOfCompleted: Int = getColumnIndexOrThrow(_stmt, "completed")
        val _result: HabitLogEntity?
        if (_stmt.step()) {
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpHabitId: Long
          _tmpHabitId = _stmt.getLong(_columnIndexOfHabitId)
          val _tmpDateEpochDay: Long
          _tmpDateEpochDay = _stmt.getLong(_columnIndexOfDateEpochDay)
          val _tmpCompletedAt: Long
          _tmpCompletedAt = _stmt.getLong(_columnIndexOfCompletedAt)
          val _tmpDateKey: String
          _tmpDateKey = _stmt.getText(_columnIndexOfDateKey)
          val _tmpCompleted: Boolean
          val _tmp: Int
          _tmp = _stmt.getLong(_columnIndexOfCompleted).toInt()
          _tmpCompleted = _tmp != 0
          _result = HabitLogEntity(_tmpId,_tmpHabitId,_tmpDateEpochDay,_tmpCompletedAt,_tmpDateKey,_tmpCompleted)
        } else {
          _result = null
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun clearMoodLogs() {
    val _sql: String = "DELETE FROM mood_logs"
    return performSuspending(__db, false, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        _stmt.step()
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun clearJournalEntries() {
    val _sql: String = "DELETE FROM journal_entries"
    return performSuspending(__db, false, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        _stmt.step()
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun clearSleepLogs() {
    val _sql: String = "DELETE FROM sleep_logs"
    return performSuspending(__db, false, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        _stmt.step()
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun deleteLogsForHabit(habitId: Long) {
    val _sql: String = "DELETE FROM habit_logs WHERE habitId = ?"
    return performSuspending(__db, false, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, habitId)
        _stmt.step()
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun clearHabitLogs() {
    val _sql: String = "DELETE FROM habit_logs"
    return performSuspending(__db, false, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        _stmt.step()
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun clearHabits() {
    val _sql: String = "DELETE FROM habits"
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
