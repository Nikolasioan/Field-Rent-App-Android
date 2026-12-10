package com.sportspot.app.feature.leagues.members

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.AlternateEmail
import androidx.compose.material.icons.outlined.Public
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sportspot.app.R
import com.sportspot.app.core.designsystem.components.banner.AlertBanner
import com.sportspot.app.core.designsystem.components.button.PrimaryButton
import com.sportspot.app.core.designsystem.components.dialog.ConfirmDialog
import com.sportspot.app.core.designsystem.components.form.FormSection
import com.sportspot.app.core.designsystem.components.state.ErrorState
import com.sportspot.app.core.designsystem.components.state.LoadingState
import com.sportspot.app.core.designsystem.components.textfield.AppTextField
import com.sportspot.app.core.designsystem.layout.Layout
import com.sportspot.app.core.designsystem.layout.readableWidth
import com.sportspot.app.core.designsystem.theme.Spacing
import com.sportspot.app.core.model.LeagueMember
import com.sportspot.app.core.model.LeagueRole
import com.sportspot.app.feature.leagues.members.components.InviteCodeCard
import com.sportspot.app.feature.leagues.members.components.description
import com.sportspot.app.feature.leagues.members.components.shortLabel
import com.sportspot.app.feature.leagues.members.components.MemberRow
import com.sportspot.app.feature.leagues.members.components.PendingInviteRow

