package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.Android
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SearchOff
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.ApiKeySource
import com.example.data.AppCategory
import com.example.data.AssignmentSource
import com.example.data.InstalledApp
import com.example.ui.AppDrawerUiState
import com.example.ui.theme.ObsidianBackground
import com.example.ui.theme.ObsidianTopGlow

@Composable
fun AppDrawerScreen(
  uiState: AppDrawerUiState,
  onSearchQueryChange: (String) -> Unit,
  onSelectCategory: (AppCategory) -> Unit,
  onLaunchApp: (InstalledApp) -> Unit,
  onLongPressApp: (InstalledApp) -> Unit,
  onClassifyWithAi: () -> Unit,
  onOpenSettings: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val isSearching = uiState.searchQuery.isNotBlank()
  val activeBucketIndex = uiState.buckets
    .indexOfFirst { it.category == uiState.activeCategory }
    .coerceAtLeast(0)
  val activeAccent = uiState.activeCategory?.accentColor ?: MaterialTheme.colorScheme.primary

  Column(
    modifier = modifier
      .fillMaxSize()
      .background(
        Brush.verticalGradient(
          colors = listOf(ObsidianTopGlow, ObsidianBackground, ObsidianBackground),
        )
      ),
  ) {
    // Top Header Bar
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(start = 18.dp, end = 8.dp, top = 12.dp, bottom = 10.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.primaryContainer,
        modifier = Modifier.size(38.dp),
      ) {
        Box(contentAlignment = Alignment.Center) {
          Icon(
            imageVector = Icons.Rounded.AutoAwesome,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.secondary,
            modifier = Modifier.size(20.dp),
          )
        }
      }
      Spacer(Modifier.width(12.dp))
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = "Mi Cajón IA",
          style = MaterialTheme.typography.headlineMedium,
          color = MaterialTheme.colorScheme.onSurface,
        )
        Text(
          text = if (uiState.isLoading) "Escaneando aplicaciones..."
          else "${uiState.apps.size} apps · ${uiState.buckets.size} categorías",
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }

      if (uiState.isClassifyingWithAi) {
        Box(
          modifier = Modifier.size(48.dp),
          contentAlignment = Alignment.Center,
        ) {
          CircularProgressIndicator(
            modifier = Modifier.size(20.dp),
            strokeWidth = 2.dp,
            color = MaterialTheme.colorScheme.secondary,
          )
        }
      } else {
        IconButton(
          onClick = onClassifyWithAi,
          modifier = Modifier.testTag("drawer_ai_button"),
        ) {
          Icon(
            imageVector = Icons.Rounded.AutoAwesome,
            contentDescription = stringResource(R.string.action_ai_classify),
            tint = if (uiState.apiKeySource != ApiKeySource.NONE && uiState.toolsCount > 0) {
              MaterialTheme.colorScheme.secondary
            } else {
              MaterialTheme.colorScheme.onSurfaceVariant
            },
          )
        }
      }

      IconButton(
        onClick = onOpenSettings,
        modifier = Modifier.testTag("drawer_settings_button"),
      ) {
        Icon(
          imageVector = Icons.Outlined.Settings,
          contentDescription = stringResource(R.string.action_settings),
          tint = MaterialTheme.colorScheme.onSurface,
        )
      }
    }

    // Real-Time Search Bar
    Surface(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 16.dp),
      shape = RoundedCornerShape(16.dp),
      color = MaterialTheme.colorScheme.surfaceContainer,
      border = BorderStroke(
        width = 1.dp,
        color = if (isSearching) MaterialTheme.colorScheme.primary.copy(alpha = 0.6f)
        else MaterialTheme.colorScheme.outlineVariant,
      ),
    ) {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .height(50.dp)
          .padding(start = 14.dp, end = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Icon(
          imageVector = Icons.Rounded.Search,
          contentDescription = stringResource(R.string.action_search),
          tint = if (isSearching) MaterialTheme.colorScheme.primary
          else MaterialTheme.colorScheme.onSurfaceVariant,
          modifier = Modifier.size(20.dp),
        )
        Spacer(Modifier.width(10.dp))
        Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
          if (uiState.searchQuery.isEmpty()) {
            Text(
              text = "Buscar app por nombre o paquete...",
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.72f),
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }
          BasicTextField(
            value = uiState.searchQuery,
            onValueChange = onSearchQueryChange,
            singleLine = true,
            textStyle = MaterialTheme.typography.bodyMedium.copy(
              color = MaterialTheme.colorScheme.onSurface
            ),
            cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
            modifier = Modifier.fillMaxWidth().testTag("drawer_search_input"),
          )
        }
        if (uiState.searchQuery.isNotEmpty()) {
          IconButton(
            onClick = { onSearchQueryChange("") },
            modifier = Modifier.testTag("drawer_search_clear"),
          ) {
            Icon(
              imageVector = Icons.Rounded.Close,
              contentDescription = stringResource(R.string.action_clear_search),
              tint = MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = Modifier.size(18.dp),
            )
          }
        } else {
          Spacer(Modifier.width(10.dp))
        }
      }
    }

    Spacer(Modifier.height(10.dp))

    // Scrollable Category Tabs
    AnimatedVisibility(visible = !isSearching && uiState.buckets.isNotEmpty()) {
      ScrollableTabRow(
        selectedTabIndex = activeBucketIndex,
        containerColor = Color.Transparent,
        contentColor = MaterialTheme.colorScheme.onSurface,
        edgePadding = 16.dp,
        divider = {
          Box(
            modifier = Modifier
              .fillMaxWidth()
              .height(1.dp)
              .background(MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
          )
        },
        indicator = { tabPositions ->
          if (activeBucketIndex in tabPositions.indices) {
            TabRowDefaults.SecondaryIndicator(
              modifier = Modifier.tabIndicatorOffset(tabPositions[activeBucketIndex]),
              height = 3.dp,
              color = activeAccent,
            )
          }
        },
        modifier = Modifier.fillMaxWidth().testTag("drawer_category_tabs"),
      ) {
        uiState.buckets.forEachIndexed { index, bucket ->
          val selected = index == activeBucketIndex
          Tab(
            selected = selected,
            onClick = { onSelectCategory(bucket.category) },
            text = {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
              ) {
                Box(
                  modifier = Modifier
                    .size(7.dp)
                    .clip(CircleShape)
                    .background(
                      if (selected) bucket.category.accentColor
                      else bucket.category.accentColor.copy(alpha = 0.55f)
                    )
                )
                Text(
                  text = "${bucket.category.displayName} (${bucket.apps.size})",
                  style = MaterialTheme.typography.labelLarge.copy(
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                  ),
                  color = if (selected) MaterialTheme.colorScheme.onSurface
                  else MaterialTheme.colorScheme.onSurfaceVariant,
                  maxLines = 1,
                )
              }
            },
            modifier = Modifier.testTag("tab_${bucket.category.name.lowercase()}"),
          )
        }
      }
    }

    // Search results count header
    AnimatedVisibility(visible = isSearching) {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 18.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = "Resultados de búsqueda",
          style = MaterialTheme.typography.labelLarge,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
          text = "${uiState.visibleApps.size} encontradas",
          style = MaterialTheme.typography.labelMedium,
          color = MaterialTheme.colorScheme.primary,
        )
      }
    }

    // Main Content Area
    when {
      uiState.isLoading -> {
        Box(
          modifier = Modifier.weight(1f).fillMaxWidth(),
          contentAlignment = Alignment.Center,
        ) {
          Column(horizontalAlignment = Alignment.CenterHorizontally) {
            CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
            Spacer(Modifier.height(14.dp))
            Text(
              text = "Leyendo aplicaciones instaladas...",
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
      }

      uiState.visibleApps.isEmpty() -> {
        Box(
          modifier = Modifier.weight(1f).fillMaxWidth().padding(32.dp),
          contentAlignment = Alignment.Center,
        ) {
          Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Surface(
              shape = CircleShape,
              color = MaterialTheme.colorScheme.surfaceContainer,
              modifier = Modifier.size(68.dp),
            ) {
              Box(contentAlignment = Alignment.Center) {
                Icon(
                  imageVector = if (isSearching) Icons.Rounded.SearchOff else Icons.Rounded.Android,
                  contentDescription = null,
                  tint = MaterialTheme.colorScheme.onSurfaceVariant,
                  modifier = Modifier.size(34.dp),
                )
              }
            }
            Spacer(Modifier.height(14.dp))
            Text(
              text = if (isSearching) "Sin coincidencias" else "No se encontraron apps",
              style = MaterialTheme.typography.titleLarge,
              color = MaterialTheme.colorScheme.onSurface,
            )
            Spacer(Modifier.height(6.dp))
            Text(
              text = if (isSearching) "Prueba con otro nombre o borra el filtro de búsqueda."
              else "Pulsa el icono de Ajustes para reescanear el dispositivo.",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              textAlign = TextAlign.Center,
            )
          }
        }
      }

      else -> {
        LazyVerticalGrid(
          columns = GridCells.Fixed(4),
          modifier = Modifier
            .weight(1f)
            .fillMaxWidth()
            .testTag("drawer_apps_grid"),
          contentPadding = PaddingValues(
            start = 12.dp,
            end = 12.dp,
            top = 14.dp,
            bottom = 28.dp,
          ),
          horizontalArrangement = Arrangement.spacedBy(6.dp),
          verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
          items(
            items = uiState.visibleApps,
            key = { it.packageName },
          ) { app ->
            AppGridItem(
              app = app,
              icon = uiState.icons[app.packageName],
              showCategoryChip = isSearching,
              onClick = { onLaunchApp(app) },
              onLongClick = { onLongPressApp(app) },
            )
          }
        }
      }
    }

    // Subtle bottom hint bar
    if (!uiState.isLoading && uiState.apps.isNotEmpty()) {
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 16.dp, vertical = 6.dp),
        contentAlignment = Alignment.Center,
      ) {
        Text(
          text = "Mantén pulsada una app para cambiar su categoría",
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f),
          textAlign = TextAlign.Center,
        )
      }
    }
  }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun AppGridItem(
  app: InstalledApp,
  icon: ImageBitmap?,
  showCategoryChip: Boolean,
  onClick: () -> Unit,
  onLongClick: () -> Unit,
) {
  val haptic = LocalHapticFeedback.current

  Column(
    modifier = Modifier
      .fillMaxWidth()
      .clip(RoundedCornerShape(16.dp))
      .combinedClickable(
        onClick = onClick,
        onLongClick = {
          haptic.performHapticFeedback(HapticFeedbackType.LongPress)
          onLongClick()
        },
      )
      .padding(horizontal = 4.dp, vertical = 8.dp)
      .testTag("app_item_${app.packageName}"),
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    Box(
      modifier = Modifier.size(58.dp),
      contentAlignment = Alignment.Center,
    ) {
      Surface(
        modifier = Modifier.size(56.dp),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(
          width = 0.75.dp,
          color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f),
        ),
      ) {
        Box(contentAlignment = Alignment.Center) {
          if (icon != null) {
            Image(
              bitmap = icon,
              contentDescription = app.label,
              contentScale = ContentScale.Fit,
              modifier = Modifier.size(52.dp).clip(RoundedCornerShape(14.dp)),
            )
          } else {
            Icon(
              imageVector = Icons.Rounded.Android,
              contentDescription = app.label,
              tint = app.category.accentColor,
              modifier = Modifier.size(28.dp),
            )
          }
        }
      }

      // Subtle indicator badge for manual override or AI classification
      if (app.source != AssignmentSource.AUTO) {
        Box(
          modifier = Modifier
            .align(Alignment.BottomEnd)
            .size(14.dp)
            .clip(CircleShape)
            .background(ObsidianBackground)
            .padding(2.dp)
            .clip(CircleShape)
            .background(
              if (app.source == AssignmentSource.MANUAL) app.category.accentColor
              else MaterialTheme.colorScheme.secondary
            )
        )
      }
    }

    Spacer(Modifier.height(7.dp))
    Text(
      text = app.label,
      style = MaterialTheme.typography.labelMedium,
      color = MaterialTheme.colorScheme.onSurface,
      textAlign = TextAlign.Center,
      maxLines = 2,
      overflow = TextOverflow.Ellipsis,
      lineHeight = MaterialTheme.typography.labelMedium.lineHeight,
    )

    if (showCategoryChip) {
      Spacer(Modifier.height(3.dp))
      Text(
        text = app.category.displayName,
        style = MaterialTheme.typography.labelSmall,
        color = app.category.accentColor,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }
  }
}
