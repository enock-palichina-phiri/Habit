package com.example.data

import android.content.Context
import com.example.util.DateTimeUtils
import java.util.Calendar
import kotlinx.coroutines.flow.Flow

class HabitRepository(context: Context, private val dao: HabitDao) {
  private val prefs = context.getSharedPreferences("habit_bridge_prefs", Context.MODE_PRIVATE)

  val habits: Flow<List<HabitEntity>> = dao.getAllHabits()
  val completions: Flow<List<HabitCompletionEntity>> = dao.getAllCompletions()
  val alarms: Flow<List<AlarmEntity>> = dao.getAllAlarms()

  fun getUserName(): String = prefs.getString("user_name", "Jordan") ?: "Jordan"

  fun setUserName(name: String) {
    val clean = name.trim().ifEmpty { "Jordan" }
    prefs.edit().putString("user_name", clean).apply()
  }

  fun hasPromptedNotificationPermission(): Boolean =
    prefs.getBoolean("prompted_notifications", false)

  fun markPromptedNotificationPermission() {
    prefs.edit().putBoolean("prompted_notifications", true).apply()
  }

  suspend fun seedIfNeeded() {
    if (prefs.getBoolean("seeded_v1", false)) return
    if (dao.getHabitCount() > 0 || dao.getAlarmCount() > 0) {
      prefs.edit().putBoolean("seeded_v1", true).apply()
      return
    }

    val id1 =
      dao.insertHabit(
        HabitEntity(
          name = "Morning Exercise",
          iconKey = "fitness",
          category = "Exercise",
          repeatDaysMask = DateTimeUtils.MON_TO_SAT_MASK,
          reminderHour = 7,
          reminderMinute = 30,
          alarmEnabled = true,
          timerMinutes = 25,
          bestStreak = 21,
        )
      )
    val id2 =
      dao.insertHabit(
        HabitEntity(
          name = "Deep Reading",
          iconKey = "reading",
          category = "Reading",
          repeatDaysMask = DateTimeUtils.ALL_DAYS_MASK,
          reminderHour = 12,
          reminderMinute = 30,
          alarmEnabled = true,
          timerMinutes = 20,
          bestStreak = 14,
        )
      )
    val id3 =
      dao.insertHabit(
        HabitEntity(
          name = "Spanish Practice",
          iconKey = "learning",
          category = "Learning",
          repeatDaysMask = DateTimeUtils.MON_WED_FRI_MASK,
          reminderHour = 18,
          reminderMinute = 0,
          alarmEnabled = true,
          timerMinutes = 15,
          bestStreak = 10,
        )
      )

    // Seed realistic recent completion history so streak & weekly chart work out of the box
    val cal = Calendar.getInstance()
    val todayIso = DateTimeUtils.calendarToIso(cal)
    dao.insertCompletion(HabitCompletionEntity(habitId = id1, dateIso = todayIso))

    for (daysAgo in 1..13) {
      val pastIso = DateTimeUtils.offsetDateIso(-daysAgo)
      dao.insertCompletion(HabitCompletionEntity(habitId = id1, dateIso = pastIso))
      if (daysAgo <= 9) {
        dao.insertCompletion(HabitCompletionEntity(habitId = id2, dateIso = pastIso))
      }
      if (daysAgo % 2 == 1 && daysAgo <= 11) {
        dao.insertCompletion(HabitCompletionEntity(habitId = id3, dateIso = pastIso))
      }
    }

    dao.insertAlarm(
      AlarmEntity(
        label = "Morning Exercise",
        iconKey = "fitness",
        hour = 7,
        minute = 30,
        repeatDaysMask = DateTimeUtils.MON_TO_SAT_MASK,
        enabled = true,
        linkedHabitId = id1,
      )
    )
    dao.insertAlarm(
      AlarmEntity(
        label = "Deep Reading",
        iconKey = "reading",
        hour = 12,
        minute = 30,
        repeatDaysMask = DateTimeUtils.ALL_DAYS_MASK,
        enabled = true,
        linkedHabitId = id2,
      )
    )
    dao.insertAlarm(
      AlarmEntity(
        label = "Spanish Practice",
        iconKey = "learning",
        hour = 18,
        minute = 0,
        repeatDaysMask = DateTimeUtils.MON_WED_FRI_MASK,
        enabled = true,
        linkedHabitId = id3,
      )
    )
    dao.insertAlarm(
      AlarmEntity(
        label = "Evening Wind-Down",
        iconKey = "wellness",
        hour = 21,
        minute = 30,
        repeatDaysMask = DateTimeUtils.ALL_DAYS_MASK,
        enabled = false,
        linkedHabitId = null,
      )
    )

    prefs.edit().putBoolean("seeded_v1", true).apply()
  }

  suspend fun saveHabit(habit: HabitEntity): Long {
    val savedId =
      if (habit.id == 0L) {
        dao.insertHabit(habit)
      } else {
        dao.updateHabit(habit)
        habit.id
      }

    val existingAlarm = dao.getAlarmForHabit(savedId)
    if (habit.alarmEnabled) {
      val alarmToSave =
        AlarmEntity(
          id = existingAlarm?.id ?: 0L,
          label = habit.name,
          iconKey = habit.iconKey,
          hour = habit.reminderHour,
          minute = habit.reminderMinute,
          repeatDaysMask = habit.repeatDaysMask,
          enabled = true,
          linkedHabitId = savedId,
        )
      if (existingAlarm == null) {
        dao.insertAlarm(alarmToSave)
      } else {
        dao.updateAlarm(alarmToSave)
      }
    } else if (existingAlarm != null) {
      dao.updateAlarm(existingAlarm.copy(enabled = false))
    }

    return savedId
  }

  suspend fun deleteHabit(habitId: Long) {
    dao.deleteCompletionsForHabit(habitId)
    dao.deleteAlarmsForHabit(habitId)
    dao.deleteHabitById(habitId)
  }

  suspend fun toggleHabitCompletion(habit: HabitEntity, dateIso: String, isCurrentlyDone: Boolean) {
    if (isCurrentlyDone) {
      dao.deleteCompletion(habit.id, dateIso)
    } else {
      dao.insertCompletion(HabitCompletionEntity(habitId = habit.id, dateIso = dateIso))
    }
  }

  suspend fun updateHabitBestStreakIfNeeded(habit: HabitEntity, currentStreak: Int) {
    if (currentStreak > habit.bestStreak) {
      dao.updateHabit(habit.copy(bestStreak = currentStreak))
    }
  }

  suspend fun saveAlarm(alarm: AlarmEntity): Long {
    return if (alarm.id == 0L) {
      dao.insertAlarm(alarm)
    } else {
      dao.updateAlarm(alarm)
      alarm.id
    }
  }

  suspend fun toggleAlarm(alarm: AlarmEntity, enabled: Boolean) {
    dao.updateAlarm(alarm.copy(enabled = enabled))
  }

  suspend fun deleteAlarm(alarmId: Long) {
    dao.deleteAlarmById(alarmId)
  }
}
