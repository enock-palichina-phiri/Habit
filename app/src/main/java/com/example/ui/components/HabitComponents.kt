package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Alarm
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.SelfImprovement
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material.icons.outlined.Alarm
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.TimePickerDefaults
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.NavTab
import com.example.ui.theme.BottomNavBackground
import com.example.ui.theme.BridgeCharcoal
import com.example.ui.theme.ClearWhite
import com.example.ui.theme.OnSurfaceVariantGray
import com.example.ui.theme.OutlineGray
import com.example.ui.theme.OutlineVariantGray
import com.example.ui.theme.RouteBlack
import com.example.ui.theme.SurfaceContainerHigh
import com.example.ui.theme.SurfaceContainerLow
import com.example.ui.theme.SwiftRed

data class HabitIconOption(val key: String, val label: String, val icon: ImageVector)

val HabitIconOptions =
  listOf(
    HabitIconOption("fitness", "Exercise", Icons.Filled.FitnessCenter),
    HabitIconOption("reading", "Reading", Icons.Filled.MenuBook),
    HabitIconOption("learning", "Learning", Icons.Filled.School),
    HabitIconOption("wellness", "Wellness", Icons.Filled.SelfImprovement),
    HabitIconOption("water", "Hydration", Icons.Filled.WaterDrop),
    HabitIconOption("code", "Coding", Icons.Filled.Code),
  )

fun habitIconForKey(key: String): ImageVector {
  return when (key) {
    "fitness" -> Icons.Filled.FitnessCenter
    "reading" -> Icons.Filled.MenuBook
    "learning" -> Icons.Filled.School
    "wellness" -> Icons.Filled.SelfImprovement
    "water" -> Icons.Filled.WaterDrop
    "code" -> Icons.Filled.Code
    "alarm" -> Icons.Filled.Alarm
    else -> Icons.Filled.Bolt
  }
}

@Composable
fun HabitTopHeader(
  onAddClick: () -> Unit,
  addContentDescription: String = stringResource(R.string.cd_add_habit),
  modifier: Modifier = Modifier,
) {
  Row(
    modifier = modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 14.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.SpaceBetween,
  ) {
    Row(verticalAlignment = Alignment.CenterVertically) {
      Box(
        modifier = Modifier.size(32.dp).clip(RoundedCornerShape(8.dp)).background(SwiftRed),
        contentAlignment = Alignment.Center,
      ) {
        Icon(
          imageVector = Icons.Filled.Bolt,
          contentDescription = stringResource(R.string.cd_app_logo),
          tint = ClearWhite,
          modifier = Modifier.size(20.dp),
        )
      }
      Spacer(modifier = Modifier.width(12.dp))
      Text(
        text = stringResource(R.string.app_name),
        style = MaterialTheme.typography.titleLarge,
        color = ClearWhite,
        fontWeight = FontWeight.SemiBold,
      )
    }

    Box(
      modifier =
        Modifier.size(48.dp)
          .clip(CircleShape)
          .clickable(onClick = onAddClick)
          .testTag("top_add_button"),
      contentAlignment = Alignment.Center,
    ) {
      Box(
        modifier = Modifier.size(40.dp).clip(CircleShape).background(BridgeCharcoal),
        contentAlignment = Alignment.Center,
      ) {
        Icon(
          imageVector = Icons.Filled.Add,
          contentDescription = addContentDescription,
          tint = ClearWhite,
          modifier = Modifier.size(22.dp),
        )
      }
    }
  }
}

