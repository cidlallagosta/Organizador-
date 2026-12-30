package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.TaskCategory
import com.example.data.TaskEntity
import com.example.data.TaskPriority
import com.example.ui.OrganizerUiState
import com.example.ui.TasksStatusFilter
import com.example.ui.components.IllustratedEmptyState
import com.example.ui.components.SectionHeader
import com.example.ui.components.StationeryFilterPill
import com.example.ui.components.StationerySearchBar
import com.example.ui.components.TaskCard
import com.example.ui.matchesQuery

@Composable
fun TasksScreen(
  uiState: OrganizerUiState,
  onToggleTask: (TaskEntity) -> Unit,
  onEditTask: (TaskEntity) -> Unit,
  onDeleteTask: (TaskEntity) -> Unit,
  onNewTask: () -> Unit,
  modifier: Modifier = Modifier,
) {
  var searchQuery by rememberSaveable { mutableStateOf("") }
  var statusFilter by rememberSaveable { mutableStateOf(TasksStatusFilter.PENDING) }
  var selectedCategoryKey by rememberSaveable { mutableStateOf<String?>(null) }
  var showCompletedSection by rememberSaveable { mutableStateOf(true) }

  val filteredTasks =
    remember(uiState.tasks, searchQuery, statusFilter, selectedCategoryKey) {
      uiState.tasks.filter { task ->
        val matchesStatus =
          when (statusFilter) {
            TasksStatusFilter.PENDING -> !task.completed
            TasksStatusFilter.COMPLETED -> task.completed
            TasksStatusFilter.ALL -> true
          }
        val matchesCat = selectedCategoryKey == null || task.category == selectedCategoryKey
        matchesStatus && matchesCat && task.matchesQuery(searchQuery)
      }
    }

  val today = uiState.todayEpochDay
  val overdue =
    remember(filteredTasks, today) {
      filteredTasks
        .filter { !it.completed && it.dueDateEpochDay != null && it.dueDateEpochDay < today }
        .sortedWith(compareBy({ it.dueDateEpochDay }, { TaskPriority.fromKey(it.priority).sortRank }))
    }
  val dueToday =
    remember(filteredTasks, today) {
      filteredTasks
        .filter { !it.completed && it.dueDateEpochDay == today }
        .sortedWith(compareBy({ TaskPriority.fromKey(it.priority).sortRank }, { it.dueTimeMinutes ?: Int.MAX_VALUE }))
    }
  val upcoming =
    remember(filteredTasks, today) {
      filteredTasks
        .filter { !it.completed && it.dueDateEpochDay != null && it.dueDateEpochDay > today }
        .sortedWith(compareBy({ it.dueDateEpochDay }, { TaskPriority.fromKey(it.priority).sortRank }))
    }
  val unscheduled =
    remember(filteredTasks) {
      filteredTasks
        .filter { !it.completed && it.dueDateEpochDay == null }
        .sortedBy { TaskPriority.fromKey(it.priority).sortRank }
    }
  val completed =
    remember(filteredTasks) {
      filteredTasks.filter { it.completed }.sortedByDescending { it.updatedAt }
    }

  Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    LazyColumn(
      modifier = Modifier.fillMaxSize().widthIn(max = 760.dp),
      contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 16.dp, bottom = 104.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      item {
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.Bottom,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Column {
            Text(
              text = "Tareas",
              style = MaterialTheme.typography.displayLarge,
              color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
              text = "${uiState.pendingTotalCount} pendientes en total",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
      }

      item {
        StationerySearchBar(
          query = searchQuery,
          onQueryChange = { searchQuery = it },
          placeholder = "Buscar tareas o categorías...",
          testTag = "tasks_search_input",
        )
      }

      item {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(TasksStatusFilter.entries) { filter ->
              StationeryFilterPill(
                label = filter.label,
                selected = statusFilter == filter,
                onClick = { statusFilter = filter },
                testTag = "tasks_status_${filter.name.lowercase()}",
              )
            }
          }
          LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            item {
              StationeryFilterPill(
                label = "Todas",
                selected = selectedCategoryKey == null,
                onClick = { selectedCategoryKey = null },
                testTag = "tasks_cat_all",
              )
            }
            items(TaskCategory.entries) { cat ->
              StationeryFilterPill(
                label = cat.label,
                selected = selectedCategoryKey == cat.key,
                dotColor = cat.accent,
                onClick = {
                  selectedCategoryKey = if (selectedCategoryKey == cat.key) null else cat.key
                },
                testTag = "tasks_cat_${cat.key.lowercase()}",
              )
            }
          }
        }
      }

      if (filteredTasks.isEmpty()) {
        item {
          IllustratedEmptyState(
            imageResId = R.drawable.img_empty_tasks_1798620549631,
            imageContentDescription = stringResource(R.string.content_desc_empty_tasks),
            title = if (searchQuery.isNotBlank()) "Sin resultados" else "No hay tareas aquí",
            subtitle =
              if (searchQuery.isNotBlank()) "Prueba otra palabra clave o limpia los filtros."
              else "Crea tu primera tarea con fecha límite, prioridad y subtareas.",
            ctaLabel = "Nueva tarea",
            onCtaClick = onNewTask,
            ctaTestTag = "tasks_empty_add",
          )
        }
      } else {
        if (overdue.isNotEmpty()) {
          item { SectionHeader(title = "Atrasadas", count = overdue.size, modifier = Modifier.padding(top = 4.dp)) }
          items(overdue, key = { "ov_${it.id}" }) { task ->
            TaskCard(task, today, { onToggleTask(task) }, { onEditTask(task) }, { onDeleteTask(task) })
          }
        }
        if (dueToday.isNotEmpty()) {
          item { SectionHeader(title = "Hoy", count = dueToday.size, modifier = Modifier.padding(top = 4.dp)) }
          items(dueToday, key = { "td_${it.id}" }) { task ->
            TaskCard(task, today, { onToggleTask(task) }, { onEditTask(task) }, { onDeleteTask(task) })
          }
        }
        if (upcoming.isNotEmpty()) {
          item { SectionHeader(title = "Próximas", count = upcoming.size, modifier = Modifier.padding(top = 4.dp)) }
          items(upcoming, key = { "up_${it.id}" }) { task ->
            TaskCard(task, today, { onToggleTask(task) }, { onEditTask(task) }, { onDeleteTask(task) })
          }
        }
        if (unscheduled.isNotEmpty()) {
          item { SectionHeader(title = "Sin fecha", count = unscheduled.size, modifier = Modifier.padding(top = 4.dp)) }
          items(unscheduled, key = { "un_${it.id}" }) { task ->
            TaskCard(task, today, { onToggleTask(task) }, { onEditTask(task) }, { onDeleteTask(task) })
          }
        }
        if (completed.isNotEmpty()) {
          item {
            Row(
              modifier =
                Modifier.fillMaxWidth()
                  .minimumInteractiveComponentSize()
                  .clip(RoundedCornerShape(12.dp))
                  .clickable { showCompletedSection = !showCompletedSection }
                  .padding(vertical = 4.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.SpaceBetween,
            ) {
              SectionHeader(title = "Completadas", count = completed.size, modifier = Modifier.weight(1f))
              Icon(
                imageVector = if (showCompletedSection) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                contentDescription = if (showCompletedSection) "Ocultar completadas" else "Mostrar completadas",
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(22.dp),
              )
            }
          }
          item {
            AnimatedVisibility(visible = showCompletedSection) {
              Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                completed.forEach { task ->
                  TaskCard(task, today, { onToggleTask(task) }, { onEditTask(task) }, { onDeleteTask(task) })
                }
              }
            }
          }
        }
        item { Spacer(Modifier.height(8.dp)) }
      }
    }
  }
}
