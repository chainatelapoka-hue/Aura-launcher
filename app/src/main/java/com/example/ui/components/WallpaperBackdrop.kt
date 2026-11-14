package com.example.ui.components

import android.net.Uri
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import coil.compose.AsyncImage
import com.example.R
import com.example.data.WallpaperPreset

@Composable
fun WallpaperBackdrop(
  preset: WallpaperPreset,
  customWallpaperUri: String?,
  dimAmount: Float,
  modifier: Modifier = Modifier,
) {
  Box(modifier = modifier.fillMaxSize()) {
    when {
      preset == WallpaperPreset.CUSTOM_PHOTO && !customWallpaperUri.isNullOrBlank() -> {
        AsyncImage(
          model = Uri.parse(customWallpaperUri),
          contentDescription = null,
          contentScale = ContentScale.Crop,
          modifier = Modifier.fillMaxSize(),
        )
      }
      preset == WallpaperPreset.DUNES -> {
        Image(
          painter = painterResource(id = R.drawable.img_wallpaper_dunes),
          contentDescription = null,
          contentScale = ContentScale.Crop,
          modifier = Modifier.fillMaxSize(),
        )
      }
      preset == WallpaperPreset.OBSIDIAN_MESH -> {
        ObsidianMeshWallpaper(modifier = Modifier.fillMaxSize())
      }
      else -> {
        Image(
          painter = painterResource(id = R.drawable.img_wallpaper_aurora),
          contentDescription = null,
          contentScale = ContentScale.Crop,
          modifier = Modifier.fillMaxSize(),
        )
      }
    }

    // Legibility gradient scrim controlled by user dim preference
    Box(
      modifier =
        Modifier.fillMaxSize()
          .background(
            Brush.verticalGradient(
              colors =
                listOf(
                  Color.Black.copy(alpha = (dimAmount + 0.15f).coerceIn(0f, 0.9f)),
                  Color.Black.copy(alpha = dimAmount.coerceIn(0f, 0.85f)),
                  Color.Black.copy(alpha = (dimAmount + 0.25f).coerceIn(0f, 0.92f)),
                )
            )
          )
    )
  }
}

@Composable
private fun ObsidianMeshWallpaper(modifier: Modifier = Modifier) {
  Canvas(modifier = modifier) {
    drawRect(
      brush =
        Brush.verticalGradient(
          colors = listOf(Color(0xFF060913), Color(0xFF0E1528), Color(0xFF0A0E1B))
        )
    )
    drawCircle(
      brush =
        Brush.radialGradient(
          colors = listOf(Color(0x6638BDF8), Color.Transparent),
          center = Offset(size.width * 0.22f, size.height * 0.25f),
          radius = size.maxDimension * 0.45f,
        ),
      radius = size.maxDimension * 0.45f,
      center = Offset(size.width * 0.22f, size.height * 0.25f),
    )
    drawCircle(
      brush =
        Brush.radialGradient(
          colors = listOf(Color(0x55FB923C), Color.Transparent),
          center = Offset(size.width * 0.82f, size.height * 0.68f),
          radius = size.maxDimension * 0.5f,
        ),
      radius = size.maxDimension * 0.5f,
      center = Offset(size.width * 0.82f, size.height * 0.68f),
    )
  }
}