@Composable
fun HabitBottomNavigationBar(
  currentTab: NavTab,
  onSelectTab: (NavTab) -> Unit,
  modifier: Modifier = Modifier,
) {
  Column(modifier = modifier.fillMaxWidth().background(BottomNavBackground)) {
    HorizontalDivider(thickness = 1.dp, color = SurfaceContainerLow)
    Row(
      modifier =
        Modifier.fillMaxWidth()
          .windowInsetsPadding(WindowInsets.navigationBars)
          .padding(horizontal = 12.dp, vertical = 10.dp),
      horizontalArrangement = Arrangement.SpaceEvenly,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      BottomNavItem(
        label = stringResource(R.string.nav_today),
        selected = currentTab == NavTab.TODAY,
        selectedIcon = Icons.Filled.CalendarToday,
        unselectedIcon = Icons.Outlined.CalendarToday,
        testTag = "nav_today",
        onClick = { onSelectTab(NavTab.TODAY) },
        modifier = Modifier.weight(1f),
      )
      BottomNavItem(
        label = stringResource(R.string.nav_timer),
        selected = currentTab == NavTab.TIMER,
        selectedIcon = Icons.Filled.Timer,
        unselectedIcon = Icons.Outlined.Timer,
        testTag = "nav_timer",
        onClick = { onSelectTab(NavTab.TIMER) },
        modifier = Modifier.weight(1f),
      )
      BottomNavItem(
        label = stringResource(R.string.nav_alarms),
        selected = currentTab == NavTab.ALARMS,
        selectedIcon = Icons.Filled.Alarm,
        unselectedIcon = Icons.Outlined.Alarm,
        testTag = "nav_alarms",
        onClick = { onSelectTab(NavTab.ALARMS) },
        modifier = Modifier.weight(1f),
      )
      BottomNavItem(
        label = stringResource(R.string.nav_progress),
        selected = currentTab == NavTab.PROGRESS,
        selectedIcon = Icons.Filled.BarChart,
        unselectedIcon = Icons.Outlined.BarChart,
        testTag = "nav_progress",
        onClick = { onSelectTab(NavTab.PROGRESS) },
        modifier = Modifier.weight(1f),
      )
    }
  }
}

@Composable
private fun BottomNavItem(
  label: String,
  selected: Boolean,
  selectedIcon: ImageVector,
  unselectedIcon: ImageVector,
  testTag: String,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val pillColor by
    animateColorAsState(
      targetValue = if (selected) SwiftRed else Color.Transparent,
      animationSpec = tween(120),
      label = "navPillColor",
    )
  val contentColor by
    animateColorAsState(
      targetValue = if (selected) ClearWhite else OnSurfaceVariantGray,
      animationSpec = tween(120),
      label = "navContentColor",
    )

  Column(
    modifier =
      modifier
        .minimumInteractiveComponentSize()
        .clip(RoundedCornerShape(16.dp))
        .clickable(onClick = onClick)
        .padding(vertical = 4.dp)
        .testTag(testTag),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.Center,
  ) {
    Box(
      modifier = Modifier.width(56.dp).height(30.dp).clip(CircleShape).background(pillColor),
      contentAlignment = Alignment.Center,
    ) {
      Icon(
        imageVector = if (selected) selectedIcon else unselectedIcon,
        contentDescription = label,
        tint = contentColor,
        modifier = Modifier.size(20.dp),
      )
    }
    Spacer(modifier = Modifier.height(4.dp))
    Text(
      text = label,
      style = MaterialTheme.typography.labelSmall,
      color = contentColor,
      fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
    )
  }
}

@Composable
fun HabitToggleSwitch(
  checked: Boolean,
  onCheckedChange: (Boolean) -> Unit,
  modifier: Modifier = Modifier,
) {
  val trackColor by
    animateColorAsState(
      targetValue = if (checked) SwiftRed else OutlineGray,
      animationSpec = tween(120),
      label = "toggleTrack",
    )
  val thumbOffset by
    animateDpAsState(
      targetValue = if (checked) 23.dp else 3.dp,
      animationSpec = tween(120),
      label = "toggleThumb",
    )

  Box(
    modifier =
      modifier
        .minimumInteractiveComponentSize()
        .clickable(
          interactionSource = remember { MutableInteractionSource() },
          indication = null,
          role = Role.Switch,
          onClick = { onCheckedChange(!checked) },
        ),
    contentAlignment = Alignment.Center,
  ) {
    Box(
      modifier = Modifier.width(50.dp).height(30.dp).clip(CircleShape).background(trackColor),
      contentAlignment = Alignment.CenterStart,
    ) {
      Box(
        modifier =
          Modifier.offset(x = thumbOffset)
            .size(24.dp)
            .clip(CircleShape)
            .background(ClearWhite)
      )
    }
  }
}

