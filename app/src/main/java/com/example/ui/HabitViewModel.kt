package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AlarmEntity
import com.example.data.AppDatabase
import com.example.data.HabitCompletionEntity
import com.example.data.HabitEntity
import com.example.data.HabitRepository
import com.example.util.DateTimeUtils
import com.example.util.DayBarData
import com.example.util.NotificationHelper
import com.example.util.SoundEngine
import java.util.Calendar
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

enum class NavTab {
  TODAY,
  TIMER,
  ALARMS,
  PROGRESS,
}

enum class TimerStatus {
  READY,
  RUNNING,
  PAUSED,
  COMPLETED,
}

data class FocusTimerState(
  val selectedPresetMinutes: Int = 25,
  val totalSeconds: Int = 25 * 60,
  val remainingSeconds: Int = 25 * 60,
  val status: TimerStatus = TimerStatus.READY,
  val linkedHabitId: Long? = null,
)

data class HabitEditorState(
  val id: Long = 0L,
  val name: String = "",
  val iconKey: String = "fitness",
  val category: String = "Exercise",
  val repeatDaysMask: Int = DateTimeUtils.MON_TO_SAT_MASK,
  val reminderHour: Int = 7,
  val reminderMinute: Int = 30,
  val alarmEnabled: Boolean = true,
  val timerMinutes: Int = 25,
  val bestStreak: Int = 0,
)

data class AlarmEditorState(
  val id: Long = 0L,
  val label: String = "",
  val iconKey: String = "alarm",
  val hour: Int = 8,
  val minute: Int = 0,
  val repeatDaysMask: Int = DateTimeUtils.ALL_DAYS_MASK,
  val enabled: Boolean = true,
  val linkedHabitId: Long? = null,
)

data class RingingAlarmState(
  val alarmId: Long,
  val label: String,
  val iconKey: String,
  val timeFormatted: String,
  val linkedHabitId: Long?,
)

data class HabitWithStats(
  val habit: HabitEntity,
  val isDoneToday: Boolean,
  val streakDays: Int,
)

data class HabitBridgeUiState(
  val userName: String = "Jordan",
  val headerDate: String = DateTimeUtils.formatHeaderDate(),
  val greeting: String = DateTimeUtils.greetingForCurrentHour("Jordan"),
  val weekRangeOverview: String = DateTimeUtils.formatWeekRangeOverview(),
  val habits: List<HabitWithStats> = emptyList(),
  val todayHabits: List<HabitWithStats> = emptyList(),
  val todayDoneCount: Int = 0,
  val todayTotalCount: Int = 0,
  val currentStreakDays: Int = 0,
  val bestStreakDays: Int = 0,
  val nextHabitTime: String = "All done",
  val nextHabitTitle: String = "You're caught up",
  val weeklyBars: List<DayBarData> = emptyList(),
  val weeklyCompletionPct: Int = 0,
  val alarms: List<AlarmEntity> = emptyList(),
  val activeAlarmCount: Int = 0,
  val isLoaded: Boolean = false,
)

class HabitViewModel(application: Application) : AndroidViewModel(application) {
  private val db = AppDatabase.getInstance(application)
  private val repository = HabitRepository(application, db.habitDao())
  private val soundEngine = SoundEngine(application)
  private val notificationHelper = NotificationHelper(application)

  private val _currentTab = MutableStateFlow(NavTab.TODAY)
  val currentTab: StateFlow<NavTab> = _currentTab.asStateFlow()

  private val _habitEditor = MutableStateFlow<HabitEditorState?>(null)
  val habitEditor: StateFlow<HabitEditorState?> = _habitEditor.asStateFlow()

  private val _alarmEditor = MutableStateFlow<AlarmEditorState?>(null)
  val alarmEditor: StateFlow<AlarmEditorState?> = _alarmEditor.asStateFlow()

  private val _ringingAlarm = MutableStateFlow<RingingAlarmState?>(null)
  val ringingAlarm: StateFlow<RingingAlarmState?> = _ringingAlarm.asStateFlow()

  private val _timerState = MutableStateFlow(FocusTimerState())
  val timerState: StateFlow<FocusTimerState> = _timerState.asStateFlow()