/**
 * Who is in the league: invite by code or email, see who hasn't answered yet, choose coordinators,
 * step down or take people out. Each person's options follow their role and the viewer's.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MembersScreen(onBack: () -> Unit, viewModel: MembersViewModel = hiltViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }
    LaunchedEffect(Unit) { viewModel.gone.collect { onBack() } }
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
                title = { Text(stringResource(R.string.members_title)) },
                navigationIcon = {
                    IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, stringResource(R.string.cd_back)) }
                },
            )
        },
        snackbarHost = { SnackbarHost(snackbar) },
    ) { padding ->
        val league = state.league
        when {
            state.loading -> LoadingState(Modifier.padding(padding))
            league == null -> state.loadError?.let { ErrorState(it, viewModel::load, Modifier.padding(padding)) }
            else -> PullToRefreshBox(
                isRefreshing = state.refreshing,
                onRefresh = viewModel::refresh,
                modifier = Modifier.fillMaxSize().padding(padding),
            ) {
                Column(
                    Modifier
                        .fillMaxSize()
                        .imePadding()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = Layout.gutter)
                        .padding(top = Spacing.sm, bottom = Spacing.xxl),
                ) {
                    Column(Modifier.readableWidth(), verticalArrangement = Arrangement.spacedBy(Spacing.md)) {
                        MembersContent(state, league.name, league.isPublic, viewModel)
                    }
                }
            }
        }
    }

    state.confirming?.let { pending -> ConfirmOption(pending, state.league?.name.orEmpty(), state.league?.isPublic ?: true, viewModel) }
}

@Composable
private fun ConfirmOption(pending: PendingOption, leagueName: String, isPublic: Boolean, viewModel: MembersViewModel) {
    val member = pending.member
    val (title, message, confirm) = when (pending.option) {
        MemberOption.REMOVE -> Triple(
            stringResource(R.string.members_remove_title, member.name),
            stringResource(if (member.teams.isEmpty()) R.string.members_remove_message else R.string.members_remove_message_team),
            stringResource(R.string.members_remove),
        )
        MemberOption.REMOVE_COORDINATOR -> Triple(
            stringResource(R.string.members_remove_coordinator_title, member.name),
            stringResource(R.string.members_remove_coordinator_message),
            stringResource(R.string.members_remove),
        )
        MemberOption.STEP_DOWN_TO_COORDINATOR -> Triple(
            stringResource(R.string.members_step_down_main_title),
            stringResource(R.string.members_step_down_main_message),
            stringResource(R.string.members_step_down_confirm),
        )
        MemberOption.STEP_DOWN -> Triple(
            stringResource(R.string.members_step_down_title),
            stringResource(R.string.members_step_down_message),
            stringResource(R.string.members_step_down_confirm),
        )
        MemberOption.LEAVE -> Triple(
            stringResource(R.string.league_leave_title, leagueName),
            stringResource(if (isPublic) R.string.league_leave_message_public else R.string.league_leave_message),
            stringResource(R.string.league_leave),
        )
        MemberOption.MAKE_COORDINATOR, MemberOption.MAKE_MAIN -> return
    }
    ConfirmDialog(
        title = title,
        message = message,
        confirmLabel = confirm,
        destructive = true,
        onConfirm = viewModel::confirm,
        onDismiss = viewModel::dismissConfirm,
    )
}

@Composable
private fun MembersContent(state: MembersUiState, leagueName: String, isPublic: Boolean, viewModel: MembersViewModel) {
    val members = state.members
    val roles = state.invitableRoles
    if (isPublic) {
        AlertBanner(
            icon = Icons.Outlined.Public,
            title = stringResource(R.string.members_public_title),
            message = stringResource(R.string.members_public_message),
            color = MaterialTheme.colorScheme.primary,
        )
    } else {
        InviteCodeCard(
            leagueName = leagueName,
            code = members.inviteCode,
            busy = state.codeBusy,
            onCreate = viewModel::newCode,
            onDisable = viewModel::disableCode,
        )
    }
    if (roles.isNotEmpty()) {
        FormSection(
            title = stringResource(R.string.members_email_title),
            subtitle = stringResource(R.string.members_email_hint),
        ) {
            if (roles.size > 1) {
                Text(stringResource(R.string.members_invite_as), style = MaterialTheme.typography.titleSmall)
                SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
                    roles.forEachIndexed { index, role ->
                        SegmentedButton(
                            selected = state.inviteRole == role,
                            onClick = { viewModel.selectInviteRole(role) },
                            shape = SegmentedButtonDefaults.itemShape(index, roles.size),
                        ) { Text(stringResource(role.shortLabel()), maxLines = 1, overflow = TextOverflow.Ellipsis) }
                    }
                }
                Text(
                    stringResource(state.inviteRole.description()),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            AppTextField(
                value = state.email,
                onValueChange = viewModel::editEmail,
                label = stringResource(R.string.field_email),
                leadingIcon = Icons.Outlined.AlternateEmail,
                keyboardType = KeyboardType.Email,
                imeAction = ImeAction.Send,
                onImeAction = viewModel::invite,
                error = if (state.emailError) stringResource(R.string.validation_email) else null,
                maxLength = 254,
            )
            PrimaryButton(text = stringResource(R.string.members_invite), onClick = viewModel::invite, loading = state.inviting)
        }
    }
    if (members.invites.isNotEmpty()) {
        FormSection(title = stringResource(R.string.members_waiting_title)) {
            members.invites.forEach { invite ->
                PendingInviteRow(
                    invite = invite,
                    onCancel = if (canCancelInvite(state.myRole, invite.role)) {
                        { viewModel.cancelInvite(invite.id) }
                    } else {
                        null
                    },
                )
            }
        }
    }

    val (runners, others) = members.members.partition { it.role.runsLeague }
    FormSection(
        title = stringResource(R.string.members_coordinators_title),
        subtitle = stringResource(R.string.members_coordinators_hint),
    ) {
        runners.forEach { member -> PersonRow(member, state, viewModel) }
        if (state.myRole == LeagueRole.MAIN && state.mainCount <= 1) {
            Text(
                stringResource(R.string.members_sole_main_hint),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
    FormSection(
        title = pluralStringResource(R.plurals.members_count, others.size, others.size),
        subtitle = stringResource(if (isPublic) R.string.members_list_hint_public else R.string.members_list_hint),
    ) {
        if (others.isEmpty()) {
            Text(
                stringResource(R.string.members_empty),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        others.forEach { member -> PersonRow(member, state, viewModel) }
    }
}

@Composable
private fun PersonRow(member: LeagueMember, state: MembersUiState, viewModel: MembersViewModel) {
    MemberRow(
        member = member,
        isMe = member.userId == state.myId,
        options = memberOptions(state.myRole, state.myId, member, state.mainCount),
        onOption = { viewModel.choose(member, it) },
    )
}
