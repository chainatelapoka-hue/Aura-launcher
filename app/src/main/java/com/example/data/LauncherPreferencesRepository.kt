package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.launcherDataStore: DataStore<Preferences> by
  preferencesDataStore(name = "aura_launcher_prefs")

class LauncherPreferencesRepository(private val context: Context) {

  private object Keys {
    val HAS_INITIALIZED = booleanPreferencesKey("has_initialized_defaults")
    val PINNED_PACKAGES = stringPreferencesKey("pinned_packages_ordered")
    val DOCK_PACKAGES = stringPreferencesKey("dock_packages_ordered")
    val HIDDEN_PACKAGES = stringSetPreferencesKey("hidden_packages")
    val RECENT_PACKAGES = stringPreferencesKey("recent_packages_ordered")
    val WALLPAPER_PRESET = stringPreferencesKey("wallpaper_preset")
    val CUSTOM_WALLPAPER_URI = stringPreferencesKey("custom_wallpaper_uri")
    val BACKDROP_DIM = floatPreferencesKey("backdrop_dim")
    val DRAWER_LAYOUT = stringPreferencesKey("drawer_layout")
    val GRID_COLUMNS = intPreferencesKey("grid_columns")
    val ICON_SHAPE = stringPreferencesKey("icon_shape")
    val USE_24H_CLOCK = booleanPreferencesKey("use_24h_clock")
    val SHOW_HOME_LABELS = booleanPreferencesKey("show_home_labels")
  }

  val preferencesFlow: Flow<LauncherPreferences> =
    context.launcherDataStore.data.map { prefs ->
      LauncherPreferences(
        hasInitializedDefaults = prefs[Keys.HAS_INITIALIZED] ?: false,
        pinnedPackages = decodeOrderedList(prefs[Keys.PINNED_PACKAGES]),
        dockPackages = decodeOrderedList(prefs[Keys.DOCK_PACKAGES]),
        hiddenPackages = prefs[Keys.HIDDEN_PACKAGES] ?: emptySet(),
        recentPackages = decodeOrderedList(prefs[Keys.RECENT_PACKAGES]),
        wallpaperPreset =
          prefs[Keys.WALLPAPER_PRESET]?.let { name ->
            runCatching { WallpaperPreset.valueOf(name) }.getOrNull()
          } ?: WallpaperPreset.AURORA,
        customWallpaperUri = prefs[Keys.CUSTOM_WALLPAPER_URI],
        backdropDim = (prefs[Keys.BACKDROP_DIM] ?: 0.35f).coerceIn(0f, 0.8f),
        drawerLayout =
          prefs[Keys.DRAWER_LAYOUT]?.let { name ->
            runCatching { DrawerLayoutMode.valueOf(name) }.getOrNull()
          } ?: DrawerLayoutMode.GRID,
        gridColumns = (prefs[Keys.GRID_COLUMNS] ?: 4).coerceIn(3, 5),
        iconShape =
          prefs[Keys.ICON_SHAPE]?.let { name ->
            runCatching { IconShape.valueOf(name) }.getOrNull()
          } ?: IconShape.SQUIRCLE,
        use24HourClock = prefs[Keys.USE_24H_CLOCK] ?: false,
        showHomeLabels = prefs[Keys.SHOW_HOME_LABELS] ?: true,
      )
    }

  suspend fun seedInitialDefaults(pinned: List<String>, dock: List<String>) {
    context.launcherDataStore.edit { prefs ->
      if (prefs[Keys.HAS_INITIALIZED] != true) {
        prefs[Keys.HAS_INITIALIZED] = true
        prefs[Keys.PINNED_PACKAGES] = encodeOrderedList(pinned)
        prefs[Keys.DOCK_PACKAGES] = encodeOrderedList(dock)
      }
    }
  }

