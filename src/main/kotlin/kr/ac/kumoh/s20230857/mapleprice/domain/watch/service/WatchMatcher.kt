// [새로 작성]
package kr.ac.kumoh.s20230857.mapleprice.domain.watch.service

/**
 * 관심 아이템 조건으로 매물을 판정하는 순수 함수 (DB와 무관, 단위 테스트 대상).
 *
 * 추천 = 조건(성·잠재 %)에 맞고, 그리고 (목표가 이하 또는 시세보다 dealPct% 이상 쌈)
 * 이유가 하나라도 있으면 추천이며, 이는 PriceCalculator.isDeal과 같은 판정이다 (테스트로 확인).
 */
object WatchMatcher {

    /** 매물이 관심 아이템의 최소 조건을 만족하는지. 예: 22성·잠재 24% 매물은 "18성 이상·잠재 21% 이상"에 맞음 */
    fun meetsCondition(starforce: Int, optionPct: Int, minStarforce: Int, minOptionPct: Int): Boolean =
        starforce >= minStarforce && optionPct >= minOptionPct

    /**
     * 추천 이유 목록. 비어 있으면 추천이 아니다.
     * 예: 목표가 100억, 매물 81억, 할인율 26.4%, 기준 15% → ["목표가 이하", "시세보다 26.4% 쌈"]
     */
    fun reasons(price: Long, discountPct: Double?, dealPct: Int, maxPrice: Long?): List<String> = buildList {
        if (maxPrice != null && price <= maxPrice) add("목표가 이하")
        if (discountPct != null && discountPct >= dealPct) add("시세보다 ${formatPct(discountPct)}% 쌈")
    }

    /** 26.0 → "26", 26.4 → "26.4" */
    private fun formatPct(pct: Double): String =
        if (pct == Math.floor(pct)) pct.toLong().toString() else pct.toString()
}
