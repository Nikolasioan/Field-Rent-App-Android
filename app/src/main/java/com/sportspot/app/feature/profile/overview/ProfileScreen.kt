package com.sportspot.app.feature.profile.overview

import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.DeleteForever
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.MailOutline
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Security
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sportspot.app.BuildConfig
import com.sportspot.app.R
import com.sportspot.app.core.designsystem.components.dialog.ConfirmDialog
import com.sportspot.app.core.designsystem.components.textfield.AppTextField
import com.sportspot.app.core.designsystem.layout.Layout
import com.sportspot.app.core.designsystem.theme.Spacing
import com.sportspot.app.core.util.ExternalActions
import com.sportspot.app.feature.auth.components.VerifyEmailBanner
import com.sportspot.app.feature.profile.components.ProfileHeader
import com.sportspot.app.feature.profile.components.SettingsGroup
import com.sportspot.app.feature.profile.components.SettingsRow
import com.sportspot.app.feature.profile.components.SettingsSwitchRow
import com.sportspot.app.feature.profile.overview.components.GuestProfileContent
import com.sportspot.app.feature.profile.overview.components.HandOverLeaguesDialog

private const val SUPPORT_EMAIL = "support@sportspot.app"

@Composable
fun ProfileScreen(
    onSignIn: () -> Unit,
    onCreateAccount: () -> Unit,
    onRegisterVenue: () -> Unit,
    onEditProfile: () -> Unit,
    onAccountSecurity: () -> Unit,
    onNotifications: () -> Unit,
    onVerifyEmail: () -> Unit,
    onLeagueMembers: (String) -> Unit,
    onLeague: (String) -> Unit,
    viewModel: ProfileViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val user = state.user

    val openLanguage: (() -> Unit)? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        {
            val intent = Intent(Settings.ACTION_APP_LOCALE_SETTINGS, Uri.fromParts("package", context.packageName, null))
            runCatching { context.startActivity(intent) }
        }
    } else {
        null
    }
    val language = LocalConfiguration.current.locales[0].displayLanguage.replaceFirstChar { it.uppercase() }
    val openSupport: () -> Unit = { ExternalActions.email(context, SUPPORT_EMAIL, context.getString(R.string.profile_support_subject)) }

    if (user == null) {
        GuestProfileContent(
            onSignIn = onSignIn,
            onCreateAccount = onCreateAccount,
            onRegisterVenue = onRegisterVenue,
            onSupport = openSupport,
            version = BuildConfig.VERSION_NAME,
            language = language,
            onLanguage = openLanguage,
        )
        return
    }

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(bottom = Spacing.xl),
        verticalArrangement = Arrangement.spacedBy(Spacing.lg),
    ) {
        TopAppBar(title = { Text(stringResource(R.string.profile_title), style = MaterialTheme.typography.headlineSmall) })

        ProfileHeader(
            initials = user.initials,
            name = user.fullName,
            subtitle = user.email,
            badge = if (user.isOwner) stringResource(R.string.profile_badge_owner) else null,
        )
        if (!user.emailVerified) {
            VerifyEmailBanner(onVerify = onVerifyEmail, modifier = Modifier.padding(horizontal = Layout.gutter))
        }
        SettingsGroup(title = stringResource(R.string.profile_section_account)) {
            SettingsRow(
                icon = Icons.Outlined.Edit,
                title = stringResource(R.string.profile_edit),
                subtitle = user.phone ?: stringResource(R.string.profile_no_phone),
                onClick = onEditProfile,
            )
            SettingsRow(
                icon = Icons.Outlined.Security,
                title = stringResource(R.string.security_title),
                subtitle = stringResource(R.string.security_row_hint),
                onClick = onAccountSecurity,
                showDivider = false,
            )
        }

        SettingsGroup(title = stringResource(R.string.profile_section_app)) {
            SettingsRow(
                icon = Icons.Outlined.Notifications,
                title = stringResource(R.string.notif_settings_title),
                subtitle = stringResource(R.string.notif_settings_row_hint),
                onClick = onNotifications,
            )
            SettingsSwitchRow(
                icon = Icons.Outlined.AutoAwesome,
                title = stringResource(R.string.profile_personalization),
                subtitle = stringResource(
                    if (state.personalizationEnabled) R.string.profile_personalization_hint else R.string.profile_personalization_off_hint,
                ),
                checked = state.personalizationEnabled,
                onCheckedChange = viewModel::setPersonalization,
                enabled = state.personalizationPending == null,
            )
            if (openLanguage != null) {
                SettingsRow(
                    icon = Icons.Outlined.Language,
                    title = stringResource(R.string.profile_language),
                    subtitle = language,
                    onClick = openLanguage,
                )
            }
            SettingsRow(
                icon = Icons.Outlined.MailOutline,
                title = stringResource(R.string.profile_support),
                subtitle = SUPPORT_EMAIL,
                onClick = openSupport,
                showDivider = false,
            )
        }

        SettingsGroup(title = null) {
            SettingsRow(
                icon = Icons.AutoMirrored.Outlined.Logout,
                title = stringResource(R.string.action_sign_out),
                onClick = viewModel::signOut,
                showChevron = false,
            )
            SettingsRow(
                icon = Icons.Outlined.DeleteForever,
                title = stringResource(R.string.profile_delete_account),
                onClick = viewModel::openDeleteDialog,
                tint = MaterialTheme.colorScheme.error,
                showDivider = false,
                showChevron = false,
            )
        }

        Text(
            stringResource(R.string.profile_version, BuildConfig.VERSION_NAME),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth().padding(horizontal = Layout.gutter),
        )
    }

    if (state.deleteDialogOpen) DeleteAccountDialog(state, viewModel)
    if (state.leaguesToHandOver.isNotEmpty()) {
        HandOverLeaguesDialog(
            leagues = state.leaguesToHandOver,
            onHandOver = { viewModel.closeHandOver(); onLeagueMembers(it) },
            onOpenLeague = { viewModel.closeHandOver(); onLeague(it) },
            onDismiss = viewModel::closeHandOver,
        )
    }
}

@Composable
private fun DeleteAccountDialog(state: ProfileUiState, viewModel: ProfileViewModel) {
    val usesCode = state.deleteUsesCode
    ConfirmDialog(
        title = stringResource(R.string.profile_delete_title),
        message = "",
        confirmLabel = stringResource(R.string.profile_delete_confirm),
        onConfirm = viewModel::deleteAccount,
        onDismiss = viewModel::closeDeleteDialog,
        destructive = true,
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(Spacing.md)) {
            Text(stringResource(if (usesCode) R.string.profile_delete_message_code else R.string.profile_delete_message))
            if (usesCode && !state.deleteCodeSent) {
                OutlinedButton(onClick = viewModel::sendDeleteCode, enabled = !state.sendingDeleteCode) {
                    Text(stringResource(R.string.forgot_send_code))
                }
            } else {
                AppTextField(
                    value = state.deleteSecret,
                    onValueChange = viewModel::onDeleteSecretChange,
                    label = stringResource(if (usesCode) R.string.field_code else R.string.field_password),
                    isPassword = !usesCode,
                    keyboardType = if (usesCode) KeyboardType.NumberPassword else KeyboardType.Text,
                    imeAction = ImeAction.Done,
                    enabled = !state.deleting,
                    maxLength = if (usesCode) 6 else 128,
                )
            }
            state.deleteError?.let { Text(it.asString(), color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall) }
        }
    }
}
