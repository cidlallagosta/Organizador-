package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Checklist
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.ChecklistItem
import com.example.data.TaskCategory
import com.example.data.TaskEntity
import com.example.data.TaskPriority
import com.example.util.DateUtils

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TaskCard(
  task: TaskEntity,
  todayEpochDay: Long,
  onToggleComplete: () -> Unit,
  onClick: () -> Unit,
  onDelete: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val category = remember(task.category) { TaskCategory.fromKey(task.category) }
  val priority = remember(task.priority) { TaskPriority.fromKey(task.priority) }
  val subtasks = remember(task.subtasksJson) { ChecklistItem.listFromJson(task.subtasksJson) }
  val doneSubtasks = remember(subtasks) { subtasks.count { it.done } }
  val isOverdue = !task.completed && task.dueDateEpochDay != null && task.dueDateEpochDay < todayEpochDay

  val cardAlpha by animateFloatAsState(
    targetValue = if (task.completed) 0.68f else 1f,
    animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
    label = "taskAlpha",
  )
  val checkBg by animateColorAsState(
    targetValue = if (task.completed) MaterialTheme.colorScheme.secondary else Color.Transparent,
    animationSpec = spring(stiffness = Spring.StiffnessMedium),
    label = "checkBg",
  )
  val checkBorder by animateColorAsState(
    targetValue =
      when {
        task.completed -> MaterialTheme.colorScheme.secondary
        priority == TaskPriority.HIGH -> priority.color
        else -> MaterialTheme.colorScheme.outline
      },
    label = "checkBorder",
  )
  val checkScale by animateFloatAsState(
    targetValue = if (task.completed) 1f else 0.92f,
    animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
    label = "checkScale",
  )

  Surface(
    modifier =
      modifier
        .fillMaxWidth()
        .alpha(cardAlpha)
        .clip(RoundedCornerShape(18.dp))
        .clickable(onClick = onClick)
        .testTag("task_card_${task.id}"),
    shape = RoundedCornerShape(18.dp),
    color = MaterialTheme.colorScheme.surfaceContainerLowest,
    border =
      BorderStroke(
        width = 1.dp,
        color = if (isOverdue) MaterialTheme.colorScheme.error.copy(alpha = 0.45f) else MaterialTheme.colorScheme.outlineVariant,
      ),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(start = 6.dp, end = 4.dp, top = 8.dp, bottom = 10.dp),
      verticalAlignment = Alignment.Top,
    ) {
      // 48dp accessible touch target around the 24dp checkbox circle
      Box(
        modifier =
          Modifier.minimumInteractiveComponentSize()
            .size(48.dp)
            .clip(CircleShape)
            .clickable(onClick = onToggleComplete)
            .testTag("task_toggle_${task.id}"),
        contentAlignment = Alignment.Center,
      ) {
        Box(
          modifier =
            Modifier.size(24.dp)
              .scale(checkScale)
              .clip(CircleShape)
              .background(checkBg)
              .border(width = 2.dp, color = checkBorder, shape = CircleShape),
          contentAlignment = Alignment.Center,
        ) {
          if (task.completed) {
            Icon(
              imageVector = Icons.Rounded.Check,
              contentDescription = stringResource(R.string.content_desc_toggle_task),
              tint = MaterialTheme.colorScheme.onSecondary,
              modifier = Modifier.size(15.dp),
            )
          }
        }
      }

      Column(modifier = Modifier.weight(1f).padding(top = 10.dp, end = 4.dp)) {
        Text(
          text = task.title,
          style =
            MaterialTheme.typography.titleMedium.copy(
              textDecoration = if (task.completed) TextDecoration.LineThrough else TextDecoration.None,
            ),
          color = if (task.completed) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface,
          maxLines = 2,
          overflow = TextOverflow.Ellipsis,
        )
        if (task.description.isNotBlank() && !task.completed) {
          Spacer(Modifier.height(3.dp))
          Text(
            text = task.description,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
          )
        }
        Spacer(Modifier.height(8.dp))
        FlowRow(
          horizontalArrangement = Arrangement.spacedBy(6.dp),
          verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          CategoryBadge(label = category.label, accent = category.accent)

          if (priority == TaskPriority.HIGH && !task.completed) {
            Surface(
              shape = RoundedCornerShape(8.dp),
              color = priority.color.copy(alpha = 0.12f),
            ) {
              Text(
                text = "Prioridad alta",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                color = priority.color,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
              )
            }
          }

          if (task.dueDateEpochDay != null) {
            val dateColor =
              when {
                isOverdue -> MaterialTheme.colorScheme.error
                task.dueDateEpochDay == todayEpochDay -> MaterialTheme.colorScheme.primary
                else -> MaterialTheme.colorScheme.onSurfaceVariant
              }
            Row(
              verticalAlignment = Alignment.CenterVertically,
              modifier = Modifier.padding(vertical = 2.dp),
            ) {
              Icon(
                imageVector = Icons.Outlined.CalendarToday,
                contentDescription = null,
                tint = dateColor,
                modifier = Modifier.size(12.dp),
              )
              Spacer(Modifier.width(4.dp))
              Text(
                text =
                  if (isOverdue) "Atrasada · ${DateUtils.formatShortDate(task.dueDateEpochDay)}"
                  else DateUtils.formatShortDate(task.dueDateEpochDay),
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = if (isOverdue) FontWeight.SemiBold else FontWeight.Medium),
                color = dateColor,
              )
            }
          }

          if (task.dueTimeMinutes != null) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              modifier = Modifier.padding(vertical = 2.dp),
            ) {
              Icon(
                imageVector = Icons.Outlined.Schedule,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(12.dp),
              )
              Spacer(Modifier.width(3.dp))
              Text(
                text = DateUtils.formatMinutes(task.dueTimeMinutes),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }

          if (subtasks.isNotEmpty()) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              modifier = Modifier.padding(vertical = 2.dp),
            ) {
              Icon(
                imageVector = Icons.Rounded.Checklist,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.secondary,
                modifier = Modifier.size(13.dp),
              )
              Spacer(Modifier.width(3.dp))
              Text(
                text = "$doneSubtasks/${subtasks.size}",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium),
                color = MaterialTheme.colorScheme.secondary,
              )
            }
          }
        }
      }

      IconButton(
        onClick = onDelete,
        modifier = Modifier.testTag("task_delete_${task.id}"),
      ) {
        Icon(
          imageVector = Icons.Outlined.Delete,
          contentDescription = stringResource(R.string.action_delete),
          tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
          modifier = Modifier.size(18.dp),
        )
      }
    }
  }
}
