package com.sportspot.app.feature.leagues.editor

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.EmojiEvents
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
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sportspot.app.R
import com.sportspot.app.core.designsystem.components.button.PrimaryButton
import com.sportspot.app.core.designsystem.components.chip.SelectableChip
import com.sportspot.app.core.designsystem.components.form.FormSection
import com.sportspot.app.core.designsystem.components.form.SwitchRow
import com.sportspot.app.core.designsystem.components.sport.icon
import com.sportspot.app.core.designsystem.components.sport.label
import com.sportspot.app.core.designsystem.components.state.ErrorState
import com.sportspot.app.core.designsystem.components.state.LoadingState
import com.sportspot.app.core.designsystem.components.textfield.AppTextField
import com.sportspot.app.core.designsystem.layout.Layout
import com.sportspot.app.core.designsystem.theme.Spacing
import com.sportspot.app.core.model.LeagueFormat
import com.sportspot.app.core.model.Sport
import com.sportspot.app.core.designsystem.components.stepper.NumberStepper
import com.sportspot.app.feature.leagues.editor.components.FixtureFormatSection
import com.sportspot.app.feature.leagues.editor.components.FormatOption
import com.sportspot.app.feature.leagues.editor.components.OptionChips
import com.sportspot.app.feature.leagues.editor.components.SportRulesSection

/** Create a league, or edit the details and rules of one the user organizes. */
@Composable
fun LeagueEditorScreen(
    onBack: () -> Unit,
    onSaved: (leagueId: String, created: Boolean) -> Unit,
    viewModel: LeagueEditorViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }
    val message = state.message?.asString()

    LaunchedEffect(Unit) {
        viewModel.saved.collect { id -> onSaved(id, state.isNew) }
    }
    LaunchedEffect(message) {
        if (message != null) {
            snackbar.showSnackbar(message)
            viewModel.messageShown()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(if (state.isNew) R.string.league_new else R.string.league_edit)) },
                navigationIcon = {
                    IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, stringResource(R.string.cd_back)) }
                },
            )
        },
        bottomBar = {
            if (!state.loading && state.loadError == null) {
                Surface(tonalElevation = 3.dp) {
                    PrimaryButton(
                        text = stringResource(if (state.isNew) R.string.league_create else R.string.action_save),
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
            state.loadError != null -> ErrorState(state.loadError!!, viewModel::load, Modifier.padding(padding))
            else -> EditorForm(state, viewModel, Modifier.padding(padding))
        }
    }
}

@Composable
private fun EditorForm(state: LeagueEditorUiState, viewModel: LeagueEditorViewModel, modifier: Modifier) {
    val form = state.form
    Column(
        modifier
            .fillMaxSize()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = Layout.gutter, vertical = Spacing.md),
        verticalArrangement = Arrangement.spacedBy(Spacing.lg),
    ) {
        FormSection(title = stringResource(R.string.league_section_details)) {
            AppTextField(
                value = form.name,
                onValueChange = { v -> viewModel.edit { it.copy(name = v) } },
                label = stringResource(R.string.league_name),
                leadingIcon = Icons.Outlined.EmojiEvents,
                error = state.nameError?.let { stringResource(it) },
                maxLength = 120,
            )
            AppTextField(
                value = form.season,
                onValueChange = { v -> viewModel.edit { it.copy(season = v) } },
                label = stringResource(R.string.league_season),
                supportingText = stringResource(R.string.league_season_hint),
                leadingIcon = Icons.Outlined.CalendarMonth,
                maxLength = 40,
            )
            AppTextField(
                value = form.description,
                onValueChange = { v -> viewModel.edit { it.copy(description = v) } },
                label = stringResource(R.string.league_description),
                supportingText = stringResource(R.string.league_description_hint),
                singleLine = false,
                minLines = 3,
                maxLength = 2000,
            )
            SwitchRow(
                title = stringResource(R.string.league_public),
                subtitle = stringResource(if (form.isPublic) R.string.league_public_on_hint else R.string.league_public_off_hint),
                checked = form.isPublic,
                onCheckedChange = { v -> viewModel.edit { it.copy(isPublic = v) } },
            )
        }

        FormSection(
            title = stringResource(R.string.league_section_teams),
            subtitle = stringResource(R.string.league_section_teams_hint),
        ) {
            SwitchRow(
                title = stringResource(R.string.league_limit_teams),
                subtitle = stringResource(
                    if (form.limitTeams) R.string.league_limit_teams_on_hint else R.string.league_limit_teams_off_hint,
                ),
                checked = form.limitTeams,
                onCheckedChange = { on ->
                    viewModel.edit { it.copy(limitTeams = on, maxTeams = it.maxTeams.coerceIn(state.minTeams, MAX_TEAMS)) }
                },
            )
            if (form.limitTeams) {
                NumberStepper(
                    label = stringResource(R.string.league_max_teams),
                    supporting = state.league?.teamCount?.takeIf { it >= 2 }?.let {
                        pluralStringResource(R.plurals.league_max_teams_min_hint, it, it)
                    },
                    value = form.maxTeams,
                    onValueChange = { v -> viewModel.edit { it.copy(maxTeams = v) } },
                    range = state.minTeams..MAX_TEAMS,
                )
            }
        }

        if (state.isNew) {
            FormSection(
                title = stringResource(R.string.league_section_sport),
                subtitle = stringResource(R.string.league_section_sport_hint),
            ) {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(Spacing.sm), verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                    Sport.entries.forEach { sport ->
                        SelectableChip(
                            label = sport.label(),
                            selected = form.sport == sport,
                            onClick = { viewModel.edit { it.copy(sport = sport) } },
                            icon = sport.icon,
                        )
                    }
                }
            }
            FormSection(title = stringResource(R.string.league_section_format)) {
                LeagueFormat.entries.forEach { format ->
                    FormatOption(
                        format = format,
                        selected = form.format == format,
                        onClick = { viewModel.edit { it.copy(format = format) } },
                    )
                }
            }
        }

        FixtureFormatSection(form.format, form.settings, state.formatLocked, viewModel::editSettings)
        SportRulesSection(form.sport, form.settings, state.scoringLocked, viewModel::editSettings)

        if (state.venues.isNotEmpty()) {
            FormSection(
                title = stringResource(R.string.league_section_venue),
                subtitle = stringResource(R.string.league_section_venue_hint),
            ) {
                OptionChips(
                    label = stringResource(R.string.league_hosted_at),
                    options = listOf<String?>(null) + state.venues.map { it.id },
                    selected = form.companyId,
                    optionLabel = { id ->
                        if (id == null) stringResource(R.string.league_no_venue) else state.venues.first { it.id == id }.name
                    },
                    onSelect = { id -> viewModel.edit { it.copy(companyId = id) } },
                )
            }
        }
    }
}
