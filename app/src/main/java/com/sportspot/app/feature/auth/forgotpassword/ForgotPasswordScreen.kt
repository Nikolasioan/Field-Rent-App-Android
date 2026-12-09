package com.sportspot.app.feature.auth.forgotpassword

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.LockReset
import androidx.compose.material.icons.filled.MarkEmailRead
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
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
import com.sportspot.app.core.designsystem.components.button.PrimaryButton
import com.sportspot.app.core.designsystem.components.textfield.AppTextField
import com.sportspot.app.core.designsystem.components.textfield.CodeField
import com.sportspot.app.core.designsystem.theme.Spacing
import com.sportspot.app.feature.auth.components.AuthHeader
import com.sportspot.app.feature.auth.components.AuthScaffold
import com.sportspot.app.feature.auth.components.FormError

@Composable
fun ForgotPasswordScreen(onDone: () -> Unit, onBack: () -> Unit, viewModel: ForgotPasswordViewModel = hiltViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    ForgotPasswordContent(
        state = state,
        onEmailChange = viewModel::onEmailChange,
        onRequestCode = viewModel::requestCode,
        onCodeChange = viewModel::onCodeChange,
        onPasswordChange = viewModel::onPasswordChange,
        onReset = viewModel::reset,
        onResend = viewModel::backToRequest,
        onDone = onDone,
        onBack = onBack,
    )
}

@Composable
fun ForgotPasswordContent(
    state: ForgotPasswordUiState,
    onEmailChange: (String) -> Unit,
    onRequestCode: () -> Unit,
    onCodeChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onReset: () -> Unit,
    onResend: () -> Unit,
    onDone: () -> Unit,
    onBack: () -> Unit,
) {
    val focus = LocalFocusManager.current
    AuthScaffold(
        onNavigate = if (state.step == ResetStep.DONE) null else onBack,
        header = {
            AnimatedContent(targetState = state.step, label = "reset-header") { step ->
                when (step) {
                    ResetStep.REQUEST -> AuthHeader(
                        stringResource(R.string.forgot_title),
                        stringResource(R.string.forgot_subtitle),
                        icon = Icons.Filled.LockReset,
                    )
                    ResetStep.RESET -> AuthHeader(
                        stringResource(R.string.reset_title),
                        stringResource(R.string.reset_subtitle, state.email),
                        icon = Icons.Filled.MarkEmailRead,
                    )
                    ResetStep.DONE -> AuthHeader(
                        stringResource(R.string.reset_done_title),
                        stringResource(R.string.reset_done_message),
                        icon = Icons.Filled.CheckCircle,
                    )
                }
            }
        },
    ) {
        AnimatedContent(targetState = state.step, label = "reset-step") { step ->
            Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(Spacing.lg)) {
                when (step) {
                    ResetStep.REQUEST -> {
                        AppTextField(
                            value = state.email,
                            onValueChange = onEmailChange,
                            label = stringResource(R.string.field_email),
                            leadingIcon = Icons.Outlined.Email,
                            keyboardType = KeyboardType.Email,
                            imeAction = ImeAction.Done,
                            onImeAction = { focus.clearFocus(); onRequestCode() },
                            error = state.emailError?.let { stringResource(it) },
                            maxLength = 254,
                        )
                        state.error?.let { FormError(it.asString()) }
                        PrimaryButton(
                            stringResource(R.string.forgot_send_code),
                            { focus.clearFocus(); onRequestCode() },
                            loading = state.isLoading,
                        )
                    }
                    ResetStep.RESET -> {
                        CodeField(
                            value = state.code,
                            onValueChange = onCodeChange,
                            label = stringResource(R.string.field_code),
                            error = state.codeError?.let { stringResource(it) },
                        )
                        AppTextField(
                            value = state.newPassword,
                            onValueChange = onPasswordChange,
                            label = stringResource(R.string.field_new_password),
                            leadingIcon = Icons.Outlined.Lock,
                            isPassword = true,
                            imeAction = ImeAction.Done,
                            onImeAction = { focus.clearFocus(); onReset() },
                            supportingText = stringResource(R.string.password_rules),
                            error = state.passwordError?.let { stringResource(it) },
                            maxLength = 128,
                        )
                        state.error?.let { FormError(it.asString()) }
                        PrimaryButton(stringResource(R.string.reset_action), { focus.clearFocus(); onReset() }, loading = state.isLoading)
                        TextButton(onClick = onResend, modifier = Modifier.align(Alignment.CenterHorizontally)) {
                            Text(stringResource(R.string.reset_resend))
                        }
                    }
                    ResetStep.DONE -> {
                        PrimaryButton(stringResource(R.string.action_continue), onDone)
                    }
                }
            }
        }
    }
}
