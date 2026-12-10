package com.sportspot.app.core.designsystem.components.promotion

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.LocalOffer
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.sportspot.app.R
import com.sportspot.app.core.designsystem.theme.DealText
import com.sportspot.app.core.designsystem.theme.NumericStyle
import com.sportspot.app.core.util.Formatters

/**
 * The money part of a booking: the price before the discount, the discount with what gave it, and
 * the total. Without a discount, only the total.
 */
@Composable
fun PriceBreakdown(
    priceCents: Int,
    discountCents: Int,
    currency: String,
    promotionName: String?,
    modifier: Modifier = Modifier,
    totalColor: Color = MaterialTheme.colorScheme.onSurface,
) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(6.dp)) {
        if (discountCents > 0) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    stringResource(R.string.price_before_discount),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f),
                )
                Text(
                    Formatters.money(priceCents + discountCents, currency),
                    style = MaterialTheme.typography.bodyMedium.merge(NumericStyle),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Outlined.LocalOffer, null, Modifier.size(16.dp), tint = DealText)
                Spacer(Modifier.width(6.dp))
                Text(
                    promotionName?.let { stringResource(R.string.price_discount_named, it) } ?: stringResource(R.string.price_discount),
                    style = MaterialTheme.typography.bodyMedium,
                    color = DealText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                Text(
                    "−" + Formatters.money(discountCents, currency),
                    style = MaterialTheme.typography.bodyMedium.merge(NumericStyle),
                    color = DealText,
                )
            }
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(stringResource(R.string.checkout_total), style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
            Text(
                Formatters.money(priceCents, currency),
                style = MaterialTheme.typography.headlineSmall.merge(NumericStyle),
                color = totalColor,
            )
        }
    }
}
