package com.sportspot.app.feature.owner.bookingdetail.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Phone
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import com.sportspot.app.R
import com.sportspot.app.core.designsystem.components.button.PrimaryButton
import com.sportspot.app.core.designsystem.components.sheet.AppBottomSheet
import com.sportspot.app.core.designsystem.components.textfield.AppTextField
import com.sportspot.app.core.designsystem.layout.Layout
import com.sportspot.app.core.designsystem.theme.Spacing
import com.sportspot.app.core.model.Booking
import com.sportspot.app.core.model.PaymentStatus
import com.sportspot.app.core.network.api.OwnerBookingEditRequest
import com.sportspot.app.core.util.Formatters
import com.sportspot.app.feature.auth.components.Validation

/** Fix a phone or walk-in booking's customer details or agreed price. */
@Composable
fun EditBookingSheet(
    booking: Booking,
    saving: Boolean,
    onDismiss: () -> Unit,
    onSave: (OwnerBookingEditRequest) -> Unit,
) {
    var name by rememberSaveable { mutableStateOf(booking.customer.name) }
    var phone by rememberSaveable { mutableStateOf(booking.customer.phone.orEmpty()) }
    var email by rememberSaveable { mutableStateOf(booking.customer.email.orEmpty()) }
    var price by rememberSaveable { mutableStateOf(Formatters.priceInput(booking.priceCents)) }
    var showErrors by rememberSaveable { mutableStateOf(false) }
    val paid = booking.paymentStatus == PaymentStatus.PAID

    val nameError = Validation.required(name)
    val phoneError = Validation.phone(phone)
    val emailError = if (email.isBlank()) null else Validation.email(email)
    val priceCents = Formatters.parsePriceCents(price)
    val priceError = if (priceCents == null) R.string.validation_price else null

    AppBottomSheet(onDismissRequest = onDismiss, sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)) {
        Column(
            Modifier
                .fillMaxWidth()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(horizontal = Layout.gutter)
                .padding(bottom = Spacing.lg),
            verticalArrangement = Arrangement.spacedBy(Spacing.md),
        ) {
            Text(stringResource(R.string.owner_edit_booking), style = MaterialTheme.typography.titleLarge)
            AppTextField(
                value = name,
                onValueChange = { name = it },
                label = stringResource(R.string.owner_customer_name),
                leadingIcon = Icons.Outlined.Person,
                error = nameError.takeIf { showErrors }?.let { stringResource(it) },
                maxLength = 100,
            )
            AppTextField(
                value = phone,
                onValueChange = { phone = it },
                label = stringResource(R.string.field_phone_optional),
                leadingIcon = Icons.Outlined.Phone,
                keyboardType = KeyboardType.Phone,
                error = phoneError.takeIf { showErrors }?.let { stringResource(it) },
                maxLength = 32,
            )
            AppTextField(
                value = email,
                onValueChange = { email = it },
                label = stringResource(R.string.new_booking_email_optional),
                leadingIcon = Icons.Outlined.Email,
                keyboardType = KeyboardType.Email,
                error = emailError.takeIf { showErrors }?.let { stringResource(it) },
                maxLength = 254,
            )
            AppTextField(
                value = price,
                onValueChange = { price = it },
                label = stringResource(R.string.new_booking_price),
                keyboardType = KeyboardType.Decimal,
                suffix = Formatters.currencySymbol(booking.currency),
                enabled = !paid,
                supportingText = if (paid) stringResource(R.string.owner_edit_price_paid) else null,
                error = priceError.takeIf { showErrors && !paid }?.let { stringResource(it) },
                maxLength = 10,
            )
            PrimaryButton(
                text = stringResource(R.string.action_save),
                loading = saving,
                onClick = {
                    showErrors = true
                    if (nameError == null && phoneError == null && emailError == null && (paid || priceCents != null)) {
                        onSave(
                            OwnerBookingEditRequest(
                                customerName = name.trim(),
                                customerPhone = phone.trim().ifBlank { null },
                                customerEmail = email.trim().ifBlank { null },
                                priceCents = if (paid) booking.priceCents else priceCents!!,
                            ),
                        )
                    }
                },
            )
        }
    }
}
