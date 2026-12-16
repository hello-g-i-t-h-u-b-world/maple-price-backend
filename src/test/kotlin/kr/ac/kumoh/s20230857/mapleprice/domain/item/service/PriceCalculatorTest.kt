// [새로 작성]
package kr.ac.kumoh.s20230857.mapleprice.domain.item.service

import java.time.LocalDate
import java.time.OffsetDateTime
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class PriceCalculatorTest {

    @Test
    fun `중앙값 - 홀수 개는 가운데 값`() {
        assertEquals(20L, PriceCalculator.median(listOf(30L, 10L, 20L)))
    }

    @Test
    fun `중앙값 - 짝수 개는 가운데 두 값의 평균`() {
        assertEquals(25L, PriceCalculator.median(listOf(40L, 10L, 20L, 30L)))
    }

    @Test
    fun `중앙값 - 비어 있으면 null`() {
        assertNull(PriceCalculator.median(emptyList()))
    }

    @Test
    fun `할인율 - 시세보다 싸면 양수, 비싸면 음수, 시세 없으면 null`() {
        assertEquals(12.9, PriceCalculator.discountPct(9_800_000_000, 11_250_000_000))
        assertEquals(-10.0, PriceCalculator.discountPct(110, 100))
        assertEquals(0.0, PriceCalculator.discountPct(100, 100))
        assertNull(PriceCalculator.discountPct(100, null))
    }

    @Test
    fun `추천 - 목표가 이하이거나 할인율 기준 이상`() {
        assertTrue(PriceCalculator.isDeal(100, discountPct = 15.0, dealPct = 15))
        assertFalse(PriceCalculator.isDeal(100, discountPct = 14.9, dealPct = 15))
        assertTrue(PriceCalculator.isDeal(100, discountPct = 0.0, dealPct = 15, maxPrice = 100))
        assertFalse(PriceCalculator.isDeal(101, discountPct = null, dealPct = 15, maxPrice = 100))
    }

    @Test
    fun `시세 기간 - 기준일 포함 30일, 한국 시간 자정 기준`() {
        val (from, to) = PriceCalculator.marketWindow(LocalDate.of(2026, 12, 14))
        assertEquals(OffsetDateTime.parse("2026-11-15T00:00+09:00"), from)
        assertEquals(OffsetDateTime.parse("2026-12-15T00:00+09:00"), to)
    }
}
