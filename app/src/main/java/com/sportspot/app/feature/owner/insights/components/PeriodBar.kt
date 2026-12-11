package com.sportspot.app.feature.owner.insights.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.sportspot.app.R
import com.sportspot.app.core.designsystem.components.chip.SelectableChip
import com.sportspot.app.core.designsystem.components.sport.icon
import com.sportspot.app.core.designsystem.components.text.FitText
import com.sportspot.app.core.designsystem.layout.Layout
import com.sportspot.app.core.designsystem.theme.Spacing
import com.sportspot.app.core.model.FieldInfo
import com.sportspot.app.core.model.Insights
import com.sportspot.app.core.model.InsightsPeriod
import com.sportspot.app.feature.owner.insights.CustomRange
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.time.format.TextStyle
import java.util.Locale

/**
 * Week / month / quarter / year / custom as chips; under them ‹ the period › to browse back in time
 * (or the custom dates, tap to change them), and a field filter.
 */
@Composable
fun PeriodBar(
    period: InsightsPeriod,
    insights: Insights?,
    custom: CustomRange?,
    fields: List<FieldInfo>,
    fieldId: String?,
    canGoForward: Boolean,
    onPeriod: (InsightsPeriod) -> Unit,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    onCurrent: () -> Unit,
    onEditRange: () -> Unit,
    onField: (String?) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier.fillMaxWidth()) {
        val chips = rememberLazyListState()
        // Custom sits last and may be off screen on a small phone: keep the chosen one in view.
        LaunchedEffect(period) {
            val index = InsightsPeriod.entries.indexOf(period)
            val info = chips.layoutInfo
            val item = info.visibleItemsInfo.firstOrNull { it.index == index }
            val fullyVisible = item != null && item.offset >= 0 && item.offset + item.size <= info.viewportEndOffset - info.afterContentPadding
            if (!fullyVisible) chips.animateScrollToItem(index)
        }
        LazyRow(
            state = chips,
            contentPadding = PaddingValues(horizontal = Layout.gutter, vertical = Spacing.sm),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            items(InsightsPeriod.entries, key = { it.apiValue }) { p ->
                SelectableChip(
                    label = stringResource(p.label),
                    selected = p == period,
                    onClick = { onPeriod(p) },
                    icon = if (p == InsightsPeriod.CUSTOM) Icons.Outlined.CalendarMonth else null,
                )
            }
        }
        Row(Modifier.fillMaxWidth().padding(horizontal = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onPrevious, enabled = insights != null) {
                Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, stringResource(R.string.insights_previous_period))
            }
            if (period == InsightsPeriod.CUSTOM && custom != null) {
                RangeField(custom, onEditRange, Modifier.weight(1f))
            } else {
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

/** The custom dates and how many days they are; tap to change them. */
@Composable
private fun RangeField(range: CustomRange, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val days = pluralStringResource(R.plurals.insights_days, range.days, range.days)
    OutlinedCard(onClick = onClick, shape = MaterialTheme.shapes.medium, modifier = modifier) {
        Row(Modifier.padding(start = 12.dp, end = 12.dp, top = 10.dp, bottom = 10.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Outlined.CalendarMonth, null, Modifier.size(18.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.width(10.dp))
            // Two lines so the dates have the whole width on a small phone.
            Column(Modifier.weight(1f)) {
                FitText(range.label(), style = MaterialTheme.typography.titleSmall, minScale = 0.6f)
                Text(days, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
            }
            Spacer(Modifier.width(8.dp))
            Icon(Icons.Outlined.Edit, stringResource(R.string.insights_custom_change), Modifier.size(16.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

private val InsightsPeriod.label: Int
    get() = when (this) {
        InsightsPeriod.WEEK -> R.string.insights_period_week
        InsightsPeriod.MONTH -> R.string.insights_period_month
        InsightsPeriod.QUARTER -> R.string.insights_period_quarter
        InsightsPeriod.YEAR -> R.string.insights_period_year
        InsightsPeriod.CUSTOM -> R.string.insights_period_custom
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
                InsightsPeriod.CUSTOM -> return customRange(insights).label()
            },
        )
    }
    val locale = Locale.getDefault()
    return when (insights.period) {
        InsightsPeriod.WEEK -> stringResource(R.string.insights_week_of, start.format(DateTimeFormatter.ofPattern("d MMM", locale)))
        InsightsPeriod.MONTH -> start.month.getDisplayName(TextStyle.FULL_STANDALONE, locale).replaceFirstChar { it.uppercase(locale) } + " ${start.year}"
        InsightsPeriod.QUARTER -> stringResource(R.string.insights_quarter_title, (start.monthValue - 1) / 3 + 1, start.year)
        InsightsPeriod.YEAR -> start.year.toString()
        InsightsPeriod.CUSTOM -> customRange(insights).label()
    }
}

/** The days a custom period's insights cover (the end is exclusive in the data). */
internal fun customRange(insights: Insights) =
    CustomRange(LocalDate.parse(insights.start), LocalDate.parse(insights.end).minusDays(1))

/** "1 Dec 2026 – 31 Dec 2026" (the end is exclusive in the data, inclusive here). */
private fun periodRange(insights: Insights): String {
    val formatter = DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM).withLocale(Locale.getDefault())
    val start = LocalDate.parse(insights.start)
    val end = LocalDate.parse(insights.end).minusDays(1)
    return "${start.format(formatter)} – ${end.format(formatter)}"
}
