package com.sportspot.app.feature.company.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.size
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.sportspot.app.core.designsystem.labels.icon
import com.sportspot.app.core.designsystem.labels.label
import com.sportspot.app.core.model.Amenity

@Composable
fun AmenityList(amenities: List<Amenity>, modifier: Modifier = Modifier) {
    FlowRow(modifier, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        amenities.forEach { amenity ->
            AssistChip(
                onClick = {},
                enabled = true,
                label = { Text(amenity.label()) },
                leadingIcon = { Icon(amenity.icon, contentDescription = null, modifier = Modifier.size(AssistChipDefaults.IconSize)) },
            )
        }
    }
}
