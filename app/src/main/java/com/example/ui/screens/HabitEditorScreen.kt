package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.NotificationsActive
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
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.HabitEditorState
import com.example.ui.components.DaySelectorRow
import com.example.ui.components.HabitIconOptions
import com.example.ui.components.HabitTimePickerDialog
import com.example.ui.components.HabitToggleSwitch
import com.example.ui.theme.BridgeCharcoal
import com.example.ui.theme.ClearWhite
import com.example.ui.theme.OnSurfaceVariantGray
import com.example.ui.theme.OutlineVariantGray
import com.example.ui.theme.RouteBlack
import com.example.ui.theme.SurfaceContainerLow
import com.example.ui.theme.SwiftRed
import com.example.util.DateTimeUtils

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HabitEditorScreen(
  editor: HabitEditorState,
  onUpdate: ((HabitEditorState) -> HabitEditorState) -> Unit,
  onSave: () -> Unit,
  onDelete: () -> Unit,
  onBack: () -> Unit,
  modifier: Modifier = Modifier,
) {
  BackHandler(onBack = onBack)

  var showTimePicker by remember { mutableStateOf(false) }
  var showDeleteConfirm by remember { mutableStateOf(false) }

  val categories = listOf("Exercise", "Reading", "Learning", "Wellness", "Custom")
  val timerDurations = listOf(15, 25, 45, 60)

  Box(
    modifier =
      modifier
        .fillMaxSize()
        .background(RouteBlack)
        .windowInsetsPadding(WindowInsets.statusBars)
        .windowInsetsPadding(WindowInsets.navigationBars),
    contentAlignment = Alignment.TopCenter,
  ) {
    Column(
      modifier =
        Modifier.widthIn(max = 600.dp)
          .fillMaxSize()
          .verticalScroll(rememberScrollState())
          .padding(horizontal = 20.dp, vertical = 14.dp)
    ) {
      // Top navigation row
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Box(
          modifier =
            Modifier.size(48.dp)
              .clip(CircleShape)
              .clickable(onClick = onBack)
              .testTag("editor_back_button"),
          contentAlignment = Alignment.Center,
        ) {
          Box(
            modifier = Modifier.size(40.dp).clip(CircleShape).background(BridgeCharcoal),
            contentAlignment = Alignment.Center,
          ) {
            Icon(
              imageVector = Icons.AutoMirrored.Filled.ArrowBack,
              contentDescription = stringResource(R.string.cd_back),
              tint = ClearWhite,
              modifier = Modifier.size(20.dp),
            )
          }
        }

        Text(
          text =
            if (editor.id == 0L) stringResource(R.string.new_habit)
            else stringResource(R.string.edit_habit),
          style = MaterialTheme.typography.titleLarge,
          color = ClearWhite,
          fontWeight = FontWeight.Bold,
        )

        if (editor.id != 0L) {
          Box(
            modifier =
              Modifier.size(48.dp)
                .clip(CircleShape)
                .clickable { showDeleteConfirm = true }
                .testTag("editor_delete_button"),
            contentAlignment = Alignment.Center,
          ) {
            Box(
              modifier = Modifier.size(40.dp).clip(CircleShape).background(BridgeCharcoal),
              contentAlignment = Alignment.Center,
            ) {
              Icon(
                imageVector = Icons.Outlined.Delete,
                contentDescription = "Delete habit",
                tint = SwiftRed,
                modifier = Modifier.size(20.dp),
              )
            }
          }
        } else {
          Spacer(modifier = Modifier.size(48.dp))
        }
      }

      Spacer(modifier = Modifier.height(22.dp))

      // Habit name input
      Text(
        text = "Habit name",
        style = MaterialTheme.typography.labelLarge,
        color = ClearWhite,
        fontSize = 13.sp,
      )
      Spacer(modifier = Modifier.height(8.dp))
      OutlinedTextField(
        value = editor.name,
        onValueChange = { value -> onUpdate { it.copy(name = value) } },
        placeholder = { Text("e.g. Morning Run", color = OnSurfaceVariantGray) },
        singleLine = true,
        shape = RoundedCornerShape(16.dp),
        colors =
          OutlinedTextFieldDefaults.colors(
            focusedTextColor = ClearWhite,
            unfocusedTextColor = ClearWhite,
            focusedContainerColor = BridgeCharcoal,
            unfocusedContainerColor = BridgeCharcoal,
            focusedBorderColor = SwiftRed,
            unfocusedBorderColor = OutlineVariantGray,
            cursorColor = SwiftRed,
          ),
        modifier = Modifier.fillMaxWidth().testTag("habit_name_input"),
      )

      Spacer(modifier = Modifier.height(20.dp))

      // Icon selector
      Text(
        text = "Icon",
        style = MaterialTheme.typography.labelLarge,
        color = ClearWhite,
        fontSize = 13.sp,
      )
      Spacer(modifier = Modifier.height(10.dp))
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        HabitIconOptions.forEach { option ->
          val selected = editor.iconKey == option.key
          val bg by
            animateColorAsState(
              targetValue = if (selected) SwiftRed else BridgeCharcoal,
              animationSpec = tween(120),
              label = "iconOptionBg",
            )
          Box(
            modifier =
              Modifier.size(48.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(bg)
                .border(
                  width = 1.dp,
                  color = if (selected) SwiftRed else OutlineVariantGray,
                  shape = RoundedCornerShape(14.dp),
                )
                .clickable { onUpdate { it.copy(iconKey = option.key) } }
                .testTag("icon_option_${option.key}"),
            contentAlignment = Alignment.Center,
          ) {
            Icon(
              imageVector = option.icon,
              contentDescription = option.label,
              tint = if (selected) ClearWhite else OnSurfaceVariantGray,
              modifier = Modifier.size(22.dp),
            )
          }
        }
      }

      Spacer(modifier = Modifier.height(20.dp))

      // Category chips
      Text(
        text = "Category",
        style = MaterialTheme.typography.labelLarge,
        color = ClearWhite,
        fontSize = 13.sp,
      )
      Spacer(modifier = Modifier.height(10.dp))
      FlowRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        categories.forEach { cat ->
          val selected = editor.category == cat
          val bg by
            animateColorAsState(
              targetValue = if (selected) SwiftRed else BridgeCharcoal,
              animationSpec = tween(120),
              label = "catBg",
            )
          Box(
            modifier =
              Modifier.clip(CircleShape)
                .background(bg)
                .border(
                  width = 1.dp,
                  color = if (selected) SwiftRed else OutlineVariantGray,
                  shape = CircleShape,
                )
                .clickable { onUpdate { it.copy(category = cat) } }
                .padding(horizontal = 18.dp, vertical = 10.dp)
                .testTag("category_chip_$cat"),
            contentAlignment = Alignment.Center,
          ) {
            Text(
              text = cat,
              style = MaterialTheme.typography.labelLarge,
              color = if (selected) ClearWhite else OnSurfaceVariantGray,
            )
          }
        }
      }

      Spacer(modifier = Modifier.height(20.dp))

      // Repeat days
      Text(
        text = "Repeat days",
        style = MaterialTheme.typography.labelLarge,
        color = ClearWhite,
        fontSize = 13.sp,
      )
      Spacer(modifier = Modifier.height(10.dp))
      DaySelectorRow(
        mask = editor.repeatDaysMask,
        onMaskChange = { newMask -> onUpdate { it.copy(repeatDaysMask = newMask) } },
      )

      Spacer(modifier = Modifier.height(20.dp))

      // Reminder time
      Text(
        text = "Reminder time",
        style = MaterialTheme.typography.labelLarge,
        color = ClearWhite,
        fontSize = 13.sp,
      )
      Spacer(modifier = Modifier.height(10.dp))
      Row(
        modifier =
          Modifier.fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(BridgeCharcoal)
            .border(1.dp, OutlineVariantGray, RoundedCornerShape(16.dp))
            .clickable { showTimePicker = true }
            .padding(horizontal = 16.dp, vertical = 16.dp)
            .testTag("reminder_time_row"),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Icon(
          imageVector = Icons.Outlined.Schedule,
          contentDescription = "Reminder time",
          tint = OnSurfaceVariantGray,
          modifier = Modifier.size(20.dp),
        )
        Spacer(modifier = Modifier.width(12.dp))
        Text(
          text = DateTimeUtils.formatTime12h(editor.reminderHour, editor.reminderMinute),
          style = MaterialTheme.typography.bodyLarge,
          color = ClearWhite,
        )
      }

      Spacer(modifier = Modifier.height(16.dp))

      // Alarm reminder toggle card
      Row(
        modifier =
          Modifier.fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(BridgeCharcoal)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Icon(
            imageVector = Icons.Outlined.NotificationsActive,
            contentDescription = null,
            tint = ClearWhite,
            modifier = Modifier.size(22.dp),
          )
          Spacer(modifier = Modifier.width(12.dp))
          Text(
            text = "Alarm reminder",
            style = MaterialTheme.typography.titleMedium,
            color = ClearWhite,
          )
        }
        HabitToggleSwitch(
          checked = editor.alarmEnabled,
          onCheckedChange = { enabled -> onUpdate { it.copy(alarmEnabled = enabled) } },
          modifier = Modifier.testTag("alarm_reminder_toggle"),
        )
      }

      Spacer(modifier = Modifier.height(20.dp))

      // Timer duration
      Text(
        text = "Timer duration",
        style = MaterialTheme.typography.labelLarge,
        color = ClearWhite,
        fontSize = 13.sp,
      )
      Spacer(modifier = Modifier.height(10.dp))
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        timerDurations.forEach { mins ->
          val selected = editor.timerMinutes == mins
          val bg by
            animateColorAsState(
              targetValue = if (selected) SwiftRed else BridgeCharcoal,
              animationSpec = tween(120),
              label = "durBg",
            )
          Box(
            modifier =
              Modifier.weight(1f)
                .clip(CircleShape)
                .background(bg)
                .border(
                  width = 1.dp,
                  color = if (selected) SwiftRed else OutlineVariantGray,
                  shape = CircleShape,
                )
                .clickable { onUpdate { it.copy(timerMinutes = mins) } }
                .padding(vertical = 11.dp)
                .testTag("timer_duration_$mins"),
            contentAlignment = Alignment.Center,
          ) {
            Text(
              text = "$mins min",
              style = MaterialTheme.typography.labelMedium,
              color = if (selected) ClearWhite else OnSurfaceVariantGray,
              fontWeight = FontWeight.SemiBold,
            )
          }
        }
      }

      Spacer(modifier = Modifier.height(26.dp))

      // Save CTA
      Button(
        onClick = onSave,
        shape = CircleShape,
        colors = ButtonDefaults.buttonColors(containerColor = SwiftRed, contentColor = ClearWhite),
        modifier = Modifier.fillMaxWidth().height(54.dp).testTag("save_habit_button"),
      ) {
        Text(
          text = stringResource(R.string.save_habit),
          style = MaterialTheme.typography.titleMedium,
          fontWeight = FontWeight.Bold,
        )
      }

      Spacer(modifier = Modifier.height(24.dp))
    }
  }

  if (showTimePicker) {
    HabitTimePickerDialog(
      initialHour = editor.reminderHour,
      initialMinute = editor.reminderMinute,
      onDismiss = { showTimePicker = false },
      onConfirm = { h, m ->
        onUpdate { it.copy(reminderHour = h, reminderMinute = m) }
        showTimePicker = false
      },
    )
  }

  if (showDeleteConfirm) {
    AlertDialog(
      onDismissRequest = { showDeleteConfirm = false },
      containerColor = SurfaceContainerLow,
      title = { Text("Delete Habit?", color = ClearWhite) },
      text = {
        Text(
          text = "This will remove \"${editor.name}\" and its linked streak history.",
          color = OnSurfaceVariantGray,
        )
      },
      confirmButton = {
        TextButton(
          onClick = {
            showDeleteConfirm = false
            onDelete()
          }
        ) {
          Text("Delete", color = SwiftRed, fontWeight = FontWeight.Bold)
        }
      },
      dismissButton = {
        TextButton(onClick = { showDeleteConfirm = false }) {
          Text("Cancel", color = OnSurfaceVariantGray)
        }
      },
    )
  }
}
