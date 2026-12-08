package com.sportspot.app.feature.auth.register

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Phone
import androidx.compose.material.icons.outlined.SportsSoccer
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sportspot.app.R
import com.sportspot.app.core.designsystem.components.button.PrimaryButton
import com.sportspot.app.core.designsystem.components.textfield.AppTextField
import com.sportspot.app.core.designsystem.theme.Spacing
import com.sportspot.app.feature.auth.components.AuthHeader

@Composable
fun RegisterScreen(onRegistered: () -> Unit, onBack: () -> Unit, viewModel: RegisterViewModel = hiltViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val focus = LocalFocusManager.current
    LaunchedEffect(Unit) { viewModel.registered.collect { onRegistered() } }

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
        Column(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = Spacing.screen, vertical = Spacing.lg),
            verticalArrangement = Arrangement.spacedBy(Spacing.md),
        ) {
            AuthHeader(stringResource(R.string.register_title), stringResource(R.string.register_subtitle))
            Spacer(Modifier.height(Spacing.xs))
            Row(Modifier.selectableGroup(), horizontalArrangement = Arrangement.spacedBy(Spacing.md)) {
                AccountTypeCard(
                    title = stringResource(R.string.register_type_player),
                    subtitle = stringResource(R.string.register_type_player_hint),
                    icon = Icons.Outlined.SportsSoccer,
                    selected = !state.isOwner,
                    onClick = { viewModel.setOwner(false) },
                    modifier = Modifier.weight(1f),
                )
                AccountTypeCard(
                    title = stringResource(R.string.register_type_owner),
                    subtitle = stringResource(R.string.register_type_owner_hint),
                    icon = Icons.Outlined.Storefront,
                    selected = state.isOwner,
                    onClick = { viewModel.setOwner(true) },
                    modifier = Modifier.weight(1f),
                )
            }
            AppTextField(
                value = state.fullName,
                onValueChange = viewModel::onNameChange,
                label = stringResource(R.string.field_full_name),
                leadingIcon = Icons.Outlined.Person,
                error = state.nameError?.let { stringResource(it) },
                maxLength = 100,
            )
            AppTextField(
                value = state.email,
                onValueChange = viewModel::onEmailChange,
                label = stringResource(R.string.field_email),
                leadingIcon = Icons.Outlined.Email,
                keyboardType = KeyboardType.Email,
                error = state.emailError?.let { stringResource(it) },
                maxLength = 254,
            )
            AppTextField(
                value = state.phone,
                onValueChange = viewModel::onPhoneChange,
                label = stringResource(if (state.isOwner) R.string.field_phone else R.string.field_phone_optional),
                leadingIcon = Icons.Outlined.Phone,
                keyboardType = KeyboardType.Phone,
                supportingText = stringResource(R.string.register_phone_hint),
                error = state.phoneError?.let { stringResource(it) },
                maxLength = 32,
            )
            AppTextField(
                value = state.password,
                onValueChange = viewModel::onPasswordChange,
                label = stringResource(R.string.field_password),
                leadingIcon = Icons.Outlined.Lock,
                isPassword = true,
                imeAction = ImeAction.Done,
                onImeAction = { focus.clearFocus(); viewModel.submit() },
                supportingText = stringResource(R.string.password_rules),
                error = state.passwordError?.let { stringResource(it) },
                maxLength = 128,
            )
            state.error?.let { Text(it.asString(), color = MaterialTheme.colorScheme.error) }
            PrimaryButton(
                text = stringResource(R.string.action_create_account),
                onClick = { focus.clearFocus(); viewModel.submit() },
                loading = state.isLoading,
            )
        }
    }
}

@Composable
private fun AccountTypeCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        selected = selected,
        onClick = onClick,
        modifier = modifier,
        shape = MaterialTheme.shapes.large,
        color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            if (selected) 2.dp else 1.dp,
            if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
        ),
    ) {
        Column(Modifier.padding(16.dp)) {
            Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(28.dp))
            Spacer(Modifier.height(10.dp))
            Text(title, style = MaterialTheme.typography.titleSmall)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

