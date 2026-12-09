package com.sportspot.app.feature.explore.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.outlined.LocationOff
import androidx.compose.material.icons.outlined.MyLocation
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.sportspot.app.R
import com.sportspot.app.core.designsystem.theme.Spacing
import com.sportspot.app.core.location.NearMeRadius

/**
 * "Near me" filter. Off, a tap turns it on (asking for location first). On, it shows the radius
 * ("Near me · 10 km") and opens a menu to change the radius or turn it off.
 */
@Composable
fun NearMeChip(
    enabled: Boolean,
    radiusKm: Int,
    onEnable: () -> Unit,
    onDisable: () -> Unit,
    onRadiusSelected: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    var expanded by remember { mutableStateOf(false) }
    Box(modifier) {
        FilterChip(
            selected = enabled,
            onClick = { if (enabled) expanded = true else onEnable() },
            label = {
                Text(
                    if (enabled) stringResource(R.string.explore_near_me_radius, radiusKm) else stringResource(R.string.explore_near_me),
                )
            },
            shape = MaterialTheme.shapes.small,
            leadingIcon = {
                Icon(Icons.Outlined.MyLocation, contentDescription = null, modifier = Modifier.size(FilterChipDefaults.IconSize))
            },
            trailingIcon = if (enabled) {
                { Icon(Icons.Filled.ArrowDropDown, contentDescription = null, modifier = Modifier.size(FilterChipDefaults.IconSize)) }
            } else {
                null
            },
        )
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            Text(
                stringResource(R.string.explore_radius_title),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = Spacing.lg, vertical = Spacing.sm),
            )
            NearMeRadius.OPTIONS_KM.forEach { km ->
                DropdownMenuItem(
                    text = { Text(stringResource(R.string.explore_radius_option, km)) },
                    onClick = {
                        expanded = false
                        onRadiusSelected(km)
                    },
                    trailingIcon = if (km == radiusKm) {
                        { Icon(Icons.Filled.Check, contentDescription = null) }
                    } else {
                        null
                    },
                )
            }
            HorizontalDivider()
            DropdownMenuItem(
                text = { Text(stringResource(R.string.explore_near_me_off)) },
                leadingIcon = { Icon(Icons.Outlined.LocationOff, contentDescription = null) },
                onClick = {
                    expanded = false
                    onDisable()
                },
            )
        }
    }
}
