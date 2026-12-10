package com.sportspot.app.feature.owner.promotions.detail.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.automirrored.outlined.Rule
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.SportsSoccer
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sportspot.app.R
import com.sportspot.app.core.designsystem.components.promotion.discountLabel
import com.sportspot.app.core.designsystem.components.promotion.whenLabel
import com.sportspot.app.core.designsystem.theme.DealText
import com.sportspot.app.core.designsystem.theme.NumericStyle
import com.sportspot.app.core.designsystem.theme.Spacing
import com.sportspot.app.core.model.FieldInfo
import com.sportspot.app.core.model.Promotion
import com.sportspot.app.core.model.PromotionKind
import com.sportspot.app.core.util.Formatters
import com.sportspot.app.feature.owner.promotions.components.PromotionStatePill
import com.sportspot.app.feature.owner.promotions.components.kindLabel
import java.time.LocalDate

/** What the promotion is: the discount in large type, its code to copy or share, and every rule. */
@Composable
fun PromotionHeader(
    promotion: Promotion,
    currency: String,
    fields: List<FieldInfo>,
    onCopy: (String) -> Unit,
    onShare: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    ) {
        Column(Modifier.padding(Spacing.lg), verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    kindLabel(promotion.kind),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f),
                )
                PromotionStatePill(promotion.state)
            }
            Text(
                discountLabel(promotion, currency, perSlot = promotion.kind == PromotionKind.DEAL),
                style = MaterialTheme.typography.headlineMedium.merge(TextStyle(fontWeight = FontWeight.Bold)),
                color = DealText,
            )
            promotion.code?.let { code -> CodeBox(code, onCopy = { onCopy(code) }, onShare = onShare) }

            Detail(Icons.Outlined.Schedule, whenLabel(promotion))
            Detail(Icons.Outlined.CalendarMonth, datesLabel(promotion))
            Detail(Icons.Outlined.SportsSoccer, fieldsLabel(promotion, fields))
            rulesLabel(promotion)?.let { Detail(Icons.AutoMirrored.Outlined.Rule, it) }
        }
    }
}

@Composable
private fun CodeBox(code: String, onCopy: () -> Unit, onShare: () -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surfaceContainerLow, MaterialTheme.shapes.medium)
            .padding(start = Spacing.md),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            code,
            style = MaterialTheme.typography.titleLarge.merge(NumericStyle).merge(TextStyle(letterSpacing = 2.sp)),
            modifier = Modifier.weight(1f),
        )
        IconButton(onClick = onCopy) { Icon(Icons.Outlined.ContentCopy, stringResource(R.string.promo_code_copy)) }
        IconButton(onClick = onShare) { Icon(Icons.Outlined.Share, stringResource(R.string.action_share)) }
    }
}

@Composable
private fun Detail(icon: ImageVector, text: String) {
    Row(verticalAlignment = Alignment.Top) {
        Icon(icon, null, Modifier.size(18.dp).padding(top = 1.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.width(Spacing.sm))
        Text(text, style = MaterialTheme.typography.bodyMedium)
    }
}

@Composable
private fun datesLabel(p: Promotion): String {
    val start = Formatters.longDay(LocalDate.parse(p.startsOn))
    return p.endsOn?.let { stringResource(R.string.promo_dates_range, start, Formatters.longDay(LocalDate.parse(it))) }
        ?: stringResource(R.string.promo_dates_open, start)
}

@Composable
private fun fieldsLabel(p: Promotion, fields: List<FieldInfo>): String {
    val ids = p.fieldIds ?: return stringResource(R.string.deal_all_fields)
    val names = fields.filter { it.id in ids }.map { it.name }
    return names.ifEmpty { null }?.joinToString(", ") ?: stringResource(R.string.deal_all_fields)
}

/** "Up to 50 uses · Once per player · First booking only · From 1h 30m"; null when there are none. */
@Composable
private fun rulesLabel(p: Promotion): String? {
    val parts = buildList {
        p.maxUses?.let { add(stringResource(R.string.promo_rule_max_uses, it)) }
        if (p.oncePerPlayer) add(stringResource(R.string.promo_once_per_player))
        if (p.newCustomersOnly) add(stringResource(R.string.deal_first_booking))
        p.minMinutes?.let { add(stringResource(R.string.deal_min_length, Formatters.duration(it.toLong()))) }
    }
    return parts.ifEmpty { null }?.joinToString(" · ")
}
