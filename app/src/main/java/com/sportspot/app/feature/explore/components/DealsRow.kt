package com.sportspot.app.feature.explore.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocalOffer
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.sportspot.app.R
import com.sportspot.app.core.designsystem.components.company.CompanyCard
import com.sportspot.app.core.designsystem.layout.Layout
import com.sportspot.app.core.designsystem.theme.DealText
import com.sportspot.app.core.designsystem.theme.Spacing
import com.sportspot.app.core.model.CompanySummary

/** "Deals near you": a swipeable row of venues with a running deal, above the full list. */
@Composable
fun DealsRow(
    deals: List<CompanySummary>,
    onCompanyClick: (String) -> Unit,
    onToggleFavorite: (CompanySummary) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
        Row(Modifier.padding(horizontal = Layout.gutter), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Filled.LocalOffer, null, Modifier.size(20.dp), tint = DealText)
            Spacer(Modifier.width(8.dp))
            Column {
                Text(
                    stringResource(R.string.explore_deals_title),
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.semantics { heading() },
                )
                Text(
                    stringResource(R.string.explore_deals_hint),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        LazyRow(
            contentPadding = PaddingValues(horizontal = Layout.gutter),
            horizontalArrangement = Arrangement.spacedBy(Spacing.md),
        ) {
            items(deals, key = { "deal-${it.id}" }) { company ->
                CompanyCard(
                    company = company.copy(recommendation = null),
                    onClick = { onCompanyClick(company.id) },
                    onToggleFavorite = { onToggleFavorite(company) },
                    modifier = Modifier.width(280.dp),
                )
            }
        }
    }
}
