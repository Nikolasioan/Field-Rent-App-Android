package com.sportspot.app.feature.leagues.join

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Badge
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.HowToReg
import androidx.compose.material.icons.outlined.PersonAdd
import androidx.compose.material.icons.outlined.Phone
import androidx.compose.material.icons.outlined.Send
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sportspot.app.R
import com.sportspot.app.core.designsystem.components.banner.AlertBanner
import com.sportspot.app.core.designsystem.components.button.PrimaryButton
import com.sportspot.app.core.designsystem.components.form.FormSection
import com.sportspot.app.core.designsystem.components.scaffold.FormPageScaffold
import com.sportspot.app.core.designsystem.components.state.ErrorState
import com.sportspot.app.core.designsystem.components.state.LoadingState
import com.sportspot.app.core.designsystem.components.textfield.AppTextField
import com.sportspot.app.core.designsystem.theme.Spacing
import com.sportspot.app.feature.leagues.components.TeamColorPicker
import com.sportspot.app.feature.leagues.join.components.PlayerDraftRow

/** A team asks to join a public league: the team, its players and a word for the organizer. */
@Composable
fun JoinLeagueScreen(
    onBack: () -> Unit,
    onSent: () -> Unit,
    viewModel: JoinLeagueViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }
    val message = state.message?.asString()
    LaunchedEffect(Unit) { viewModel.sent.collect { onSent() } }
    LaunchedEffect(message) {
        if (message != null) {
            snackbar.showSnackbar(message)
            viewModel.messageShown()
        }
    }

    val league = state.league
    FormPageScaffold(
        title = league?.let { stringResource(R.string.join_title, it.name) } ?: stringResource(R.string.join_title_generic),
        onBack = onBack,
        snackbarHostState = snackbar,
    ) {
        when {
            state.loading -> LoadingState()
            league == null -> state.loadError?.let { ErrorState(it, viewModel::load) }
            else -> JoinForm(state, viewModel)
        }
    }
}

@Composable
private fun JoinForm(state: JoinLeagueUiState, viewModel: JoinLeagueViewModel) {
    val form = state.form
    val errors = state.showErrors
    AlertBanner(
        icon = Icons.Outlined.HowToReg,
        title = stringResource(R.string.join_intro_title),
        message = stringResource(R.string.join_intro_message),
        color = MaterialTheme.colorScheme.primary,
    )
    FormSection(title = stringResource(R.string.join_section_team)) {
        AppTextField(
            value = form.teamName,
            onValueChange = { v -> viewModel.edit { it.copy(teamName = v) } },
            label = stringResource(R.string.team_name),
            leadingIcon = Icons.Outlined.Groups,
            error = if (errors && form.teamNameError) stringResource(R.string.validation_required) else null,
            maxLength = 60,
        )
        AppTextField(
            value = form.shortName,
            onValueChange = { v -> viewModel.edit { it.copy(shortName = v.take(4).uppercase()) } },
            label = stringResource(R.string.team_short_name),
            supportingText = stringResource(R.string.team_short_name_hint),
            leadingIcon = Icons.Outlined.Badge,
            error = if (errors && form.shortNameError) stringResource(R.string.team_short_name_invalid) else null,
            maxLength = 4,
        )
        Text(stringResource(R.string.team_color), style = MaterialTheme.typography.titleSmall)
        TeamColorPicker(selected = form.color, onSelect = { v -> viewModel.edit { it.copy(color = v) } })
    }
    FormSection(
        title = stringResource(R.string.join_section_players),
        subtitle = stringResource(R.string.join_section_players_hint),
    ) {
        val duplicates = form.duplicateNumbers
        form.players.forEach { draft ->
            PlayerDraftRow(
                draft = draft,
                numberTaken = draft.number.trim() in duplicates,
                onChange = viewModel::updatePlayer,
                onRemove = { viewModel.removePlayer(draft.key) },
            )
        }
        if (duplicates.isNotEmpty()) {
            Text(
                stringResource(R.string.join_duplicate_numbers),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.error,
            )
        }
        if (form.players.size < JoinLeagueViewModel.MAX_PLAYERS) {
            TextButton(onClick = viewModel::addPlayer) {
                Row(horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                    Icon(Icons.Outlined.PersonAdd, null)
                    Text(stringResource(R.string.player_add))
                }
            }
        }
    }
    FormSection(
        title = stringResource(R.string.join_section_contact),
        subtitle = stringResource(R.string.join_section_contact_hint),
    ) {
        AppTextField(
            value = form.phone,
            onValueChange = { v -> viewModel.edit { it.copy(phone = v) } },
            label = stringResource(R.string.team_phone),
            leadingIcon = Icons.Outlined.Phone,
            keyboardType = KeyboardType.Phone,
            error = if (errors && form.phoneError) stringResource(R.string.validation_phone) else null,
            maxLength = 32,
        )
        AppTextField(
            value = form.message,
            onValueChange = { v -> viewModel.edit { it.copy(message = v) } },
            label = stringResource(R.string.join_message),
            supportingText = stringResource(R.string.join_message_hint),
            singleLine = false,
            minLines = 3,
            maxLength = 300,
            imeAction = ImeAction.Default,
        )
    }
    PrimaryButton(
        text = stringResource(R.string.join_send),
        onClick = viewModel::send,
        loading = state.busy,
        icon = Icons.Outlined.Send,
        modifier = Modifier.padding(top = Spacing.sm),
    )
}
