package com.sportspot.app.feature.profile.overview

import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.outlined.DeleteForever
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.MailOutline
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sportspot.app.BuildConfig
import com.sportspot.app.R
import com.sportspot.app.core.designsystem.components.button.PrimaryButton
import com.sportspot.app.core.designsystem.components.button.SecondaryButton
import com.sportspot.app.core.designsystem.components.dialog.ConfirmDialog
import com.sportspot.app.core.designsystem.components.state.EmptyState
import com.sportspot.app.core.designsystem.components.textfield.AppTextField
import com.sportspot.app.core.designsystem.theme.Spacing
import com.sportspot.app.core.util.ExternalActions
import com.sportspot.app.feature.profile.components.ProfileHeader
import com.sportspot.app.feature.profile.components.SettingsGroup
import com.sportspot.app.feature.profile.components.SettingsRow
import androidx.compose.material.icons.outlined.AccountCircle
import androidx.compose.ui.text.input.ImeAction

private const val SUPPORT_EMAIL = "support@sportspot.app"

@Composable
fun ProfileScreen(
    onSignIn: () -> Unit,
    onCreateAccount: () -> Unit,
    onRegisterVenue: () -> Unit,
    onEditProfile: () -> Unit,
    onChangePassword: () -> Unit,
    viewModel: ProfileViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val user = state.user

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        TopAppBar(title = { Text(stringResource(R.string.profile_title), style = MaterialTheme.typography.headlineSmall) })

        if (user == null) {
            EmptyState(
                icon = Icons.Outlined.AccountCircle,
                title = stringResource(R.string.profile_guest_title),
                message = stringResource(R.string.profile_guest_message),
            )
            Column(
                Modifier.fillMaxWidth().padding(horizontal = Spacing.screen),
                verticalArrangement = Arrangement.spacedBy(Spacing.md),
            ) {
                PrimaryButton(text = stringResource(R.string.action_sign_in), onClick = onSignIn)
                SecondaryButton(text = stringResource(R.string.action_create_account), onClick = onCreateAccount)
            }
            Spacer(Modifier.height(Spacing.xl))
            SettingsGroup(title = stringResource(R.string.profile_section_business)) {
                SettingsRow(
                    icon = Icons.Outlined.Storefront,
                    title = stringResource(R.string.profile_register_venue),
                    subtitle = stringResource(R.string.profile_register_venue_hint),
                    onClick = onRegisterVenue,
                    showDivider = false,
                )
            }
        } else {
            ProfileHeader(
                initials = user.initials,
                name = user.fullName,
                subtitle = user.email,
                badge = if (user.isOwner) stringResource(R.string.profile_badge_owner) else null,
            )
            Spacer(Modifier.height(Spacing.md))
            SettingsGroup(title = stringResource(R.string.profile_section_account)) {
                SettingsRow(
                    icon = Icons.Outlined.Edit,
                    title = stringResource(R.string.profile_edit),
                    subtitle = user.phone ?: stringResource(R.string.profile_no_phone),
                    onClick = onEditProfile,
                )
                SettingsRow(
                    icon = Icons.Outlined.Lock,
                    title = stringResource(R.string.profile_change_password),
                    onClick = onChangePassword,
                    showDivider = false,
                )
            }
        }

        Spacer(Modifier.height(Spacing.lg))
        SettingsGroup(title = stringResource(R.string.profile_section_app)) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                SettingsRow(
                    icon = Icons.Outlined.Language,
                    title = stringResource(R.string.profile_language),
                    subtitle = LocalConfiguration.current.locales[0].displayLanguage.replaceFirstChar { it.uppercase() },
                    onClick = {
                        val intent = Intent(Settings.ACTION_APP_LOCALE_SETTINGS, Uri.fromParts("package", context.packageName, null))
                        runCatching { context.startActivity(intent) }
                    },
                )
            }
            SettingsRow(
                icon = Icons.Outlined.MailOutline,
                title = stringResource(R.string.profile_support),
                subtitle = SUPPORT_EMAIL,
                onClick = { ExternalActions.email(context, SUPPORT_EMAIL, context.getString(R.string.profile_support_subject)) },
                showDivider = false,
            )
        }

        if (user != null) {
            Spacer(Modifier.height(Spacing.lg))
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
        }

        Text(
            stringResource(R.string.profile_version, BuildConfig.VERSION_NAME),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth().padding(vertical = 24.dp).align(Alignment.CenterHorizontally),
        )
    }

    if (state.deleteDialogOpen) {
        ConfirmDialog(
            title = stringResource(R.string.profile_delete_title),
            message = stringResource(R.string.profile_delete_message),
            confirmLabel = stringResource(R.string.profile_delete_confirm),
            onConfirm = viewModel::deleteAccount,
            onDismiss = viewModel::closeDeleteDialog,
            destructive = true,
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(Spacing.md)) {
                Text(stringResource(R.string.profile_delete_message))
                AppTextField(
                    value = state.deletePassword,
                    onValueChange = viewModel::onDeletePasswordChange,
                    label = stringResource(R.string.field_password),
                    isPassword = true,
                    imeAction = ImeAction.Done,
                    enabled = !state.deleting,
                    error = state.deleteError?.asString(),
                )
            }
        }
    }
}
