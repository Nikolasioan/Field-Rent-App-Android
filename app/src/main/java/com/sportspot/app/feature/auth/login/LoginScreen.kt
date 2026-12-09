package com.sportspot.app.feature.auth.login

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sportspot.app.R
import com.sportspot.app.core.auth.SocialProvider
import com.sportspot.app.core.auth.rememberSocialSignIn
import com.sportspot.app.core.data.SignInOutcome
import com.sportspot.app.core.designsystem.components.button.PrimaryButton
import com.sportspot.app.core.designsystem.components.divider.LabeledDivider
import com.sportspot.app.core.designsystem.components.social.SocialButtonsLayout
import com.sportspot.app.core.designsystem.components.social.SocialSignInButtons
import com.sportspot.app.core.designsystem.components.textfield.AppTextField
import com.sportspot.app.core.designsystem.theme.Spacing
import com.sportspot.app.feature.auth.components.AuthHeader
import com.sportspot.app.feature.auth.components.AuthNavIcon
import com.sportspot.app.feature.auth.components.AuthScaffold
import com.sportspot.app.feature.auth.components.FormError
import com.sportspot.app.feature.auth.components.TermsNotice
import com.sportspot.app.feature.auth.components.availableProviders

@Composable
fun LoginScreen(
    onSignedIn: (SignInOutcome) -> Unit,
    onRegister: () -> Unit,
    onForgotPassword: () -> Unit,
    onBack: (() -> Unit)?,
    viewModel: LoginViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    LaunchedEffect(Unit) { viewModel.signedIn.collect { onSignedIn(it) } }
    val social = rememberSocialSignIn(viewModel::onSocialResult)

    LoginContent(
        state = state,
        providers = availableProviders,
        onEmailChange = viewModel::onEmailChange,
        onPasswordChange = viewModel::onPasswordChange,
        onSubmit = viewModel::submit,
        onSocial = { provider ->
            viewModel.onSocialStarted(provider)
            social.launch(provider)
        },
        onForgotPassword = onForgotPassword,
        onRegister = onRegister,
        onBack = onBack,
    )
}

/** Stateless sign-in page (previewed in screenshot tests). */
@Composable
fun LoginContent(
    state: LoginUiState,
    providers: List<SocialProvider>,
    onEmailChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onSubmit: () -> Unit,
    onSocial: (SocialProvider) -> Unit,
    onForgotPassword: () -> Unit,
    onRegister: () -> Unit,
    onBack: (() -> Unit)?,
) {
    val focus = LocalFocusManager.current
    AuthScaffold(
        onNavigate = onBack,
        navIcon = AuthNavIcon.CLOSE,
        header = { AuthHeader(stringResource(R.string.login_title), stringResource(R.string.login_subtitle)) },
    ) {

        if (providers.isNotEmpty()) {
            SocialSignInButtons(
                providers = providers,
                onClick = { focus.clearFocus(); onSocial(it) },
                loading = state.socialLoading,
                enabled = !state.busy,
                layout = SocialButtonsLayout.ROW,
            )
            LabeledDivider(stringResource(R.string.auth_or_email))
        }

        Column(verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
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
            AppTextField(
                value = state.password,
                onValueChange = onPasswordChange,
                label = stringResource(R.string.field_password),
                leadingIcon = Icons.Outlined.Lock,
                isPassword = true,
                imeAction = ImeAction.Done,
                onImeAction = { focus.clearFocus(); onSubmit() },
                error = state.passwordError?.let { stringResource(it) },
                maxLength = 128,
                enabled = !state.busy,
            )
            TextButton(onClick = onForgotPassword, modifier = Modifier.align(Alignment.End)) {
                Text(stringResource(R.string.login_forgot_password))
            }
        }

        state.error?.let { FormError(it.asString()) }

        PrimaryButton(
            text = stringResource(R.string.action_sign_in),
            onClick = { focus.clearFocus(); onSubmit() },
            loading = state.isLoading,
            enabled = state.socialLoading == null,
        )
        FlowRow(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalArrangement = Arrangement.Center,
            itemVerticalAlignment = Alignment.CenterVertically,
        ) {
            Text(stringResource(R.string.login_no_account), style = MaterialTheme.typography.bodyMedium)
            TextButton(onClick = onRegister) { Text(stringResource(R.string.action_create_account)) }
        }
        // Google and Facebook can create an account from this page too.
        if (providers.isNotEmpty()) TermsNotice(R.string.legal_consent_social, Modifier.fillMaxWidth())
    }
}
