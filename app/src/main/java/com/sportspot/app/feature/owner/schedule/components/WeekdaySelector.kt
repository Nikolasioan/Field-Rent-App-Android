package com.sportspot.app.feature.owner.schedule.components

import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.widthIn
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
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.sportspot.app.R
import com.sportspot.app.core.designsystem.components.text.FitText
import com.sportspot.app.core.designsystem.labels.weekdayShort
import com.sportspot.app.core.designsystem.theme.Spacing

private val WEEKDAYS = setOf(1, 2, 3, 4, 5)
private val WEEKEND = setOf(6, 7)
private val EVERY_DAY = (1..7).toSet()

/** Seven round toggles (Mon → Sun, ISO numbering) plus quick presets. */
@Composable
fun WeekdaySelector(selected: Set<Int>, onChange: (Set<Int>) -> Unit, modifier: Modifier = Modifier) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.Start)) {
            (1..7).forEach { day ->
                val isOn = day in selected
                Box(
                    Modifier
                        .weight(1f)
                        .widthIn(max = MaxDaySize)
                        .aspectRatio(1f)
                        .clip(CircleShape)
                        .background(if (isOn) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface)
                        .border(1.dp, if (isOn) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant, CircleShape)
                        .clickable(role = Role.Checkbox) { onChange(if (isOn) selected - day else selected + day) }
                        .semantics { this.selected = isOn },
                    contentAlignment = Alignment.Center,
                ) {
                    FitText(
                        weekdayShort(day).take(2),
                        style = MaterialTheme.typography.labelLarge,
                        color = if (isOn) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                    )
                }
            }
        }
        FlowRow(horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
            PresetChip(R.string.schedule_preset_weekdays) { onChange(WEEKDAYS) }
            PresetChip(R.string.schedule_preset_weekend) { onChange(WEEKEND) }
            PresetChip(R.string.schedule_preset_every_day) { onChange(EVERY_DAY) }
        }
    }
}

@Composable
private fun PresetChip(@StringRes label: Int, onClick: () -> Unit) {
    AssistChip(onClick = onClick, label = { Text(stringResource(label), maxLines = 1, overflow = TextOverflow.Ellipsis) })
}

/** Day toggles stay finger-sized on tablets instead of growing with the sheet. */
private val MaxDaySize = 52.dp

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
