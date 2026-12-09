package com.sportspot.app.feature.auth.verifyemail

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MarkEmailUnread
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
import androidx.compose.ui.text.style.TextAlign
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sportspot.app.R
import com.sportspot.app.core.designsystem.components.button.PrimaryButton
import com.sportspot.app.core.designsystem.components.textfield.CodeField
import com.sportspot.app.core.designsystem.theme.Spacing
import com.sportspot.app.feature.auth.components.AuthHeader
import com.sportspot.app.feature.auth.components.AuthNavIcon
import com.sportspot.app.feature.auth.components.AuthScaffold

@Composable
fun VerifyEmailScreen(
    onVerified: () -> Unit,
    onLater: () -> Unit,
    viewModel: VerifyEmailViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    LaunchedEffect(Unit) { viewModel.verified.collect { onVerified() } }
    VerifyEmailContent(
        state = state,
        onCodeChange = viewModel::onCodeChange,
        onVerify = viewModel::verify,
        onResend = viewModel::resend,
        onLater = onLater,
    )
}

@Composable
fun VerifyEmailContent(
    state: VerifyEmailUiState,
    onCodeChange: (String) -> Unit,
    onVerify: (String) -> Unit,
    onResend: () -> Unit,
    onLater: () -> Unit,
) {
    val focus = LocalFocusManager.current
    AuthScaffold(
        onNavigate = onLater,
        navIcon = AuthNavIcon.CLOSE,
        header = {
            AuthHeader(
                title = stringResource(R.string.verify_title),
                subtitle = stringResource(R.string.verify_subtitle, state.email),
                icon = Icons.Filled.MarkEmailUnread,
            )
        },
    ) {
        CodeField(
            value = state.code,
            onValueChange = onCodeChange,
            label = stringResource(R.string.field_code),
            error = state.codeError?.asString(),
            enabled = !state.isVerifying,
            onComplete = { focus.clearFocus(); onVerify(it) },
        )
        PrimaryButton(
            text = stringResource(R.string.verify_action),
            onClick = { focus.clearFocus(); onVerify(state.code) },
            loading = state.isVerifying,
            enabled = state.code.length == 6,
        )
        Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(Spacing.xs)) {
            state.message?.let {
                Text(it.asString(), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.primary, textAlign = TextAlign.Center)
            }
            Text(
                stringResource(R.string.verify_no_email),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
            TextButton(onClick = onResend, enabled = state.resendIn == 0 && !state.isResending) {
                Text(
                    if (state.resendIn > 0) {
                        stringResource(R.string.verify_resend_in, state.resendIn)
                    } else {
                        stringResource(R.string.reset_resend)
                    },
                )
            }
            TextButton(onClick = onLater) { Text(stringResource(R.string.verify_later)) }
        }
    }
}