  suspend fun togglePinHome(packageName: String) {
    context.launcherDataStore.edit { prefs ->
      val current = decodeOrderedList(prefs[Keys.PINNED_PACKAGES]).toMutableList()
      if (current.contains(packageName)) {
        current.remove(packageName)
      } else {
        current.add(packageName)
      }
      prefs[Keys.PINNED_PACKAGES] = encodeOrderedList(current)
    }
  }

  suspend fun togglePinDock(packageName: String) {
    context.launcherDataStore.edit { prefs ->
      val current = decodeOrderedList(prefs[Keys.DOCK_PACKAGES]).toMutableList()
      if (current.contains(packageName)) {
        current.remove(packageName)
      } else {
        if (current.size >= 4) {
          current.removeAt(0)
        }
        current.add(packageName)
      }
      prefs[Keys.DOCK_PACKAGES] = encodeOrderedList(current)
    }
  }

  suspend fun toggleHideApp(packageName: String) {
    context.launcherDataStore.edit { prefs ->
      val hidden = (prefs[Keys.HIDDEN_PACKAGES] ?: emptySet()).toMutableSet()
      if (hidden.contains(packageName)) {
        hidden.remove(packageName)
      } else {
        hidden.add(packageName)
        val pinned = decodeOrderedList(prefs[Keys.PINNED_PACKAGES]).filterNot { it == packageName }
        val dock = decodeOrderedList(prefs[Keys.DOCK_PACKAGES]).filterNot { it == packageName }
        prefs[Keys.PINNED_PACKAGES] = encodeOrderedList(pinned)
        prefs[Keys.DOCK_PACKAGES] = encodeOrderedList(dock)
      }
      prefs[Keys.HIDDEN_PACKAGES] = hidden
    }
  }

  suspend fun recordAppLaunch(packageName: String) {
    context.launcherDataStore.edit { prefs ->
      val recent = decodeOrderedList(prefs[Keys.RECENT_PACKAGES]).toMutableList()
      recent.remove(packageName)
      recent.add(0, packageName)
      prefs[Keys.RECENT_PACKAGES] = encodeOrderedList(recent.take(12))
    }
  }

  suspend fun setWallpaperPreset(preset: WallpaperPreset) {
    context.launcherDataStore.edit { prefs -> prefs[Keys.WALLPAPER_PRESET] = preset.name }
  }

  suspend fun setCustomWallpaperUri(uri: String) {
    context.launcherDataStore.edit { prefs ->
      prefs[Keys.CUSTOM_WALLPAPER_URI] = uri
      prefs[Keys.WALLPAPER_PRESET] = WallpaperPreset.CUSTOM_PHOTO.name
    }
  }

  suspend fun setBackdropDim(dim: Float) {
    context.launcherDataStore.edit { prefs -> prefs[Keys.BACKDROP_DIM] = dim.coerceIn(0f, 0.8f) }
  }

  suspend fun setDrawerLayout(mode: DrawerLayoutMode) {
    context.launcherDataStore.edit { prefs -> prefs[Keys.DRAWER_LAYOUT] = mode.name }
  }

  suspend fun setGridColumns(columns: Int) {
    context.launcherDataStore.edit { prefs -> prefs[Keys.GRID_COLUMNS] = columns.coerceIn(3, 5) }
  }

  suspend fun setIconShape(shape: IconShape) {
    context.launcherDataStore.edit { prefs -> prefs[Keys.ICON_SHAPE] = shape.name }
  }

  suspend fun setUse24HourClock(use24Hour: Boolean) {
    context.launcherDataStore.edit { prefs -> prefs[Keys.USE_24H_CLOCK] = use24Hour }
  }

  suspend fun setShowHomeLabels(showLabels: Boolean) {
    context.launcherDataStore.edit { prefs -> prefs[Keys.SHOW_HOME_LABELS] = showLabels }
  }

  private fun encodeOrderedList(items: List<String>): String =
    items.filter { it.isNotBlank() }.distinct().joinToString(separator = "|")

  private fun decodeOrderedList(raw: String?): List<String> =
    raw?.split("|")?.filter { it.isNotBlank() }?.distinct() ?: emptyList()
}
