package com.example.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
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
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Alarm
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.LocalFireDepartment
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.HabitEntity
import com.example.ui.HabitBridgeUiState
import com.example.ui.HabitWithStats
import com.example.ui.components.HabitTopHeader
import com.example.ui.components.habitIconForKey
import com.example.ui.theme.BridgeCharcoal
import com.example.ui.theme.ClearWhite
import com.example.ui.theme.InactiveTrackGray
import com.example.ui.theme.OnSurfaceVariantGray
import com.example.ui.theme.OutlineGray
import com.example.ui.theme.RouteBlack
import com.example.ui.theme.SurfaceContainerHigh
import com.example.ui.theme.SurfaceContainerLow
import com.example.ui.theme.SwiftRed
import com.example.util.DateTimeUtils

@Composable
fun TodayScreen(
  uiState: HabitBridgeUiState,
  onAddHabitClick: () -> Unit,
  onToggleHabitDone: (HabitWithStats) -> Unit,
  onEditHabitClick: (HabitEntity) -> Unit,
  onUpdateUserName: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  var showNameDialog by remember { mutableStateOf(false) }

  Box(modifier = modifier.fillMaxSize().background(RouteBlack), contentAlignment = Alignment.TopCenter) {
    Column(modifier = Modifier.widthIn(max = 600.dp).fillMaxSize()) {
      HabitTopHeader(onAddClick = onAddHabitClick)

      LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 4.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        item {
          Column(
            modifier =
              Modifier.fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .clickable { showNameDialog = true }
                .padding(vertical = 2.dp)
          ) {
            Text(
              text = uiState.headerDate,
              style = MaterialTheme.typography.bodyMedium,
              color = OnSurfaceVariantGray,
              fontSize = 13.sp,
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
              text = uiState.greeting,
              style = MaterialTheme.typography.headlineLarge,
              color = ClearWhite,
              fontSize = 26.sp,
              lineHeight = 32.sp,
            )
          }
          Spacer(modifier = Modifier.height(8.dp))
        }

        // Two-column summary cards
        item {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            // Streak Card
            Column(
              modifier =
                Modifier.weight(1f)
                  .clip(RoundedCornerShape(24.dp))
                  .background(BridgeCharcoal)
                  .padding(18.dp)
            ) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Text(
                  text = "Streak",
                  style = MaterialTheme.typography.labelMedium,
                  color = OnSurfaceVariantGray,
                )
                Box(
                  modifier = Modifier.size(28.dp).clip(CircleShape).background(SwiftRed),
                  contentAlignment = Alignment.Center,
                ) {
                  Icon(
                    imageVector = Icons.Filled.LocalFireDepartment,
                    contentDescription = "Streak flame",
                    tint = ClearWhite,
                    modifier = Modifier.size(16.dp),
                  )
                }
              }
              Spacer(modifier = Modifier.height(10.dp))
              Text(
                text = "${uiState.currentStreakDays}d",
                style = MaterialTheme.typography.displayMedium,
                color = ClearWhite,
                fontSize = 30.sp,
              )
              Spacer(modifier = Modifier.height(4.dp))
              Text(
                text = "Best: ${uiState.bestStreakDays} days",
                style = MaterialTheme.typography.labelMedium,
                color = OnSurfaceVariantGray,
                fontWeight = FontWeight.Normal,
              )
            }

            // Next Habit Card
            Column(
              modifier =
                Modifier.weight(1f)
                  .clip(RoundedCornerShape(24.dp))
                  .background(BridgeCharcoal)
                  .padding(18.dp)
            ) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Text(
                  text = "Next",
                  style = MaterialTheme.typography.labelMedium,
                  color = OnSurfaceVariantGray,
                )
                Box(
                  modifier =
                    Modifier.size(28.dp).clip(CircleShape).background(SurfaceContainerHigh),
                  contentAlignment = Alignment.Center,
                ) {
                  Icon(
                    imageVector = Icons.Filled.Alarm,
                    contentDescription = "Next reminder",
                    tint = ClearWhite,
                    modifier = Modifier.size(16.dp),
                  )
                }
              }
              Spacer(modifier = Modifier.height(10.dp))
              Text(
                text = uiState.nextHabitTime,
                style = MaterialTheme.typography.headlineMedium,
                color = ClearWhite,
                fontSize = 22.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
              Spacer(modifier = Modifier.height(8.dp))
              Text(
                text = uiState.nextHabitTitle,
                style = MaterialTheme.typography.labelMedium,
                color = OnSurfaceVariantGray,
                fontWeight = FontWeight.Normal,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }
          }
          Spacer(modifier = Modifier.height(12.dp))
        }

        // Today's Habits header + progress bar
        item {
          val progressRatio =
            if (uiState.todayTotalCount == 0) 0f
            else uiState.todayDoneCount.toFloat() / uiState.todayTotalCount.toFloat()
          val animatedProgress by
            animateFloatAsState(
              targetValue = progressRatio.coerceIn(0f, 1f),
              animationSpec = tween(220),
              label = "todayProgress",
            )

          Column(modifier = Modifier.fillMaxWidth()) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Text(
                text = "Today's Habits",
                style = MaterialTheme.typography.titleLarge,
                color = ClearWhite,
              )
              Text(
                text = "${uiState.todayDoneCount} of ${uiState.todayTotalCount} done",
                style = MaterialTheme.typography.labelMedium,
                color = OnSurfaceVariantGray,
                fontWeight = FontWeight.Medium,
              )
            }
            Spacer(modifier = Modifier.height(10.dp))
            Box(
              modifier =
                Modifier.fillMaxWidth()
                  .height(6.dp)
                  .clip(CircleShape)
                  .background(InactiveTrackGray)
            ) {
              if (animatedProgress > 0f) {
                Box(
                  modifier =
                    Modifier.fillMaxWidth(animatedProgress)
                      .fillMaxHeight()
                      .clip(CircleShape)
                      .background(SwiftRed)
                )
              }
            }
          }
          Spacer(modifier = Modifier.height(4.dp))
        }

        if (uiState.todayHabits.isEmpty() && uiState.isLoaded) {
          item {
            Column(
              modifier =
                Modifier.fillMaxWidth()
                  .clip(RoundedCornerShape(24.dp))
                  .background(BridgeCharcoal)
                  .padding(24.dp),
              horizontalAlignment = Alignment.CenterHorizontally,
            ) {
              Box(
                modifier = Modifier.size(48.dp).clip(CircleShape).background(SwiftRed),
                contentAlignment = Alignment.Center,
              ) {
                Icon(
                  imageVector = Icons.Filled.Bolt,
                  contentDescription = null,
                  tint = ClearWhite,
                  modifier = Modifier.size(26.dp),
                )
              }
              Spacer(modifier = Modifier.height(12.dp))
              Text(
                text = "No habits scheduled yet",
                style = MaterialTheme.typography.titleMedium,
                color = ClearWhite,
              )
              Spacer(modifier = Modifier.height(6.dp))
              Text(
                text = "Create your first daily routine with reminders and focus timers.",
                style = MaterialTheme.typography.bodyMedium,
                color = OnSurfaceVariantGray,
              )
              Spacer(modifier = Modifier.height(16.dp))
              Button(
                onClick = onAddHabitClick,
                shape = CircleShape,
                colors = ButtonDefaults.buttonColors(containerColor = SwiftRed, contentColor = ClearWhite),
                modifier = Modifier.height(48.dp).testTag("empty_add_habit_button"),
              ) {
                Text(text = "New Habit", fontWeight = FontWeight.SemiBold)
              }
            }
          }
        } else {
          items(uiState.todayHabits, key = { it.habit.id }) { item ->
            TodayHabitCard(
              item = item,
              onToggleDone = { onToggleHabitDone(item) },
              onCardClick = { onEditHabitClick(item.habit) },
            )
          }
        }
      }
    }
  }

  if (showNameDialog) {
    var draftName by remember { mutableStateOf(uiState.userName) }
    AlertDialog(
      onDismissRequest = { showNameDialog = false },
      containerColor = SurfaceContainerLow,
      title = { Text("Your Name", color = ClearWhite) },
      text = {
        OutlinedTextField(
          value = draftName,
          onValueChange = { draftName = it },
          singleLine = true,
          placeholder = { Text("Jordan", color = OnSurfaceVariantGray) },
          colors =
            OutlinedTextFieldDefaults.colors(
              focusedTextColor = ClearWhite,
              unfocusedTextColor = ClearWhite,
              focusedBorderColor = SwiftRed,
              unfocusedBorderColor = OutlineGray,
              focusedContainerColor = BridgeCharcoal,
              unfocusedContainerColor = BridgeCharcoal,
            ),
        )
      },
      confirmButton = {
        TextButton(
          onClick = {
            onUpdateUserName(draftName)
            showNameDialog = false
          }
        ) {
          Text("Save", color = SwiftRed, fontWeight = FontWeight.Bold)
        }
      },
      dismissButton = {
        TextButton(onClick = { showNameDialog = false }) {
          Text("Cancel", color = OnSurfaceVariantGray)
        }
      },
    )
  }
}

