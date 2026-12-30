package com.example.ui.sheets

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckBox
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.DeleteSweep
import androidx.compose.material.icons.outlined.Event
import androidx.compose.material.icons.outlined.NoteAdd
import androidx.compose.material.icons.outlined.Smartphone
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ui.components.StationeryFilterPill
import com.example.ui.theme.ThemeMode

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuickAddSheet(
  onDismiss: () -> Unit,
  onAddTask: () -> Unit,
  onAddEvent: () -> Unit,
  onAddNote: () -> Unit,
) {
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
  ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = sheetState,
    containerColor = MaterialTheme.colorScheme.surface,
    shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
  ) {
    Column(
      modifier =
        Modifier.fillMaxWidth()
          .padding(horizontal = 20.dp)
          .navigationBarsPadding()
          .padding(bottom = 24.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Text(
        text = "¿Qué deseas crear?",
        style = MaterialTheme.typography.headlineSmall,
        color = MaterialTheme.colorScheme.onSurface,
        modifier = Modifier.padding(bottom = 4.dp),
      )
      QuickActionRow(
        icon = Icons.Outlined.CheckBox,
        tint = MaterialTheme.colorScheme.primary,
        title = "Nueva tarea",
        subtitle = "Con prioridad, fecha límite y subtareas",
        onClick = {
          onDismiss()
          onAddTask()
        },
        testTag = "quick_add_task",
      )
      QuickActionRow(
        icon = Icons.Outlined.Event,
        tint = MaterialTheme.colorScheme.secondary,
        title = "Nuevo evento",
        subtitle = "Programa una cita o bloque en tu agenda",
        onClick = {
          onDismiss()
          onAddEvent()
        },
        testTag = "quick_add_event",
      )
      QuickActionRow(
        icon = Icons.Outlined.NoteAdd,
        tint = MaterialTheme.colorScheme.tertiary,
        title = "Nueva nota",
        subtitle = "Apunte rápido o lista de verificación",
        onClick = {
          onDismiss()
          onAddNote()
        },
        testTag = "quick_add_note",
      )
    }
  }
}

@Composable
private fun QuickActionRow(
  icon: ImageVector,
  tint: Color,
  title: String,
  subtitle: String,
  onClick: () -> Unit,
  testTag: String,
) {
  Surface(
    modifier =
      Modifier.fillMaxWidth()
        .clip(RoundedCornerShape(18.dp))
        .clickable(onClick = onClick)
        .testTag(testTag),
    shape = RoundedCornerShape(18.dp),
    color = MaterialTheme.colorScheme.surfaceContainerLowest,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(16.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      Surface(
        shape = RoundedCornerShape(14.dp),
        color = tint.copy(alpha = 0.14f),
        modifier = Modifier.size(46.dp),
      ) {
        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.padding(11.dp))
      }
      Column(modifier = Modifier.weight(1f)) {
        Text(title, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
        Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
      }
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsSheet(
  themeMode: ThemeMode,
  completedTasksCount: Int,
  onSelectThemeMode: (ThemeMode) -> Unit,
  onCopySummary: () -> Unit,
  onClearCompletedTasks: () -> Unit,
  onDismiss: () -> Unit,
) {
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
  var showConfirmClear by remember { mutableStateOf(false) }

  ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = sheetState,
    containerColor = MaterialTheme.colorScheme.surface,
    shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
  ) {
    Column(
      modifier =
        Modifier.fillMaxWidth()
          .padding(horizontal = 20.dp)
          .navigationBarsPadding()
          .padding(bottom = 26.dp),
      verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
      Text(
        text = "Ajustes",
        style = MaterialTheme.typography.headlineSmall,
        color = MaterialTheme.colorScheme.onSurface,
      )

      // Theme selector
      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("Apariencia", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          ThemeMode.entries.forEach { mode ->
            StationeryFilterPill(
              label = mode.label,
              selected = themeMode == mode,
              onClick = { onSelectThemeMode(mode) },
              testTag = "theme_mode_${mode.name.lowercase()}",
            )
          }
        }
      }

      // Copy daily summary
      QuickActionRow(
        icon = Icons.Outlined.ContentCopy,
        tint = MaterialTheme.colorScheme.secondary,
        title = "Copiar resumen de hoy",
        subtitle = "Copia tus tareas pendientes y eventos al portapapeles",
        onClick = {
          onCopySummary()
          onDismiss()
        },
        testTag = "settings_copy_summary",
      )

      // Clear completed tasks
      if (completedTasksCount > 0) {
        QuickActionRow(
          icon = Icons.Outlined.DeleteSweep,
          tint = MaterialTheme.colorScheme.error,
          title = "Limpiar tareas completadas",
          subtitle = "Eliminar $completedTasksCount ${if (completedTasksCount == 1) "tarea hecha" else "tareas hechas"}",
          onClick = { showConfirmClear = true },
          testTag = "settings_clear_completed",
        )
      }

      // Local storage notice
      Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
      ) {
        Row(
          modifier = Modifier.padding(14.dp),
          horizontalArrangement = Arrangement.spacedBy(12.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Icon(
            Icons.Outlined.Smartphone,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(20.dp),
          )
          Column {
            Text(
              "Almacenamiento local",
              style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
              color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
              "Tus tareas, eventos y notas se guardan de forma privada únicamente en este dispositivo.",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
      }
      Spacer(Modifier.height(2.dp))
    }
  }

  if (showConfirmClear) {
    AlertDialog(
      onDismissRequest = { showConfirmClear = false },
      title = { Text("¿Eliminar tareas completadas?") },
      text = { Text("Se borrarán permanentemente $completedTasksCount tareas marcadas como hechas.") },
      confirmButton = {
        TextButton(
          onClick = {
            showConfirmClear = false
            onClearCompletedTasks()
            onDismiss()
          }
        ) { Text("Eliminar", color = MaterialTheme.colorScheme.error) }
      },
      dismissButton = {
        TextButton(onClick = { showConfirmClear = false }) { Text("Cancelar") }
      },
    )
  }
}
