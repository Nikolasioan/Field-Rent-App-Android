package com.sportspot.app.feature.owner.companyeditor

import android.Manifest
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
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.MyLocation
import androidx.compose.material.icons.outlined.Phone
import androidx.compose.material.icons.outlined.Storefront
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sportspot.app.R
import com.sportspot.app.core.designsystem.components.button.PrimaryButton
import com.sportspot.app.core.designsystem.components.button.SecondaryButton
import com.sportspot.app.core.designsystem.components.chip.SelectableChip
import com.sportspot.app.core.designsystem.components.form.FormSection
import com.sportspot.app.core.designsystem.components.form.SwitchRow
import com.sportspot.app.core.designsystem.components.state.ErrorState
import com.sportspot.app.core.designsystem.components.state.LoadingState
import com.sportspot.app.core.designsystem.components.textfield.AppTextField
import com.sportspot.app.core.designsystem.labels.icon
import com.sportspot.app.core.designsystem.labels.label
import com.sportspot.app.core.designsystem.layout.Layout
import com.sportspot.app.core.designsystem.theme.Spacing
import com.sportspot.app.core.model.Amenity
import com.sportspot.app.core.util.ExternalActions
import com.sportspot.app.feature.owner.companyeditor.components.ImageHeader
import com.sportspot.app.feature.owner.companyeditor.components.PaymentsSection
import com.sportspot.app.feature.owner.components.CloseWithBookingsDialog

private val CANCELLATION_OPTIONS = listOf(0, 2, 6, 12, 24, 48)

