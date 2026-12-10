package com.sportspot.app.feature.owner.insights.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sportspot.app.R
import com.sportspot.app.core.designsystem.layout.Layout
import com.sportspot.app.core.model.Insights
import com.sportspot.app.core.model.PromotionResult
import com.sportspot.app.core.util.Formatters
import com.sportspot.app.feature.owner.promotions.PromotionResultsViewModel
import com.sportspot.app.feature.owner.promotions.components.HoursComparisonView
import com.sportspot.app.feature.owner.promotions.components.color
import com.sportspot.app.feature.owner.promotions.components.icon
import com.sportspot.app.feature.owner.promotions.components.verdictTitle
import java.time.LocalDate

private const val SHOWN = 3

/** Where the dashboard's promotion links go; [card] is the card for one period of insights. */
@Stable
class PromotionLinks(
    val onOpen: (promotionId: String) -> Unit,
    val onOpenAll: (companyId: String) -> Unit,
    val onCreate: (companyId: String) -> Unit,
) {
    val card: @Composable (Insights, String) -> Unit = { insights, companyId ->
        PromotionsInsightsCard(insights, companyId, onOpen, onOpenAll, onCreate, Modifier.padding(horizontal = Layout.gutter))
    }
}

/**
 * "Did the discounts pay off?" for the period on screen: each promotion's verdict, what it earned
 * and gave away, and for deals how full their hours got. Taps open the full results.
 */
@Composable
fun PromotionsInsightsCard(
    insights: Insights,
    companyId: String,
    onOpen: (promotionId: String) -> Unit,
    onOpenAll: (companyId: String) -> Unit,
    onCreate: (companyId: String) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: PromotionResultsViewModel = hiltViewModel(),
) {
    val currency = insights.currency
    LaunchedEffect(companyId, insights.start, insights.end) {
        viewModel.show(companyId, LocalDate.parse(insights.start), LocalDate.parse(insights.end))
    }
    val state by viewModel.state.collectAsStateWithLifecycle()
    val results = state.results

    InsightCard(stringResource(R.string.insights_promotions), modifier, subtitle = stringResource(R.string.insights_promotions_hint)) {
        when {
            results == null && state.failed -> Text(
                stringResource(R.string.insights_promotions_failed),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            results == null -> LinearProgressIndicator(Modifier.fillMaxWidth())
            results.isEmpty() -> {
                Text(stringResource(R.string.insights_promotions_empty), style = MaterialTheme.typography.bodyMedium)
                TextButton(onClick = { onCreate(companyId) }, modifier = Modifier.align(Alignment.End)) {
                    Text(stringResource(R.string.promo_new))
                }
            }
            else -> {
                results.take(SHOWN).forEachIndexed { index, result ->
                    if (index > 0) HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    ResultRow(result, currency, onClick = { onOpen(result.promotion.id) })
                }
                TextButton(onClick = { onOpenAll(companyId) }, modifier = Modifier.align(Alignment.End)) {
                    Text(
                        if (results.size > SHOWN) {
                            pluralStringResource(R.plurals.insights_promotions_all, results.size, results.size)
                        } else {
                            stringResource(R.string.insights_promotions_manage)
                        },
                    )
                }
            }
        }
    }
}

@Composable
private fun ResultRow(result: PromotionResult, currency: String, onClick: () -> Unit) {
    val verdict = result.verdict
    Column(
        Modifier
            .fillMaxWidth()
            .clickable(role = Role.Button, onClick = onClick)
            .padding(vertical = 4.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(result.promotion.name, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(verdict.icon, null, tint = verdict.color, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(verdictTitle(verdict), style = MaterialTheme.typography.labelLarge, color = verdict.color)
                }
            }
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Text(
            stringResource(
                R.string.insights_promotion_line,
                pluralStringResource(R.plurals.promo_bookings, result.bookings, result.bookings),
                Formatters.money(result.revenueCents, currency),
                Formatters.money(result.discountCents, currency),
            ),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        result.hours?.takeIf { it.hasBefore }?.let { HoursComparisonView(it, currency, compact = true) }
    }
}
