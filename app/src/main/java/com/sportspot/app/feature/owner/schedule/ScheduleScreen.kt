package com.sportspot.app.feature.owner.schedule

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sportspot.app.R
import com.sportspot.app.core.designsystem.components.button.SecondaryButton
import com.sportspot.app.core.designsystem.components.section.SectionHeader
import com.sportspot.app.core.designsystem.components.state.EmptyState
import com.sportspot.app.core.designsystem.components.state.ErrorState
import com.sportspot.app.core.designsystem.components.state.LoadingState
import com.sportspot.app.core.designsystem.layout.Layout
import com.sportspot.app.core.designsystem.theme.Spacing
import com.sportspot.app.feature.owner.schedule.components.CopyRulesDialog
import com.sportspot.app.feature.owner.schedule.components.ExceptionEditorSheet
import com.sportspot.app.feature.owner.schedule.components.ExceptionRow
import com.sportspot.app.feature.owner.schedule.components.RuleCard
import com.sportspot.app.feature.owner.schedule.components.RuleEditorSheet
import com.sportspot.app.feature.owner.schedule.components.WeekOverview

/** The field's opening hours: weekly rules, special dates and copying to sibling fields. */
@Composable
fun ScheduleScreen(onBack: () -> Unit, viewModel: ScheduleViewModel = hiltViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }
    val message = state.message?.asString()
    LaunchedEffect(message) {
        if (message != null) {
            snackbar.showSnackbar(message)
            viewModel.messageShown()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(stringResource(R.string.owner_schedule))
                        state.field?.let {
                            Text(it.name, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, stringResource(R.string.cd_back)) }
                },
                actions = {
                    if (state.otherFields.isNotEmpty() && state.schedule.rules.isNotEmpty()) {
                        IconButton(onClick = viewModel::openCopy) {
                            Icon(Icons.Outlined.ContentCopy, stringResource(R.string.schedule_copy_title))
                        }
                    }
                },
            )
        },
        snackbarHost = { SnackbarHost(snackbar) },
    ) { padding ->
        val field = state.field
        when {
            state.loading -> LoadingState(Modifier.padding(padding))
            state.error != null && field == null -> ErrorState(state.error!!, viewModel::load, Modifier.padding(padding))
            field != null -> LazyColumn(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentPadding = PaddingValues(start = Layout.gutter, end = Layout.gutter, top = Spacing.sm, bottom = 48.dp),
                verticalArrangement = Arrangement.spacedBy(Spacing.md),
            ) {
                item { SectionHeader(stringResource(R.string.schedule_weekly_hours)) }
                if (state.schedule.rules.isEmpty()) {
                    item {
                        EmptyState(
                            icon = Icons.Outlined.Schedule,
                            title = stringResource(R.string.schedule_empty_title),
                            message = stringResource(R.string.schedule_empty_message),
                            actionLabel = stringResource(R.string.schedule_add_hours),
                            onAction = viewModel::newRule,
                        )
                    }
                } else {
                    item { WeekOverview(state.schedule.rules) }
                    items(state.schedule.rules, key = { it.id }) { rule ->
                        RuleCard(
                            rule = rule,
                            basePriceCents = field.basePriceCents,
                            currency = state.currency,
                            onClick = { viewModel.editRule(rule) },
                            modifier = Modifier.animateItem(),
                        )
                    }
                    item { SecondaryButton(stringResource(R.string.schedule_add_hours), onClick = viewModel::newRule, icon = Icons.Outlined.Add) }
                }

                item {
                    SectionHeader(
                        title = stringResource(R.string.schedule_special_dates),
                        actionLabel = stringResource(R.string.action_add),
                        onAction = viewModel::newException,
                        modifier = Modifier.padding(top = Spacing.lg),
                    )
                }
                if (state.upcomingExceptions.isEmpty()) {
                    item {
                        Text(
                            stringResource(R.string.schedule_special_dates_empty),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                items(state.upcomingExceptions, key = { it.id }) { exception ->
                    ExceptionRow(exception, onDelete = { viewModel.deleteException(exception) }, modifier = Modifier.animateItem())
                }
            }
        }
    }

    state.ruleDraft?.let { draft ->
        RuleEditorSheet(
            draft = draft,
            currency = state.currency,
            today = state.today,
            saving = state.saving,
            error = state.draftError,
            onChange = viewModel::updateRule,
            onSave = viewModel::saveRule,
            onDelete = viewModel::deleteRule,
            onDismiss = viewModel::closeRule,
        )
    }
    state.exceptionDraft?.let { draft ->
        ExceptionEditorSheet(
            draft = draft,
            currency = state.currency,
            today = state.today,
            saving = state.saving,
            error = state.draftError,
            onChange = viewModel::updateException,
            onSave = viewModel::saveException,
            onDismiss = viewModel::closeException,
        )
    }
    if (state.copyDialogOpen) {
        CopyRulesDialog(fields = state.otherFields, onConfirm = viewModel::copyTo, onDismiss = viewModel::closeCopy)
    }
}
