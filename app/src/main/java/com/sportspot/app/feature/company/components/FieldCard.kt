package com.sportspot.app.feature.company.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Layers
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.outlined.WbSunny
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.sportspot.app.R
import com.sportspot.app.core.designsystem.components.image.RemoteImage
import com.sportspot.app.core.designsystem.components.sport.SportBadge
import com.sportspot.app.core.designsystem.components.sport.color
import com.sportspot.app.core.designsystem.components.sport.icon
import com.sportspot.app.core.designsystem.components.sport.label
import com.sportspot.app.core.designsystem.labels.label
import com.sportspot.app.core.designsystem.theme.NumericStyle
import com.sportspot.app.core.model.FieldInfo
import com.sportspot.app.core.util.Formatters

@Composable
fun FieldCard(field: FieldInfo, onBook: () -> Unit, modifier: Modifier = Modifier) {
    Card(
        onClick = onBook,
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    ) {
        Row(Modifier.padding(12.dp)) {
            RemoteImage(
                url = field.photos.firstOrNull()?.url,
                contentDescription = null,
                placeholderIcon = field.sport.icon,
                placeholderColor = field.sport.color,
                modifier = Modifier.size(84.dp).clip(MaterialTheme.shapes.medium),
            )
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    SportBadge(field.sport, size = 22.dp)
                    Spacer(Modifier.width(6.dp))
                    Text(field.sport.label(), style = MaterialTheme.typography.labelMedium, color = field.sport.color)
                }
                Spacer(Modifier.height(2.dp))
                Text(field.name, style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(6.dp))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Feature(Icons.Outlined.Layers, field.surface.label())
                    Feature(
                        if (field.isIndoor) Icons.Outlined.Home else Icons.Outlined.WbSunny,
                        stringResource(if (field.isIndoor) R.string.field_indoor else R.string.field_outdoor),
                    )
                    if (field.hasLighting) Feature(Icons.Outlined.LightMode, stringResource(R.string.field_lights))
                    field.playersPerSide?.let { Feature(Icons.Outlined.Groups, stringResource(R.string.field_players_per_side, it, it)) }
                }
                Spacer(Modifier.height(10.dp))
                // Price and button share a row under the details, so names and features get the card's
                // full width on small phones and with large text.
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(
                            Formatters.money(field.basePriceCents, field.currency),
                            style = MaterialTheme.typography.titleMedium.merge(NumericStyle),
                            color = MaterialTheme.colorScheme.primary,
                        )
                        Text(
                            stringResource(R.string.price_per_slot),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Button(onClick = onBook, contentPadding = PaddingValues(horizontal = 20.dp)) {
                        Text(stringResource(R.string.action_book))
                    }
                }
            }
        }
    }
}

@Composable
private fun Feature(icon: ImageVector, text: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, contentDescription = null, modifier = Modifier.size(14.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.width(3.dp))
        Text(text, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
