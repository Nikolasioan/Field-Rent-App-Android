package com.sportspot.app.core.designsystem.components.filter

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Apps
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.sportspot.app.R
import com.sportspot.app.core.designsystem.components.chip.SelectableChip
import com.sportspot.app.core.designsystem.components.sport.icon
import com.sportspot.app.core.designsystem.components.sport.label
import com.sportspot.app.core.model.Sport

@Composable
fun SportFilterRow(selected: Sport?, onSelect: (Sport?) -> Unit, modifier: Modifier = Modifier) {
    LazyRow(
        modifier = modifier,
        contentPadding = PaddingValues(horizontal = 20.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        item {
            SelectableChip(
                label = stringResource(R.string.sport_all),
                selected = selected == null,
                onClick = { onSelect(null) },
                icon = Icons.Outlined.Apps,
            )
        }
        items(Sport.entries) { sport ->
            SelectableChip(
                label = sport.label(),
                selected = selected == sport,
                onClick = { onSelect(if (selected == sport) null else sport) },
                icon = sport.icon,
            )
        }
    }
}
