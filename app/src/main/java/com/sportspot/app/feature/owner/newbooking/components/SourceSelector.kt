package com.sportspot.app.feature.owner.newbooking.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.DirectionsWalk
import androidx.compose.material.icons.outlined.Phone
import androidx.compose.material3.Icon
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.sportspot.app.R
import com.sportspot.app.core.model.BookingSource

private val manualSources = listOf(BookingSource.PHONE, BookingSource.WALK_IN)

/** Phone call or walk-in: shown on the booking and counted separately in the dashboard. */
@Composable
fun SourceSelector(selected: BookingSource, onSelect: (BookingSource) -> Unit, modifier: Modifier = Modifier) {
    SingleChoiceSegmentedButtonRow(modifier.fillMaxWidth()) {
        manualSources.forEachIndexed { index, source ->
            SegmentedButton(
                selected = selected == source,
                onClick = { onSelect(source) },
                shape = SegmentedButtonDefaults.itemShape(index, manualSources.size),
                icon = {
                    Icon(
                        if (source == BookingSource.PHONE) Icons.Outlined.Phone else Icons.AutoMirrored.Outlined.DirectionsWalk,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                },
            ) {
                Text(stringResource(if (source == BookingSource.PHONE) R.string.source_phone else R.string.source_walk_in))
            }
        }
    }
}
