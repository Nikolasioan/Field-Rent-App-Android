package com.sportspot.app.feature.owner.insights.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Button
import androidx.compose.material3.DatePickerDefaults
import androidx.compose.material3.DateRangePicker
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDateRangePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.sportspot.app.R
import com.sportspot.app.core.designsystem.components.chip.SelectableChip
import com.sportspot.app.core.designsystem.layout.Layout
import com.sportspot.app.core.designsystem.theme.Spacing
import com.sportspot.app.feature.owner.insights.CustomRange
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset

private val QuickPicks = listOf(7, 30, 90)

/**
 * Full-screen calendar to pick the first and last day of a custom Insights period, with quick picks
 * for the last 7, 30 and 90 days. One tapped day is a range of one day.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CustomRangePicker(
    initial: CustomRange,
    onDismiss: () -> Unit,
    onApply: (CustomRange) -> Unit,
    today: LocalDate = LocalDate.now(),
) {
    val latest = today.plusDays(CustomRange.DAYS_AHEAD)
    val selectable = remember(today) {
        object : SelectableDates {
            override fun isSelectableDate(utcTimeMillis: Long): Boolean {
                val day = utcTimeMillis.toDate()
                return !day.isBefore(CustomRange.EARLIEST) && !day.isAfter(latest)
            }

            override fun isSelectableYear(year: Int) = year in CustomRange.EARLIEST.year..latest.year
        }
    }
    val state = rememberDateRangePickerState(
        initialSelectedStartDateMillis = initial.first.toMillis(),
        initialSelectedEndDateMillis = initial.last.toMillis(),
        initialDisplayedMonthMillis = initial.last.withDayOfMonth(1).toMillis(),
        yearRange = CustomRange.EARLIEST.year..latest.year,
        selectableDates = selectable,
    )
    val first = state.selectedStartDateMillis?.toDate()
    val picked = first?.let { CustomRange(it, state.selectedEndDateMillis?.toDate() ?: it) }

    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.surface) {
            Column(Modifier.fillMaxSize().safeDrawingPadding()) {
                Row(
                    Modifier.fillMaxWidth().padding(start = 4.dp, end = Layout.gutter, top = Spacing.sm),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    IconButton(onClick = onDismiss) { Icon(Icons.Filled.Close, stringResource(R.string.action_cancel)) }
                    Spacer(Modifier.weight(1f))
                    Button(onClick = { picked?.let(onApply) }, enabled = picked != null && !picked.isTooLong) {
                        Text(stringResource(R.string.insights_custom_show))
                    }
                }
                Column(Modifier.padding(horizontal = Layout.gutter, vertical = Spacing.sm)) {
                    Text(
                        stringResource(R.string.insights_custom_title),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        picked?.label() ?: stringResource(R.string.insights_custom_pick_hint),
                        style = MaterialTheme.typography.headlineSmall,
                        maxLines = 1,
                    )
                }
                LazyRow(
                    contentPadding = PaddingValues(horizontal = Layout.gutter),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    items(QuickPicks) { days ->
                        val range = CustomRange.lastDays(days, today)
                        SelectableChip(
                            label = pluralStringResource(R.plurals.insights_custom_last_days, days, days),
                            selected = picked == range,
                            onClick = {
                                state.setSelection(range.first.toMillis(), range.last.toMillis())
                                state.displayedMonthMillis = range.last.withDayOfMonth(1).toMillis()
                            },
                        )
                    }
                }
                HorizontalDivider(Modifier.padding(top = Spacing.sm))
                DateRangePicker(
                    state = state,
                    modifier = Modifier.weight(1f),
                    title = null,
                    headline = null,
                    showModeToggle = false,
                    colors = DatePickerDefaults.colors(containerColor = MaterialTheme.colorScheme.surface),
                )
                HorizontalDivider()
                Text(
                    when {
                        picked == null -> stringResource(R.string.insights_compare_custom)
                        picked.isTooLong -> stringResource(R.string.insights_custom_too_long, CustomRange.MAX_DAYS)
                        else -> stringResource(R.string.insights_custom_compare_with, picked.previous.shortLabel())
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = if (picked?.isTooLong == true) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = Layout.gutter, vertical = Spacing.md),
                )
            }
        }
    }
}

private fun LocalDate.toMillis(): Long = atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()

private fun Long.toDate(): LocalDate = Instant.ofEpochMilli(this).atZone(ZoneOffset.UTC).toLocalDate()
