package com.example.util

import com.example.data.HabitCompletionEntity
import com.example.data.HabitEntity
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

data class DayBarData(
  val dayLetter: String,
  val dateIso: String,
  val ratio: Float,
  val isToday: Boolean,
)

object DateTimeUtils {
  const val ALL_DAYS_MASK = 0b1111111 // 127
  const val MON_TO_SAT_MASK = 0b0111111 // 63
  const val MON_WED_FRI_MASK = 0b0010101 // 21

  private val isoFormatter = SimpleDateFormat("yyyy-MM-dd", Locale.US)
  private val headerDateFormatter = SimpleDateFormat("EEEE, MMM d", Locale.US)
  private val shortDateFormatter = SimpleDateFormat("MMM d", Locale.US)

  fun calendarToIso(cal: Calendar): String = isoFormatter.format(cal.time)

  fun todayIso(): String = calendarToIso(Calendar.getInstance())

  fun offsetDateIso(daysOffset: Int): String {
    val cal = Calendar.getInstance()
    cal.add(Calendar.DAY_OF_YEAR, daysOffset)
    return calendarToIso(cal)
  }

  /** Returns 0 for Monday .. 6 for Sunday. */
  fun dayOfWeekIndex(cal: Calendar = Calendar.getInstance()): Int {
    return when (cal.get(Calendar.DAY_OF_WEEK)) {
      Calendar.MONDAY -> 0
      Calendar.TUESDAY -> 1
      Calendar.WEDNESDAY -> 2
      Calendar.THURSDAY -> 3
      Calendar.FRIDAY -> 4
      Calendar.SATURDAY -> 5
      Calendar.SUNDAY -> 6
      else -> 0
    }
  }

  fun isHabitScheduledOnDate(habit: HabitEntity, cal: Calendar): Boolean {
    val mask = if (habit.repeatDaysMask == 0) ALL_DAYS_MASK else habit.repeatDaysMask
    val bit = 1 shl dayOfWeekIndex(cal)
    return (mask and bit) != 0
  }

  fun isAlarmScheduledToday(repeatDaysMask: Int, cal: Calendar = Calendar.getInstance()): Boolean {
    val mask = if (repeatDaysMask == 0) ALL_DAYS_MASK else repeatDaysMask
    val bit = 1 shl dayOfWeekIndex(cal)
    return (mask and bit) != 0
  }

  fun formatHeaderDate(): String = headerDateFormatter.format(Calendar.getInstance().time)

  fun greetingForCurrentHour(name: String): String {
    val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
    val prefix =
      when {
        hour < 12 -> "Good morning"
        hour < 17 -> "Good afternoon"
        else -> "Good evening"
      }
    return "$prefix, $name"
  }

  fun formatTime12h(hour: Int, minute: Int): String {
    val period = if (hour < 12) "AM" else "PM"
    val h12 =
      when {
        hour == 0 -> 12
        hour > 12 -> hour - 12
        else -> hour
      }
    return String.format(Locale.US, "%02d:%02d %s", h12, minute, period)
  }

  fun formatCountdown(totalSeconds: Int): String {
    val clamped = totalSeconds.coerceAtLeast(0)
    val mins = clamped / 60
    val secs = clamped % 60
    return String.format(Locale.US, "%02d:%02d", mins, secs)
  }

  fun formatRepeatSummary(mask: Int): String {
    if (mask == ALL_DAYS_MASK || mask == 0) return "Daily"
    if (mask == MON_TO_SAT_MASK) return "Mon–Sat"
    if (mask == 0b0011111) return "Weekdays"
    if (mask == 0b1100000) return "Weekends"
    val names = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")
    val active = names.filterIndexed { index, _ -> (mask and (1 shl index)) != 0 }
    return if (active.isEmpty()) "Daily" else active.joinToString(", ")
  }

