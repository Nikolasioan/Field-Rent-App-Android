package com.sportspot.app.feature.owner.schedule.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.EventBusy
import androidx.compose.material.icons.automirrored.outlined.EventNote
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.sportspot.app.R
import com.sportspot.app.core.designsystem.theme.Spacing
import com.sportspot.app.core.model.AvailabilityException
import com.sportspot.app.core.util.Formatters
import java.time.LocalDate

@Composable
fun ExceptionRow(exception: AvailabilityException, onDelete: () -> Unit, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    ) {
        Row(Modifier.padding(start = Spacing.lg, top = Spacing.sm, bottom = Spacing.sm), verticalAlignment = Alignment.CenterVertically) {
            Icon(
                if (exception.isClosed) Icons.Outlined.EventBusy else Icons.AutoMirrored.Outlined.EventNote,
                contentDescription = null,
                tint = if (exception.isClosed) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
            )
            Spacer(Modifier.width(Spacing.md))
            Column(Modifier.weight(1f)) {
                Text(Formatters.longDay(LocalDate.parse(exception.date)), style = MaterialTheme.typography.bodyLarge)
                Text(
                    buildString {
                        append(
                            if (exception.isClosed) {
                                stringResource(R.string.schedule_closed_all_day)
                            } else {
                                "${Formatters.apiTime(exception.startTime.orEmpty())} – ${endLabel(exception.endTime.orEmpty())}"
                            },
                        )
                        exception.note?.let { append(" · ").append(it) }
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            IconButton(onClick = onDelete) { Icon(Icons.Outlined.Delete, stringResource(R.string.action_delete)) }
        }
    }
}
