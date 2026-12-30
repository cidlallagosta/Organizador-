package com.example

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.CheckBox
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.WbSunny
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CheckBox
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.AppDatabase
import com.example.data.EventEntity
import com.example.data.NoteEntity
import com.example.data.OrganizerRepository
import com.example.data.PreferencesManager
import com.example.data.TaskEntity
import com.example.ui.OrganizerTab
import com.example.ui.OrganizerViewModel
import com.example.ui.SnackbarMessage
import com.example.ui.screens.AgendaScreen
import com.example.ui.screens.NotesScreen
import com.example.ui.screens.TasksScreen
import com.example.ui.screens.TodayScreen
import com.example.ui.sheets.EventEditorSheet
import com.example.ui.sheets.NoteEditorSheet
import com.example.ui.sheets.QuickAddSheet
import com.example.ui.sheets.SettingsSheet
import com.example.ui.sheets.TaskEditorSheet
import com.example.ui.theme.OrganizadorTheme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    setContent {
      val viewModel: OrganizerViewModel =
        viewModel(
          factory =
            viewModelFactory {
              initializer {
                val app = checkNotNull(this[APPLICATION_KEY])
                val db = AppDatabase.getInstance(app)
                val repo = OrganizerRepository(db.taskDao(), db.eventDao(), db.noteDao())
                val prefs = PreferencesManager(app)
                OrganizerViewModel(repo, prefs)
              }
            }
        )
      OrganizadorApp(viewModel = viewModel)
    }
  }
}

private data class NavDestinationMeta(
  val tab: OrganizerTab,
  val activeIcon: ImageVector,
  val inactiveIcon: ImageVector,
)

private val destinations =
  listOf(
    NavDestinationMeta(OrganizerTab.TODAY, Icons.Rounded.WbSunny, Icons.Outlined.WbSunny),
    NavDestinationMeta(OrganizerTab.TASKS, Icons.Rounded.CheckBox, Icons.Outlined.CheckBox),
    NavDestinationMeta(OrganizerTab.AGENDA, Icons.Rounded.CalendarMonth, Icons.Outlined.CalendarMonth),
    NavDestinationMeta(OrganizerTab.NOTES, Icons.Rounded.Description, Icons.Outlined.Description),
  )

