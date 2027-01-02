package com.example.ui.screens

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.EventEntity
import com.example.data.TaskEntity
import com.example.data.TaskPriority
import com.example.ui.OrganizerUiState
import com.example.ui.TodayFilter
import com.example.ui.components.EventCard
import com.example.ui.components.IllustratedEmptyState
import com.example.ui.components.SectionHeader
import com.example.ui.components.StationeryFilterPill
import com.example.ui.components.TaskCard
import com.example.util.DateUtils

@Composable
fun TodayScreen(
  uiState: OrganizerUiState,
  onToggleTask: (TaskEntity) -> Unit,
  onEditTask: (TaskEntity) -> Unit,
  onDeleteTask: (TaskEntity) -> Unit,
  onNewTask: () -> Unit,
  onEditEvent: (EventEntity) -> Unit,
  onOpenAgenda: () -> Unit,
  onOpenSettings: () -> Unit,
  modifier: Modifier = Modifier,
) {
  var selectedFilter by rememberSaveable { mutableStateOf(TodayFilter.ALL) }

  val baseTasks = uiState.todayTasks
  val filteredTasks =
    remember(baseTasks, selectedFilter, uiState.todayEpochDay) {
      val list =
        when (selectedFilter) {
          TodayFilter.ALL -> baseTasks
          TodayFilter.HIGH -> baseTasks.filter { !it.completed && TaskPriority.fromKey(it.priority) == TaskPriority.HIGH }
          TodayFilter.PENDING -> baseTasks.filter { !it.completed }
          TodayFilter.COMPLETED -> baseTasks.filter { it.completed }
        }
      list.sortedWith(
        compareBy<TaskEntity>(
          { it.completed },
          { it.dueDateEpochDay ?: (uiState.todayEpochDay + 1) },
          { TaskPriority.fromKey(it.priority).sortRank },
          { it.dueTimeMinutes ?: Int.MAX_VALUE },
        )
      )
    }

  val totalToday = baseTasks.size
  val completedToday = baseTasks.count { it.completed }
  val overdueCount = uiState.overdueTasks.size
  val eventsToday = uiState.todayEvents
  val progress = if (totalToday == 0) 0f else completedToday.toFloat() / totalToday.toFloat()

  Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    LazyColumn(
      modifier = Modifier.fillMaxSize().widthIn(max = 760.dp),
      contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 12.dp, bottom = 104.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      // Editorial Header
      item {
        Row(
          modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.Top,
        ) {
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = DateUtils.formatFullDateHeader(uiState.todayEpochDay),
              style = MaterialTheme.typography.labelLarge,
              color = MaterialTheme.colorScheme.primary,
            )
            Spacer(Modifier.height(2.dp))
            Text(
              text = DateUtils.greetingForCurrentHour(),
              style = MaterialTheme.typography.displayLarge,
              color = MaterialTheme.colorScheme.onSurface,
            )
          }
          IconButton(
            onClick = onOpenSettings,
            modifier = Modifier.testTag("open_settings_button"),
          ) {
            Icon(
              imageVector = Icons.Outlined.Tune,
              contentDescription = stringResource(R.string.action_settings),
              tint = MaterialTheme.colorScheme.onSurface,
            )
          }
        }
      }

      // Summary Progress Hero Card
      item {
        DailyProgressCard(
          completed = completedToday,
          total = totalToday,
          pending = totalToday - completedToday,
          overdue = overdueCount,
          eventsCount = eventsToday.size,
          progress = progress,
        )
      }

      // Today's Events Strip (when events exist today)
      if (eventsToday.isNotEmpty()) {
        item {
          SectionHeader(
            title = "Agenda de hoy",
            count = eventsToday.size,
            actionLabel = "Ver agenda",
            onActionClick = onOpenAgenda,
          )
        }
        item {
          LazyRow(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            contentPadding = PaddingValues(end = 4.dp),
          ) {
            items(eventsToday, key = { "ev_${it.id}" }) { event ->
              EventCard(
                event = event,
                compact = true,
                onClick = { onEditEvent(event) },
              )
            }
          }
        }
      }

      // Tasks Section Header + Quick Filters
      item {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
          SectionHeader(
            title = "Prioridades del día",
            count = filteredTasks.size,
          )
          LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(TodayFilter.entries) { filter ->
              StationeryFilterPill(
                label = filter.label,
                selected = selectedFilter == filter,
                onClick = { selectedFilter = filter },
                testTag = "today_filter_${filter.name.lowercase()}",
              )
            }
          }
        }
      }

      // Task List or Empty State
      if (filteredTasks.isEmpty()) {
        item {
          val emptyTitle =
            when {
              totalToday == 0 -> "Tu día está despejado"
              selectedFilter == TodayFilter.COMPLETED -> "Aún no hay tareas completadas"
              selectedFilter == TodayFilter.HIGH -> "Sin tareas de alta prioridad"
              else -> "¡Todo al día!"
            }
          val emptySubtitle =
            when {
              totalToday == 0 -> "Añade tus prioridades para organizar tu jornada con calma."
              else -> "Prueba otro filtro o añade una nueva tarea para hoy."
            }
          IllustratedEmptyState(
            imageResId = R.drawable.img_empty_tasks_1798893720112,
            imageContentDescription = stringResource(R.string.content_desc_empty_tasks),
            title = emptyTitle,
            subtitle = emptySubtitle,
            ctaLabel = "Añadir tarea",
            onCtaClick = onNewTask,
            ctaTestTag = "today_empty_add_task",
          )
        }
      } else {
        items(filteredTasks, key = { "today_task_${it.id}" }) { task ->
          TaskCard(
            task = task,
            todayEpochDay = uiState.todayEpochDay,
            onToggleComplete = { onToggleTask(task) },
            onClick = { onEditTask(task) },
            onDelete = { onDeleteTask(task) },
          )
        }
      }
    }
  }
}

