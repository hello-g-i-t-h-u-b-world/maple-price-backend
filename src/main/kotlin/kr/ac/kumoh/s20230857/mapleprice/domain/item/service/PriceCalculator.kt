// [새로 작성]
package kr.ac.kumoh.s20230857.mapleprice.domain.item.service

import java.time.LocalDate
import java.time.OffsetDateTime
import java.time.ZoneId
import kotlin.math.roundToLong

/**
 * 시세·할인율 계산 (DB와 무관한 순수 함수).
 *
 * - 시세 = 기준일까지 최근 30일 체결가의 중앙값
 * - 할인율 = 시세보다 몇 % 싼지 (비싸면 음수)
 * - 기준일은 오늘이 아니라 매물의 최신 수집일 (시드 데이터가 30일 밖으로 밀려나지 않게)
 */
object PriceCalculator {
    const val MARKET_DAYS = 30L
    const val DEFAULT_DEAL_PCT = 15

    /** dealPct 요청 파라미터 검증 메시지 (컨트롤러 @Min·@Max에서 사용) */
    const val DEAL_PCT_MESSAGE = "할인율 기준(dealPct)은 0~90이어야 합니다."
    private val ZONE: ZoneId = ZoneId.of("Asia/Seoul")

    /** 기준일을 포함한 최근 30일 [시작, 끝) — 한국 시간 자정 기준 */
    fun marketWindow(baseDate: LocalDate): Pair<OffsetDateTime, OffsetDateTime> {
        val from = baseDate.minusDays(MARKET_DAYS - 1).atStartOfDay(ZONE).toOffsetDateTime()
        val to = baseDate.plusDays(1).atStartOfDay(ZONE).toOffsetDateTime()
        return from to to
    }

    /** 중앙값. 짝수 개면 가운데 두 값의 평균, 비어 있으면 null */
    fun median(prices: List<Long>): Long? {
        if (prices.isEmpty()) return null
        val sorted = prices.sorted()
        val mid = sorted.size / 2
        return if (sorted.size % 2 == 1) sorted[mid] else (sorted[mid - 1] + sorted[mid]) / 2
    }

    /** 시세보다 몇 % 싼지 (소수 첫째 자리). 시세가 없으면 null */
    fun discountPct(price: Long, market: Long?): Double? {
        if (market == null || market <= 0) return null
        return ((1 - price.toDouble() / market) * 1000).roundToLong() / 10.0
    }

    /** 목표가 이하이거나, 시세보다 dealPct% 이상 싸면 추천 */
    fun isDeal(price: Long, discountPct: Double?, dealPct: Int, maxPrice: Long? = null): Boolean =
        (maxPrice != null && price <= maxPrice) || (discountPct != null && discountPct >= dealPct)
}
