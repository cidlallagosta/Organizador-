package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.outlined.EventAvailable
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CalendarViewMonth
import androidx.compose.material.icons.rounded.CalendarViewWeek
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.EventEntity
import com.example.data.TaskEntity
import com.example.ui.OrganizerUiState
import com.example.ui.components.EventCard
import com.example.ui.components.SectionHeader
import com.example.ui.components.TaskCard
import com.example.util.DateUtils

@Composable
fun AgendaScreen(
  uiState: OrganizerUiState,
  onSelectDay: (Long) -> Unit,
  onJumpToToday: () -> Unit,
  onShiftMonth: (Int) -> Unit,
  onNewEventForDay: (Long) -> Unit,
  onEditEvent: (EventEntity) -> Unit,
  onDeleteEvent: (EventEntity) -> Unit,
  onToggleTask: (TaskEntity) -> Unit,
  onEditTask: (TaskEntity) -> Unit,
  onDeleteTask: (TaskEntity) -> Unit,
  modifier: Modifier = Modifier,
) {
  var showMonthGrid by rememberSaveable { mutableStateOf(false) }

  val eventDays = remember(uiState.events) { uiState.events.map { it.dateEpochDay }.toSet() }
  val taskDays = remember(uiState.tasks) { uiState.tasks.filter { !it.completed && it.dueDateEpochDay != null }.mapNotNull { it.dueDateEpochDay }.toSet() }

  val selectedEvents =
    remember(uiState.events, uiState.selectedAgendaDay) {
      uiState.events.filter { it.dateEpochDay == uiState.selectedAgendaDay }
        .sortedWith(compareBy({ !it.allDay }, { it.startMinutes }))
    }
  val selectedTasks =
    remember(uiState.tasks, uiState.selectedAgendaDay) {
      uiState.tasks.filter { it.dueDateEpochDay == uiState.selectedAgendaDay }
        .sortedBy { it.completed }
    }

  val weekDays = remember(uiState.selectedAgendaDay) { DateUtils.weekEpochDays(uiState.selectedAgendaDay) }
  val monthCells =
    remember(uiState.calendarMonthYear, uiState.calendarMonthZeroBased) {
      DateUtils.monthGrid(uiState.calendarMonthYear, uiState.calendarMonthZeroBased)
    }

  Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    LazyColumn(
      modifier = Modifier.fillMaxSize().widthIn(max = 760.dp),
      contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 16.dp, bottom = 104.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      // Header
      item {
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = "Agenda",
              style = MaterialTheme.typography.displayLarge,
              color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
              text = DateUtils.formatMonthYear(uiState.calendarMonthYear, uiState.calendarMonthZeroBased),
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.primary,
            )
          }
          Row(verticalAlignment = Alignment.CenterVertically) {
            if (uiState.selectedAgendaDay != uiState.todayEpochDay) {
              Surface(
                modifier =
                  Modifier.minimumInteractiveComponentSize()
                    .clip(CircleShape)
                    .clickable(onClick = onJumpToToday)
                    .testTag("agenda_jump_today"),
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primaryContainer,
              ) {
                Text(
                  text = stringResource(R.string.action_back_to_today),
                  style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                  color = MaterialTheme.colorScheme.onPrimaryContainer,
                  modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                )
              }
            }
            IconButton(
              onClick = { showMonthGrid = !showMonthGrid },
              modifier = Modifier.testTag("agenda_toggle_month"),
            ) {
              Icon(
                imageVector = if (showMonthGrid) Icons.Rounded.CalendarViewWeek else Icons.Rounded.CalendarViewMonth,
                contentDescription = if (showMonthGrid) "Ver semana" else "Ver mes completo",
                tint = MaterialTheme.colorScheme.onSurface,
              )
            }
          }
        }
      }

      // Calendar Card (Week strip or Month grid)
      item {
        Surface(
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(22.dp),
          color = MaterialTheme.colorScheme.surfaceContainerLowest,
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        ) {
          Column(modifier = Modifier.fillMaxWidth().padding(12.dp)) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.SpaceBetween,
            ) {
              IconButton(
                onClick = { if (showMonthGrid) onShiftMonth(-1) else onSelectDay(uiState.selectedAgendaDay - 7) },
                modifier = Modifier.testTag("agenda_prev_period"),
              ) {
                Icon(
                  imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                  contentDescription = stringResource(R.string.content_desc_prev_month),
                )
              }
              Text(
                text =
                  if (showMonthGrid) DateUtils.formatMonthYear(uiState.calendarMonthYear, uiState.calendarMonthZeroBased)
                  else "${DateUtils.formatShortDate(weekDays.first())} – ${DateUtils.formatShortDate(weekDays.last())}",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
              )
              IconButton(
                onClick = { if (showMonthGrid) onShiftMonth(1) else onSelectDay(uiState.selectedAgendaDay + 7) },
                modifier = Modifier.testTag("agenda_next_period"),
              ) {
                Icon(
                  imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                  contentDescription = stringResource(R.string.content_desc_next_month),
                )
              }
            }

            // Weekday initials
            Row(modifier = Modifier.fillMaxWidth()) {
              listOf("L", "M", "X", "J", "V", "S", "D").forEach { d ->
                Text(
                  text = d,
                  style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                  textAlign = TextAlign.Center,
                  modifier = Modifier.weight(1f).padding(vertical = 4.dp),
                )
              }
            }

            AnimatedVisibility(visible = !showMonthGrid) {
              Row(modifier = Modifier.fillMaxWidth().padding(top = 4.dp)) {
                weekDays.forEach { day ->
                  CalendarDayCell(
                    epochDay = day,
                    isToday = day == uiState.todayEpochDay,
                    isSelected = day == uiState.selectedAgendaDay,
                    hasEvent = day in eventDays,
                    hasTask = day in taskDays,
                    onClick = { onSelectDay(day) },
                    modifier = Modifier.weight(1f),
                  )
                }
              }
            }

            AnimatedVisibility(visible = showMonthGrid) {
              Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                monthCells.chunked(7).forEach { week ->
                  Row(modifier = Modifier.fillMaxWidth()) {
                    week.forEach { day ->
                      if (day == null) {
                        Spacer(modifier = Modifier.weight(1f).height(48.dp))
                      } else {
                        CalendarDayCell(
                          epochDay = day,
                          isToday = day == uiState.todayEpochDay,
                          isSelected = day == uiState.selectedAgendaDay,
                          hasEvent = day in eventDays,
                          hasTask = day in taskDays,
                          onClick = { onSelectDay(day) },
                          modifier = Modifier.weight(1f),
                        )
                      }
                    }
                  }
                }
              }
            }
          }
        }
      }

      // Selected Day Header
      item {
        SectionHeader(
          title = DateUtils.formatFullDateHeader(uiState.selectedAgendaDay),
          count = selectedEvents.size + selectedTasks.size,
          actionLabel = "+ Evento",
          onActionClick = { onNewEventForDay(uiState.selectedAgendaDay) },
        )
      }

      if (selectedEvents.isEmpty() && selectedTasks.isEmpty()) {
        item {
          Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(22.dp),
            color = MaterialTheme.colorScheme.surfaceContainerLowest,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
          ) {
            Column(
              modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 28.dp),
              horizontalAlignment = Alignment.CenterHorizontally,
            ) {
              Icon(
                imageVector = Icons.Outlined.EventAvailable,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.secondary,
                modifier = Modifier.size(40.dp),
              )
              Spacer(Modifier.height(10.dp))
              Text(
                text = "Día libre",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
              )
              Spacer(Modifier.height(4.dp))
              Text(
                text = "No hay eventos ni tareas vencidas para esta fecha.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
              )
              Spacer(Modifier.height(16.dp))
              OutlinedButton(
                onClick = { onNewEventForDay(uiState.selectedAgendaDay) },
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.primary),
                modifier = Modifier.testTag("agenda_empty_add_event"),
              ) {
                Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text("Programar evento")
              }
            }
          }
        }
      } else {
        if (selectedEvents.isNotEmpty()) {
          items(selectedEvents, key = { "ag_ev_${it.id}" }) { event ->
            EventCard(
              event = event,
              onClick = { onEditEvent(event) },
              onDelete = { onDeleteEvent(event) },
            )
          }
        }
        if (selectedTasks.isNotEmpty()) {
          item {
            Text(
              text = "Tareas para este día",
              style = MaterialTheme.typography.titleSmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = Modifier.padding(top = 6.dp),
            )
          }
          items(selectedTasks, key = { "ag_tk_${it.id}" }) { task ->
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
}

@Composable
private fun CalendarDayCell(
  epochDay: Long,
  isToday: Boolean,
  isSelected: Boolean,
  hasEvent: Boolean,
  hasTask: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val bgColor =
    when {
      isSelected -> MaterialTheme.colorScheme.primary
      isToday -> MaterialTheme.colorScheme.primaryContainer
      else -> Color.Transparent
    }
  val textColor =
    when {
      isSelected -> MaterialTheme.colorScheme.onPrimary
      isToday -> MaterialTheme.colorScheme.onPrimaryContainer
      else -> MaterialTheme.colorScheme.onSurface
    }

  Box(
    modifier =
      modifier
        .minimumInteractiveComponentSize()
        .height(50.dp)
        .clip(RoundedCornerShape(14.dp))
        .background(bgColor)
        .clickable(onClick = onClick)
        .testTag("agenda_day_$epochDay"),
    contentAlignment = Alignment.Center,
  ) {
    Column(
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.Center,
    ) {
      Text(
        text = DateUtils.dayOfMonth(epochDay).toString(),
        style = MaterialTheme.typography.titleSmall.copy(fontWeight = if (isSelected || isToday) FontWeight.Bold else FontWeight.Medium),
        color = textColor,
      )
      Spacer(Modifier.height(3.dp))
      Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
        if (hasEvent) {
          Box(
            modifier =
              Modifier.size(5.dp)
                .clip(CircleShape)
                .background(if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.primary)
          )
        }
        if (hasTask) {
          Box(
            modifier =
              Modifier.size(5.dp)
                .clip(CircleShape)
                .background(if (isSelected) MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.8f) else MaterialTheme.colorScheme.secondary)
          )
        }
        if (!hasEvent && !hasTask) {
          Spacer(Modifier.size(5.dp))
        }
      }
    }
  }
}
