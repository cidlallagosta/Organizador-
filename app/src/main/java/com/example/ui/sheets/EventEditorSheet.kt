package com.example.ui.sheets

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Place
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.EventEntity
import com.example.data.TaskCategory
import com.example.ui.components.StationeryFilterPill
import com.example.util.DateUtils

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun EventEditorSheet(
  initialEvent: EventEntity?,
  defaultEpochDay: Long,
  onDismiss: () -> Unit,
  onSave: (EventEntity) -> Unit,
  onDelete: ((EventEntity) -> Unit)? = null,
) {
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
  var title by remember { mutableStateOf(initialEvent?.title.orEmpty()) }
  var description by remember { mutableStateOf(initialEvent?.description.orEmpty()) }
  var location by remember { mutableStateOf(initialEvent?.location.orEmpty()) }
  var categoryKey by remember { mutableStateOf(initialEvent?.category ?: TaskCategory.WORK.key) }
  var dateEpochDay by remember { mutableStateOf(initialEvent?.dateEpochDay ?: defaultEpochDay) }
  var startMinutes by remember { mutableIntStateOf(initialEvent?.startMinutes ?: (9 * 60)) }
  var endMinutes by remember { mutableIntStateOf(initialEvent?.endMinutes ?: (10 * 60)) }
  var allDay by remember { mutableStateOf(initialEvent?.allDay ?: false) }

  var showDatePicker by remember { mutableStateOf(false) }
  var showStartPicker by remember { mutableStateOf(false) }
  var showEndPicker by remember { mutableStateOf(false) }

  ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = sheetState,
    containerColor = MaterialTheme.colorScheme.surface,
    shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
  ) {
    Column(
      modifier =
        Modifier.fillMaxWidth()
          .verticalScroll(rememberScrollState())
          .padding(horizontal = 20.dp)
          .navigationBarsPadding()
          .padding(bottom = 24.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Text(
          text = if (initialEvent == null) "Nuevo evento" else "Editar evento",
          style = MaterialTheme.typography.headlineSmall,
          color = MaterialTheme.colorScheme.onSurface,
        )
        if (initialEvent != null && onDelete != null) {
          IconButton(
            onClick = {
              onDelete(initialEvent)
              onDismiss()
            },
            modifier = Modifier.testTag("event_editor_delete"),
          ) {
            Icon(
              Icons.Outlined.Delete,
              contentDescription = stringResource(R.string.action_delete),
              tint = MaterialTheme.colorScheme.error,
            )
          }
        }
      }

      OutlinedTextField(
        value = title,
        onValueChange = { title = it },
        label = { Text("Título del evento") },
        singleLine = true,
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth().testTag("event_title_input"),
      )

      OutlinedTextField(
        value = location,
        onValueChange = { location = it },
        label = { Text("Lugar o enlace (opcional)") },
        leadingIcon = { Icon(Icons.Outlined.Place, contentDescription = null, modifier = Modifier.size(18.dp)) },
        singleLine = true,
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth().testTag("event_location_input"),
      )

      OutlinedTextField(
        value = description,
        onValueChange = { description = it },
        label = { Text("Descripción (opcional)") },
        minLines = 2,
        maxLines = 4,
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth().testTag("event_desc_input"),
      )

      // Date row
      Surface(
        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).clickable { showDatePicker = true },
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 14.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Icon(Icons.Outlined.CalendarToday, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
          Text(
            text = DateUtils.formatFullDateHeader(dateEpochDay),
            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
            color = MaterialTheme.colorScheme.onSurface,
          )
        }
      }

      // All-day switch
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Text("Todo el día", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
        Switch(checked = allDay, onCheckedChange = { allDay = it })
      }

      if (!allDay) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
          Surface(
            modifier = Modifier.weight(1f).clip(RoundedCornerShape(14.dp)).clickable { showStartPicker = true },
            shape = RoundedCornerShape(14.dp),
            color = MaterialTheme.colorScheme.surfaceContainerLowest,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
          ) {
            Column(modifier = Modifier.padding(12.dp)) {
              Text("Inicio", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
              Spacer(Modifier.height(4.dp))
              Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Outlined.Schedule, contentDescription = null, modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.primary)
                Spacer(Modifier.width(6.dp))
                Text(DateUtils.formatMinutes(startMinutes), style = MaterialTheme.typography.titleMedium)
              }
            }
          }
          Surface(
            modifier = Modifier.weight(1f).clip(RoundedCornerShape(14.dp)).clickable { showEndPicker = true },
            shape = RoundedCornerShape(14.dp),
            color = MaterialTheme.colorScheme.surfaceContainerLowest,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
          ) {
            Column(modifier = Modifier.padding(12.dp)) {
              Text("Fin", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
              Spacer(Modifier.height(4.dp))
              Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Outlined.Schedule, contentDescription = null, modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.secondary)
                Spacer(Modifier.width(6.dp))
                Text(DateUtils.formatMinutes(endMinutes), style = MaterialTheme.typography.titleMedium)
              }
            }
          }
        }
      }

      // Category
      Text("Etiqueta", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
      FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        TaskCategory.entries.forEach { cat ->
          StationeryFilterPill(
            label = cat.label,
            selected = categoryKey == cat.key,
            dotColor = cat.accent,
            onClick = { categoryKey = cat.key },
          )
        }
      }

      Spacer(Modifier.height(6.dp))
      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        TextButton(onClick = onDismiss, modifier = Modifier.weight(1f).height(50.dp)) {
          Text(stringResource(R.string.action_cancel))
        }
        Button(
          onClick = {
            if (title.isNotBlank()) {
              val event =
                (initialEvent ?: EventEntity(title = title.trim(), dateEpochDay = dateEpochDay)).copy(
                  title = title.trim(),
                  description = description.trim(),
                  location = location.trim(),
                  category = categoryKey,
                  dateEpochDay = dateEpochDay,
                  startMinutes = startMinutes,
                  endMinutes = endMinutes,
                  allDay = allDay,
                )
              onSave(event)
              onDismiss()
            }
          },
          enabled = title.isNotBlank(),
          shape = RoundedCornerShape(16.dp),
          colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
          modifier = Modifier.weight(1.6f).height(50.dp).testTag("event_save_button"),
        ) {
          Text(stringResource(R.string.action_save))
        }
      }
    }
  }

  if (showDatePicker) {
    val state = rememberDatePickerState(initialSelectedDateMillis = DateUtils.epochDayToUtcMillis(dateEpochDay))
    DatePickerDialog(
      onDismissRequest = { showDatePicker = false },
      confirmButton = {
        TextButton(onClick = {
          state.selectedDateMillis?.let { dateEpochDay = DateUtils.utcMillisToEpochDay(it) }
          showDatePicker = false
        }) { Text("Aceptar") }
      },
      dismissButton = { TextButton(onClick = { showDatePicker = false }) { Text("Cancelar") } },
    ) { DatePicker(state = state) }
  }

  if (showStartPicker) {
    val state = rememberTimePickerState(startMinutes / 60, startMinutes % 60, is24Hour = true)
    AlertDialog(
      onDismissRequest = { showStartPicker = false },
      title = { Text("Hora de inicio") },
      text = { TimePicker(state = state) },
      confirmButton = {
        TextButton(onClick = {
          startMinutes = state.hour * 60 + state.minute
          if (endMinutes <= startMinutes) endMinutes = (startMinutes + 60).coerceAtMost(23 * 60 + 59)
          showStartPicker = false
        }) { Text("Aceptar") }
      },
      dismissButton = { TextButton(onClick = { showStartPicker = false }) { Text("Cancelar") } },
    )
  }

  if (showEndPicker) {
    val state = rememberTimePickerState(endMinutes / 60, endMinutes % 60, is24Hour = true)
    AlertDialog(
      onDismissRequest = { showEndPicker = false },
      title = { Text("Hora de fin") },
      text = { TimePicker(state = state) },
      confirmButton = {
        TextButton(onClick = {
          endMinutes = state.hour * 60 + state.minute
          showEndPicker = false
        }) { Text("Aceptar") }
      },
      dismissButton = { TextButton(onClick = { showEndPicker = false }) { Text("Cancelar") } },
    )
  }
}
