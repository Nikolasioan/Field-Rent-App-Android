package com.sportspot.app.feature.booking.slotpicker.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.graphics.Color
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
    FlowRow(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        maxItemsInEachRow = 4,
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
        repeat((4 - slots.size % 4) % 4) { androidx.compose.foundation.layout.Spacer(Modifier.weight(1f).width(0.dp)) }
    }
}
