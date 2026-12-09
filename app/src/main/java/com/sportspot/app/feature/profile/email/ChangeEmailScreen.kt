package com.sportspot.app.feature.profile.email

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
import com.sportspot.app.core.designsystem.components.button.PrimaryButton
import com.sportspot.app.core.designsystem.components.scaffold.FormPageScaffold
import com.sportspot.app.core.designsystem.components.textfield.AppTextField
import com.sportspot.app.core.designsystem.components.textfield.CodeField
import com.sportspot.app.feature.auth.components.FormError

@Composable
fun ChangeEmailScreen(onBack: () -> Unit, onChanged: () -> Unit, viewModel: ChangeEmailViewModel = hiltViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    LaunchedEffect(Unit) { viewModel.done.collect { onChanged() } }
    val focus = LocalFocusManager.current

    FormPageScaffold(
        title = stringResource(R.string.security_change_email),
        onBack = if (state.step == ChangeEmailStep.CONFIRM) viewModel::back else onBack,
    ) {
        when (state.step) {
            ChangeEmailStep.ENTER -> {
                Text(
                    stringResource(R.string.change_email_hint, state.currentEmail),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                AppTextField(
                    value = state.newEmail,
                    onValueChange = viewModel::onEmailChange,
                    label = stringResource(R.string.field_new_email),
                    leadingIcon = Icons.Outlined.Email,
                    keyboardType = KeyboardType.Email,
                    imeAction = if (state.hasPassword) ImeAction.Next else ImeAction.Done,
                    onImeAction = { if (!state.hasPassword) { focus.clearFocus(); viewModel.sendCode() } },
                    error = state.emailError?.let { stringResource(it) },
                    maxLength = 254,
                )
                if (state.hasPassword) {
                    AppTextField(
                        value = state.password,
                        onValueChange = viewModel::onPasswordChange,
                        label = stringResource(R.string.field_password),
                        leadingIcon = Icons.Outlined.Lock,
                        isPassword = true,
                        imeAction = ImeAction.Done,
                        onImeAction = { focus.clearFocus(); viewModel.sendCode() },
                        supportingText = stringResource(R.string.change_email_password_hint),
                        error = state.passwordError?.let { stringResource(it) },
                        maxLength = 128,
                    )
                }
                state.error?.let { FormError(it.asString()) }
                PrimaryButton(
                    stringResource(R.string.forgot_send_code),
                    { focus.clearFocus(); viewModel.sendCode() },
                    loading = state.isLoading,
                )
            }
            ChangeEmailStep.CONFIRM -> {
                Text(
                    stringResource(R.string.change_email_code_hint, state.newEmail.trim()),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                CodeField(
                    value = state.code,
                    onValueChange = viewModel::onCodeChange,
                    label = stringResource(R.string.field_code),
                    error = state.codeError?.asString(),
                    enabled = !state.isLoading,
                    onComplete = { focus.clearFocus(); viewModel.confirm(it) },
                )
                state.error?.let { FormError(it.asString()) }
                PrimaryButton(
                    stringResource(R.string.change_email_confirm),
                    { focus.clearFocus(); viewModel.confirm() },
                    loading = state.isLoading,
                    enabled = state.code.length == 6,
                )
                TextButton(onClick = viewModel::back, modifier = Modifier.align(Alignment.CenterHorizontally)) {
                    Text(stringResource(R.string.change_email_use_other))
                }
            }
        }
    }
}
