package com.sportspot.app.feature.owner.bookings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.outlined.EventAvailable
import androidx.compose.material.icons.outlined.EventBusy
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sportspot.app.R
import com.sportspot.app.core.designsystem.components.booking.BookingCard
import com.sportspot.app.core.designsystem.components.chip.SelectableChip
import com.sportspot.app.core.designsystem.components.datestrip.DateStrip
import com.sportspot.app.core.designsystem.components.sport.icon
import com.sportspot.app.core.designsystem.components.state.EmptyState
import com.sportspot.app.core.designsystem.components.state.ErrorState
import com.sportspot.app.core.designsystem.layout.Layout
import com.sportspot.app.core.designsystem.theme.Spacing
import com.sportspot.app.core.util.Formatters
import com.sportspot.app.feature.owner.components.CompanySwitcher
import java.time.LocalDate

@Composable
fun OwnerBookingsScreen(
    onBookingClick: (String) -> Unit,
    onNewBooking: (companyId: String, fieldId: String?, date: LocalDate) -> Unit,
    viewModel: OwnerBookingsViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    CompanySwitcher(
                        title = stringResource(R.string.owner_bookings_title),
                        companies = state.companies.all.orEmpty(),
                        selected = state.companies.selected,
                        onSelect = viewModel::select,
                    )
                },
            )
        },
        floatingActionButton = {
            if (state.fields.any { it.isActive }) {
                ExtendedFloatingActionButton(
                    onClick = {
                        state.companies.selected?.let { company ->
                            onNewBooking(company.id, state.fieldFilter, maxOf(state.selectedDate, state.today))
                        }
                    },
                    icon = { Icon(Icons.Filled.Add, contentDescription = null) },
                    text = { Text(stringResource(R.string.owner_new_booking)) },
                )
            }
        },
        contentWindowInsets = WindowInsets(0.dp),
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding)) {
            if (state.dates.isNotEmpty()) {
                DateStrip(dates = state.dates, selected = state.selectedDate, onSelect = viewModel::selectDate)
            }
            LazyRow(
                contentPadding = PaddingValues(horizontal = Layout.gutter, vertical = Spacing.sm),
                horizontalArrangement = Arrangement.spacedBy(Spacing.sm),
            ) {
                item {
                    SelectableChip(
                        label = stringResource(R.string.owner_all_fields),
                        selected = state.fieldFilter == null,
                        onClick = { viewModel.selectField(null) },
                    )
                }
                items(state.fields, key = { it.id }) { field ->
                    SelectableChip(
                        label = field.name,
                        selected = state.fieldFilter == field.id,
                        onClick = { viewModel.selectField(field.id) },
                        icon = field.sport.icon,
                    )
                }
                item {
                    SelectableChip(
                        label = stringResource(R.string.owner_show_cancelled),
                        selected = state.showCancelled,
                        onClick = viewModel::toggleCancelled,
                        icon = Icons.Outlined.EventBusy,
                    )
                }
            }
            // Pull to refresh shows its own indicator; the thin bar is for day and field changes.
            var pulled by remember { mutableStateOf(false) }
            LaunchedEffect(state.loading) { if (!state.loading) pulled = false }
            if (state.loading && !pulled) LinearProgressIndicator(Modifier.fillMaxWidth().padding(horizontal = Layout.gutter))
            val error = state.error
            PullToRefreshBox(
                isRefreshing = pulled && state.loading,
                onRefresh = {
                    pulled = true
                    viewModel.load()
                },
                modifier = Modifier.fillMaxSize(),
            ) {
            when {
                error != null && state.bookings.isEmpty() -> ErrorState(error, viewModel::load)
                !state.loading && state.bookings.isEmpty() -> EmptyState(
                    icon = Icons.Outlined.EventAvailable,
                    title = stringResource(R.string.owner_bookings_empty_title),
                    message = stringResource(R.string.owner_bookings_empty_message, Formatters.longDay(state.selectedDate)),
                    // Scrolls, and clears the "New booking" button, on short screens and with large text.
                    modifier = Modifier.verticalScroll(rememberScrollState()).padding(bottom = 72.dp),
                )
                else -> LazyColumn(
                    contentPadding = PaddingValues(start = Layout.gutter, end = Layout.gutter, top = Spacing.sm, bottom = 96.dp),
                    verticalArrangement = Arrangement.spacedBy(Spacing.md),
                ) {
                    item {
                        Text(
                            pluralStringResource(R.plurals.owner_bookings_count, state.bookings.size, state.bookings.size),
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    items(state.bookings, key = { it.id }) { booking ->
                        BookingCard(
                            booking,
                            onClick = { onBookingClick(booking.id) },
                            showCustomer = true,
                            showDate = false,
                            modifier = Modifier.animateItem(),
                        )
                    }
                }
            }
            }
        }
    }
}
