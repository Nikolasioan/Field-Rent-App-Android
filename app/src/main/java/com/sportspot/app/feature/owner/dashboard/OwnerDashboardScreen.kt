package com.sportspot.app.feature.owner.dashboard

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountBalance
import androidx.compose.material.icons.outlined.AddBusiness
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Euro
import androidx.compose.material.icons.outlined.EventBusy
import androidx.compose.material.icons.outlined.PieChart
import androidx.compose.material.icons.outlined.SportsSoccer
import androidx.compose.material.icons.outlined.Star
import androidx.compose.material.icons.outlined.Today
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sportspot.app.R
import com.sportspot.app.feature.notifications.bell.NotificationBell
import com.sportspot.app.core.designsystem.components.banner.AlertBanner
import com.sportspot.app.core.designsystem.components.booking.BookingCard
import com.sportspot.app.core.designsystem.components.section.SectionHeader
import com.sportspot.app.core.designsystem.components.stat.StatCard
import com.sportspot.app.core.designsystem.components.state.EmptyState
import com.sportspot.app.core.designsystem.components.state.ErrorState
import com.sportspot.app.core.designsystem.components.state.LoadingState
import com.sportspot.app.core.designsystem.layout.Layout
import com.sportspot.app.core.designsystem.theme.Spacing
import com.sportspot.app.core.designsystem.theme.StarColor
import com.sportspot.app.core.designsystem.theme.SuccessColor
import com.sportspot.app.core.designsystem.theme.WarningColor
import com.sportspot.app.core.model.CompanyDetail
import com.sportspot.app.core.model.Dashboard
import com.sportspot.app.core.util.Formatters
import com.sportspot.app.feature.auth.components.VerifyEmailBanner
import com.sportspot.app.feature.owner.components.CompanySwitcher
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
    viewModel: OwnerDashboardViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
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
            company == null || state.loading && state.dashboard == null -> LoadingState()
            else -> PullToRefreshBox(
                isRefreshing = state.refreshing,
                onRefresh = viewModel::refresh,
                modifier = Modifier.fillMaxSize(),
            ) {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = Layout.gutter, vertical = Spacing.screen),
                    verticalArrangement = Arrangement.spacedBy(Spacing.md),
                ) {
                    item { Alerts(company, onEditVenue, onAddField) }
                    state.dashboard?.let { stats -> item { StatsGrid(stats, onReviews = { onReviews(company.id) }) } }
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
                        BookingCard(booking, onClick = { onBookingClick(booking.id) }, showCustomer = true)
                    }
                }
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
private fun StatsGrid(stats: Dashboard, onReviews: () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(Spacing.md)) {
        Row(horizontalArrangement = Arrangement.spacedBy(Spacing.md)) {
            StatCard(
                label = stringResource(R.string.owner_stat_today),
                value = stats.todayBookings.toString(),
                icon = Icons.Outlined.Today,
                modifier = Modifier.weight(1f),
            )
            StatCard(
                label = stringResource(R.string.owner_stat_week),
                value = stats.upcomingWeek.toString(),
                icon = Icons.Outlined.CalendarMonth,
                modifier = Modifier.weight(1f),
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(Spacing.md)) {
            StatCard(
                label = stringResource(R.string.owner_stat_revenue),
                value = Formatters.money(stats.revenueMonthCents, stats.currency),
                icon = Icons.Outlined.Euro,
                accent = SuccessColor,
                caption = pluralStringResource(R.plurals.owner_stat_bookings_month, stats.bookingsMonth, stats.bookingsMonth),
                modifier = Modifier.weight(1f),
            )
            StatCard(
                label = stringResource(R.string.owner_stat_occupancy),
                value = "${stats.occupancyWeekPercent.roundToInt()}%",
                icon = Icons.Outlined.PieChart,
                caption = stringResource(R.string.owner_stat_occupancy_caption),
                modifier = Modifier.weight(1f),
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(Spacing.md)) {
            StatCard(
                label = stringResource(R.string.owner_stat_rating),
                value = if (stats.ratingCount == 0) "–" else Formatters.rating(stats.ratingAvg),
                icon = Icons.Outlined.Star,
                accent = StarColor,
                caption = pluralStringResource(R.plurals.reviews_count, stats.ratingCount, stats.ratingCount),
                modifier = Modifier.weight(1f).clip(MaterialTheme.shapes.large).clickable(onClick = onReviews),
            )
            StatCard(
                label = stringResource(R.string.owner_stat_cancellations),
                value = stats.cancellationsMonth.toString(),
                icon = Icons.Outlined.EventBusy,
                accent = MaterialTheme.colorScheme.error,
                caption = stringResource(R.string.owner_stat_this_month),
                modifier = Modifier.weight(1f),
            )
        }
    }
}
