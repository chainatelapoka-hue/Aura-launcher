package com.example.ui.components

import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.PhotoLibrary
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.ViewAgenda
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.DrawerLayoutMode
import com.example.data.IconShape
import com.example.data.WallpaperPreset
import com.example.ui.LauncherUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsSheet(
  uiState: LauncherUiState,
  onDismiss: () -> Unit,
  onOpenDefaultHomeSettings: () -> Unit,
  onSelectWallpaperPreset: (WallpaperPreset) -> Unit,
  onCustomWallpaperPicked: (Uri) -> Unit,
  onBackdropDimChange: (Float) -> Unit,
  onDrawerLayoutChange: (DrawerLayoutMode) -> Unit,
  onGridColumnsChange: (Int) -> Unit,
  onIconShapeChange: (IconShape) -> Unit,
  onUse24HourClockChange: (Boolean) -> Unit,
  onShowHomeLabelsChange: (Boolean) -> Unit,
) {
  BackHandler(enabled = uiState.isSettingsOpen) { onDismiss() }

  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
  val prefs = uiState.preferences

  val photoPickerLauncher =
    rememberLauncherForActivityResult(
      contract = ActivityResultContracts.PickVisualMedia(),
      onResult = { uri ->
        if (uri != null) {
          onCustomWallpaperPicked(uri)
        }
      },
    )

  ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = sheetState,
    containerColor = MaterialTheme.colorScheme.surface,
    contentColor = MaterialTheme.colorScheme.onSurface,
  ) {
    Column(
      modifier =
        Modifier.fillMaxWidth()
          .verticalScroll(rememberScrollState())
          .navigationBarsPadding()
          .padding(horizontal = 20.dp)
          .padding(bottom = 24.dp)
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = stringResource(R.string.settings),
          style = MaterialTheme.typography.headlineMedium,
        )
        TextButton(
          onClick = onDismiss,
          modifier = Modifier.minimumInteractiveComponentSize().testTag("settings_done_button"),
        ) {
          Text(stringResource(R.string.done))
        }
      }

      Spacer(modifier = Modifier.height(12.dp))

      // Default Launcher Card
      Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Row(
          modifier = Modifier.padding(16.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Icon(
            imageVector =
              if (uiState.isDefaultHome) Icons.Rounded.CheckCircle else Icons.Outlined.Home,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(28.dp),
          )
          Spacer(modifier = Modifier.width(12.dp))
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = stringResource(R.string.default_launcher_title),
              style = MaterialTheme.typography.titleMedium,
            )
            Text(
              text =
                stringResource(
                  if (uiState.isDefaultHome) R.string.default_launcher_active
                  else R.string.default_launcher_inactive
                ),
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
          Spacer(modifier = Modifier.width(8.dp))
          Button(
            onClick = onOpenDefaultHomeSettings,
            modifier = Modifier.minimumInteractiveComponentSize().testTag("set_default_home_button"),
          ) {
            Text(stringResource(R.string.set_default))
          }
        }
      }

      Spacer(modifier = Modifier.height(20.dp))

      // Wallpaper & Backdrop
      Text(
        text = stringResource(R.string.wallpaper_style),
        style = MaterialTheme.typography.titleMedium,
      )
      Spacer(modifier = Modifier.height(10.dp))

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        WallpaperPreviewTile(
          label = "Aurora",
          selected = prefs.wallpaperPreset == WallpaperPreset.AURORA,
          onClick = { onSelectWallpaperPreset(WallpaperPreset.AURORA) },
          modifier = Modifier.weight(1f).testTag("wallpaper_aurora"),
        ) {
          Image(
            painter = painterResource(id = R.drawable.img_wallpaper_aurora),
            contentDescription = "Aurora wallpaper",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
          )
        }

        WallpaperPreviewTile(
          label = "Dunes",
          selected = prefs.wallpaperPreset == WallpaperPreset.DUNES,
          onClick = { onSelectWallpaperPreset(WallpaperPreset.DUNES) },
          modifier = Modifier.weight(1f).testTag("wallpaper_dunes"),
        ) {
          Image(
            painter = painterResource(id = R.drawable.img_wallpaper_dunes),
            contentDescription = "Dunes wallpaper",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
          )
        }

        WallpaperPreviewTile(
          label = "Obsidian",
          selected = prefs.wallpaperPreset == WallpaperPreset.OBSIDIAN_MESH,
          onClick = { onSelectWallpaperPreset(WallpaperPreset.OBSIDIAN_MESH) },
          modifier = Modifier.weight(1f).testTag("wallpaper_obsidian"),
        ) {
          Box(
            modifier =
              Modifier.fillMaxSize()
                .background(
                  Brush.linearGradient(
                    colors = listOf(Color(0xFF0E1528), Color(0xFF0C4A6E), Color(0xFF7C2D12))
                  )
                )
          )
        }

        WallpaperPreviewTile(
          label = stringResource(R.string.pick_custom_photo),
          selected = prefs.wallpaperPreset == WallpaperPreset.CUSTOM_PHOTO,
          onClick = {
            photoPickerLauncher.launch(
              PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
            )
          },
          modifier = Modifier.weight(1f).testTag("wallpaper_pick_photo"),
        ) {
          Box(
            modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.surfaceVariant),
            contentAlignment = Alignment.Center,
          ) {
            Icon(
              imageVector = Icons.Outlined.PhotoLibrary,
              contentDescription = stringResource(R.string.pick_custom_photo),
              tint = MaterialTheme.colorScheme.primary,
            )
          }
        }
      }

      Spacer(modifier = Modifier.height(14.dp))

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Text(
          text = stringResource(R.string.backdrop_dim),
          style = MaterialTheme.typography.bodyLarge,
        )
        Text(
          text = "${(prefs.backdropDim * 100).toInt()}%",
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.primary,
        )
      }
      Slider(
        value = prefs.backdropDim,
        onValueChange = onBackdropDimChange,
        valueRange = 0f..0.75f,
        modifier = Modifier.fillMaxWidth().testTag("backdrop_dim_slider"),
      )

      Spacer(modifier = Modifier.height(16.dp))

      // App Drawer Layout
      Text(
        text = stringResource(R.string.drawer_layout),
        style = MaterialTheme.typography.titleMedium,
      )
      Spacer(modifier = Modifier.height(8.dp))

      SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
        SegmentedButton(
          selected = prefs.drawerLayout == DrawerLayoutMode.GRID,
          onClick = { onDrawerLayoutChange(DrawerLayoutMode.GRID) },
          shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
          icon = {
            Icon(Icons.Rounded.GridView, contentDescription = null, modifier = Modifier.size(18.dp))
          },
          modifier = Modifier.testTag("layout_grid_button"),
        ) {
          Text(stringResource(R.string.layout_grid))
        }
        SegmentedButton(
          selected = prefs.drawerLayout == DrawerLayoutMode.LIST,
          onClick = { onDrawerLayoutChange(DrawerLayoutMode.LIST) },
          shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
          icon = {
            Icon(Icons.Rounded.ViewAgenda, contentDescription = null, modifier = Modifier.size(18.dp))
          },
          modifier = Modifier.testTag("layout_list_button"),
        ) {
          Text(stringResource(R.string.layout_list))
        }
      }

      Spacer(modifier = Modifier.height(16.dp))

      // Grid Columns
      Text(
        text = stringResource(R.string.grid_columns),
        style = MaterialTheme.typography.titleMedium,
      )
      Spacer(modifier = Modifier.height(6.dp))
      Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        listOf(3, 4, 5).forEach { cols ->
          FilterChip(
            selected = prefs.gridColumns == cols,
            onClick = { onGridColumnsChange(cols) },
            label = { Text("$cols") },
            modifier = Modifier.testTag("columns_chip_$cols"),
          )
        }
      }

      Spacer(modifier = Modifier.height(16.dp))

      // Icon Shape
      Text(
        text = stringResource(R.string.icon_shape),
        style = MaterialTheme.typography.titleMedium,
      )
      Spacer(modifier = Modifier.height(6.dp))
      Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        val shapes =
          listOf(
            IconShape.SQUIRCLE to R.string.shape_squircle,
            IconShape.CIRCLE to R.string.shape_circle,
            IconShape.ROUNDED_SQUARE to R.string.shape_rounded,
          )
        shapes.forEach { (shape, labelRes) ->
          FilterChip(
            selected = prefs.iconShape == shape,
            onClick = { onIconShapeChange(shape) },
            label = { Text(stringResource(labelRes)) },
            modifier = Modifier.testTag("shape_chip_${shape.name.lowercase()}"),
          )
        }
      }

      Spacer(modifier = Modifier.height(16.dp))

      // Toggles
      Row(
        modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize().padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = stringResource(R.string.clock_format),
          style = MaterialTheme.typography.bodyLarge,
        )
        Switch(
          checked = prefs.use24HourClock,
          onCheckedChange = onUse24HourClockChange,
          modifier = Modifier.testTag("clock_24h_switch"),
        )
      }

      Row(
        modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize().padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = stringResource(R.string.show_app_labels),
          style = MaterialTheme.typography.bodyLarge,
        )
        Switch(
          checked = prefs.showHomeLabels,
          onCheckedChange = onShowHomeLabelsChange,
          modifier = Modifier.testTag("show_labels_switch"),
        )
      }
    }
  }
}

@Composable
private fun WallpaperPreviewTile(
  label: String,
  selected: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  content: @Composable () -> Unit,
) {
  Column(
    modifier = modifier,
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    Box(
      modifier =
        Modifier.fillMaxWidth()
          .height(78.dp)
          .clip(RoundedCornerShape(14.dp))
          .border(
            width = if (selected) 2.5.dp else 1.dp,
            color =
              if (selected) MaterialTheme.colorScheme.primary
              else MaterialTheme.colorScheme.outline,
            shape = RoundedCornerShape(14.dp),
          )
          .clickable(onClick = onClick)
    ) {
      content()
    }
    Spacer(modifier = Modifier.height(4.dp))
    Text(
      text = label,
      style = MaterialTheme.typography.labelSmall,
      color =
        if (selected) MaterialTheme.colorScheme.primary
        else MaterialTheme.colorScheme.onSurfaceVariant,
      maxLines = 1,
    )
  }
}
