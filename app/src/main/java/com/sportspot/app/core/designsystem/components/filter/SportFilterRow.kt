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
import com.sportspot.app.core.designsystem.layout.Layout
import com.sportspot.app.core.model.Sport

/** "All" plus one chip per sport in [sports] (every sport by default), lined up with the page's gutter. */
@Composable
fun SportFilterRow(
    selected: Sport?,
    onSelect: (Sport?) -> Unit,
    modifier: Modifier = Modifier,
    sports: List<Sport> = Sport.entries,
) {
    LazyRow(
        modifier = modifier,
        contentPadding = PaddingValues(horizontal = Layout.gutter),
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
        items(sports) { sport ->
            SelectableChip(
                label = sport.label(),
                selected = selected == sport,
                onClick = { onSelect(if (selected == sport) null else sport) },
                icon = sport.icon,
            )
        }
    }
}
