package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.ViewAgenda
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.NoteEntity
import com.example.data.TaskCategory
import com.example.ui.OrganizerUiState
import com.example.ui.components.IllustratedEmptyState
import com.example.ui.components.NoteCard
import com.example.ui.components.SectionHeader
import com.example.ui.components.StationeryFilterPill
import com.example.ui.components.StationerySearchBar
import com.example.ui.matchesQuery

@Composable
fun NotesScreen(
  uiState: OrganizerUiState,
  onToggleGridMode: () -> Unit,
  onEditNote: (NoteEntity) -> Unit,
  onTogglePin: (NoteEntity) -> Unit,
  onNewNote: () -> Unit,
  modifier: Modifier = Modifier,
) {
  var searchQuery by rememberSaveable { mutableStateOf("") }
  var selectedCategoryKey by rememberSaveable { mutableStateOf<String?>(null) }

  val filteredNotes =
    remember(uiState.notes, searchQuery, selectedCategoryKey) {
      uiState.notes.filter { note ->
        val matchesCat = selectedCategoryKey == null || note.category == selectedCategoryKey
        matchesCat && note.matchesQuery(searchQuery)
      }
    }

  val pinnedNotes = remember(filteredNotes) { filteredNotes.filter { it.pinned } }
  val otherNotes = remember(filteredNotes) { filteredNotes.filter { !it.pinned } }

  BoxWithConstraints(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    val columns =
      when {
        !uiState.notesGridMode -> 1
        maxWidth >= 700.dp -> 3
        else -> 2
      }

    LazyColumn(
      modifier = Modifier.fillMaxSize().widthIn(max = 900.dp),
      contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 16.dp, bottom = 104.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      item {
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Column {
            Text(
              text = "Notas",
              style = MaterialTheme.typography.displayLarge,
              color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
              text = "${uiState.notes.size} guardadas en este dispositivo",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
          IconButton(
            onClick = onToggleGridMode,
            modifier = Modifier.testTag("notes_toggle_layout"),
          ) {
            Icon(
              imageVector = if (uiState.notesGridMode) Icons.Rounded.ViewAgenda else Icons.Rounded.GridView,
              contentDescription = stringResource(R.string.content_desc_toggle_view),
              tint = MaterialTheme.colorScheme.onSurface,
            )
          }
        }
      }

      item {
        StationerySearchBar(
          query = searchQuery,
          onQueryChange = { searchQuery = it },
          placeholder = "Buscar notas o listas...",
          testTag = "notes_search_input",
        )
      }

      item {
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          item {
            StationeryFilterPill(
              label = "Todas",
              selected = selectedCategoryKey == null,
              onClick = { selectedCategoryKey = null },
              testTag = "notes_cat_all",
            )
          }
          items(TaskCategory.entries) { cat ->
            StationeryFilterPill(
              label = cat.label,
              selected = selectedCategoryKey == cat.key,
              dotColor = cat.accent,
              onClick = { selectedCategoryKey = if (selectedCategoryKey == cat.key) null else cat.key },
              testTag = "notes_cat_${cat.key.lowercase()}",
            )
          }
        }
      }

      if (filteredNotes.isEmpty()) {
        item {
          IllustratedEmptyState(
            imageResId = R.drawable.img_empty_notes_1798620550686,
            imageContentDescription = stringResource(R.string.content_desc_empty_notes),
            title = if (searchQuery.isNotBlank()) "Sin coincidencias" else "Tu cuaderno está abierto",
            subtitle =
              if (searchQuery.isNotBlank()) "Intenta con otra búsqueda o categoría."
              else "Guarda ideas, apuntes rápidos o listas de compras con colores suaves.",
            ctaLabel = "Escribir nota",
            onCtaClick = onNewNote,
            ctaTestTag = "notes_empty_add",
          )
        }
      } else {
        if (pinnedNotes.isNotEmpty()) {
          item { SectionHeader(title = "Fijadas", count = pinnedNotes.size, modifier = Modifier.padding(top = 4.dp)) }
          items(pinnedNotes.chunked(columns), key = { row -> "pin_${row.joinToString("_") { it.id.toString() }}" }) { rowItems ->
            NoteGridRow(rowItems, columns, onEditNote, onTogglePin)
          }
        }
        if (otherNotes.isNotEmpty()) {
          item {
            SectionHeader(
              title = if (pinnedNotes.isNotEmpty()) "Otras notas" else "Todas",
              count = otherNotes.size,
              modifier = Modifier.padding(top = 4.dp),
            )
          }
          items(otherNotes.chunked(columns), key = { row -> "oth_${row.joinToString("_") { it.id.toString() }}" }) { rowItems ->
            NoteGridRow(rowItems, columns, onEditNote, onTogglePin)
          }
        }
        item { Spacer(Modifier.height(8.dp)) }
      }
    }
  }
}

@Composable
private fun NoteGridRow(
  items: List<NoteEntity>,
  columns: Int,
  onEditNote: (NoteEntity) -> Unit,
  onTogglePin: (NoteEntity) -> Unit,
) {
  Row(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.spacedBy(10.dp),
    verticalAlignment = Alignment.Top,
  ) {
    items.forEach { note ->
      NoteCard(
        note = note,
        onClick = { onEditNote(note) },
        onTogglePin = { onTogglePin(note) },
        modifier = Modifier.weight(1f),
      )
    }
    repeat((columns - items.size).coerceAtLeast(0)) {
      Spacer(modifier = Modifier.weight(1f))
    }
  }
}
