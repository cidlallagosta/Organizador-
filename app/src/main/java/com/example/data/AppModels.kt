package com.example.data

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.LocalParking
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector

enum class AppCategory(
  val displayName: String,
  val accentColor: Color,
  val icon: ImageVector,
) {
  ESTACIONAMIENTO(
    displayName = "Estacionamiento",
    accentColor = Color(0xFF38BDF8),
    icon = Icons.Rounded.LocalParking,
  ),
  COMPRAS(
    displayName = "Compras",
    accentColor = Color(0xFFFB923C),
    icon = Icons.Rounded.ShoppingBag,
  ),
  FINANZAS(
    displayName = "Finanzas",
    accentColor = Color(0xFF34D399),
    icon = Icons.Rounded.AccountBalanceWallet,
  ),
  MUSICA(
    displayName = "Música",
    accentColor = Color(0xFFF472B6),
    icon = Icons.Rounded.MusicNote,
  ),
  ENTRETENIMIENTO(
    displayName = "Entretenimiento",
    accentColor = Color(0xFFF87171),
    icon = Icons.Rounded.Movie,
  ),
  TRANSPORTE(
    displayName = "Transporte",
    accentColor = Color(0xFFFBBF24),
    icon = Icons.Rounded.DirectionsCar,
  ),
  SEGURIDAD(
    displayName = "Seguridad",
    accentColor = Color(0xFFA78BFA),
    icon = Icons.Rounded.Security,
  ),
  JUEGOS(
    displayName = "Juegos",
    accentColor = Color(0xFF2DD4BF),
    icon = Icons.Rounded.SportsEsports,
  ),
  REDES_SOCIALES(
    displayName = "Redes Sociales",
    accentColor = Color(0xFF60A5FA),
    icon = Icons.Rounded.Forum,
  ),
  HERRAMIENTAS(
    displayName = "Herramientas",
    accentColor = Color(0xFF94A3B8),
    icon = Icons.Rounded.Build,
  );

  companion object {
    fun fromNameOrDisplay(raw: String?): AppCategory? {
      if (raw.isNullOrBlank()) return null
      val normalized = raw.trim().lowercase()
      return entries.firstOrNull {
        it.displayName.lowercase() == normalized || it.name.lowercase() == normalized
      } ?: when (normalized) {
        "musica", "audio" -> MUSICA
        "social", "redes" -> REDES_SOCIALES
        "parking", "aparcamiento" -> ESTACIONAMIENTO
        "games", "juego" -> JUEGOS
        "security" -> SEGURIDAD
        "finance", "banca" -> FINANZAS
        "shopping" -> COMPRAS
        "entertainment", "video", "streaming" -> ENTRETENIMIENTO
        "transport", "movilidad", "travel" -> TRANSPORTE
        "tools", "utilidades", "productividad" -> HERRAMIENTAS
        else -> null
      }
    }
  }
}

enum class AssignmentSource {
  AUTO,
  AI,
  MANUAL,
}

data class InstalledApp(
  val packageName: String,
  val label: String,
  val nativeCategory: Int,
  val category: AppCategory,
  val source: AssignmentSource,
)
