package com.sportspot.app.core.designsystem.components.datestrip

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.sportspot.app.R
import com.sportspot.app.core.designsystem.theme.NumericStyle
import com.sportspot.app.core.util.Formatters
import java.time.LocalDate

/**
 * Horizontal day picker. [availability] maps a date to the number of free slots: days with none
 * are dimmed, days with free slots get a dot, so players see at a glance where to look.
 */
@Composable
fun DateStrip(
    dates: List<LocalDate>,
    selected: LocalDate,
    onSelect: (LocalDate) -> Unit,
    modifier: Modifier = Modifier,
    availability: Map<LocalDate, Int> = emptyMap(),
    contentPadding: PaddingValues = PaddingValues(horizontal = 20.dp),
) {
    val listState = rememberLazyListState(initialFirstVisibleItemIndex = (dates.indexOf(selected) - 2).coerceAtLeast(0))
    // Keep the selected day in view when it changes from elsewhere (e.g. "Next free day").
    LaunchedEffect(selected) {
        val index = dates.indexOf(selected)
        val visible = listState.layoutInfo.visibleItemsInfo
        val fullyVisible = visible.any { it.index == index && it.offset >= 0 && it.offset + it.size <= listState.layoutInfo.viewportEndOffset }
        if (index >= 0 && !fullyVisible && visible.isNotEmpty()) listState.animateScrollToItem((index - 2).coerceAtLeast(0))
    }
    val today = remember { LocalDate.now() }
    val todayLabel = stringResource(R.string.date_today)
    LazyRow(
        state = listState,
        modifier = modifier,
        contentPadding = contentPadding,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        items(dates, key = { it.toEpochDay() }) { date ->
            val isSelected = date == selected
            val free = availability[date]
            val dimmed = free == 0
            Surface(
                onClick = { onSelect(date) },
                shape = MaterialTheme.shapes.medium,
                color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
                contentColor = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                border = if (isSelected) null else BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier
                    .widthIn(min = 58.dp)
                    .semantics {
                        this.selected = isSelected
                        contentDescription = Formatters.longDay(date)
                    },
            ) {
                Column(
                    Modifier.padding(vertical = 10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(
                        if (date == today) todayLabel else Formatters.shortWeekday(date),
                        style = MaterialTheme.typography.labelMedium,
                        color = if (isSelected) Color.Unspecified else MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        Formatters.dayOfMonth(date),
                        style = MaterialTheme.typography.titleLarge.merge(NumericStyle),
                        color = if (dimmed && !isSelected) MaterialTheme.colorScheme.outline else Color.Unspecified,
                    )
                    Spacer(Modifier.height(4.dp))
                    Box(
                        Modifier
                            .size(6.dp)
                            .background(
                                when {
                                    free == null || free == 0 -> Color.Transparent
                                    isSelected -> MaterialTheme.colorScheme.onPrimary
                                    else -> MaterialTheme.colorScheme.primary
                                },
                                CircleShape,
                            ),
                    )
                }
            }
        }
    }
}