@Composable
private fun TodayHabitCard(
  item: HabitWithStats,
  onToggleDone: () -> Unit,
  onCardClick: () -> Unit,
) {
  val iconBoxColor by
    animateColorAsState(
      targetValue = if (item.isDoneToday) SwiftRed else SurfaceContainerHigh,
      animationSpec = tween(120),
      label = "habitIconBg",
    )
  val checkFillColor by
    animateColorAsState(
      targetValue = if (item.isDoneToday) SwiftRed else SurfaceContainerLow,
      animationSpec = tween(120),
      label = "checkBg",
    )

  Row(
    modifier =
      Modifier.fillMaxWidth()
        .clip(RoundedCornerShape(24.dp))
        .background(BridgeCharcoal)
        .clickable(onClick = onCardClick)
        .padding(horizontal = 16.dp, vertical = 16.dp)
        .testTag("habit_card_${item.habit.id}"),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Box(
      modifier =
        Modifier.size(46.dp).clip(RoundedCornerShape(14.dp)).background(iconBoxColor),
      contentAlignment = Alignment.Center,
    ) {
      Icon(
        imageVector = habitIconForKey(item.habit.iconKey),
        contentDescription = item.habit.category,
        tint = ClearWhite,
        modifier = Modifier.size(22.dp),
      )
    }

    Spacer(modifier = Modifier.width(14.dp))

    Column(modifier = Modifier.weight(1f)) {
      Text(
        text = item.habit.name,
        style = MaterialTheme.typography.titleMedium,
        color = ClearWhite,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
      Spacer(modifier = Modifier.height(3.dp))
      val timeStr = DateTimeUtils.formatTime12h(item.habit.reminderHour, item.habit.reminderMinute)
      Text(
        text = "$timeStr · ${item.habit.timerMinutes} min",
        style = MaterialTheme.typography.bodyMedium,
        color = OnSurfaceVariantGray,
        fontSize = 13.sp,
      )
    }

    Spacer(modifier = Modifier.width(10.dp))

    Box(
      modifier =
        Modifier.size(48.dp)
          .clip(CircleShape)
          .clickable(onClick = onToggleDone)
          .testTag("habit_check_${item.habit.id}"),
      contentAlignment = Alignment.Center,
    ) {
      Box(
        modifier =
          Modifier.size(34.dp)
            .clip(CircleShape)
            .background(checkFillColor)
            .border(
              width = 1.5.dp,
              color = if (item.isDoneToday) SwiftRed else OutlineGray,
              shape = CircleShape,
            ),
        contentAlignment = Alignment.Center,
      ) {
        if (item.isDoneToday) {
          Icon(
            imageVector = Icons.Filled.Check,
            contentDescription = "Completed",
            tint = ClearWhite,
            modifier = Modifier.size(18.dp),
          )
        }
      }
    }
  }
}
