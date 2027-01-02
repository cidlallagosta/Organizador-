package com.example.data

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit

class GeminiClassifierService(
  private val client: OkHttpClient = OkHttpClient.Builder()
    .connectTimeout(20, TimeUnit.SECONDS)
    .readTimeout(45, TimeUnit.SECONDS)
    .writeTimeout(20, TimeUnit.SECONDS)
    .build()
) {

  suspend fun classifyApps(
    apiKey: String,
    apps: List<InstalledApp>,
  ): Result<Map<String, AppCategory>> = withContext(Dispatchers.IO) {
    if (apiKey.isBlank()) {
      return@withContext Result.failure(
        IllegalStateException("Configura tu clave de Gemini en Ajustes o en GEMINI_API_KEY.")
      )
    }
    if (apps.isEmpty()) {
      return@withContext Result.success(emptyMap())
    }

    val allowedNames = AppCategory.entries.joinToString(", ") { "\"${it.displayName}\"" }
    val classified = mutableMapOf<String, AppCategory>()

    try {
      for (chunk in apps.chunked(BATCH_SIZE)) {
        val itemsArray = JSONArray()
        chunk.forEach { app ->
          itemsArray.put(
            JSONObject().apply {
              put("package", app.packageName)
              put("name", app.label)
            }
          )
        }

        val prompt = buildString {
          appendLine("Clasifica cada app Android de la siguiente lista en UNA de estas categorías exactas:")
          appendLine("[$allowedNames]")
          appendLine("Responde ÚNICAMENTE con un objeto JSON válido donde cada clave sea el 'package' exacto y cada valor sea el nombre exacto de la categoría.")
          appendLine("Si una app realmente es utilidad general o no encaja en otra categoría, usa \"Herramientas\".")
          appendLine("Apps:")
          append(itemsArray.toString())
        }

        val requestJson = JSONObject().apply {
          put(
            "contents",
            JSONArray().put(
              JSONObject().apply {
                put("parts", JSONArray().put(JSONObject().put("text", prompt)))
              }
            ),
          )
          put(
            "generationConfig",
            JSONObject().apply {
              put("temperature", 0.1)
              put("responseMimeType", "application/json")
            },
          )
        }

        val url = "https://generativelanguage.googleapis.com/v1beta/models/$MODEL_NAME:generateContent?key=$apiKey"
        val request = Request.Builder()
          .url(url)
          .post(requestJson.toString().toRequestBody(JSON_MEDIA_TYPE))
          .build()

        client.newCall(request).execute().use { response ->
          val bodyString = response.body?.string().orEmpty()
          if (!response.isSuccessful) {
            val apiError = runCatching {
              JSONObject(bodyString).optJSONObject("error")?.optString("message")
            }.getOrNull().orEmpty()
            val detail = apiError.ifBlank { "HTTP ${response.code}" }
            return@withContext Result.failure(IllegalStateException("Error de Gemini: $detail"))
          }

          val parsedMap = extractClassificationMap(bodyString)
          chunk.forEach { app ->
            parsedMap[app.packageName]?.let { category ->
              classified[app.packageName] = category
            }
          }
        }
      }
      Result.success(classified)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      Result.failure(
        IllegalStateException(e.localizedMessage ?: "No se pudo conectar con la API de Gemini.")
      )
    }
  }

  private fun extractClassificationMap(rawResponse: String): Map<String, AppCategory> {
    val root = JSONObject(rawResponse)
    val text = root
      .optJSONArray("candidates")
      ?.optJSONObject(0)
      ?.optJSONObject("content")
      ?.optJSONArray("parts")
      ?.optJSONObject(0)
      ?.optString("text")
      ?.trim()
      .orEmpty()

    if (text.isBlank()) return emptyMap()
    val cleaned = text
      .removePrefix("```json")
      .removePrefix("```")
      .removeSuffix("```")
      .trim()

    val json = JSONObject(cleaned)
    val result = mutableMapOf<String, AppCategory>()
    val keys = json.keys()
    while (keys.hasNext()) {
      val pkg = keys.next()
      val category = AppCategory.fromNameOrDisplay(json.optString(pkg, "")) ?: continue
      result[pkg] = category
    }
    return result
  }

  private companion object {
    const val MODEL_NAME = "gemini-2.5-flash"
    const val BATCH_SIZE = 40
    val JSON_MEDIA_TYPE = "application/json; charset=utf-8".toMediaType()
  }
}
