package com.example.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SearchOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.DrawerFilter
import com.example.data.DrawerLayoutMode
import com.example.data.InstalledApp
import com.example.ui.LauncherUiState
import com.example.ui.theme.CyanElectric
import com.example.ui.theme.ObsidianDeep
import com.example.ui.theme.SlateGlass
import com.example.ui.theme.TextOnWallpaper
import com.example.ui.theme.TextSecondaryOnWallpaper

@Composable
fun AppDrawerOverlay(
  uiState: LauncherUiState,
  onClose: () -> Unit,
  onSearchQueryChange: (String) -> Unit,
  onFilterSelected: (DrawerFilter) -> Unit,
  onLaunchApp: (InstalledApp) -> Unit,
  onAppLongPress: (InstalledApp) -> Unit,
  onSearchWeb: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  BackHandler(enabled = uiState.isDrawerOpen) { onClose() }

  val focusRequester = remember { FocusRequester() }
  LaunchedEffect(uiState.focusSearchOnDrawerOpen) {
    if (uiState.focusSearchOnDrawerOpen) {
      focusRequester.requestFocus()
    }
  }

  val prefs = uiState.preferences

  BoxWithConstraints(
    modifier =
      modifier
        .fillMaxSize()
        .background(ObsidianDeep.copy(alpha = 0.90f))
        .statusBarsPadding()
        .navigationBarsPadding()
        .imePadding()
  ) {
    val isWideScreen = maxWidth >= 600.dp
    val effectiveColumns =
      if (isWideScreen) (prefs.gridColumns + 2).coerceAtMost(7) else prefs.gridColumns

    Column(
      modifier =
        Modifier.fillMaxSize()
          .padding(horizontal = if (isWideScreen) 32.dp else 16.dp, vertical = 10.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      Column(modifier = Modifier.fillMaxWidth().widthIn(max = 760.dp).fillMaxSize()) {
        // Search Bar + Close Drawer Button
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          OutlinedTextField(
            value = uiState.searchQuery,
            onValueChange = onSearchQueryChange,
            placeholder = {
              Text(
                text = stringResource(R.string.search_apps_hint),
                color = TextSecondaryOnWallpaper,
              )
            },
            leadingIcon = {
              Icon(
                imageVector = Icons.Rounded.Search,
                contentDescription = null,
                tint = CyanElectric,
              )
            },
            trailingIcon = {
              if (uiState.searchQuery.isNotEmpty()) {
                IconButton(
                  onClick = { onSearchQueryChange("") },
                  modifier = Modifier.testTag("clear_search_button"),
                ) {
                  Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = stringResource(R.string.clear_search),
                    tint = TextSecondaryOnWallpaper,
                  )
                }
              }
            },
            singleLine = true,
            shape = CircleShape,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            keyboardActions =
              KeyboardActions(
                onSearch = {
                  val firstMatch = uiState.filteredDrawerApps.firstOrNull()
                  if (firstMatch != null) {
                    onLaunchApp(firstMatch)
                  } else if (uiState.searchQuery.isNotBlank()) {
                    onSearchWeb(uiState.searchQuery)
                  }
                }
              ),
            colors =
              OutlinedTextFieldDefaults.colors(
                focusedContainerColor = SlateGlass,
                unfocusedContainerColor = SlateGlass,
                focusedBorderColor = CyanElectric,
                unfocusedBorderColor = Color.White.copy(alpha = 0.2f),
                focusedTextColor = TextOnWallpaper,
                unfocusedTextColor = TextOnWallpaper,
                cursorColor = CyanElectric,
              ),
            modifier =
              Modifier.weight(1f)
                .focusRequester(focusRequester)
                .testTag("drawer_search_input"),
          )

          IconButton(
            onClick = onClose,
            modifier =
              Modifier.size(48.dp)
                .clip(CircleShape)
                .background(SlateGlass)
                .border(0.75.dp, Color.White.copy(alpha = 0.16f), CircleShape)
                .testTag("close_drawer_button"),
          ) {
            Icon(
              imageVector = Icons.Rounded.KeyboardArrowDown,
              contentDescription = stringResource(R.string.close_app_drawer),
              tint = TextOnWallpaper,
            )
          }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Filter Chips Row
        LazyRow(
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          modifier = Modifier.fillMaxWidth(),
        ) {
          val filters =
            listOf(
              DrawerFilter.ALL to R.string.all_apps,
              DrawerFilter.PINNED to R.string.pinned_apps,
              DrawerFilter.RECENT to R.string.recent_apps,
              DrawerFilter.HIDDEN to R.string.hidden_apps,
            )
          items(filters, key = { it.first.name }) { (filter, labelRes) ->
            val selected = uiState.drawerFilter == filter
            FilterChip(
              selected = selected,
              onClick = { onFilterSelected(filter) },
              label = { Text(stringResource(labelRes)) },
              colors =
                FilterChipDefaults.filterChipColors(
                  selectedContainerColor = CyanElectric.copy(alpha = 0.22f),
                  selectedLabelColor = CyanElectric,
                  containerColor = SlateGlass,
                  labelColor = TextSecondaryOnWallpaper,
                ),
              border =
                FilterChipDefaults.filterChipBorder(
                  enabled = true,
                  selected = selected,
                  borderColor = Color.White.copy(alpha = 0.15f),
                  selectedBorderColor = CyanElectric.copy(alpha = 0.7f),
                ),
              modifier = Modifier.testTag("filter_chip_${filter.name.lowercase()}"),
            )
          }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Apps Grid / List or Empty State
        if (uiState.filteredDrawerApps.isEmpty()) {
          DrawerEmptyState(
            query = uiState.searchQuery,
            filter = uiState.drawerFilter,
            onSearchWeb = { onSearchWeb(uiState.searchQuery) },
            modifier = Modifier.weight(1f).fillMaxWidth(),
          )
        } else if (prefs.drawerLayout == DrawerLayoutMode.GRID) {
          LazyVerticalGrid(
            columns = GridCells.Fixed(effectiveColumns),
            contentPadding = PaddingValues(vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.weight(1f).fillMaxWidth().testTag("drawer_apps_grid"),
          ) {
            items(items = uiState.filteredDrawerApps, key = { it.packageName }) { app ->
              AppGridTile(
                app = app,
                iconShape = prefs.iconShape,
                showLabel = true,
                onClick = { onLaunchApp(app) },
                onLongClick = { onAppLongPress(app) },
                testTagPrefix = "drawer_app",
              )
            }
          }
        } else {
          val grouped =
            remember(uiState.filteredDrawerApps, uiState.drawerFilter) {
              if (uiState.drawerFilter == DrawerFilter.RECENT) {
                mapOf("" to uiState.filteredDrawerApps)
              } else {
                uiState.filteredDrawerApps.groupBy { app ->
                  val first = app.label.firstOrNull()?.uppercaseChar()
                  if (first != null && first.isLetter()) first.toString() else "#"
                }
              }
            }

          LazyColumn(
            contentPadding = PaddingValues(vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
            modifier = Modifier.weight(1f).fillMaxWidth().testTag("drawer_apps_list"),
          ) {
            grouped.forEach { (header, appsInSection) ->
              if (header.isNotEmpty()) {
                item(key = "header_$header") {
                  Text(
                    text = header,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = CyanElectric,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                  )
                }
              }
              items(items = appsInSection, key = { it.packageName }) { app ->
                AppListRow(
                  app = app,
                  iconShape = prefs.iconShape,
                  onClick = { onLaunchApp(app) },
                  onLongClick = { onAppLongPress(app) },
                )
              }
            }
          }
        }
      }
    }
  }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun AppListRow(
  app: InstalledApp,
  iconShape: com.example.data.IconShape,
  onClick: () -> Unit,
  onLongClick: () -> Unit,
) {
  val haptic = LocalHapticFeedback.current
  val interactionSource = remember { MutableInteractionSource() }

  Row(
    modifier =
      Modifier.fillMaxWidth()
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
        .padding(horizontal = 12.dp, vertical = 8.dp)
        .testTag("drawer_list_app_${app.packageName}"),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    AppIconBadge(app = app, shape = iconShape.toComposeShape(), size = 44.dp)
    Spacer(modifier = Modifier.width(14.dp))
    Text(
      text = app.label,
      style = MaterialTheme.typography.titleMedium,
      color = TextOnWallpaper,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
      modifier = Modifier.weight(1f),
    )
  }
}

@Composable
private fun DrawerEmptyState(
  query: String,
  filter: DrawerFilter,
  onSearchWeb: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Column(
    modifier = modifier.padding(24.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.Center,
  ) {
    Icon(
      imageVector = Icons.Rounded.SearchOff,
      contentDescription = null,
      tint = TextSecondaryOnWallpaper,
      modifier = Modifier.size(44.dp),
    )
    Spacer(modifier = Modifier.height(12.dp))
    Text(
      text =
        if (filter == DrawerFilter.HIDDEN && query.isBlank()) {
          stringResource(R.string.empty_hidden_hint)
        } else {
          stringResource(R.string.no_apps_found)
        },
      style = MaterialTheme.typography.bodyLarge,
      color = TextSecondaryOnWallpaper,
      textAlign = TextAlign.Center,
    )
    if (query.isNotBlank()) {
      Spacer(modifier = Modifier.height(18.dp))
      Button(
        onClick = onSearchWeb,
        colors =
          ButtonDefaults.buttonColors(
            containerColor = CyanElectric,
            contentColor = ObsidianDeep,
          ),
        modifier = Modifier.minimumInteractiveComponentSize().testTag("search_web_button"),
      ) {
        Icon(
          imageVector = Icons.Rounded.Public,
          contentDescription = null,
          modifier = Modifier.size(18.dp),
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(text = stringResource(R.string.search_web_for, query.trim()))
      }
    }
  }
}