@Composable
fun DaySelectorRow(
  mask: Int,
  onMaskChange: (Int) -> Unit,
  modifier: Modifier = Modifier,
) {
  val dayLabels = listOf("M", "T", "W", "T", "F", "S", "S")
  Row(
    modifier = modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically,
  ) {
    dayLabels.forEachIndexed { index, letter ->
      val isSelected = (mask and (1 shl index)) != 0
      val bg by
        animateColorAsState(
          targetValue = if (isSelected) SwiftRed else BridgeCharcoal,
          animationSpec = tween(120),
          label = "dayBg",
        )
      Box(
        modifier =
          Modifier.size(42.dp)
            .clip(CircleShape)
            .background(bg)
            .border(
              width = 1.dp,
              color = if (isSelected) SwiftRed else OutlineVariantGray,
              shape = CircleShape,
            )
            .clickable {
              val nextMask = mask xor (1 shl index)
              if (nextMask != 0) onMaskChange(nextMask)
            }
            .testTag("day_pill_$index"),
        contentAlignment = Alignment.Center,
      ) {
        Text(
          text = letter,
          style = MaterialTheme.typography.labelLarge,
          color = if (isSelected) ClearWhite else OnSurfaceVariantGray,
          fontWeight = FontWeight.SemiBold,
        )
      }
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HabitTimePickerDialog(
  initialHour: Int,
  initialMinute: Int,
  onDismiss: () -> Unit,
  onConfirm: (hour: Int, minute: Int) -> Unit,
) {
  val state = rememberTimePickerState(initialHour = initialHour, initialMinute = initialMinute, is24Hour = false)

  AlertDialog(
    onDismissRequest = onDismiss,
    containerColor = SurfaceContainerLow,
    titleContentColor = ClearWhite,
    textContentColor = ClearWhite,
    title = {
      Text(
        text = "Select Time",
        style = MaterialTheme.typography.titleLarge,
        color = ClearWhite,
      )
    },
    text = {
      TimePicker(
        state = state,
        colors =
          TimePickerDefaults.colors(
            clockDialColor = BridgeCharcoal,
            clockDialSelectedContentColor = ClearWhite,
            clockDialUnselectedContentColor = OnSurfaceVariantGray,
            selectorColor = SwiftRed,
            containerColor = SurfaceContainerLow,
            periodSelectorBorderColor = OutlineVariantGray,
            periodSelectorSelectedContainerColor = SwiftRed,
            periodSelectorUnselectedContainerColor = BridgeCharcoal,
            periodSelectorSelectedContentColor = ClearWhite,
            periodSelectorUnselectedContentColor = OnSurfaceVariantGray,
            timeSelectorSelectedContainerColor = SwiftRed,
            timeSelectorUnselectedContainerColor = BridgeCharcoal,
            timeSelectorSelectedContentColor = ClearWhite,
            timeSelectorUnselectedContentColor = ClearWhite,
          ),
      )
    },
    confirmButton = {
      TextButton(onClick = { onConfirm(state.hour, state.minute) }) {
        Text(
          text = "Set Time",
          color = SwiftRed,
          fontWeight = FontWeight.Bold,
          fontSize = 14.sp,
        )
      }
    },
    dismissButton = {
      TextButton(onClick = onDismiss) {
        Text(
          text = "Cancel",
          color = OnSurfaceVariantGray,
          fontWeight = FontWeight.Medium,
          fontSize = 14.sp,
        )
      }
    },
  )
}
