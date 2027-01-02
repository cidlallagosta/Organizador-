package com.example

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.BackupFileHelper
import com.example.data.InstalledApp
import com.example.ui.AppDrawerViewModel
import com.example.ui.components.MoveCategoryDialog
import com.example.ui.screens.AppDrawerScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.theme.CajonIaTheme

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    setContent {
      val drawerViewModel: AppDrawerViewModel = viewModel()
      CajonIaTheme {
        Surface(
          modifier = Modifier.fillMaxSize(),
          color = MaterialTheme.colorScheme.background,
        ) {
          CajonIaApp(viewModel = drawerViewModel)
        }
      }
    }
  }
}

@Composable
private fun CajonIaApp(viewModel: AppDrawerViewModel) {
  val uiState by viewModel.uiState.collectAsStateWithLifecycle()
  val context = LocalContext.current
  val lifecycleOwner = LocalLifecycleOwner.current
  val snackbarHostState = remember { SnackbarHostState() }

  // Re-scan installed apps smoothly whenever user returns to the app drawer
  DisposableEffect(lifecycleOwner) {
    var skipInitial = true
    val observer = LifecycleEventObserver { _, event ->
      if (event == Lifecycle.Event.ON_RESUME) {
        if (skipInitial) {
          skipInitial = false
        } else {
          viewModel.refreshApps()
        }
      }
    }
    lifecycleOwner.lifecycle.addObserver(observer)
    onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
  }

  LaunchedEffect(viewModel) {
    viewModel.messages.collect { message ->
      snackbarHostState.showSnackbar(
        message = message,
        duration = SnackbarDuration.Short,
      )
    }
  }

  // Storage Access Framework launchers for anti-reset JSON backup
  val exportLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.CreateDocument("application/json"),
  ) { uri ->
    if (uri != null) viewModel.exportBackupToUri(uri)
  }

  val importLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.OpenDocument(),
  ) { uri ->
    if (uri != null) viewModel.importBackupFromUri(uri)
  }

  val launchApp: (InstalledApp) -> Unit = { app ->
    val intent = context.packageManager.getLaunchIntentForPackage(app.packageName)
    if (intent != null) {
      intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
      runCatching { context.startActivity(intent) }
        .onFailure { viewModel.emitMessage("No se pudo abrir ${app.label}") }
    } else {
      viewModel.emitMessage("${app.label} no tiene actividad de inicio disponible")
    }
  }

  Scaffold(
    containerColor = MaterialTheme.colorScheme.background,
    contentWindowInsets = WindowInsets.safeDrawing,
    snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
  ) { innerPadding ->
    AnimatedContent(
      targetState = uiState.showSettings,
      transitionSpec = {
        fadeIn(tween(180)) togetherWith fadeOut(tween(120))
      },
      label = "drawerSettingsTransition",
      modifier = Modifier.fillMaxSize().padding(innerPadding),
    ) { inSettings ->
      if (inSettings) {
        SettingsScreen(
          uiState = uiState,
          onBack = viewModel::closeSettings,
          onExportSaf = { exportLauncher.launch(BackupFileHelper.DEFAULT_FILE_NAME) },
          onSaveToDownloads = viewModel::saveBackupToDownloads,
          onImportSaf = { importLauncher.launch(arrayOf("application/json", "text/plain", "*/*")) },
          onSaveApiKey = viewModel::saveUserApiKey,
          onClassifyWithAi = viewModel::classifyToolsWithGemini,
          onRescanApps = { viewModel.refreshApps(showFeedback = true) },
          onResetManualCategories = viewModel::resetAllManualOverrides,
        )
      } else {
        AppDrawerScreen(
          uiState = uiState,
          onSearchQueryChange = viewModel::onSearchQueryChange,
          onSelectCategory = viewModel::selectCategory,
          onLaunchApp = launchApp,
          onLongPressApp = viewModel::requestMoveApp,
          onClassifyWithAi = viewModel::classifyToolsWithGemini,
          onOpenSettings = viewModel::openSettings,
        )
      }
    }
  }

  val targetApp = uiState.appToMove
  if (targetApp != null) {
    MoveCategoryDialog(
      app = targetApp,
      icon = uiState.icons[targetApp.packageName],
      onSelectCategory = { newCat -> viewModel.moveAppToCategory(targetApp, newCat) },
      onResetToAuto = { viewModel.resetAppToAuto(targetApp) },
      onDismiss = viewModel::dismissMoveDialog,
    )
  }
}
