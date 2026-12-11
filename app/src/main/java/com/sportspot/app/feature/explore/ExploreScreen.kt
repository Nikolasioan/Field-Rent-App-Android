package com.sportspot.app.feature.explore

import android.Manifest
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.SearchOff
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sportspot.app.R
import com.sportspot.app.core.designsystem.components.brand.BrandLockup
import com.sportspot.app.core.designsystem.components.company.CompanyCard
import com.sportspot.app.core.designsystem.components.filter.SearchField
import com.sportspot.app.core.designsystem.components.filter.SportFilterRow
import com.sportspot.app.core.designsystem.components.state.EmptyState
import com.sportspot.app.core.designsystem.components.state.ErrorState
import com.sportspot.app.core.designsystem.components.state.SkeletonList
import com.sportspot.app.core.designsystem.components.state.VenueCardSkeleton
import com.sportspot.app.core.designsystem.layout.AdaptiveGutter
import com.sportspot.app.core.designsystem.layout.Layout
import com.sportspot.app.core.designsystem.layout.cardColumns
import com.sportspot.app.core.designsystem.layout.cardRows
import com.sportspot.app.core.designsystem.theme.Spacing
import com.sportspot.app.core.ui.OnNearEnd
import com.sportspot.app.feature.auth.components.VerifyEmailBanner
import com.sportspot.app.feature.explore.components.DealsRow
import com.sportspot.app.feature.explore.components.NearMeChip
import com.sportspot.app.feature.explore.components.SortMenu
import com.sportspot.app.feature.notifications.bell.NotificationBell

