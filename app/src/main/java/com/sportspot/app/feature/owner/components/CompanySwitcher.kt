package com.sportspot.app.feature.owner.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.sportspot.app.R
import com.sportspot.app.core.designsystem.components.image.RemoteImage
import com.sportspot.app.core.model.CompanyDetail

/**
 * Top bar title for the owner area. With several venues it becomes a menu to switch between them.
 */
@Composable
fun CompanySwitcher(
    title: String,
    companies: List<CompanyDetail>,
    selected: CompanyDetail?,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    var expanded by remember { mutableStateOf(false) }
    val canSwitch = companies.size > 1
    Box(modifier) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.clip(MaterialTheme.shapes.small).clickable(enabled = canSwitch) { expanded = true },
        ) {
            Column(Modifier.weight(1f, fill = false)) {
                Text(title, style = MaterialTheme.typography.headlineSmall)
                if (selected != null) {
                    Text(
                        selected.name,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            if (canSwitch) {
                Icon(Icons.Filled.KeyboardArrowDown, contentDescription = stringResource(R.string.owner_switch_venue))
            }
        }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            companies.forEach { company ->
                DropdownMenuItem(
                    text = { Text(company.name, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                    leadingIcon = {
                        RemoteImage(
                            url = company.logoUrl,
                            contentDescription = null,
                            placeholderIcon = Icons.Outlined.Storefront,
                            modifier = Modifier.size(28.dp).clip(CircleShape),
                        )
                    },
                    trailingIcon = if (company.id == selected?.id) {
                        { Icon(Icons.Filled.Check, contentDescription = null, tint = MaterialTheme.colorScheme.primary) }
                    } else {
                        null
                    },
                    onClick = {
                        expanded = false
                        onSelect(company.id)
                    },
                )
            }
        }
    }
}
