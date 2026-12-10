package com.sportspot.app.feature.owner.promotions

import com.sportspot.app.core.model.DiscountType
import com.sportspot.app.core.model.Promotion
import com.sportspot.app.core.model.PromotionKind
import com.sportspot.app.feature.owner.promotions.editor.PromotionDraft
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.LocalTime

class PromotionDraftTest {

    private val today = LocalDate.of(2026, 12, 10)
    private val deal = PromotionDraft(name = "Afternoon deal", value = "20", startsOn = today)

    @Test
    fun `a plain deal is valid and sends no restrictions`() {
        assertTrue(deal.validate(today).isEmpty())
        val body = deal.toRequest()
        assertEquals(20, body.discountValue)
        assertNull(body.code)
        assertNull(body.weekdays) // every day
        assertNull(body.startTime)
        assertNull(body.fieldIds) // every field
        assertNull(body.maxUses)
    }

    @Test
    fun `days, hours and fields are sent only when chosen`() {
        val body = deal.copy(
            weekdays = setOf(5, 1, 2),
            timed = true,
            startTime = LocalTime.of(14, 0),
            endTime = LocalTime.of(17, 0),
            fieldIds = setOf("b", "a"),
        ).toRequest()
        assertEquals(listOf(1, 2, 5), body.weekdays)
        assertEquals("14:00", body.startTime)
        assertEquals("17:00", body.endTime)
        assertEquals(listOf("a", "b"), body.fieldIds)
    }

    @Test
    fun `an amount is sent in cents`() {
        val body = deal.copy(discountType = DiscountType.AMOUNT, value = "5,50").toRequest()
        assertEquals(550, body.discountValue)
    }

    @Test
    fun `codes are cleaned up and checked`() {
        val code = deal.copy(kind = PromotionKind.CODE, code = "summer 26")
        assertTrue(code.validate(today).isEmpty())
        assertEquals("SUMMER26", code.toRequest().code)
        assertEquals(setOf(PromotionDraft.CODE), code.copy(code = "ab").validate(today).keys)
        assertEquals(setOf(PromotionDraft.CODE), code.copy(code = "NO!").validate(today).keys)
    }

    @Test
    fun `wrong values are caught before sending`() {
        assertEquals(setOf(PromotionDraft.NAME), deal.copy(name = " ").validate(today).keys)
        assertEquals(setOf(PromotionDraft.VALUE), deal.copy(value = "120").validate(today).keys)
        assertEquals(setOf(PromotionDraft.VALUE), deal.copy(value = "0").validate(today).keys)
        assertEquals(setOf(PromotionDraft.VALUE), deal.copy(discountType = DiscountType.AMOUNT, value = "1.234").validate(today).keys)
        assertEquals(setOf(PromotionDraft.DATES), deal.copy(endsOn = today.minusDays(1)).validate(today).keys)
        assertEquals(setOf(PromotionDraft.DAYS), deal.copy(weekdays = emptySet()).validate(today).keys)
        assertEquals(setOf(PromotionDraft.MAX_USES), deal.copy(maxUses = "0").validate(today).keys)
    }

    @Test
    fun `hours must end after they start, and midnight is the end of the day`() {
        val timed = deal.copy(timed = true, startTime = LocalTime.of(20, 0))
        assertEquals(setOf(PromotionDraft.HOURS), timed.copy(endTime = LocalTime.of(18, 0)).validate(today).keys)
        assertTrue(timed.copy(endTime = LocalTime.MIDNIGHT).validate(today).isEmpty())
    }

    @Test
    fun `a saved promotion opens with the same values`() {
        val saved = Promotion(
            id = "p",
            companyId = "c",
            kind = PromotionKind.CODE,
            name = "School team",
            code = "SCHOOL",
            discountType = DiscountType.AMOUNT,
            discountValue = 800,
            startsOn = "2026-12-01",
            endsOn = "2026-12-31",
            weekdays = listOf(6, 7),
            startTime = "10:00:00",
            endTime = "12:00:00",
            maxUses = 30,
            oncePerPlayer = true,
            minMinutes = 90,
            createdAt = "2026-12-01T10:00:00Z",
        )
        val draft = PromotionDraft.from(saved)
        assertEquals("8", draft.value)
        assertEquals(setOf(6, 7), draft.weekdays)
        assertTrue(draft.timed)
        val body = draft.toRequest()
        assertEquals("SCHOOL", body.code)
        assertEquals(800, body.discountValue)
        assertEquals(listOf(6, 7), body.weekdays)
        assertEquals("10:00", body.startTime)
        assertEquals(30, body.maxUses)
        assertEquals(90, body.minMinutes)
    }

    @Test
    fun `random codes are easy to read`() {
        repeat(50) {
            val code = PromotionDraft.generateCode()
            assertEquals(8, code.length)
            assertTrue(code.none { it in "01OI" })
        }
    }
}
