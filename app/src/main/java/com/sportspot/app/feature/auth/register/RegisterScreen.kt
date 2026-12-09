package com.sportspot.app.feature.auth.register

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Phone
import androidx.compose.material.icons.outlined.SportsSoccer
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.material3.TextButton
import com.sportspot.app.R
import com.sportspot.app.core.auth.SocialProvider
import com.sportspot.app.core.auth.rememberSocialSignIn
import com.sportspot.app.core.data.SignInOutcome
import com.sportspot.app.core.designsystem.components.button.PrimaryButton
import com.sportspot.app.core.designsystem.components.divider.LabeledDivider
import com.sportspot.app.core.designsystem.components.social.SocialButtonIntent
import com.sportspot.app.core.designsystem.components.social.SocialButtonsLayout
import com.sportspot.app.core.designsystem.components.social.SocialSignInButtons
import com.sportspot.app.core.designsystem.components.textfield.AppTextField
import com.sportspot.app.core.designsystem.theme.Spacing
import com.sportspot.app.feature.auth.components.AuthHeader
import com.sportspot.app.feature.auth.components.AuthScaffold
import com.sportspot.app.feature.auth.components.FormError
import com.sportspot.app.feature.auth.components.TermsNotice
import com.sportspot.app.feature.auth.components.availableProviders
import com.sportspot.app.feature.auth.register.components.AccountTypeCard

@Composable
fun RegisterScreen(
    onNeedsVerification: () -> Unit,
    onSignedIn: (SignInOutcome) -> Unit,
    onBack: () -> Unit,
    onSignInInstead: () -> Unit,
    onForgotPassword: () -> Unit,
    viewModel: RegisterViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    LaunchedEffect(Unit) {
        viewModel.events.collect { event ->
            when (event) {
                RegisterEvent.NeedsEmailVerification -> onNeedsVerification()
                is RegisterEvent.SignedIn -> onSignedIn(event.outcome)
            }
        }
    }
    val social = rememberSocialSignIn(viewModel::onSocialResult)
    RegisterContent(
        state = state,
        providers = availableProviders,
        onOwnerChange = viewModel::setOwner,
        onNameChange = viewModel::onNameChange,
        onEmailChange = viewModel::onEmailChange,
        onPhoneChange = viewModel::onPhoneChange,
        onPasswordChange = viewModel::onPasswordChange,
        onSubmit = viewModel::submit,
        onSocial = { provider ->
            viewModel.onSocialStarted(provider)
            social.launch(provider)
        },
        onBack = onBack,
        onSignInInstead = onSignInInstead,
        onForgotPassword = onForgotPassword,
    )
}

