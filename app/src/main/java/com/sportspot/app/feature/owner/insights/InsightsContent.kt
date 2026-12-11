package com.sportspot.app.feature.owner.insights

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.EventAvailable
import androidx.compose.material.icons.outlined.Insights
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import com.sportspot.app.R
import com.sportspot.app.core.designsystem.components.banner.AlertBanner
import com.sportspot.app.core.designsystem.components.state.EmptyState
import com.sportspot.app.core.designsystem.components.state.ErrorState
import com.sportspot.app.core.designsystem.components.state.LoadingState
import com.sportspot.app.core.designsystem.layout.Layout
import com.sportspot.app.core.designsystem.theme.Spacing
import com.sportspot.app.core.model.Insights
import com.sportspot.app.core.model.InsightsPeriod
import com.sportspot.app.core.util.Formatters
import com.sportspot.app.feature.owner.insights.components.BusyHoursHeatmap
import com.sportspot.app.feature.owner.insights.components.ChannelsView
import com.sportspot.app.feature.owner.insights.components.CustomRangePicker
import com.sportspot.app.feature.owner.insights.components.CustomersView
import com.sportspot.app.feature.owner.insights.components.FieldRanking
import com.sportspot.app.feature.owner.insights.components.InsightCard
import com.sportspot.app.feature.owner.insights.components.MetricCard
import com.sportspot.app.feature.owner.insights.components.PaymentsBreakdownView
import com.sportspot.app.feature.owner.insights.components.PeriodBar
import com.sportspot.app.feature.owner.insights.components.RevenueChart
import com.sportspot.app.feature.owner.insights.components.ReviewsView
import java.time.LocalDate
import kotlin.math.roundToInt

/**
 * The venue's numbers for a period, most important first: the headline numbers with their trend,
 * revenue over time, when the fields are busy or empty, where the money is, how people book, which
 * fields earn most, who the customers are and what they say.
 */
@Composable
fun InsightsContent(
    state: InsightsUiState,
    viewModel: InsightsViewModel,
    onOpenReviews: (companyId: String) -> Unit,
    onOpenUnpaid: (() -> Unit)?,
    modifier: Modifier = Modifier,
    /** The promotions card, for this period's insights and the venue's id. */
    promotionsCard: (@Composable (Insights, String) -> Unit)? = null,
) {
    val insights = state.insights
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = Spacing.xxl),
        verticalArrangement = Arrangement.spacedBy(Spacing.md),
    ) {
        item(key = "period") {
            PeriodBar(
                period = state.period,
                insights = insights,
                custom = state.custom,
                fields = state.fields,
                fieldId = state.fieldId,
                canGoForward = state.canGoForward,
                onPeriod = viewModel::selectPeriod,
                onPrevious = viewModel::previous,
                onNext = viewModel::next,
                onCurrent = viewModel::current,
                onEditRange = viewModel::openRangePicker,
                onField = viewModel::selectField,
            )
            if (state.loading && insights != null) {
                LinearProgressIndicator(Modifier.fillMaxWidth().padding(horizontal = Layout.gutter))
            }
        }
        when {
            insights == null && state.error != null -> item { ErrorState(state.error, viewModel::refresh) }
            insights == null -> item { LoadingState() }
            else -> insightsItems(insights, state.companyId, onOpenReviews, onOpenUnpaid, promotionsCard)
        }
    }
    if (state.pickingRange) {
        CustomRangePicker(
            initial = state.shownRange ?: CustomRange.lastDays(30, LocalDate.now()),
            onDismiss = viewModel::closeRangePicker,
            onApply = viewModel::applyRange,
        )
    }
}

