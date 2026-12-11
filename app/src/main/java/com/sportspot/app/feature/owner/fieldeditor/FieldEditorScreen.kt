package com.sportspot.app.feature.owner.fieldeditor

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.SportsSoccer
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sportspot.app.R
import com.sportspot.app.core.designsystem.components.button.PrimaryButton
import com.sportspot.app.core.designsystem.components.chip.SelectableChip
import com.sportspot.app.core.designsystem.components.form.FormSection
import com.sportspot.app.core.designsystem.components.form.SwitchRow
import com.sportspot.app.core.designsystem.components.sport.icon
import com.sportspot.app.core.designsystem.components.sport.label
import com.sportspot.app.core.designsystem.components.state.ErrorState
import com.sportspot.app.core.designsystem.components.state.LoadingState
import com.sportspot.app.core.designsystem.components.textfield.AppTextField
import com.sportspot.app.core.designsystem.labels.label
import com.sportspot.app.core.designsystem.layout.Layout
import com.sportspot.app.core.designsystem.theme.Spacing
import com.sportspot.app.core.model.Sport
import com.sportspot.app.core.model.Surface as FieldSurface
import com.sportspot.app.core.util.Formatters
import com.sportspot.app.feature.owner.components.CloseWithBookingsDialog
import com.sportspot.app.feature.owner.fieldeditor.components.PhotoStrip

