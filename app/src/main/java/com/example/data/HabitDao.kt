package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface HabitDao {
  @Query("SELECT * FROM habits ORDER BY reminderHour ASC, reminderMinute ASC, id ASC")
  fun getAllHabits(): Flow<List<HabitEntity>>

  @Query("SELECT * FROM habit_completions")
  fun getAllCompletions(): Flow<List<HabitCompletionEntity>>

  @Query("SELECT * FROM alarms ORDER BY hour ASC, minute ASC, id ASC")
  fun getAllAlarms(): Flow<List<AlarmEntity>>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertHabit(habit: HabitEntity): Long

  @Update suspend fun updateHabit(habit: HabitEntity)

  @Query("DELETE FROM habits WHERE id = :id") suspend fun deleteHabitById(id: Long)

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertCompletion(completion: HabitCompletionEntity)

  @Query("DELETE FROM habit_completions WHERE habitId = :habitId AND dateIso = :dateIso")
  suspend fun deleteCompletion(habitId: Long, dateIso: String)

  @Query("DELETE FROM habit_completions WHERE habitId = :habitId")
  suspend fun deleteCompletionsForHabit(habitId: Long)

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertAlarm(alarm: AlarmEntity): Long

  @Update suspend fun updateAlarm(alarm: AlarmEntity)

  @Query("DELETE FROM alarms WHERE id = :id") suspend fun deleteAlarmById(id: Long)

  @Query("DELETE FROM alarms WHERE linkedHabitId = :habitId")
  suspend fun deleteAlarmsForHabit(habitId: Long)

  @Query("SELECT * FROM alarms WHERE linkedHabitId = :habitId LIMIT 1")
  suspend fun getAlarmForHabit(habitId: Long): AlarmEntity?

  @Query("SELECT COUNT(*) FROM habits") suspend fun getHabitCount(): Int

  @Query("SELECT COUNT(*) FROM alarms") suspend fun getAlarmCount(): Int
}
