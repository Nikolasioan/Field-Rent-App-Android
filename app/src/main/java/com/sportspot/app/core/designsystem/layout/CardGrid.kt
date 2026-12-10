package com.sportspot.app.core.designsystem.layout

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyItemScope
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** How many cards at least [minCardWidth] wide fit side by side in [width], never fewer than one. */
fun cardColumns(width: Dp, spacing: Dp, minCardWidth: Dp = Layout.MinCardWidth): Int =
    ((width + spacing) / (minCardWidth + spacing)).toInt().coerceAtLeast(1)

/**
 * Card lists that become grids on wide windows: [columns] cards per row, rows inside a lazy list so
 * headers, paging and pull-to-refresh keep working. With one column (every phone) it is a plain list.
 * [horizontalPadding] is applied around each row (use 0 when the list already has content padding).
 */
fun <T> LazyListScope.cardRows(
    items: List<T>,
    columns: Int,
    key: (T) -> Any,
    spacing: Dp,
    horizontalPadding: Dp = 0.dp,
    itemContent: @Composable LazyItemScope.(T) -> Unit,
) {
    if (columns <= 1) {
        items(items, key = key) { item -> Box(Modifier.padding(horizontal = horizontalPadding)) { itemContent(item) } }
        return
    }
    items(items.chunked(columns), key = { row -> key(row.first()) }) { row ->
        Row(
            Modifier.fillMaxWidth().padding(horizontal = horizontalPadding),
            horizontalArrangement = Arrangement.spacedBy(spacing),
        ) {
            row.forEach { item -> Box(Modifier.weight(1f)) { itemContent(item) } }
            repeat(columns - row.size) { Spacer(Modifier.weight(1f)) }
        }
    }
}