@Composable
fun ExploreScreen(
    onCompanyClick: (String) -> Unit,
    onSignInRequired: () -> Unit,
    onVerifyEmail: () -> Unit,
    onNotifications: () -> Unit,
    viewModel: ExploreViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }
    val context = LocalContext.current
    val locationUnavailable = stringResource(R.string.explore_location_unavailable)
    val locationOff = stringResource(R.string.explore_location_off)
    val turnOn = stringResource(R.string.explore_location_turn_on)
    val locationDenied = stringResource(R.string.explore_location_denied)
    val settings = stringResource(R.string.explore_location_settings)
    val listState = rememberLazyListState()

    val permissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { grants ->
        if (grants.values.any { it }) viewModel.setNearMe(true) else viewModel.onLocationPermissionDenied()
    }

    LaunchedEffect(Unit) {
        viewModel.events.collect { event ->
            when (event) {
                ExploreEvent.SignInRequired -> onSignInRequired()
                ExploreEvent.LocationUnavailable -> snackbar.showSnackbar(locationUnavailable)
                ExploreEvent.LocationOff ->
                    if (snackbar.showSnackbar(locationOff, actionLabel = turnOn) == SnackbarResult.ActionPerformed) {
                        runCatching { context.startActivity(Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS)) }
                    }
                // After "don't ask again" the system dialog no longer appears, so offer the app's settings.
                ExploreEvent.LocationPermissionDenied ->
                    if (snackbar.showSnackbar(locationDenied, actionLabel = settings) == SnackbarResult.ActionPerformed) {
                        val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.fromParts("package", context.packageName, null))
                        runCatching { context.startActivity(intent) }
                    }
            }
        }
    }
    listState.OnNearEnd { viewModel.loadMore() }

    // Tablets and landscape show venues in a grid; the header stays on the same, wider gutter.
    AdaptiveGutter(maxContentWidth = Layout.MaxGridWidth) { BoxWithConstraints(Modifier.fillMaxSize()) {
        val gutter = Layout.gutter
        val columns = cardColumns(maxWidth - gutter * 2, Spacing.lg)
        PullToRefreshBox(
            isRefreshing = state.list.isRefreshing || (state.locating && state.nearMe),
            onRefresh = viewModel::onPullToRefresh,
            modifier = Modifier.fillMaxSize(),
        ) {
            LazyColumn(
                state = listState,
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(Spacing.lg),
            ) {
                item(key = "header") {
                    Column(Modifier.statusBarsPadding().padding(top = Spacing.lg)) {
                        Column(Modifier.padding(horizontal = Layout.gutter)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                BrandLockup(markSize = 30.dp)
                                Spacer(Modifier.weight(1f))
                                // Pulled into the gutter so the icon, not its touch target, lines up with the content edge.
                                NotificationBell(onClick = onNotifications, modifier = Modifier.offset(x = 12.dp))
                            }
                            Spacer(Modifier.height(Spacing.lg))
                            Text(
                                state.userName?.let { stringResource(R.string.explore_greeting_named, it) }
                                    ?: stringResource(R.string.explore_greeting),
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Text(stringResource(R.string.explore_title), style = MaterialTheme.typography.headlineMedium)
                            if (state.needsEmailVerification) {
                                Spacer(Modifier.height(Spacing.md))
                                VerifyEmailBanner(onVerify = onVerifyEmail)
                            }
                            Spacer(Modifier.height(Spacing.lg))
                            SearchField(state.filter.query, viewModel::onQueryChange)
                        }
                        Spacer(Modifier.height(Spacing.md))
                        SportFilterRow(selected = state.filter.sport, onSelect = viewModel::onSportSelected)
                        // Wraps the sort menu under "Near me" when both don't fit on one line.
                        FlowRow(
                            Modifier.fillMaxWidth().padding(horizontal = Layout.gutter),
                            horizontalArrangement = Arrangement.spacedBy(Spacing.sm),
                            itemVerticalAlignment = Alignment.CenterVertically,
                        ) {
                            NearMeChip(
                                enabled = state.nearMe,
                                radiusKm = state.filter.radiusKm,
                                onEnable = {
                                    permissionLauncher.launch(
                                        arrayOf(Manifest.permission.ACCESS_COARSE_LOCATION, Manifest.permission.ACCESS_FINE_LOCATION),
                                    )
                                },
                                onDisable = { viewModel.setNearMe(false) },
                                onRadiusSelected = viewModel::onRadiusSelected,
                            )
                            if (state.locating && !state.nearMe) CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp)
                            Spacer(Modifier.weight(1f))
                            SortMenu(state.filter.sort, distanceAvailable = state.nearMe, onSelect = viewModel::onSortSelected)
                        }
                        if (state.list.page > 0 && state.list.items.isNotEmpty()) {
                            Text(
                                androidx.compose.ui.res.pluralStringResource(
                                    R.plurals.explore_results,
                                    state.list.items.size,
                                    state.list.items.size,
                                ),
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = Layout.gutter),
                            )
                        }
                    }
                }
                if (state.showDeals) {
                    item(key = "deals") {
                        DealsRow(
                            deals = state.deals,
                            onCompanyClick = onCompanyClick,
                            onToggleFavorite = viewModel::toggleFavorite,
                        )
                    }
                }
                when {
                    state.list.isInitialLoading -> item { SkeletonList(count = 3) { VenueCardSkeleton() } }
                    state.list.error != null && state.list.items.isEmpty() -> item {
                        ErrorState(state.list.error!!, onRetry = viewModel::refresh)
                    }
                    state.list.isEmpty && state.nearMe -> item {
                        val wider = state.widerRadiusKm
                        EmptyState(
                            icon = Icons.Outlined.LocationOn,
                            title = stringResource(R.string.explore_near_empty_title, state.filter.radiusKm),
                            message = stringResource(R.string.explore_near_empty_message, state.filter.radiusKm),
                            actionLabel = wider?.let { stringResource(R.string.explore_near_empty_widen, it) },
                            onAction = wider?.let { { viewModel.widenRadius() } },
                        )
                    }
                    state.list.isEmpty -> item {
                        EmptyState(
                            icon = Icons.Outlined.SearchOff,
                            title = stringResource(R.string.explore_empty_title),
                            message = stringResource(R.string.explore_empty_message),
                        )
                    }
                    else -> {
                        cardRows(state.list.items, columns, key = { it.id }, spacing = Spacing.lg, horizontalPadding = gutter) { company ->
                            CompanyCard(
                                company = company,
                                onClick = { onCompanyClick(company.id) },
                                onToggleFavorite = { viewModel.toggleFavorite(company) },
                                modifier = Modifier.animateItem(),
                            )
                        }
                        if (state.list.isLoading) {
                            item { Box(Modifier.fillMaxWidth().padding(16.dp), Alignment.Center) { CircularProgressIndicator() } }
                        }
                    }
                }
            }
        }
        SnackbarHost(snackbar, Modifier.align(Alignment.BottomCenter))
    } }
}