  private val _userName = MutableStateFlow(repository.getUserName())
  private val _requestPermissionTrigger = MutableStateFlow(0)
  val requestPermissionTrigger: StateFlow<Int> = _requestPermissionTrigger.asStateFlow()

  private val _snackbarMessage = MutableStateFlow<String?>(null)
  val snackbarMessage: StateFlow<String?> = _snackbarMessage.asStateFlow()

  private var timerJob: Job? = null
  private var defaultLinkedHabitApplied = false
  private val triggeredMinuteKeys = mutableSetOf<String>()
  private var snoozePending: Pair<Long, RingingAlarmState>? = null

  val uiState: StateFlow<HabitBridgeUiState> =
    combine(repository.habits, repository.completions, repository.alarms, _userName) {
        habits,
        completions,
        alarms,
        userName ->
        buildUiState(habits, completions, alarms, userName)
      }
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = HabitBridgeUiState(userName = repository.getUserName()),
      )

  init {
    viewModelScope.launch {
      repository.seedIfNeeded()
      // Set default linked habit for timer if none chosen yet
      repository.habits.collect { list ->
        if (!defaultLinkedHabitApplied && list.isNotEmpty()) {
          defaultLinkedHabitApplied = true
          val preferred = list.firstOrNull { it.iconKey == "reading" } ?: list.first()
          _timerState.update { state ->
            if (state.linkedHabitId == null) {
              state.copy(linkedHabitId = preferred.id)
            } else {
              state
            }
          }
        }
      }
    }

    startAlarmMonitor()
  }

  private fun buildUiState(
    habits: List<HabitEntity>,
    completions: List<HabitCompletionEntity>,
    alarms: List<AlarmEntity>,
    userName: String,
  ): HabitBridgeUiState {
    val todayIso = DateTimeUtils.todayIso()
    val cal = Calendar.getInstance()
    val nowMinutes = cal.get(Calendar.HOUR_OF_DAY) * 60 + cal.get(Calendar.MINUTE)
    val completionsByHabit = completions.groupBy { it.habitId }

    val habitsWithStats =
      habits.map { habit ->
        val dateSet = completionsByHabit[habit.id]?.map { it.dateIso }?.toSet() ?: emptySet()
        val doneToday = dateSet.contains(todayIso)
        val streak = DateTimeUtils.calculateHabitStreak(habit, dateSet)
        HabitWithStats(habit = habit, isDoneToday = doneToday, streakDays = streak)
      }

    val scheduledToday =
      habitsWithStats.filter { DateTimeUtils.isHabitScheduledOnDate(it.habit, cal) }
    val todayList = if (scheduledToday.isNotEmpty()) scheduledToday else habitsWithStats

    val doneCount = todayList.count { it.isDoneToday }
    val totalCount = todayList.size

    val (currentStreak, bestStreak) = DateTimeUtils.calculateOverallStreaks(habits, completions)
    val (bars, weeklyPct) = DateTimeUtils.calculateWeeklyBars(habits, completions)

    val upcomingHabit =
      todayList
        .filter { !it.isDoneToday }
        .sortedBy { it.habit.reminderHour * 60 + it.habit.reminderMinute }
        .firstOrNull { it.habit.reminderHour * 60 + it.habit.reminderMinute >= nowMinutes }
        ?: todayList.firstOrNull { !it.isDoneToday }

    val nextTime =
      upcomingHabit?.let {
        DateTimeUtils.formatTime12h(it.habit.reminderHour, it.habit.reminderMinute)
      } ?: if (totalCount == 0) "No habits" else "All done"
    val nextTitle =
      upcomingHabit?.habit?.name ?: if (totalCount == 0) "Tap + to create" else "Today complete"

    return HabitBridgeUiState(
      userName = userName,
      headerDate = DateTimeUtils.formatHeaderDate(),
      greeting = DateTimeUtils.greetingForCurrentHour(userName),
      weekRangeOverview = DateTimeUtils.formatWeekRangeOverview(),
      habits = habitsWithStats,
      todayHabits = todayList,
      todayDoneCount = doneCount,
      todayTotalCount = totalCount,
      currentStreakDays = currentStreak,
      bestStreakDays = bestStreak,
      nextHabitTime = nextTime,
      nextHabitTitle = nextTitle,
      weeklyBars = bars,
      weeklyCompletionPct = weeklyPct,
      alarms = alarms,
      activeAlarmCount = alarms.count { it.enabled },
      isLoaded = true,
    )
  }

  fun selectTab(tab: NavTab) {
    _currentTab.value = tab
  }

  fun updateUserName(newName: String) {
    repository.setUserName(newName)
    _userName.value = repository.getUserName()
  }

  fun clearSnackbar() {
    _snackbarMessage.value = null
  }

  fun openNewHabitEditor() {
    _habitEditor.value = HabitEditorState()
  }

  fun openEditHabitEditor(habit: HabitEntity) {
    _habitEditor.value =
      HabitEditorState(
        id = habit.id,
        name = habit.name,
        iconKey = habit.iconKey,
        category = habit.category,
        repeatDaysMask = habit.repeatDaysMask,
        reminderHour = habit.reminderHour,
        reminderMinute = habit.reminderMinute,
        alarmEnabled = habit.alarmEnabled,
        timerMinutes = habit.timerMinutes,
        bestStreak = habit.bestStreak,
      )
  }

  fun closeHabitEditor() {
    _habitEditor.value = null
  }

  fun updateHabitEditor(transform: (HabitEditorState) -> HabitEditorState) {
    _habitEditor.update { current -> current?.let(transform) }
  }

  fun saveHabitFromEditor() {
    val editor = _habitEditor.value ?: return
    val cleanName = editor.name.trim()
    if (cleanName.isEmpty()) {
      _snackbarMessage.value = "Enter a habit name"
      return
    }
    if (editor.alarmEnabled) {
      maybePromptNotificationPermission()
    }
    viewModelScope.launch {
      val mask =
        if (editor.repeatDaysMask == 0) DateTimeUtils.ALL_DAYS_MASK else editor.repeatDaysMask
      val entity =
        HabitEntity(
          id = editor.id,
          name = cleanName,
          iconKey = editor.iconKey,
          category = editor.category,
          repeatDaysMask = mask,
          reminderHour = editor.reminderHour,
          reminderMinute = editor.reminderMinute,
          alarmEnabled = editor.alarmEnabled,
          timerMinutes = editor.timerMinutes,
          bestStreak = editor.bestStreak,
        )
      repository.saveHabit(entity)
      _habitEditor.value = null
      _snackbarMessage.value = if (editor.id == 0L) "Habit added" else "Habit updated"
    }
  }

  fun deleteHabitFromEditor() {
    val editor = _habitEditor.value ?: return
    if (editor.id == 0L) {
      _habitEditor.value = null
      return
    }
    viewModelScope.launch {
      repository.deleteHabit(editor.id)
      if (_timerState.value.linkedHabitId == editor.id) {
        _timerState.update { it.copy(linkedHabitId = null) }
      }
      _habitEditor.value = null
      _snackbarMessage.value = "Habit deleted"
    }
  }

  fun toggleHabitDoneToday(item: HabitWithStats) {
    viewModelScope.launch {
      val todayIso = DateTimeUtils.todayIso()
      repository.toggleHabitCompletion(item.habit, todayIso, item.isDoneToday)
      if (!item.isDoneToday) {
        soundEngine.playCheckOffTap()
        repository.updateHabitBestStreakIfNeeded(item.habit, item.streakDays + 1)
      }
    }
  }

  fun markHabitDoneFromTimer(habitId: Long) {
    val item = uiState.value.habits.firstOrNull { it.habit.id == habitId } ?: return
    if (!item.isDoneToday) {
      toggleHabitDoneToday(item)
      _snackbarMessage.value = "${item.habit.name} marked done!"
    }
  }

  // --- Focus Timer ---

  fun selectTimerPreset(minutes: Int) {
    timerJob?.cancel()
    val secs = minutes * 60
    _timerState.update {
      it.copy(
        selectedPresetMinutes = minutes,
        totalSeconds = secs,
        remainingSeconds = secs,
        status = TimerStatus.READY,
      )
    }
  }

  fun linkTimerToHabit(habit: HabitEntity?) {
    if (habit == null) {
      _timerState.update { it.copy(linkedHabitId = null) }
    } else {
      val shouldResetDuration = _timerState.value.status == TimerStatus.READY
      _timerState.update { current ->
        if (shouldResetDuration) {
          val secs = habit.timerMinutes * 60
          current.copy(
            linkedHabitId = habit.id,
            selectedPresetMinutes = habit.timerMinutes,
            totalSeconds = secs,
            remainingSeconds = secs,
          )
        } else {
          current.copy(linkedHabitId = habit.id)
        }
      }
    }
  }

  fun startOrPauseTimer() {
    val current = _timerState.value
    when (current.status) {
      TimerStatus.RUNNING -> {
        timerJob?.cancel()
        _timerState.update { it.copy(status = TimerStatus.PAUSED) }
      }
      TimerStatus.READY,
      TimerStatus.PAUSED -> {
        maybePromptNotificationPermission()
        _timerState.update { it.copy(status = TimerStatus.RUNNING) }
        launchTimerCountdown()
      }
      TimerStatus.COMPLETED -> {
        resetTimer()
        _timerState.update { it.copy(status = TimerStatus.RUNNING) }
        launchTimerCountdown()
      }
    }
  }

  fun resetTimer() {
    timerJob?.cancel()
    _timerState.update {
      it.copy(
        remainingSeconds = it.selectedPresetMinutes * 60,
        totalSeconds = it.selectedPresetMinutes * 60,
        status = TimerStatus.READY,
      )
    }
  }

  private fun launchTimerCountdown() {
    timerJob?.cancel()
    timerJob =
      viewModelScope.launch {
        while (isActive) {
          delay(1000L)
          val current = _timerState.value
          if (current.status != TimerStatus.RUNNING) break
          if (current.remainingSeconds <= 1) {
            _timerState.update {
              it.copy(remainingSeconds = 0, status = TimerStatus.COMPLETED)
            }
            onTimerCompleted()
            break
          } else {
            _timerState.update { it.copy(remainingSeconds = it.remainingSeconds - 1) }
          }
        }
      }
  }

  private fun onTimerCompleted() {
    soundEngine.playTimerCompleteChime()
    val linkedHabit =
      _timerState.value.linkedHabitId?.let { id ->
        uiState.value.habits.firstOrNull { it.habit.id == id }?.habit
      }
    val msg =
      if (linkedHabit != null) {
        "Finished ${linkedHabit.name} (${_timerState.value.selectedPresetMinutes} min)."
      } else {
        "Your ${_timerState.value.selectedPresetMinutes}-minute focus block is complete."
      }
    notificationHelper.showReminderNotification(
      id = 2001,
      title = "Focus Session Complete",
      message = msg,
    )
  }

  // --- Alarms ---

  fun openNewAlarmEditor() {
    _alarmEditor.value = AlarmEditorState()
  }

  fun openEditAlarmEditor(alarm: AlarmEntity) {
    _alarmEditor.value =
      AlarmEditorState(
        id = alarm.id,
        label = alarm.label,
        iconKey = alarm.iconKey,
        hour = alarm.hour,
        minute = alarm.minute,
        repeatDaysMask = alarm.repeatDaysMask,
        enabled = alarm.enabled,
        linkedHabitId = alarm.linkedHabitId,
      )
  }

  fun closeAlarmEditor() {
    _alarmEditor.value = null
  }

  fun updateAlarmEditor(transform: (AlarmEditorState) -> AlarmEditorState) {
    _alarmEditor.update { current -> current?.let(transform) }
  }

  fun saveAlarmFromEditor() {
    val editor = _alarmEditor.value ?: return
    val cleanLabel = editor.label.trim().ifEmpty { "Habit Reminder" }
    if (editor.enabled) {
      maybePromptNotificationPermission()
    }
    viewModelScope.launch {
      val mask =
        if (editor.repeatDaysMask == 0) DateTimeUtils.ALL_DAYS_MASK else editor.repeatDaysMask
      repository.saveAlarm(
        AlarmEntity(
          id = editor.id,
          label = cleanLabel,
          iconKey = editor.iconKey,
          hour = editor.hour,
          minute = editor.minute,
          repeatDaysMask = mask,
          enabled = editor.enabled,
          linkedHabitId = editor.linkedHabitId,
        )
      )
      _alarmEditor.value = null
      _snackbarMessage.value = if (editor.id == 0L) "Alarm created" else "Alarm updated"
    }
  }

  fun deleteAlarmFromEditor() {
    val editor = _alarmEditor.value ?: return
    if (editor.id == 0L) {
      _alarmEditor.value = null
      return
    }
    viewModelScope.launch {
      repository.deleteAlarm(editor.id)
      _alarmEditor.value = null
      _snackbarMessage.value = "Alarm deleted"
    }
  }

  fun toggleAlarm(alarm: AlarmEntity, enabled: Boolean) {
    if (enabled) {
      maybePromptNotificationPermission()
    }
    viewModelScope.launch { repository.toggleAlarm(alarm, enabled) }
  }

  fun testRingAlarm(alarm: AlarmEntity) {
    _alarmEditor.value = null
    triggerAlarmRinging(
      RingingAlarmState(
        alarmId = alarm.id,
        label = alarm.label,
        iconKey = alarm.iconKey,
        timeFormatted = DateTimeUtils.formatTime12h(alarm.hour, alarm.minute),
        linkedHabitId = alarm.linkedHabitId,
      )
    )
  }

  fun snoozeRingingAlarm() {
    val current = _ringingAlarm.value ?: return
    soundEngine.stopAlarmRingLoop()
    _ringingAlarm.value = null
    val snoozeAt = System.currentTimeMillis() + 5 * 60 * 1000L
    snoozePending = snoozeAt to current
    _snackbarMessage.value = "Snoozed for 5 minutes"
  }

  fun dismissRingingAlarm() {
    soundEngine.stopAlarmRingLoop()
    _ringingAlarm.value = null
  }

  private fun triggerAlarmRinging(state: RingingAlarmState) {
    _ringingAlarm.value = state
    soundEngine.startAlarmRingLoop()
    notificationHelper.showReminderNotification(
      id = 3000 + state.alarmId.toInt(),
      title = "Habit Bridge Alarm",
      message = "${state.label} · ${state.timeFormatted}",
    )
  }

  private fun startAlarmMonitor() {
    viewModelScope.launch {
      while (isActive) {
        delay(1000L)
        if (_ringingAlarm.value != null) continue

        // Check snooze queue first
        val pending = snoozePending
        if (pending != null && System.currentTimeMillis() >= pending.first) {
          snoozePending = null
          triggerAlarmRinging(pending.second)
          continue
        }

        val cal = Calendar.getInstance()
        val hour = cal.get(Calendar.HOUR_OF_DAY)
        val minute = cal.get(Calendar.MINUTE)
        val todayIso = DateTimeUtils.calendarToIso(cal)

        val alarms = uiState.value.alarms
        for (alarm in alarms) {
          if (!alarm.enabled) continue
          if (alarm.hour == hour && alarm.minute == minute &&
            DateTimeUtils.isAlarmScheduledToday(alarm.repeatDaysMask, cal)
          ) {
            val key = "$todayIso-${alarm.id}-$hour-$minute"
            if (!triggeredMinuteKeys.contains(key)) {
              triggeredMinuteKeys.add(key)
              triggerAlarmRinging(
                RingingAlarmState(
                  alarmId = alarm.id,
                  label = alarm.label,
                  iconKey = alarm.iconKey,
                  timeFormatted = DateTimeUtils.formatTime12h(alarm.hour, alarm.minute),
                  linkedHabitId = alarm.linkedHabitId,
                )
              )
              break
            }
          }
        }
      }
    }
  }

  private fun maybePromptNotificationPermission() {
    if (!notificationHelper.hasNotificationPermission() &&
      !repository.hasPromptedNotificationPermission()
    ) {
      repository.markPromptedNotificationPermission()
      _requestPermissionTrigger.update { it + 1 }
    }
  }

  override fun onCleared() {
    super.onCleared()
    timerJob?.cancel()
    soundEngine.stopAlarmRingLoop()
  }
}
