package com.sportspot.app.feature.owner.promotions.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.HourglassEmpty
import androidx.compose.material.icons.outlined.PersonAdd
import androidx.compose.material.icons.outlined.Repeat
import androidx.compose.material.icons.automirrored.outlined.TrendingDown
import androidx.compose.material.icons.automirrored.outlined.TrendingUp
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import com.sportspot.app.R
import com.sportspot.app.core.designsystem.components.status.StatusPill
import com.sportspot.app.core.designsystem.theme.SuccessColor
import com.sportspot.app.core.designsystem.theme.WarningColor
import com.sportspot.app.core.model.PromotionKind
import com.sportspot.app.core.model.PromotionResult
import com.sportspot.app.core.model.PromotionState
import com.sportspot.app.core.model.PromotionVerdict
import com.sportspot.app.core.util.Formatters

@Composable
fun PromotionStatePill(state: PromotionState) {
    val (label, color) = when (state) {
        PromotionState.RUNNING -> R.string.promo_state_running to SuccessColor
        PromotionState.SCHEDULED -> R.string.promo_state_scheduled to MaterialTheme.colorScheme.primary
        PromotionState.PAUSED -> R.string.promo_state_paused to WarningColor
        PromotionState.USED_UP -> R.string.promo_state_used_up to MaterialTheme.colorScheme.onSurfaceVariant
        PromotionState.ENDED -> R.string.promo_state_ended to MaterialTheme.colorScheme.onSurfaceVariant
    }
    StatusPill(stringResource(label), color)
}

@Composable
fun kindLabel(kind: PromotionKind): String =
    stringResource(if (kind == PromotionKind.DEAL) R.string.promo_kind_deal else R.string.promo_kind_code)

val PromotionVerdict.icon: ImageVector
    get() = when (this) {
        PromotionVerdict.TOO_EARLY -> Icons.Outlined.HourglassEmpty
        PromotionVerdict.PAYING_OFF -> Icons.AutoMirrored.Outlined.TrendingUp
        PromotionVerdict.NOT_PAYING_OFF -> Icons.AutoMirrored.Outlined.TrendingDown
        PromotionVerdict.BRINGING_NEW -> Icons.Outlined.PersonAdd
        PromotionVerdict.MOSTLY_REGULARS -> Icons.Outlined.Repeat
    }

val PromotionVerdict.color: Color
    @Composable @ReadOnlyComposable
    get() = when (this) {
        PromotionVerdict.PAYING_OFF, PromotionVerdict.BRINGING_NEW -> SuccessColor
        PromotionVerdict.NOT_PAYING_OFF -> MaterialTheme.colorScheme.error
        PromotionVerdict.MOSTLY_REGULARS -> WarningColor
        PromotionVerdict.TOO_EARLY -> MaterialTheme.colorScheme.onSurfaceVariant
    }

@Composable
fun verdictTitle(verdict: PromotionVerdict): String = stringResource(
    when (verdict) {
        PromotionVerdict.TOO_EARLY -> R.string.promo_verdict_too_early
        PromotionVerdict.PAYING_OFF -> R.string.promo_verdict_paying_off
        PromotionVerdict.NOT_PAYING_OFF -> R.string.promo_verdict_not_paying_off
        PromotionVerdict.BRINGING_NEW -> R.string.promo_verdict_bringing_new
        PromotionVerdict.MOSTLY_REGULARS -> R.string.promo_verdict_mostly_regulars
    },
)

/** One plain sentence that explains the verdict with the promotion's own numbers. */
@Composable
fun verdictMessage(result: PromotionResult, currency: String): String {
    val people = result.customers
    return when (result.verdict) {
        PromotionVerdict.TOO_EARLY -> stringResource(R.string.promo_verdict_too_early_msg)
        PromotionVerdict.PAYING_OFF -> stringResource(
            R.string.promo_verdict_paying_off_msg,
            Formatters.money(result.hours?.extraRevenueCents ?: 0, currency),
        )
        PromotionVerdict.NOT_PAYING_OFF -> stringResource(R.string.promo_verdict_not_paying_off_msg)
        PromotionVerdict.BRINGING_NEW ->
            pluralStringResource(R.plurals.promo_verdict_bringing_new_msg, people.customers, people.new, people.customers)
        PromotionVerdict.MOSTLY_REGULARS ->
            pluralStringResource(R.plurals.promo_verdict_mostly_regulars_msg, people.customers, people.returning, people.customers)
    }
}
