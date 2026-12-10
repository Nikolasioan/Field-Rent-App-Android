package com.sportspot.app.feature.owner.promotions.detail

import android.content.ClipData
import android.content.ClipboardManager
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Pause
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sportspot.app.R
import com.sportspot.app.core.designsystem.components.button.SecondaryButton
import com.sportspot.app.core.designsystem.components.dialog.ConfirmDialog
import com.sportspot.app.core.designsystem.components.promotion.discountLabel
import com.sportspot.app.core.designsystem.components.state.ErrorState
import com.sportspot.app.core.designsystem.components.state.LoadingState
import com.sportspot.app.core.designsystem.layout.Layout
import com.sportspot.app.core.designsystem.layout.readableWidth
import com.sportspot.app.core.designsystem.theme.Spacing
import com.sportspot.app.core.model.PromotionState
import com.sportspot.app.core.util.ExternalActions
import com.sportspot.app.core.util.Formatters
import com.sportspot.app.feature.owner.insights.components.InsightCard
import com.sportspot.app.feature.owner.promotions.components.HoursComparisonView
import com.sportspot.app.feature.owner.promotions.components.KeyNumbers
import com.sportspot.app.feature.owner.promotions.components.PeopleView
import com.sportspot.app.feature.owner.promotions.components.VerdictBanner
import com.sportspot.app.feature.owner.promotions.detail.components.PromotionHeader
import kotlinx.coroutines.launch
import java.time.LocalDate

@Composable
fun PromotionDetailScreen(
    onBack: () -> Unit,
    onEdit: (companyId: String, promotionId: String) -> Unit,
    viewModel: PromotionDetailViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    val message = state.message?.asString()
    val copied = stringResource(R.string.promo_code_copied)

    LaunchedEffect(Unit) { viewModel.deleted.collect { onBack() } }
    LaunchedEffect(message) {
        if (message != null) {
            snackbar.showSnackbar(message)
            viewModel.messageShown()
        }
    }

    state.confirming?.let { action ->
        ConfirmDialog(
            title = stringResource(if (action == PendingAction.END) R.string.promo_end_title else R.string.promo_delete_title),
            message = stringResource(if (action == PendingAction.END) R.string.promo_end_message else R.string.promo_delete_message),
            confirmLabel = stringResource(if (action == PendingAction.END) R.string.promo_end else R.string.action_delete),
            onConfirm = viewModel::confirm,
            onDismiss = viewModel::dismiss,
            destructive = true,
        )
    }

    val promotion = state.promotion
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(promotion?.name.orEmpty(), maxLines = 1, overflow = TextOverflow.Ellipsis) },
                navigationIcon = {
                    IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, stringResource(R.string.cd_back)) }
                },
                actions = {
                    if (promotion != null && !state.isOver) {
                        IconButton(onClick = { onEdit(promotion.companyId, promotion.id) }) {
                            Icon(Icons.Outlined.Edit, stringResource(R.string.action_edit))
                        }
                    }
                },
            )
        },
        snackbarHost = { SnackbarHost(snackbar) },
    ) { padding ->
        val result = state.result
        when {
            result == null && state.error != null -> ErrorState(state.error!!, { viewModel.load() }, Modifier.padding(padding))
            result == null || promotion == null -> LoadingState(Modifier.padding(padding))
            else -> Column(
                Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = Layout.gutter, vertical = Spacing.md),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Column(Modifier.readableWidth(Layout.MaxContentWidth), verticalArrangement = Arrangement.spacedBy(Spacing.md)) {
                    val shareText = promotion.code?.let { code ->
                        stringResource(
                            R.string.promo_share_text,
                            discountLabel(promotion, state.currency),
                            state.company?.name.orEmpty(),
                            code,
                        )
                    }
                    PromotionHeader(
                        promotion = promotion,
                        currency = state.currency,
                        fields = state.company?.fields.orEmpty(),
                        onCopy = { code ->
                            context.getSystemService(ClipboardManager::class.java)
                                ?.setPrimaryClip(ClipData.newPlainText(code, code))
                            scope.launch { snackbar.showSnackbar(copied) }
                        },
                        onShare = { shareText?.let { ExternalActions.share(context, it) } },
                    )

                    Text(
                        stringResource(R.string.promo_results),
                        style = MaterialTheme.typography.titleLarge,
                        modifier = Modifier.padding(top = Spacing.sm),
                    )
                    VerdictBanner(result, state.currency)
                    KeyNumbers(result, state.currency)
                    Text(
                        measuredNote(result.measuredFrom, result.measuredUntil),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    result.hours?.let { hours ->
                        InsightCard(
                            title = stringResource(R.string.promo_hours_title),
                            subtitle = stringResource(R.string.promo_hours_subtitle),
                        ) {
                            HoursComparisonView(hours, state.currency)
                        }
                    }
                    InsightCard(
                        title = stringResource(R.string.promo_people_title),
                        subtitle = stringResource(R.string.promo_people_subtitle),
                    ) {
                        PeopleView(result.customers, state.currency)
                    }

                    Actions(state, viewModel)
                }
            }
        }
    }
}

@Composable
private fun Actions(state: PromotionDetailUiState, viewModel: PromotionDetailViewModel) {
    val promotion = state.promotion ?: return
    if (state.isOver) {
        Text(
            stringResource(R.string.promo_over_note),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        return
    }
    Column(Modifier.fillMaxWidth().padding(top = Spacing.sm), verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
        val paused = promotion.state == PromotionState.PAUSED
        SecondaryButton(
            text = stringResource(if (paused) R.string.promo_resume else R.string.promo_pause),
            onClick = { viewModel.setPaused(!paused) },
            loading = state.busy,
            icon = if (paused) Icons.Outlined.PlayArrow else Icons.Outlined.Pause,
        )
        Text(
            stringResource(if (paused) R.string.promo_resume_hint else R.string.promo_pause_hint),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        TextButton(
            onClick = { viewModel.ask(if (state.canDelete) PendingAction.DELETE else PendingAction.END) },
            enabled = !state.busy,
            colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error),
            modifier = Modifier.align(Alignment.CenterHorizontally),
        ) {
            Text(stringResource(if (state.canDelete) R.string.promo_delete else R.string.promo_end))
        }
    }
}

@Composable
private fun measuredNote(from: String, until: String): String {
    val start = LocalDate.parse(from)
    val end = LocalDate.parse(until).minusDays(1) // the server's end is exclusive
    return if (end <= start) {
        stringResource(R.string.promo_measured_day, Formatters.longDay(start))
    } else {
        stringResource(R.string.promo_measured, Formatters.longDay(start), Formatters.longDay(end))
    }
}
