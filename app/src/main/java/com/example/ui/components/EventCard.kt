package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Place
import androidx.compose.material.icons.outlined.Schedule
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.EventEntity
import com.example.data.TaskCategory
import com.example.util.DateUtils

@Composable
fun EventCard(
  event: EventEntity,
  onClick: () -> Unit,
  onDelete: (() -> Unit)? = null,
  compact: Boolean = false,
  modifier: Modifier = Modifier,
) {
  val category = remember(event.category) { TaskCategory.fromKey(event.category) }
  val timeRange =
    if (event.allDay) "Todo el día"
    else "${DateUtils.formatMinutes(event.startMinutes)} – ${DateUtils.formatMinutes(event.endMinutes)}"

  Surface(
    modifier =
      modifier
        .then(if (compact) Modifier.width(232.dp) else Modifier.fillMaxWidth())
        .clip(RoundedCornerShape(18.dp))
        .clickable(onClick = onClick)
        .testTag("event_card_${event.id}"),
    shape = RoundedCornerShape(18.dp),
    color = MaterialTheme.colorScheme.surfaceContainerLowest,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Box(
        modifier =
          Modifier.width(5.dp)
            .fillMaxHeight()
            .background(category.accent)
      )
      Column(
        modifier =
          Modifier.weight(1f)
            .padding(
              start = 14.dp,
              end = if (onDelete != null) 4.dp else 14.dp,
              top = 12.dp,
              bottom = 12.dp,
            ),
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          Icon(
            imageVector = Icons.Outlined.Schedule,
            contentDescription = null,
            tint = category.accent,
            modifier = Modifier.size(13.dp),
          )
          Text(
            text = timeRange,
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
            color = category.accent,
            maxLines = 1,
          )
        }
        Spacer(Modifier.height(4.dp))
        Text(
          text = event.title,
          style = MaterialTheme.typography.titleMedium,
          color = MaterialTheme.colorScheme.onSurface,
          maxLines = if (compact) 1 else 2,
          overflow = TextOverflow.Ellipsis,
        )
        if (event.location.isNotBlank()) {
          Spacer(Modifier.height(4.dp))
          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
              imageVector = Icons.Outlined.Place,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = Modifier.size(13.dp),
            )
            Spacer(Modifier.width(3.dp))
            Text(
              text = event.location,
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }
        } else if (!compact && event.description.isNotBlank()) {
          Spacer(Modifier.height(3.dp))
          Text(
            text = event.description,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
          )
        }
      }
      if (onDelete != null) {
        IconButton(
          onClick = onDelete,
          modifier = Modifier.testTag("event_delete_${event.id}"),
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
}
