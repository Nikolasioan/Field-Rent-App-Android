package com.sportspot.app.feature.owner.venues

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.outlined.AddBusiness
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sportspot.app.R
import com.sportspot.app.core.designsystem.components.state.EmptyState
import com.sportspot.app.core.designsystem.components.state.ErrorState
import com.sportspot.app.core.designsystem.components.state.SkeletonList
import com.sportspot.app.core.designsystem.components.state.VenueCardSkeleton
import com.sportspot.app.core.designsystem.layout.AdaptiveGutter
import com.sportspot.app.core.designsystem.layout.Layout
import com.sportspot.app.core.designsystem.layout.cardColumns
import com.sportspot.app.core.designsystem.layout.cardRows
import com.sportspot.app.core.designsystem.theme.Spacing
import com.sportspot.app.feature.owner.venues.components.VenueCard

@Composable
fun OwnerVenuesScreen(
    onCreateVenue: () -> Unit,
    onEditVenue: (String) -> Unit,
    onReviews: (String) -> Unit,
    onAddField: (companyId: String) -> Unit,
    onEditField: (companyId: String, fieldId: String) -> Unit,
    onSchedule: (companyId: String, fieldId: String) -> Unit,
    viewModel: OwnerVenuesViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    Scaffold(
        topBar = { TopAppBar(title = { Text(stringResource(R.string.owner_venues_title), style = MaterialTheme.typography.headlineSmall) }) },
        floatingActionButton = {
            if (!state.companies.isNullOrEmpty()) {
                ExtendedFloatingActionButton(
                    onClick = onCreateVenue,
                    icon = { Icon(Icons.Filled.Add, null) },
                    text = { Text(stringResource(R.string.owner_add_venue)) },
                )
            }
        },
        contentWindowInsets = WindowInsets(0.dp),
    ) { padding ->
        val companies = state.companies
        val error = state.error
        PullToRefreshBox(
            isRefreshing = state.refreshing,
            onRefresh = viewModel::refresh,
            modifier = Modifier.fillMaxSize().padding(padding),
        ) {
            when {
                companies == null && error != null -> ErrorState(error, viewModel::refresh)
                companies == null -> SkeletonList(count = 2) { VenueCardSkeleton() }
                companies.isEmpty() -> LazyColumn(Modifier.fillMaxSize()) {
                    item {
                        EmptyState(
                            icon = Icons.Outlined.AddBusiness,
                            title = stringResource(R.string.owner_no_venue_title),
                            message = stringResource(R.string.owner_no_venue_message),
                            actionLabel = stringResource(R.string.owner_add_venue),
                            onAction = onCreateVenue,
                        )
                    }
                }
                else -> AdaptiveGutter(maxContentWidth = Layout.MaxGridWidth) {
                    BoxWithConstraints(Modifier.fillMaxSize()) {
                        val columns = cardColumns(maxWidth - Layout.gutter * 2, Spacing.lg)
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(start = Layout.gutter, end = Layout.gutter, top = Spacing.sm, bottom = 96.dp),
                            verticalArrangement = Arrangement.spacedBy(Spacing.lg),
                        ) {
                            cardRows(companies, columns, key = { it.id }, spacing = Spacing.lg) { company ->
                                VenueCard(
                                    company = company,
                                    onEdit = { onEditVenue(company.id) },
                                    onReviews = { onReviews(company.id) },
                                    onAddField = { onAddField(company.id) },
                                    onField = { onEditField(company.id, it.id) },
                                    onSchedule = { onSchedule(company.id, it.id) },
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
