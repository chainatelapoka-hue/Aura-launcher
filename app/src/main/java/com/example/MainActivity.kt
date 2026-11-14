package com.example

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.LauncherViewModel
import com.example.ui.components.AppActionSheet
import com.example.ui.components.AppDrawerOverlay
import com.example.ui.components.HomeScreen
import com.example.ui.components.SettingsSheet
import com.example.ui.components.WallpaperBackdrop
import com.example.ui.theme.AuraLauncherTheme

class MainActivity : ComponentActivity() {

  private val viewModel: LauncherViewModel by viewModels()

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge(
      statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
      navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
    )
    setContent {
      AuraLauncherTheme {
        val uiState by viewModel.uiState.collectAsStateWithLifecycle()
        val prefs = uiState.preferences

        Box(modifier = Modifier.fillMaxSize()) {
          WallpaperBackdrop(
            preset = prefs.wallpaperPreset,
            customWallpaperUri = prefs.customWallpaperUri,
            dimAmount = prefs.backdropDim,
          )

          HomeScreen(
            uiState = uiState,
            onOpenDrawer = { focusSearch -> viewModel.openDrawer(focusSearch) },
            onOpenSettings = { viewModel.openSettings() },
            onOpenDefaultHomeSettings = { viewModel.openDefaultHomeSettings() },
            onLaunchApp = { app -> viewModel.launchApp(app) },
            onAppLongPress = { app -> viewModel.showAppActions(app) },
          )

          AnimatedVisibility(
            visible = uiState.isDrawerOpen,
            enter =
              slideInVertically(
                initialOffsetY = { it / 3 },
                animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
              ) + fadeIn(),
            exit =
              slideOutVertically(
                targetOffsetY = { it / 3 },
                animationSpec = spring(stiffness = Spring.StiffnessMedium),
              ) + fadeOut(),
          ) {
            AppDrawerOverlay(
              uiState = uiState,
              onClose = { viewModel.closeDrawer() },
              onSearchQueryChange = { query -> viewModel.onSearchQueryChange(query) },
              onFilterSelected = { filter -> viewModel.onFilterSelected(filter) },
              onLaunchApp = { app -> viewModel.launchApp(app) },
              onAppLongPress = { app -> viewModel.showAppActions(app) },
              onSearchWeb = { query -> viewModel.searchWeb(query) },
            )
          }

          if (uiState.isSettingsOpen) {
            SettingsSheet(
              uiState = uiState,
              onDismiss = { viewModel.closeSettings() },
              onOpenDefaultHomeSettings = { viewModel.openDefaultHomeSettings() },
              onSelectWallpaperPreset = { preset -> viewModel.setWallpaperPreset(preset) },
              onCustomWallpaperPicked = { uri -> viewModel.onCustomWallpaperPicked(uri) },
              onBackdropDimChange = { dim -> viewModel.setBackdropDim(dim) },
              onDrawerLayoutChange = { mode -> viewModel.setDrawerLayout(mode) },
              onGridColumnsChange = { cols -> viewModel.setGridColumns(cols) },
              onIconShapeChange = { shape -> viewModel.setIconShape(shape) },
              onUse24HourClockChange = { use24 -> viewModel.setUse24HourClock(use24) },
              onShowHomeLabelsChange = { show -> viewModel.setShowHomeLabels(show) },
            )
          }

          val selectedApp = uiState.selectedAppForActions
          if (selectedApp != null) {
            AppActionSheet(
              app = selectedApp,
              iconShape = prefs.iconShape,
              isPinnedToHome = selectedApp.packageName in prefs.pinnedPackages,
              isPinnedToDock = selectedApp.packageName in prefs.dockPackages,
              isHidden = selectedApp.packageName in prefs.hiddenPackages,
              onDismiss = { viewModel.dismissAppActions() },
              onTogglePinHome = { viewModel.togglePinHome(selectedApp.packageName) },
              onTogglePinDock = { viewModel.togglePinDock(selectedApp.packageName) },
              onToggleHide = { viewModel.toggleHideApp(selectedApp.packageName) },
              onOpenAppInfo = { viewModel.openAppInfo(selectedApp.packageName) },
              onUninstall = { viewModel.uninstallApp(selectedApp.packageName) },
            )
          }
        }
      }
    }
  }

  override fun onNewIntent(intent: Intent) {
    super.onNewIntent(intent)
    if (intent.hasCategory(Intent.CATEGORY_HOME)) {
      viewModel.onHomePressed()
    }
  }

  override fun onResume() {
    super.onResume()
    viewModel.refreshDefaultHomeStatus()
  }
}
