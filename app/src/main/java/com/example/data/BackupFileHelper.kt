package com.example.data

import android.content.ContentValues
import android.content.Context
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.IOException

object BackupFileHelper {

  const val DEFAULT_FILE_NAME = "mi_cajon_ia_orden.json"

  suspend fun writeJsonToUri(context: Context, uri: Uri, json: String): Result<Unit> =
    withContext(Dispatchers.IO) {
      runCatching {
        context.contentResolver.openOutputStream(uri, "wt")?.use { output ->
          output.write(json.toByteArray(Charsets.UTF_8))
          output.flush()
        } ?: throw IOException("No se pudo abrir el archivo de destino.")
      }
    }

  suspend fun readJsonFromUri(context: Context, uri: Uri): Result<String> =
    withContext(Dispatchers.IO) {
      runCatching {
        context.contentResolver.openInputStream(uri)?.use { input ->
          input.bufferedReader(Charsets.UTF_8).readText()
        } ?: throw IOException("No se pudo leer el archivo seleccionado.")
      }
    }

  /** Saves backup JSON directly into the public Downloads directory without requiring storage permissions on API 29+. */
  suspend fun saveJsonToDownloads(context: Context, json: String): Result<String> =
    withContext(Dispatchers.IO) {
      runCatching {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
          val values = ContentValues().apply {
            put(MediaStore.Downloads.DISPLAY_NAME, DEFAULT_FILE_NAME)
            put(MediaStore.Downloads.MIME_TYPE, "application/json")
            put(MediaStore.Downloads.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS)
            put(MediaStore.Downloads.IS_PENDING, 1)
          }
          val resolver = context.contentResolver
          val uri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values)
            ?: throw IOException("No se pudo crear el archivo en Descargas.")
          try {
            resolver.openOutputStream(uri)?.use { out ->
              out.write(json.toByteArray(Charsets.UTF_8))
              out.flush()
            } ?: throw IOException("No se pudo escribir en Descargas.")
            values.clear()
            values.put(MediaStore.Downloads.IS_PENDING, 0)
            resolver.update(uri, values, null, null)
            "Descargas/$DEFAULT_FILE_NAME"
          } catch (e: Exception) {
            resolver.delete(uri, null, null)
            throw e
          }
        } else {
          // On API 24-28 save to app external Downloads fallback (no broad storage permission requested)
          val dir = context.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS) ?: context.filesDir
          val file = File(dir, DEFAULT_FILE_NAME)
          file.writeText(json, Charsets.UTF_8)
          file.name
        }
      }
    }
}
