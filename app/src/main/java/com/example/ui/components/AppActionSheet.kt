package com.example.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.PushPin
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material.icons.rounded.ViewCarousel
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.IconShape
import com.example.data.InstalledApp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppActionSheet(
  app: InstalledApp,
  iconShape: IconShape,
  isPinnedToHome: Boolean,
  isPinnedToDock: Boolean,
  isHidden: Boolean,
  onDismiss: () -> Unit,
  onTogglePinHome: () -> Unit,
  onTogglePinDock: () -> Unit,
  onToggleHide: () -> Unit,
  onOpenAppInfo: () -> Unit,
  onUninstall: () -> Unit,
) {
  ModalBottomSheet(
    onDismissRequest = onDismiss,
    containerColor = MaterialTheme.colorScheme.surface,
    contentColor = MaterialTheme.colorScheme.onSurface,
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().navigationBarsPadding().padding(bottom = 16.dp)
    ) {
      Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        AppIconBadge(app = app, shape = iconShape.toComposeShape(), size = 48.dp)
        Spacer(modifier = Modifier.width(16.dp))
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = app.label,
            style = MaterialTheme.typography.titleMedium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
          Text(
            text = app.packageName,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }
      }

      HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

      AppActionRow(
        icon = if (isPinnedToHome) Icons.Rounded.PushPin else Icons.Outlined.PushPin,
        label =
          stringResource(
            if (isPinnedToHome) R.string.unpin_from_home else R.string.pin_to_home
          ),
        onClick = onTogglePinHome,
        testTag = "action_pin_home",
      )

      AppActionRow(
        icon = Icons.Rounded.ViewCarousel,
        label =
          stringResource(
            if (isPinnedToDock) R.string.unpin_from_dock else R.string.pin_to_dock
          ),
        onClick = onTogglePinDock,
        testTag = "action_pin_dock",
      )

      AppActionRow(
        icon = if (isHidden) Icons.Outlined.Visibility else Icons.Outlined.VisibilityOff,
        label = stringResource(if (isHidden) R.string.unhide_app else R.string.hide_app),
        onClick = onToggleHide,
        testTag = "action_toggle_hide",
      )

      AppActionRow(
        icon = Icons.Outlined.Info,
        label = stringResource(R.string.app_info),
        onClick = onOpenAppInfo,
        testTag = "action_app_info",
      )

      if (!app.isSystemApp) {
        AppActionRow(
          icon = Icons.Outlined.DeleteOutline,
          label = stringResource(R.string.uninstall_app),
          tint = MaterialTheme.colorScheme.error,
          onClick = onUninstall,
          testTag = "action_uninstall",
        )
      }

      Spacer(modifier = Modifier.height(8.dp))
    }
  }
}

@Composable
private fun AppActionRow(
  icon: ImageVector,
  label: String,
  onClick: () -> Unit,
  testTag: String,
  tint: Color = MaterialTheme.colorScheme.onSurface,
) {
  Row(
    modifier =
      Modifier.fillMaxWidth()
        .minimumInteractiveComponentSize()
        .clickable(onClick = onClick)
        .padding(horizontal = 24.dp, vertical = 14.dp)
        .testTag(testTag),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Icon(
      imageVector = icon,
      contentDescription = null,
      tint = tint,
      modifier = Modifier.size(22.dp),
    )
    Spacer(modifier = Modifier.width(16.dp))
    Text(
      text = label,
      style = MaterialTheme.typography.bodyLarge,
      color = tint,
    )
  }
}
