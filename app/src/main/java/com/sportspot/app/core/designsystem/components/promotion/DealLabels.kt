package com.sportspot.app.core.designsystem.components.promotion

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.Spacer
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocalOffer
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.sportspot.app.R
import com.sportspot.app.core.designsystem.labels.weekdayShort
import com.sportspot.app.core.designsystem.theme.Ink
import com.sportspot.app.core.designsystem.theme.Volt
import com.sportspot.app.core.model.DiscountType
import com.sportspot.app.core.model.PromotionTerms
import com.sportspot.app.core.util.Formatters

/** "20%" or "€5". */
fun discountAmount(type: DiscountType, value: Int, currency: String): String = when (type) {
    DiscountType.PERCENT -> "$value%"
    DiscountType.AMOUNT -> Formatters.money(value, currency)
}

/** "20% off" or "€5 off" (for a deal: "€5 off each slot"). */
@Composable
fun discountLabel(terms: PromotionTerms, currency: String, perSlot: Boolean = false): String {
    val amount = discountAmount(terms.discountType, terms.discountValue, currency)
    return if (perSlot && terms.discountType == DiscountType.AMOUNT) {
        stringResource(R.string.deal_off_each_slot, amount)
    } else {
        stringResource(R.string.deal_off, amount)
    }
}

/** "Mon–Fri", "Sat, Sun", "Mon, Wed–Fri"; null for every day. */
fun daysLabel(weekdays: List<Int>?): String? {
    val days = weekdays?.toSortedSet()?.takeIf { it.isNotEmpty() && it.size < 7 } ?: return null
    val runs = mutableListOf<MutableList<Int>>()
    days.forEach { d -> if (runs.isNotEmpty() && runs.last().last() == d - 1) runs.last() += d else runs += mutableListOf(d) }
    return runs.joinToString(", ") { run ->
        when (run.size) {
            1 -> weekdayShort(run.first())
            2 -> "${weekdayShort(run[0])}, ${weekdayShort(run[1])}"
            else -> "${weekdayShort(run.first())}–${weekdayShort(run.last())}"
        }
    }
}

/** "14:00–17:00"; null for the whole day. An end of 00:00 means midnight. */
fun hoursLabel(startTime: String?, endTime: String?): String? {
    if (startTime == null || endTime == null) return null
    val end = if (endTime.startsWith("00:00")) "24:00" else Formatters.apiTime(endTime)
    return "${Formatters.apiTime(startTime)}–$end"
}

/** "Mon–Fri · 14:00–17:00", "Every day · 14:00–17:00" or "Any time". */
@Composable
fun whenLabel(terms: PromotionTerms): String {
    val days = daysLabel(terms.weekdays)
    val hours = hoursLabel(terms.startTime, terms.endTime)
    return when {
        days == null && hours == null -> stringResource(R.string.deal_any_time)
        days == null -> stringResource(R.string.deal_every_day_at, hours!!)
        hours == null -> days
        else -> "$days · $hours"
    }
}

/** The "Deal −20%" tag: on venue photos, slot tiles and the venue page. Volt on ink, like the brand's ball. */
@Composable
fun DealBadge(terms: PromotionTerms, currency: String, modifier: Modifier = Modifier, compact: Boolean = false) {
    val amount = discountAmount(terms.discountType, terms.discountValue, currency)
    val description = stringResource(R.string.cd_deal, amount)
    Row(
        modifier
            .background(Volt, MaterialTheme.shapes.small)
            .padding(horizontal = if (compact) 6.dp else 8.dp, vertical = if (compact) 2.dp else 4.dp)
            .semantics { contentDescription = description },
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(Icons.Filled.LocalOffer, null, Modifier.size(if (compact) 12.dp else 14.dp), tint = Ink)
        Spacer(Modifier.width(4.dp))
        Text(
            if (compact) "−$amount" else stringResource(R.string.deal_badge, amount),
            style = (if (compact) MaterialTheme.typography.labelSmall else MaterialTheme.typography.labelLarge)
                .merge(TextStyle(fontWeight = FontWeight.Bold)),
            color = Ink,
        )
    }
}
