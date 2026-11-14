package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

private val DarkColorScheme =
  darkColorScheme(
    primary = CyanElectric,
    onPrimary = ObsidianDeep,
    primaryContainer = Color(0xFF0C4A6E),
    onPrimaryContainer = Color(0xFFE0F2FE),
    secondary = AmberGlow,
    onSecondary = ObsidianDeep,
    secondaryContainer = Color(0xFF7C2D12),
    onSecondaryContainer = Color(0xFFFFEDD5),
    tertiary = MintSignal,
    background = ObsidianDeep,
    onBackground = TextOnWallpaper,
    surface = MidnightSurface,
    onSurface = TextOnWallpaper,
    surfaceVariant = Color(0xFF1E293B),
    onSurfaceVariant = TextSecondaryOnWallpaper,
    outline = Color(0xFF334155),
    error = CoralAlert,
  )

private val LightColorScheme =
  lightColorScheme(
    primary = CyanMuted,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFE0F2FE),
    onPrimaryContainer = Color(0xFF0C4A6E),
    secondary = AmberGlow,
    onSecondary = Color.White,
    background = MistSurfaceLight,
    onBackground = InkPrimaryLight,
    surface = Color.White,
    onSurface = InkPrimaryLight,
    surfaceVariant = MistContainerLight,
    onSurfaceVariant = InkSecondaryLight,
    outline = Color(0xFFCBD5E1),
    error = Color(0xFFDC2626),
  )

@Composable
fun AuraLauncherTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  dynamicColor: Boolean = true,
  content: @Composable () -> Unit,
) {
  val colorScheme =
    when {
      dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
        val context = LocalContext.current
        if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
      }
      darkTheme -> DarkColorScheme
      else -> LightColorScheme
    }

  MaterialTheme(
    colorScheme = colorScheme,
    typography = AuraTypography,
    content = content,
  )
}
