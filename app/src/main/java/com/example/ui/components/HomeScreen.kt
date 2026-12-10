package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.BatteryStd
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.InstalledApp
import com.example.ui.LauncherUiState
import com.example.ui.theme.CyanElectric
import com.example.ui.theme.MintSignal
import com.example.ui.theme.SlateGlass
import com.example.ui.theme.TextOnWallpaper
import com.example.ui.theme.TextSecondaryOnWallpaper
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.delay

@Composable
fun HomeScreen(
  uiState: LauncherUiState,
  onOpenDrawer: (focusSearch: Boolean) -> Unit,
  onOpenSettings: () -> Unit,
  onOpenDefaultHomeSettings: () -> Unit,
  onLaunchApp: (InstalledApp) -> Unit,
  onAppLongPress: (InstalledApp) -> Unit,
  modifier: Modifier = Modifier,
) {
  var currentTimeMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }

  LaunchedEffect(Unit) {
    while (true) {
      currentTimeMillis = System.currentTimeMillis()
      val delayToNextMinute = 60_000L - (currentTimeMillis % 60_000L)
      delay(delayToNextMinute.coerceIn(1_000L, 60_000L))
    }
  }

  val prefs = uiState.preferences
  val timePattern = if (prefs.use24HourClock) "HH:mm" else "h:mm"
  val amPmPattern = if (prefs.use24HourClock) "" else "a"
  val datePattern = "EEE, MMM d"

  val timeText =
    remember(currentTimeMillis, timePattern) {
      SimpleDateFormat(timePattern, Locale.getDefault()).format(Date(currentTimeMillis))
    }
  val amPmText =
    remember(currentTimeMillis, amPmPattern) {
      if (amPmPattern.isEmpty()) ""
      else SimpleDateFormat(amPmPattern, Locale.getDefault()).format(Date(currentTimeMillis))
    }
  val dateText =
    remember(currentTimeMillis) {
      SimpleDateFormat(datePattern, Locale.getDefault()).format(Date(currentTimeMillis))
    }

  BoxWithConstraints(
    modifier =
      modifier
        .fillMaxSize()
        .pointerInput(Unit) {
          var dragAccumulated = 0f
          detectVerticalDragGestures(
            onDragStart = { dragAccumulated = 0f },
            onVerticalDrag = { _, dragAmount ->
              dragAccumulated += dragAmount
              if (dragAccumulated < -90f) {
                dragAccumulated = 0f
                onOpenDrawer(false)
              }
            },
          )
        }
  ) {
    val isWideScreen = maxWidth >= 600.dp
    val effectiveColumns =
      if (isWideScreen) (prefs.gridColumns + 2).coerceAtMost(7) else prefs.gridColumns

    Column(
      modifier =
        Modifier.fillMaxSize()
          .statusBarsPadding()
          .navigationBarsPadding()
          .padding(horizontal = if (isWideScreen) 32.dp else 18.dp, vertical = 12.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      Column(
        modifier = Modifier.fillMaxWidth().widthIn(max = 720.dp).weight(1f),
        horizontalAlignment = Alignment.CenterHorizontally,
      ) {
        // Top Status & Settings Row
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          BatteryStatusPill(
            level = uiState.batteryStatus.levelPercent,
            isCharging = uiState.batteryStatus.isCharging,
          )

          IconButton(
            onClick = onOpenSettings,
            modifier =
              Modifier.size(48.dp)
                .clip(CircleShape)
                .background(SlateGlass)
                .border(0.75.dp, Color.White.copy(alpha = 0.16f), CircleShape)
                .testTag("settings_button"),
          ) {
            Icon(
              imageVector = Icons.Outlined.Tune,
              contentDescription = stringResource(R.string.open_settings),
              tint = TextOnWallpaper,
            )
          }
        }

        Spacer(modifier = Modifier.height(if (isWideScreen) 24.dp else 20.dp))

        // Hero Clock & Date
        Column(
          modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
          horizontalAlignment = Alignment.Start,
        ) {
          Row(verticalAlignment = Alignment.Bottom) {
            Text(
              text = timeText,
              style = MaterialTheme.typography.displayLarge,
              color = TextOnWallpaper,
            )
            if (amPmText.isNotEmpty()) {
              Spacer(modifier = Modifier.width(8.dp))
              Text(
                text = amPmText,
                style = MaterialTheme.typography.titleMedium,
                color = CyanElectric,
                modifier = Modifier.padding(bottom = 10.dp),
              )
            }
          }
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Text(
              text = dateText,
              style = MaterialTheme.typography.titleMedium,
              color = TextSecondaryOnWallpaper,
            )
            Text(
              text = "•",
              style = MaterialTheme.typography.titleMedium,
              color = CyanElectric,
            )
            Text(
              text = stringResource(R.string.apps_count, uiState.allApps.size),
              style = MaterialTheme.typography.bodyMedium,
              color = TextSecondaryOnWallpaper,
            )
          }
        }

        // Default Home Banner if not yet set as default home
        if (!uiState.isDefaultHome) {
          Spacer(modifier = Modifier.height(14.dp))
          Surface(
            onClick = onOpenDefaultHomeSettings,
            color = SlateGlass,
            shape = RoundedCornerShape(16.dp),
            modifier =
              Modifier.fillMaxWidth()
                .minimumInteractiveComponentSize()
                .border(0.75.dp, CyanElectric.copy(alpha = 0.45f), RoundedCornerShape(16.dp))
                .testTag("default_home_banner"),
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Icon(
                imageVector = Icons.Outlined.Home,
                contentDescription = null,
                tint = CyanElectric,
                modifier = Modifier.size(20.dp),
              )
              Spacer(modifier = Modifier.width(10.dp))
              Text(
                text = stringResource(R.string.default_launcher_inactive),
                style = MaterialTheme.typography.bodyMedium,
                color = TextOnWallpaper,
                modifier = Modifier.weight(1f),
              )
              Text(
                text = stringResource(R.string.set_default),
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = CyanElectric,
              )
            }
          }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Pinned Favorites Grid
        Box(modifier = Modifier.fillMaxWidth().weight(1f)) {
          if (uiState.pinnedApps.isEmpty()) {
            Column(
              modifier = Modifier.align(Alignment.Center).padding(horizontal = 24.dp),
              horizontalAlignment = Alignment.CenterHorizontally,
            ) {
              Icon(
                imageVector = Icons.Rounded.KeyboardArrowUp,
                contentDescription = null,
                tint = TextSecondaryOnWallpaper,
                modifier = Modifier.size(28.dp),
              )
              Spacer(modifier = Modifier.height(6.dp))
              Text(
                text = stringResource(R.string.empty_pinned_hint),
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondaryOnWallpaper,
                textAlign = TextAlign.Center,
              )
            }
          } else {
            LazyVerticalGrid(
              columns = GridCells.Fixed(effectiveColumns),
              contentPadding = PaddingValues(vertical = 8.dp),
              verticalArrangement = Arrangement.spacedBy(10.dp),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
              modifier = Modifier.fillMaxSize().testTag("home_pinned_grid"),
            ) {
              items(items = uiState.pinnedApps, key = { it.packageName }) { app ->
                AppGridTile(
                  app = app,
                  iconShape = prefs.iconShape,
                  showLabel = prefs.showHomeLabels,
                  onClick = { onLaunchApp(app) },
                  onLongClick = { onAppLongPress(app) },
                  testTagPrefix = "home_app",
                )
              }
            }
          }
        }

        // Recently used apps row (up to 4, hidden apps excluded)
        val recentApps =
          remember(uiState.allApps, prefs.recentPackages, prefs.hiddenPackages) {
            val byPackage = uiState.allApps.associateBy { it.packageName }
            prefs.recentPackages
              .asSequence()
              .filterNot { it in prefs.hiddenPackages }
              .mapNotNull { byPackage[it] }
              .take(4)
              .toList()
          }
        if (recentApps.isNotEmpty()) {
          Spacer(modifier = Modifier.height(8.dp))
          Text(
            text = stringResource(R.string.recent_apps),
            style = MaterialTheme.typography.labelMedium,
            color = TextSecondaryOnWallpaper,
            modifier = Modifier.fillMaxWidth().padding(start = 4.dp, bottom = 4.dp),
          )
          Row(
            modifier = Modifier.fillMaxWidth().testTag("home_recent_row"),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            recentApps.forEach { app ->
              AppGridTile(
                app = app,
                iconShape = prefs.iconShape,
                showLabel = true,
                iconSize = 44.dp,
                onClick = { onLaunchApp(app) },
                onLongClick = { onAppLongPress(app) },
                modifier = Modifier.weight(1f),
                testTagPrefix = "recent_app",
              )
            }
          }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Universal Quick Search Pill
        Surface(
          onClick = { onOpenDrawer(true) },
          color = SlateGlass,
          shape = CircleShape,
          modifier =
            Modifier.fillMaxWidth()
              .height(52.dp)
              .border(0.75.dp, Color.White.copy(alpha = 0.18f), CircleShape)
              .testTag("home_search_bar"),
        ) {
          Row(
            modifier = Modifier.fillMaxSize().padding(horizontal = 18.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Icon(
              imageVector = Icons.Rounded.Search,
              contentDescription = null,
              tint = CyanElectric,
              modifier = Modifier.size(20.dp),
            )
            Spacer(modifier = Modifier.width(12.dp))
            Text(
              text = stringResource(R.string.search_apps_hint),
              style = MaterialTheme.typography.bodyLarge,
              color = TextSecondaryOnWallpaper,
              modifier = Modifier.weight(1f),
            )
          }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Bottom Translucent Quick Dock + App Drawer Button
        Row(
          modifier =
            Modifier.fillMaxWidth()
              .clip(RoundedCornerShape(28.dp))
              .background(SlateGlass)
              .border(0.75.dp, Color.White.copy(alpha = 0.18f), RoundedCornerShape(28.dp))
              .padding(horizontal = 12.dp, vertical = 8.dp)
              .testTag("home_dock_bar"),
          horizontalArrangement = Arrangement.SpaceEvenly,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          uiState.dockApps.take(4).forEach { app ->
            AppGridTile(
              app = app,
              iconShape = prefs.iconShape,
              showLabel = false,
              iconSize = 48.dp,
              onClick = { onLaunchApp(app) },
              onLongClick = { onAppLongPress(app) },
              modifier = Modifier.weight(1f),
              testTagPrefix = "dock_app",
            )
          }

          // All Apps Drawer Trigger
          Box(
            modifier =
              Modifier.weight(1f)
                .minimumInteractiveComponentSize()
                .clip(RoundedCornerShape(16.dp))
                .clickable { onOpenDrawer(false) }
                .padding(vertical = 8.dp)
                .testTag("open_drawer_button"),
            contentAlignment = Alignment.Center,
          ) {
            Box(
              modifier =
                Modifier.size(48.dp)
                  .clip(prefs.iconShape.toComposeShape())
                  .background(CyanElectric.copy(alpha = 0.22f))
                  .border(
                    width = 1.dp,
                    color = CyanElectric.copy(alpha = 0.7f),
                    shape = prefs.iconShape.toComposeShape(),
                  ),
              contentAlignment = Alignment.Center,
            ) {
              Icon(
                imageVector = Icons.Rounded.Apps,
                contentDescription = stringResource(R.string.open_app_drawer),
                tint = TextOnWallpaper,
                modifier = Modifier.size(26.dp),
              )
            }
          }
        }
      }
    }
  }
}

@Composable
private fun BatteryStatusPill(
  level: Int,
  isCharging: Boolean,
) {
  Row(
    modifier =
      Modifier.clip(CircleShape)
        .background(SlateGlass)
        .border(0.75.dp, Color.White.copy(alpha = 0.16f), CircleShape)
        .padding(horizontal = 14.dp, vertical = 8.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Icon(
      imageVector = if (isCharging) Icons.Rounded.BatteryChargingFull else Icons.Rounded.BatteryStd,
      contentDescription = null,
      tint = if (isCharging) MintSignal else CyanElectric,
      modifier = Modifier.size(16.dp),
    )
    Spacer(modifier = Modifier.width(6.dp))
    Text(
      text =
        if (isCharging) stringResource(R.string.battery_charging, level)
        else stringResource(R.string.battery_level, level),
      style = MaterialTheme.typography.labelMedium,
      color = TextOnWallpaper,
    )
  }
}
