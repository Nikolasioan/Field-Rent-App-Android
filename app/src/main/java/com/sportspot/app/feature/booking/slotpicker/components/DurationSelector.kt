package com.sportspot.app.feature.booking.slotpicker.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.sportspot.app.core.designsystem.components.chip.SelectableChip
import com.sportspot.app.core.model.Slot
import com.sportspot.app.core.util.Formatters

/** Lets the player extend the booking over the next consecutive free slots (1h, 2h, ...). */
@Composable
fun DurationSelector(chain: List<Slot>, selectedCount: Int, onSelect: (Int) -> Unit, modifier: Modifier = Modifier) {
    Row(modifier, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        chain.indices.forEach { index ->
            val count = index + 1
            val minutes = Formatters.durationMinutes(chain.first().startAt, chain[index].endAt)
            SelectableChip(
                label = Formatters.duration(minutes),
                selected = count == selectedCount,
                onClick = { onSelect(count) },
            )
        }
    }
}
