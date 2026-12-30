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
import androidx.compose.material.icons.outlined.CheckBoxOutlineBlank
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckBox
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
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.ChecklistItem
import com.example.data.TaskCategory
import com.example.data.TaskEntity
import com.example.data.TaskPriority
import com.example.ui.components.StationeryFilterPill
import com.example.util.DateUtils

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun TaskEditorSheet(
  initialTask: TaskEntity?,
  defaultDueDay: Long?,
  onDismiss: () -> Unit,
  onSave: (TaskEntity) -> Unit,
  onDelete: ((TaskEntity) -> Unit)? = null,
) {
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
  val today = remember { DateUtils.todayEpochDay() }

  var title by remember { mutableStateOf(initialTask?.title.orEmpty()) }
  var description by remember { mutableStateOf(initialTask?.description.orEmpty()) }
  var categoryKey by remember { mutableStateOf(initialTask?.category ?: TaskCategory.PERSONAL.key) }
  var priorityKey by remember { mutableStateOf(initialTask?.priority ?: TaskPriority.MEDIUM.key) }
  var dueDateEpochDay by remember { mutableStateOf(initialTask?.dueDateEpochDay ?: defaultDueDay) }
  var dueTimeMinutes by remember { mutableStateOf(initialTask?.dueTimeMinutes) }
  val subtasks = remember {
    mutableStateListOf<ChecklistItem>().apply {
      if (initialTask != null) addAll(ChecklistItem.listFromJson(initialTask.subtasksJson))
    }
  }
  var newSubtaskText by remember { mutableStateOf("") }

  var showDatePicker by remember { mutableStateOf(false) }
  var showTimePicker by remember { mutableStateOf(false) }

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
          text = if (initialTask == null) "Nueva tarea" else "Editar tarea",
          style = MaterialTheme.typography.headlineSmall,
          color = MaterialTheme.colorScheme.onSurface,
        )
        if (initialTask != null && onDelete != null) {
          IconButton(
            onClick = {
              onDelete(initialTask)
              onDismiss()
            },
            modifier = Modifier.testTag("task_editor_delete"),
          ) {
            Icon(
              imageVector = Icons.Outlined.Delete,
              contentDescription = stringResource(R.string.action_delete),
              tint = MaterialTheme.colorScheme.error,
            )
          }
        }
      }

      OutlinedTextField(
        value = title,
        onValueChange = { title = it },
        label = { Text("¿Qué necesitas hacer?") },
        singleLine = true,
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth().testTag("task_title_input"),
      )

      OutlinedTextField(
        value = description,
        onValueChange = { description = it },
        label = { Text("Notas o detalles (opcional)") },
        minLines = 2,
        maxLines = 4,
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth().testTag("task_desc_input"),
      )

      // Priority
      Text("Prioridad", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
      FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        TaskPriority.entries.forEach { prio ->
          StationeryFilterPill(
            label = prio.label,
            selected = priorityKey == prio.key,
            dotColor = prio.color,
            onClick = { priorityKey = prio.key },
            testTag = "task_prio_${prio.key.lowercase()}",
          )
        }
      }

      // Category
      Text("Categoría", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
      FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        TaskCategory.entries.forEach { cat ->
          StationeryFilterPill(
            label = cat.label,
            selected = categoryKey == cat.key,
            dotColor = cat.accent,
            onClick = { categoryKey = cat.key },
            testTag = "task_cat_pick_${cat.key.lowercase()}",
          )
        }
      }

      // Date & Time
      Text("Fecha y hora", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
      FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        StationeryFilterPill(
          label = "Hoy",
          selected = dueDateEpochDay == today,
          onClick = { dueDateEpochDay = today },
        )
        StationeryFilterPill(
          label = "Mañana",
          selected = dueDateEpochDay == today + 1,
          onClick = { dueDateEpochDay = today + 1 },
        )
        StationeryFilterPill(
          label =
            if (dueDateEpochDay != null && dueDateEpochDay != today && dueDateEpochDay != today + 1)
              DateUtils.formatShortDate(dueDateEpochDay!!)
            else "Fecha",
          selected = dueDateEpochDay != null && dueDateEpochDay != today && dueDateEpochDay != today + 1,
          onClick = { showDatePicker = true },
        )
        StationeryFilterPill(
          label = "Sin fecha",
          selected = dueDateEpochDay == null,
          onClick = {
            dueDateEpochDay = null
            dueTimeMinutes = null
          },
        )
      }

      Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
        Surface(
          modifier = Modifier.clip(RoundedCornerShape(12.dp)).clickable { showTimePicker = true },
          shape = RoundedCornerShape(12.dp),
          color = MaterialTheme.colorScheme.surfaceContainerLowest,
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Icon(Icons.Outlined.Schedule, contentDescription = null, modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.primary)
            Spacer(Modifier.width(6.dp))
            Text(
              text = dueTimeMinutes?.let { DateUtils.formatMinutes(it) } ?: "Añadir hora",
              style = MaterialTheme.typography.labelMedium,
              color = MaterialTheme.colorScheme.onSurface,
            )
          }
        }
        if (dueTimeMinutes != null) {
          TextButton(onClick = { dueTimeMinutes = null }) {
            Text("Quitar hora")
          }
        }
      }

      // Subtasks
      Text("Subtareas", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
      Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        subtasks.forEachIndexed { idx, item ->
          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            IconButton(
              onClick = { subtasks[idx] = item.copy(done = !item.done) },
            ) {
              Icon(
                imageVector = if (item.done) Icons.Rounded.CheckBox else Icons.Outlined.CheckBoxOutlineBlank,
                contentDescription = "Marcar subtarea",
                tint = if (item.done) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
            Text(
              text = item.text,
              style =
                MaterialTheme.typography.bodyMedium.copy(
                  textDecoration = if (item.done) TextDecoration.LineThrough else TextDecoration.None
                ),
              color = if (item.done) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface,
              modifier = Modifier.weight(1f),
            )
            IconButton(onClick = { subtasks.removeAt(idx) }) {
              Icon(Icons.Outlined.Close, contentDescription = "Eliminar subtarea", modifier = Modifier.size(18.dp))
            }
          }
        }

        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          OutlinedTextField(
            value = newSubtaskText,
            onValueChange = { newSubtaskText = it },
            placeholder = { Text("Agregar paso...") },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.weight(1f).testTag("subtask_input"),
          )
          Surface(
            modifier =
              Modifier.size(48.dp)
                .clip(RoundedCornerShape(14.dp))
                .clickable {
                  if (newSubtaskText.isNotBlank()) {
                    subtasks.add(ChecklistItem(text = newSubtaskText.trim()))
                    newSubtaskText = ""
                  }
                }
                .testTag("add_subtask_button"),
            shape = RoundedCornerShape(14.dp),
            color = MaterialTheme.colorScheme.secondaryContainer,
          ) {
            Icon(
              Icons.Rounded.Add,
              contentDescription = "Agregar subtarea",
              tint = MaterialTheme.colorScheme.onSecondaryContainer,
              modifier = Modifier.padding(12.dp),
            )
          }
        }
      }

      Spacer(Modifier.height(6.dp))
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        TextButton(
          onClick = onDismiss,
          modifier = Modifier.weight(1f).height(50.dp),
        ) {
          Text(stringResource(R.string.action_cancel))
        }
        Button(
          onClick = {
            if (title.isNotBlank()) {
              val allSubs =
                if (newSubtaskText.isNotBlank()) subtasks.toList() + ChecklistItem(text = newSubtaskText.trim())
                else subtasks.toList()
              val entity =
                (initialTask ?: TaskEntity(title = title.trim())).copy(
                  title = title.trim(),
                  description = description.trim(),
                  category = categoryKey,
                  priority = priorityKey,
                  dueDateEpochDay = dueDateEpochDay,
                  dueTimeMinutes = dueTimeMinutes,
                  subtasksJson = ChecklistItem.listToJson(allSubs),
                )
              onSave(entity)
              onDismiss()
            }
          },
          enabled = title.isNotBlank(),
          shape = RoundedCornerShape(16.dp),
          colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
          modifier = Modifier.weight(1.6f).height(50.dp).testTag("task_save_button"),
        ) {
          Text(stringResource(R.string.action_save), style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold))
        }
      }
    }
  }

  if (showDatePicker) {
    val datePickerState =
      rememberDatePickerState(
        initialSelectedDateMillis = DateUtils.epochDayToUtcMillis(dueDateEpochDay ?: today)
      )
    DatePickerDialog(
      onDismissRequest = { showDatePicker = false },
      confirmButton = {
        TextButton(
          onClick = {
            datePickerState.selectedDateMillis?.let {
              dueDateEpochDay = DateUtils.utcMillisToEpochDay(it)
            }
            showDatePicker = false
          }
        ) { Text("Aceptar") }
      },
      dismissButton = {
        TextButton(onClick = { showDatePicker = false }) { Text("Cancelar") }
      },
    ) {
      DatePicker(state = datePickerState)
    }
  }

  if (showTimePicker) {
    val initialMin = dueTimeMinutes ?: (9 * 60)
    val timePickerState =
      rememberTimePickerState(
        initialHour = initialMin / 60,
        initialMinute = initialMin % 60,
        is24Hour = true,
      )
    AlertDialog(
      onDismissRequest = { showTimePicker = false },
      title = { Text("Seleccionar hora") },
      text = { TimePicker(state = timePickerState) },
      confirmButton = {
        TextButton(
          onClick = {
            dueTimeMinutes = timePickerState.hour * 60 + timePickerState.minute
            if (dueDateEpochDay == null) dueDateEpochDay = today
            showTimePicker = false
          }
        ) { Text("Aceptar") }
      },
      dismissButton = {
        TextButton(onClick = { showTimePicker = false }) { Text("Cancelar") }
      },
    )
  }
}
