package com.sportspot.app.feature.owner.promotions.editor

import com.sportspot.app.R
import com.sportspot.app.core.model.DiscountType
import com.sportspot.app.core.model.Promotion
import com.sportspot.app.core.model.PromotionKind
import com.sportspot.app.core.network.api.PromotionRequest
import com.sportspot.app.core.util.Formatters
import java.time.LocalDate
import java.time.LocalTime
import java.security.SecureRandom

/**
 * What the owner is typing in the promotion editor. Pure: [validate] says what's wrong (field key →
 * message) and [toRequest] builds the body. The server checks everything again.
 */
data class PromotionDraft(
    val kind: PromotionKind = PromotionKind.DEAL,
    val name: String = "",
    val code: String = "",
    val discountType: DiscountType = DiscountType.PERCENT,
    val value: String = "",
    val startsOn: LocalDate,
    val endsOn: LocalDate? = null,
    /** ISO weekdays (1 = Monday). All seven means any day. */
    val weekdays: Set<Int> = ALL_DAYS,
    /** Only certain hours of the day (deals), e.g. the quiet afternoon hours. */
    val timed: Boolean = false,
    val startTime: LocalTime = LocalTime.of(14, 0),
    val endTime: LocalTime = LocalTime.of(17, 0),
    /** Empty means every field of the venue. */
    val fieldIds: Set<String> = emptySet(),
    val maxUses: String = "",
    val oncePerPlayer: Boolean = false,
    val newCustomersOnly: Boolean = false,
    /** Shortest booking that gets the discount, in minutes; null for any length. */
    val minMinutes: Int? = null,
) {
    val isCode: Boolean get() = kind == PromotionKind.CODE
    val normalizedCode: String get() = code.filter { !it.isWhitespace() }.uppercase()

    fun validate(today: LocalDate): Map<String, Int> = buildMap {
        if (name.isBlank()) put(NAME, R.string.validation_required)
        if (isCode && !CODE_PATTERN.matches(normalizedCode)) put(CODE, R.string.promo_error_code)
        when (discountType) {
            DiscountType.PERCENT -> if (value.trim().toIntOrNull() !in 1..100) put(VALUE, R.string.promo_error_percent)
            DiscountType.AMOUNT -> if (amountCents().let { it == null || it <= 0 || it > MAX_AMOUNT_CENTS }) {
                put(VALUE, R.string.validation_price)
            }
        }
        if (endsOn != null && endsOn < startsOn) put(DATES, R.string.promo_error_dates)
        if (endsOn != null && endsOn < today) put(DATES, R.string.promo_error_end_past)
        if (weekdays.isEmpty()) put(DAYS, R.string.promo_error_days)
        if (timed && !endsAfterStart()) put(HOURS, R.string.promo_error_hours)
        if (maxUses.isNotBlank() && maxUses.trim().toIntOrNull() !in 1..100_000) put(MAX_USES, R.string.promo_error_max_uses)
    }

    fun toRequest(): PromotionRequest = PromotionRequest(
        kind = kind,
        name = name.trim(),
        code = normalizedCode.takeIf { isCode },
        discountType = discountType,
        discountValue = if (discountType == DiscountType.PERCENT) value.trim().toInt() else amountCents()!!,
        startsOn = startsOn.toString(),
        endsOn = endsOn?.toString(),
        weekdays = weekdays.sorted().takeIf { it.size in 1..6 },
        startTime = if (timed) startTime.toString() else null,
        endTime = if (timed) endTime.toString() else null,
        fieldIds = fieldIds.sorted().ifEmpty { null },
        maxUses = maxUses.trim().toIntOrNull(),
        oncePerPlayer = oncePerPlayer,
        newCustomersOnly = newCustomersOnly,
        minMinutes = minMinutes,
    )

    private fun amountCents(): Int? = Formatters.parsePriceCents(value)

    /** An end of 00:00 means midnight, so 20:00–00:00 is the last four hours of the day. */
    private fun endsAfterStart(): Boolean = endTime == LocalTime.MIDNIGHT || endTime > startTime

    companion object {
        const val NAME = "name"
        const val CODE = "code"
        const val VALUE = "value"
        const val DATES = "dates"
        const val DAYS = "days"
        const val HOURS = "hours"
        const val MAX_USES = "max_uses"

        val ALL_DAYS = (1..7).toSet()
        val MIN_LENGTHS = listOf(60, 90, 120)
        private const val MAX_AMOUNT_CENTS = 100_000
        private val CODE_PATTERN = Regex("^[A-Z0-9-]{3,20}$")

        // No 0/O or 1/I, so a code read out over the phone is typed right.
        private const val CODE_ALPHABET = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"
        private val random = SecureRandom()

        /** An 8-character code that is easy to read and hard to guess. */
        fun generateCode(): String = (1..8).map { CODE_ALPHABET[random.nextInt(CODE_ALPHABET.length)] }.joinToString("")

        fun from(p: Promotion): PromotionDraft {
            val start = p.startTime?.let(LocalTime::parse)
            val end = p.endTime?.let(LocalTime::parse)
            return PromotionDraft(
                kind = p.kind,
                name = p.name,
                code = p.code.orEmpty(),
                discountType = p.discountType,
                value = if (p.discountType == DiscountType.PERCENT) p.discountValue.toString() else Formatters.priceInput(p.discountValue),
                startsOn = LocalDate.parse(p.startsOn),
                endsOn = p.endsOn?.let(LocalDate::parse),
                weekdays = p.weekdays?.toSet()?.ifEmpty { null } ?: ALL_DAYS,
                timed = start != null && end != null,
                startTime = start ?: LocalTime.of(14, 0),
                endTime = end ?: LocalTime.of(17, 0),
                fieldIds = p.fieldIds.orEmpty().toSet(),
                maxUses = p.maxUses?.toString().orEmpty(),
                oncePerPlayer = p.oncePerPlayer,
                newCustomersOnly = p.newCustomersOnly,
                minMinutes = p.minMinutes,
            )
        }
    }
}
