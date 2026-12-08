package com.sportspot.app.feature.payment

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import com.sportspot.app.core.model.PaymentSheetParams
import com.stripe.android.PaymentConfiguration
import com.stripe.android.paymentsheet.PaymentSheet
import com.stripe.android.paymentsheet.PaymentSheetResult
import com.stripe.android.paymentsheet.rememberPaymentSheet

enum class PaymentOutcome { COMPLETED, CANCELED, FAILED }

/**
 * Stripe PaymentSheet (cards, Google Pay, ...). Card details go straight from the device to
 * Stripe and never touch our servers. Completion is only *confirmed* by the backend webhook.
 */
class StripePaymentLauncher internal constructor(
    private val context: android.content.Context,
    private val sheet: PaymentSheet,
    private val merchantName: String,
) {
    fun present(params: PaymentSheetParams) {
        PaymentConfiguration.init(context, params.publishableKey)
        sheet.presentWithPaymentIntent(
            params.paymentIntentClientSecret,
            PaymentSheet.Configuration(merchantDisplayName = merchantName),
        )
    }
}

@Composable
fun rememberStripePayment(merchantName: String, onOutcome: (PaymentOutcome, String?) -> Unit): StripePaymentLauncher {
    val context = LocalContext.current.applicationContext
    val sheet = rememberPaymentSheet { result ->
        when (result) {
            is PaymentSheetResult.Completed -> onOutcome(PaymentOutcome.COMPLETED, null)
            is PaymentSheetResult.Canceled -> onOutcome(PaymentOutcome.CANCELED, null)
            is PaymentSheetResult.Failed -> onOutcome(PaymentOutcome.FAILED, result.error.localizedMessage)
        }
    }
    return remember(sheet, merchantName) { StripePaymentLauncher(context, sheet, merchantName) }
}
