package com.sportspot.app.feature.notifications.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.NotificationsOff
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sportspot.app.R
import com.sportspot.app.core.designsystem.components.banner.AlertBanner
import com.sportspot.app.core.designsystem.components.state.ErrorState
import com.sportspot.app.core.designsystem.components.state.LoadingState
import com.sportspot.app.core.designsystem.layout.Layout
import com.sportspot.app.core.designsystem.theme.Spacing
import com.sportspot.app.core.designsystem.theme.WarningColor
import com.sportspot.app.core.model.NotificationSettings
import com.sportspot.app.core.notifications.ChannelGroup
import com.sportspot.app.core.notifications.NotificationCategory
import com.sportspot.app.core.notifications.NotificationPermissionState
import com.sportspot.app.core.notifications.rememberNotificationPermission
import com.sportspot.app.feature.notifications.settings.components.CategoryToggleRow
import com.sportspot.app.feature.notifications.settings.components.QuietHoursCard
import com.sportspot.app.feature.profile.components.SettingsGroup
import com.sportspot.app.feature.profile.components.SettingsRow
import java.time.LocalTime

@Composable
fun NotificationSettingsScreen(onBack: () -> Unit, viewModel: NotificationSettingsViewModel = hiltViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val permission = rememberNotificationPermission()
    val context = LocalContext.current
    val snackbar = remember { SnackbarHostState() }
    val message = state.message?.asString()
    LaunchedEffect(message) {
        if (message != null) {
            snackbar.showSnackbar(message)
            viewModel.messageShown()
        }
    }
    NotificationSettingsContent(
        state = state,
        systemEnabled = permission.enabled,
        onBack = onBack,
        onEnableSystem = permission::request,
        onOpenSystemSettings = { NotificationPermissionState.openSettings(context) },
        onRetry = viewModel::load,
        onCategory = viewModel::setCategory,
        onQuietHours = viewModel::setQuietHours,
        onQuietStart = viewModel::setQuietStart,
        onQuietEnd = viewModel::setQuietEnd,
        snackbar = snackbar,
    )
}

@Composable
fun NotificationSettingsContent(
    state: NotificationSettingsUiState,
    systemEnabled: Boolean,
    onBack: () -> Unit,
    onEnableSystem: () -> Unit,
    onOpenSystemSettings: () -> Unit,
    onRetry: () -> Unit,
    onCategory: (String, Boolean) -> Unit,
    onQuietHours: (Boolean) -> Unit,
    onQuietStart: (LocalTime) -> Unit,
    onQuietEnd: (LocalTime) -> Unit,
    snackbar: SnackbarHostState = remember { SnackbarHostState() },
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.notif_settings_title)) },
                navigationIcon = {
                    IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, stringResource(R.string.cd_back)) }
                },
            )
        },
        snackbarHost = { SnackbarHost(snackbar) },
    ) { padding ->
        val settings = state.settings
        when {
            settings == null && state.loadError != null -> ErrorState(state.loadError, onRetry, Modifier.padding(padding))
            settings == null -> LoadingState(Modifier.padding(padding))
            else -> Column(
                Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .verticalScroll(rememberScrollState())
                    .padding(vertical = Spacing.md),
                verticalArrangement = Arrangement.spacedBy(Spacing.lg),
            ) {
                if (!systemEnabled) {
                    AlertBanner(
                        icon = Icons.Outlined.NotificationsOff,
                        title = stringResource(R.string.notif_system_off_title),
                        message = stringResource(R.string.notif_system_off_message),
                        color = WarningColor,
                        actionLabel = stringResource(R.string.notif_invite_enable),
                        onAction = onEnableSystem,
                        modifier = Modifier.padding(horizontal = Layout.gutter),
                    )
                }
                CategoryGroups(settings, onCategory)
                SettingsGroup(title = stringResource(R.string.notif_section_timing)) {
                    QuietHoursCard(
                        enabled = settings.quietHoursEnabled,
                        start = settings.quietStart,
                        end = settings.quietEnd,
                        onEnabledChange = onQuietHours,
                        onStartChange = onQuietStart,
                        onEndChange = onQuietEnd,
                    )
                }
                SettingsGroup(title = null) {
                    SettingsRow(
                        icon = Icons.Outlined.Tune,
                        title = stringResource(R.string.notif_system_settings),
                        subtitle = stringResource(R.string.notif_system_settings_hint),
                        onClick = onOpenSystemSettings,
                        showDivider = false,
                    )
                }
            }
        }
    }
}

/** Categories grouped like the system channels: playing, your venues, account. */
@Composable
private fun CategoryGroups(settings: NotificationSettings, onCategory: (String, Boolean) -> Unit) {
    val known = settings.categories.mapNotNull { setting -> NotificationCategory.from(setting.category)?.let { it to setting } }
    ChannelGroup.entries.forEach { group ->
        val rows = known.filter { it.first.group == group }
        if (rows.isEmpty()) return@forEach
        SettingsGroup(title = stringResource(group.label)) {
            rows.forEachIndexed { index, (category, setting) ->
                CategoryToggleRow(
                    category = category,
                    title = stringResource(category.label),
                    description = stringResource(category.description),
                    checked = setting.enabled,
                    locked = setting.locked,
                    lockedNote = stringResource(R.string.notif_always_on),
                    onCheckedChange = { onCategory(category.id, it) },
                    showDivider = index < rows.lastIndex,
                )
            }
        }
    }
    Text(
        stringResource(R.string.notif_inbox_note),
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(horizontal = Layout.gutter),
    )
}
