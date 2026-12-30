package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckBoxOutlineBlank
import androidx.compose.material.icons.outlined.PushPin
import androidx.compose.material.icons.rounded.CheckBox
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.ChecklistItem
import com.example.data.NoteEntity
import com.example.data.TaskCategory
import com.example.ui.theme.LocalIsDarkTheme
import com.example.ui.theme.noteTintColor
import com.example.util.DateUtils

@Composable
fun NoteCard(
  note: NoteEntity,
  onClick: () -> Unit,
  onTogglePin: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val isDark = LocalIsDarkTheme.current
  val bg = noteTintColor(note.tint, isDark)
  val category = remember(note.category) { TaskCategory.fromKey(note.category) }
  val checklist = remember(note.checklistJson) { ChecklistItem.listFromJson(note.checklistJson) }

  Surface(
    modifier =
      modifier
        .fillMaxWidth()
        .clip(RoundedCornerShape(20.dp))
        .clickable(onClick = onClick)
        .testTag("note_card_${note.id}"),
    shape = RoundedCornerShape(20.dp),
    color = bg,
    border =
      BorderStroke(
        width = 1.dp,
        color =
          if (note.pinned) MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)
          else MaterialTheme.colorScheme.outlineVariant,
      ),
  ) {
    Column(modifier = Modifier.fillMaxWidth().padding(start = 14.dp, end = 4.dp, top = 6.dp, bottom = 14.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = note.title.ifBlank { "Sin título" },
          style = MaterialTheme.typography.titleMedium,
          color = if (note.title.isBlank()) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface,
          maxLines = 2,
          overflow = TextOverflow.Ellipsis,
          modifier = Modifier.weight(1f).padding(top = 6.dp),
        )
        IconButton(
          onClick = onTogglePin,
          modifier = Modifier.testTag("note_pin_${note.id}"),
        ) {
          Icon(
            imageVector = if (note.pinned) Icons.Rounded.PushPin else Icons.Outlined.PushPin,
            contentDescription =
              stringResource(if (note.pinned) R.string.content_desc_unpin_note else R.string.content_desc_pin_note),
            tint = if (note.pinned) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
            modifier = Modifier.size(18.dp),
          )
        }
      }

      if (note.isChecklist && checklist.isNotEmpty()) {
        Spacer(Modifier.height(4.dp))
        Column(
          modifier = Modifier.padding(end = 10.dp),
          verticalArrangement = Arrangement.spacedBy(5.dp),
        ) {
          checklist.take(5).forEach { item ->
            Row(verticalAlignment = Alignment.CenterVertically) {
              Icon(
                imageVector = if (item.done) Icons.Rounded.CheckBox else Icons.Outlined.CheckBoxOutlineBlank,
                contentDescription = null,
                tint = if (item.done) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(15.dp),
              )
              Spacer(Modifier.width(6.dp))
              Text(
                text = item.text,
                style =
                  MaterialTheme.typography.bodySmall.copy(
                    textDecoration = if (item.done) TextDecoration.LineThrough else TextDecoration.None,
                  ),
                color = if (item.done) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }
          }
          if (checklist.size > 5) {
            Text(
              text = "+${checklist.size - 5} más",
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
      } else if (note.content.isNotBlank()) {
        Spacer(Modifier.height(4.dp))
        Text(
          text = note.content,
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          maxLines = 6,
          overflow = TextOverflow.Ellipsis,
          modifier = Modifier.padding(end = 10.dp),
        )
      }

      Spacer(Modifier.height(12.dp))
      Row(
        modifier = Modifier.fillMaxWidth().padding(end = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        CategoryBadge(label = category.label, accent = category.accent)
        Text(
          text = DateUtils.formatRelativeTimestamp(note.updatedAt),
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
    }
  }
}
