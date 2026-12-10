package com.sportspot.app.feature.booking.checkout

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.Notes
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.CreditCard
import androidx.compose.material.icons.outlined.Payments
import androidx.compose.material.icons.outlined.Phone
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.SportsSoccer
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sportspot.app.R
import com.sportspot.app.core.designsystem.components.button.PrimaryButton
import com.sportspot.app.core.designsystem.components.promotion.PriceBreakdown
import com.sportspot.app.core.designsystem.components.section.SectionHeader
import com.sportspot.app.core.designsystem.components.state.ErrorState
import com.sportspot.app.core.designsystem.components.state.LoadingState
import com.sportspot.app.core.designsystem.components.textfield.AppTextField
import com.sportspot.app.core.designsystem.layout.Layout
import com.sportspot.app.core.designsystem.theme.NumericStyle
import com.sportspot.app.core.designsystem.theme.Spacing
import com.sportspot.app.core.model.PaymentMethod
import com.sportspot.app.core.util.Formatters
import com.sportspot.app.feature.booking.checkout.components.PromoCodeBox
import com.sportspot.app.feature.payment.rememberStripePayment

@Composable
fun CheckoutScreen(onBack: () -> Unit, onBooked: (String) -> Unit, viewModel: CheckoutViewModel = hiltViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val payment = rememberStripePayment(stringResource(R.string.app_name), viewModel::onPaymentOutcome)

    LaunchedEffect(Unit) {
        viewModel.events.collect { event ->
            when (event) {
                is CheckoutEvent.PresentPayment -> payment.present(event.params)
                is CheckoutEvent.Done -> onBooked(event.bookingId)
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.checkout_title)) },
                navigationIcon = {
                    IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, stringResource(R.string.cd_back)) }
                },
            )
        },
        bottomBar = {
            val company = state.company
            if (company != null) {
                Surface(shadowElevation = 12.dp) {
                    Column(Modifier.fillMaxWidth().navigationBarsPadding().padding(Spacing.lg)) {
                        state.error?.let {
                            Text(it.asString(), color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodyMedium)
                            Spacer(Modifier.height(8.dp))
                        }
                        PrimaryButton(
                            text = when {
                                state.pendingBooking != null -> stringResource(R.string.checkout_complete_payment)
                                state.paymentMethod == PaymentMethod.ONLINE ->
                                    stringResource(
                                        R.string.checkout_pay,
                                        Formatters.money(state.quote?.priceCents ?: viewModel.route.priceCents, company.currency),
                                    )
                                else -> stringResource(R.string.checkout_confirm)
                            },
                            onClick = viewModel::confirm,
                            loading = state.isSubmitting,
                            enabled = state.paymentMethod != null,
                        )
                    }
                }
            }
        },
    ) { padding ->
        val company = state.company
        val field = state.field
        when {
            state.isLoading -> LoadingState(Modifier.padding(padding))
            company == null || field == null -> state.loadError?.let { ErrorState(it, viewModel::load, Modifier.padding(padding)) }
            else -> Column(
                Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .imePadding()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = Layout.gutter, vertical = Spacing.md),
                verticalArrangement = Arrangement.spacedBy(Spacing.md),
            ) {
                val route = viewModel.route
                val start = Formatters.zoned(route.startAt, company.timezone)
                Card(
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                ) {
                    Column(Modifier.padding(Spacing.lg), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(company.name, style = MaterialTheme.typography.titleLarge)
                        SummaryRow(Icons.Outlined.SportsSoccer, field.name)
                        SummaryRow(Icons.Outlined.CalendarMonth, Formatters.longDay(start.toLocalDate()))
                        SummaryRow(
                            Icons.Outlined.Schedule,
                            Formatters.timeRange(route.startAt, route.endAt, company.timezone) + " · " +
                                Formatters.duration(Formatters.durationMinutes(route.startAt, route.endAt)),
                        )
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                        val quote = state.quote
                        PriceBreakdown(
                            priceCents = quote?.priceCents ?: route.priceCents,
                            discountCents = quote?.discountCents ?: 0,
                            currency = company.currency,
                            promotionName = quote?.promotion?.let { it.code ?: it.name },
                            totalColor = MaterialTheme.colorScheme.primary,
                        )
                    }
                }

                PromoCodeBox(
                    open = state.codeOpen,
                    input = state.codeInput,
                    appliedCode = state.appliedCode,
                    checking = state.codeChecking,
                    error = state.codeError?.asString(),
                    betterDealKept = state.betterDealKept,
                    enabled = state.pendingBooking == null,
                    onOpen = viewModel::openCode,
                    onChange = viewModel::onCodeChange,
                    onApply = viewModel::applyCode,
                    onRemove = viewModel::removeCode,
                )

                SectionHeader(stringResource(R.string.checkout_payment_method))
                Column(Modifier.selectableGroup(), verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                    state.availableMethods.forEach { method ->
                        PaymentMethodOption(
                            method = method,
                            selected = state.paymentMethod == method,
                            enabled = state.pendingBooking == null,
                            onClick = { viewModel.selectMethod(method) },
                        )
                    }
                }
                if (state.availableMethods.isEmpty()) {
                    Text(stringResource(R.string.checkout_no_methods), color = MaterialTheme.colorScheme.error)
                }

                SectionHeader(stringResource(R.string.checkout_contact))
                AppTextField(
                    value = state.phone,
                    onValueChange = viewModel::onPhoneChange,
                    label = stringResource(R.string.field_phone),
                    leadingIcon = Icons.Outlined.Phone,
                    keyboardType = KeyboardType.Phone,
                    supportingText = stringResource(R.string.checkout_phone_hint),
                    error = state.phoneError?.let { stringResource(it) },
                    maxLength = 32,
                    enabled = state.pendingBooking == null,
                )
                AppTextField(
                    value = state.notes,
                    onValueChange = viewModel::onNotesChange,
                    label = stringResource(R.string.checkout_notes),
                    leadingIcon = Icons.AutoMirrored.Outlined.Notes,
                    singleLine = false,
                    minLines = 2,
                    maxLength = 500,
                    enabled = state.pendingBooking == null,
                )
                Text(
                    if (company.cancellationHours == 0) {
                        stringResource(R.string.policy_cancel_anytime)
                    } else {
                        pluralStringResource(R.plurals.policy_cancel_hours, company.cancellationHours, company.cancellationHours)
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(Spacing.lg))
            }
        }
    }
}

@Composable
private fun SummaryRow(icon: ImageVector, text: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, null, Modifier.size(20.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.width(10.dp))
        Text(text, style = MaterialTheme.typography.bodyLarge)
    }
}

@Composable
private fun PaymentMethodOption(method: PaymentMethod, selected: Boolean, enabled: Boolean, onClick: () -> Unit) {
    val (icon, title, subtitle) = when (method) {
        PaymentMethod.ONLINE -> Triple(Icons.Outlined.CreditCard, R.string.method_online, R.string.method_online_hint)
        PaymentMethod.ON_SITE -> Triple(Icons.Outlined.Payments, R.string.method_on_site, R.string.method_on_site_hint)
    }
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .selectable(selected = selected, enabled = enabled, role = Role.RadioButton, onClick = onClick),
        shape = MaterialTheme.shapes.medium,
        color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant),
    ) {
        Row(Modifier.padding(Spacing.lg), verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, null, tint = MaterialTheme.colorScheme.primary)
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(stringResource(title), style = MaterialTheme.typography.titleSmall)
                Text(stringResource(subtitle), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            RadioButton(selected = selected, onClick = null, enabled = enabled)
        }
    }
}