  fun formatWeekRangeOverview(): String {
    val cal = Calendar.getInstance()
    val dowIndex = dayOfWeekIndex(cal)
    val startCal = (cal.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, -dowIndex) }
    val endCal = (startCal.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, 6) }
    return "${shortDateFormatter.format(startCal.time)} – ${shortDateFormatter.format(endCal.time)} overview"
  }

  fun calculateHabitStreak(habit: HabitEntity, completedDates: Set<String>): Int {
    if (completedDates.isEmpty()) return 0
    val cal = Calendar.getInstance()
    val todayKey = calendarToIso(cal)
    var streak = 0

    // If today is scheduled and not yet done, check starting from yesterday so streak stays alive mid-day
    if (!completedDates.contains(todayKey)) {
      cal.add(Calendar.DAY_OF_YEAR, -1)
    }

    for (i in 0 until 365) {
      val dateKey = calendarToIso(cal)
      val scheduled = isHabitScheduledOnDate(habit, cal)
      if (completedDates.contains(dateKey)) {
        streak++
      } else if (scheduled) {
        break
      }
      cal.add(Calendar.DAY_OF_YEAR, -1)
    }
    return streak
  }

  fun calculateOverallStreaks(
    habits: List<HabitEntity>,
    completions: List<HabitCompletionEntity>,
  ): Pair<Int, Int> {
    if (habits.isEmpty()) return 0 to 0
    val completionSet = completions.map { it.habitId to it.dateIso }.toSet()
    val datesWithAnyCompletion = completions.map { it.dateIso }.toSet()
    if (datesWithAnyCompletion.isEmpty()) return 0 to 0

    val cal = Calendar.getInstance()
    val todayKey = calendarToIso(cal)
    if (!datesWithAnyCompletion.contains(todayKey)) {
      cal.add(Calendar.DAY_OF_YEAR, -1)
    }

    var currentStreak = 0
    for (i in 0 until 365) {
      val dateKey = calendarToIso(cal)
      val scheduledHabits = habits.filter { isHabitScheduledOnDate(it, cal) }
      val anyDone =
        scheduledHabits.any { completionSet.contains(it.id to dateKey) } ||
          datesWithAnyCompletion.contains(dateKey)
      if (anyDone) {
        currentStreak++
      } else if (scheduledHabits.isNotEmpty()) {
        break
      }
      cal.add(Calendar.DAY_OF_YEAR, -1)
    }

    val maxHabitBest = habits.maxOfOrNull { it.bestStreak } ?: 0
    val bestStreak = maxOf(currentStreak, maxHabitBest)
    return currentStreak to bestStreak
  }

  fun calculateWeeklyBars(
    habits: List<HabitEntity>,
    completions: List<HabitCompletionEntity>,
  ): Pair<List<DayBarData>, Int> {
    val letters = listOf("M", "T", "W", "T", "F", "S", "S")
    val now = Calendar.getInstance()
    val todayKey = calendarToIso(now)
    val todayDow = dayOfWeekIndex(now)
    val monday = (now.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, -todayDow) }

    val completionMap = completions.groupBy { it.dateIso }
    val bars = mutableListOf<DayBarData>()
    var scheduledTotal = 0
    var completedTotal = 0

    for (i in 0 until 7) {
      val dayCal = (monday.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, i) }
      val iso = calendarToIso(dayCal)
      val scheduledForDay = habits.filter { isHabitScheduledOnDate(it, dayCal) }
      val doneIds = completionMap[iso]?.map { it.habitId }?.toSet() ?: emptySet()
      val doneCount =
        if (scheduledForDay.isNotEmpty()) {
          scheduledForDay.count { doneIds.contains(it.id) }
        } else {
          doneIds.size
        }
      val denom = scheduledForDay.size.coerceAtLeast(habits.size).coerceAtLeast(1)
      val isFuture = i > todayDow
      val ratio = if (isFuture && doneCount == 0) 0f else (doneCount.toFloat() / denom.toFloat()).coerceIn(0f, 1f)

      if (!isFuture && scheduledForDay.isNotEmpty()) {
        scheduledTotal += scheduledForDay.size
        completedTotal += scheduledForDay.count { doneIds.contains(it.id) }
      }

      bars.add(
        DayBarData(
          dayLetter = letters[i],
          dateIso = iso,
          ratio = ratio,
          isToday = iso == todayKey,
        )
      )
    }

    val weeklyPct =
      if (scheduledTotal == 0) 0
      else ((completedTotal.toFloat() / scheduledTotal.toFloat()) * 100f).toInt().coerceIn(0, 100)

    return bars to weeklyPct
  }
}
