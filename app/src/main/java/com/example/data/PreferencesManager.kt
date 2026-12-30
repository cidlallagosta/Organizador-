package com.example.data

import android.content.Context
import android.content.SharedPreferences
import com.example.ui.theme.ThemeMode

class PreferencesManager(context: Context) {
  private val prefs: SharedPreferences =
    context.applicationContext.getSharedPreferences("organizador_prefs", Context.MODE_PRIVATE)

  fun getThemeMode(): ThemeMode {
    val raw = prefs.getString(KEY_THEME_MODE, ThemeMode.SYSTEM.name)
    return ThemeMode.entries.firstOrNull { it.name == raw } ?: ThemeMode.SYSTEM
  }

  fun setThemeMode(mode: ThemeMode) {
    prefs.edit().putString(KEY_THEME_MODE, mode.name).apply()
  }

  fun isNotesGridMode(): Boolean = prefs.getBoolean(KEY_NOTES_GRID, true)

  fun setNotesGridMode(isGrid: Boolean) {
    prefs.edit().putBoolean(KEY_NOTES_GRID, isGrid).apply()
  }

  private companion object {
    const val KEY_THEME_MODE = "theme_mode"
    const val KEY_NOTES_GRID = "notes_grid"
  }
}
