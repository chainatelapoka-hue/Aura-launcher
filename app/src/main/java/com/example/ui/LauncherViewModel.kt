package com.example.ui

import android.app.Application
import android.content.Intent
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.BatteryStatus
import com.example.data.BatteryStatusMonitor
import com.example.data.DrawerFilter
import com.example.data.DrawerLayoutMode
import com.example.data.IconShape
import com.example.data.InstalledApp
import com.example.data.InstalledAppsRepository
import com.example.data.LauncherPreferences
import com.example.data.LauncherPreferencesRepository
import com.example.data.WallpaperPreset
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class LauncherUiState(
  val isLoading: Boolean = true,
  val allApps: List<InstalledApp> = emptyList(),
  val pinnedApps: List<InstalledApp> = emptyList(),
  val dockApps: List<InstalledApp> = emptyList(),
  val filteredDrawerApps: List<InstalledApp> = emptyList(),
  val preferences: LauncherPreferences = LauncherPreferences(),
  val batteryStatus: BatteryStatus = BatteryStatus(),
  val isDefaultHome: Boolean = false,
  val isDrawerOpen: Boolean = false,
  val focusSearchOnDrawerOpen: Boolean = false,
  val isSettingsOpen: Boolean = false,
  val searchQuery: String = "",
  val drawerFilter: DrawerFilter = DrawerFilter.ALL,
  val selectedAppForActions: InstalledApp? = null,
)

class LauncherViewModel(application: Application) : AndroidViewModel(application) {

  private val appsRepository = InstalledAppsRepository(application.applicationContext)
  private val prefsRepository = LauncherPreferencesRepository(application.applicationContext)
  private val batteryMonitor = BatteryStatusMonitor(application.applicationContext)

  private val allAppsFlow = MutableStateFlow<List<InstalledApp>>(emptyList())
  private val isLoadingFlow = MutableStateFlow(true)
  private val isDefaultHomeFlow = MutableStateFlow(appsRepository.isDefaultHomeLauncher())

  private data class InteractiveState(
    val isDrawerOpen: Boolean = false,
    val focusSearchOnDrawerOpen: Boolean = false,
    val isSettingsOpen: Boolean = false,
    val searchQuery: String = "",
    val drawerFilter: DrawerFilter = DrawerFilter.ALL,
    val selectedAppForActions: InstalledApp? = null,
  )

  private val interactiveFlow = MutableStateFlow(InteractiveState())

