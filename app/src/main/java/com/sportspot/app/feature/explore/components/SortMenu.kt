package com.sportspot.app.feature.explore.components

import androidx.compose.foundation.layout.Box
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Sort
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.AssistChip
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import com.sportspot.app.R
import com.sportspot.app.core.data.CompanySort

@Composable
fun CompanySort.label(): String = stringResource(
    when (this) {
        CompanySort.RECOMMENDED -> R.string.sort_recommended
        CompanySort.DISTANCE -> R.string.sort_distance
        CompanySort.RATING -> R.string.sort_rating
        CompanySort.PRICE -> R.string.sort_price
    },
)

@Composable
fun SortMenu(selected: CompanySort, distanceAvailable: Boolean, onSelect: (CompanySort) -> Unit, modifier: Modifier = Modifier) {
    var expanded by remember { mutableStateOf(false) }
    Box(modifier) {
        AssistChip(
            onClick = { expanded = true },
            label = { Text(selected.label(), maxLines = 1, overflow = TextOverflow.Ellipsis) },
            leadingIcon = { Icon(Icons.AutoMirrored.Outlined.Sort, contentDescription = stringResource(R.string.cd_sort)) },
        )
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            CompanySort.entries.filter { it != CompanySort.DISTANCE || distanceAvailable }.forEach { sort ->
                DropdownMenuItem(
                    text = { Text(sort.label()) },
                    onClick = {
                        expanded = false
                        onSelect(sort)
                    },
                    trailingIcon = if (sort == selected) {
                        { Icon(Icons.Filled.Check, contentDescription = null) }
                    } else {
                        null
                    },
                )
            }
        }
    }
}
