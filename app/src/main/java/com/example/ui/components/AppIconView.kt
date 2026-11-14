package com.example.ui.components

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.data.IconShape
import com.example.data.InstalledApp
import com.example.ui.theme.TextOnWallpaper

fun IconShape.toComposeShape(): Shape =
  when (this) {
    IconShape.CIRCLE -> CircleShape
    IconShape.SQUIRCLE -> RoundedCornerShape(28)
    IconShape.ROUNDED_SQUARE -> RoundedCornerShape(16)
  }

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun AppGridTile(
  app: InstalledApp,
  iconShape: IconShape,
  showLabel: Boolean,
  onClick: () -> Unit,
  onLongClick: () -> Unit,
  modifier: Modifier = Modifier,
  iconSize: Dp = 54.dp,
  testTagPrefix: String = "app_tile",
) {
  val haptic = LocalHapticFeedback.current
  val interactionSource = remember { MutableInteractionSource() }
  val shape = iconShape.toComposeShape()

  Column(
    modifier =
      modifier
        .minimumInteractiveComponentSize()
        .clip(RoundedCornerShape(16.dp))
        .combinedClickable(
          interactionSource = interactionSource,
          indication = ripple(bounded = true, color = Color.White),
          onClick = onClick,
          onLongClick = {
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
            onLongClick()
          },
        )
        .padding(vertical = 8.dp, horizontal = 4.dp)
        .testTag("${testTagPrefix}_${app.packageName}"),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.Center,
  ) {
    AppIconBadge(
      app = app,
      shape = shape,
      size = iconSize,
    )
    if (showLabel) {
      Spacer(modifier = Modifier.height(6.dp))
      Text(
        text = app.label,
        style = MaterialTheme.typography.labelMedium,
        color = TextOnWallpaper,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        textAlign = TextAlign.Center,
        modifier = Modifier.widthIn(max = 80.dp),
      )
    }
  }
}

@Composable
fun AppIconBadge(
  app: InstalledApp,
  shape: Shape,
  size: Dp,
  modifier: Modifier = Modifier,
) {
  Box(
    modifier =
      modifier
        .size(size)
        .clip(shape)
        .background(Color.White.copy(alpha = 0.12f))
        .border(width = 0.75.dp, color = Color.White.copy(alpha = 0.2f), shape = shape),
    contentAlignment = Alignment.Center,
  ) {
    if (app.icon != null) {
      Image(
        bitmap = app.icon,
        contentDescription = app.label,
        contentScale = ContentScale.Crop,
        modifier = Modifier.size(size),
      )
    } else {
      Icon(
        imageVector = Icons.Rounded.Apps,
        contentDescription = app.label,
        tint = TextOnWallpaper,
        modifier = Modifier.size(size * 0.55f),
      )
    }
  }
}
