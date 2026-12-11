package com.sportspot.app.feature.owner.dashboard

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountBalance
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.AddBusiness
import androidx.compose.material.icons.outlined.Euro
import androidx.compose.material.icons.outlined.Insights
import androidx.compose.material.icons.outlined.LocalOffer
import androidx.compose.material.icons.outlined.MarkChatUnread
import androidx.compose.material.icons.outlined.Payments
import androidx.compose.material.icons.outlined.PieChart
import androidx.compose.material.icons.outlined.SportsSoccer
import androidx.compose.material.icons.outlined.Star
import androidx.compose.material.icons.outlined.Today
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sportspot.app.R
import com.sportspot.app.core.designsystem.components.banner.AlertBanner
import com.sportspot.app.core.designsystem.components.booking.BookingCard
import com.sportspot.app.core.designsystem.components.button.SecondaryButton
import com.sportspot.app.core.designsystem.components.section.SectionHeader
import com.sportspot.app.core.designsystem.components.stat.StatCard
import com.sportspot.app.core.designsystem.components.state.DashboardSkeleton
import com.sportspot.app.core.designsystem.components.state.EmptyState
import com.sportspot.app.core.designsystem.components.state.ErrorState
import com.sportspot.app.core.designsystem.layout.Layout
import com.sportspot.app.core.designsystem.theme.DealText
import com.sportspot.app.core.designsystem.theme.Spacing
import com.sportspot.app.core.designsystem.theme.StarColor
import com.sportspot.app.core.designsystem.theme.SuccessColor
import com.sportspot.app.core.designsystem.theme.WarningColor
import com.sportspot.app.core.model.CompanyDetail
import com.sportspot.app.core.model.TodaySummary
import com.sportspot.app.core.util.Formatters
import com.sportspot.app.feature.auth.components.VerifyEmailBanner
import com.sportspot.app.feature.notifications.bell.NotificationBell
import com.sportspot.app.feature.owner.components.CompanySwitcher
import com.sportspot.app.feature.owner.dashboard.components.ActionRow
import com.sportspot.app.feature.owner.dashboard.components.UnpaidSheet
import com.sportspot.app.feature.owner.insights.InsightsContent
import com.sportspot.app.feature.owner.insights.InsightsViewModel
import com.sportspot.app.feature.owner.insights.components.PromotionLinks
import kotlin.math.roundToInt

