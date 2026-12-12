package com.example

import android.Manifest
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.HabitViewModel
import com.example.ui.NavTab
import com.example.ui.components.HabitBottomNavigationBar
import com.example.ui.screens.AlarmRingingOverlay
import com.example.ui.screens.AlarmsScreen
import com.example.ui.screens.HabitEditorScreen
import com.example.ui.screens.ProgressScreen
import com.example.ui.screens.TimerScreen
import com.example.ui.screens.TodayScreen
import com.example.ui.theme.BridgeCharcoal
import com.example.ui.theme.ClearWhite
import com.example.ui.theme.HabitBridgeTheme
import com.example.ui.theme.RouteBlack
import com.example.ui.theme.SwiftRed

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge(
      statusBarStyle = SystemBarStyle.dark(android.graphics.Color.BLACK),
      navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.BLACK),
    )
    setContent {
      HabitBridgeTheme {
        HabitBridgeApp()
      }
    }
  }
}

@Composable
fun HabitBridgeApp(viewModel: HabitViewModel = viewModel()) {
  val uiState by viewModel.uiState.collectAsStateWithLifecycle()
  val currentTab by viewModel.currentTab.collectAsStateWithLifecycle()
  val habitEditor by viewModel.habitEditor.collectAsStateWithLifecycle()
  val alarmEditor by viewModel.alarmEditor.collectAsStateWithLifecycle()
  val ringingAlarm by viewModel.ringingAlarm.collectAsStateWithLifecycle()
  val timerState by viewModel.timerState.collectAsStateWithLifecycle()
  val snackbarMessage by viewModel.snackbarMessage.collectAsStateWithLifecycle()
  val permissionTrigger by viewModel.requestPermissionTrigger.collectAsStateWithLifecycle()

  val snackbarHostState = remember { SnackbarHostState() }

  val notificationPermissionLauncher =
    rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { _ -> }

  LaunchedEffect(permissionTrigger) {
    if (permissionTrigger > 0 && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
      notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
    }
  }

  LaunchedEffect(snackbarMessage) {
    val msg = snackbarMessage
    if (msg != null) {
      snackbarHostState.showSnackbar(msg)
      viewModel.clearSnackbar()
    }
  }

  BackHandler(enabled = currentTab != NavTab.TODAY && habitEditor == null && ringingAlarm == null) {
    viewModel.selectTab(NavTab.TODAY)
  }

  Box(modifier = Modifier.fillMaxSize()) {
    when {
      ringingAlarm != null -> {
        AlarmRingingOverlay(
          ringing = ringingAlarm!!,
          onSnooze = viewModel::snoozeRingingAlarm,
          onDismiss = viewModel::dismissRingingAlarm,
        )
      }
      habitEditor != null -> {
        HabitEditorScreen(
          editor = habitEditor!!,
          onUpdate = viewModel::updateHabitEditor,
          onSave = viewModel::saveHabitFromEditor,
          onDelete = viewModel::deleteHabitFromEditor,
          onBack = viewModel::closeHabitEditor,
        )
      }
      else -> {
        Scaffold(
          containerColor = RouteBlack,
          contentWindowInsets = WindowInsets.statusBars,
          snackbarHost = {
            SnackbarHost(hostState = snackbarHostState) { data ->
              Snackbar(
                snackbarData = data,
                containerColor = BridgeCharcoal,
                contentColor = ClearWhite,
                actionColor = SwiftRed,
                shape = RoundedCornerShape(16.dp),
              )
            }
          },
          bottomBar = {
            HabitBottomNavigationBar(
              currentTab = currentTab,
              onSelectTab = viewModel::selectTab,
            )
          },
        ) { innerPadding ->
          Box(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
            when (currentTab) {
              NavTab.TODAY -> {
                TodayScreen(
                  uiState = uiState,
                  onAddHabitClick = viewModel::openNewHabitEditor,
                  onToggleHabitDone = viewModel::toggleHabitDoneToday,
                  onEditHabitClick = viewModel::openEditHabitEditor,
                  onUpdateUserName = viewModel::updateUserName,
                )
              }
              NavTab.TIMER -> {
                TimerScreen(
                  timerState = timerState,
                  habits = uiState.habits,
                  onAddHabitClick = viewModel::openNewHabitEditor,
                  onSelectPreset = viewModel::selectTimerPreset,
                  onStartOrPause = viewModel::startOrPauseTimer,
                  onReset = viewModel::resetTimer,
                  onLinkHabit = viewModel::linkTimerToHabit,
                  onMarkLinkedHabitDone = viewModel::markHabitDoneFromTimer,
                )
              }
              NavTab.ALARMS -> {
                AlarmsScreen(
                  uiState = uiState,
                  alarmEditor = alarmEditor,
                  onAddAlarmClick = viewModel::openNewAlarmEditor,
                  onEditAlarmClick = viewModel::openEditAlarmEditor,
                  onToggleAlarm = viewModel::toggleAlarm,
                  onUpdateAlarmEditor = viewModel::updateAlarmEditor,
                  onSaveAlarmEditor = viewModel::saveAlarmFromEditor,
                  onDeleteAlarmEditor = viewModel::deleteAlarmFromEditor,
                  onCloseAlarmEditor = viewModel::closeAlarmEditor,
                  onTestRingAlarm = viewModel::testRingAlarm,
                )
              }
              NavTab.PROGRESS -> {
                ProgressScreen(
                  uiState = uiState,
                  onAddHabitClick = viewModel::openNewHabitEditor,
                )
              }
            }
          }
        }
      }
    }
  }
}