@Composable
private fun DailyProgressCard(
  completed: Int,
  total: Int,
  pending: Int,
  overdue: Int,
  eventsCount: Int,
  progress: Float,
) {
  val animatedProgress by animateFloatAsState(
    targetValue = progress.coerceIn(0f, 1f),
    animationSpec = spring(stiffness = Spring.StiffnessLow),
    label = "dailyProgress",
  )
  val trackColor = MaterialTheme.colorScheme.outlineVariant
  val primaryColor = MaterialTheme.colorScheme.primary
  val secondaryColor = MaterialTheme.colorScheme.secondary

  Surface(
    modifier = Modifier.fillMaxWidth(),
    shape = RoundedCornerShape(24.dp),
    color = MaterialTheme.colorScheme.surfaceContainerLowest,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
  ) {
    Column(modifier = Modifier.fillMaxWidth().padding(18.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp),
      ) {
        Box(modifier = Modifier.size(84.dp), contentAlignment = Alignment.Center) {
          Canvas(modifier = Modifier.size(84.dp)) {
            val strokeWidth = 9.dp.toPx()
            drawArc(
              color = trackColor,
              startAngle = -90f,
              sweepAngle = 360f,
              useCenter = false,
              style = Stroke(width = strokeWidth, cap = StrokeCap.Round),
            )
            if (animatedProgress > 0f) {
              drawArc(
                brush = Brush.sweepGradient(listOf(primaryColor, secondaryColor, primaryColor)),
                startAngle = -90f,
                sweepAngle = 360f * animatedProgress,
                useCenter = false,
                style = Stroke(width = strokeWidth, cap = StrokeCap.Round),
              )
            }
          }
          Text(
            text = "${(animatedProgress * 100).toInt()}%",
            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.SemiBold),
            color = MaterialTheme.colorScheme.onSurface,
          )
        }

        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = if (total == 0) "Listo para planificar" else if (pending == 0) "¡Jornada completada!" else "Progreso de hoy",
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurface,
          )
          Spacer(Modifier.height(4.dp))
          Text(
            text =
              when {
                total == 0 -> "Agrega tus tareas, citas o notas importantes."
                pending == 0 -> "Completaste las $total tareas de hoy."
                else -> "$completed de $total completadas · $pending pendientes"
              },
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }

      Spacer(Modifier.height(14.dp))
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        HeroStatChip(
          icon = Icons.Rounded.CheckCircle,
          label = "Hechas",
          value = completed.toString(),
          tint = MaterialTheme.colorScheme.secondary,
          modifier = Modifier.weight(1f),
        )
        HeroStatChip(
          icon = Icons.Rounded.WarningAmber,
          label = "Atrasadas",
          value = overdue.toString(),
          tint = if (overdue > 0) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant,
          modifier = Modifier.weight(1f),
        )
        HeroStatChip(
          icon = Icons.Rounded.CalendarMonth,
          label = "Eventos",
          value = eventsCount.toString(),
          tint = MaterialTheme.colorScheme.primary,
          modifier = Modifier.weight(1f),
        )
      }
    }
  }
}

@Composable
private fun HeroStatChip(
  icon: ImageVector,
  label: String,
  value: String,
  tint: androidx.compose.ui.graphics.Color,
  modifier: Modifier = Modifier,
) {
  Surface(
    modifier = modifier,
    shape = RoundedCornerShape(14.dp),
    color = MaterialTheme.colorScheme.surfaceVariant,
  ) {
    Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 9.dp)) {
      Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(14.dp))
        Text(
          text = value,
          style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
          color = MaterialTheme.colorScheme.onSurface,
        )
      }
      Spacer(Modifier.height(2.dp))
      Text(
        text = label,
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        maxLines = 1,
      )
    }
  }
}
