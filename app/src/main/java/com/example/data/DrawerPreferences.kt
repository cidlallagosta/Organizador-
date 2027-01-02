package com.example.data

import android.content.Context
import android.content.SharedPreferences
import com.example.BuildConfig
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

class DrawerPreferences(context: Context) {

  private val prefs: SharedPreferences =
    context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

  fun loadManualOverrides(): Map<String, AppCategory> = readCategoryMap(KEY_MANUAL_OVERRIDES)

  fun saveManualOverrides(overrides: Map<String, AppCategory>) {
    writeCategoryMap(KEY_MANUAL_OVERRIDES, overrides)
  }

  fun setManualCategory(packageName: String, category: AppCategory): Map<String, AppCategory> {
    val updated = loadManualOverrides().toMutableMap()
    updated[packageName] = category
    saveManualOverrides(updated)
    return updated
  }

  fun clearManualCategory(packageName: String): Map<String, AppCategory> {
    val updated = loadManualOverrides().toMutableMap()
    updated.remove(packageName)
    saveManualOverrides(updated)
    return updated
  }

  fun clearAllManualOverrides() {
    prefs.edit().remove(KEY_MANUAL_OVERRIDES).apply()
  }

  fun loadAiOverrides(): Map<String, AppCategory> = readCategoryMap(KEY_AI_OVERRIDES)

  fun saveAiOverrides(overrides: Map<String, AppCategory>) {
    writeCategoryMap(KEY_AI_OVERRIDES, overrides)
  }

  fun mergeAiOverrides(newEntries: Map<String, AppCategory>): Map<String, AppCategory> {
    val updated = loadAiOverrides().toMutableMap()
    updated.putAll(newEntries)
    saveAiOverrides(updated)
    return updated
  }

  fun clearAllAiOverrides() {
    prefs.edit().remove(KEY_AI_OVERRIDES).apply()
  }

  fun getUserGeminiApiKey(): String = prefs.getString(KEY_GEMINI_API_KEY, "")?.trim().orEmpty()

  fun setUserGeminiApiKey(key: String) {
    prefs.edit().putString(KEY_GEMINI_API_KEY, key.trim()).apply()
  }

  fun getEffectiveGeminiApiKey(): Pair<String, ApiKeySource> {
    val userKey = getUserGeminiApiKey()
    if (userKey.isNotBlank()) return userKey to ApiKeySource.SETTINGS

    val buildKey = runCatching { BuildConfig.GEMINI_API_KEY }.getOrDefault("").trim()
    if (buildKey.isNotBlank() && buildKey != "MY_GEMINI_API_KEY") {
      return buildKey to ApiKeySource.BUILD_CONFIG
    }
    return "" to ApiKeySource.NONE
  }

  fun exportToJson(
    manualOverrides: Map<String, AppCategory>,
    aiOverrides: Map<String, AppCategory>,
  ): String {
    val isoFormat = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.US).apply {
      timeZone = TimeZone.getTimeZone("UTC")
    }
    val manualObj = JSONObject()
    manualOverrides.toSortedMap().forEach { (pkg, cat) -> manualObj.put(pkg, cat.displayName) }

    val aiObj = JSONObject()
    aiOverrides.toSortedMap().forEach { (pkg, cat) -> aiObj.put(pkg, cat.displayName) }

    return JSONObject().apply {
      put("app", "Mi Cajón IA")
      put("version", 1)
      put("exportedAt", isoFormat.format(Date()))
      put("manualCategories", manualObj)
      put("aiCategories", aiObj)
    }.toString(2)
  }

  data class ImportResult(
    val manualOverrides: Map<String, AppCategory>,
    val aiOverrides: Map<String, AppCategory>,
    val restoredCount: Int,
  )

  fun importFromJson(jsonText: String): Result<ImportResult> = runCatching {
    val root = JSONObject(jsonText)
    val manual = mutableMapOf<String, AppCategory>()
    val ai = mutableMapOf<String, AppCategory>()

    if (root.has("manualCategories") || root.has("aiCategories")) {
      root.optJSONObject("manualCategories")?.let { obj ->
        parseCategoryObject(obj, manual)
      }
      root.optJSONObject("aiCategories")?.let { obj ->
        parseCategoryObject(obj, ai)
      }
    } else {
      // Support flat map { "com.example.pkg": "Finanzas" } as well
      parseCategoryObject(root, manual)
    }

    require(manual.isNotEmpty() || ai.isNotEmpty()) {
      "El archivo JSON no contiene categorías válidas."
    }

    saveManualOverrides(manual)
    if (ai.isNotEmpty() || root.has("aiCategories")) {
      saveAiOverrides(ai)
    }
    ImportResult(
      manualOverrides = manual,
      aiOverrides = if (ai.isNotEmpty() || root.has("aiCategories")) ai else loadAiOverrides(),
      restoredCount = (manual.keys + ai.keys).size,
    )
  }

  private fun parseCategoryObject(obj: JSONObject, target: MutableMap<String, AppCategory>) {
    val keys = obj.keys()
    while (keys.hasNext()) {
      val pkg = keys.next().trim()
      if (pkg.isBlank()) continue
      val rawCat = obj.optString(pkg, "")
      val cat = AppCategory.fromNameOrDisplay(rawCat) ?: continue
      target[pkg] = cat
    }
  }

  private fun readCategoryMap(key: String): Map<String, AppCategory> {
    val raw = prefs.getString(key, null) ?: return emptyMap()
    return runCatching {
      val obj = JSONObject(raw)
      val map = mutableMapOf<String, AppCategory>()
      parseCategoryObject(obj, map)
      map
    }.getOrDefault(emptyMap())
  }

  private fun writeCategoryMap(key: String, map: Map<String, AppCategory>) {
    val obj = JSONObject()
    map.forEach { (pkg, cat) -> obj.put(pkg, cat.displayName) }
    prefs.edit().putString(key, obj.toString()).apply()
  }

  private companion object {
    const val PREFS_NAME = "mi_cajon_ia_prefs"
    const val KEY_MANUAL_OVERRIDES = "manual_category_overrides"
    const val KEY_AI_OVERRIDES = "ai_category_overrides"
    const val KEY_GEMINI_API_KEY = "user_gemini_api_key"
  }
}

enum class ApiKeySource(val label: String) {
  SETTINGS("Clave guardada en Ajustes"),
  BUILD_CONFIG("Configurada en BuildConfig"),
  NONE("Sin configurar"),
}
