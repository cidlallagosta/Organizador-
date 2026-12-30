package com.example.data

import androidx.compose.ui.graphics.Color
import com.example.ui.theme.CatHealth
import com.example.ui.theme.CatOther
import com.example.ui.theme.CatPersonal
import com.example.ui.theme.CatShopping
import com.example.ui.theme.CatStudy
import com.example.ui.theme.CatWork
import com.example.ui.theme.PriorityHigh
import com.example.ui.theme.PriorityLow
import com.example.ui.theme.PriorityMedium
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

enum class TaskCategory(val key: String, val label: String, val accent: Color) {
  WORK("WORK", "Trabajo", CatWork),
  PERSONAL("PERSONAL", "Personal", CatPersonal),
  HEALTH("HEALTH", "Salud", CatHealth),
  SHOPPING("SHOPPING", "Compras", CatShopping),
  STUDY("STUDY", "Estudio", CatStudy),
  OTHER("OTHER", "General", CatOther);

  companion object {
    fun fromKey(key: String?): TaskCategory =
      entries.firstOrNull { it.key == key } ?: PERSONAL
  }
}

enum class TaskPriority(val key: String, val label: String, val color: Color, val sortRank: Int) {
  HIGH("HIGH", "Alta", PriorityHigh, 0),
  MEDIUM("MEDIUM", "Media", PriorityMedium, 1),
  LOW("LOW", "Baja", PriorityLow, 2);

  companion object {
    fun fromKey(key: String?): TaskPriority =
      entries.firstOrNull { it.key == key } ?: MEDIUM
  }
}

enum class NoteTint(val key: String, val label: String) {
  CREAM("cream", "Papel"),
  SAGE("sage", "Salvia"),
  TERRACOTTA("terracotta", "Terracota"),
  OCHRE("ochre", "Ocre"),
  SLATE("slate", "Pizarra");

  companion object {
    fun fromKey(key: String?): NoteTint =
      entries.firstOrNull { it.key == key } ?: CREAM
  }
}

data class ChecklistItem(
  val id: String = UUID.randomUUID().toString(),
  val text: String,
  val done: Boolean = false,
) {
  companion object {
    fun listFromJson(json: String): List<ChecklistItem> {
      if (json.isBlank()) return emptyList()
      return try {
        val arr = JSONArray(json)
        buildList {
          for (i in 0 until arr.length()) {
            val obj = arr.optJSONObject(i) ?: continue
            val text = obj.optString("text", "")
            if (text.isNotBlank()) {
              add(
                ChecklistItem(
                  id = obj.optString("id", UUID.randomUUID().toString()),
                  text = text,
                  done = obj.optBoolean("done", false),
                )
              )
            }
          }
        }
      } catch (_: Exception) {
        emptyList()
      }
    }

    fun listToJson(items: List<ChecklistItem>): String {
      val arr = JSONArray()
      items
        .filter { it.text.isNotBlank() }
        .forEach { item ->
          arr.put(
            JSONObject().apply {
              put("id", item.id)
              put("text", item.text.trim())
              put("done", item.done)
            }
          )
        }
      return arr.toString()
    }
  }
}