@Composable
fun OwnerDashboardScreen(
    onCreateVenue: () -> Unit,
    onEditVenue: (String) -> Unit,
    onAddField: (String) -> Unit,
    onOpenBookings: () -> Unit,
    onBookingClick: (String) -> Unit,
    onReviews: (String) -> Unit,
    onVerifyEmail: () -> Unit,
    onNotifications: () -> Unit,
    onNewBooking: (companyId: String) -> Unit,
    promotions: PromotionLinks,
    viewModel: OwnerDashboardViewModel = hiltViewModel(),
    insightsViewModel: InsightsViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val insights by insightsViewModel.state.collectAsStateWithLifecycle()
    val company = state.companies.selected

    Column(Modifier.fillMaxSize()) {
        TopAppBar(
            title = {
                CompanySwitcher(
                    title = stringResource(R.string.owner_dashboard_title),
                    companies = state.companies.all.orEmpty(),
                    selected = company,
                    onSelect = viewModel::select,
                )
            },
            actions = { NotificationBell(onClick = onNotifications) },
        )
        if (state.needsEmailVerification) {
            VerifyEmailBanner(
                onVerify = onVerifyEmail,
                modifier = Modifier.padding(horizontal = Layout.gutter).padding(bottom = Spacing.sm),
            )
        }
        when {
            state.companies.hasNone -> EmptyState(
                icon = Icons.Outlined.AddBusiness,
                title = stringResource(R.string.owner_no_venue_title),
                message = stringResource(R.string.owner_no_venue_message),
                actionLabel = stringResource(R.string.owner_add_venue),
                onAction = onCreateVenue,
            )
            state.error != null && state.dashboard == null -> ErrorState(state.error!!, viewModel::refresh)
            company == null || state.loading && state.dashboard == null -> DashboardSkeleton()
            else -> Column(Modifier.fillMaxSize()) {
                ViewSwitcher(state.view, viewModel::showView)
                when (state.view) {
                    DashboardView.INSIGHTS -> InsightsContent(
                        state = insights,
                        viewModel = insightsViewModel,
                        onOpenReviews = onReviews,
                        onOpenUnpaid = viewModel::openUnpaid,
                        promotionsCard = promotions.card,
                    )
                    DashboardView.TODAY -> PullToRefreshBox(
                        isRefreshing = state.refreshing,
                        onRefresh = viewModel::refresh,
                        modifier = Modifier.fillMaxSize(),
                    ) {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(horizontal = Layout.gutter, vertical = Spacing.md),
                            verticalArrangement = Arrangement.spacedBy(Spacing.md),
                        ) {
                            item { Alerts(company, onEditVenue, onAddField) }
                            state.dashboard?.let { stats ->
                                item { TodayStats(stats) }
                                item {
                                    ToDo(
                                        stats = stats,
                                        onCollect = viewModel::openUnpaid,
                                        onReviews = { onReviews(company.id) },
                                    )
                                }
                            }
                            item {
                                SectionHeader(
                                    title = stringResource(R.string.owner_today),
                                    actionLabel = stringResource(R.string.action_see_all),
                                    onAction = onOpenBookings,
                                    modifier = Modifier.padding(top = Spacing.sm),
                                )
                            }
                            if (state.today.isEmpty()) {
                                item {
                                    Text(
                                        stringResource(R.string.owner_today_empty),
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                            items(state.today, key = { it.id }) { booking ->
                                BookingCard(booking, onClick = { onBookingClick(booking.id) }, showCustomer = true, showDate = false)
                            }
                            if (company.fields.any { it.isActive }) {
                                item {
                                    SecondaryButton(
                                        text = stringResource(R.string.owner_new_booking),
                                        onClick = { onNewBooking(company.id) },
                                        icon = Icons.Outlined.Add,
                                    )
                                }
                                item(key = "promotions") {
                                    ActionRow(
                                        icon = Icons.Outlined.LocalOffer,
                                        tint = DealText,
                                        title = stringResource(R.string.promo_title),
                                        subtitle = stringResource(R.string.dashboard_promotions_hint),
                                        onClick = { promotions.onOpenAll(company.id) },
                                        modifier = Modifier.padding(top = Spacing.sm),
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (state.unpaidOpen) {
        UnpaidSheet(
            bookings = state.unpaid,
            payingId = state.payingId,
            onDismiss = viewModel::closeUnpaid,
            onMarkPaid = viewModel::markPaid,
            onOpen = { id ->
                viewModel.closeUnpaid()
                onBookingClick(id)
            },
        )
    }
}

@Composable
private fun ViewSwitcher(view: DashboardView, onSelect: (DashboardView) -> Unit) {
    val views = DashboardView.entries
    SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth().padding(horizontal = Layout.gutter).padding(bottom = Spacing.xs)) {
        views.forEachIndexed { index, v ->
            SegmentedButton(
                selected = v == view,
                onClick = { onSelect(v) },
                shape = SegmentedButtonDefaults.itemShape(index, views.size),
                icon = {
                    Icon(
                        if (v == DashboardView.TODAY) Icons.Outlined.Today else Icons.Outlined.Insights,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                },
            ) {
                Text(stringResource(if (v == DashboardView.TODAY) R.string.dashboard_view_today else R.string.dashboard_view_insights))
            }
        }
    }
}

@Composable
private fun Alerts(company: CompanyDetail, onEditVenue: (String) -> Unit, onAddField: (String) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(Spacing.md)) {
        if (!company.isActive) {
            AlertBanner(
                icon = Icons.Outlined.VisibilityOff,
                title = stringResource(R.string.owner_alert_hidden_title),
                message = stringResource(R.string.owner_alert_hidden_message),
                color = WarningColor,
                actionLabel = stringResource(R.string.owner_alert_hidden_action),
                onAction = { onEditVenue(company.id) },
            )
        }
        if (company.fields.isEmpty()) {
            AlertBanner(
                icon = Icons.Outlined.SportsSoccer,
                title = stringResource(R.string.owner_alert_no_fields_title),
                message = stringResource(R.string.owner_alert_no_fields_message),
                color = MaterialTheme.colorScheme.primary,
                actionLabel = stringResource(R.string.owner_add_field),
                onAction = { onAddField(company.id) },
            )
        }
        if (company.allowOnlinePayment && !company.stripeChargesEnabled) {
            AlertBanner(
                icon = Icons.Outlined.AccountBalance,
                title = stringResource(R.string.owner_alert_payments_title),
                message = stringResource(R.string.owner_alert_payments_message),
                color = WarningColor,
                actionLabel = stringResource(R.string.owner_alert_payments_action),
                onAction = { onEditVenue(company.id) },
            )
        }
    }
}

@Composable
private fun TodayStats(stats: TodaySummary) {
    Column(verticalArrangement = Arrangement.spacedBy(Spacing.md)) {
        // Same height side by side, whatever the captions.
        Row(Modifier.height(IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(Spacing.md)) {
            StatCard(
                label = stringResource(R.string.owner_stat_today),
                value = stats.todayBookings.toString(),
                icon = Icons.Outlined.Today,
                caption = pluralStringResource(R.plurals.dashboard_next_7_days, stats.upcomingWeek, stats.upcomingWeek),
                modifier = Modifier.weight(1f).fillMaxHeight(),
            )
            StatCard(
                label = stringResource(R.string.dashboard_revenue_today),
                value = Formatters.money(stats.todayRevenueCents, stats.currency),
                icon = Icons.Outlined.Euro,
                accent = SuccessColor,
                modifier = Modifier.weight(1f).fillMaxHeight(),
            )
        }
        // Same height side by side, whatever the captions.
        Row(Modifier.height(IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(Spacing.md)) {
            StatCard(
                label = stringResource(R.string.dashboard_full_today),
                value = "${stats.todayOccupancyPercent.roundToInt()}%",
                icon = Icons.Outlined.PieChart,
                caption = pluralStringResource(R.plurals.dashboard_free_slots, stats.todayFreeSlots, stats.todayFreeSlots),
                modifier = Modifier.weight(1f).fillMaxHeight(),
            )
            StatCard(
                label = stringResource(R.string.owner_stat_rating),
                value = if (stats.ratingCount == 0) "–" else Formatters.rating(stats.ratingAvg),
                icon = Icons.Outlined.Star,
                accent = StarColor,
                caption = pluralStringResource(R.plurals.reviews_count, stats.ratingCount, stats.ratingCount),
                modifier = Modifier.weight(1f).fillMaxHeight(),
            )
        }
    }
}

/** What needs the owner now: money to collect and reviews waiting for a reply. */
@Composable
private fun ToDo(stats: TodaySummary, onCollect: () -> Unit, onReviews: () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
        if (stats.toCollectCount > 0) {
            ActionRow(
                icon = Icons.Outlined.Payments,
                tint = WarningColor,
                title = stringResource(R.string.dashboard_to_collect, Formatters.money(stats.toCollectCents, stats.currency)),
                subtitle = pluralStringResource(R.plurals.dashboard_to_collect_from, stats.toCollectCount, stats.toCollectCount),
                onClick = onCollect,
            )
        }
        if (stats.reviewsAwaitingReply > 0) {
            ActionRow(
                icon = Icons.Outlined.MarkChatUnread,
                tint = MaterialTheme.colorScheme.primary,
                title = pluralStringResource(R.plurals.dashboard_reviews_waiting, stats.reviewsAwaitingReply, stats.reviewsAwaitingReply),
                subtitle = stringResource(R.string.dashboard_reviews_waiting_hint),
                onClick = onReviews,
            )
        }
    }
}
