package com.example.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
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
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.HabitBridgeUiState
import com.example.ui.HabitWithStats
import com.example.ui.components.HabitTopHeader
import com.example.ui.components.habitIconForKey
import com.example.ui.theme.BridgeCharcoal
import com.example.ui.theme.ClearWhite
import com.example.ui.theme.InactiveTrackGray
import com.example.ui.theme.OnPrimaryContainerRed
import com.example.ui.theme.OnSurfaceVariantGray
import com.example.ui.theme.PrimaryContainerRed
import com.example.ui.theme.RouteBlack
import com.example.ui.theme.SurfaceContainerHigh
import com.example.ui.theme.SwiftRed
import com.example.util.DayBarData

@Composable
fun ProgressScreen(
  uiState: HabitBridgeUiState,
  onAddHabitClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Box(modifier = modifier.fillMaxSize().background(RouteBlack), contentAlignment = Alignment.TopCenter) {
    Column(modifier = Modifier.widthIn(max = 600.dp).fillMaxSize()) {
      HabitTopHeader(onAddClick = onAddHabitClick)

      LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 4.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
      ) {
        item {
          Text(
            text = stringResource(R.string.progress_title),
            style = MaterialTheme.typography.headlineLarge,
            color = ClearWhite,
          )
          Spacer(modifier = Modifier.height(4.dp))
          Text(
            text = uiState.weekRangeOverview,
            style = MaterialTheme.typography.bodyMedium,
            color = OnSurfaceVariantGray,
          )
        }

        // Current Streak & Best Streak row
        item {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            StreakMetricCard(
              label = "Current Streak",
              days = uiState.currentStreakDays,
              modifier = Modifier.weight(1f),
            )
            StreakMetricCard(
              label = "Best Streak",
              days = uiState.bestStreakDays,
              modifier = Modifier.weight(1f),
            )
          }
        }

        // Weekly Completion Chart Card
        item {
          Column(
            modifier =
              Modifier.fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(BridgeCharcoal)
                .padding(20.dp)
          ) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Text(
                text = "Weekly Completion",
                style = MaterialTheme.typography.titleMedium,
                color = ClearWhite,
              )
              Box(
                modifier =
                  Modifier.clip(CircleShape)
                    .background(PrimaryContainerRed)
                    .padding(horizontal = 12.dp, vertical = 5.dp)
              ) {
                Text(
                  text = "${uiState.weeklyCompletionPct}%",
                  style = MaterialTheme.typography.labelMedium,
                  color = OnPrimaryContainerRed,
                  fontWeight = FontWeight.Bold,
                )
              }
            }

            Spacer(modifier = Modifier.height(20.dp))

            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.Bottom,
            ) {
              uiState.weeklyBars.forEach { bar -> WeeklyPillBar(bar = bar) }
            }
          }
        }

        // Habit Streaks header
        item {
          Spacer(modifier = Modifier.height(2.dp))
          Text(
            text = "Habit Streaks",
            style = MaterialTheme.typography.titleLarge,
            color = ClearWhite,
          )
        }

        if (uiState.habits.isEmpty()) {
          item {
            Box(
              modifier =
                Modifier.fillMaxWidth()
                  .clip(RoundedCornerShape(24.dp))
                  .background(BridgeCharcoal)
                  .padding(20.dp)
            ) {
              Text(
                text = "Add a habit to start tracking daily streaks.",
                style = MaterialTheme.typography.bodyMedium,
                color = OnSurfaceVariantGray,
              )
            }
          }
        } else {
          items(uiState.habits, key = { it.habit.id }) { item ->
            HabitStreakRowCard(item = item)
          }
        }
      }
    }
  }
}

@Composable
private fun StreakMetricCard(label: String, days: Int, modifier: Modifier = Modifier) {
  Column(
    modifier =
      modifier.clip(RoundedCornerShape(24.dp)).background(BridgeCharcoal).padding(18.dp)
  ) {
    Text(
      text = label,
      style = MaterialTheme.typography.labelMedium,
      color = OnSurfaceVariantGray,
    )
    Spacer(modifier = Modifier.height(10.dp))
    Text(
      text =
        buildAnnotatedString {
          withStyle(
            SpanStyle(
              color = ClearWhite,
              fontSize = 28.sp,
              fontWeight = FontWeight.Bold,
            )
          ) {
            append("$days")
          }
          withStyle(
            SpanStyle(
              color = OnSurfaceVariantGray,
              fontSize = 14.sp,
              fontWeight = FontWeight.Medium,
            )
          ) {
            append(" days")
          }
        },
      style = MaterialTheme.typography.displayMedium,
    )
  }
}

@Composable
private fun WeeklyPillBar(bar: DayBarData) {
  val animatedRatio by
    animateFloatAsState(
      targetValue = bar.ratio.coerceIn(0f, 1f),
      animationSpec = tween(220),
      label = "weekBar",
    )

  Column(horizontalAlignment = Alignment.CenterHorizontally) {
    Box(
      modifier =
        Modifier.width(22.dp)
          .height(126.dp)
          .clip(CircleShape)
          .background(SurfaceContainerHigh),
      contentAlignment = Alignment.BottomCenter,
    ) {
      if (animatedRatio > 0f) {
        Box(
          modifier =
            Modifier.fillMaxWidth()
              .fillMaxHeight(animatedRatio.coerceAtLeast(0.14f))
              .clip(CircleShape)
              .background(SwiftRed)
        )
      }
    }
    Spacer(modifier = Modifier.height(10.dp))
    Text(
      text = bar.dayLetter,
      style = MaterialTheme.typography.labelMedium,
      color = if (bar.isToday) ClearWhite else OnSurfaceVariantGray,
      fontWeight = if (bar.isToday) FontWeight.Bold else FontWeight.Medium,
    )
  }
}

@Composable
private fun HabitStreakRowCard(item: HabitWithStats) {
  val targetDays = maxOf(item.habit.bestStreak, 14)
  val progress by
    animateFloatAsState(
      targetValue = (item.streakDays.toFloat() / targetDays.toFloat()).coerceIn(0f, 1f),
      animationSpec = tween(220),
      label = "habitStreakBar",
    )

  Column(
    modifier =
      Modifier.fillMaxWidth()
        .clip(RoundedCornerShape(24.dp))
        .background(BridgeCharcoal)
        .padding(18.dp)
  ) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
        Icon(
          imageVector = habitIconForKey(item.habit.iconKey),
          contentDescription = null,
          tint = ClearWhite,
          modifier = Modifier.size(20.dp),
        )
        Spacer(modifier = Modifier.width(12.dp))
        Text(
          text = item.habit.name,
          style = MaterialTheme.typography.titleMedium,
          color = ClearWhite,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
      Spacer(modifier = Modifier.width(12.dp))
      Text(
        text = "${item.streakDays} days",
        style = MaterialTheme.typography.labelMedium,
        color = OnSurfaceVariantGray,
      )
    }
    Spacer(modifier = Modifier.height(12.dp))
    Box(
      modifier =
        Modifier.fillMaxWidth().height(6.dp).clip(CircleShape).background(InactiveTrackGray)
    ) {
      if (progress > 0f) {
        Box(
          modifier =
            Modifier.fillMaxWidth(progress)
              .fillMaxHeight()
              .clip(CircleShape)
              .background(SwiftRed)
        )
      }
    }
  }
}
