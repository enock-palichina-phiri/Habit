package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "habits")
data class HabitEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0,
  val name: String,
  val iconKey: String,
  val category: String,
  val repeatDaysMask: Int,
  val reminderHour: Int,
  val reminderMinute: Int,
  val alarmEnabled: Boolean,
  val timerMinutes: Int,
  val bestStreak: Int = 0,
  val createdAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "habit_completions", primaryKeys = ["habitId", "dateIso"])
data class HabitCompletionEntity(
  val habitId: Long,
  val dateIso: String,
  val completedAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "alarms")
data class AlarmEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0,
  val label: String,
  val iconKey: String,
  val hour: Int,
  val minute: Int,
  val repeatDaysMask: Int,
  val enabled: Boolean,
  val linkedHabitId: Long? = null,
)
