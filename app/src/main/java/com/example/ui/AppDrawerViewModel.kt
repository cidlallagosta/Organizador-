package com.example.ui

import android.app.Application
import android.net.Uri
import androidx.compose.ui.graphics.ImageBitmap
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.ApiKeySource
import com.example.data.AppCategory
import com.example.data.AppClassifier
import com.example.data.AppScanner
import com.example.data.AssignmentSource
import com.example.data.BackupFileHelper
import com.example.data.DrawerPreferences
import com.example.data.GeminiClassifierService
import com.example.data.InstalledApp
import com.example.data.RawInstalledApp
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class CategoryBucket(
  val category: AppCategory,
  val apps: List<InstalledApp>,
)

data class AppDrawerUiState(
  val isLoading: Boolean = true,
  val isClassifyingWithAi: Boolean = false,
  val isBackupBusy: Boolean = false,
  val apps: List<InstalledApp> = emptyList(),
  val icons: Map<String, ImageBitmap> = emptyMap(),
  val buckets: List<CategoryBucket> = emptyList(),
  val selectedCategory: AppCategory? = null,
  val searchQuery: String = "",
  val manualCount: Int = 0,
  val aiCount: Int = 0,
  val toolsCount: Int = 0,
  val userApiKey: String = "",
  val apiKeySource: ApiKeySource = ApiKeySource.NONE,
  val showSettings: Boolean = false,
  val appToMove: InstalledApp? = null,
) {
  val activeCategory: AppCategory?
    get() = selectedCategory?.takeIf { sel -> buckets.any { it.category == sel } }
      ?: buckets.firstOrNull()?.category

  val visibleApps: List<InstalledApp>
    get() {
      val q = searchQuery.trim().lowercase()
      return if (q.isNotBlank()) {
        apps.filter {
          it.label.lowercase().contains(q) ||
            it.packageName.lowercase().contains(q) ||
            it.category.displayName.lowercase().contains(q)
        }
      } else {
        val current = activeCategory ?: return emptyList()
        buckets.firstOrNull { it.category == current }?.apps.orEmpty()
      }
    }
}

