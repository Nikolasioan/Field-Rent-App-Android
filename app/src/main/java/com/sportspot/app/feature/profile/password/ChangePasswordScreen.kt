package com.sportspot.app.feature.profile.password

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.LockReset
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sportspot.app.R
import com.sportspot.app.core.designsystem.components.button.PrimaryButton
import com.sportspot.app.core.designsystem.components.textfield.AppTextField
import com.sportspot.app.core.designsystem.theme.Spacing

@Composable
fun ChangePasswordScreen(
    onBack: () -> Unit,
    onChanged: () -> Unit,
    viewModel: ChangePasswordViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    LaunchedEffect(Unit) { viewModel.changed.collect { onChanged() } }
    val focus = LocalFocusManager.current

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.profile_change_password)) },
                navigationIcon = {
                    IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, stringResource(R.string.cd_back)) }
                },
            )
        },
    ) { padding ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(Spacing.screen),
            verticalArrangement = Arrangement.spacedBy(Spacing.md),
        ) {
            Text(
                stringResource(R.string.change_password_hint),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            AppTextField(
                value = state.current,
                onValueChange = viewModel::onCurrentChange,
                label = stringResource(R.string.field_current_password),
                leadingIcon = Icons.Outlined.Lock,
                isPassword = true,
                error = state.currentError?.let { stringResource(it) },
                maxLength = 128,
            )
            AppTextField(
                value = state.new,
                onValueChange = viewModel::onNewChange,
                label = stringResource(R.string.field_new_password),
                leadingIcon = Icons.Outlined.LockReset,
                isPassword = true,
                supportingText = stringResource(R.string.password_rules),
                error = state.newError?.let { stringResource(it) },
                maxLength = 128,
            )
            AppTextField(
                value = state.confirm,
                onValueChange = viewModel::onConfirmChange,
                label = stringResource(R.string.field_confirm_password),
                leadingIcon = Icons.Outlined.LockReset,
                isPassword = true,
                imeAction = ImeAction.Done,
                onImeAction = { focus.clearFocus(); viewModel.submit() },
                error = state.confirmError?.let { stringResource(it) },
                maxLength = 128,
            )
            state.error?.let { Text(it.asString(), color = MaterialTheme.colorScheme.error) }
            PrimaryButton(
                text = stringResource(R.string.profile_change_password),
                onClick = { focus.clearFocus(); viewModel.submit() },
                loading = state.saving,
            )
        }
    }
}
