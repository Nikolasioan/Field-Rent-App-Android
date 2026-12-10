package com.sportspot.app.feature.company.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.sportspot.app.R
import com.sportspot.app.core.designsystem.components.promotion.DealBadge
import com.sportspot.app.core.designsystem.components.promotion.discountLabel
import com.sportspot.app.core.designsystem.components.promotion.whenLabel
import com.sportspot.app.core.designsystem.theme.Spacing
import com.sportspot.app.core.model.Deal
import com.sportspot.app.core.model.FieldInfo
import com.sportspot.app.core.util.Formatters
import java.time.LocalDate

/** The venue's running deals: what, when, where, and the small print in plain words. */
@Composable
fun DealsCard(deals: List<Deal>, fields: List<FieldInfo>, currency: String, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    ) {
        Column(Modifier.padding(Spacing.lg), verticalArrangement = Arrangement.spacedBy(Spacing.md)) {
            deals.forEachIndexed { index, deal ->
                if (index > 0) HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                Row(verticalAlignment = Alignment.Top) {
                    DealBadge(deal, currency, compact = true, modifier = Modifier.padding(top = 2.dp))
                    Spacer(Modifier.width(Spacing.md))
                    Column(Modifier.weight(1f)) {
                        Text(deal.name, style = MaterialTheme.typography.titleSmall)
                        Text(
                            discountLabel(deal, currency, perSlot = true) + " · " + whenLabel(deal),
                            style = MaterialTheme.typography.bodyMedium,
                        )
                        Text(
                            smallPrint(deal, fields),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
            Text(
                stringResource(R.string.deal_applied_automatically),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun smallPrint(deal: Deal, fields: List<FieldInfo>): String {
    val parts = mutableListOf<String>()
    val names = deal.fieldIds?.let { ids -> fields.filter { it.id in ids }.map { it.name } }
    parts += if (names.isNullOrEmpty()) stringResource(R.string.deal_all_fields) else names.joinToString(", ")
    deal.minMinutes?.let { parts += stringResource(R.string.deal_min_length, Formatters.duration(it.toLong())) }
    if (deal.newCustomersOnly) parts += stringResource(R.string.deal_first_booking)
    deal.endsOn?.let { parts += stringResource(R.string.deal_until, Formatters.longDay(LocalDate.parse(it))) }
    return parts.joinToString(" · ")
}