@Composable
fun FieldEditorScreen(
    onBack: () -> Unit,
    onSaved: (fieldId: String, created: Boolean) -> Unit,
    onOpenSchedule: (fieldId: String) -> Unit,
    viewModel: FieldEditorViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }
    val message = state.message?.asString()
    val photoPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) viewModel.addPhoto(uri)
    }

    LaunchedEffect(Unit) { viewModel.saved.collect { (id, created) -> onSaved(id, created) } }
    LaunchedEffect(message) {
        if (message != null) {
            snackbar.showSnackbar(message)
            viewModel.messageShown()
        }
    }

    state.closingWithBookings?.let { count ->
        CloseWithBookingsDialog(
            count = count,
            venue = false,
            onConfirm = viewModel::confirmClosure,
            onDismiss = viewModel::dismissClosure,
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(if (state.isNew) R.string.owner_new_field else R.string.owner_edit_field)) },
                navigationIcon = {
                    IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, stringResource(R.string.cd_back)) }
                },
                actions = {
                    state.field?.let { field ->
                        IconButton(onClick = { onOpenSchedule(field.id) }) {
                            Icon(Icons.Outlined.CalendarMonth, stringResource(R.string.owner_schedule))
                        }
                    }
                },
            )
        },
        bottomBar = {
            if (!state.loading && state.loadError == null) {
                Surface(tonalElevation = 3.dp) {
                    PrimaryButton(
                        text = stringResource(if (state.isNew) R.string.owner_create_field else R.string.action_save),
                        onClick = viewModel::save,
                        loading = state.saving,
                        modifier = Modifier.fillMaxWidth().navigationBarsPadding().padding(horizontal = Layout.gutter, vertical = Spacing.md),
                    )
                }
            }
        },
        snackbarHost = { SnackbarHost(snackbar) },
    ) { padding ->
        when {
            state.loading -> LoadingState(Modifier.padding(padding))
            state.loadError != null -> ErrorState(state.loadError!!, viewModel::load, Modifier.padding(padding))
            else -> {
                val form = state.form
                Column(
                    Modifier
                        .fillMaxSize()
                        .padding(padding)
                        .imePadding()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = Layout.gutter, vertical = Spacing.md),
                    verticalArrangement = Arrangement.spacedBy(Spacing.lg),
                ) {
                    state.field?.let { field ->
                        FormSection(
                            title = stringResource(R.string.owner_section_photos),
                            subtitle = stringResource(R.string.owner_section_photos_hint),
                        ) {
                            PhotoStrip(
                                photos = state.photos,
                                uploading = state.uploadingPhoto,
                                canAdd = state.canAddPhoto,
                                onAdd = { photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                                onDelete = viewModel::deletePhoto,
                            )
                        }
                        FormSection(title = stringResource(R.string.owner_section_visibility)) {
                            SwitchRow(
                                title = stringResource(R.string.owner_field_bookable),
                                subtitle = stringResource(
                                    if (field.isActive) R.string.owner_field_bookable_on else R.string.owner_field_bookable_off,
                                ),
                                checked = field.isActive,
                                onCheckedChange = viewModel::setActive,
                                enabled = !state.togglingActive,
                            )
                        }
                    }

                    FormSection(title = stringResource(R.string.owner_section_details)) {
                        AppTextField(
                            value = form.name,
                            onValueChange = { v -> viewModel.edit { it.copy(name = v) } },
                            label = stringResource(R.string.owner_field_name),
                            supportingText = stringResource(R.string.owner_field_name_hint),
                            leadingIcon = Icons.Outlined.SportsSoccer,
                            error = state.errors["name"]?.let { stringResource(it) },
                            maxLength = 80,
                        )
                        Text(stringResource(R.string.owner_field_sport), style = MaterialTheme.typography.titleSmall)
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(Spacing.sm), verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                            Sport.entries.forEach { sport ->
                                SelectableChip(
                                    label = sport.label(),
                                    selected = form.sport == sport,
                                    onClick = { viewModel.selectSport(sport) },
                                    icon = sport.icon,
                                )
                            }
                        }
                        Text(stringResource(R.string.owner_field_surface), style = MaterialTheme.typography.titleSmall)
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(Spacing.sm), verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                            FieldSurface.entries.forEach { surface ->
                                SelectableChip(
                                    label = surface.label(),
                                    selected = form.surface == surface,
                                    onClick = { viewModel.edit { it.copy(surface = surface) } },
                                )
                            }
                        }
                        SwitchRow(
                            title = stringResource(R.string.owner_field_indoor),
                            checked = form.isIndoor,
                            onCheckedChange = { v -> viewModel.edit { it.copy(isIndoor = v) } },
                        )
                        SwitchRow(
                            title = stringResource(R.string.owner_field_lighting),
                            subtitle = stringResource(R.string.owner_field_lighting_hint),
                            checked = form.hasLighting,
                            onCheckedChange = { v -> viewModel.edit { it.copy(hasLighting = v) } },
                        )
                        AppTextField(
                            value = form.playersPerSide,
                            onValueChange = { v -> viewModel.edit { it.copy(playersPerSide = v.filter(Char::isDigit)) } },
                            label = stringResource(R.string.owner_field_players),
                            supportingText = stringResource(R.string.owner_field_players_hint),
                            leadingIcon = Icons.Outlined.Groups,
                            keyboardType = KeyboardType.Number,
                            error = state.errors["players"]?.let { stringResource(it) },
                            maxLength = 2,
                        )
                        AppTextField(
                            value = form.description,
                            onValueChange = { v -> viewModel.edit { it.copy(description = v) } },
                            label = stringResource(R.string.owner_field_description),
                            singleLine = false,
                            minLines = 2,
                            maxLength = 2000,
                        )
                    }

                    FormSection(
                        title = stringResource(R.string.owner_section_price),
                        subtitle = stringResource(R.string.owner_section_price_hint),
                    ) {
                        Row {
                            AppTextField(
                                value = form.basePrice,
                                onValueChange = { v -> viewModel.edit { it.copy(basePrice = v) } },
                                label = stringResource(R.string.owner_field_price),
                                keyboardType = KeyboardType.Decimal,
                                suffix = Formatters.currencySymbol(state.currency),
                                error = state.errors["price"]?.let { stringResource(it) },
                                maxLength = 10,
                                modifier = Modifier.fillMaxWidth(),
                            )
                        }
                    }
                }
            }
        }
    }
}
