package com.sportspot.app.feature.owner.insights.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.MarkChatUnread
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.sportspot.app.R
import com.sportspot.app.core.designsystem.theme.NumericStyle
import com.sportspot.app.core.designsystem.theme.StarColor
import com.sportspot.app.core.designsystem.theme.WarningColor
import com.sportspot.app.core.model.CustomerStats
import com.sportspot.app.core.model.ReviewStats
import com.sportspot.app.core.util.Formatters
import com.sportspot.app.feature.owner.newbooking.components.CustomerHistory

/** How many people played, how many were new, and the regulars (with their no-shows). */
@Composable
fun CustomersView(customers: CustomerStats, currency: String, modifier: Modifier = Modifier) {
    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            BigNumber(customers.total.toString(), stringResource(R.string.insights_customers_total), Modifier.weight(1f))
            BigNumber(customers.new.toString(), stringResource(R.string.insights_customers_new), Modifier.weight(1f))
            BigNumber(customers.returning.toString(), stringResource(R.string.insights_customers_returning), Modifier.weight(1f))
        }
        if (customers.top.isNotEmpty()) {
            Text(stringResource(R.string.insights_regulars), style = MaterialTheme.typography.titleSmall)
            customers.top.forEachIndexed { index, customer ->
                if (index > 0) HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(customer.name, style = MaterialTheme.typography.bodyLarge, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        CustomerHistory(customer)
                    }
                    Text(Formatters.money(customer.spentCents, currency), style = MaterialTheme.typography.titleSmall.merge(NumericStyle))
                }
            }
        }
    }
}

@Composable
private fun BigNumber(value: String, label: String, modifier: Modifier = Modifier) {
    Column(modifier) {
        Text(value, style = MaterialTheme.typography.headlineSmall.merge(NumericStyle))
        Text(label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

/** Rating overall and in this period, the spread of stars, and what still needs a reply. */
@Composable
fun ReviewsView(reviews: ReviewStats, onOpenReviews: () -> Unit, modifier: Modifier = Modifier) {
    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        if (reviews.ratingCount == 0) {
            Text(stringResource(R.string.insights_no_reviews), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            return@Column
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.width(96.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(Formatters.rating(reviews.ratingAvg), style = MaterialTheme.typography.headlineMedium.merge(NumericStyle))
                    Spacer(Modifier.width(4.dp))
                    Icon(Icons.Filled.Star, null, tint = StarColor, modifier = Modifier.size(22.dp))
                }
                Text(
                    pluralStringResource(R.plurals.reviews_count, reviews.ratingCount, reviews.ratingCount),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            // Bars only when the star split is known (imported ratings come without one).
            if (reviews.distribution.values.sum() > 0) Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                val most = reviews.distribution.values.maxOrNull()?.takeIf { it > 0 } ?: 1
                (5 downTo 1).forEach { stars ->
                    val count = reviews.distribution[stars] ?: 0
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("$stars", style = MaterialTheme.typography.labelSmall.merge(NumericStyle), modifier = Modifier.width(14.dp))
                        ShareBar(count.toDouble() / most, Modifier.weight(1f), color = StarColor)
                        Text(
                            "$count",
                            style = MaterialTheme.typography.labelSmall.merge(NumericStyle),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.width(28.dp),
                            textAlign = androidx.compose.ui.text.style.TextAlign.End,
                        )
                    }
                }
            }
        }
        if (reviews.periodCount > 0 && reviews.periodAvg != null) {
            Text(
                pluralStringResource(R.plurals.insights_period_reviews, reviews.periodCount, reviews.periodCount, Formatters.rating(reviews.periodAvg)),
                style = MaterialTheme.typography.bodyMedium,
            )
        }
        if (reviews.awaitingReply > 0) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Outlined.MarkChatUnread, null, tint = WarningColor, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text(
                    pluralStringResource(R.plurals.insights_awaiting_reply, reviews.awaitingReply, reviews.awaitingReply),
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
        }
        reviews.latest.forEach { review ->
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("★".repeat(review.rating) + "☆".repeat(5 - review.rating), color = StarColor, style = MaterialTheme.typography.labelLarge)
                    Spacer(Modifier.width(8.dp))
                    Text(review.authorName, style = MaterialTheme.typography.labelLarge, modifier = Modifier.weight(1f))
                    if (review.ownerReply == null) {
                        Text(stringResource(R.string.insights_no_reply_yet), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                    }
                }
                review.comment?.let {
                    Text(it, style = MaterialTheme.typography.bodyMedium, maxLines = 3, overflow = TextOverflow.Ellipsis)
                }
            }
        }
        TextButton(onClick = onOpenReviews) { Text(stringResource(R.string.insights_open_reviews)) }
    }
}
