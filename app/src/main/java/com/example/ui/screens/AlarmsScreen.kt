package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Alarm
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Snooze
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.AlarmEntity
import com.example.ui.AlarmEditorState
import com.example.ui.HabitBridgeUiState
import com.example.ui.RingingAlarmState
import com.example.ui.components.DaySelectorRow
import com.example.ui.components.HabitTimePickerDialog
import com.example.ui.components.HabitToggleSwitch
import com.example.ui.components.HabitTopHeader
import com.example.ui.components.habitIconForKey
import com.example.ui.theme.BridgeCharcoal
import com.example.ui.theme.ClearWhite
import com.example.ui.theme.OnSurfaceVariantGray
import com.example.ui.theme.OutlineVariantGray
import com.example.ui.theme.PrimaryContainerRed
import com.example.ui.theme.RouteBlack
import com.example.ui.theme.SurfaceContainerLow
import com.example.ui.theme.SwiftRed
import com.example.util.DateTimeUtils

@Composable
fun AlarmsScreen(
  uiState: HabitBridgeUiState,
  alarmEditor: AlarmEditorState?,
  onAddAlarmClick: () -> Unit,
  onEditAlarmClick: (AlarmEntity) -> Unit,
  onToggleAlarm: (AlarmEntity, Boolean) -> Unit,
  onUpdateAlarmEditor: ((AlarmEditorState) -> AlarmEditorState) -> Unit,
  onSaveAlarmEditor: () -> Unit,
  onDeleteAlarmEditor: () -> Unit,
  onCloseAlarmEditor: () -> Unit,
  onTestRingAlarm: (AlarmEntity) -> Unit,
  modifier: Modifier = Modifier,
) {
  Box(modifier = modifier.fillMaxSize().background(RouteBlack), contentAlignment = Alignment.TopCenter) {
    Column(modifier = Modifier.widthIn(max = 600.dp).fillMaxSize()) {
      HabitTopHeader(
        onAddClick = onAddAlarmClick,
        addContentDescription = "Add alarm",
      )

      LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 4.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        item {
          Text(
            text = stringResource(R.string.alarms_title),
            style = MaterialTheme.typography.headlineLarge,
            color = ClearWhite,
          )
          Spacer(modifier = Modifier.height(4.dp))
          val count = uiState.activeAlarmCount
          Text(
            text = "$count active reminder${if (count == 1) "" else "s"}",
            style = MaterialTheme.typography.bodyMedium,
            color = OnSurfaceVariantGray,
          )
          Spacer(modifier = Modifier.height(6.dp))
        }

        if (uiState.alarms.isEmpty()) {
          item {
            Column(
              modifier =
                Modifier.fillMaxWidth()
                  .clip(RoundedCornerShape(24.dp))
                  .background(BridgeCharcoal)
                  .padding(24.dp),
              horizontalAlignment = Alignment.CenterHorizontally,
            ) {
              Icon(
                imageVector = Icons.Filled.Alarm,
                contentDescription = null,
                tint = SwiftRed,
                modifier = Modifier.size(36.dp),
              )
              Spacer(modifier = Modifier.height(10.dp))
              Text(
                text = "No alarms set",
                style = MaterialTheme.typography.titleMedium,
                color = ClearWhite,
              )
              Spacer(modifier = Modifier.height(6.dp))
              Text(
                text = "Tap + to schedule a daily reminder alarm.",
                style = MaterialTheme.typography.bodyMedium,
                color = OnSurfaceVariantGray,
              )
            }
          }
        } else {
          items(uiState.alarms, key = { it.id }) { alarm ->
            AlarmRowCard(
              alarm = alarm,
              onToggle = { checked -> onToggleAlarm(alarm, checked) },
              onClick = { onEditAlarmClick(alarm) },
            )
          }
        }
      }
    }
  }

  if (alarmEditor != null) {
    AlarmEditorDialog(
      editor = alarmEditor,
      onUpdate = onUpdateAlarmEditor,
      onSave = onSaveAlarmEditor,
      onDelete = onDeleteAlarmEditor,
      onDismiss = onCloseAlarmEditor,
      onTestRing = {
        onTestRingAlarm(
          AlarmEntity(
            id = alarmEditor.id,
            label = alarmEditor.label.ifBlank { "Habit Reminder" },
            iconKey = alarmEditor.iconKey,
            hour = alarmEditor.hour,
            minute = alarmEditor.minute,
            repeatDaysMask = alarmEditor.repeatDaysMask,
            enabled = true,
            linkedHabitId = alarmEditor.linkedHabitId,
          )
        )
      },
    )
  }
}