class AppDrawerViewModel @JvmOverloads constructor(
  application: Application,
  private val scanner: AppScanner = AppScanner(application),
  private val prefs: DrawerPreferences = DrawerPreferences(application),
  private val geminiService: GeminiClassifierService = GeminiClassifierService(),
) : AndroidViewModel(application) {

  private var rawApps: List<RawInstalledApp> = emptyList()
  private var manualOverrides: Map<String, AppCategory> = prefs.loadManualOverrides()
  private var aiOverrides: Map<String, AppCategory> = prefs.loadAiOverrides()

  private val _uiState = MutableStateFlow(
    AppDrawerUiState(
      userApiKey = prefs.getUserGeminiApiKey(),
      apiKeySource = prefs.getEffectiveGeminiApiKey().second,
    )
  )
  val uiState: StateFlow<AppDrawerUiState> = _uiState.asStateFlow()

  private val _messages = MutableSharedFlow<String>(extraBufferCapacity = 8)
  val messages: SharedFlow<String> = _messages.asSharedFlow()

  init {
    refreshApps()
  }

  fun refreshApps(showFeedback: Boolean = false) {
    viewModelScope.launch {
      if (rawApps.isEmpty()) {
        _uiState.update { it.copy(isLoading = true) }
      }
      val scan = scanner.scanInstalledApps()
      rawApps = scan.apps
      rebuildState(icons = scan.icons, isLoading = false)
      if (showFeedback) {
        _messages.emit("Escaneo completado: ${scan.apps.size} apps detectadas")
      }
    }
  }

  fun onSearchQueryChange(query: String) {
    _uiState.update { it.copy(searchQuery = query) }
  }

  fun selectCategory(category: AppCategory) {
    _uiState.update { it.copy(selectedCategory = category) }
  }

  fun openSettings() {
    _uiState.update {
      it.copy(
        showSettings = true,
        userApiKey = prefs.getUserGeminiApiKey(),
        apiKeySource = prefs.getEffectiveGeminiApiKey().second,
      )
    }
  }

  fun closeSettings() {
    _uiState.update { it.copy(showSettings = false) }
  }

  fun requestMoveApp(app: InstalledApp) {
    _uiState.update { it.copy(appToMove = app) }
  }

  fun dismissMoveDialog() {
    _uiState.update { it.copy(appToMove = null) }
  }

  fun moveAppToCategory(app: InstalledApp, newCategory: AppCategory) {
    manualOverrides = prefs.setManualCategory(app.packageName, newCategory)
    _uiState.update { it.copy(appToMove = null) }
    rebuildState()
    viewModelScope.launch {
      _messages.emit("${app.label} movida a ${newCategory.displayName}")
    }
  }

  fun resetAppToAuto(app: InstalledApp) {
    manualOverrides = prefs.clearManualCategory(app.packageName)
    _uiState.update { it.copy(appToMove = null) }
    rebuildState()
    viewModelScope.launch {
      _messages.emit("${app.label} restablecida a su categoría automática")
    }
  }

  fun resetAllManualOverrides() {
    prefs.clearAllManualOverrides()
    manualOverrides = emptyMap()
    rebuildState()
    viewModelScope.launch {
      _messages.emit("Se restablecieron las categorías manuales")
    }
  }

  fun saveUserApiKey(key: String) {
    prefs.setUserGeminiApiKey(key)
    val (_, source) = prefs.getEffectiveGeminiApiKey()
    _uiState.update { it.copy(userApiKey = prefs.getUserGeminiApiKey(), apiKeySource = source) }
    viewModelScope.launch {
      _messages.emit(
        if (key.isBlank()) "Clave personalizada eliminada"
        else "Clave de Gemini guardada en Ajustes"
      )
    }
  }

  fun classifyToolsWithGemini() {
    val state = _uiState.value
    if (state.isClassifyingWithAi) return

    val (apiKey, _) = prefs.getEffectiveGeminiApiKey()
    if (apiKey.isBlank()) {
      viewModelScope.launch {
        _messages.emit("Añade una clave de Gemini en Ajustes para usar la clasificación IA")
      }
      return
    }

    val candidates = state.apps.filter {
      it.category == AppCategory.HERRAMIENTAS && it.source != AssignmentSource.MANUAL
    }
    if (candidates.isEmpty()) {
      viewModelScope.launch {
        _messages.emit("No hay apps pendientes en Herramientas para clasificar")
      }
      return
    }

    viewModelScope.launch {
      _uiState.update { it.copy(isClassifyingWithAi = true) }
      val result = geminiService.classifyApps(apiKey = apiKey, apps = candidates)
      result.fold(
        onSuccess = { map ->
          if (map.isNotEmpty()) {
            aiOverrides = prefs.mergeAiOverrides(map)
            rebuildState()
          }
          val moved = map.count { (_, cat) -> cat != AppCategory.HERRAMIENTAS }
          _messages.emit(
            if (moved > 0) "IA organizó $moved de ${candidates.size} apps"
            else "IA revisó ${candidates.size} apps; todas encajan en Herramientas"
          )
        },
        onFailure = { error ->
          _messages.emit(error.message ?: "Error al clasificar con Gemini")
        },
      )
      _uiState.update { it.copy(isClassifyingWithAi = false) }
    }
  }

  fun exportBackupToUri(uri: Uri) {
    viewModelScope.launch {
      _uiState.update { it.copy(isBackupBusy = true) }
      val json = prefs.exportToJson(manualOverrides, aiOverrides)
      BackupFileHelper.writeJsonToUri(getApplication(), uri, json).fold(
        onSuccess = {
          val total = (manualOverrides.keys + aiOverrides.keys).size
          _messages.emit("Copia exportada ($total apps personalizadas)")
        },
        onFailure = { e ->
          _messages.emit(e.localizedMessage ?: "No se pudo exportar el archivo JSON")
        },
      )
      _uiState.update { it.copy(isBackupBusy = false) }
    }
  }

  fun saveBackupToDownloads() {
    viewModelScope.launch {
      _uiState.update { it.copy(isBackupBusy = true) }
      val json = prefs.exportToJson(manualOverrides, aiOverrides)
      BackupFileHelper.saveJsonToDownloads(getApplication(), json).fold(
        onSuccess = { path ->
          _messages.emit("Guardado en $path")
        },
        onFailure = { e ->
          _messages.emit(e.localizedMessage ?: "Error al guardar en Descargas")
        },
      )
      _uiState.update { it.copy(isBackupBusy = false) }
    }
  }

  fun importBackupFromUri(uri: Uri) {
    viewModelScope.launch {
      _uiState.update { it.copy(isBackupBusy = true) }
      val readResult = BackupFileHelper.readJsonFromUri(getApplication(), uri)
      readResult.fold(
        onSuccess = { jsonText ->
          prefs.importFromJson(jsonText).fold(
            onSuccess = { imported ->
              manualOverrides = imported.manualOverrides
              aiOverrides = imported.aiOverrides
              rebuildState()
              _messages.emit("Orden restaurado (${imported.restoredCount} apps)")
            },
            onFailure = { e ->
              _messages.emit(e.localizedMessage ?: "Archivo JSON inválido")
            },
          )
        },
        onFailure = { e ->
          _messages.emit(e.localizedMessage ?: "No se pudo leer el archivo JSON")
        },
      )
      _uiState.update { it.copy(isBackupBusy = false) }
    }
  }

  fun emitMessage(msg: String) {
    viewModelScope.launch { _messages.emit(msg) }
  }

  private fun rebuildState(
    icons: Map<String, ImageBitmap>? = null,
    isLoading: Boolean = _uiState.value.isLoading,
  ) {
    val resolved = rawApps.map { raw ->
      val (category, source) = AppClassifier.resolve(
        label = raw.label,
        packageName = raw.packageName,
        nativeCategory = raw.nativeCategory,
        manualOverrides = manualOverrides,
        aiOverrides = aiOverrides,
      )
      InstalledApp(
        packageName = raw.packageName,
        label = raw.label,
        nativeCategory = raw.nativeCategory,
        category = category,
        source = source,
      )
    }

    val grouped = resolved.groupBy { it.category }
    val buckets = AppCategory.entries.mapNotNull { cat ->
      val list = grouped[cat]
      if (list.isNullOrEmpty()) null else CategoryBucket(category = cat, apps = list)
    }

    _uiState.update { current ->
      current.copy(
        isLoading = isLoading,
        apps = resolved,
        icons = icons ?: current.icons,
        buckets = buckets,
        selectedCategory = current.selectedCategory?.takeIf { sel -> buckets.any { it.category == sel } }
          ?: buckets.firstOrNull()?.category,
        manualCount = resolved.count { it.source == AssignmentSource.MANUAL },
        aiCount = resolved.count { it.source == AssignmentSource.AI },
        toolsCount = resolved.count { it.category == AppCategory.HERRAMIENTAS },
        apiKeySource = prefs.getEffectiveGeminiApiKey().second,
      )
    }
  }
}
