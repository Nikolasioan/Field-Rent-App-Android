package com.sportspot.app.feature.booking.slotpicker.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ExpandLess
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.sportspot.app.R
import com.sportspot.app.core.designsystem.theme.DealText
import com.sportspot.app.core.designsystem.theme.NumericStyle
import com.sportspot.app.core.model.Slot
import com.sportspot.app.core.model.SlotStatus
import com.sportspot.app.core.util.Formatters

/**
 * Time slots as a grid of tiles. Selected slots (the start and the extra consecutive ones) are
 * highlighted; booked/past ones are shown struck through so players understand the day.
 *
 * The number of columns follows the available width and the font size (3 on small phones with large
 * text, up to 6 on tablets), and times that have already passed today are folded behind a
 * "Show earlier times" button so the first thing in view is what can still be booked.
 */
@Composable
fun SlotGrid(
    slots: List<Slot>,
    selectedStarts: Set<String>,
    currency: String,
    onSlotClick: (Slot) -> Unit,
    modifier: Modifier = Modifier,
) {
    val bookedLabel = stringResource(R.string.slot_booked)
    val availableLabel = stringResource(R.string.slot_available)
    val pastLabel = stringResource(R.string.slot_past)
    val dealLabel = stringResource(R.string.slot_deal)
    // Leading times that are already over. Folded only when something bookable comes after them.
    val pastCount = slots.indexOfFirst { it.status != SlotStatus.PAST }.let { if (it < 0) 0 else it }
    val canFold = pastCount >= 2
    var showPast by rememberSaveable(slots.firstOrNull()?.startAt) { mutableStateOf(false) }
    val visible = if (canFold && !showPast) slots.drop(pastCount) else slots
    val fontScale = LocalDensity.current.fontScale.coerceAtLeast(1f)
    BoxWithConstraints(modifier) {
        val columns = ((maxWidth + 8.dp) / (MinTileWidth * fontScale + 8.dp)).toInt().coerceIn(3, 6)
        Column {
            if (canFold) {
                TextButton(onClick = { showPast = !showPast }, modifier = Modifier.padding(bottom = 4.dp)) {
                    Icon(if (showPast) Icons.Outlined.ExpandLess else Icons.Outlined.ExpandMore, null, Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(
                        if (showPast) {
                            stringResource(R.string.slots_hide_earlier)
                        } else {
                            pluralStringResource(R.plurals.slots_show_earlier, pastCount, pastCount)
                        },
                    )
                }
            }
            SlotTiles(visible, columns, selectedStarts, currency, onSlotClick, bookedLabel, availableLabel, pastLabel, dealLabel)
        }
    }
}

/** Below this a tile can't fit "10:00" over a price at the default font size. */
private val MinTileWidth = 76.dp

@Composable
private fun SlotTiles(
    slots: List<Slot>,
    columns: Int,
    selectedStarts: Set<String>,
    currency: String,
    onSlotClick: (Slot) -> Unit,
    bookedLabel: String,
    availableLabel: String,
    pastLabel: String,
    dealLabel: String,
) {
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        maxItemsInEachRow = columns,
    ) {
        slots.forEach { slot ->
            val selected = slot.startAt in selectedStarts
            val available = slot.status == SlotStatus.AVAILABLE
            val time = Formatters.apiTime(slot.localStart)
            Surface(
                onClick = { onSlotClick(slot) },
                enabled = available,
                shape = MaterialTheme.shapes.medium,
                color = when {
                    selected -> MaterialTheme.colorScheme.primary
                    available -> MaterialTheme.colorScheme.surface
                    else -> MaterialTheme.colorScheme.surfaceContainerHigh
                },
                contentColor = when {
                    selected -> MaterialTheme.colorScheme.onPrimary
                    available -> MaterialTheme.colorScheme.onSurface
                    else -> MaterialTheme.colorScheme.outline
                },
                border = if (available && !selected) BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant) else null,
                modifier = Modifier
                    .weight(1f)
                    .semantics {
                        contentDescription = if (slot.originalPriceCents != null && available) "$time, $dealLabel" else time
                        stateDescription = when (slot.status) {
                            SlotStatus.AVAILABLE -> availableLabel
                            SlotStatus.BOOKED -> bookedLabel
                            SlotStatus.PAST -> pastLabel
                        }
                    },
            ) {
                Column(Modifier.padding(vertical = 10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        time,
                        style = MaterialTheme.typography.titleSmall.merge(NumericStyle),
                        textDecoration = if (available) null else TextDecoration.LineThrough,
                    )
                    val original = slot.originalPriceCents
                    if (available && original != null) {
                        // A deal: the old price struck through above the new one.
                        Text(
                            Formatters.money(original, currency),
                            style = MaterialTheme.typography.labelSmall,
                            textDecoration = TextDecoration.LineThrough,
                            color = LocalContentColor.current.copy(alpha = 0.6f),
                        )
                    }
                    Text(
                        when (slot.status) {
                            SlotStatus.AVAILABLE -> Formatters.money(slot.priceCents, currency)
                            SlotStatus.BOOKED -> bookedLabel
                            SlotStatus.PAST -> pastLabel
                        },
                        style = if (available && original != null) {
                            MaterialTheme.typography.labelMedium.merge(TextStyle(fontWeight = FontWeight.Bold))
                        } else {
                            MaterialTheme.typography.labelSmall
                        },
                        color = if (available && original != null && !selected) DealText else Color.Unspecified,
                    )
                }
            }
        }
        // Keep the last row aligned to the grid
        repeat((columns - slots.size % columns) % columns) { androidx.compose.foundation.layout.Spacer(Modifier.weight(1f).width(0.dp)) }
    }
}