@Composable
private fun AlarmRowCard(
  alarm: AlarmEntity,
  onToggle: (Boolean) -> Unit,
  onClick: () -> Unit,
) {
  Row(
    modifier =
      Modifier.fillMaxWidth()
        .clip(RoundedCornerShape(24.dp))
        .background(BridgeCharcoal)
        .clickable(onClick = onClick)
        .padding(horizontal = 20.dp, vertical = 18.dp)
        .testTag("alarm_card_${alarm.id}"),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.SpaceBetween,
  ) {
    Column(modifier = Modifier.weight(1f)) {
      Text(
        text = DateTimeUtils.formatTime12h(alarm.hour, alarm.minute),
        style = MaterialTheme.typography.headlineMedium,
        color = if (alarm.enabled) ClearWhite else OnSurfaceVariantGray,
        fontSize = 24.sp,
      )
      Spacer(modifier = Modifier.height(6.dp))
      Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
          imageVector = habitIconForKey(alarm.iconKey),
          contentDescription = null,
          tint = OnSurfaceVariantGray,
          modifier = Modifier.size(15.dp),
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
          text = "${alarm.label} · ${DateTimeUtils.formatRepeatSummary(alarm.repeatDaysMask)}",
          style = MaterialTheme.typography.bodyMedium,
          color = OnSurfaceVariantGray,
          fontSize = 13.sp,
          maxLines = 2,
          overflow = TextOverflow.Ellipsis,
        )
      }
    }

    Spacer(modifier = Modifier.width(12.dp))

    HabitToggleSwitch(
      checked = alarm.enabled,
      onCheckedChange = onToggle,
      modifier = Modifier.testTag("alarm_toggle_${alarm.id}"),
    )
  }
}

@Composable
private fun AlarmEditorDialog(
  editor: AlarmEditorState,
  onUpdate: ((AlarmEditorState) -> AlarmEditorState) -> Unit,
  onSave: () -> Unit,
  onDelete: () -> Unit,
  onDismiss: () -> Unit,
  onTestRing: () -> Unit,
) {
  var showTimePicker by remember { mutableStateOf(false) }

  AlertDialog(
    onDismissRequest = onDismiss,
    containerColor = SurfaceContainerLow,
    title = {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = if (editor.id == 0L) "New Alarm" else "Edit Alarm",
          style = MaterialTheme.typography.titleLarge,
          color = ClearWhite,
        )
        TextButton(onClick = onTestRing) {
          Text("Test Ring", color = SwiftRed, fontWeight = FontWeight.Bold)
        }
      }
    },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        OutlinedTextField(
          value = editor.label,
          onValueChange = { value -> onUpdate { it.copy(label = value) } },
          label = { Text("Label", color = OnSurfaceVariantGray) },
          placeholder = { Text("e.g. Evening Stretch", color = OnSurfaceVariantGray) },
          singleLine = true,
          shape = RoundedCornerShape(14.dp),
          colors =
            OutlinedTextFieldDefaults.colors(
              focusedTextColor = ClearWhite,
              unfocusedTextColor = ClearWhite,
              focusedContainerColor = BridgeCharcoal,
              unfocusedContainerColor = BridgeCharcoal,
              focusedBorderColor = SwiftRed,
              unfocusedBorderColor = OutlineVariantGray,
            ),
          modifier = Modifier.fillMaxWidth(),
        )

        Row(
          modifier =
            Modifier.fillMaxWidth()
              .clip(RoundedCornerShape(14.dp))
              .background(BridgeCharcoal)
              .border(1.dp, OutlineVariantGray, RoundedCornerShape(14.dp))
              .clickable { showTimePicker = true }
              .padding(horizontal = 14.dp, vertical = 14.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Icon(
            imageVector = Icons.Outlined.Schedule,
            contentDescription = "Alarm time",
            tint = OnSurfaceVariantGray,
            modifier = Modifier.size(20.dp),
          )
          Spacer(modifier = Modifier.width(10.dp))
          Text(
            text = DateTimeUtils.formatTime12h(editor.hour, editor.minute),
            style = MaterialTheme.typography.titleMedium,
            color = ClearWhite,
          )
        }

        Text(
          text = "Repeat days",
          style = MaterialTheme.typography.labelLarge,
          color = ClearWhite,
        )
        DaySelectorRow(
          mask = editor.repeatDaysMask,
          onMaskChange = { mask -> onUpdate { it.copy(repeatDaysMask = mask) } },
        )
      }
    },
    confirmButton = {
      Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        if (editor.id != 0L) {
          TextButton(onClick = onDelete) {
            Text("Delete", color = SwiftRed, fontWeight = FontWeight.SemiBold)
          }
        }
        TextButton(onClick = onDismiss) {
          Text("Cancel", color = OnSurfaceVariantGray)
        }
        Button(
          onClick = onSave,
          shape = CircleShape,
          colors = ButtonDefaults.buttonColors(containerColor = SwiftRed, contentColor = ClearWhite),
        ) {
          Text("Save", fontWeight = FontWeight.Bold)
        }
      }
    },
  )

  if (showTimePicker) {
    HabitTimePickerDialog(
      initialHour = editor.hour,
      initialMinute = editor.minute,
      onDismiss = { showTimePicker = false },
      onConfirm = { h, m ->
        onUpdate { it.copy(hour = h, minute = m) }
        showTimePicker = false
      },
    )
  }
}