@Composable
fun RegisterContent(
    state: RegisterUiState,
    providers: List<SocialProvider>,
    onOwnerChange: (Boolean) -> Unit,
    onNameChange: (String) -> Unit,
    onEmailChange: (String) -> Unit,
    onPhoneChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onSubmit: () -> Unit,
    onSocial: (SocialProvider) -> Unit,
    onBack: () -> Unit,
    onSignInInstead: () -> Unit = {},
    onForgotPassword: () -> Unit = {},
) {
    val focus = LocalFocusManager.current
    AuthScaffold(
        onNavigate = onBack,
        header = { AuthHeader(stringResource(R.string.register_title), stringResource(R.string.register_subtitle)) },
    ) {

        AccountTypeChoice(isOwner = state.isOwner, onOwnerChange = onOwnerChange)

        if (providers.isNotEmpty()) {
            SocialSignInButtons(
                providers = providers,
                onClick = { focus.clearFocus(); onSocial(it) },
                loading = state.socialLoading,
                enabled = !state.busy,
                intent = SocialButtonIntent.SIGN_UP,
                layout = SocialButtonsLayout.ROW,
            )
            LabeledDivider(stringResource(R.string.auth_or_email))
        }

        Column(verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
            AppTextField(
                value = state.fullName,
                onValueChange = onNameChange,
                label = stringResource(R.string.field_full_name),
                leadingIcon = Icons.Outlined.Person,
                error = state.nameError?.let { stringResource(it) },
                maxLength = 100,
                enabled = !state.busy,
            )
            AppTextField(
                value = state.email,
                onValueChange = onEmailChange,
                label = stringResource(R.string.field_email),
                leadingIcon = Icons.Outlined.Email,
                keyboardType = KeyboardType.Email,
                error = state.emailError?.let { stringResource(it) },
                maxLength = 254,
                enabled = !state.busy,
            )
            if (state.emailError == R.string.validation_email_taken) {
                // Most often the person already signed up some time ago: offer the ways back in.
                FlowRow(horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                    TextButton(onClick = onSignInInstead) { Text(stringResource(R.string.register_sign_in_instead)) }
                    TextButton(onClick = onForgotPassword) { Text(stringResource(R.string.login_forgot_password)) }
                }
            }
            AppTextField(
                value = state.phone,
                onValueChange = onPhoneChange,
                label = stringResource(if (state.isOwner) R.string.field_phone else R.string.field_phone_optional),
                leadingIcon = Icons.Outlined.Phone,
                keyboardType = KeyboardType.Phone,
                supportingText = stringResource(R.string.register_phone_hint),
                error = state.phoneError?.let { stringResource(it) },
                maxLength = 32,
                enabled = !state.busy,
            )
            AppTextField(
                value = state.password,
                onValueChange = onPasswordChange,
                label = stringResource(R.string.field_password),
                leadingIcon = Icons.Outlined.Lock,
                isPassword = true,
                imeAction = ImeAction.Done,
                onImeAction = { focus.clearFocus(); onSubmit() },
                supportingText = stringResource(R.string.password_rules),
                error = state.passwordError?.let { stringResource(it) },
                maxLength = 128,
                enabled = !state.busy,
            )
        }
        state.error?.let { FormError(it.asString()) }
        PrimaryButton(
            text = stringResource(R.string.action_create_account),
            onClick = { focus.clearFocus(); onSubmit() },
            loading = state.isLoading,
            enabled = state.socialLoading == null,
        )
        Text(
            stringResource(R.string.register_verify_note),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        TermsNotice(R.string.legal_consent_sign_up, Modifier.fillMaxWidth())
    }
}

/**
 * Side by side, with equal heights, when there is room; stacked on narrow screens or with large
 * text, so words never break mid-way.
 */
@Composable
private fun AccountTypeChoice(isOwner: Boolean, onOwnerChange: (Boolean) -> Unit) {
    BoxWithConstraints(Modifier.selectableGroup()) {
        val stacked = maxWidth / LocalDensity.current.fontScale < 300.dp
        val player: @Composable (Modifier) -> Unit = { modifier ->
            AccountTypeCard(
                title = stringResource(R.string.register_type_player),
                subtitle = stringResource(R.string.register_type_player_hint),
                icon = Icons.Outlined.SportsSoccer,
                selected = !isOwner,
                onClick = { onOwnerChange(false) },
                modifier = modifier,
            )
        }
        val owner: @Composable (Modifier) -> Unit = { modifier ->
            AccountTypeCard(
                title = stringResource(R.string.register_type_owner),
                subtitle = stringResource(R.string.register_type_owner_hint),
                icon = Icons.Outlined.Storefront,
                selected = isOwner,
                onClick = { onOwnerChange(true) },
                modifier = modifier,
            )
        }
        if (stacked) {
            Column(verticalArrangement = Arrangement.spacedBy(Spacing.md)) {
                player(Modifier.fillMaxWidth())
                owner(Modifier.fillMaxWidth())
            }
        } else {
            Row(Modifier.height(IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(Spacing.md)) {
                player(Modifier.weight(1f).fillMaxHeight())
                owner(Modifier.weight(1f).fillMaxHeight())
            }
        }
    }
}
