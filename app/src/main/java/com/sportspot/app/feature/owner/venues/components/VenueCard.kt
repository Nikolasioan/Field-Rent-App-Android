package com.sportspot.app.feature.owner.venues.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Star
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.sportspot.app.R
import com.sportspot.app.core.designsystem.components.image.RemoteImage
import com.sportspot.app.core.designsystem.components.sport.SportBadge
import com.sportspot.app.core.designsystem.components.sport.coverIcon
import com.sportspot.app.core.designsystem.components.status.StatusPill
import com.sportspot.app.core.designsystem.theme.Spacing
import com.sportspot.app.core.designsystem.theme.StarColor
import com.sportspot.app.core.designsystem.theme.SuccessColor
import com.sportspot.app.core.designsystem.theme.WarningColor
import com.sportspot.app.core.model.CompanyDetail
import com.sportspot.app.core.model.FieldInfo
import com.sportspot.app.core.util.Formatters

@Composable
fun VenueCard(
    company: CompanyDetail,
    onEdit: () -> Unit,
    onReviews: () -> Unit,
    onAddField: () -> Unit,
    onField: (FieldInfo) -> Unit,
    onSchedule: (FieldInfo) -> Unit,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    ) {
        Box {
            RemoteImage(
                company.coverUrl,
                contentDescription = null,
                modifier = Modifier.fillMaxWidth().height(110.dp),
                placeholderIcon = company.sports.coverIcon,
            )
            StatusPill(
                text = stringResource(if (company.isActive) R.string.owner_status_live else R.string.owner_status_hidden),
                color = if (company.isActive) SuccessColor else WarningColor,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(Spacing.md)
                    .clip(MaterialTheme.shapes.small)
                    .background(MaterialTheme.colorScheme.surface),
            )
        }
        Row(Modifier.padding(Spacing.lg), verticalAlignment = Alignment.CenterVertically) {
            RemoteImage(
                company.logoUrl,
                contentDescription = null,
                placeholderIcon = Icons.Outlined.Storefront,
                modifier = Modifier.size(44.dp).clip(CircleShape),
            )
            Spacer(Modifier.width(Spacing.md))
            Column(Modifier.weight(1f)) {
                Text(company.name, style = MaterialTheme.typography.titleMedium, maxLines = 2, overflow = TextOverflow.Ellipsis)
                Text(
                    "${company.address}, ${company.city}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            IconButton(onClick = onEdit) { Icon(Icons.Outlined.Edit, stringResource(R.string.owner_edit_venue)) }
        }
        Row(
            Modifier.fillMaxWidth().clickable(onClick = onReviews).padding(horizontal = Spacing.lg, vertical = Spacing.xs),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(Icons.Outlined.Star, null, tint = StarColor, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(6.dp))
            Text(
                if (company.ratingCount == 0) {
                    stringResource(R.string.reviews_none_yet)
                } else {
                    Formatters.rating(company.ratingAvg) + " · " +
                        pluralStringResource(R.plurals.reviews_count, company.ratingCount, company.ratingCount)
                },
                style = MaterialTheme.typography.bodyMedium,
            )
        }
        HorizontalDivider(Modifier.padding(top = Spacing.sm), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
        company.fields.forEach { field -> FieldRow(field, onClick = { onField(field) }, onSchedule = { onSchedule(field) }) }
        TextButton(onClick = onAddField, modifier = Modifier.padding(horizontal = Spacing.sm, vertical = Spacing.xs)) {
            Icon(Icons.Outlined.Add, null, Modifier.size(18.dp))
            Spacer(Modifier.width(6.dp))
            Text(stringResource(R.string.owner_add_field))
        }
    }
}

@Composable
private fun FieldRow(field: FieldInfo, onClick: () -> Unit, onSchedule: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().clickable(onClick = onClick).padding(start = Spacing.lg, end = Spacing.xs, top = 6.dp, bottom = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(Spacing.md),
    ) {
        SportBadge(field.sport, size = 36.dp)
        Column(Modifier.weight(1f)) {
            Text(field.name, style = MaterialTheme.typography.bodyLarge, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(
                stringResource(R.string.owner_field_from_price, Formatters.money(field.basePriceCents, field.currency)),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        if (!field.isActive) StatusPill(stringResource(R.string.owner_status_hidden), WarningColor)
        IconButton(onClick = onSchedule) {
            Icon(Icons.Outlined.CalendarMonth, stringResource(R.string.owner_schedule), tint = MaterialTheme.colorScheme.primary)
        }
    }
}