@Composable
fun AlarmRingingOverlay(
  ringing: RingingAlarmState,
  onSnooze: () -> Unit,
  onDismiss: () -> Unit,
  modifier: Modifier = Modifier,
) {
  BackHandler(onBack = onDismiss)

  val infiniteTransition = rememberInfiniteTransition(label = "alarmPulse")
  val pulseScale by
    infiniteTransition.animateFloat(
      initialValue = 0.92f,
      targetValue = 1.15f,
      animationSpec =
        infiniteRepeatable(
          animation = tween(750),
          repeatMode = RepeatMode.Reverse,
        ),
      label = "pulseScale",
    )

  Box(
    modifier =
      modifier
        .fillMaxSize()
        .background(RouteBlack)
        .windowInsetsPadding(WindowInsets.safeDrawing)
        .padding(horizontal = 24.dp, vertical = 32.dp),
    contentAlignment = Alignment.Center,
  ) {
    Column(
      modifier = Modifier.widthIn(max = 520.dp).fillMaxSize(),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.SpaceBetween,
    ) {
      Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Spacer(modifier = Modifier.height(16.dp))
        Text(
          text = "HABIT REMINDER",
          style = MaterialTheme.typography.labelLarge,
          color = SwiftRed,
          letterSpacing = 1.6.sp,
          fontWeight = FontWeight.Bold,
        )
      }

      Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(contentAlignment = Alignment.Center) {
          Box(
            modifier =
              Modifier.size(168.dp)
                .scale(pulseScale)
                .clip(CircleShape)
                .background(PrimaryContainerRed)
          )
          Box(
            modifier = Modifier.size(116.dp).clip(CircleShape).background(SwiftRed),
            contentAlignment = Alignment.Center,
          ) {
            Icon(
              imageVector = Icons.Filled.NotificationsActive,
              contentDescription = "Ringing alarm",
              tint = ClearWhite,
              modifier = Modifier.size(52.dp),
            )
          }
        }

        Spacer(modifier = Modifier.height(36.dp))

        Text(
          text = ringing.timeFormatted,
          style = MaterialTheme.typography.displayLarge,
          color = ClearWhite,
          fontSize = 46.sp,
        )

        Spacer(modifier = Modifier.height(10.dp))

        Text(
          text = ringing.label,
          style = MaterialTheme.typography.headlineMedium,
          color = OnSurfaceVariantGray,
          textAlign = TextAlign.Center,
        )
      }

      Row(
        modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
      ) {
        Button(
          onClick = onSnooze,
          shape = CircleShape,
          colors =
            ButtonDefaults.buttonColors(
              containerColor = BridgeCharcoal,
              contentColor = ClearWhite,
            ),
          modifier = Modifier.weight(1f).height(58.dp).testTag("alarm_snooze_button"),
        ) {
          Icon(
            imageVector = Icons.Filled.Snooze,
            contentDescription = null,
            modifier = Modifier.size(20.dp),
          )
          Spacer(modifier = Modifier.width(8.dp))
          Text("Snooze 5m", fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
        }

        Button(
          onClick = onDismiss,
          shape = CircleShape,
          colors =
            ButtonDefaults.buttonColors(
              containerColor = SwiftRed,
              contentColor = ClearWhite,
            ),
          modifier = Modifier.weight(1f).height(58.dp).testTag("alarm_dismiss_button"),
        ) {
          Text("Dismiss", fontWeight = FontWeight.Bold, fontSize = 15.sp)
        }
      }
    }
  }
}
