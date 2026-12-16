// [새로 작성]
package kr.ac.kumoh.s20230857.mapleprice.domain.watch.service

import kr.ac.kumoh.s20230857.mapleprice.domain.item.service.PriceCalculator
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class WatchMatcherTest {

    @Test
    fun `조건 - 성과 잠재 %가 모두 최소값 이상이어야 맞음`() {
        assertTrue(WatchMatcher.meetsCondition(starforce = 22, optionPct = 24, minStarforce = 18, minOptionPct = 21))
        assertTrue(WatchMatcher.meetsCondition(starforce = 18, optionPct = 21, minStarforce = 18, minOptionPct = 21))
        assertFalse(WatchMatcher.meetsCondition(starforce = 17, optionPct = 30, minStarforce = 18, minOptionPct = 21))
        assertFalse(WatchMatcher.meetsCondition(starforce = 22, optionPct = 20, minStarforce = 18, minOptionPct = 21))
    }

    @Test
    fun `이유 - 목표가 이하와 할인율 둘 다`() {
        assertEquals(
            listOf("목표가 이하", "시세보다 26.4% 쌈"),
            WatchMatcher.reasons(price = 8_100_000_000, discountPct = 26.4, dealPct = 15, maxPrice = 10_000_000_000),
        )
    }

    @Test
    fun `이유 - 정수 할인율은 소수점 없이`() {
        assertEquals(listOf("시세보다 20% 쌈"), WatchMatcher.reasons(100, discountPct = 20.0, dealPct = 15, maxPrice = null))
    }

    @Test
    fun `이유 - 목표가보다 비싸고 할인율이 기준 미만이면 추천 아님`() {
        assertEquals(emptyList(), WatchMatcher.reasons(101, discountPct = 14.9, dealPct = 15, maxPrice = 100))
        assertEquals(emptyList(), WatchMatcher.reasons(101, discountPct = null, dealPct = 15, maxPrice = null))
    }

    @Test
    fun `이유가 있는지는 PriceCalculator isDeal과 같다`() {
        val prices = listOf(90L, 100L, 110L)
        val discounts = listOf(null, -5.0, 14.9, 15.0, 30.0)
        val maxPrices = listOf(null, 100L)
        for (p in prices) for (d in discounts) for (m in maxPrices) {
            assertEquals(
                PriceCalculator.isDeal(p, d, 15, m),
                WatchMatcher.reasons(p, d, 15, m).isNotEmpty(),
                "price=$p discount=$d max=$m",
            )
        }
    }
}
