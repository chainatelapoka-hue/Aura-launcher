package com.example.data

import android.content.BroadcastReceiver
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.content.pm.ResolveInfo
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.core.content.ContextCompat
import androidx.core.graphics.drawable.toBitmap
import java.util.concurrent.ConcurrentHashMap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.withContext

class InstalledAppsRepository(private val context: Context) {

  private val iconCache = ConcurrentHashMap<String, ImageBitmap>()

  suspend fun loadInstalledApps(forceRefreshIcons: Boolean = false): List<InstalledApp> =
    withContext(Dispatchers.IO) {
      if (forceRefreshIcons) {
        iconCache.clear()
      }
      val pm = context.packageManager
      val mainIntent =
        Intent(Intent.ACTION_MAIN, null).apply { addCategory(Intent.CATEGORY_LAUNCHER) }

      val resolveInfos: List<ResolveInfo> =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
          pm.queryIntentActivities(mainIntent, PackageManager.ResolveInfoFlags.of(0L))
        } else {
          @Suppress("DEPRECATION") pm.queryIntentActivities(mainIntent, 0)
        }

      val selfPackage = context.packageName
      val seenPackages = HashSet<String>()

      resolveInfos
        .asSequence()
        .filter { info ->
          val pkg = info.activityInfo?.packageName
          pkg != null && pkg != selfPackage && seenPackages.add(pkg)
        }
        .map { info ->
          val activityInfo = info.activityInfo
          val packageName = activityInfo.packageName
          val label =
            runCatching { info.loadLabel(pm).toString().trim() }
              .getOrNull()
              ?.takeIf { it.isNotEmpty() } ?: packageName

          val icon =
            iconCache[packageName]
              ?: runCatching {
                  val drawable = info.loadIcon(pm)
                  drawable.toBitmap(width = 128, height = 128).asImageBitmap().also {
                    iconCache[packageName] = it
                  }
                }
                .getOrNull()

          val appInfo = activityInfo.applicationInfo
          val isSystemApp =
            (appInfo.flags and ApplicationInfo.FLAG_SYSTEM) != 0 &&
              (appInfo.flags and ApplicationInfo.FLAG_UPDATED_SYSTEM_APP) == 0

          val installTime =
            runCatching {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                  pm.getPackageInfo(packageName, PackageManager.PackageInfoFlags.of(0L))
                    .firstInstallTime
                } else {
                  @Suppress("DEPRECATION") pm.getPackageInfo(packageName, 0).firstInstallTime
                }
              }
              .getOrDefault(0L)

          InstalledApp(
            packageName = packageName,
            activityName = activityInfo.name,
            label = label,
            icon = icon,
            isSystemApp = isSystemApp,
            firstInstallTime = installTime,
          )
        }
        .sortedBy { it.label.lowercase() }
        .toList()
    }

  fun observePackageChanges(): Flow<Unit> = callbackFlow {
    val receiver =
      object : BroadcastReceiver() {
        override fun onReceive(ctx: Context?, intent: Intent?) {
          val pkg = intent?.data?.schemeSpecificPart
          if (pkg != null) {
            iconCache.remove(pkg)
          }
          trySend(Unit)
        }
      }

    val filter =
      IntentFilter().apply {
        addAction(Intent.ACTION_PACKAGE_ADDED)
        addAction(Intent.ACTION_PACKAGE_REMOVED)
        addAction(Intent.ACTION_PACKAGE_CHANGED)
        addAction(Intent.ACTION_PACKAGE_REPLACED)
        addDataScheme("package")
      }

    ContextCompat.registerReceiver(
      context,
      receiver,
      filter,
      ContextCompat.RECEIVER_EXPORTED,
    )

    awaitClose { runCatching { context.unregisterReceiver(receiver) } }
  }

  fun isDefaultHomeLauncher(): Boolean {
    val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME)
    val resolved =
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        context.packageManager.resolveActivity(
          intent,
          PackageManager.ResolveInfoFlags.of(PackageManager.MATCH_DEFAULT_ONLY.toLong()),
        )
      } else {
        @Suppress("DEPRECATION")
        context.packageManager.resolveActivity(intent, PackageManager.MATCH_DEFAULT_ONLY)
      }
    return resolved?.activityInfo?.packageName == context.packageName
  }

  fun launchApp(app: InstalledApp): Boolean {
    val componentIntent =
      Intent(Intent.ACTION_MAIN).apply {
        addCategory(Intent.CATEGORY_LAUNCHER)
        component = ComponentName(app.packageName, app.activityName)
        flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED
      }
    return runCatching {
        context.startActivity(componentIntent)
        true
      }
      .getOrElse {
        val fallback = context.packageManager.getLaunchIntentForPackage(app.packageName)
        if (fallback != null) {
          fallback.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
          runCatching {
              context.startActivity(fallback)
              true
            }
            .getOrDefault(false)
        } else {
          false
        }
      }
  }

  fun openAppInfo(packageName: String) {
    val intent =
      Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
        data = Uri.fromParts("package", packageName, null)
        flags = Intent.FLAG_ACTIVITY_NEW_TASK
      }
    runCatching { context.startActivity(intent) }
  }

  fun uninstallApp(packageName: String) {
    val intent =
      Intent(Intent.ACTION_DELETE).apply {
        data = Uri.fromParts("package", packageName, null)
        flags = Intent.FLAG_ACTIVITY_NEW_TASK
      }
    runCatching { context.startActivity(intent) }
  }

  fun openHomeSettings() {
    val homeSettings =
      Intent(Settings.ACTION_HOME_SETTINGS).apply { flags = Intent.FLAG_ACTIVITY_NEW_TASK }
    runCatching { context.startActivity(homeSettings) }
      .onFailure {
        val fallback =
          Intent(Settings.ACTION_SETTINGS).apply { flags = Intent.FLAG_ACTIVITY_NEW_TASK }
        runCatching { context.startActivity(fallback) }
      }
  }

  fun searchWeb(query: String) {
    val trimmed = query.trim()
    if (trimmed.isEmpty()) return
    val webSearch =
      Intent(Intent.ACTION_WEB_SEARCH).apply {
        putExtra("query", trimmed)
        flags = Intent.FLAG_ACTIVITY_NEW_TASK
      }
    runCatching { context.startActivity(webSearch) }
      .onFailure {
        val browserIntent =
          Intent(
              Intent.ACTION_VIEW,
              Uri.parse("https://www.google.com/search?q=${Uri.encode(trimmed)}"),
            )
            .apply { flags = Intent.FLAG_ACTIVITY_NEW_TASK }
        runCatching { context.startActivity(browserIntent) }
      }
  }
}
