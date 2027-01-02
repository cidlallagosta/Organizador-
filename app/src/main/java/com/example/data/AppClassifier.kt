package com.example.data

import android.content.pm.ApplicationInfo
import android.os.Build
import java.text.Normalizer

object AppClassifier {

  private fun normalize(value: String): String {
    val decomposed = Normalizer.normalize(value.lowercase(), Normalizer.Form.NFD)
    return decomposed.replace(Regex("\\p{InCombiningDiacriticalMarks}+"), "")
  }

  private fun containsToken(text: String, keyword: String): Boolean {
    return if (keyword.length <= 3) {
      Regex("(^|[^a-z0-9])${Regex.escape(keyword)}([^a-z0-9]|$)").containsMatchIn(text)
    } else {
      text.contains(keyword)
    }
  }

  private fun matchesAny(label: String, packageName: String, keywords: List<String>): Boolean {
    return keywords.any { kw -> containsToken(label, kw) || containsToken(packageName, kw) }
  }

  private val parkingKeywords = listOf("park", "telpark", "parclick", "smou", "elparking", "easypark")
  private val shoppingKeywords = listOf(
    "amazon", "temu", "aliexpress", "miravia", "wallapop", "vinted", "shein", "mercadona", "carrefour"
  )
  private val financeKeywords = listOf(
    "bank", "bbva", "santander", "caixabank", "ing", "revolut", "paypal", "bizum", "imagin", "wallet"
  )
  private val musicKeywords = listOf("spotify", "music", "tidal", "deezer", "shazam", "radio", "audible")
  private val entertainmentKeywords = listOf(
    "netflix", "prime", "disney", "hbo", "max", "youtube", "twitch", "rtve", "movistar"
  )
  private val transportKeywords = listOf("uber", "cabify", "renfe", "maps", "waze", "bolt", "tmb", "rodalies")
  private val securityKeywords = listOf("authenticator", "pass", "vpn", "clave", "autofirma", "antivirus")
  private val socialKeywords = listOf(
    "whatsapp", "telegram", "instagram", "facebook", "tiktok", "x", "linkedin", "twitter"
  )

  fun classifyAuto(label: String, packageName: String, nativeCategory: Int): AppCategory {
    val normLabel = normalize(label)
    val normPkg = normalize(packageName)

    if (matchesAny(normLabel, normPkg, parkingKeywords)) return AppCategory.ESTACIONAMIENTO
    if (matchesAny(normLabel, normPkg, shoppingKeywords)) return AppCategory.COMPRAS
    if (matchesAny(normLabel, normPkg, financeKeywords)) return AppCategory.FINANZAS
    if (matchesAny(normLabel, normPkg, musicKeywords)) return AppCategory.MUSICA
    if (matchesAny(normLabel, normPkg, entertainmentKeywords)) return AppCategory.ENTRETENIMIENTO
    if (matchesAny(normLabel, normPkg, transportKeywords)) return AppCategory.TRANSPORTE
    if (matchesAny(normLabel, normPkg, securityKeywords)) {
      // Avoid classifying Compass as Security
      if (!normLabel.contains("compass") && !normPkg.contains("compass")) {
        return AppCategory.SEGURIDAD
      }
    }

    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O &&
      nativeCategory == ApplicationInfo.CATEGORY_GAME
    ) {
      return AppCategory.JUEGOS
    }

    if (matchesAny(normLabel, normPkg, socialKeywords)) return AppCategory.REDES_SOCIALES
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O &&
      nativeCategory == ApplicationInfo.CATEGORY_SOCIAL
    ) {
      return AppCategory.REDES_SOCIALES
    }

    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O &&
      nativeCategory == ApplicationInfo.CATEGORY_PRODUCTIVITY
    ) {
      return AppCategory.HERRAMIENTAS
    }

    return AppCategory.HERRAMIENTAS
  }

  fun resolve(
    label: String,
    packageName: String,
    nativeCategory: Int,
    manualOverrides: Map<String, AppCategory>,
    aiOverrides: Map<String, AppCategory>,
  ): Pair<AppCategory, AssignmentSource> {
    manualOverrides[packageName]?.let { return it to AssignmentSource.MANUAL }
    aiOverrides[packageName]?.let { return it to AssignmentSource.AI }
    return classifyAuto(label, packageName, nativeCategory) to AssignmentSource.AUTO
  }
}