@Composable
fun OrganizadorApp(viewModel: OrganizerViewModel) {
  val uiState by viewModel.uiState.collectAsStateWithLifecycle()
  val currentTab by viewModel.currentTab.collectAsStateWithLifecycle()
  val context = LocalContext.current
  val scope = rememberCoroutineScope()
  val snackbarHostState = remember { SnackbarHostState() }

  // Modal sheet states
  var showQuickAdd by remember { mutableStateOf(false) }
  var showSettings by remember { mutableStateOf(false) }
  var editingTask by remember { mutableStateOf<TaskEntity?>(null) }
  var showTaskEditor by remember { mutableStateOf(false) }
  var taskDefaultDay by remember { mutableStateOf<Long?>(null) }
  var editingEvent by remember { mutableStateOf<EventEntity?>(null) }
  var showEventEditor by remember { mutableStateOf(false) }
  var eventDefaultDay by remember { mutableStateOf(uiState.todayEpochDay) }
  var editingNote by remember { mutableStateOf<NoteEntity?>(null) }
  var showNoteEditor by remember { mutableStateOf(false) }

  // Back from secondary tabs returns to Today
  if (currentTab != OrganizerTab.TODAY) {
    BackHandler { viewModel.selectTab(OrganizerTab.TODAY) }
  }

  val undoLabel = stringResource(R.string.action_undo)
  LaunchedEffect(viewModel) {
    viewModel.snackbarEvents.collect { event ->
      when (event) {
        is SnackbarMessage.Info -> {
          snackbarHostState.showSnackbar(event.message, duration = SnackbarDuration.Short)
        }
        is SnackbarMessage.DeletedTask -> {
          val result =
            snackbarHostState.showSnackbar(
              message = "Tarea eliminada",
              actionLabel = undoLabel,
              duration = SnackbarDuration.Short,
            )
          if (result == SnackbarResult.ActionPerformed) viewModel.restoreTask(event.task)
        }
        is SnackbarMessage.DeletedEvent -> {
          val result =
            snackbarHostState.showSnackbar(
              message = "Evento eliminado",
              actionLabel = undoLabel,
              duration = SnackbarDuration.Short,
            )
          if (result == SnackbarResult.ActionPerformed) viewModel.restoreEvent(event.event)
        }
        is SnackbarMessage.DeletedNote -> {
          val result =
            snackbarHostState.showSnackbar(
              message = "Nota eliminada",
              actionLabel = undoLabel,
              duration = SnackbarDuration.Short,
            )
          if (result == SnackbarResult.ActionPerformed) viewModel.restoreNote(event.note)
        }
      }
    }
  }

  val openNewTask: (Long?) -> Unit = { defaultDay ->
    editingTask = null
    taskDefaultDay = defaultDay
    showTaskEditor = true
  }
  val openEditTask: (TaskEntity) -> Unit = { task ->
    editingTask = task
    taskDefaultDay = task.dueDateEpochDay
    showTaskEditor = true
  }
  val openNewEvent: (Long) -> Unit = { day ->
    editingEvent = null
    eventDefaultDay = day
    showEventEditor = true
  }
  val openEditEvent: (EventEntity) -> Unit = { event ->
    editingEvent = event
    eventDefaultDay = event.dateEpochDay
    showEventEditor = true
  }
  val openNewNote: () -> Unit = {
    editingNote = null
    showNoteEditor = true
  }
  val openEditNote: (NoteEntity) -> Unit = { note ->
    editingNote = note
    showNoteEditor = true
  }

  OrganizadorTheme(themeMode = uiState.themeMode) {
    Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
      BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp

        Scaffold(
          containerColor = MaterialTheme.colorScheme.background,
          contentWindowInsets = WindowInsets.safeDrawing,
          snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
          floatingActionButton = {
            when (currentTab) {
              OrganizerTab.TODAY -> {
                ExtendedFloatingActionButton(
                  onClick = { showQuickAdd = true },
                  icon = { Icon(Icons.Rounded.Add, contentDescription = null) },
                  text = { Text(stringResource(R.string.action_new)) },
                  containerColor = MaterialTheme.colorScheme.primary,
                  contentColor = MaterialTheme.colorScheme.onPrimary,
                  shape = RoundedCornerShape(18.dp),
                  elevation = FloatingActionButtonDefaults.elevation(defaultElevation = 3.dp),
                  modifier = Modifier.testTag("fab_quick_add"),
                )
              }
              OrganizerTab.TASKS -> {
                FloatingActionButton(
                  onClick = { openNewTask(uiState.todayEpochDay) },
                  containerColor = MaterialTheme.colorScheme.primary,
                  contentColor = MaterialTheme.colorScheme.onPrimary,
                  shape = RoundedCornerShape(18.dp),
                  modifier = Modifier.testTag("fab_add_task"),
                ) {
                  Icon(Icons.Rounded.Add, contentDescription = "Nueva tarea")
                }
              }
              OrganizerTab.AGENDA -> {
                FloatingActionButton(
                  onClick = { openNewEvent(uiState.selectedAgendaDay) },
                  containerColor = MaterialTheme.colorScheme.primary,
                  contentColor = MaterialTheme.colorScheme.onPrimary,
                  shape = RoundedCornerShape(18.dp),
                  modifier = Modifier.testTag("fab_add_event"),
                ) {
                  Icon(Icons.Rounded.Add, contentDescription = "Nuevo evento")
                }
              }
              OrganizerTab.NOTES -> {
                FloatingActionButton(
                  onClick = openNewNote,
                  containerColor = MaterialTheme.colorScheme.primary,
                  contentColor = MaterialTheme.colorScheme.onPrimary,
                  shape = RoundedCornerShape(18.dp),
                  modifier = Modifier.testTag("fab_add_note"),
                ) {
                  Icon(Icons.Rounded.Add, contentDescription = "Nueva nota")
                }
              }
            }
          },
          bottomBar = {
            if (!useRail) {
              NavigationBar(
                containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                tonalElevation = 2.dp,
              ) {
                destinations.forEach { dest ->
                  val selected = currentTab == dest.tab
                  NavigationBarItem(
                    selected = selected,
                    onClick = { viewModel.selectTab(dest.tab) },
                    icon = {
                      Icon(
                        imageVector = if (selected) dest.activeIcon else dest.inactiveIcon,
                        contentDescription = dest.tab.label,
                      )
                    },
                    label = { Text(dest.tab.label) },
                    colors =
                      NavigationBarItemDefaults.colors(
                        selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
                        selectedTextColor = MaterialTheme.colorScheme.primary,
                        indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                      ),
                    modifier = Modifier.testTag("nav_${dest.tab.route}"),
                  )
                }
              }
            }
          },
        ) { innerPadding ->
          Row(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
            if (useRail) {
              NavigationRail(
                containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                modifier = Modifier.windowInsetsPadding(WindowInsets(0, 0, 0, 0)),
              ) {
                destinations.forEach { dest ->
                  val selected = currentTab == dest.tab
                  NavigationRailItem(
                    selected = selected,
                    onClick = { viewModel.selectTab(dest.tab) },
                    icon = {
                      Icon(
                        imageVector = if (selected) dest.activeIcon else dest.inactiveIcon,
                        contentDescription = dest.tab.label,
                      )
                    },
                    label = { Text(dest.tab.label) },
                    colors =
                      NavigationRailItemDefaults.colors(
                        selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
                        selectedTextColor = MaterialTheme.colorScheme.primary,
                        indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                      ),
                    modifier = Modifier.testTag("rail_${dest.tab.route}"),
                  )
                }
              }
            }

            AnimatedContent(
              targetState = currentTab,
              transitionSpec = {
                fadeIn(animationSpec = tween(180)) togetherWith fadeOut(animationSpec = tween(120))
              },
              label = "tabTransition",
              modifier = Modifier.weight(1f).fillMaxSize(),
            ) { tab ->
              when (tab) {
                OrganizerTab.TODAY ->
                  TodayScreen(
                    uiState = uiState,
                    onToggleTask = viewModel::toggleTaskCompleted,
                    onEditTask = openEditTask,
                    onDeleteTask = viewModel::deleteTask,
                    onNewTask = { openNewTask(uiState.todayEpochDay) },
                    onEditEvent = openEditEvent,
                    onOpenAgenda = { viewModel.selectTab(OrganizerTab.AGENDA) },
                    onOpenSettings = { showSettings = true },
                  )
                OrganizerTab.TASKS ->
                  TasksScreen(
                    uiState = uiState,
                    onToggleTask = viewModel::toggleTaskCompleted,
                    onEditTask = openEditTask,
                    onDeleteTask = viewModel::deleteTask,
                    onNewTask = { openNewTask(uiState.todayEpochDay) },
                  )
                OrganizerTab.AGENDA ->
                  AgendaScreen(
                    uiState = uiState,
                    onSelectDay = viewModel::selectAgendaDay,
                    onJumpToToday = viewModel::jumpAgendaToToday,
                    onShiftMonth = viewModel::shiftCalendarMonth,
                    onNewEventForDay = openNewEvent,
                    onEditEvent = openEditEvent,
                    onDeleteEvent = viewModel::deleteEvent,
                    onToggleTask = viewModel::toggleTaskCompleted,
                    onEditTask = openEditTask,
                    onDeleteTask = viewModel::deleteTask,
                  )
                OrganizerTab.NOTES ->
                  NotesScreen(
                    uiState = uiState,
                    onToggleGridMode = viewModel::toggleNotesGridMode,
                    onEditNote = openEditNote,
                    onTogglePin = viewModel::toggleNotePinned,
                    onNewNote = openNewNote,
                  )
              }
            }
          }
        }
      }

      if (showQuickAdd) {
        QuickAddSheet(
          onDismiss = { showQuickAdd = false },
          onAddTask = { openNewTask(uiState.todayEpochDay) },
          onAddEvent = { openNewEvent(uiState.todayEpochDay) },
          onAddNote = openNewNote,
        )
      }

      if (showTaskEditor) {
        TaskEditorSheet(
          initialTask = editingTask,
          defaultDueDay = taskDefaultDay,
          onDismiss = { showTaskEditor = false },
          onSave = viewModel::saveTask,
          onDelete = viewModel::deleteTask,
        )
      }

      if (showEventEditor) {
        EventEditorSheet(
          initialEvent = editingEvent,
          defaultEpochDay = eventDefaultDay,
          onDismiss = { showEventEditor = false },
          onSave = viewModel::saveEvent,
          onDelete = viewModel::deleteEvent,
        )
      }

      if (showNoteEditor) {
        NoteEditorSheet(
          initialNote = editingNote,
          onDismiss = { showNoteEditor = false },
          onSave = viewModel::saveNote,
          onDelete = viewModel::deleteNote,
        )
      }

      if (showSettings) {
        SettingsSheet(
          themeMode = uiState.themeMode,
          completedTasksCount = uiState.tasks.count { it.completed },
          onSelectThemeMode = viewModel::setThemeMode,
          onCopySummary = {
            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
            clipboard.setPrimaryClip(ClipData.newPlainText("Resumen Organizador", uiState.buildPlainTextSummary()))
            scope.launch {
              snackbarHostState.showSnackbar("Resumen copiado al portapapeles")
            }
          },
          onClearCompletedTasks = viewModel::clearCompletedTasks,
          onDismiss = { showSettings = false },
        )
      }
    }
  }
}
