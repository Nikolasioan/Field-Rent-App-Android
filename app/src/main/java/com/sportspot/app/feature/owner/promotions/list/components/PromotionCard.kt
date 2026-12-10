package com.sportspot.app.feature.owner.promotions.list.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ConfirmationNumber
import androidx.compose.material.icons.outlined.LocalOffer
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.sportspot.app.R
import com.sportspot.app.core.designsystem.components.promotion.discountLabel
import com.sportspot.app.core.designsystem.components.promotion.whenLabel
import com.sportspot.app.core.designsystem.theme.DealText
import com.sportspot.app.core.designsystem.theme.NumericStyle
import com.sportspot.app.core.designsystem.theme.Spacing
import com.sportspot.app.core.model.Promotion
import com.sportspot.app.core.model.PromotionKind
import com.sportspot.app.core.model.PromotionState
import com.sportspot.app.core.util.Formatters
import com.sportspot.app.feature.owner.promotions.components.PromotionStatePill
import java.time.LocalDate

/** One promotion in the list: what it takes off, when, its code, and how much it has been used. */
@Composable
fun PromotionCard(promotion: Promotion, currency: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val finished = promotion.state == PromotionState.ENDED || promotion.state == PromotionState.USED_UP
    Card(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    ) {
        Row(Modifier.padding(Spacing.lg), verticalAlignment = Alignment.Top) {
            Box(
                Modifier
                    .size(40.dp)
                    .background(DealText.copy(alpha = 0.12f), MaterialTheme.shapes.medium)
                    .alpha(if (finished) 0.5f else 1f),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    if (promotion.kind == PromotionKind.DEAL) Icons.Outlined.LocalOffer else Icons.Outlined.ConfirmationNumber,
                    null,
                    tint = DealText,
                    modifier = Modifier.size(22.dp),
                )
            }
            Spacer(Modifier.width(Spacing.md))
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        promotion.name,
                        style = MaterialTheme.typography.titleSmall,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false),
                    )
                    Spacer(Modifier.width(Spacing.sm))
                    PromotionStatePill(promotion.state)
                }
                Text(
                    discountLabel(promotion, currency, perSlot = promotion.kind == PromotionKind.DEAL) + " · " + whenLabel(promotion),
                    style = MaterialTheme.typography.bodyMedium,
                )
                promotion.code?.let { code ->
                    Text(
                        code,
                        style = MaterialTheme.typography.labelLarge.merge(NumericStyle),
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
                Text(
                    usageLine(promotion, currency),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

/** "12 bookings · €384 earned" plus when it starts or ends, if that's useful to know at a glance. */
@Composable
private fun usageLine(p: Promotion, currency: String): String {
    val parts = buildList {
        add(
            if (p.maxUses != null) {
                stringResource(R.string.promo_uses_of, p.uses, p.maxUses)
            } else {
                pluralStringResource(R.plurals.promo_uses, p.uses, p.uses)
            },
        )
        if (p.revenueCents > 0) add(stringResource(R.string.promo_earned, Formatters.money(p.revenueCents, currency)))
        when (p.state) {
            PromotionState.SCHEDULED -> add(stringResource(R.string.promo_starts_on, Formatters.longDay(LocalDate.parse(p.startsOn))))
            PromotionState.RUNNING, PromotionState.PAUSED -> p.endsOn?.let {
                add(stringResource(R.string.deal_until, Formatters.longDay(LocalDate.parse(it))))
            }
            else -> Unit
        }
    }
    return parts.joinToString(" · ")
}
