package com.example.data

import androidx.compose.ui.graphics.ImageBitmap

data class InstalledApp(
  val packageName: String,
  val activityName: String,
  val label: String,
  val icon: ImageBitmap? = null,
  val isSystemApp: Boolean = false,
  val firstInstallTime: Long = 0L,
)

enum class WallpaperPreset {
  AURORA,
  DUNES,
  OBSIDIAN_MESH,
  CUSTOM_PHOTO,
}

enum class IconShape {
  SQUIRCLE,
  CIRCLE,
  ROUNDED_SQUARE,
}

enum class DrawerLayoutMode {
  GRID,
  LIST,
}

enum class DrawerFilter {
  ALL,
  PINNED,
  RECENT,
  HIDDEN,
}

data class BatteryStatus(
  val levelPercent: Int = 100,
  val isCharging: Boolean = false,
)

data class LauncherPreferences(
  val hasInitializedDefaults: Boolean = false,
  val pinnedPackages: List<String> = emptyList(),
  val dockPackages: List<String> = emptyList(),
  val hiddenPackages: Set<String> = emptySet(),
  val recentPackages: List<String> = emptyList(),
  val wallpaperPreset: WallpaperPreset = WallpaperPreset.AURORA,
  val customWallpaperUri: String? = null,
  val backdropDim: Float = 0.35f,
  val drawerLayout: DrawerLayoutMode = DrawerLayoutMode.GRID,
  val gridColumns: Int = 4,
  val iconShape: IconShape = IconShape.SQUIRCLE,
  val use24HourClock: Boolean = false,
  val showHomeLabels: Boolean = true,
)
