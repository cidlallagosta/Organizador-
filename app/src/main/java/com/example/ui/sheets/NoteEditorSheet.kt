package com.example.ui.sheets

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckBoxOutlineBlank
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.PushPin
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckBox
import androidx.compose.material.icons.rounded.Checklist
import androidx.compose.material.icons.rounded.Notes
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.ChecklistItem
import com.example.data.NoteEntity
import com.example.data.NoteTint
import com.example.data.TaskCategory
import com.example.ui.components.StationeryFilterPill
import com.example.ui.theme.LocalIsDarkTheme
import com.example.ui.theme.noteTintColor

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun NoteEditorSheet(
  initialNote: NoteEntity?,
  onDismiss: () -> Unit,
  onSave: (NoteEntity) -> Unit,
  onDelete: ((NoteEntity) -> Unit)? = null,
) {
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
  val isDark = LocalIsDarkTheme.current

  var title by remember { mutableStateOf(initialNote?.title.orEmpty()) }
  var content by remember { mutableStateOf(initialNote?.content.orEmpty()) }
  var categoryKey by remember { mutableStateOf(initialNote?.category ?: TaskCategory.PERSONAL.key) }
  var tintKey by remember { mutableStateOf(initialNote?.tint ?: NoteTint.CREAM.key) }
  var pinned by remember { mutableStateOf(initialNote?.pinned ?: false) }
  var isChecklist by remember { mutableStateOf(initialNote?.isChecklist ?: false) }
  val checklist = remember {
    mutableStateListOf<ChecklistItem>().apply {
      if (initialNote != null) addAll(ChecklistItem.listFromJson(initialNote.checklistJson))
    }
  }
  var newItemText by remember { mutableStateOf("") }

  val sheetBg = noteTintColor(tintKey, isDark)

  ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = sheetState,
    containerColor = sheetBg,
    shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
  ) {
    Column(
      modifier =
        Modifier.fillMaxWidth()
          .verticalScroll(rememberScrollState())
          .padding(horizontal = 20.dp)
          .navigationBarsPadding()
          .padding(bottom = 24.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Text(
          text = if (initialNote == null) "Nueva nota" else "Editar nota",
          style = MaterialTheme.typography.headlineSmall,
          color = MaterialTheme.colorScheme.onSurface,
        )
        Row(verticalAlignment = Alignment.CenterVertically) {
          IconButton(
            onClick = { pinned = !pinned },
            modifier = Modifier.testTag("note_editor_pin"),
          ) {
            Icon(
              imageVector = if (pinned) Icons.Rounded.PushPin else Icons.Outlined.PushPin,
              contentDescription = stringResource(if (pinned) R.string.content_desc_unpin_note else R.string.content_desc_pin_note),
              tint = if (pinned) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
          if (initialNote != null && onDelete != null) {
            IconButton(
              onClick = {
                onDelete(initialNote)
                onDismiss()
              },
              modifier = Modifier.testTag("note_editor_delete"),
            ) {
              Icon(Icons.Outlined.Delete, contentDescription = stringResource(R.string.action_delete), tint = MaterialTheme.colorScheme.error)
            }
          }
        }
      }

      // Mode switch: Free note vs Checklist
      Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        StationeryFilterPill(
          label = "Texto",
          selected = !isChecklist,
          onClick = { isChecklist = false },
          testTag = "note_mode_text",
        )
        StationeryFilterPill(
          label = "Lista de verificación",
          selected = isChecklist,
          onClick = { isChecklist = true },
          testTag = "note_mode_checklist",
        )
      }

      OutlinedTextField(
        value = title,
        onValueChange = { title = it },
        label = { Text("Título") },
        singleLine = true,
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth().testTag("note_title_input"),
      )

      if (!isChecklist) {
        OutlinedTextField(
          value = content,
          onValueChange = { content = it },
          label = { Text("Escribe tu idea o apunte...") },
          minLines = 5,
          maxLines = 12,
          shape = RoundedCornerShape(16.dp),
          modifier = Modifier.fillMaxWidth().testTag("note_content_input"),
        )
      } else {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
          checklist.forEachIndexed { idx, item ->
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
              IconButton(onClick = { checklist[idx] = item.copy(done = !item.done) }) {
                Icon(
                  imageVector = if (item.done) Icons.Rounded.CheckBox else Icons.Outlined.CheckBoxOutlineBlank,
                  contentDescription = "Marcar elemento",
                  tint = if (item.done) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
              Text(
                text = item.text,
                style =
                  MaterialTheme.typography.bodyMedium.copy(
                    textDecoration = if (item.done) TextDecoration.LineThrough else TextDecoration.None
                  ),
                color = if (item.done) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(1f),
              )
              IconButton(onClick = { checklist.removeAt(idx) }) {
                Icon(Icons.Outlined.Close, contentDescription = "Quitar elemento", modifier = Modifier.size(18.dp))
              }
            }
          }
          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            OutlinedTextField(
              value = newItemText,
              onValueChange = { newItemText = it },
              placeholder = { Text("Nuevo elemento...") },
              singleLine = true,
              shape = RoundedCornerShape(14.dp),
              modifier = Modifier.weight(1f).testTag("note_checklist_input"),
            )
            Surface(
              modifier =
                Modifier.size(48.dp)
                  .clip(RoundedCornerShape(14.dp))
                  .clickable {
                    if (newItemText.isNotBlank()) {
                      checklist.add(ChecklistItem(text = newItemText.trim()))
                      newItemText = ""
                    }
                  }
                  .testTag("note_checklist_add"),
              shape = RoundedCornerShape(14.dp),
              color = MaterialTheme.colorScheme.secondaryContainer,
            ) {
              Icon(
                Icons.Rounded.Add,
                contentDescription = "Agregar elemento",
                tint = MaterialTheme.colorScheme.onSecondaryContainer,
                modifier = Modifier.padding(12.dp),
              )
            }
          }
        }
      }

      // Color tint swatches
      Text("Color de papel", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
      Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
        NoteTint.entries.forEach { tint ->
          val swatchColor = noteTintColor(tint.key, isDark)
          val selected = tintKey == tint.key
          Box(
            modifier =
              Modifier.minimumInteractiveComponentSize()
                .size(48.dp)
                .clip(CircleShape)
                .clickable { tintKey = tint.key }
                .testTag("note_tint_${tint.key}"),
            contentAlignment = Alignment.Center,
          ) {
            Box(
              modifier =
                Modifier.size(34.dp)
                  .clip(CircleShape)
                  .background(swatchColor)
                  .border(
                    width = if (selected) 2.5.dp else 1.dp,
                    color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                    shape = CircleShape,
                  ),
              contentAlignment = Alignment.Center,
            ) {
              if (selected) {
                Icon(
                  Icons.Rounded.Check,
                  contentDescription = tint.label,
                  tint = MaterialTheme.colorScheme.primary,
                  modifier = Modifier.size(16.dp),
                )
              }
            }
          }
        }
      }

      // Category
      Text("Categoría", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
      FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        TaskCategory.entries.forEach { cat ->
          StationeryFilterPill(
            label = cat.label,
            selected = categoryKey == cat.key,
            dotColor = cat.accent,
            onClick = { categoryKey = cat.key },
          )
        }
      }

      val canSave = title.isNotBlank() || content.isNotBlank() || checklist.isNotEmpty() || newItemText.isNotBlank()
      Spacer(Modifier.height(6.dp))
      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        TextButton(onClick = onDismiss, modifier = Modifier.weight(1f).height(50.dp)) {
          Text(stringResource(R.string.action_cancel))
        }
        Button(
          onClick = {
            if (canSave) {
              val finalChecklist =
                if (newItemText.isNotBlank()) checklist.toList() + ChecklistItem(text = newItemText.trim())
                else checklist.toList()
              val note =
                (initialNote ?: NoteEntity(title = title.trim())).copy(
                  title = title.trim(),
                  content = content.trim(),
                  category = categoryKey,
                  tint = tintKey,
                  pinned = pinned,
                  isChecklist = isChecklist,
                  checklistJson = ChecklistItem.listToJson(finalChecklist),
                )
              onSave(note)
              onDismiss()
            }
          },
          enabled = canSave,
          shape = RoundedCornerShape(16.dp),
          colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
          modifier = Modifier.weight(1.6f).height(50.dp).testTag("note_save_button"),
        ) {
          Text(stringResource(R.string.action_save))
        }
      }
    }
  }
}
