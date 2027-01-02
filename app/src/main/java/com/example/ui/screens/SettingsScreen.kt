package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.FileDownload
import androidx.compose.material.icons.outlined.FileUpload
import androidx.compose.material.icons.outlined.Key
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.RestartAlt
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.ApiKeySource
import com.example.ui.AppDrawerUiState
import com.example.ui.theme.ObsidianBackground
import com.example.ui.theme.ObsidianTopGlow

@Composable
fun SettingsScreen(
  uiState: AppDrawerUiState,
  onBack: () -> Unit,
  onExportSaf: () -> Unit,
  onSaveToDownloads: () -> Unit,
  onImportSaf: () -> Unit,
  onSaveApiKey: (String) -> Unit,
  onClassifyWithAi: () -> Unit,
  onRescanApps: () -> Unit,
  onResetManualCategories: () -> Unit,
  modifier: Modifier = Modifier,
) {
  BackHandler(onBack = onBack)

  var apiKeyInput by remember(uiState.userApiKey) { mutableStateOf(uiState.userApiKey) }
  var showApiKey by remember { mutableStateOf(false) }
  var showResetConfirm by remember { mutableStateOf(false) }

  Column(
    modifier = modifier
      .fillMaxSize()
      .background(
        Brush.verticalGradient(
          colors = listOf(ObsidianTopGlow, ObsidianBackground, ObsidianBackground),
        )
      ),
  ) {
    // Header
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(start = 6.dp, end = 16.dp, top = 8.dp, bottom = 8.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      IconButton(
        onClick = onBack,
        modifier = Modifier.testTag("settings_back_button"),
      ) {
        Icon(
          imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
          contentDescription = stringResource(R.string.action_back),
          tint = MaterialTheme.colorScheme.onSurface,
        )
      }
      Spacer(Modifier.width(4.dp))
      Text(
        text = "Ajustes",
        style = MaterialTheme.typography.headlineMedium,
        color = MaterialTheme.colorScheme.onSurface,
      )
    }

    Column(
      modifier = Modifier
        .fillMaxSize()
        .verticalScroll(rememberScrollState())
        .padding(horizontal = 16.dp, vertical = 8.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      // Stats Row
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        StatCard(
          value = uiState.apps.size.toString(),
          label = "Apps",
          modifier = Modifier.weight(1f),
        )
        StatCard(
          value = uiState.manualCount.toString(),
          label = "Manuales",
          modifier = Modifier.weight(1f),
        )
        StatCard(
          value = uiState.aiCount.toString(),
          label = "Con IA",
          modifier = Modifier.weight(1f),
        )
      }

      // Backup Anti-Reseteo Section
      SectionCard(
        title = "Copia de seguridad anti-reseteo",
        subtitle = "Guarda o restaura las categorías personalizadas de cada paquete en formato JSON.",
      ) {
        Button(
          onClick = onExportSaf,
          enabled = !uiState.isBackupBusy,
          shape = RoundedCornerShape(14.dp),
          modifier = Modifier
            .fillMaxWidth()
            .height(50.dp)
            .testTag("settings_export_json_button"),
        ) {
          Icon(Icons.Outlined.FileDownload, contentDescription = null, modifier = Modifier.size(19.dp))
          Spacer(Modifier.width(8.dp))
          Text(stringResource(R.string.action_export_json))
        }

        OutlinedButton(
          onClick = onSaveToDownloads,
          enabled = !uiState.isBackupBusy,
          shape = RoundedCornerShape(14.dp),
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
          modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
            .testTag("settings_save_downloads_button"),
        ) {
          Icon(Icons.Outlined.Download, contentDescription = null, modifier = Modifier.size(18.dp))
          Spacer(Modifier.width(8.dp))
          Text(stringResource(R.string.action_save_downloads))
        }

        OutlinedButton(
          onClick = onImportSaf,
          enabled = !uiState.isBackupBusy,
          shape = RoundedCornerShape(14.dp),
          colors = ButtonDefaults.outlinedButtonColors(
            contentColor = MaterialTheme.colorScheme.secondary
          ),
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.5f)),
          modifier = Modifier
            .fillMaxWidth()
            .height(50.dp)
            .testTag("settings_import_json_button"),
        ) {
          Icon(Icons.Outlined.FileUpload, contentDescription = null, modifier = Modifier.size(19.dp))
          Spacer(Modifier.width(8.dp))
          Text(stringResource(R.string.action_import_json))
        }
      }

      // Gemini AI Batch Classification Section
      SectionCard(
        title = "Clasificación inteligente (Gemini)",
        subtitle = "Opcional: envía por lotes las apps en \"Herramientas\" (${uiState.toolsCount}) para ubicarlas automáticamente.",
      ) {
        Surface(
          shape = RoundedCornerShape(10.dp),
          color = if (uiState.apiKeySource != ApiKeySource.NONE) {
            MaterialTheme.colorScheme.secondaryContainer
          } else {
            MaterialTheme.colorScheme.surfaceContainerHigh
          },
        ) {
          Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Icon(
              imageVector = Icons.Outlined.Key,
              contentDescription = null,
              tint = if (uiState.apiKeySource != ApiKeySource.NONE) {
                MaterialTheme.colorScheme.secondary
              } else {
                MaterialTheme.colorScheme.onSurfaceVariant
              },
              modifier = Modifier.size(16.dp),
            )
            Spacer(Modifier.width(8.dp))
            Text(
              text = "Estado de clave: ${uiState.apiKeySource.label}",
              style = MaterialTheme.typography.labelMedium,
              color = if (uiState.apiKeySource != ApiKeySource.NONE) {
                MaterialTheme.colorScheme.onSecondaryContainer
              } else {
                MaterialTheme.colorScheme.onSurfaceVariant
              },
            )
          }
        }

        OutlinedTextField(
          value = apiKeyInput,
          onValueChange = { apiKeyInput = it },
          label = { Text("Clave API de Gemini (opcional)") },
          placeholder = { Text("Sobrescribe BuildConfig.GEMINI_API_KEY") },
          singleLine = true,
          visualTransformation = if (showApiKey) VisualTransformation.None else PasswordVisualTransformation(),
          trailingIcon = {
            IconButton(onClick = { showApiKey = !showApiKey }) {
              Icon(
                imageVector = if (showApiKey) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
                contentDescription = if (showApiKey) "Ocultar clave" else "Mostrar clave",
              )
            }
          },
          shape = RoundedCornerShape(14.dp),
          modifier = Modifier.fillMaxWidth().testTag("settings_gemini_key_input"),
        )

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          OutlinedButton(
            onClick = { onSaveApiKey(apiKeyInput) },
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.weight(1f).height(48.dp).testTag("settings_save_key_button"),
          ) {
            Text("Guardar clave")
          }
          Button(
            onClick = onClassifyWithAi,
            enabled = !uiState.isClassifyingWithAi,
            colors = ButtonDefaults.buttonColors(
              containerColor = MaterialTheme.colorScheme.secondary,
              contentColor = MaterialTheme.colorScheme.onSecondary,
            ),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.weight(1f).height(48.dp).testTag("settings_run_ai_button"),
          ) {
            if (uiState.isClassifyingWithAi) {
              CircularProgressIndicator(
                modifier = Modifier.size(18.dp),
                strokeWidth = 2.dp,
                color = MaterialTheme.colorScheme.onSecondary,
              )
            } else {
              Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
              Spacer(Modifier.width(6.dp))
              Text("Clasificar")
            }
          }
        }
      }

      // Maintenance Section
      SectionCard(
        title = "Gestión del cajón",
        subtitle = "Actualiza la lista tras instalar o desinstalar apps, o vuelve al orden automático.",
      ) {
        OutlinedButton(
          onClick = onRescanApps,
          shape = RoundedCornerShape(14.dp),
          modifier = Modifier.fillMaxWidth().height(48.dp).testTag("settings_rescan_button"),
        ) {
          Icon(Icons.Outlined.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
          Spacer(Modifier.width(8.dp))
          Text(stringResource(R.string.action_refresh))
        }

        if (uiState.manualCount > 0) {
          TextButton(
            onClick = { showResetConfirm = true },
            colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error),
            modifier = Modifier.fillMaxWidth().height(48.dp).testTag("settings_reset_manual_button"),
          ) {
            Icon(Icons.Outlined.RestartAlt, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Text("Restablecer ${uiState.manualCount} cambios manuales")
          }
        }
      }

      Spacer(Modifier.height(16.dp))
    }
  }

  if (showResetConfirm) {
    AlertDialog(
      onDismissRequest = { showResetConfirm = false },
      containerColor = MaterialTheme.colorScheme.surfaceContainer,
      title = { Text("¿Restablecer categorías?") },
      text = {
        Text("Todas las apps movidas manualmente volverán a su clasificación automática.")
      },
      confirmButton = {
        TextButton(
          onClick = {
            showResetConfirm = false
            onResetManualCategories()
          }
        ) {
          Text("Restablecer", color = MaterialTheme.colorScheme.error)
        }
      },
      dismissButton = {
        TextButton(onClick = { showResetConfirm = false }) { Text("Cancelar") }
      },
    )
  }
}

@Composable
private fun StatCard(
  value: String,
  label: String,
  modifier: Modifier = Modifier,
) {
  Surface(
    modifier = modifier,
    shape = RoundedCornerShape(18.dp),
    color = MaterialTheme.colorScheme.surfaceContainer,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
  ) {
    Column(
      modifier = Modifier.padding(vertical = 14.dp, horizontal = 12.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      Text(
        text = value,
        style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
        color = MaterialTheme.colorScheme.onSurface,
      )
      Text(
        text = label,
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }
  }
}

@Composable
private fun SectionCard(
  title: String,
  subtitle: String,
  content: @Composable () -> Unit,
) {
  Surface(
    modifier = Modifier.fillMaxWidth(),
    shape = RoundedCornerShape(22.dp),
    color = MaterialTheme.colorScheme.surfaceContainer,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Text(
          text = title,
          style = MaterialTheme.typography.titleLarge,
          color = MaterialTheme.colorScheme.onSurface,
        )
        Text(
          text = subtitle,
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
      Spacer(Modifier.height(2.dp))
      content()
    }
  }
}
