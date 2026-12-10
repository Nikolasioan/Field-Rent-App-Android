package com.sportspot.app.feature.owner.insights

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sportspot.app.R
import com.sportspot.app.feature.owner.insights.components.PromotionLinks

/** Insights for one venue and period on their own page, e.g. from the Monday summary notification. */
@Composable
fun InsightsScreen(
    onBack: () -> Unit,
    onOpenReviews: (companyId: String) -> Unit,
    promotions: PromotionLinks,
    viewModel: InsightsViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.insights_title)) },
                navigationIcon = {
                    IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, stringResource(R.string.cd_back)) }
                },
            )
        },
    ) { padding ->
        InsightsContent(
            state = state,
            viewModel = viewModel,
            onOpenReviews = onOpenReviews,
            onOpenUnpaid = null,
            promotionsCard = promotions.card,
            modifier = Modifier.padding(padding),
        )
    }
}