  val uiState: StateFlow<LauncherUiState> =
    combine(
        isLoadingFlow,
        allAppsFlow,
        prefsRepository.preferencesFlow,
        batteryMonitor.observeBatteryStatus(),
        isDefaultHomeFlow,
        interactiveFlow,
      ) { values ->
        val isLoading = values[0] as Boolean
        @Suppress("UNCHECKED_CAST") val allApps = values[1] as List<InstalledApp>
        val prefs = values[2] as LauncherPreferences
        val battery = values[3] as BatteryStatus
        val isDefaultHome = values[4] as Boolean
        val interactive = values[5] as InteractiveState

        val appByPkg = allApps.associateBy { it.packageName }

        val pinnedApps =
          prefs.pinnedPackages.mapNotNull { pkg ->
            if (pkg in prefs.hiddenPackages) null else appByPkg[pkg]
          }

        val dockApps =
          prefs.dockPackages.mapNotNull { pkg ->
            if (pkg in prefs.hiddenPackages) null else appByPkg[pkg]
          }

        val drawerSource =
          when (interactive.drawerFilter) {
            DrawerFilter.ALL -> allApps.filterNot { it.packageName in prefs.hiddenPackages }
            DrawerFilter.PINNED -> pinnedApps
            DrawerFilter.RECENT ->
              prefs.recentPackages.mapNotNull { pkg ->
                if (pkg in prefs.hiddenPackages) null else appByPkg[pkg]
              }
            DrawerFilter.HIDDEN -> allApps.filter { it.packageName in prefs.hiddenPackages }
          }

        val query = interactive.searchQuery.trim()
        val filteredDrawerApps =
          if (query.isEmpty()) {
            drawerSource
          } else {
            drawerSource.filter {
              it.label.contains(query, ignoreCase = true) ||
                it.packageName.contains(query, ignoreCase = true)
            }
          }

        LauncherUiState(
          isLoading = isLoading,
          allApps = allApps,
          pinnedApps = pinnedApps,
          dockApps = dockApps,
          filteredDrawerApps = filteredDrawerApps,
          preferences = prefs,
          batteryStatus = battery,
          isDefaultHome = isDefaultHome,
          isDrawerOpen = interactive.isDrawerOpen,
          focusSearchOnDrawerOpen = interactive.focusSearchOnDrawerOpen,
          isSettingsOpen = interactive.isSettingsOpen,
          searchQuery = interactive.searchQuery,
          drawerFilter = interactive.drawerFilter,
          selectedAppForActions = interactive.selectedAppForActions,
        )
      }
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = LauncherUiState(),
      )

  init {
    refreshApps()
    viewModelScope.launch {
      appsRepository.observePackageChanges().collect { refreshApps() }
    }
    viewModelScope.launch {
      combine(allAppsFlow, prefsRepository.preferencesFlow) { apps, prefs -> apps to prefs }
        .collect { (apps, prefs) ->
          if (apps.isNotEmpty() && !prefs.hasInitializedDefaults) {
            val defaultDock = selectSmartDockApps(apps)
            val defaultPinned =
              apps
                .filterNot { it.packageName in defaultDock }
                .take(8)
                .map { it.packageName }
            prefsRepository.seedInitialDefaults(pinned = defaultPinned, dock = defaultDock)
          }
        }
    }
  }

  private fun selectSmartDockApps(apps: List<InstalledApp>): List<String> {
    val preferredKeywords = listOf("dialer", "phone", "messaging", "sms", "chrome", "browser", "camera")
    val picked = mutableListOf<String>()
    for (keyword in preferredKeywords) {
      val match =
        apps.firstOrNull { app ->
          app.packageName !in picked &&
            (app.packageName.contains(keyword, ignoreCase = true) ||
              app.label.contains(keyword, ignoreCase = true))
        }
      if (match != null && picked.size < 4) {
        picked.add(match.packageName)
      }
    }
    if (picked.size < 4) {
      for (app in apps) {
        if (app.packageName !in picked) {
          picked.add(app.packageName)
          if (picked.size == 4) break
        }
      }
    }
    return picked
  }

  fun refreshApps() {
    viewModelScope.launch {
      isDefaultHomeFlow.value = appsRepository.isDefaultHomeLauncher()
      val loaded = appsRepository.loadInstalledApps()
      allAppsFlow.value = loaded
      isLoadingFlow.value = false
    }
  }

  fun refreshDefaultHomeStatus() {
    isDefaultHomeFlow.value = appsRepository.isDefaultHomeLauncher()
  }

  fun onHomePressed() {
    interactiveFlow.value =
      interactiveFlow.value.copy(
        isDrawerOpen = false,
        focusSearchOnDrawerOpen = false,
        isSettingsOpen = false,
        searchQuery = "",
        selectedAppForActions = null,
      )
  }

  fun openDrawer(focusSearch: Boolean = false) {
    interactiveFlow.value =
      interactiveFlow.value.copy(
        isDrawerOpen = true,
        focusSearchOnDrawerOpen = focusSearch,
        isSettingsOpen = false,
      )
  }

  fun closeDrawer() {
    interactiveFlow.value =
      interactiveFlow.value.copy(
        isDrawerOpen = false,
        focusSearchOnDrawerOpen = false,
        searchQuery = "",
        drawerFilter = DrawerFilter.ALL,
      )
  }

  fun openSettings() {
    interactiveFlow.value = interactiveFlow.value.copy(isSettingsOpen = true)
  }

  fun closeSettings() {
    interactiveFlow.value = interactiveFlow.value.copy(isSettingsOpen = false)
  }

  fun onSearchQueryChange(query: String) {
    interactiveFlow.value = interactiveFlow.value.copy(searchQuery = query)
  }

  fun onFilterSelected(filter: DrawerFilter) {
    interactiveFlow.value = interactiveFlow.value.copy(drawerFilter = filter)
  }

  fun showAppActions(app: InstalledApp) {
    interactiveFlow.value = interactiveFlow.value.copy(selectedAppForActions = app)
  }

  fun dismissAppActions() {
    interactiveFlow.value = interactiveFlow.value.copy(selectedAppForActions = null)
  }

  fun launchApp(app: InstalledApp) {
    val launched = appsRepository.launchApp(app)
    if (launched) {
      viewModelScope.launch { prefsRepository.recordAppLaunch(app.packageName) }
      if (interactiveFlow.value.isDrawerOpen) {
        closeDrawer()
      }
    }
  }

  fun togglePinHome(packageName: String) {
    viewModelScope.launch { prefsRepository.togglePinHome(packageName) }
    dismissAppActions()
  }

  fun togglePinDock(packageName: String) {
    viewModelScope.launch { prefsRepository.togglePinDock(packageName) }
    dismissAppActions()
  }

  fun toggleHideApp(packageName: String) {
    viewModelScope.launch { prefsRepository.toggleHideApp(packageName) }
    dismissAppActions()
  }

  fun openAppInfo(packageName: String) {
    appsRepository.openAppInfo(packageName)
    dismissAppActions()
  }

  fun uninstallApp(packageName: String) {
    appsRepository.uninstallApp(packageName)
    dismissAppActions()
  }

  fun openDefaultHomeSettings() {
    appsRepository.openHomeSettings()
  }

  fun searchWeb(query: String) {
    appsRepository.searchWeb(query)
    closeDrawer()
  }

  fun setWallpaperPreset(preset: WallpaperPreset) {
    viewModelScope.launch { prefsRepository.setWallpaperPreset(preset) }
  }

  fun onCustomWallpaperPicked(uri: Uri) {
    val context = getApplication<Application>().applicationContext
    runCatching {
      context.contentResolver.takePersistableUriPermission(
        uri,
        Intent.FLAG_GRANT_READ_URI_PERMISSION,
      )
    }
    viewModelScope.launch { prefsRepository.setCustomWallpaperUri(uri.toString()) }
  }

  fun setBackdropDim(dim: Float) {
    viewModelScope.launch { prefsRepository.setBackdropDim(dim) }
  }

  fun setDrawerLayout(mode: DrawerLayoutMode) {
    viewModelScope.launch { prefsRepository.setDrawerLayout(mode) }
  }

  fun setGridColumns(columns: Int) {
    viewModelScope.launch { prefsRepository.setGridColumns(columns) }
  }

  fun setIconShape(shape: IconShape) {
    viewModelScope.launch { prefsRepository.setIconShape(shape) }
  }

  fun setUse24HourClock(use24Hour: Boolean) {
    viewModelScope.launch { prefsRepository.setUse24HourClock(use24Hour) }
  }

  fun setShowHomeLabels(showLabels: Boolean) {
    viewModelScope.launch { prefsRepository.setShowHomeLabels(showLabels) }
  }
}
