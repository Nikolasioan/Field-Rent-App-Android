package com.sportspot.app.feature.leagues.invitations

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.MarkEmailRead
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.res.stringResource
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sportspot.app.R
import com.sportspot.app.core.designsystem.components.form.FormSection
import com.sportspot.app.core.designsystem.components.scaffold.FormPageScaffold
import com.sportspot.app.core.designsystem.components.state.EmptyState
import com.sportspot.app.core.designsystem.components.state.ErrorState
import com.sportspot.app.core.designsystem.components.state.LoadingState
import com.sportspot.app.feature.leagues.invitations.components.InvitationCard
import com.sportspot.app.feature.leagues.invitations.components.InviteCodeEntry

/** Joining a private league: with a code a friend shared, or by answering an invitation. */
@Composable
fun InvitationsScreen(
    onBack: () -> Unit,
    onLeagueJoined: (String) -> Unit,
    viewModel: InvitationsViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }
    val message = state.message?.asString()
    LaunchedEffect(Unit) { viewModel.joined.collect(onLeagueJoined) }
    LaunchedEffect(message) {
        if (message != null) {
            snackbar.showSnackbar(message)
            viewModel.messageShown()
        }
    }

    FormPageScaffold(title = stringResource(R.string.invitations_title), onBack = onBack, snackbarHostState = snackbar) {
        FormSection(
            title = stringResource(R.string.invitations_code_title),
            subtitle = stringResource(R.string.invitations_code_hint),
        ) {
            InviteCodeEntry(
                code = state.code,
                error = state.codeError?.asString(),
                checking = state.checkingCode,
                preview = state.preview,
                joining = state.joining,
                onCodeChange = viewModel::editCode,
                onCheck = viewModel::checkCode,
                onJoin = viewModel::joinPreviewed,
            )
        }
        Text(stringResource(R.string.invitations_received), style = MaterialTheme.typography.titleLarge)
        when {
            state.loading -> LoadingState()
            state.loadError != null && state.invitations.isEmpty() -> ErrorState(state.loadError!!, viewModel::load)
            state.invitations.isEmpty() -> EmptyState(
                icon = Icons.Outlined.MarkEmailRead,
                title = stringResource(R.string.invitations_empty_title),
                message = stringResource(R.string.invitations_empty_message),
            )
            else -> state.invitations.forEach { invitation ->
                InvitationCard(
                    invitation = invitation,
                    working = invitation.id in state.working,
                    onAccept = { viewModel.accept(invitation) },
                    onDecline = { viewModel.decline(invitation) },
                )
            }
        }
    }
}