@Composable
fun CompanyEditorScreen(
    onBack: () -> Unit,
    onSaved: (companyId: String, created: Boolean) -> Unit,
    viewModel: CompanyEditorViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val snackbar = remember { SnackbarHostState() }
    val message = state.message?.asString()
    var pendingImage by rememberSaveable { mutableStateOf("cover") }

    val imagePicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) viewModel.uploadImage(pendingImage, uri)
    }
    val locationPermission = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { grants ->
        if (grants.values.any { it }) viewModel.useCurrentLocation()
    }

    LaunchedEffect(Unit) {
        viewModel.events.collect { event ->
            when (event) {
                is CompanyEditorEvent.Saved -> onSaved(event.companyId, event.created)
                is CompanyEditorEvent.OpenUrl -> ExternalActions.openUrl(context, event.url)
            }
        }
    }
    LaunchedEffect(message) {
        if (message != null) {
            snackbar.showSnackbar(message)
            viewModel.messageShown()
        }
    }
    // Returning from Stripe's onboarding pages: pick up the new account status.
    LifecycleResumeEffect(Unit) {
        viewModel.refreshPayments()
        onPauseOrDispose { }
    }

    state.closingWithBookings?.let { count ->
        CloseWithBookingsDialog(
            count = count,
            venue = true,
            onConfirm = viewModel::confirmClosure,
            onDismiss = viewModel::dismissClosure,
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(if (state.isNew) R.string.owner_new_venue else R.string.owner_edit_venue)) },
                navigationIcon = {
                    IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, stringResource(R.string.cd_back)) }
                },
            )
        },
        bottomBar = {
            if (!state.loading && state.loadError == null) {
                Surface(tonalElevation = 3.dp) {
                    PrimaryButton(
                        text = stringResource(if (state.isNew) R.string.owner_create_venue else R.string.action_save),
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
                val errors = state.errors
                Column(
                    Modifier
                        .fillMaxSize()
                        .padding(padding)
                        .imePadding()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = Layout.gutter, vertical = Spacing.md),
                    verticalArrangement = Arrangement.spacedBy(Spacing.lg),
                ) {
                    val company = state.company
                    if (company != null) {
                        ImageHeader(
                            coverUrl = company.coverUrl,
                            logoUrl = company.logoUrl,
                            uploading = state.uploading,
                            onPickCover = {
                                pendingImage = "cover"
                                imagePicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                            },
                            onPickLogo = {
                                pendingImage = "logo"
                                imagePicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                            },
                        )
                        FormSection(title = stringResource(R.string.owner_section_visibility)) {
                            SwitchRow(
                                title = stringResource(R.string.owner_visible_to_players),
                                subtitle = stringResource(
                                    if (company.isActive) R.string.owner_visible_on_hint else R.string.owner_visible_off_hint,
                                ),
                                checked = company.isActive,
                                onCheckedChange = viewModel::setActive,
                                enabled = !state.togglingActive,
                            )
                        }
                    } else {
                        Text(
                            stringResource(R.string.owner_new_venue_hint),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }

                    FormSection(title = stringResource(R.string.owner_section_details)) {
                        AppTextField(
                            value = form.name,
                            onValueChange = { v -> viewModel.edit { it.copy(name = v) } },
                            label = stringResource(R.string.owner_venue_name),
                            leadingIcon = Icons.Outlined.Storefront,
                            error = errors["name"]?.let { stringResource(it) },
                            maxLength = 120,
                        )
                        AppTextField(
                            value = form.description,
                            onValueChange = { v -> viewModel.edit { it.copy(description = v) } },
                            label = stringResource(R.string.owner_venue_description),
                            supportingText = stringResource(R.string.owner_venue_description_hint),
                            singleLine = false,
                            minLines = 3,
                            maxLength = 2000,
                        )
                    }

                    FormSection(
                        title = stringResource(R.string.owner_section_contact),
                        subtitle = stringResource(R.string.owner_section_contact_hint),
                    ) {
                        AppTextField(
                            value = form.phone,
                            onValueChange = { v -> viewModel.edit { it.copy(phone = v) } },
                            label = stringResource(R.string.field_phone),
                            leadingIcon = Icons.Outlined.Phone,
                            keyboardType = KeyboardType.Phone,
                            error = errors["phone"]?.let { stringResource(it) },
                            maxLength = 32,
                        )
                        AppTextField(
                            value = form.email,
                            onValueChange = { v -> viewModel.edit { it.copy(email = v) } },
                            label = stringResource(R.string.field_email_optional),
                            leadingIcon = Icons.Outlined.Email,
                            keyboardType = KeyboardType.Email,
                            error = errors["email"]?.let { stringResource(it) },
                            maxLength = 254,
                        )
                        AppTextField(
                            value = form.website,
                            onValueChange = { v -> viewModel.edit { it.copy(website = v) } },
                            label = stringResource(R.string.owner_website),
                            leadingIcon = Icons.Outlined.Language,
                            keyboardType = KeyboardType.Uri,
                            supportingText = "https://",
                            error = errors["website"]?.let { stringResource(it) },
                            maxLength = 300,
                        )
                    }

                    FormSection(
                        title = stringResource(R.string.owner_section_location),
                        subtitle = stringResource(R.string.owner_section_location_hint),
                    ) {
                        AppTextField(
                            value = form.address,
                            onValueChange = { v -> viewModel.edit { it.copy(address = v) } },
                            label = stringResource(R.string.owner_address),
                            leadingIcon = Icons.Outlined.LocationOn,
                            error = errors["address"]?.let { stringResource(it) },
                            maxLength = 200,
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(Spacing.md)) {
                            AppTextField(
                                value = form.city,
                                onValueChange = { v -> viewModel.edit { it.copy(city = v) } },
                                label = stringResource(R.string.owner_city),
                                error = errors["city"]?.let { stringResource(it) },
                                maxLength = 100,
                                modifier = Modifier.weight(1.4f),
                            )
                            AppTextField(
                                value = form.postalCode,
                                onValueChange = { v -> viewModel.edit { it.copy(postalCode = v) } },
                                label = stringResource(R.string.owner_postal_code),
                                maxLength = 12,
                                modifier = Modifier.weight(1f),
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(Spacing.md)) {
                            AppTextField(
                                value = form.latitude,
                                onValueChange = { v -> viewModel.edit { it.copy(latitude = v) } },
                                label = stringResource(R.string.owner_latitude),
                                keyboardType = KeyboardType.Decimal,
                                error = errors["latitude"]?.let { stringResource(it) },
                                maxLength = 12,
                                modifier = Modifier.weight(1f),
                            )
                            AppTextField(
                                value = form.longitude,
                                onValueChange = { v -> viewModel.edit { it.copy(longitude = v) } },
                                label = stringResource(R.string.owner_longitude),
                                keyboardType = KeyboardType.Decimal,
                                error = errors["longitude"]?.let { stringResource(it) },
                                maxLength = 12,
                                modifier = Modifier.weight(1f),
                            )
                        }
                        SecondaryButton(
                            text = stringResource(R.string.owner_use_current_location),
                            icon = Icons.Outlined.MyLocation,
                            loading = state.locating,
                            onClick = {
                                locationPermission.launch(
                                    arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION),
                                )
                            },
                        )
                    }

                    FormSection(title = stringResource(R.string.owner_section_amenities)) {
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(Spacing.sm), verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                            Amenity.entries.forEach { amenity ->
                                SelectableChip(
                                    label = amenity.label(),
                                    selected = amenity in form.amenities,
                                    onClick = { viewModel.toggleAmenity(amenity) },
                                    icon = amenity.icon,
                                )
                            }
                        }
                    }

                    FormSection(
                        title = stringResource(R.string.owner_section_cancellation),
                        subtitle = stringResource(R.string.owner_section_cancellation_hint),
                    ) {
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(Spacing.sm), verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                            val options = (CANCELLATION_OPTIONS + form.cancellationHours).distinct().sorted()
                            options.forEach { hours ->
                                SelectableChip(
                                    label = if (hours == 0) {
                                        stringResource(R.string.owner_cancel_anytime)
                                    } else {
                                        pluralStringResource(R.plurals.hours_count, hours, hours)
                                    },
                                    selected = form.cancellationHours == hours,
                                    onClick = { viewModel.edit { it.copy(cancellationHours = hours) } },
                                )
                            }
                        }
                    }

                    PaymentsSection(
                        allowOnSite = form.allowOnSitePayment,
                        allowOnline = form.allowOnlinePayment,
                        isNew = state.isNew,
                        accountConnected = state.payments?.connected ?: company?.stripeAccountConnected ?: false,
                        chargesEnabled = state.payments?.chargesEnabled ?: company?.stripeChargesEnabled ?: false,
                        startingOnboarding = state.startingOnboarding,
                        error = errors["payments"],
                        onAllowOnSite = { v -> viewModel.edit { it.copy(allowOnSitePayment = v) } },
                        onAllowOnline = { v -> viewModel.edit { it.copy(allowOnlinePayment = v) } },
                        onSetUpPayouts = viewModel::startOnboarding,
                    )
                }
            }
        }
    }
}
