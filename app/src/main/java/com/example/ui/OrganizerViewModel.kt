package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.EventEntity
import com.example.data.NoteEntity
import com.example.data.OrganizerRepository
import com.example.data.PreferencesManager
import com.example.data.TaskCategory
import com.example.data.TaskEntity
import com.example.data.TaskPriority
import com.example.ui.theme.ThemeMode
import com.example.util.DateUtils
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class OrganizerTab(val route: String, val label: String) {
  TODAY("today", "Hoy"),
  TASKS("tasks", "Tareas"),
  AGENDA("agenda", "Agenda"),
  NOTES("notes", "Notas"),
}

enum class TodayFilter(val label: String) {
  ALL("Todas"),
  HIGH("Alta"),
  PENDING("Pendientes"),
  COMPLETED("Hechas"),
}

enum class TasksStatusFilter(val label: String) {
  PENDING("Pendientes"),
  ALL("Todas"),
  COMPLETED("Hechas"),
}

sealed interface SnackbarMessage {
  data class Info(val message: String) : SnackbarMessage
  data class DeletedTask(val task: TaskEntity) : SnackbarMessage
  data class DeletedEvent(val event: EventEntity) : SnackbarMessage
  data class DeletedNote(val note: NoteEntity) : SnackbarMessage
}

data class OrganizerUiState(
  val tasks: List<TaskEntity> = emptyList(),
  val events: List<EventEntity> = emptyList(),
  val notes: List<NoteEntity> = emptyList(),
  val todayEpochDay: Long = DateUtils.todayEpochDay(),
  val selectedAgendaDay: Long = DateUtils.todayEpochDay(),
  val calendarMonthYear: Int = DateUtils.yearOf(DateUtils.todayEpochDay()),
  val calendarMonthZeroBased: Int = DateUtils.monthOf(DateUtils.todayEpochDay()),
  val themeMode: ThemeMode = ThemeMode.SYSTEM,
  val notesGridMode: Boolean = true,
) {
  val todayTasks: List<TaskEntity>
    get() =
      tasks.filter {
        it.dueDateEpochDay == null || it.dueDateEpochDay <= todayEpochDay
      }

  val overdueTasks: List<TaskEntity>
    get() =
      tasks.filter {
        !it.completed && it.dueDateEpochDay != null && it.dueDateEpochDay < todayEpochDay
      }

  val todayDueOrOverdueCount: Int
    get() = tasks.count { it.dueDateEpochDay == todayEpochDay || (!it.completed && (it.dueDateEpochDay ?: Long.MAX_VALUE) < todayEpochDay) }

  val todayCompletedCount: Int
    get() = tasks.count { it.completed && (it.dueDateEpochDay == null || it.dueDateEpochDay <= todayEpochDay) }

  val todayEvents: List<EventEntity>
    get() = events.filter { it.dateEpochDay == todayEpochDay }

  val pendingTotalCount: Int
    get() = tasks.count { !it.completed }

  fun buildPlainTextSummary(): String {
    val sb = StringBuilder()
    sb.appendLine("ORGANIZADOR — ${DateUtils.formatFullDateHeader(todayEpochDay)}")
    sb.appendLine()
    val pending = tasks.filter { !it.completed && (it.dueDateEpochDay == null || it.dueDateEpochDay <= todayEpochDay) }
      .sortedWith(compareBy({ it.dueDateEpochDay ?: Long.MAX_VALUE }, { TaskPriority.fromKey(it.priority).sortRank }))
    sb.appendLine("Tareas pendientes (${pending.size}):")
    if (pending.isEmpty()) {
      sb.appendLine("• Todo al día")
    } else {
      pending.forEach { t ->
        val prio = TaskPriority.fromKey(t.priority).label
        val time = t.dueTimeMinutes?.let { " · ${DateUtils.formatMinutes(it)}" }.orEmpty()
        sb.appendLine("• ${t.title} [$prio]$time")
      }
    }
    sb.appendLine()
    sb.appendLine("Agenda de hoy (${todayEvents.size}):")
    if (todayEvents.isEmpty()) {
      sb.appendLine("• Sin eventos programados")
    } else {
      todayEvents.forEach { e ->
        val time = if (e.allDay) "Todo el día" else "${DateUtils.formatMinutes(e.startMinutes)}–${DateUtils.formatMinutes(e.endMinutes)}"
        sb.appendLine("• $time: ${e.title}")
      }
    }
    return sb.toString().trim()
  }
}

