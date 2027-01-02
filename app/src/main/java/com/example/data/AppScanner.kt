package com.example.data

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import android.os.Build
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.text.Collator
import java.util.Locale

data class RawInstalledApp(
  val packageName: String,
  val label: String,
  val nativeCategory: Int,
)

data class ScanResult(
  val apps: List<RawInstalledApp>,
  val icons: Map<String, ImageBitmap>,
)

class AppScanner(private val context: Context) {

  private val spanishCollator: Collator = Collator.getInstance(Locale.forLanguageTag("es-ES")).apply {
    strength = Collator.PRIMARY
  }

  suspend fun scanInstalledApps(): ScanResult = withContext(Dispatchers.IO) {
    val pm = context.packageManager
    val selfPackage = context.packageName
    val mainIntent = Intent(Intent.ACTION_MAIN, null).apply {
      addCategory(Intent.CATEGORY_LAUNCHER)
    }

    val resolveInfos = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
      pm.queryIntentActivities(mainIntent, PackageManager.ResolveInfoFlags.of(0L))
    } else {
      @Suppress("DEPRECATION")
      pm.queryIntentActivities(mainIntent, 0)
    }

    val seenPackages = LinkedHashSet<String>()
    val apps = mutableListOf<RawInstalledApp>()
    val icons = HashMap<String, ImageBitmap>(resolveInfos.size)

    for (info in resolveInfos) {
      val activityInfo = info.activityInfo ?: continue
      val pkg = activityInfo.packageName ?: continue
      if (pkg == selfPackage || !seenPackages.add(pkg)) continue

      val label = runCatching { info.loadLabel(pm).toString().trim() }
        .getOrDefault(pkg)
        .ifBlank { pkg }

      val nativeCategory = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        activityInfo.applicationInfo?.category ?: -1
      } else {
        -1
      }

      val iconBitmap = runCatching { info.loadIcon(pm).toScaledImageBitmap(ICON_SIZE_PX) }.getOrNull()
      if (iconBitmap != null) {
        icons[pkg] = iconBitmap
      }

      apps.add(
        RawInstalledApp(
          packageName = pkg,
          label = label,
          nativeCategory = nativeCategory,
        )
      )
    }

    apps.sortWith { a, b -> spanishCollator.compare(a.label, b.label) }
    ScanResult(apps = apps, icons = icons)
  }

  private fun Drawable.toScaledImageBitmap(sizePx: Int): ImageBitmap {
    if (this is BitmapDrawable && bitmap != null && bitmap.width == sizePx && bitmap.height == sizePx) {
      return bitmap.asImageBitmap()
    }
    val bmp = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bmp)
    setBounds(0, 0, canvas.width, canvas.height)
    draw(canvas)
    return bmp.asImageBitmap()
  }

  private companion object {
    const val ICON_SIZE_PX = 144
  }
}