private fun androidx.compose.foundation.lazy.LazyListScope.insightsItems(
    insights: Insights,
    companyId: String?,
    onOpenReviews: (String) -> Unit,
    onOpenUnpaid: (() -> Unit)?,
    promotionsCard: (@Composable (Insights, String) -> Unit)?,
) {
    val s = insights.summary
    val currency = insights.currency
    val nothing = s.bookings.value == 0.0 && s.upcomingBookings == 0 && s.cancellations == 0

    item(key = "kpis") {
        androidx.compose.foundation.layout.Column(gutterPadding(), verticalArrangement = Arrangement.spacedBy(Spacing.md)) {
            Row(horizontalArrangement = Arrangement.spacedBy(Spacing.md)) {
                MetricCard(
                    label = stringResource(R.string.insights_revenue),
                    value = Formatters.money(s.revenueCents.value.roundToInt(), currency),
                    change = InsightsMath.change(s.revenueCents, higherIsBetter = true),
                    modifier = Modifier.weight(1f),
                )
                MetricCard(
                    label = stringResource(R.string.insights_bookings),
                    value = s.bookings.value.roundToInt().toString(),
                    change = InsightsMath.change(s.bookings, higherIsBetter = true),
                    modifier = Modifier.weight(1f),
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(Spacing.md)) {
                MetricCard(
                    label = stringResource(R.string.insights_occupancy),
                    value = "${s.occupancyPercent.value.roundToInt()}%",
                    change = InsightsMath.change(s.occupancyPercent, higherIsBetter = true, points = true),
                    modifier = Modifier.weight(1f),
                )
                MetricCard(
                    label = stringResource(R.string.insights_avg_booking),
                    value = Formatters.money(s.avgBookingCents.value.roundToInt(), currency),
                    change = InsightsMath.change(s.avgBookingCents, higherIsBetter = true),
                    modifier = Modifier.weight(1f),
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(Spacing.md)) {
                MetricCard(
                    label = stringResource(R.string.insights_cancellation_rate),
                    value = "${s.cancellationRatePercent.value.roundToInt()}%",
                    change = InsightsMath.change(s.cancellationRatePercent, higherIsBetter = false, points = true),
                    caption = pluralStringResource(R.plurals.insights_cancellations_caption, s.cancellations, s.cancellations, s.cancelledByPlayers),
                    modifier = Modifier.weight(1f),
                )
                MetricCard(
                    label = stringResource(R.string.insights_no_show_rate),
                    value = "${s.noShowRatePercent.value.roundToInt()}%",
                    change = InsightsMath.change(s.noShowRatePercent, higherIsBetter = false, points = true),
                    caption = pluralStringResource(R.plurals.insights_no_shows_caption, s.noShows, s.noShows),
                    modifier = Modifier.weight(1f),
                )
            }
            Text(
                stringResource(comparisonNote(insights.period, insights.isCurrent)) + " " +
                    stringResource(R.string.insights_hours_booked, s.hoursBooked.value.roundToInt()),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }

    if (insights.isCurrent && s.upcomingBookings > 0) {
        item(key = "ahead") {
            AlertBanner(
                icon = Icons.Outlined.EventAvailable,
                title = stringResource(R.string.insights_ahead_title, Formatters.money(s.upcomingRevenueCents, currency)),
                message = pluralStringResource(R.plurals.insights_ahead_message, s.upcomingBookings, s.upcomingBookings),
                color = MaterialTheme.colorScheme.primary,
                modifier = gutterPadding(),
            )
        }
    }

    if (nothing) {
        item(key = "empty") {
            EmptyState(
                icon = Icons.Outlined.Insights,
                title = stringResource(R.string.insights_empty_title),
                message = stringResource(R.string.insights_empty_message),
            )
        }
    } else {
        item(key = "revenue") {
            InsightCard(stringResource(R.string.insights_revenue_over_time), gutterPadding(), subtitle = stringResource(R.string.insights_revenue_over_time_hint)) {
                RevenueChart(insights.series, insights.granularity, currency)
            }
        }
        item(key = "heatmap") {
            InsightCard(stringResource(R.string.insights_busy_hours), gutterPadding(), subtitle = stringResource(R.string.insights_busy_hours_hint)) {
                if (insights.heatmap.isEmpty()) {
                    Text(stringResource(R.string.insights_heatmap_empty), style = MaterialTheme.typography.bodyMedium)
                } else {
                    BusyHoursHeatmap(insights.heatmap)
                }
            }
        }
        item(key = "payments") {
            InsightCard(stringResource(R.string.insights_payments), gutterPadding(), subtitle = stringResource(R.string.insights_payments_hint)) {
                PaymentsBreakdownView(insights.payments, currency, onCollect = onOpenUnpaid?.takeIf { insights.isCurrent })
            }
        }
        item(key = "channels") {
            InsightCard(stringResource(R.string.insights_channels), gutterPadding(), subtitle = stringResource(R.string.insights_channels_hint)) {
                ChannelsView(insights.channels, currency)
            }
        }
        if (promotionsCard != null && companyId != null) item(key = "promotions") { promotionsCard(insights, companyId) }
        if (insights.fieldId == null && insights.fields.size > 1) {
            item(key = "fields") {
                InsightCard(stringResource(R.string.insights_fields), gutterPadding(), subtitle = stringResource(R.string.insights_fields_hint)) {
                    FieldRanking(insights.fields, currency)
                }
            }
        }
        item(key = "customers") {
            InsightCard(stringResource(R.string.insights_customers), gutterPadding()) {
                CustomersView(insights.customers, currency)
            }
        }
    }
    item(key = "reviews") {
        InsightCard(stringResource(R.string.insights_reviews), gutterPadding()) {
            ReviewsView(insights.reviews, onOpenReviews = { companyId?.let(onOpenReviews) })
        }
    }
}

private fun comparisonNote(period: InsightsPeriod, current: Boolean): Int = when (period) {
    InsightsPeriod.WEEK -> if (current) R.string.insights_compare_week_so_far else R.string.insights_compare_week
    InsightsPeriod.MONTH -> if (current) R.string.insights_compare_month_so_far else R.string.insights_compare_month
    InsightsPeriod.QUARTER -> if (current) R.string.insights_compare_quarter_so_far else R.string.insights_compare_quarter
    InsightsPeriod.YEAR -> if (current) R.string.insights_compare_year_so_far else R.string.insights_compare_year
    InsightsPeriod.CUSTOM -> R.string.insights_compare_custom
}

@Composable
private fun gutterPadding(): Modifier = Modifier.padding(horizontal = Layout.gutter)