class OrganizerViewModel(
  private val repository: OrganizerRepository,
  private val preferencesManager: PreferencesManager,
) : ViewModel() {

  private val todayDay = DateUtils.todayEpochDay()
  private val _selectedAgendaDay = MutableStateFlow(todayDay)
  private val _calendarMonthYear = MutableStateFlow(DateUtils.yearOf(todayDay))
  private val _calendarMonthZeroBased = MutableStateFlow(DateUtils.monthOf(todayDay))
  private val _themeMode = MutableStateFlow(preferencesManager.getThemeMode())
  private val _notesGridMode = MutableStateFlow(preferencesManager.isNotesGridMode())

  private val _snackbarEvents = MutableSharedFlow<SnackbarMessage>(extraBufferCapacity = 8)
  val snackbarEvents: SharedFlow<SnackbarMessage> = _snackbarEvents.asSharedFlow()

  private val _currentTab = MutableStateFlow(OrganizerTab.TODAY)
  val currentTab: StateFlow<OrganizerTab> = _currentTab.asStateFlow()

  val uiState: StateFlow<OrganizerUiState> =
    combine(
        repository.allTasks,
        repository.allEvents,
        repository.allNotes,
        _selectedAgendaDay,
        combine(_calendarMonthYear, _calendarMonthZeroBased, _themeMode, _notesGridMode) { y, m, t, g ->
          Quadruple(y, m, t, g)
        },
      ) { tasks, events, notes, selectedDay, meta ->
        OrganizerUiState(
          tasks = tasks,
          events = events,
          notes = notes,
          todayEpochDay = DateUtils.todayEpochDay(),
          selectedAgendaDay = selectedDay,
          calendarMonthYear = meta.first,
          calendarMonthZeroBased = meta.second,
          themeMode = meta.third,
          notesGridMode = meta.fourth,
        )
      }
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000L),
        initialValue =
          OrganizerUiState(
            themeMode = _themeMode.value,
            notesGridMode = _notesGridMode.value,
          ),
      )

  fun selectTab(tab: OrganizerTab) {
    _currentTab.value = tab
  }

  fun selectAgendaDay(epochDay: Long) {
    _selectedAgendaDay.value = epochDay
    _calendarMonthYear.value = DateUtils.yearOf(epochDay)
    _calendarMonthZeroBased.value = DateUtils.monthOf(epochDay)
  }

  fun jumpAgendaToToday() {
    selectAgendaDay(DateUtils.todayEpochDay())
  }

  fun shiftCalendarMonth(deltaMonths: Int) {
    val total = _calendarMonthYear.value * 12 + _calendarMonthZeroBased.value + deltaMonths
    val newYear = total / 12
    val newMonth = total % 12
    _calendarMonthYear.value = if (newMonth < 0) newYear - 1 else newYear
    _calendarMonthZeroBased.value = if (newMonth < 0) newMonth + 12 else newMonth
  }

  fun setThemeMode(mode: ThemeMode) {
    _themeMode.value = mode
    preferencesManager.setThemeMode(mode)
  }

  fun toggleNotesGridMode() {
    val next = !_notesGridMode.value
    _notesGridMode.value = next
    preferencesManager.setNotesGridMode(next)
  }

  // Task Actions
  fun saveTask(task: TaskEntity) {
    if (task.title.isBlank()) return
    viewModelScope.launch {
      repository.saveTask(task.copy(title = task.title.trim(), description = task.description.trim()))
      _snackbarEvents.emit(
        SnackbarMessage.Info(if (task.id == 0L) "Tarea añadida" else "Tarea actualizada")
      )
    }
  }

  fun toggleTaskCompleted(task: TaskEntity) {
    viewModelScope.launch {
      repository.toggleTaskCompleted(task)
    }
  }

  fun toggleSubtask(task: TaskEntity, subtaskId: String) {
    viewModelScope.launch {
      repository.toggleSubtask(task, subtaskId)
    }
  }

  fun rescheduleTaskToToday(task: TaskEntity) {
    viewModelScope.launch {
      repository.saveTask(task.copy(dueDateEpochDay = DateUtils.todayEpochDay()))
      _snackbarEvents.emit(SnackbarMessage.Info("Movida para hoy"))
    }
  }

  fun deleteTask(task: TaskEntity) {
    viewModelScope.launch {
      repository.deleteTask(task)
      _snackbarEvents.emit(SnackbarMessage.DeletedTask(task))
    }
  }

  fun restoreTask(task: TaskEntity) {
    viewModelScope.launch {
      repository.restoreTask(task)
    }
  }

  fun clearCompletedTasks() {
    viewModelScope.launch {
      repository.clearCompletedTasks()
      _snackbarEvents.emit(SnackbarMessage.Info("Tareas completadas eliminadas"))
    }
  }

  // Event Actions
  fun saveEvent(event: EventEntity) {
    if (event.title.isBlank()) return
    viewModelScope.launch {
      val safeEnd = if (event.endMinutes <= event.startMinutes) (event.startMinutes + 30).coerceAtMost(23 * 60 + 59) else event.endMinutes
      repository.saveEvent(
        event.copy(
          title = event.title.trim(),
          description = event.description.trim(),
          location = event.location.trim(),
          endMinutes = safeEnd,
        )
      )
      _snackbarEvents.emit(
        SnackbarMessage.Info(if (event.id == 0L) "Evento guardado" else "Evento actualizado")
      )
    }
  }

  fun deleteEvent(event: EventEntity) {
    viewModelScope.launch {
      repository.deleteEvent(event)
      _snackbarEvents.emit(SnackbarMessage.DeletedEvent(event))
    }
  }

  fun restoreEvent(event: EventEntity) {
    viewModelScope.launch {
      repository.restoreEvent(event)
    }
  }

  // Note Actions
  fun saveNote(note: NoteEntity) {
    if (note.title.isBlank() && note.content.isBlank() && (!note.isChecklist || note.checklistJson == "[]")) {
      return
    }
    viewModelScope.launch {
      repository.saveNote(
        note.copy(
          title = note.title.trim(),
          content = note.content.trim(),
        )
      )
      _snackbarEvents.emit(
        SnackbarMessage.Info(if (note.id == 0L) "Nota guardada" else "Nota actualizada")
      )
    }
  }

  fun toggleNotePinned(note: NoteEntity) {
    viewModelScope.launch {
      repository.toggleNotePinned(note)
    }
  }

  fun toggleNoteChecklistItem(note: NoteEntity, itemId: String) {
    viewModelScope.launch {
      repository.toggleNoteChecklistItem(note, itemId)
    }
  }

  fun deleteNote(note: NoteEntity) {
    viewModelScope.launch {
      repository.deleteNote(note)
      _snackbarEvents.emit(SnackbarMessage.DeletedNote(note))
    }
  }

  fun restoreNote(note: NoteEntity) {
    viewModelScope.launch {
      repository.restoreNote(note)
    }
  }

  private data class Quadruple<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)
}

/** Shared helper to filter tasks matching a search query. */
fun TaskEntity.matchesQuery(query: String): Boolean {
  if (query.isBlank()) return true
  val q = query.trim().lowercase()
  return title.lowercase().contains(q) ||
    description.lowercase().contains(q) ||
    TaskCategory.fromKey(category).label.lowercase().contains(q)
}

fun NoteEntity.matchesQuery(query: String): Boolean {
  if (query.isBlank()) return true
  val q = query.trim().lowercase()
  return title.lowercase().contains(q) ||
    content.lowercase().contains(q) ||
    checklistJson.lowercase().contains(q) ||
    TaskCategory.fromKey(category).label.lowercase().contains(q)
}

fun EventEntity.matchesQuery(query: String): Boolean {
  if (query.isBlank()) return true
  val q = query.trim().lowercase()
  return title.lowercase().contains(q) ||
    description.lowercase().contains(q) ||
    location.lowercase().contains(q) ||
    TaskCategory.fromKey(category).label.lowercase().contains(q)
}
