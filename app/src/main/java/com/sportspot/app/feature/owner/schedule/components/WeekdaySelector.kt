package com.sportspot.app.feature.owner.schedule.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.AssistChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.unit.dp
import com.sportspot.app.R
import com.sportspot.app.core.designsystem.labels.weekdayShort
import com.sportspot.app.core.designsystem.theme.Spacing

private val WEEKDAYS = setOf(1, 2, 3, 4, 5)
private val WEEKEND = setOf(6, 7)
private val EVERY_DAY = (1..7).toSet()

/** Seven round toggles (Mon → Sun, ISO numbering) plus quick presets. */
@Composable
fun WeekdaySelector(selected: Set<Int>, onChange: (Set<Int>) -> Unit, modifier: Modifier = Modifier) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            (1..7).forEach { day ->
                val isOn = day in selected
                Box(
                    Modifier
                        .weight(1f)
                        .aspectRatio(1f)
                        .clip(CircleShape)
                        .background(if (isOn) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface)
                        .border(1.dp, if (isOn) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant, CircleShape)
                        .clickable(role = Role.Checkbox) { onChange(if (isOn) selected - day else selected + day) }
                        .semantics { this.selected = isOn },
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        weekdayShort(day).take(2),
                        style = MaterialTheme.typography.labelLarge,
                        color = if (isOn) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                    )
                }
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
            AssistChip(onClick = { onChange(WEEKDAYS) }, label = { Text(stringResource(R.string.schedule_preset_weekdays)) })
            AssistChip(onClick = { onChange(WEEKEND) }, label = { Text(stringResource(R.string.schedule_preset_weekend)) })
            AssistChip(onClick = { onChange(EVERY_DAY) }, label = { Text(stringResource(R.string.schedule_preset_every_day)) })
        }
    }
}

/** "Mon–Fri", "Sat, Sun", "Every day"… for compact summaries. */
@Composable
fun weekdaysSummary(days: Collection<Int>): String {
    val sorted = days.toSortedSet()
    return when {
        sorted == EVERY_DAY -> stringResource(R.string.schedule_preset_every_day)
        sorted.size >= 3 && sorted.last() - sorted.first() == sorted.size - 1 ->
            "${weekdayShort(sorted.first())}–${weekdayShort(sorted.last())}"
        else -> sorted.joinToString(", ") { weekdayShort(it) }
    }
}
