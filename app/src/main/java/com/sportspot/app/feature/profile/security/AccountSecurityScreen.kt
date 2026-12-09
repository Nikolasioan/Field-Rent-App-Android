package com.sportspot.app.feature.profile.security

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.outlined.AlternateEmail
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.MarkEmailUnread
import androidx.compose.material.icons.outlined.Verified
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sportspot.app.R
import com.sportspot.app.core.auth.SocialProvider
import com.sportspot.app.core.auth.rememberSocialSignIn
import com.sportspot.app.core.designsystem.components.dialog.ConfirmDialog
import com.sportspot.app.core.designsystem.components.state.errorMessage
import com.sportspot.app.core.designsystem.layout.Layout
import com.sportspot.app.core.designsystem.theme.Spacing
import com.sportspot.app.core.designsystem.theme.SuccessColor
import com.sportspot.app.core.designsystem.theme.WarningColor
import com.sportspot.app.feature.auth.components.availableProviders
import com.sportspot.app.feature.auth.components.displayName
import com.sportspot.app.feature.profile.components.SettingsGroup
import com.sportspot.app.feature.profile.components.SettingsRow
import com.sportspot.app.feature.profile.security.components.DeviceRow
import com.sportspot.app.feature.profile.security.components.ProviderRow

/** Email, password, connected Google/Facebook accounts and signed-in devices. */
@Composable
fun AccountSecurityScreen(
    onBack: () -> Unit,
    onVerifyEmail: () -> Unit,
    onChangeEmail: () -> Unit,
    onChangePassword: () -> Unit,
    viewModel: AccountSecurityViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }
    val social = rememberSocialSignIn(viewModel::onConnectResult)
    val message = state.message?.asString()
    LaunchedEffect(message) {
        if (message != null) {
            snackbar.showSnackbar(message)
            viewModel.messageShown()
        }
    }
    val user = state.user ?: return

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.security_title)) },
                navigationIcon = {
                    IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, stringResource(R.string.cd_back)) }
                },
            )
        },
        snackbarHost = { SnackbarHost(snackbar) },
    ) { padding ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(top = Spacing.sm, bottom = Spacing.xxl),
            verticalArrangement = Arrangement.spacedBy(Spacing.lg),
        ) {
            SettingsGroup(title = stringResource(R.string.security_section_email)) {
                SettingsRow(
                    icon = if (user.emailVerified) Icons.Outlined.Verified else Icons.Outlined.MarkEmailUnread,
                    title = user.email,
                    subtitle = stringResource(if (user.emailVerified) R.string.security_email_verified else R.string.security_email_unverified),
                    tint = if (user.emailVerified) SuccessColor else WarningColor,
                    onClick = if (user.emailVerified) onChangeEmail else onVerifyEmail,
                    showChevron = !user.emailVerified,
                )
                SettingsRow(
                    icon = Icons.Outlined.AlternateEmail,
                    title = stringResource(R.string.security_change_email),
                    onClick = onChangeEmail,
                    showDivider = false,
                )
            }

            SettingsGroup(title = stringResource(R.string.security_section_sign_in)) {
                SettingsRow(
                    icon = Icons.Outlined.Lock,
                    title = stringResource(if (user.hasPassword) R.string.profile_change_password else R.string.security_add_password),
                    subtitle = stringResource(if (user.hasPassword) R.string.security_password_set else R.string.security_password_not_set),
                    onClick = onChangePassword,
                    showDivider = true,
                )
                // Configured providers, plus any already linked (so they can still be disconnected).
                val providers = (availableProviders + user.providers.mapNotNull { SocialProvider.fromApi(it) }).distinct()
                providers.forEachIndexed { index, provider ->
                    ProviderRow(
                        provider = provider,
                        connected = provider.apiName in user.providers,
                        busy = state.providerBusy == provider,
                        enabled = state.providerBusy == null,
                        onConnect = {
                            viewModel.onConnectStarted(provider)
                            social.launch(provider)
                        },
                        onDisconnect = { viewModel.askUnlink(provider) },
                        showDivider = index < providers.lastIndex,
                    )
                }
            }

            SettingsGroup(title = stringResource(R.string.security_section_devices)) {
                when {
                    state.sessionsLoading -> Box(Modifier.fillMaxWidth().padding(Spacing.xl), Alignment.Center) {
                        CircularProgressIndicator()
                    }
                    state.sessionsError != null -> Column(
                        Modifier.fillMaxWidth().padding(Spacing.lg),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Text(errorMessage(state.sessionsError!!), style = MaterialTheme.typography.bodyMedium)
                        TextButton(onClick = viewModel::loadSessions) { Text(stringResource(R.string.action_retry)) }
                    }
                    else -> state.sessions.forEachIndexed { index, session ->
                        DeviceRow(
                            session = session,
                            busy = state.sessionBusy == session.id,
                            enabled = state.sessionBusy == null,
                            onSignOut = { viewModel.signOutDevice(session.id) },
                            showDivider = index < state.sessions.lastIndex,
                        )
                    }
                }
            }
            if (state.sessions.count { !it.current } > 0) {
                SettingsGroup(title = null) {
                    SettingsRow(
                        icon = Icons.AutoMirrored.Outlined.Logout,
                        title = stringResource(R.string.security_sign_out_others),
                        subtitle = stringResource(R.string.security_sign_out_others_hint),
                        onClick = viewModel::signOutOtherDevices,
                        tint = MaterialTheme.colorScheme.error,
                        showDivider = false,
                        showChevron = false,
                    )
                }
            }
            Spacer(Modifier.height(Spacing.sm))
            Text(
                stringResource(R.string.security_footer),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = Layout.gutter + Spacing.sm),
            )
        }
    }

    state.confirmUnlink?.let { provider ->
        ConfirmDialog(
            title = stringResource(R.string.security_disconnect_title, provider.displayName()),
            message = stringResource(R.string.security_disconnect_message, provider.displayName()),
            confirmLabel = stringResource(R.string.security_disconnect),
            onConfirm = viewModel::unlink,
            onDismiss = viewModel::dismissUnlink,
            destructive = true,
        )
    }
}
