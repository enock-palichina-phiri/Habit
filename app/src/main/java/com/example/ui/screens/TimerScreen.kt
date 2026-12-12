package com.example.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.HabitEntity
import com.example.ui.FocusTimerState
import com.example.ui.HabitWithStats
import com.example.ui.TimerStatus
import com.example.ui.components.HabitTopHeader
import com.example.ui.components.habitIconForKey
import com.example.ui.theme.BridgeCharcoal
import com.example.ui.theme.ClearWhite
import com.example.ui.theme.InactiveTrackGray
import com.example.ui.theme.OnSurfaceVariantGray
import com.example.ui.theme.RouteBlack
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.SurfaceContainerLow
import com.example.ui.theme.SwiftRed
import com.example.util.DateTimeUtils

@Composable
fun TimerScreen(
  timerState: FocusTimerState,
  habits: List<HabitWithStats>,
  onAddHabitClick: () -> Unit,
  onSelectPreset: (Int) -> Unit,
  onStartOrPause: () -> Unit,
  onReset: () -> Unit,
  onLinkHabit: (HabitEntity?) -> Unit,
  onMarkLinkedHabitDone: (Long) -> Unit,
  modifier: Modifier = Modifier,
) {
  var showHabitPicker by remember { mutableStateOf(false) }

  val linkedHabitStats =
    timerState.linkedHabitId?.let { id -> habits.firstOrNull { it.habit.id == id } }
  val linkedHabit = linkedHabitStats?.habit

  val targetSweepFraction =
    when {
      timerState.totalSeconds <= 0 -> 1f
      timerState.status == TimerStatus.READY -> 1f
      else -> (timerState.remainingSeconds.toFloat() / timerState.totalSeconds.toFloat()).coerceIn(0f, 1f)
    }

  val animatedSweepFraction by
    animateFloatAsState(
      targetValue = targetSweepFraction,
      animationSpec = tween(220),
      label = "timerRingSweep",
    )

  val statusLabel =
    when (timerState.status) {
      TimerStatus.READY -> "Ready"
      TimerStatus.RUNNING -> "Focusing"
      TimerStatus.PAUSED -> "Paused"
      TimerStatus.COMPLETED -> "Complete!"
    }

  Box(modifier = modifier.fillMaxSize().background(RouteBlack), contentAlignment = Alignment.TopCenter) {
    Column(modifier = Modifier.widthIn(max = 600.dp).fillMaxSize()) {
      HabitTopHeader(onAddClick = onAddHabitClick)

      Column(
        modifier =
          Modifier.fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween,
      ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
          Text(
            text = stringResource(R.string.focus_timer),
            style = MaterialTheme.typography.headlineLarge,
            color = ClearWhite,
          )
          Spacer(modifier = Modifier.height(12.dp))

          // Linked habit pill
          Row(
            modifier =
              Modifier.clip(CircleShape)
                .background(BridgeCharcoal)
                .clickable { showHabitPicker = true }
                .padding(horizontal = 16.dp, vertical = 9.dp)
                .testTag("timer_link_habit_pill"),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Icon(
              imageVector =
                if (linkedHabit != null) habitIconForKey(linkedHabit.iconKey)
                else Icons.Filled.Bolt,
              contentDescription = null,
              tint = SwiftRed,
              modifier = Modifier.size(16.dp),
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
              text = linkedHabit?.name ?: "Link a habit",
              style = MaterialTheme.typography.labelLarge,
              color = ClearWhite,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }
        }

        // Countdown Ring
        Box(
          modifier = Modifier.padding(vertical = 24.dp).size(228.dp),
          contentAlignment = Alignment.Center,
        ) {
          Canvas(modifier = Modifier.fillMaxSize()) {
            val strokePx = 16.dp.toPx()
            val inset = strokePx / 2f
            val arcSize = Size(size.width - strokePx, size.height - strokePx)
            val topLeft = Offset(inset, inset)

            // Background track ring
            drawArc(
              color = InactiveTrackGray,
              startAngle = -90f,
              sweepAngle = 360f,
              useCenter = false,
              topLeft = topLeft,
              size = arcSize,
              style = Stroke(width = strokePx, cap = StrokeCap.Round),
            )

            // Active progress ring
            if (animatedSweepFraction > 0f) {
              drawArc(
                color = SwiftRed,
                startAngle = -90f,
                sweepAngle = 360f * animatedSweepFraction,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = strokePx, cap = StrokeCap.Round),
              )
            }
          }

          Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
              text = DateTimeUtils.formatCountdown(timerState.remainingSeconds),
              style = MaterialTheme.typography.displayLarge,
              color = ClearWhite,
              fontSize = 42.sp,
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
              text = statusLabel,
              style = MaterialTheme.typography.bodyMedium,
              color =
                if (timerState.status == TimerStatus.COMPLETED) SuccessGreen
                else OnSurfaceVariantGray,
            )
          }
        }

        Column(
          modifier = Modifier.fillMaxWidth().padding(bottom = 18.dp),
          horizontalAlignment = Alignment.CenterHorizontally,
        ) {
          if (timerState.status == TimerStatus.COMPLETED &&
            linkedHabitStats != null &&
            !linkedHabitStats.isDoneToday
          ) {
            Button(
              onClick = { onMarkLinkedHabitDone(linkedHabitStats.habit.id) },
              shape = CircleShape,
              colors =
                ButtonDefaults.buttonColors(
                  containerColor = BridgeCharcoal,
                  contentColor = ClearWhite,
                ),
              modifier = Modifier.padding(bottom = 14.dp).height(48.dp),
            ) {
              Icon(
                imageVector = Icons.Filled.Check,
                contentDescription = null,
                tint = SuccessGreen,
                modifier = Modifier.size(18.dp),
              )
              Spacer(modifier = Modifier.width(8.dp))
              Text(
                text = "Mark ${linkedHabitStats.habit.name} Done",
                fontWeight = FontWeight.SemiBold,
              )
            }
          }

          // Presets Row (15 min, 25 min, 45 min)
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally),
          ) {
            listOf(15, 25, 45).forEach { presetMins ->
              val selected = timerState.selectedPresetMinutes == presetMins
              val pillBg by
                animateColorAsState(
                  targetValue = if (selected) SwiftRed else BridgeCharcoal,
                  animationSpec = tween(120),
                  label = "presetBg",
                )
              Box(
                modifier =
                  Modifier.weight(1f)
                    .height(44.dp)
                    .clip(CircleShape)
                    .background(pillBg)
                    .clickable { onSelectPreset(presetMins) }
                    .testTag("timer_preset_$presetMins"),
                contentAlignment = Alignment.Center,
              ) {
                Text(
                  text = "$presetMins min",
                  style = MaterialTheme.typography.labelLarge,
                  color = if (selected) ClearWhite else OnSurfaceVariantGray,
                  fontWeight = FontWeight.SemiBold,
                )
              }
            }
          }

          Spacer(modifier = Modifier.height(16.dp))

          // Start / Pause & Reset row
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            val primaryLabel =
              when (timerState.status) {
                TimerStatus.RUNNING -> "Pause"
                TimerStatus.PAUSED -> "Resume"
                TimerStatus.READY,
                TimerStatus.COMPLETED -> "Start"
              }
            val primaryIcon =
              if (timerState.status == TimerStatus.RUNNING) Icons.Filled.Pause
              else Icons.Filled.PlayArrow

            Button(
              onClick = onStartOrPause,
              shape = CircleShape,
              colors =
                ButtonDefaults.buttonColors(
                  containerColor = SwiftRed,
                  contentColor = ClearWhite,
                ),
              modifier = Modifier.weight(1f).height(54.dp).testTag("timer_start_pause_button"),
            ) {
              Icon(
                imageVector = primaryIcon,
                contentDescription = null,
                modifier = Modifier.size(20.dp),
              )
              Spacer(modifier = Modifier.width(8.dp))
              Text(
                text = primaryLabel,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
              )
            }

            Button(
              onClick = onReset,
              shape = CircleShape,
              colors =
                ButtonDefaults.buttonColors(
                  containerColor = BridgeCharcoal,
                  contentColor = ClearWhite,
                ),
              modifier = Modifier.weight(1f).height(54.dp).testTag("timer_reset_button"),
            ) {
              Icon(
                imageVector = Icons.Filled.Refresh,
                contentDescription = null,
                modifier = Modifier.size(20.dp),
              )
              Spacer(modifier = Modifier.width(8.dp))
              Text(
                text = "Reset",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
              )
            }
          }
        }
      }
    }
  }

  if (showHabitPicker) {
    AlertDialog(
      onDismissRequest = { showHabitPicker = false },
      containerColor = SurfaceContainerLow,
      title = { Text("Link Focus Session", color = ClearWhite) },
      text = {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Row(
            modifier =
              Modifier.fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(if (linkedHabit == null) SwiftRed else BridgeCharcoal)
                .clickable {
                  onLinkHabit(null)
                  showHabitPicker = false
                }
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Icon(
              imageVector = Icons.Filled.Bolt,
              contentDescription = null,
              tint = ClearWhite,
              modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(10.dp))
            Text(
              text = "Free Focus (No Habit)",
              color = ClearWhite,
              fontWeight = FontWeight.SemiBold,
            )
          }

          habits.forEach { item ->
            val isLinked = item.habit.id == linkedHabit?.id
            Row(
              modifier =
                Modifier.fillMaxWidth()
                  .clip(RoundedCornerShape(14.dp))
                  .background(if (isLinked) SwiftRed else BridgeCharcoal)
                  .clickable {
                    onLinkHabit(item.habit)
                    showHabitPicker = false
                  }
                  .padding(horizontal = 14.dp, vertical = 12.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.SpaceBetween,
            ) {
              Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                Icon(
                  imageVector = habitIconForKey(item.habit.iconKey),
                  contentDescription = null,
                  tint = ClearWhite,
                  modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                  text = item.habit.name,
                  color = ClearWhite,
                  fontWeight = FontWeight.SemiBold,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
              }
              Text(
                text = "${item.habit.timerMinutes}m",
                color = if (isLinked) ClearWhite else OnSurfaceVariantGray,
                fontSize = 12.sp,
              )
            }
          }
        }
      },
      confirmButton = {
        TextButton(onClick = { showHabitPicker = false }) {
          Text("Close", color = OnSurfaceVariantGray)
        }
      },
    )
  }
}
