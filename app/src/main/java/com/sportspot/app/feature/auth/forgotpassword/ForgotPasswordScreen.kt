package com.sportspot.app.feature.auth.forgotpassword

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.CheckCircle

import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sportspot.app.R
import com.sportspot.app.core.designsystem.components.button.PrimaryButton
import com.sportspot.app.core.designsystem.components.state.EmptyState
import com.sportspot.app.core.designsystem.components.textfield.AppTextField
import com.sportspot.app.core.designsystem.theme.Spacing
import com.sportspot.app.feature.auth.components.AuthHeader

@Composable
fun ForgotPasswordScreen(onDone: () -> Unit, onBack: () -> Unit, viewModel: ForgotPasswordViewModel = hiltViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    Scaffold(
        topBar = {
            TopAppBar(
                title = {},
                navigationIcon = {
                    IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, stringResource(R.string.cd_back)) }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background),
            )
        },
        containerColor = MaterialTheme.colorScheme.background,
    ) { padding ->
        AnimatedContent(targetState = state.step, label = "reset-step", modifier = Modifier.padding(padding)) { step ->
            Column(
                Modifier
                    .fillMaxSize()
                    .imePadding()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = Spacing.screen, vertical = Spacing.lg),
                verticalArrangement = Arrangement.spacedBy(Spacing.md),
            ) {
                when (step) {
                    ResetStep.REQUEST -> {
                        AuthHeader(stringResource(R.string.forgot_title), stringResource(R.string.forgot_subtitle))
                        AppTextField(
                            value = state.email,
                            onValueChange = viewModel::onEmailChange,
                            label = stringResource(R.string.field_email),
                            leadingIcon = Icons.Outlined.Email,
                            keyboardType = KeyboardType.Email,
                            imeAction = ImeAction.Done,
                            onImeAction = viewModel::requestCode,
                            error = state.emailError?.let { stringResource(it) },
                        )
                        state.error?.let { Text(it.asString(), color = MaterialTheme.colorScheme.error) }
                        PrimaryButton(stringResource(R.string.forgot_send_code), viewModel::requestCode, loading = state.isLoading)
                    }
                    ResetStep.RESET -> {
                        AuthHeader(
                            stringResource(R.string.reset_title),
                            stringResource(R.string.reset_subtitle, state.email),
                        )
                        AppTextField(
                            value = state.code,
                            onValueChange = viewModel::onCodeChange,
                            label = stringResource(R.string.field_code),
                            leadingIcon = Icons.Outlined.Lock,
                            keyboardType = KeyboardType.NumberPassword,
                            error = state.codeError?.let { stringResource(it) },
                        )
                        AppTextField(
                            value = state.newPassword,
                            onValueChange = viewModel::onPasswordChange,
                            label = stringResource(R.string.field_new_password),
                            leadingIcon = Icons.Outlined.Lock,
                            isPassword = true,
                            imeAction = ImeAction.Done,
                            onImeAction = viewModel::reset,
                            supportingText = stringResource(R.string.password_rules),
                            error = state.passwordError?.let { stringResource(it) },
                        )
                        state.error?.let { Text(it.asString(), color = MaterialTheme.colorScheme.error) }
                        PrimaryButton(stringResource(R.string.reset_action), viewModel::reset, loading = state.isLoading)
                        TextButton(onClick = viewModel::backToRequest) { Text(stringResource(R.string.reset_resend)) }
                    }
                    ResetStep.DONE -> {
                        EmptyState(
                            icon = Icons.Outlined.CheckCircle,
                            title = stringResource(R.string.reset_done_title),
                            message = stringResource(R.string.reset_done_message),
                            actionLabel = stringResource(R.string.action_sign_in),
                            onAction = onDone,
                        )
                    }
                }
            }
        }
    }
}
