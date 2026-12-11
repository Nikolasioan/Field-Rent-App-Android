package com.sportspot.app.feature.owner.insights.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.sportspot.app.R
import com.sportspot.app.core.designsystem.components.chip.SelectableChip
import com.sportspot.app.core.designsystem.components.sport.icon
import com.sportspot.app.core.designsystem.components.text.FitText
import com.sportspot.app.core.designsystem.layout.Layout
import com.sportspot.app.core.model.FieldInfo
import com.sportspot.app.core.model.Insights
import com.sportspot.app.core.model.InsightsPeriod
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.time.format.TextStyle
import java.util.Locale

/** Week / month / quarter / year, ‹ the period › to browse back in time, and a field filter. */
@Composable
fun PeriodBar(
    period: InsightsPeriod,
    insights: Insights?,
    fields: List<FieldInfo>,
    fieldId: String?,
    canGoForward: Boolean,
    onPeriod: (InsightsPeriod) -> Unit,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    onCurrent: () -> Unit,
    onField: (String?) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier.fillMaxWidth()) {
        SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth().padding(Layout.gutter)) {
            InsightsPeriod.entries.forEachIndexed { index, p ->
                SegmentedButton(
                    selected = p == period,
                    onClick = { onPeriod(p) },
                    shape = SegmentedButtonDefaults.itemShape(index, InsightsPeriod.entries.size),
                    icon = {},
                    // Shrinks instead of "Εβδο…" or "Qu…" on small phones with large text.
                ) { FitText(stringResource(p.label), style = MaterialTheme.typography.labelLarge, minScale = 0.6f) }
            }
        }
        Row(Modifier.fillMaxWidth().padding(horizontal = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onPrevious, enabled = insights != null) {
                Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, stringResource(R.string.insights_previous_period))
            }
            Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    insights?.let { periodTitle(it) } ?: "",
                    style = MaterialTheme.typography.titleMedium,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (insights != null) {
                    Text(
                        if (insights.isCurrent) stringResource(R.string.insights_so_far) else periodRange(insights),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            IconButton(onClick = onNext, enabled = canGoForward) {
                Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, stringResource(R.string.insights_next_period))
            }
        }
        if (insights != null && !insights.isCurrent) {
            TextButton(onClick = onCurrent, modifier = Modifier.align(Alignment.CenterHorizontally)) {
                Text(stringResource(R.string.insights_back_to_now))
            }
        }
        if (fields.size > 1) {
            LazyRow(
                contentPadding = PaddingValues(horizontal = Layout.gutter, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                item {
                    SelectableChip(stringResource(R.string.owner_all_fields), selected = fieldId == null, onClick = { onField(null) })
                }
                items(fields, key = { it.id }) { field ->
                    SelectableChip(field.name, selected = field.id == fieldId, onClick = { onField(field.id) }, icon = field.sport.icon)
                }
            }
        }
    }
}

private val InsightsPeriod.label: Int
    get() = when (this) {
        InsightsPeriod.WEEK -> R.string.insights_period_week
        InsightsPeriod.MONTH -> R.string.insights_period_month
        InsightsPeriod.QUARTER -> R.string.insights_period_quarter
        InsightsPeriod.YEAR -> R.string.insights_period_year
    }

@Composable
private fun periodTitle(insights: Insights): String {
    val start = LocalDate.parse(insights.start)
    if (insights.isCurrent) {
        return stringResource(
            when (insights.period) {
                InsightsPeriod.WEEK -> R.string.insights_this_week
                InsightsPeriod.MONTH -> R.string.insights_this_month
                InsightsPeriod.QUARTER -> R.string.insights_this_quarter
                InsightsPeriod.YEAR -> R.string.insights_this_year
            },
        )
    }
    val locale = Locale.getDefault()
    return when (insights.period) {
        InsightsPeriod.WEEK -> stringResource(R.string.insights_week_of, start.format(DateTimeFormatter.ofPattern("d MMM", locale)))
        InsightsPeriod.MONTH -> start.month.getDisplayName(TextStyle.FULL_STANDALONE, locale).replaceFirstChar { it.uppercase(locale) } + " ${start.year}"
        InsightsPeriod.QUARTER -> stringResource(R.string.insights_quarter_title, (start.monthValue - 1) / 3 + 1, start.year)
        InsightsPeriod.YEAR -> start.year.toString()
    }
}

/** "1 Dec 2026 – 31 Dec 2026" (the end is exclusive in the data, inclusive here). */
private fun periodRange(insights: Insights): String {
    val formatter = DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM).withLocale(Locale.getDefault())
    val start = LocalDate.parse(insights.start)
    val end = LocalDate.parse(insights.end).minusDays(1)
    return "${start.format(formatter)} – ${end.format(formatter)}"
}
