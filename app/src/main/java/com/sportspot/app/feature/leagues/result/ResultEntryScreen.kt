package com.sportspot.app.feature.leagues.result

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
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
import com.sportspot.app.core.designsystem.components.button.PrimaryButton
import com.sportspot.app.core.designsystem.components.state.ErrorState
import com.sportspot.app.core.designsystem.components.state.LoadingState
import com.sportspot.app.core.designsystem.layout.Layout
import com.sportspot.app.core.designsystem.theme.Spacing
import com.sportspot.app.core.model.MatchStatus
import com.sportspot.app.core.model.Sport
import com.sportspot.app.feature.leagues.components.boxScoreKeys
import com.sportspot.app.feature.leagues.result.components.EventSheet
import com.sportspot.app.feature.leagues.result.components.FootballResultForm
import com.sportspot.app.feature.leagues.result.components.PlayerStatsEditor
import com.sportspot.app.feature.leagues.result.components.ScoreRowsForm

@Composable
fun ResultEntryScreen(onBack: () -> Unit, viewModel: ResultEntryViewModel = hiltViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }
    val message = state.message?.asString()

    LaunchedEffect(Unit) { viewModel.saved.collect { onBack() } }
    LaunchedEffect(message) {
        if (message != null) {
            snackbar.showSnackbar(message)
            viewModel.messageShown()
        }
    }

    val match = state.match
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(stringResource(if (match?.status == MatchStatus.COMPLETED) R.string.match_edit_result else R.string.match_enter_result))
                },
                navigationIcon = {
                    IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, stringResource(R.string.cd_back)) }
                },
            )
        },
        bottomBar = {
            if (match != null) {
                Surface(tonalElevation = 3.dp) {
                    PrimaryButton(
                        text = stringResource(R.string.result_save),
                        onClick = viewModel::save,
                        loading = state.saving,
                        modifier = Modifier
                            .fillMaxWidth()
                            .navigationBarsPadding()
                            .padding(horizontal = Layout.gutter, vertical = Spacing.md),
                    )
                }
            }
        },
        snackbarHost = { SnackbarHost(snackbar) },
    ) { padding ->
        when {
            state.loading -> LoadingState(Modifier.padding(padding))
            match == null -> state.loadError?.let { ErrorState(it, viewModel::load, Modifier.padding(padding)) }
            else -> Column(
                Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .imePadding()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = Layout.gutter, vertical = Spacing.md),
                verticalArrangement = Arrangement.spacedBy(Spacing.md),
            ) {
                if (match.sport == Sport.FOOTBALL) {
                    FootballResultForm(
                        match = match,
                        form = state.form,
                        needsPenalties = state.needsPenalties,
                        onScore = viewModel::setScore,
                        onPenalties = viewModel::setPenalties,
                        onAddEvent = viewModel::newEvent,
                        onEditEvent = viewModel::editEvent,
                        onDeleteEvent = viewModel::deleteEvent,
                    )
                } else {
                    ScoreRowsForm(
                        state = state,
                        match = match,
                        onRow = viewModel::setRow,
                        onAdd = viewModel::addRow,
                        onRemove = viewModel::removeLastRow,
                    )
                    val keys = boxScoreKeys(match.sport)
                    if (keys.isNotEmpty()) {
                        PlayerStatsEditor(match.homeTeam, match.homePlayers, keys, state.form.stats, viewModel::setStat)
                        PlayerStatsEditor(match.awayTeam, match.awayPlayers, keys, state.form.stats, viewModel::setStat)
                    }
                }
            }
        }
    }

    val event = state.eventSheet
    if (match != null && event != null) {
        EventSheet(match = match, initial = event, onDismiss = viewModel::closeEventSheet, onSave = viewModel::saveEvent)
    }
}
