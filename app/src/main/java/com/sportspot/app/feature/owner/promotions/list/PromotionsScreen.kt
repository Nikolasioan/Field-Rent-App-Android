package com.sportspot.app.feature.owner.promotions.list

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.outlined.LocalOffer
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sportspot.app.R
import com.sportspot.app.core.designsystem.components.section.SectionHeader
import com.sportspot.app.core.designsystem.components.state.EmptyState
import com.sportspot.app.core.designsystem.components.state.ErrorState
import com.sportspot.app.core.designsystem.components.state.LoadingState
import com.sportspot.app.core.designsystem.layout.Layout
import com.sportspot.app.core.designsystem.theme.Spacing
import com.sportspot.app.feature.owner.promotions.list.components.PromotionCard

@Composable
fun PromotionsScreen(
    onBack: () -> Unit,
    onCreate: (companyId: String) -> Unit,
    onOpen: (promotionId: String) -> Unit,
    viewModel: PromotionsViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val promotions = state.promotions

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(stringResource(R.string.promo_title), maxLines = 1, overflow = TextOverflow.Ellipsis)
                },
                navigationIcon = {
                    IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, stringResource(R.string.cd_back)) }
                },
            )
        },
        floatingActionButton = {
            if (!promotions.isNullOrEmpty()) {
                ExtendedFloatingActionButton(
                    onClick = { onCreate(state.companyId) },
                    icon = { Icon(Icons.Filled.Add, contentDescription = null) },
                    text = { Text(stringResource(R.string.promo_new)) },
                )
            }
        },
    ) { padding ->
        when {
            promotions == null && state.error != null -> ErrorState(state.error!!, { viewModel.load() }, Modifier.padding(padding))
            promotions == null -> LoadingState(Modifier.padding(padding))
            promotions.isEmpty() -> EmptyState(
                icon = Icons.Outlined.LocalOffer,
                title = stringResource(R.string.promo_empty_title),
                message = stringResource(R.string.promo_empty_message),
                actionLabel = stringResource(R.string.promo_new),
                onAction = { onCreate(state.companyId) },
                modifier = Modifier.padding(padding),
            )
            else -> PullToRefreshBox(
                isRefreshing = state.refreshing,
                onRefresh = viewModel::refresh,
                modifier = Modifier.fillMaxSize().padding(padding),
            ) {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    // Room at the bottom so the last card isn't under the button.
                    contentPadding = PaddingValues(start = Layout.gutter, end = Layout.gutter, top = Spacing.sm, bottom = 96.dp),
                    verticalArrangement = Arrangement.spacedBy(Spacing.md),
                ) {
                    item(key = "hint") {
                        Text(
                            stringResource(R.string.promo_list_hint),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    items(state.current, key = { it.id }) { promotion ->
                        PromotionCard(
                            promotion,
                            state.currency,
                            onClick = { onOpen(promotion.id) },
                        )
                    }
                    if (state.finished.isNotEmpty()) {
                        item(key = "finished") {
                            SectionHeader(
                                stringResource(R.string.promo_finished),
                                Modifier.padding(top = Spacing.sm),
                            )
                        }
                        items(state.finished, key = { it.id }) { promotion ->
                            PromotionCard(
                                promotion,
                                state.currency,
                                onClick = { onOpen(promotion.id) },
                            )
                        }
                    }
                }
            }
        }
    }
}
